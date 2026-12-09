package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

import java.util.ArrayList;
import java.util.List;

/**
 * Junta vários {@link CriterioTriagem} (composição) e devolve os alertas de uma solicitação.
 * É uma ajuda para a equipe analisar o pedido: não aprova nem recusa nada sozinha.
 */
public class Triagem {

    private final List<CriterioTriagem> criterios = new ArrayList<>();

    /** Triagem com os critérios padrão do sistema. */
    public static Triagem padrao() {
        return new Triagem()
                .adicionar(new CriterioPetDisponivel())
                .adicionar(new CriterioPetVermifugado())
                .adicionar(new CriterioContatoDoAdotante());
    }

    public Triagem adicionar(CriterioTriagem criterio) {
        criterios.add(criterio);
        return this;
    }

    /** Alertas encontrados; lista vazia significa que nenhum critério acusou problema. */
    public List<String> avaliar(Pet pet, Adotante adotante) {
        if (pet == null || adotante == null) {
            throw new IllegalArgumentException("Pet e adotante são obrigatórios para a triagem.");
        }
        List<String> alertas = new ArrayList<>();
        for (CriterioTriagem c : criterios) {
            c.avaliar(pet, adotante).ifPresent(alertas::add);
        }
        return alertas;
    }

    public boolean semAlertas(Pet pet, Adotante adotante) {
        return avaliar(pet, adotante).isEmpty();
    }
}
