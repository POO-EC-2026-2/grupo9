package com.grupo9.adocao.persistencia;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Cuidado;
import com.grupo9.adocao.model.Pergunta;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.Usuario;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.j256.ormlite.misc.TransactionManager;

import java.sql.SQLException;

/**
 * Conexão com o SQLite e acesso aos DAOs do ORMLite.
 * As tabelas são criadas automaticamente na primeira abertura.
 */
public class Banco implements AutoCloseable {

    /** Operação de banco que pode lançar SQLException. */
    @FunctionalInterface
    public interface Operacao<T> {
        T executar() throws SQLException;
    }

    private final ConnectionSource conexao;
    private final Dao<Usuario, Integer> usuarios;
    private final Dao<Pet, Integer> pets;
    private final Dao<Adotante, Integer> adotantes;
    private final Dao<SolicitacaoAdocao, Integer> solicitacoes;
    private final Dao<Cuidado, Integer> cuidados;
    private final Dao<Pergunta, Integer> perguntas;

    private Banco(String url) throws SQLException {
        conexao = new JdbcConnectionSource(url);

        TableUtils.createTableIfNotExists(conexao, Usuario.class);
        TableUtils.createTableIfNotExists(conexao, Pet.class);
        TableUtils.createTableIfNotExists(conexao, Adotante.class);
        TableUtils.createTableIfNotExists(conexao, SolicitacaoAdocao.class);
        TableUtils.createTableIfNotExists(conexao, Cuidado.class);
        TableUtils.createTableIfNotExists(conexao, Pergunta.class);

        adicionarColunasNovas();

        usuarios = DaoManager.createDao(conexao, Usuario.class);
        pets = DaoManager.createDao(conexao, Pet.class);
        adotantes = DaoManager.createDao(conexao, Adotante.class);
        solicitacoes = DaoManager.createDao(conexao, SolicitacaoAdocao.class);
        cuidados = DaoManager.createDao(conexao, Cuidado.class);
        perguntas = DaoManager.createDao(conexao, Pergunta.class);
    }

    /**
     * Bancos criados em versões anteriores não têm as colunas de login do adotante.
     * Tenta adicioná-las; se já existirem, o SQLite recusa e o erro é ignorado.
     */
    private void adicionarColunasNovas() {
        for (String coluna : new String[] {"senhaHash", "salt"}) {
            try {
                DaoManager.createDao(conexao, Adotante.class)
                        .executeRawNoArgs("ALTER TABLE `adotantes` ADD COLUMN `" + coluna + "` VARCHAR");
            } catch (SQLException ignorado) {
                // coluna já existe
            }
        }
    }

    /** Abre (ou cria) o banco no arquivo indicado, por exemplo "adocao.db". */
    public static Banco arquivo(String caminho) {
        return abrir("jdbc:sqlite:" + caminho);
    }

    /** Banco temporário, que some ao fechar. Útil para testes. */
    public static Banco emMemoria() {
        return abrir("jdbc:sqlite::memory:");
    }

    private static Banco abrir(String url) {
        try {
            return new Banco(url);
        } catch (SQLException e) {
            throw new ErroBanco("Não foi possível abrir o banco de dados.", e);
        }
    }

    public Dao<Usuario, Integer> usuarios() { return usuarios; }
    public Dao<Pet, Integer> pets() { return pets; }
    public Dao<Adotante, Integer> adotantes() { return adotantes; }
    public Dao<SolicitacaoAdocao, Integer> solicitacoes() { return solicitacoes; }
    public Dao<Cuidado, Integer> cuidados() { return cuidados; }
    public Dao<Pergunta, Integer> perguntas() { return perguntas; }

    /** Executa uma operação e converte SQLException em {@link ErroBanco}. */
    public static <T> T executar(Operacao<T> operacao) {
        try {
            return operacao.executar();
        } catch (SQLException e) {
            throw new ErroBanco("Erro ao acessar o banco de dados.", e);
        }
    }

    /**
     * Executa várias operações como uma só: se alguma falhar, nenhuma é gravada.
     * Exceções de regra de negócio (RuntimeException) são repassadas como estão.
     */
    public <T> T transacao(Operacao<T> operacao) {
        try {
            return TransactionManager.callInTransaction(conexao, operacao::executar);
        } catch (SQLException e) {
            if (e.getCause() instanceof RuntimeException regra) {
                throw regra;
            }
            throw new ErroBanco("Erro ao acessar o banco de dados.", e);
        }
    }

    @Override
    public void close() {
        try {
            conexao.close();
        } catch (Exception e) {
            throw new ErroBanco("Erro ao fechar o banco de dados.", e);
        }
    }
}
