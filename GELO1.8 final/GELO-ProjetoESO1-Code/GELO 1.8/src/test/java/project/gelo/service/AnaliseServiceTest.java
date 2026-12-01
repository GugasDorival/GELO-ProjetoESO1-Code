
package project.gelo.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import project.gelo.dto.AnaliseDTO;
import project.gelo.dto.LivroBuscaDTO;
import project.gelo.dto.UsuarioDTO;

import java.util.List;

import project.gelo.model.TipoUsuario;
import project.gelo.model.Usuario;
import project.gelo.repository.UsuarioRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite:./target/gelo-analise-teste.db?foreign_keys=on",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "gelo.bootstrap-admin.enabled=false"
})
@Transactional
class AnaliseServiceTest {

    @Autowired
    private AnaliseService analiseService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void deveListarAnalisesPublicadasPorDiferentesLeitores() {

        // 1. Criar os leitores.
        UsuarioDTO maria = usuarioService.criarLeitor(
                "Maria",
                "maria.analise@gmail.com",
                "senha123"
        );

        UsuarioDTO joao = usuarioService.criarLeitor(
                "João",
                "joao.analise@gmail.com",
                "senha123"
        );

        // 2. Criar um terceiro leitor que apenas consultará as análises.
        usuarioService.criarLeitor(
                "Carlos",
                "carlos.analise@gmail.com",
                "senha123"
        );

        // 3. Selecionar o mesmo livro para os dois leitores.
        LivroBuscaDTO livro = new LivroBuscaDTO(
                "dom-casmurro-teste",
                "Dom Casmurro",
                "Machado de Assis",
                "1899",
                null,
                List.of()
        );

        // 4. Maria publica sua análise.
        analiseService.publicar(
                maria.id(),
                livro,
                5,
                "Uma leitura muito interessante."
        );

        // 5. João publica outra análise sobre o mesmo livro.
        analiseService.publicar(
                joao.id(),
                livro,
                4,
                "Uma ótima narrativa."
        );

        // 6. Consultar todas as análises do livro.
        List<AnaliseDTO> analises =
                analiseService.listarPorLivro("dom-casmurro-teste");

        // 7. Verificar se as duas análises foram encontradas.
        assertEquals(2, analises.size());

        assertTrue(analises.stream()
                .anyMatch(a -> a.nomeLeitor().equals("Maria")));

        assertTrue(analises.stream()
                .anyMatch(a -> a.nomeLeitor().equals("João")));
    }

    private static final LivroBuscaDTO LIVRO_EXCLUSAO = new LivroBuscaDTO(
            "livro-exclusao-teste",
            "Memórias Póstumas de Brás Cubas",
            "Machado de Assis",
            "1881",
            null,
            List.of()
    );

    private Integer criarAdministrador(String email) {
        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setEmail(email);
        admin.setSenha("hash-qualquer");
        admin.setTipoUsuario(TipoUsuario.ADMINISTRADOR);
        return usuarioRepository.save(admin).getId();
    }

    @Test
    void administradorDeveExcluirAnaliseDeOutroLeitor() {

        UsuarioDTO maria = usuarioService.criarLeitor(
                "Maria", "maria.exclusao@gmail.com", "senha123");
        Integer adminId = criarAdministrador("admin.exclusao@gmail.com");

        AnaliseDTO publicada = analiseService.publicar(
                maria.id(), LIVRO_EXCLUSAO, 4, "Resenha que será excluída.");

        analiseService.excluirComoAdministrador(adminId, publicada.id());

        assertTrue(analiseService.listarPorLivro("livro-exclusao-teste").isEmpty());
        assertTrue(analiseService.buscarDoLeitor(maria.id(), "livro-exclusao-teste").isEmpty());
    }

    @Test
    void leitorNaoDeveExcluirAnaliseComoAdministrador() {

        UsuarioDTO maria = usuarioService.criarLeitor(
                "Maria", "maria.leitor.exclusao@gmail.com", "senha123");
        UsuarioDTO joao = usuarioService.criarLeitor(
                "João", "joao.leitor.exclusao@gmail.com", "senha123");

        AnaliseDTO publicada = analiseService.publicar(
                maria.id(), LIVRO_EXCLUSAO, 5, "Resenha da Maria.");

        assertThrows(IllegalArgumentException.class,
                () -> analiseService.excluirComoAdministrador(joao.id(), publicada.id()));

        // A resenha continua publicada.
        assertEquals(1, analiseService.listarPorLivro("livro-exclusao-teste").size());
    }

    @Test
    void naoDeveExcluirAnaliseInexistenteOuSemUsuario() {

        Integer adminId = criarAdministrador("admin.inexistente@gmail.com");

        assertThrows(IllegalArgumentException.class,
                () -> analiseService.excluirComoAdministrador(adminId, 999999));

        assertThrows(IllegalArgumentException.class,
                () -> analiseService.excluirComoAdministrador(adminId, null));

        assertThrows(IllegalArgumentException.class,
                () -> analiseService.excluirComoAdministrador(null, 1));
    }
}
