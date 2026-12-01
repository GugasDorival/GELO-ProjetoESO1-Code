package project.gelo.controller;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;
import project.gelo.dto.LivroBuscaDTO;
import project.gelo.dto.TipoBusca;
import project.gelo.service.GoogleBooksService;
import project.gelo.service.ItemEstantesService;
import project.gelo.service.RecomendacaoService;
import java.util.ArrayList;
import java.util.List;
import project.gelo.dto.LivroDetalheDTO;
import project.gelo.model.StatusLeituras;


@Component("livroBean")
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class LivroBean {

    private final GoogleBooksService googleBooksService;
    private final RecomendacaoService recomendacaoService;
    private final ItemEstantesService itemEstantesService;
    private final EntrarBean entrarBean;

    private String termo;
    private String tipo = TipoBusca.TITULO.name();
    private List<LivroBuscaDTO> resultados = new ArrayList<>();
    private boolean pesquisaRealizada;

    // Dados do livro selecionado na pesquisa.
    private String idGoogleSelecionado;
    private String tituloSelecionado;
    private String autoresSelecionados;
    private String anoSelecionado;
    private String urlCapaSelecionada;

    private LivroDetalheDTO detalhesLivro;
    private String erroDetalhes;

    // Relação leitor-livro: status do livro na estante do leitor ("Classificar" na tela do livro).
    private StatusLeituras statusLeitura;
    private String mensagemStatus;

    public LivroBean(
        GoogleBooksService googleBooksService,
        RecomendacaoService recomendacaoService,
        ItemEstantesService itemEstantesService,
        EntrarBean entrarBean) {

            this.googleBooksService = googleBooksService;
            this.recomendacaoService = recomendacaoService;
            this.itemEstantesService = itemEstantesService;
            this.entrarBean = entrarBean;
        }

    public String pesquisar() {
        return "/view/html/livro/buscar.xhtml?faces-redirect=true&includeViewParams=true";
    }

    /** Executada ao abrir buscar.xhtml (preRenderView). */
    public void carregarResultados(ComponentSystemEvent event) {

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto.getResponseComplete()
                || contexto.isPostback()
                || termo == null
                || termo.isBlank()) {
                return;
            }

        try {
            // 1. Pesquisa os livros no Google Books.
            resultados = googleBooksService.buscar(
                termo,
                TipoBusca.de(tipo)
            );

            // 2. Personaliza a ordenação para leitores autenticados.
            if (entrarBean.isLeitor()) {
                
                Integer usuarioId = entrarBean.getIdUsuarioLogado();

                if (usuarioId != null) {

                    resultados = recomendacaoService.ordenarResultados(
                            resultados,
                            usuarioId
                    );
                }
            }

            // 3. Informa que a pesquisa foi realizada.
            pesquisaRealizada = true;

        } catch (IllegalArgumentException | IllegalStateException ex) {

            contexto.addMessage(
                null,
                new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        ex.getMessage(),
                        null
                )
            );
        }
    }


    /**
     * Executada ao abrir livro.xhtml (preRenderView).
     *
     * Também roda quando o formulário da resenha é enviado e volta com erro
     * (ex.: resenha vazia), para a página continuar mostrando a sinopse.
     * Não roda nas requisições AJAX do "Classificar", que só atualizam um trecho da tela.
     */
    public void carregarDetalhes(ComponentSystemEvent event) {

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto.getResponseComplete()
                || contexto.getPartialViewContext().isAjaxRequest()
                || idGoogleSelecionado == null
                || idGoogleSelecionado.isBlank()) {
            return;
        }

        carregarStatusLeitura();

        try {

            detalhesLivro = googleBooksService.buscarPorId(
                    idGoogleSelecionado
            );

            erroDetalhes = null;

            if (detalhesLivro.getTitulo() != null) {
                tituloSelecionado = detalhesLivro.getTitulo();
            }

            if (detalhesLivro.getAutores() != null
                    && !detalhesLivro.getAutores().isBlank()
                    && !detalhesLivro.getAutores().equals("Autor desconhecido")) {
                autoresSelecionados = detalhesLivro.getAutores();
            }

            if (detalhesLivro.getAnoPublicacao() != null
                    && !detalhesLivro.getAnoPublicacao().equals("—")) {
                anoSelecionado = detalhesLivro.getAnoPublicacao();
            }

            if (detalhesLivro.getUrlCapa() != null
                    && !detalhesLivro.getUrlCapa().isBlank()) {
                urlCapaSelecionada = detalhesLivro.getUrlCapa();
            }

        } catch (IllegalArgumentException | IllegalStateException ex) {

            erroDetalhes = ex.getMessage();

            contexto.addMessage(
                    null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_WARN,
                            erroDetalhes,
                            null
                    )
            );
        }
    }


    public void livroSelecionado(ComponentSystemEvent event){}

    /** Lê da estante do leitor o status atual deste livro (Quero ler, Lendo...). */
    private void carregarStatusLeitura() {

        if (!entrarBean.isLeitor()) {
            return;
        }

        try {
            statusLeitura = itemEstantesService
                    .buscarStatusLivro(entrarBean.getIdUsuarioLogado(), idGoogleSelecionado)
                    .orElse(null);
        } catch (IllegalArgumentException ex) {
            statusLeitura = null;
        }
    }

    /**
     * Chamado via AJAX quando o leitor muda a opção "Classificar".
     * Salva (ou remove) o livro na estante do leitor: é a relação leitor-livro (ItemEstantes).
     */
    public void classificar() {

        try {

            if (statusLeitura == null) {
                itemEstantesService.removerLivro(
                        entrarBean.getIdUsuarioLogado(),
                        idGoogleSelecionado
                );
                mensagemStatus = "Livro removido da sua estante.";
            } else {
                itemEstantesService.classificarLivro(
                        entrarBean.getIdUsuarioLogado(),
                        montarLivroSelecionado(),
                        statusLeitura
                );
                mensagemStatus = "Salvo na estante como \"" + statusLeitura.getRotulo() + "\".";
            }

        } catch (IllegalArgumentException ex) {
            mensagemStatus = ex.getMessage();
        }
    }

    /** Junta os dados do livro aberto na tela para salvá-lo no banco local. */
    public LivroBuscaDTO montarLivroSelecionado() {
        return new LivroBuscaDTO(
                idGoogleSelecionado,
                tituloSelecionado,
                autoresSelecionados,
                anoSelecionado,
                urlCapaSelecionada,
                List.of()
        );
    }

    public StatusLeituras getStatusLeitura() { return statusLeitura; }
    public void setStatusLeitura(StatusLeituras statusLeitura) { this.statusLeitura = statusLeitura; }
    public StatusLeituras[] getStatusOpcoes() { return StatusLeituras.values(); }
    public String getMensagemStatus() { return mensagemStatus; }

    public String getTermo() { return termo; }
    public void setTermo(String termo) { this.termo = termo == null ? null : termo.trim(); }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = TipoBusca.de(tipo).name(); }
    public TipoBusca[] getTipos() { return TipoBusca.values(); }
    public List<LivroBuscaDTO> getResultados() { return resultados; }
    public boolean isPesquisaRealizada() { return pesquisaRealizada; }
    public boolean isSemResultados() { return pesquisaRealizada && resultados.isEmpty(); }


    public String getIdGoogleSelecionado() {
        return idGoogleSelecionado;
    }

    public void setIdGoogleSelecionado(String idGoogleSelecionado) {
        this.idGoogleSelecionado = idGoogleSelecionado;
    }

    public String getTituloSelecionado() {
        return tituloSelecionado;
    }

    public void setTituloSelecionado(String tituloSelecionado) {
        this.tituloSelecionado = tituloSelecionado;
    }

    public String getAutoresSelecionados() {
        return autoresSelecionados;
    }

    public void setAutoresSelecionados(String autoresSelecionados) {
        this.autoresSelecionados = autoresSelecionados;
    }

    public String getAnoSelecionado() {
        return anoSelecionado;
    }

    public void setAnoSelecionado(String anoSelecionado) {
        this.anoSelecionado = anoSelecionado;
    }

    public String getUrlCapaSelecionada() {
        return urlCapaSelecionada;
    }

    public void setUrlCapaSelecionada(String urlCapaSelecionada) {
        this.urlCapaSelecionada = urlCapaSelecionada;
    }

    public boolean isPossuiCapaSelecionada() {
        return urlCapaSelecionada != null
                && !urlCapaSelecionada.isBlank();
    }   

    public LivroDetalheDTO getDetalhesLivro() {
        return detalhesLivro;
    }

    public String getErroDetalhes() {
        return erroDetalhes;
    }
}

