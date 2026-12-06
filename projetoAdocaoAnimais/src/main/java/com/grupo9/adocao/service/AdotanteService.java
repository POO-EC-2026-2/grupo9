package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.persistencia.Banco;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/** Funcionalidade 2: cadastro de pessoas interessadas em adotar. */
public class AdotanteService {

    private final Banco banco;

    public AdotanteService(Banco banco) {
        this.banco = banco;
    }

    /** Cadastra um adotante sem login (feito pela equipe). */
    public Adotante cadastrar(Adotante adotante) {
        validar(adotante);
        adotante.setDataCadastro(new Date());
        Banco.executar(() -> banco.adotantes().create(adotante));
        return adotante;
    }

    /** Cria a conta do próprio adotante: o e-mail vira o login. */
    public Adotante cadastrarComConta(Adotante adotante, String senha) {
        Validacao.obrigatorio(adotante, "adotante");
        Validacao.obrigatorio(adotante.getEmail(), "e-mail");
        validarSenha(senha);
        validar(adotante);
        definirSenha(adotante, senha);
        adotante.setDataCadastro(new Date());
        Banco.executar(() -> banco.adotantes().create(adotante));
        return adotante;
    }

    /** Retorna o adotante se o e-mail e a senha estiverem corretos. */
    public Optional<Adotante> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return Optional.empty();
        }
        return buscarPorEmail(email)
                .filter(Adotante::isTemConta)
                .filter(a -> Senha.confere(senha, a.getSalt(), a.getSenhaHash()));
    }

    public Optional<Adotante> buscarPorEmail(String email) {
        String procurado = email.trim().toLowerCase();
        return listar().stream()
                .filter(a -> a.getEmail() != null && a.getEmail().equalsIgnoreCase(procurado))
                .findFirst();
    }

    public void alterarSenha(int id, String novaSenha) {
        validarSenha(novaSenha);
        Adotante adotante = buscar(id)
                .orElseThrow(() -> new IllegalArgumentException("Adotante não encontrado."));
        definirSenha(adotante, novaSenha);
        Banco.executar(() -> banco.adotantes().update(adotante));
    }

    public void atualizar(Adotante adotante) {
        validar(adotante);
        if (Banco.executar(() -> banco.adotantes().update(adotante)) == 0) {
            throw new IllegalArgumentException("Adotante não encontrado.");
        }
    }

    public Optional<Adotante> buscar(int id) {
        return Optional.ofNullable(Banco.executar(() -> banco.adotantes().queryForId(id)));
    }

    public List<Adotante> listar() {
        return Banco.executar(() -> banco.adotantes().queryForAll());
    }

    /** Busca por parte do nome, sem diferenciar maiúsculas de minúsculas. */
    public List<Adotante> buscarPorNome(String trecho) {
        String busca = trecho == null ? "" : trecho.trim().toLowerCase();
        return listar().stream()
                .filter(a -> a.getNome().toLowerCase().contains(busca))
                .toList();
    }

    /** Adotantes com solicitações de adoção não podem ser removidos, para manter o histórico. */
    public void remover(int id) {
        Adotante adotante = buscar(id)
                .orElseThrow(() -> new IllegalArgumentException("Adotante não encontrado."));
        List<SolicitacaoAdocao> solicitacoes =
                Banco.executar(() -> banco.solicitacoes().queryForEq("adotante_id", id));
        if (!solicitacoes.isEmpty()) {
            throw new IllegalStateException(
                    "Este adotante tem solicitações de adoção e não pode ser removido.");
        }
        Banco.executar(() -> banco.adotantes().delete(adotante));
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha precisa ter pelo menos 6 caracteres.");
        }
    }

    private static void definirSenha(Adotante adotante, String senha) {
        String salt = Senha.novoSalt();
        adotante.setSalt(salt);
        adotante.setSenhaHash(Senha.hash(senha, salt));
    }

    private void validar(Adotante adotante) {
        Validacao.obrigatorio(adotante, "adotante");
        Validacao.obrigatorio(adotante.getNome(), "nome");
        Validacao.obrigatorio(adotante.getTelefone(), "telefone");
        Validacao.obrigatorio(adotante.getEndereco(), "endereço");
        String email = adotante.getEmail();
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("O e-mail informado não é válido.");
        }
        if (email != null && !email.isBlank()) {
            adotante.setEmail(email.trim().toLowerCase());
            boolean emUso = listar().stream().anyMatch(outro ->
                    outro.getId() != adotante.getId()
                            && adotante.getEmail().equalsIgnoreCase(outro.getEmail()));
            if (emUso) {
                throw new IllegalArgumentException("Já existe um cadastro com este e-mail.");
            }
        } else {
            adotante.setEmail(null);
        }
    }
}
