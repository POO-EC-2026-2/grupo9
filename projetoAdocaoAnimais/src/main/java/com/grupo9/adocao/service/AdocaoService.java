package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.StatusAdocao;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.Banco;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/** Funcionalidade 3: controle das adoções (consultar solicitações e atualizar o status). */
public class AdocaoService {

    private final Banco banco;

    public AdocaoService(Banco banco) {
        this.banco = banco;
    }

    /**
     * Registra o pedido de adoção.
     *
     * @throws IllegalStateException se o pet não estiver disponível ou o adotante já tiver
     *                               um pedido em andamento para ele
     */
    public SolicitacaoAdocao solicitar(Pet pet, Adotante adotante) {
        Validacao.obrigatorio(pet, "pet");
        Validacao.obrigatorio(adotante, "adotante");

        Pet atual = Banco.executar(() -> banco.pets().queryForId(pet.getId()));
        if (atual == null) {
            throw new IllegalArgumentException("Pet não encontrado.");
        }
        if (atual.getStatus() != StatusPet.DISPONIVEL) {
            throw new IllegalStateException(atual.getNome() + " não está disponível para adoção.");
        }
        boolean jaPediu = listarPorAdotante(adotante.getId()).stream()
                .anyMatch(s -> s.getPet().getId() == pet.getId() && s.getStatus().isAberta());
        if (jaPediu) {
            throw new IllegalStateException("Já existe um pedido em andamento deste adotante para este pet.");
        }

        SolicitacaoAdocao solicitacao = new SolicitacaoAdocao(atual, adotante);
        Banco.executar(() -> banco.solicitacoes().create(solicitacao));
        return solicitacao;
    }

    public Optional<SolicitacaoAdocao> buscar(int id) {
        return Optional.ofNullable(Banco.executar(() -> banco.solicitacoes().queryForId(id)));
    }

    public List<SolicitacaoAdocao> listar() {
        return Banco.executar(() -> banco.solicitacoes().queryBuilder()
                .orderBy("dataSolicitacao", false).query());
    }

    public List<SolicitacaoAdocao> listarPorStatus(StatusAdocao status) {
        return Banco.executar(() -> banco.solicitacoes().queryBuilder()
                .orderBy("dataSolicitacao", false).where().eq("status", status).query());
    }

    public List<SolicitacaoAdocao> listarPorAdotante(int adotanteId) {
        return Banco.executar(() -> banco.solicitacoes().queryBuilder()
                .orderBy("dataSolicitacao", false).where().eq("adotante_id", adotanteId).query());
    }

    public List<SolicitacaoAdocao> listarPorPet(int petId) {
        return Banco.executar(() -> banco.solicitacoes().queryBuilder()
                .orderBy("dataSolicitacao", false).where().eq("pet_id", petId).query());
    }

    /**
     * Muda o status de uma solicitação em andamento.
     * Ao aprovar, o pet passa a ADOTADO e os outros pedidos abertos para ele são recusados.
     *
     * @param responsavel usuário ativo que está fazendo a alteração
     * @throws IllegalStateException se a solicitação já foi encerrada ou o novo status não é válido
     */
    public SolicitacaoAdocao atualizarStatus(int solicitacaoId, StatusAdocao novoStatus,
                                             Usuario responsavel, String observacao) {
        Validacao.obrigatorio(novoStatus, "status");
        Validacao.obrigatorio(responsavel, "responsável");
        if (!responsavel.isAtivo()) {
            throw new IllegalStateException("O responsável informado está inativo.");
        }

        SolicitacaoAdocao solicitacao = buscar(solicitacaoId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitação não encontrada."));
        if (!solicitacao.getStatus().isAberta()) {
            throw new IllegalStateException("Esta solicitação já foi encerrada ("
                    + solicitacao.getStatus().getRotulo() + ") e não pode mais ser alterada.");
        }
        if (novoStatus == StatusAdocao.PENDENTE) {
            throw new IllegalStateException("Uma solicitação não pode voltar para pendente.");
        }

        return banco.transacao(() -> {
            registrarMudanca(solicitacao, novoStatus, responsavel, observacao);

            if (novoStatus == StatusAdocao.APROVADA) {
                Pet pet = solicitacao.getPet();
                pet.setStatus(StatusPet.ADOTADO);
                banco.pets().update(pet);

                for (SolicitacaoAdocao outra : listarPorPet(pet.getId())) {
                    if (outra.getId() != solicitacao.getId() && outra.getStatus().isAberta()) {
                        registrarMudanca(outra, StatusAdocao.RECUSADA, responsavel,
                                "Pet adotado por outro candidato.");
                    }
                }
            }
            return solicitacao;
        });
    }

    private void registrarMudanca(SolicitacaoAdocao s, StatusAdocao status, Usuario responsavel,
                                  String observacao) throws java.sql.SQLException {
        s.setStatus(status);
        s.setResponsavel(responsavel);
        s.setObservacao(observacao);
        s.setDataAtualizacao(new Date());
        banco.solicitacoes().update(s);
    }
}
