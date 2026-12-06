package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pergunta;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.persistencia.Banco;

import java.util.List;

/**
 * Implementação do {@link PetService} (contrato usado pelas telas) em cima do SQLite.
 * Todas as operações são feitas em nome do adotante informado no construtor.
 */
public class PetServiceSqlite implements PetService {

    private final Banco banco;
    private final Adotante adotante;
    private final CadastroPetService pets;
    private final AdocaoService adocoes;
    private final CuidadoService cuidados;

    public PetServiceSqlite(Banco banco, Adotante adotante) {
        this.banco = banco;
        this.adotante = adotante;
        this.pets = new CadastroPetService(banco);
        this.adocoes = new AdocaoService(banco);
        this.cuidados = new CuidadoService(banco);
    }

    @Override
    public List<Pet> listarPetsDisponiveis() {
        List<Pet> lista = pets.listar(StatusPet.DISPONIVEL, null);
        lista.forEach(this::carregarVacinas);
        return lista;
    }

    @Override
    public boolean solicitarAdocao(Pet pet) {
        try {
            adocoes.solicitar(pet, adotante);
            return true;
        } catch (IllegalStateException e) {
            // já pediu para adotar, ou o pet deixou de estar disponível
            return false;
        }
    }

    @Override
    public List<Pet> listarSolicitacoes() {
        List<Pet> lista = adocoes.listarPorAdotante(adotante.getId()).stream()
                .map(SolicitacaoAdocao::getPet)
                .toList();
        lista.forEach(this::carregarVacinas);
        return lista;
    }

    @Override
    public void enviarPergunta(Pet pet, String pergunta) {
        Pergunta nova = new Pergunta(pet, adotante, pergunta);
        Banco.executar(() -> banco.perguntas().create(nova));
    }

    @Override
    public List<String> listarPerguntas(Pet pet) {
        return Banco.executar(() -> banco.perguntas().queryBuilder().orderBy("data", true)
                        .where().eq("pet_id", pet.getId()).and().eq("adotante_id", adotante.getId()).query())
                .stream()
                .map(Pergunta::getTexto)
                .toList();
    }

    private void carregarVacinas(Pet pet) {
        pet.setVacinas(cuidados.nomesDeVacinas(pet.getId()).toArray(new String[0]));
    }
}
