
package project.gelo.dto;

import project.gelo.model.GeneroLivro;
import project.gelo.model.Preferencias;
import java.util.Set;

public record PreferenciasDTO(
        Set<GeneroLivro> generosFavoritos,
        Set<GeneroLivro> generosEvitar
) {

    public PreferenciasDTO {
        generosFavoritos = generosFavoritos == null
                ? Set.of() : Set.copyOf(generosFavoritos);

        generosEvitar = generosEvitar == null
                ? Set.of() : Set.copyOf(generosEvitar);
    }

    public Set<GeneroLivro> getGenerosFavoritos() {
        return generosFavoritos;
    }

    public Set<GeneroLivro> getGenerosEvitar() {
        return generosEvitar;
    }

    public static PreferenciasDTO from(Preferencias preferencias) {
        return new PreferenciasDTO(
                preferencias.getGenerosFavoritos(),
                preferencias.getGenerosEvitar()
        );
    }
}
