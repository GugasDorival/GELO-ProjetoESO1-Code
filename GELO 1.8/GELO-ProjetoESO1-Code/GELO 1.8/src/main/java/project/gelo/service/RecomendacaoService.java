
package project.gelo.service;

import org.springframework.stereotype.Service;

import project.gelo.dto.LivroBuscaDTO;
import project.gelo.dto.PreferenciasDTO;
import project.gelo.model.GeneroLivro;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Serviço responsável por classificar os livros encontrados
 * de acordo com as preferências literárias do leitor.
 */
@Service
public class RecomendacaoService {

    private final PreferenciasService preferenciasService;
    public RecomendacaoService(PreferenciasService preferenciasService) {
        this.preferenciasService = preferenciasService;
    }

    public List<LivroBuscaDTO> ordenarResultados(
            List<LivroBuscaDTO> livros,
            Integer usuarioId) {

        if (livros == null || livros.isEmpty()) {
            return List.of();
        }

        PreferenciasDTO preferencias =
                preferenciasService.obterOuCriar(usuarioId);
        List<LivroBuscaDTO> ordenados = new ArrayList<>(livros);

        ordenados.sort(
                Comparator.comparingInt(
                        livro -> calcularPrioridade(livro, preferencias)
                )
        );

        return ordenados;
    }

    private int calcularPrioridade(
            LivroBuscaDTO livro,
            PreferenciasDTO preferencias) {

        if (livro == null || livro.categorias() == null
                || livro.categorias().isEmpty()) {
            return 1;
        }

        boolean generoIndesejado = correspondeAAlgumGenero(
                preferencias.generosEvitar(),
                livro
        );

        if (generoIndesejado) {
            return 2;
        }

        boolean generoFavorito = correspondeAAlgumGenero(
                preferencias.generosFavoritos(),
                livro
        );

        if (generoFavorito) {
            return 0;
        }

        return 1;
    }

    private boolean correspondeAAlgumGenero(
            Set<GeneroLivro> generos,
            LivroBuscaDTO livro) {

        if (generos == null || generos.isEmpty()) {
            return false;
        }

        return generos.stream().anyMatch(genero ->
                livro.categorias().stream()
                        .anyMatch(genero::correspondeA)
        );
    }
}
