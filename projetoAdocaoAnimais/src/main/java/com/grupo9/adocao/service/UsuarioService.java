package com.grupo9.adocao.service;

import com.grupo9.adocao.model.PerfilUsuario;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.Banco;

import java.util.List;
import java.util.Optional;

/** Funcionalidade 5: gerenciamento dos responsáveis pela atualização dos dados. */
public class UsuarioService {

    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final Banco banco;

    public UsuarioService(Banco banco) {
        this.banco = banco;
    }

    public Usuario cadastrar(String nome, String login, String senha, PerfilUsuario perfil) {
        Validacao.obrigatorio(nome, "nome");
        Validacao.obrigatorio(login, "login");
        Validacao.obrigatorio(perfil, "perfil");
        validarSenha(senha);

        String loginLimpo = login.trim().toLowerCase();
        if (buscarPorLogin(loginLimpo).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com o login \"" + loginLimpo + "\".");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setLogin(loginLimpo);
        usuario.setPerfil(perfil);
        definirSenha(usuario, senha);
        Banco.executar(() -> banco.usuarios().create(usuario));
        return usuario;
    }

    /** Retorna o usuário se o login e a senha estiverem corretos e a conta estiver ativa. */
    public Optional<Usuario> autenticar(String login, String senha) {
        if (login == null || senha == null) {
            return Optional.empty();
        }
        return buscarPorLogin(login.trim().toLowerCase())
                .filter(Usuario::isAtivo)
                .filter(u -> Senha.confere(senha, u.getSalt(), u.getSenhaHash()));
    }

    public Optional<Usuario> buscar(int id) {
        return Optional.ofNullable(Banco.executar(() -> banco.usuarios().queryForId(id)));
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        List<Usuario> achados = Banco.executar(() -> banco.usuarios().queryForEq("login", login));
        return achados.stream().findFirst();
    }

    public List<Usuario> listar() {
        return Banco.executar(() -> banco.usuarios().queryForAll());
    }

    public void atualizarDados(int id, String nome, PerfilUsuario perfil) {
        Validacao.obrigatorio(nome, "nome");
        Validacao.obrigatorio(perfil, "perfil");
        Usuario usuario = obter(id);
        usuario.setNome(nome.trim());
        usuario.setPerfil(perfil);
        Banco.executar(() -> banco.usuarios().update(usuario));
    }

    public void alterarSenha(int id, String novaSenha) {
        validarSenha(novaSenha);
        Usuario usuario = obter(id);
        definirSenha(usuario, novaSenha);
        Banco.executar(() -> banco.usuarios().update(usuario));
    }

    /** Desativa o usuário (o histórico de quem alterou cada dado é mantido). */
    public void desativar(int id) {
        alterarAtivo(id, false);
    }

    public void reativar(int id) {
        alterarAtivo(id, true);
    }

    private void alterarAtivo(int id, boolean ativo) {
        Usuario usuario = obter(id);
        usuario.setAtivo(ativo);
        Banco.executar(() -> banco.usuarios().update(usuario));
    }

    private Usuario obter(int id) {
        return buscar(id).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException(
                    "A senha precisa ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }

    private static void definirSenha(Usuario usuario, String senha) {
        String salt = Senha.novoSalt();
        usuario.setSalt(salt);
        usuario.setSenhaHash(Senha.hash(senha, salt));
    }
}
