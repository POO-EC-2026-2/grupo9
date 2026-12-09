package com.grupo9.adocao.model;

/**
 * Espécies conhecidas pelo sistema. Cada constante implementa {@link #emitirSom()}
 * do seu jeito (polimorfismo). O {@code Pet} continua guardando a espécie como texto
 * ("Cachorro", "Gato"), então o banco e as telas não mudam.
 */
public enum Especie {
    CACHORRO("Cachorro") {
        @Override public String emitirSom() { return "Au au!"; }
    },
    GATO("Gato") {
        @Override public String emitirSom() { return "Miau!"; }
    },
    OUTRA("Outra") {
        @Override public String emitirSom() { return "..."; }
    };

    private final String rotulo;

    Especie(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }

    public abstract String emitirSom();

    /** Converte o texto guardado no {@code Pet}; textos desconhecidos viram {@link #OUTRA}. */
    public static Especie de(String texto) {
        if (texto != null) {
            for (Especie e : values()) {
                if (e.rotulo.equalsIgnoreCase(texto.trim())) {
                    return e;
                }
            }
        }
        return OUTRA;
    }
}
