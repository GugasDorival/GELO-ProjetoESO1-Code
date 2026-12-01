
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
@Scope(
        value = WebApplicationContext.SCOPE_REQUEST,
        proxyMode = ScopedProxyMode.TARGET_CLASS
)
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

    // Dados exibidos na página do livro.
    private List<AnaliseDTO> analises = new ArrayList<>();
    private AnaliseDTO minhaAnalise;
    private Double media;

    // Dados utilizados na tela de gerenciamento administrativo.
    private List<AnaliseDTO> todasAnalises = new ArrayList<>();
    private String motivoExclusao;

    // Controlam o carregamento dos dados durante a requisição atual.
    private boolean dadosLivroCarregados;
    private boolean todasAnalisesCarregadas;

    public AnaliseBean(
            AnaliseService analiseService,
            LivroBean livroBean,
            EntrarBean entrarBean) {

        this.analiseService = analiseService;
        this.livroBean = livroBean;
        this.entrarBean = entrarBean;
    }

    /*
     * ==========================================================
     * CARREGAMENTO DAS ANÁLISES DA PÁGINA DO LIVRO
     * ==========================================================
     */

    /**
     * Executada pelo preRenderView de livro.xhtml.
     */
    public void carregar(ComponentSystemEvent event) {
        carregarDadosDoLivroSeNecessario();
    }

    /**
     * Carrega as análises, a média e a análise do leitor logado.
     *
     * O carregamento também pode ser iniciado pelos getters,
     * pois o bean possui escopo de requisição.
     */
    private void carregarDadosDoLivroSeNecessario() {

        if (dadosLivroCarregados) {
            return;
        }

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto == null || contexto.getResponseComplete()) {
            return;
        }

        String idGoogle = obterIdGoogleSelecionado();

        if (idGoogle == null || idGoogle.isBlank()) {
            return;
        }

        // Busca todas as análises publicadas para o livro.
        analises = analiseService.listarPorLivro(idGoogle);

        // Calcula a média das notas.
        media = analiseService.calcularMedia(idGoogle);

        // Busca também a análise do leitor autenticado.
        if (entrarBean.isLeitor()) {

            minhaAnalise = analiseService
                    .buscarDoLeitor(
                            entrarBean.getIdUsuarioLogado(),
                            idGoogle
                    )
                    .orElse(null);

            // Preenche o formulário somente ao abrir a página,
            // sem sobrescrever os dados enviados em um postback.
            if (!contexto.isPostback() && minhaAnalise != null) {
                textoResenha = minhaAnalise.texto();
                nota = minhaAnalise.nota();
            }
        }

        dadosLivroCarregados = true;
    }

    /**
     * Obtém o identificador do livro selecionado.
     *
     * Também consulta o parâmetro da URL como alternativa,
     * caso o LivroBean ainda não tenha recebido o valor.
     */
    private String obterIdGoogleSelecionado() {

        String idGoogle = livroBean.getIdGoogleSelecionado();

        if (idGoogle == null || idGoogle.isBlank()) {

            FacesContext contexto = FacesContext.getCurrentInstance();

            if (contexto != null) {
                idGoogle = contexto.getExternalContext()
                        .getRequestParameterMap()
                        .get("idGoogle");
            }
        }

        if (idGoogle != null && !idGoogle.isBlank()) {
            livroBean.setIdGoogleSelecionado(idGoogle.trim());
            return idGoogle.trim();
        }

        return null;
    }

    /*
     * ==========================================================
     * PUBLICAR OU ATUALIZAR ANÁLISE
     * ==========================================================
     */

    public String publicar() {

        nota = lerNotaEnviada();

        try {

            String idGoogle = obterIdGoogleSelecionado();

            if (idGoogle == null || idGoogle.isBlank()) {
                throw new IllegalArgumentException(
                        "Não foi possível identificar o livro selecionado."
                );
            }

            boolean jaExistia = analiseService
                    .buscarDoLeitor(
                            entrarBean.getIdUsuarioLogado(),
                            idGoogle
                    )
                    .isPresent();

            analiseService.publicar(
                    entrarBean.getIdUsuarioLogado(),
                    livroBean.montarLivroSelecionado(),
                    nota,
                    textoResenha
            );

            mensagemAposRedirecionar(
                    jaExistia
                            ? "Sua resenha foi atualizada."
                            : "Sua resenha foi publicada!"
            );

            return PAGINA_LIVRO;

        } catch (IllegalArgumentException ex) {

            mensagem(
                    FacesMessage.SEVERITY_ERROR,
                    ex.getMessage()
            );

            return null;
        }
    }

    /*
     * ==========================================================
     * EXCLUIR ANÁLISE DO PRÓPRIO LEITOR
     * ==========================================================
     */

    public String excluir() {

        try {

            String idGoogle = obterIdGoogleSelecionado();

            if (idGoogle == null || idGoogle.isBlank()) {
                throw new IllegalArgumentException(
                        "Não foi possível identificar o livro selecionado."
                );
            }

            analiseService.excluir(
                    entrarBean.getIdUsuarioLogado(),
                    idGoogle
            );

            mensagemAposRedirecionar(
                    "Sua resenha foi excluída."
            );

            return PAGINA_LIVRO;

        } catch (IllegalArgumentException ex) {

            mensagem(
                    FacesMessage.SEVERITY_ERROR,
                    ex.getMessage()
            );

            return null;
        }
    }

    /*
     * ==========================================================
     * GERENCIAMENTO ADMINISTRATIVO
     * ==========================================================
     */

    /**
     * Executada pelo preRenderView da página gerenciar-analises.xhtml.
     */
    public void carregarTodas(ComponentSystemEvent event) {
        carregarTodasSeNecessario();
    }

    /**
     * Carrega todas as análises para o administrador.
     *
     * Também pode ser chamado pelo getter da tabela durante
     * o processamento de uma requisição de exclusão.
     */
    private void carregarTodasSeNecessario() {

        if (todasAnalisesCarregadas) {
            return;
        }

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto == null || contexto.getResponseComplete()) {
            return;
        }

        if (entrarBean.isAdministrador()) {
            todasAnalises = analiseService.listarTodas();
        } else {
            todasAnalises = new ArrayList<>();
        }

        todasAnalisesCarregadas = true;
    }

    /**
     * Exclui uma análise selecionada pelo administrador.
     */
    public String excluirComoAdministrador(Integer analiseId) {

        if (!entrarBean.isAdministrador()) {

            mensagem(
                    FacesMessage.SEVERITY_ERROR,
                    "Acesso permitido somente a administradores."
            );

            return null;
        }

        if (motivoExclusao == null || motivoExclusao.isBlank()) {

            mensagem(
                    FacesMessage.SEVERITY_ERROR,
                    "Informe o motivo da exclusão."
            );

            return null;
        }

        try {

            String motivo = motivoExclusao.trim();

            analiseService.excluirComoAdministrador(
                    entrarBean.getIdUsuarioLogado(),
                    analiseId
            );

            // Atualiza a tabela depois da exclusão.
            todasAnalises = analiseService.listarTodas();
            todasAnalisesCarregadas = true;

            mensagem(
                    FacesMessage.SEVERITY_INFO,
                    "Análise excluída. Motivo informado: " + motivo
            );

            // Limpa o campo do formulário.
            motivoExclusao = null;

        } catch (IllegalArgumentException ex) {

            mensagem(
                    FacesMessage.SEVERITY_ERROR,
                    ex.getMessage()
            );
        }

        return null;
    }

    /*
     * ==========================================================
     * LEITURA DA NOTA ENVIADA PELO FORMULÁRIO
     * ==========================================================
     */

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

    /*
     * ==========================================================
     * MENSAGENS DO SISTEMA
     * ==========================================================
     */

    private void mensagemAposRedirecionar(String texto) {

        FacesContext.getCurrentInstance()
                .getExternalContext()
                .getFlash()
                .setKeepMessages(true);

        mensagem(
                FacesMessage.SEVERITY_INFO,
                texto
        );
    }

    private void mensagem(
            FacesMessage.Severity severidade,
            String texto) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severidade, texto, null)
        );
    }

    /*
     * ==========================================================
     * GETTERS E SETTERS
     * ==========================================================
     */

    public String getTextoResenha() {
        return textoResenha;
    }

    public void setTextoResenha(String textoResenha) {
        this.textoResenha = textoResenha;
    }

    public Integer getNota() {
        carregarDadosDoLivroSeNecessario();
        return nota;
    }

    public List<Integer> getOpcoesEstrela() {
        return List.of(5, 4, 3, 2, 1);
    }

    public List<AnaliseDTO> getAnalises() {
        carregarDadosDoLivroSeNecessario();
        return analises;
    }

    public boolean isPossuiAnalises() {
        carregarDadosDoLivroSeNecessario();
        return !analises.isEmpty();
    }

    public int getQuantidadeAnalises() {
        carregarDadosDoLivroSeNecessario();
        return analises.size();
    }

    public AnaliseDTO getMinhaAnalise() {
        carregarDadosDoLivroSeNecessario();
        return minhaAnalise;
    }

    public boolean isJaPublicou() {
        carregarDadosDoLivroSeNecessario();
        return minhaAnalise != null;
    }

    public int getTamanhoMaximoTexto() {
        return Analise.TAMANHO_MAXIMO_TEXTO;
    }

    public boolean isPossuiMedia() {
        carregarDadosDoLivroSeNecessario();
        return media != null;
    }

    public String getMediaFormatada() {

        carregarDadosDoLivroSeNecessario();

        return media == null
                ? ""
                : String.format(
                        Locale.forLanguageTag("pt-BR"),
                        "%.1f",
                        media
                );
    }

    public String getMediaEstrelas() {

        carregarDadosDoLivroSeNecessario();

        if (media == null) {
            return "";
        }

        int cheias = (int) Math.round(media);

        return "★".repeat(cheias)
                + "☆".repeat(5 - cheias);
    }

    public List<AnaliseDTO> getTodasAnalises() {
        carregarTodasSeNecessario();
        return todasAnalises;
    }

    public String getMotivoExclusao() {
        return motivoExclusao;
    }

    public void setMotivoExclusao(String motivoExclusao) {
        this.motivoExclusao = motivoExclusao;
    }
}
