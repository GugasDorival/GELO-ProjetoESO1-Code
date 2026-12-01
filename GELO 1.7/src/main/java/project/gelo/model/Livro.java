package project.gelo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Livro {

    @Id
    private String idGoogle;

    private String titulo;
    private String autor;
    private String anoPublicacao;
    private String urlCapa;

    /** Relação livro ← análise: todas as resenhas escritas sobre este livro. */
    @OneToMany(mappedBy = "livro")
    private List<Analise> analises = new ArrayList<>();

    /** Relação livro ← leitor: em quais estantes (de quais leitores) este livro está. */
    @OneToMany(mappedBy = "livro")
    private List<ItemEstantes> itensEstante = new ArrayList<>();

    public String getIdGoogle() {
        return idGoogle;
    }
    public void setIdGoogle(String idGoogle) {
        this.idGoogle = idGoogle;
    }

    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }
    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getAnoPublicacao() {
        return anoPublicacao;
    }
    public void setAnoPublicacao(String anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public String getUrlCapa() {
        return urlCapa;
    }
    public void setUrlCapa(String urlCapa) {
        this.urlCapa = urlCapa;
    }

    public List<Analise> getAnalises() {
        return analises;
    }

    public List<ItemEstantes> getItensEstante() {
        return itensEstante;
    }
}
