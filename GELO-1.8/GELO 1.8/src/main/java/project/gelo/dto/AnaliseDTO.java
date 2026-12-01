package project.gelo.dto;

import project.gelo.model.Analise;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public record AnaliseDTO(
        Integer id,
        Integer usuarioId,
        String nomeLeitor,
        String idGoogle,
        String tituloLivro,
        String autorLivro,
        String texto,
        Integer nota,
        LocalDateTime dataPublicacao
        
) {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    public static AnaliseDTO from(Analise analise) {
        return new AnaliseDTO(
                analise.getId(),
                analise.getUsuario().getId(),
                analise.getUsuario().getNome(),
                analise.getLivro().getIdGoogle(),
                analise.getLivro().getTitulo(),
                analise.getLivro().getAutor(),
                analise.getTexto(),
                analise.getNota(),
                analise.getDataPublicacao()
        );
    }

    public Integer getId() { return id; }
    public Integer getUsuarioId() { return usuarioId; }
    public String getNomeLeitor() { return nomeLeitor; }
    public String getIdGoogle() { return idGoogle; }
    public String getTexto() { return texto; }
    public Integer getNota() { return nota; }
    public LocalDateTime getDataPublicacao() { return dataPublicacao; }

    public boolean isPossuiNota() {
        return nota != null;
    }

    public String getDataFormatada() {
        return dataPublicacao == null ? "" : dataPublicacao.format(FORMATO_DATA);
    }

    public String getEstrelas() {
        if (nota == null) {
            return "";
        }
        return "★".repeat(nota) + "☆".repeat(5 - nota);
    }
    
    public String getTituloLivro() {
    return tituloLivro;
    }

    public String getAutorLivro() {
        return autorLivro;
    }
}
