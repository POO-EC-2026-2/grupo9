package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.persistencia.Banco;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/** Funcionalidade 1: cadastro de pets. */
public class CadastroPetService {

    private final Banco banco;

    public CadastroPetService(Banco banco) {
        this.banco = banco;
    }

    public Pet cadastrar(Pet pet) {
        validar(pet);
        if (pet.getStatus() == null) {
            pet.setStatus(StatusPet.DISPONIVEL);
        }
        pet.setDataCadastro(new Date());
        Banco.executar(() -> banco.pets().create(pet));
        return pet;
    }

    public void atualizar(Pet pet) {
        validar(pet);
        if (Banco.executar(() -> banco.pets().update(pet)) == 0) {
            throw new IllegalArgumentException("Pet não encontrado.");
        }
    }

    public Optional<Pet> buscar(int id) {
        return Optional.ofNullable(Banco.executar(() -> banco.pets().queryForId(id)));
    }

    public List<Pet> listar() {
        return Banco.executar(() -> banco.pets().queryForAll());
    }

    /** Filtra por situação e/ou espécie; passe null para não filtrar por aquele critério. */
    public List<Pet> listar(StatusPet status, String especie) {
        List<Pet> pets = status == null
                ? listar()
                : Banco.executar(() -> banco.pets().queryForEq("status", status));
        return pets.stream()
                .filter(p -> especie == null || p.getEspecie().equalsIgnoreCase(especie))
                .toList();
    }

    public void alterarStatus(int id, StatusPet status) {
        Validacao.obrigatorio(status, "status");
        Pet pet = buscar(id).orElseThrow(() -> new IllegalArgumentException("Pet não encontrado."));
        pet.setStatus(status);
        Banco.executar(() -> banco.pets().update(pet));
    }

    /**
     * Remove o pet junto com seus cuidados e perguntas.
     * Pets que já têm solicitações de adoção não podem ser removidos (use o status INDISPONIVEL).
     */
    public void remover(int id) {
        Pet pet = buscar(id).orElseThrow(() -> new IllegalArgumentException("Pet não encontrado."));
        List<SolicitacaoAdocao> solicitacoes =
                Banco.executar(() -> banco.solicitacoes().queryForEq("pet_id", id));
        if (!solicitacoes.isEmpty()) {
            throw new IllegalStateException(
                    "Este pet tem solicitações de adoção e não pode ser removido. Marque-o como indisponível.");
        }
        banco.transacao(() -> {
            banco.cuidados().delete(banco.cuidados().queryForEq("pet_id", id));
            banco.perguntas().delete(banco.perguntas().queryForEq("pet_id", id));
            return banco.pets().delete(pet);
        });
    }

    private static void validar(Pet pet) {
        Validacao.obrigatorio(pet, "pet");
        Validacao.obrigatorio(pet.getNome(), "nome");
        Validacao.obrigatorio(pet.getEspecie(), "espécie");
        Validacao.obrigatorio(pet.getSexo(), "sexo");
        Validacao.obrigatorio(pet.getPorte(), "porte");
    }
}
