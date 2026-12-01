package project.gelo.model;

public enum StatusLeituras {

    QUERO_LER("Quero ler"),
    LENDO("Lendo"),
    LIDO("Lido"),
    ABANDONADO("Abandonado");

    /** Texto mostrado na tela (o banco continua guardando o nome da constante, ex.: "QUERO_LER"). */
    private final String rotulo;

    StatusLeituras(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
