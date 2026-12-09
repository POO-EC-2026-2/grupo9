package com.grupo9.adocao.persistencia;

import com.grupo9.adocao.contrato.Identificavel;
import com.grupo9.adocao.contrato.Repositorio;
import com.j256.ormlite.dao.Dao;

import java.util.List;
import java.util.Optional;

/**
 * {@link Repositorio} em cima de um DAO do ORMLite. Uso:
 * {@code new RepositorioOrmlite<>(banco.pets())}.
 */
public class RepositorioOrmlite<T extends Identificavel> implements Repositorio<T> {

    private final Dao<T, Integer> dao;

    public RepositorioOrmlite(Dao<T, Integer> dao) {
        this.dao = dao;
    }

    @Override
    public T salvar(T entidade) {
        Banco.executar(() -> dao.createOrUpdate(entidade));
        return entidade;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(Banco.executar(() -> dao.queryForId(id)));
    }

    @Override
    public List<T> listarTodos() {
        return Banco.executar(dao::queryForAll);
    }

    @Override
    public boolean remover(int id) {
        return Banco.executar(() -> dao.deleteById(id)) > 0;
    }
}
