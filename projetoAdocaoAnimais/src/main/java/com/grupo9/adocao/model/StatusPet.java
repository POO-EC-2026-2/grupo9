package com.grupo9.adocao.model;

/** Situação de um pet no sistema. */
public enum StatusPet {
    DISPONIVEL("Disponível"),
    ADOTADO("Adotado"),
    INDISPONIVEL("Indisponível");

    private final String rotulo;

    StatusPet(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
