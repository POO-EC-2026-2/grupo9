package com.grupo9.adocao.contrato;

/** Contrato de tudo que pode passar pelo fluxo de adoção (hoje, o {@code Pet}). */
public interface Adotavel {
    boolean estaDisponivel();
    void marcarComoAdotado();
    void marcarComoIndisponivel();
    void marcarComoDisponivel();
}
