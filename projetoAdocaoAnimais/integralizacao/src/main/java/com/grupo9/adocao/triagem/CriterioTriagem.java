package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

import java.util.Optional;

/** Padrão STRATEGY: cada critério é uma regra de triagem que pode ser plugada na {@link Triagem}. */
public interface CriterioTriagem {

    /** @return o alerta, ou vazio se o critério foi atendido */
    Optional<String> avaliar(Pet pet, Adotante adotante);
}
