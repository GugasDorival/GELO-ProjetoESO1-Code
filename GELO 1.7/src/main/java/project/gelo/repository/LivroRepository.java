
package project.gelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.gelo.model.Livro;

public interface LivroRepository extends JpaRepository<Livro, String> {
}
