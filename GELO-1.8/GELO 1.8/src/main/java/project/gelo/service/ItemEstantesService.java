
package project.gelo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import project.gelo.dto.LivroBuscaDTO;
import project.gelo.model.ItemEstantes;
import project.gelo.model.Livro;
import project.gelo.model.StatusLeituras;
import project.gelo.model.TipoUsuario;
import project.gelo.model.Usuario;
import project.gelo.repository.ItemEstantesRepository;
import project.gelo.repository.UsuarioRepository;

/**
 * Serviço responsável pelas regras de negócio
 * relacionadas à estante pessoal dos leitores.
 */
@Service
@Transactional
public class ItemEstantesService {

    private final ItemEstantesRepository itemEstantesRepository;
    private final LivroService livroService;
    private final UsuarioRepository usuarioRepository;

    public ItemEstantesService(
            ItemEstantesRepository itemEstantesRepository,
            LivroService livroService,
            UsuarioRepository usuarioRepository) {

        this.itemEstantesRepository = itemEstantesRepository;
        this.livroService = livroService;
        this.usuarioRepository = usuarioRepository;
    }

    public ItemEstantes classificarLivro(
            Integer usuarioId,
            LivroBuscaDTO livroDTO,
            StatusLeituras status) {

        Usuario usuario = obterLeitor(usuarioId);

        if (status == null) {
            throw new IllegalArgumentException(
                    "Selecione um status de leitura."
            );
        }

        Livro livro = livroService.obterOuSalvar(livroDTO);
        ItemEstantes item = itemEstantesRepository
                .findByUsuario_IdAndLivro_IdGoogle(
                        usuarioId, livro.getIdGoogle()
                )
                .orElseGet(ItemEstantes::new);

        item.setUsuario(usuario);
        item.setLivro(livro);
        item.setStatusLeituras(status);

        return itemEstantesRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<ItemEstantes> listarEstante(Integer usuarioId) {

        obterLeitor(usuarioId);

        return itemEstantesRepository
                .findAllByUsuario_IdOrderByLivro_TituloAsc(usuarioId);
    }

    @Transactional(readOnly = true)
    public Optional<StatusLeituras> buscarStatusLivro(
            Integer usuarioId,
            String idGoogle) {

        obterLeitor(usuarioId);

        if (idGoogle == null || idGoogle.isBlank()) {
            throw new IllegalArgumentException(
                    "Identificador do livro inválido."
            );
        }

        return itemEstantesRepository
                .findByUsuario_IdAndLivro_IdGoogle(
                        usuarioId, idGoogle.trim()
                )
                .map(ItemEstantes::getStatusLeituras);
    }

    /** Tira o livro da estante do leitor (usado quando ele escolhe "Sem classificação"). */
    public void removerLivro(Integer usuarioId, String idGoogle) {

        obterLeitor(usuarioId);

        if (idGoogle == null || idGoogle.isBlank()) {
            throw new IllegalArgumentException(
                    "Identificador do livro inválido."
            );
        }

        itemEstantesRepository
                .findByUsuario_IdAndLivro_IdGoogle(usuarioId, idGoogle.trim())
                .ifPresent(itemEstantesRepository::delete);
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
                    "A estante está disponível apenas para leitores."
            );
        }

        return usuario;
    }
}
