
package project.gelo.model;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Gêneros disponíveis para personalização das preferências
 * e classificação dos livros retornados pelo Google Books.
 */
public enum GeneroLivro {

    FANTASIA("Fantasia", "fantasy", "fantasia"),

    ROMANCE("Romance", "romance"),

    FICCAO_CIENTIFICA("Ficção científica",
            "science fiction", "sci fi", "ficcao cientifica"),

    TERROR("Terror", "horror", "terror"),

    MISTERIO("Mistério", "mystery", "misterio"),

    SUSPENSE("Suspense", "thriller", "suspense"),

    AVENTURA("Aventura", "adventure", "aventura"),

    DRAMA("Drama", "drama"),

    BIOGRAFIA("Biografia",
            "biography", "biographical", "biografia"),

    HISTORIA("História",
            "history", "historical", "historia"),

    POESIA("Poesia", "poetry", "poesia"),

    LITERATURA_CLASSICA("Literatura clássica",
            "classics", "classic literature", "literatura classica");

    private final String rotulo;
    private final List<String> termosReconhecidos;

    GeneroLivro(String rotulo, String... termosReconhecidos) {
        this.rotulo = rotulo;
        this.termosReconhecidos = List.of(termosReconhecidos);
    }

    public String getRotulo() {
        return rotulo;
    }

    /**
     * Verifica se uma categoria retornada pelo Google Books
     * corresponde a este gênero.
     */
    public boolean correspondeA(String categoria) {

        if (categoria == null || categoria.isBlank()) {
            return false;
        }

        String categoriaNormalizada = normalizar(categoria);

        return termosReconhecidos.stream()
                .map(GeneroLivro::normalizar)
                .anyMatch(categoriaNormalizada::contains);
    }

    private static String normalizar(String texto) {

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }
}
