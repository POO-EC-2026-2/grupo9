package com.grupo9.adocao.service;

/** Verificações simples usadas pelos serviços. */
final class Validacao {

    private Validacao() { }

    static void obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" é obrigatório.");
        }
    }

    static void obrigatorio(Object valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" é obrigatório.");
        }
    }
}
