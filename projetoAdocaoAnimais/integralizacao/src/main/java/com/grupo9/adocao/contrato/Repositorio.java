package com.grupo9.adocao.contrato;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso a dados das entidades. A implementação do projeto é
 * {@code RepositorioOrmlite}, que usa os DAOs do {@code Banco}.
 */
public interface Repositorio<T extends Identificavel> {

    /** Cria a entidade (id 0) ou atualiza uma já existente. */
    T salvar(T entidade);

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();

    /** @return true se algum registro foi removido */
    boolean remover(int id);
}
