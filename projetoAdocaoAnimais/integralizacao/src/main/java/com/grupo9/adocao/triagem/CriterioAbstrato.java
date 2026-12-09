package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

import java.util.Optional;

/**
 * Base dos critérios (herança + Template Method): a subclasse só diz se o critério
 * foi atendido e qual o alerta; a montagem do resultado fica aqui.
 */
public abstract class CriterioAbstrato implements CriterioTriagem {

    protected abstract boolean atende(Pet pet, Adotante adotante);

    protected abstract String alerta();

    @Override
    public final Optional<String> avaliar(Pet pet, Adotante adotante) {
        return atende(pet, adotante) ? Optional.empty() : Optional.of(alerta());
    }
}
