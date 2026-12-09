package com.grupo9.adocao.triagem;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;

public class CriterioPetDisponivel extends CriterioAbstrato {
    @Override protected boolean atende(Pet pet, Adotante adotante) { return pet.estaDisponivel(); }
    @Override protected String alerta() { return "O pet não está disponível para adoção."; }
}
