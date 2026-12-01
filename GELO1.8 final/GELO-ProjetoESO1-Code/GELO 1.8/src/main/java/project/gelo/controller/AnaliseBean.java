package project.gelo.controller;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;
import project.gelo.dto.AnaliseDTO;
import project.gelo.model.Analise;
import project.gelo.service.AnaliseService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


@Component("analiseBean")
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class AnaliseBean {

    private static final String PARAMETRO_NOTA = "notaEstrela";
    private static final String PAGINA_LIVRO =
            "/view/html/livro/livro.xhtml?faces-redirect=true&includeViewParams=true";

    private final AnaliseService analiseService;
    private final LivroBean livroBean;
    private final EntrarBean entrarBean;

    // Formulário "Faça sua resenha".
    private String textoResenha;
    private Integer nota;

    // Dados exibidos na página.
    private List<AnaliseDTO> analises = new ArrayList<>();
    private AnaliseDTO minhaAnalise;
    private Double media;

    public AnaliseBean(
            AnaliseService analiseService,
            LivroBean livroBean,
            EntrarBean entrarBean) {

        this.analiseService = analiseService;
        this.livroBean = livroBean;
        this.entrarBean = entrarBean;
    }

    /** Executada ao abrir livro.xhtml (preRenderView): carrega as resenhas do livro. */
    public void carregar(ComponentSystemEvent event) {

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto.getResponseComplete()
                || contexto.getPartialViewContext().isAjaxRequest()) {
            return;
        }

        String idGoogle = livroBean.getIdGoogleSelecionado();

        analises = analiseService.listarPorLivro(idGoogle);
        media = analiseService.calcularMedia(idGoogle);

        if (entrarBean.isLeitor()) {
            minhaAnalise = analiseService
                    .buscarDoLeitor(entrarBean.getIdUsuarioLogado(), idGoogle)
                    .orElse(null);

            if (!contexto.isPostback() && minhaAnalise != null) {
                textoResenha = minhaAnalise.texto();
                nota = minhaAnalise.nota();
            }
        }
    }


    public String publicar() {

        nota = lerNotaEnviada();

        try {
            boolean jaExistia = analiseService
                    .buscarDoLeitor(entrarBean.getIdUsuarioLogado(), livroBean.getIdGoogleSelecionado())
                    .isPresent();

            analiseService.publicar(
                    entrarBean.getIdUsuarioLogado(),
                    livroBean.montarLivroSelecionado(),
                    nota,
                    textoResenha
            );

            mensagemAposRedirecionar(jaExistia
                    ? "Sua resenha foi atualizada."
                    : "Sua resenha foi publicada!");

            return PAGINA_LIVRO;

        } catch (IllegalArgumentException ex) {
            mensagem(FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return null;
        }
    }

    public String excluir() {

        try {
            analiseService.excluir(
                    entrarBean.getIdUsuarioLogado(),
                    livroBean.getIdGoogleSelecionado()
            );

            mensagemAposRedirecionar("Sua resenha foi excluída.");
            return PAGINA_LIVRO;

        } catch (IllegalArgumentException ex) {
            mensagem(FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return null;
        }
    }


    /** Exclusão de qualquer resenha, permitida somente a administradores (US03). */
    public String excluirComoAdministrador(Integer analiseId) {

        if (!entrarBean.isAdministrador()) {
            mensagem(FacesMessage.SEVERITY_ERROR, "Acesso permitido somente a administradores.");
            return null;
        }

        try {
            analiseService.excluirComoAdministrador(
                    entrarBean.getIdUsuarioLogado(),
                    analiseId
            );

            mensagemAposRedirecionar("A resenha foi excluída.");
            return PAGINA_LIVRO;

        } catch (IllegalArgumentException ex) {
            mensagem(FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return null;
        }
    }


    private Integer lerNotaEnviada() {

        String valor = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get(PARAMETRO_NOTA);

        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void mensagemAposRedirecionar(String texto) {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        mensagem(FacesMessage.SEVERITY_INFO, texto);
    }

    private void mensagem(FacesMessage.Severity severidade, String texto) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severidade, texto, null));
    }


    public String getTextoResenha() { return textoResenha; }
    public void setTextoResenha(String textoResenha) { this.textoResenha = textoResenha; }
    public Integer getNota() { return nota; }

    public List<Integer> getOpcoesEstrela() { return List.of(5, 4, 3, 2, 1); }

    public List<AnaliseDTO> getAnalises() { return analises; }
    public boolean isPossuiAnalises() { return !analises.isEmpty(); }
    public int getQuantidadeAnalises() { return analises.size(); }

    public AnaliseDTO getMinhaAnalise() { return minhaAnalise; }
    public boolean isJaPublicou() { return minhaAnalise != null; }

    public int getTamanhoMaximoTexto() { return Analise.TAMANHO_MAXIMO_TEXTO; }

    public boolean isPossuiMedia() { return media != null; }

    public String getMediaFormatada() {
        return media == null ? "" : String.format(Locale.forLanguageTag("pt-BR"), "%.1f", media);
    }

    public String getMediaEstrelas() {
        if (media == null) {
            return "";
        }
        int cheias = (int) Math.round(media);
        return "★".repeat(cheias) + "☆".repeat(5 - cheias);
    }
}
