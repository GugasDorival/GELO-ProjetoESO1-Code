package project.gelo.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import project.gelo.dto.LivroBuscaDTO;
import project.gelo.dto.TipoBusca;
import org.springframework.web.util.HtmlUtils;
import project.gelo.dto.LivroDetalheDTO;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GoogleBooksService {

    private static final Logger LOG = LoggerFactory.getLogger(GoogleBooksService.class);
    private static final Pattern ANO = Pattern.compile("^(\\d{4})");
    private static final int LIMITE_API = 40;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String urlBase;
    private final int maxResultados;
    private final String chaveApi;

    public GoogleBooksService(RestClient.Builder restClientBuilder,
                              ObjectMapper objectMapper,
                              @Value("${gelo.google-books.url:https://www.googleapis.com/books/v1/volumes}") String urlBase,
                              @Value("${gelo.google-books.max-resultados:20}") int maxResultados,
                              @Value("${gelo.google-books.api-key:}") String chaveApi) {
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
        this.urlBase = urlBase;
        this.maxResultados = Math.max(1, Math.min(maxResultados, LIMITE_API));
        this.chaveApi = chaveApi;
    }

    /**
     * Busca livros pelo termo informado.
     *
     * @throws IllegalArgumentException se o termo estiver vazio
     * @throws IllegalStateException    se o Google Books não puder ser consultado
     */
    public List<LivroBuscaDTO> buscar(String termo, TipoBusca tipo) {
        if (termo == null || termo.isBlank()) {
            throw new IllegalArgumentException("Informe o nome de um livro ou de um autor para pesquisar.");
        }
        URI uri = montarUri(termo, tipo);
        try {
            String json = restClient.get().uri(uri).retrieve().body(String.class);
            return converter(json);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 429) {
                throw new IllegalStateException(
                        "O limite de consultas ao Google Books foi atingido. Tente novamente em alguns instantes.", ex);
            }
            String detalhe = detalheErro(ex);
            int status = ex.getStatusCode().value();
            LOG.warn("Google Books respondeu HTTP {}: {}", status, detalhe);
            throw new IllegalStateException("O Google Books recusou a consulta (HTTP " + status + ")"
                    + (detalhe == null ? "." : ": " + detalhe), ex);
        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Não foi possível consultar o Google Books agora. Verifique a conexão e tente novamente.", ex);
        }
    }

    public LivroDetalheDTO buscarPorId(String idGoogle) {

        if (idGoogle == null || idGoogle.isBlank()) {
            throw new IllegalArgumentException(
                    "Identificador do livro inválido."
            );
        }

        // Sem chave configurada, a consulta vai sem o parâmetro "key" (cota pública).
        UriComponentsBuilder detalheBuilder = UriComponentsBuilder.fromUriString(urlBase)
                .pathSegment("{id}");
        URI uri;
        if (semChave()) {
            uri = detalheBuilder.encode().build(idGoogle.trim());
        } else {
            uri = detalheBuilder.queryParam("key", "{key}").encode()
                    .build(idGoogle.trim(), chaveApi.trim());
        }

        try {

            String json = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            return converterDetalhes(json, idGoogle.trim());

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException(
                        "O livro selecionado não foi encontrado no Google Books.",
                        ex
                );
            }

            if (ex.getStatusCode().value() == 429) {
                throw new IllegalStateException(
                        "O limite de consultas ao Google Books foi atingido. Tente novamente.",
                        ex
                );
            }

            String detalhe = detalheErro(ex);
            int status = ex.getStatusCode().value();

            LOG.warn("Google Books respondeu HTTP {} ao consultar um livro.", status);

            throw new IllegalStateException(
                    "Não foi possível carregar os detalhes do livro (HTTP "
                            + status + ")."
                            + (detalhe == null ? "" : " " + detalhe),
                    ex
            );

        } catch (RestClientException ex) {

            throw new IllegalStateException(
                    "Não foi possível consultar os detalhes do livro. Verifique a conexão.",
                    ex
            );
        }
    }

    private LivroDetalheDTO converterDetalhes(
            String json,
            String idSolicitado) {

        if (json == null || json.isBlank()) {
            throw new IllegalStateException(
                    "O Google Books retornou uma resposta vazia."
            );
        }

        try {

            JsonNode raiz = objectMapper.readTree(json);
            JsonNode info = raiz.path("volumeInfo");

            if (!info.isObject()) {
                throw new IllegalStateException(
                        "Não foram encontradas informações para este livro."
                );
            }

            String titulo = texto(info, "title");
            String subtitulo = texto(info, "subtitle");

            if (titulo != null && subtitulo != null) {
                titulo = titulo + ": " + subtitulo;
            }

            JsonNode paginasNode = info.path("pageCount");

            Integer paginas = paginasNode.canConvertToInt()
                    ? paginasNode.asInt()
                    : null;

            return new LivroDetalheDTO(
                    idSolicitado,
                    titulo,
                    autores(info.path("authors")),
                    ano(texto(info, "publishedDate")),
                    capaGrande(info.path("imageLinks")),
                    limparDescricao(texto(info, "description")),
                    texto(info, "publisher"),
                    paginas,
                    texto(info, "language"),
                    extrairCategorias(info.path("categories"))
            );

        } catch (JsonProcessingException ex) {

            throw new IllegalStateException(
                    "Não foi possível interpretar os detalhes do livro.",
                    ex
            );
        }
    }
    
    
    private String limparDescricao(String descricao) {

        if (descricao == null || descricao.isBlank()) {
            return null;
        }

        String texto = descricao
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p\\s*>", "\n\n")
                .replaceAll("<[^>]*>", " ");

        texto = HtmlUtils.htmlUnescape(texto);

        return texto
                .replaceAll("[\\t\\x0B\\f\\r ]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String detalheErro(RestClientResponseException ex) {
        try {
            return texto(objectMapper.readTree(ex.getResponseBodyAsString()).path("error"), "message");
        } catch (Exception e) {
            return null;
        }
    }

    URI montarUri(String termo, TipoBusca tipo) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(urlBase)
                .queryParam("q", "{q}")
                .queryParam("maxResults", maxResultados)
                .queryParam("printType", "books");

        // Sem chave configurada, a consulta vai sem o parâmetro "key" (cota pública).
        if (semChave()) {
            return builder.encode().build(montarConsulta(termo, tipo));
        }
        builder.queryParam("key", "{key}");
        return builder.encode().build(montarConsulta(termo, tipo), chaveApi.trim());
    }

    private boolean semChave() {
        return chaveApi == null || chaveApi.isBlank();
    }

    String montarConsulta(String termo, TipoBusca tipo) {
        String limpo = termo.trim().replaceAll("\\s+", " ");
        TipoBusca efetivo = tipo == null ? TipoBusca.GERAL : tipo;
        String operador = switch (efetivo) {
            case TITULO -> "intitle:";
            case AUTOR -> "inauthor:";
            case GERAL -> "";
        };
        if (operador.isEmpty()) {
            return limpo;
        }
        StringBuilder consulta = new StringBuilder();
        for (String palavra : limpo.split(" ")) {
            if (consulta.length() > 0) {
                consulta.append(' ');
            }
            consulta.append(operador).append(palavra);
        }
        return consulta.toString();
    }

    List<LivroBuscaDTO> converter(String json) {
        List<LivroBuscaDTO> livros = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return livros;
        }
        JsonNode itens;
        try {
            itens = objectMapper.readTree(json).path("items");
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("A resposta do Google Books não pôde ser interpretada.", ex);
        }
        Set<String> idsVistos = new LinkedHashSet<>();
        for (JsonNode item : itens) {
            JsonNode info = item.path("volumeInfo");
            String titulo = texto(info, "title");
            String id = texto(item, "id");
            if (titulo == null || (id != null && !idsVistos.add(id))) {
                continue;
            }
            String subtitulo = texto(info, "subtitle");
            if (subtitulo != null) {
                titulo = titulo + ": " + subtitulo;
            }
            livros.add(new LivroBuscaDTO(
                    id,
                    titulo,
                    autores(info.path("authors")),
                    ano(texto(info, "publishedDate")),
                    capa(info.path("imageLinks")),
                    extrairCategorias(info.path("categories"))
            ));
        }
        return livros;
    }

    private static String autores(JsonNode autores) {
        List<String> nomes = new ArrayList<>();
        for (JsonNode autor : autores) {
            if (autor.isTextual() && !autor.asText().isBlank()) {
                nomes.add(autor.asText().trim());
            }
        }
        return nomes.isEmpty() ? "Autor desconhecido" : String.join(", ", nomes);
    }

    private static String ano(String dataPublicacao) {
        if (dataPublicacao != null) {
            Matcher m = ANO.matcher(dataPublicacao);
            if (m.find()) {
                return m.group(1);
            }
        }
        return "—";
    }

    private static String capa(JsonNode links) {
        String url = texto(links, "smallThumbnail");
        if (url == null) {
            url = texto(links, "thumbnail");
        }
        if (url == null) {
            return null;
        }
        return url.startsWith("http://") ? "https://" + url.substring("http://".length()) : url;
    }

    /**
     * Na página do livro a capa aparece maior, então prefere a imagem "thumbnail"
     * (mais nítida) em vez da "smallThumbnail" usada na lista de resultados.
     */
    private static String capaGrande(JsonNode links) {
        String url = texto(links, "thumbnail");
        if (url == null) {
            return capa(links);
        }
        return url.startsWith("http://") ? "https://" + url.substring("http://".length()) : url;
    }

    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        if (valor.isTextual() && !valor.asText().isBlank()) {
            return valor.asText().trim();
        }
        return null;
    }
    
    private static List<String> extrairCategorias(JsonNode categoriasNode) {

        List<String> categorias = new ArrayList<>();

        for (JsonNode categoria : categoriasNode) {

            if (categoria.isTextual() && !categoria.asText().isBlank()) {
                categorias.add(categoria.asText().trim());
            }
        }

        return List.copyOf(categorias);
    }
}
