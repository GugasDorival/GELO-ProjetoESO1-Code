
package project.gelo.dto;

import java.util.List;

/**
 * Dados de um livro retornado pela busca no Google Books.
 *
 * @param idGoogle      identificador do volume no Google Books
 * @param titulo        título do livro
 * @param autores       autores separados por vírgula
 * @param anoPublicacao ano de publicação
 * @param urlCapa       endereço da capa
 * @param categorias    categorias informadas pelo Google Books
 */
public record LivroBuscaDTO(
        String idGoogle,
        String titulo,
        String autores,
        String anoPublicacao,
        String urlCapa,
        List<String> categorias
) {

    public LivroBuscaDTO {
        categorias = categorias == null
                ? List.of()
                : List.copyOf(categorias);
    }

    public String getIdGoogle() {
            return idGoogle;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutores() {
        return autores;
    }

    public String getAnoPublicacao() {
        return anoPublicacao;
    }

    public String getUrlCapa() {
        return urlCapa;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    public boolean isPossuiCapa() {
        return urlCapa != null && !urlCapa.isBlank();
    }
}
