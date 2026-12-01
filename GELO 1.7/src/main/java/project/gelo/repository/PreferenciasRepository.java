
package project.gelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.gelo.model.Preferencias;

import java.util.Optional;

public interface PreferenciasRepository
        extends JpaRepository<Preferencias, Integer> {

    Optional<Preferencias> findByUsuario_Id(Integer usuarioId);

    boolean existsByUsuario_Id(Integer usuarioId);
}
