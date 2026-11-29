
package project.gelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.gelo.model.Preferencias;

import java.util.Optional;

/**
 * Repositório responsável pelo acesso às preferências
 * personalizadas dos usuários.
 */
public interface PreferenciasRepository
        extends JpaRepository<Preferencias, Integer> {

    /**
     * Busca as preferências vinculadas ao ID de um usuário.
     */
    Optional<Preferencias> findByUsuario_Id(Integer usuarioId);

    /**
     * Verifica se determinado usuário já possui preferências cadastradas.
     */
    boolean existsByUsuario_Id(Integer usuarioId);
}
