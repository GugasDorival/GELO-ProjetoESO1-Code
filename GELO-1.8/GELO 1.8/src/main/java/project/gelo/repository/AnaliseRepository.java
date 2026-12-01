package project.gelo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import project.gelo.model.Analise;

import java.util.List;
import java.util.Optional;

public interface AnaliseRepository extends JpaRepository<Analise, Integer> {

    Optional<Analise> findByUsuario_IdAndLivro_IdGoogle(Integer usuarioId, String idGoogle);
    @Query("""
            select a from Analise a
            join fetch a.usuario
            where a.livro.idGoogle = :idGoogle
            order by a.dataPublicacao desc
            """)
    List<Analise> listarPorLivro(@Param("idGoogle") String idGoogle);

    @Query("select avg(a.nota) from Analise a where a.livro.idGoogle = :idGoogle and a.nota is not null")
    Double calcularMediaNotas(@Param("idGoogle") String idGoogle);

    @Query("""
        select a from Analise a
        join fetch a.usuario
        join fetch a.livro
        order by a.dataPublicacao desc
        """)
    List<Analise> listarTodas();
}
