package com.grupo9.adocao.service;

import com.grupo9.adocao.persistencia.Banco;

import java.util.Optional;

/** Login único para a equipe (usuário) e para adotantes (e-mail). */
public class AcessoService {

    private final UsuarioService usuarios;
    private final AdotanteService adotantes;

    public AcessoService(Banco banco) {
        this.usuarios = new UsuarioService(banco);
        this.adotantes = new AdotanteService(banco);
    }

    /** Tenta entrar como membro da equipe e, se não der, como adotante. */
    public Optional<Sessao> entrar(String login, String senha) {
        if (login == null || login.isBlank() || senha == null) {
            return Optional.empty();
        }
        Optional<Sessao> equipe = usuarios.autenticar(login, senha).map(Sessao::daEquipe);
        if (equipe.isPresent()) {
            return equipe;
        }
        return adotantes.autenticar(login, senha).map(Sessao::doAdotante);
    }
}
