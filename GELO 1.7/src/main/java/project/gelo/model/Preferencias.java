
package project.gelo.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "preferencias")
public class Preferencias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "preferencias_generos_favoritos",
            joinColumns = @JoinColumn(name = "preferencias_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "genero", nullable = false, length = 40)
    private Set<GeneroLivro> generosFavoritos = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "preferencias_generos_evitar",
            joinColumns = @JoinColumn(name = "preferencias_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "genero", nullable = false, length = 40)
    private Set<GeneroLivro> generosEvitar = new HashSet<>();

    public Preferencias() {
    }

    public Integer getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Set<GeneroLivro> getGenerosFavoritos() {
        return generosFavoritos;
    }

    public Set<GeneroLivro> getGenerosEvitar() {
        return generosEvitar;
    }
}
