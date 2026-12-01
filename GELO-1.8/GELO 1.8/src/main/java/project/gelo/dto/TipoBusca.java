package project.gelo.dto;

public enum TipoBusca {
    
    TITULO("Título"),
    AUTOR("Autor"),
    GERAL("Geral");

    private final String rotulo;

    TipoBusca(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static TipoBusca de(String valor) {
        if (valor != null) {
            for (TipoBusca tipo : values()) {
                if (tipo.name().equalsIgnoreCase(valor.trim())) {
                    return tipo;
                }
            }
        }
        return GERAL;
    }
}
