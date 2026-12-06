package com.grupo9.adocao.persistencia;

/** Falha ao acessar o banco de dados. */
public class ErroBanco extends RuntimeException {
    public ErroBanco(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
