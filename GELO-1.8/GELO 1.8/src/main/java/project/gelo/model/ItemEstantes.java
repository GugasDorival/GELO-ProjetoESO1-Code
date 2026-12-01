
package project.gelo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Representa um livro presente na estante de um usuário.
 *
 * Armazena o vínculo entre o usuário e o livro,
 * além do status de leitura escolhido pelo leitor.
 */
@Entity
@Table(
    name = "item_estantes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_item_estantes_usuario_livro",
            columnNames = {"usuario_id", "livro_id"}
        )
    }
)
public class ItemEstantes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_leituras", nullable = false, length = 20)
    private StatusLeituras statusLeituras;

    public ItemEstantes() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public StatusLeituras getStatusLeituras() {
        return statusLeituras;
    }

    public void setStatusLeituras(StatusLeituras statusLeituras) {
        this.statusLeituras = statusLeituras;
    }
}
