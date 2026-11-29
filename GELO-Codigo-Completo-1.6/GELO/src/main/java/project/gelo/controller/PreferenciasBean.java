
package project.gelo.controller;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import project.gelo.dto.PreferenciasDTO;
import project.gelo.model.GeneroLivro;
import project.gelo.service.PreferenciasService;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Controlador responsável pela interação entre a tela
 * de preferências e as regras de negócio do sistema.
 */
@Component("preferenciasBean")
@Scope(
        value = WebApplicationContext.SCOPE_REQUEST,
        proxyMode = ScopedProxyMode.TARGET_CLASS
)
public class PreferenciasBean {

    private final PreferenciasService preferenciasService;
    private final EntrarBean entrarBean;

    private Set<GeneroLivro> generosFavoritos = new HashSet<>();
    private Set<GeneroLivro> generosEvitar = new HashSet<>();

    public PreferenciasBean(
            PreferenciasService preferenciasService,
            EntrarBean entrarBean) {

        this.preferenciasService = preferenciasService;
        this.entrarBean = entrarBean;
    }

    /**
     * Carrega as preferências do leitor ao abrir a página.
     */
    public void carregar(ComponentSystemEvent event) {

        FacesContext contexto = FacesContext.getCurrentInstance();

        if (contexto.getResponseComplete() || contexto.isPostback()) {
            return;
        }

        // Somente leitores podem acessar esta funcionalidade.
        if (!entrarBean.isLeitor()) {
            redirecionarPerfil();
            return;
        }

        try {

            PreferenciasDTO preferencias = preferenciasService.obterOuCriar(
                    entrarBean.getIdUsuarioLogado()
            );

            generosFavoritos = new HashSet<>(
                    preferencias.getGenerosFavoritos()
            );

            generosEvitar = new HashSet<>(
                    preferencias.getGenerosEvitar()
            );

        } catch (IllegalArgumentException ex) {

            adicionarMensagem(
                    FacesMessage.SEVERITY_ERROR,
                    ex.getMessage()
            );
        }
    }

    /**
     * Salva as preferências selecionadas pelo leitor.
     */
    public String salvar() {

        try {

            PreferenciasDTO preferencias = preferenciasService.salvar(
                    entrarBean.getIdUsuarioLogado(),
                    generosFavoritos,
                    generosEvitar
            );

            // Atualiza os valores apresentados na tela.
            generosFavoritos = new HashSet<>(
                    preferencias.getGenerosFavoritos()
            );

            generosEvitar = new HashSet<>(
                    preferencias.getGenerosEvitar()
            );

            adicionarMensagem(
                    FacesMessage.SEVERITY_INFO,
                    "Suas preferências foram salvas com sucesso!"
            );

        } catch (IllegalArgumentException ex) {

            adicionarMensagem(
                    FacesMessage.SEVERITY_ERROR,
                    ex.getMessage()
            );
        }

        return null;
    }

    /**
     * Disponibiliza todos os gêneros cadastrados no enum.
     */
    public GeneroLivro[] getGenerosDisponiveis() {
        return GeneroLivro.values();
    }

    /**
     * Redireciona contas sem permissão para a página inicial.
     */
    private void redirecionarPerfil() {

        FacesContext contexto = FacesContext.getCurrentInstance();

        String destino = contexto.getExternalContext()
                .getRequestContextPath()
                + "/view/html/usuario/perfil.xhtml";

        try {

            contexto.getExternalContext().redirect(destino);
            contexto.responseComplete();

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Não foi possível redirecionar a página.",
                    ex
            );
        }
    }

    private void adicionarMensagem(
            FacesMessage.Severity severidade,
            String texto) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severidade, texto, null)
        );
    }

    public Set<GeneroLivro> getGenerosFavoritos() {
        return generosFavoritos;
    }

    public void setGenerosFavoritos(Set<GeneroLivro> generosFavoritos) {
        this.generosFavoritos = generosFavoritos == null
                ? new HashSet<>()
                : new HashSet<>(generosFavoritos);
    }

    public Set<GeneroLivro> getGenerosEvitar() {
        return generosEvitar;
    }

    public void setGenerosEvitar(Set<GeneroLivro> generosEvitar) {
        this.generosEvitar = generosEvitar == null
                ? new HashSet<>()
                : new HashSet<>(generosEvitar);
    }
}
