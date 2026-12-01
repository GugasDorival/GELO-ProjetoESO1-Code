package project.gelo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.gelo.dto.LivroBuscaDTO;
import project.gelo.model.Livro;
import project.gelo.repository.LivroRepository;


@Service
@Transactional
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public Livro obterOuSalvar(LivroBuscaDTO dados) {

        validar(dados);

        String idGoogle = dados.idGoogle().trim();

        Livro livro = livroRepository.findById(idGoogle)
                .orElseGet(Livro::new);

        livro.setIdGoogle(idGoogle);
        livro.setTitulo(dados.titulo().trim());
        livro.setAutor(dados.autores());
        livro.setAnoPublicacao(dados.anoPublicacao());
        livro.setUrlCapa(dados.urlCapa());

        return livroRepository.save(livro);
    }

    private void validar(LivroBuscaDTO livroDTO) {

        if (livroDTO == null) {
            throw new IllegalArgumentException(
                    "Selecione um livro válido."
            );
        }

        if (livroDTO.idGoogle() == null
                || livroDTO.idGoogle().isBlank()) {

            throw new IllegalArgumentException(
                    "O livro não possui um identificador válido do Google Books."
            );
        }

        if (livroDTO.titulo() == null
                || livroDTO.titulo().isBlank()) {

            throw new IllegalArgumentException(
                    "O livro precisa possuir um título."
            );
        }
    }
}
