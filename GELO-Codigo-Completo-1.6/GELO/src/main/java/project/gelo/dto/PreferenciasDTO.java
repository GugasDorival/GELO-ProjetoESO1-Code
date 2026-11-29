
package project.gelo.dto;

import project.gelo.model.GeneroLivro;
import project.gelo.model.Preferencias;

import java.util.Set;

/**
 * Dados das preferências literárias para utilização
 * nas telas do sistema.
 */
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

    // Getters necessários para as expressões EL do JSF.
    public Set<GeneroLivro> getGenerosFavoritos() {
        return generosFavoritos;
    }

    public Set<GeneroLivro> getGenerosEvitar() {
        return generosEvitar;
    }

    /**
     * Converte a entidade JPA em DTO.
     */
    public static PreferenciasDTO from(Preferencias preferencias) {
        return new PreferenciasDTO(
                preferencias.getGenerosFavoritos(),
                preferencias.getGenerosEvitar()
        );
    }
}
