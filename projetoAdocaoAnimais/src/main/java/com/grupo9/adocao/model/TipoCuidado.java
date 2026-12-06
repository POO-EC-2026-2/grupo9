package com.grupo9.adocao.model;

/** Tipos de registro de cuidado com a saúde do pet. */
public enum TipoCuidado {
    VACINA("Vacina"),
    MEDICAMENTO("Medicamento"),
    ATENDIMENTO("Atendimento");

    private final String rotulo;

    TipoCuidado(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
