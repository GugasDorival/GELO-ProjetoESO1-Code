
package project.gelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.gelo.model.ItemEstantes;

import java.util.List;
import java.util.Optional;

public interface ItemEstantesRepository
        extends JpaRepository<ItemEstantes, Integer> {

    Optional<ItemEstantes> findByUsuario_IdAndLivro_IdGoogle(
            Integer usuarioId, String idGoogle);

    List<ItemEstantes> findAllByUsuario_IdOrderByLivro_TituloAsc(
            Integer usuarioId);
}
