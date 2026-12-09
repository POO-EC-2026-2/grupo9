package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

public class CriterioContatoDoAdotante extends CriterioAbstrato {
    @Override
    protected boolean atende(Pet pet, Adotante adotante) {
        return adotante.getEmail() != null && !adotante.getEmail().isBlank();
    }

    @Override protected String alerta() { return "Adotante sem e-mail cadastrado: o contato só pode ser por telefone."; }
}
