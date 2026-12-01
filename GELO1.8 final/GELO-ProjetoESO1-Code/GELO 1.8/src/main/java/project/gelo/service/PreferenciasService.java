
package project.gelo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import project.gelo.dto.PreferenciasDTO;
import project.gelo.model.GeneroLivro;
import project.gelo.model.Preferencias;
import project.gelo.model.TipoUsuario;
import project.gelo.model.Usuario;

import project.gelo.repository.PreferenciasRepository;
import project.gelo.repository.UsuarioRepository;

import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class PreferenciasService {

    private static final int LIMITE_GENEROS = 3;

    private final PreferenciasRepository preferenciasRepository;
    private final UsuarioRepository usuarioRepository;

    public PreferenciasService(
            PreferenciasRepository preferenciasRepository,
            UsuarioRepository usuarioRepository) {

        this.preferenciasRepository = preferenciasRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public PreferenciasDTO obterOuCriar(Integer usuarioId) {

        Usuario usuario = obterLeitor(usuarioId);

        Preferencias preferencias = preferenciasRepository
                .findByUsuario_Id(usuarioId)
                .orElseGet(() -> {

                    Preferencias novas = new Preferencias();

                    usuario.setPreferencias(novas);

                    return preferenciasRepository.save(novas);
                });

        return PreferenciasDTO.from(preferencias);
    }

    public PreferenciasDTO salvar(
            Integer usuarioId,
            Set<GeneroLivro> generosFavoritos,
            Set<GeneroLivro> generosEvitar) {

        Set<GeneroLivro> favoritos = validarGeneros(
                generosFavoritos, "favoritos"
        );

        Set<GeneroLivro> evitar = validarGeneros(
                generosEvitar, "gêneros a evitar"
        );

        Set<GeneroLivro> conflitantes = new HashSet<>(favoritos);
        conflitantes.retainAll(evitar);

        if (!conflitantes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Um mesmo gênero não pode ser favorito e indesejado."
            );
        }

        Usuario usuario = obterLeitor(usuarioId);

        Preferencias preferencias = preferenciasRepository
                .findByUsuario_Id(usuarioId)
                .orElseGet(() -> {
                    Preferencias novas = new Preferencias();
                    usuario.setPreferencias(novas);
                    return novas;
                });

        // Atualiza os gêneros favoritos.
        preferencias.getGenerosFavoritos().clear();
        preferencias.getGenerosFavoritos().addAll(favoritos);

        // Atualiza os gêneros que o leitor deseja evitar.
        preferencias.getGenerosEvitar().clear();
        preferencias.getGenerosEvitar().addAll(evitar);

        Preferencias salva = preferenciasRepository.save(preferencias);

        return PreferenciasDTO.from(salva);
    }

    private Set<GeneroLivro> validarGeneros(
            Set<GeneroLivro> generos,
            String descricao) {

        Set<GeneroLivro> resultado = generos == null
                ? new HashSet<>()
                : new HashSet<>(generos);

        if (resultado.contains(null)) {
            throw new IllegalArgumentException(
                    "Existe uma seleção inválida em " + descricao + "."
            );
        }

        if (resultado.size() > LIMITE_GENEROS) {
            throw new IllegalArgumentException(
                    "Você pode selecionar no máximo 3 " + descricao + "."
            );
        }

        return resultado;
    }

    private Usuario obterLeitor(Integer usuarioId) {

        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "Usuário não identificado. Faça login novamente."
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "A conta selecionada não foi encontrada."
                ));

        if (usuario.getTipoUsuario() != TipoUsuario.LEITOR) {
            throw new IllegalArgumentException(
                    "A personalização de preferências está disponível apenas para leitores."
            );
        }

        return usuario;
    }
}
