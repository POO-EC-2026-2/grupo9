package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

public class CriterioPetVermifugado extends CriterioAbstrato {
    @Override protected boolean atende(Pet pet, Adotante adotante) { return pet.isVermifugado(); }
    @Override protected String alerta() { return "O pet ainda não foi vermifugado: confirmar antes da entrega."; }
}
