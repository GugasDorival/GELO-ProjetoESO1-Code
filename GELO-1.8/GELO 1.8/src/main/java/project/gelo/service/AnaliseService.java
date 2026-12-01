package project.gelo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.gelo.dto.AnaliseDTO;
import project.gelo.dto.LivroBuscaDTO;
import project.gelo.model.Analise;
import project.gelo.model.Livro;
import project.gelo.model.TipoUsuario;
import project.gelo.model.Usuario;
import project.gelo.repository.AnaliseRepository;
import project.gelo.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AnaliseService {

    private final AnaliseRepository analiseRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroService livroService;

    public AnaliseService(
            AnaliseRepository analiseRepository,
            UsuarioRepository usuarioRepository,
            LivroService livroService) {

        this.analiseRepository = analiseRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroService = livroService;
    }

    /**
     * Publica a resenha do leitor sobre o livro.
     * Se o leitor já tinha uma resenha desse livro, ela é atualizada.
     *
     * @param nota de 1 a 5, ou null para publicar sem nota
     */
    public AnaliseDTO publicar(
            Integer usuarioId,
            LivroBuscaDTO livroDTO,
            Integer nota,
            String texto) {

        Usuario leitor = obterLeitor(usuarioId);
        String textoLimpo = validarTexto(texto);
        validarNota(nota);

        // Garante que o livro exista na tabela "livro" antes de ligar a resenha a ele.
        Livro livro = livroService.obterOuSalvar(livroDTO);

        Analise analise = analiseRepository
                .findByUsuario_IdAndLivro_IdGoogle(usuarioId, livro.getIdGoogle())
                .orElseGet(Analise::new);

        analise.setUsuario(leitor);
        analise.setLivro(livro);
        analise.setTexto(textoLimpo);
        analise.setNota(nota);
        analise.setDataPublicacao(LocalDateTime.now());

        return AnaliseDTO.from(analiseRepository.save(analise));
    }

    @Transactional(readOnly = true)
    public List<AnaliseDTO> listarPorLivro(String idGoogle) {

        if (idGoogle == null || idGoogle.isBlank()) {
            return List.of();
        }

        return analiseRepository.listarPorLivro(idGoogle.trim())
                .stream()
                .map(AnaliseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<AnaliseDTO> buscarDoLeitor(Integer usuarioId, String idGoogle) {

        if (usuarioId == null || idGoogle == null || idGoogle.isBlank()) {
            return Optional.empty();
        }

        return analiseRepository
                .findByUsuario_IdAndLivro_IdGoogle(usuarioId, idGoogle.trim())
                .map(AnaliseDTO::from);
    }

    @Transactional(readOnly = true)
    public Double calcularMedia(String idGoogle) {

        if (idGoogle == null || idGoogle.isBlank()) {
            return null;
        }

        return analiseRepository.calcularMediaNotas(idGoogle.trim());
    }

    @Transactional(readOnly = true)
    public List<AnaliseDTO> listarTodas() {

        return analiseRepository.listarTodas()
                .stream()
                .map(AnaliseDTO::from)
                .toList();
    }

    /**
     * Exclui qualquer análise, desde que a operação seja feita por um administrador.
     */
    public void excluirComoAdministrador(Integer administradorId, Integer analiseId) {

        obterAdministrador(administradorId);

        if (analiseId == null) {
            throw new IllegalArgumentException(
                    "Análise não identificada."
            );
        }

        Analise analise = analiseRepository.findById(analiseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "A análise selecionada não foi encontrada."
                ));

        analiseRepository.delete(analise);
    }

    /**
     * Exclui a análise publicada pelo próprio leitor.
     */
    public void excluir(Integer usuarioId, String idGoogle) {

        obterLeitor(usuarioId);

        Analise analise = analiseRepository
                .findByUsuario_IdAndLivro_IdGoogle(
                        usuarioId,
                        idGoogle == null ? null : idGoogle.trim()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Você ainda não publicou uma resenha deste livro."
                ));

        analiseRepository.delete(analise);
    }

    private String validarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(
                    "Escreva sua resenha antes de publicar."
            );
        }

        String limpo = texto.trim();

        if (limpo.length() > Analise.TAMANHO_MAXIMO_TEXTO) {
            throw new IllegalArgumentException(
                    "A resenha pode ter no máximo "
                            + Analise.TAMANHO_MAXIMO_TEXTO + " caracteres."
            );
        }

        return limpo;
    }

    private void validarNota(Integer nota) {

        if (nota != null && (nota < 1 || nota > 5)) {
            throw new IllegalArgumentException(
                    "A nota deve ser de 1 a 5 estrelas."
            );
        }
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
                    "Somente leitores podem publicar resenhas."
            );
        }

        return usuario;
    }

    private Usuario obterAdministrador(Integer usuarioId) {

        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "Usuário não identificado. Faça login novamente."
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "A conta selecionada não foi encontrada."
                ));

        if (usuario.getTipoUsuario() != TipoUsuario.ADMINISTRADOR) {
            throw new IllegalArgumentException(
                    "Somente administradores podem excluir análises."
            );
        }

        return usuario;
    }
}