package com.grupo9.adocao.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Geração e conferência de senhas com PBKDF2 (a senha nunca é gravada em texto puro). */
final class Senha {

    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_BITS = 256;

    private Senha() { }

    static String novoSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    static String hash(String senha, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(),
                    Base64.getDecoder().decode(salt), ITERACOES, TAMANHO_BITS);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Não foi possível calcular o hash da senha.", e);
        }
    }

    static boolean confere(String senha, String salt, String hashEsperado) {
        return MessageDigest.isEqual(
                hash(senha, salt).getBytes(), hashEsperado.getBytes());
    }
}
