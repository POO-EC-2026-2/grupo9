package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.PerfilUsuario;
import com.grupo9.adocao.model.Usuario;

/**
 * Quem está usando o sistema: um adotante ou alguém da equipe (usuário).
 * Também diz o que cada perfil pode fazer.
 */
public final class Sessao {

    private final Usuario usuario;
    private final Adotante adotante;

    private Sessao(Usuario usuario, Adotante adotante) {
        this.usuario = usuario;
        this.adotante = adotante;
    }

    public static Sessao daEquipe(Usuario usuario) { return new Sessao(usuario, null); }

    public static Sessao doAdotante(Adotante adotante) { return new Sessao(null, adotante); }

    public boolean isAdotante() { return adotante != null; }

    /** Só existe para a equipe; null para adotantes. */
    public Usuario getUsuario() { return usuario; }

    /** Só existe para adotantes; null para a equipe. */
    public Adotante getAdotante() { return adotante; }

    public String getNome() { return isAdotante() ? adotante.getNome() : usuario.getNome(); }

    /** "Adotante" ou o nome do perfil do usuário (Administrador, Voluntário, Veterinário). */
    public String getPapel() { return isAdotante() ? "Adotante" : usuario.getPerfil().getRotulo(); }

    private boolean perfilEh(PerfilUsuario... perfis) {
        if (isAdotante()) {
            return false;
        }
        for (PerfilUsuario p : perfis) {
            if (usuario.getPerfil() == p) {
                return true;
            }
        }
        return false;
    }

    /** Cadastrar, editar e remover pets. */
    public boolean podeGerenciarPets() { return perfilEh(PerfilUsuario.ADMINISTRADOR); }

    /** Cadastrar e desativar usuários da equipe. */
    public boolean podeGerenciarUsuarios() { return perfilEh(PerfilUsuario.ADMINISTRADOR); }

    /** Consultar solicitações e atualizar o status da adoção. */
    public boolean podeControlarAdocoes() {
        return perfilEh(PerfilUsuario.ADMINISTRADOR, PerfilUsuario.VOLUNTARIO);
    }

    /** Consultar e cadastrar adotantes. */
    public boolean podeGerenciarAdotantes() {
        return perfilEh(PerfilUsuario.ADMINISTRADOR, PerfilUsuario.VOLUNTARIO);
    }

    /** Registrar vacinas, medicamentos e atendimentos. */
    public boolean podeRegistrarCuidados() {
        return perfilEh(PerfilUsuario.ADMINISTRADOR, PerfilUsuario.VETERINARIO);
    }
}
