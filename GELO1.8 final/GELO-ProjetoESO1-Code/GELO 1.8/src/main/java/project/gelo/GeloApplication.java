package project.gelo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class GeloApplication {
    public static void main(String[] args) {
        criarPastaDoBanco();
        SpringApplication.run(GeloApplication.class, args);
    }

    private static void criarPastaDoBanco() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException ex) {
            throw new UncheckedIOException("Não foi possível criar a pasta 'data' do banco SQLite.", ex);
        }
    }
}
