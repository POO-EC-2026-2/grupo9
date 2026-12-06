package com.grupo9.adocao.model;

/** Situação de uma solicitação de adoção. */
public enum StatusAdocao {
    PENDENTE("Pendente"),
    EM_ANALISE("Em análise"),
    APROVADA("Aprovada"),
    RECUSADA("Recusada"),
    CANCELADA("Cancelada");

    private final String rotulo;

    StatusAdocao(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }

    /** Solicitação ainda em andamento (pode mudar de status). */
    public boolean isAberta() { return this == PENDENTE || this == EM_ANALISE; }
}
