
package project.gelo.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa os detalhes completos de um livro
 * retornados pela API Google Books.
 */
public record LivroDetalheDTO(
        String idGoogle,
        String titulo,
        String autores,
        String anoPublicacao,
        String urlCapa,
        String sinopse,
        String editora,
        Integer quantidadePaginas,
        String idioma,
        List<String> categorias
) {

    public LivroDetalheDTO {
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

    public String getSinopse() {
        return sinopse;
    }

    public String getEditora() {
        return editora;
    }

    public Integer getQuantidadePaginas() {
        return quantidadePaginas;
    }

    public String getIdioma() {
        return idioma;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    public boolean isPossuiSinopse() {
        return sinopse != null && !sinopse.isBlank();
    }

    /** Linha com editora, páginas e idioma, ex.: "Editora: Rocco · 320 páginas · Idioma: pt". */
    public String getInformacoesExtras() {

        List<String> partes = new ArrayList<>();

        if (editora != null && !editora.isBlank()) {
            partes.add("Editora: " + editora);
        }
        if (quantidadePaginas != null && quantidadePaginas > 0) {
            partes.add(quantidadePaginas + " páginas");
        }
        if (idioma != null && !idioma.isBlank()) {
            partes.add("Idioma: " + idioma);
        }

        return String.join(" · ", partes);
    }
}
