package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Cuidado;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.TipoCuidado;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.Banco;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/** Funcionalidade 4: registro e consulta de vacinas, medicamentos e atendimentos. */
public class CuidadoService {

    private final Banco banco;

    public CuidadoService(Banco banco) {
        this.banco = banco;
    }

    /**
     * Registra um cuidado.
     *
     * @param proximaData data prevista do próximo reforço/retorno (pode ser null)
     * @param responsavel usuário ativo que está registrando
     */
    public Cuidado registrar(Pet pet, TipoCuidado tipo, String descricao, Date data,
                             Date proximaData, Usuario responsavel, String observacao) {
        Validacao.obrigatorio(pet, "pet");
        Validacao.obrigatorio(tipo, "tipo");
        Validacao.obrigatorio(descricao, "descrição");
        Validacao.obrigatorio(data, "data");
        Validacao.obrigatorio(responsavel, "responsável");
        if (!responsavel.isAtivo()) {
            throw new IllegalStateException("O responsável informado está inativo.");
        }
        if (proximaData != null && proximaData.before(data)) {
            throw new IllegalArgumentException("A próxima data não pode ser anterior à data do registro.");
        }

        Cuidado cuidado = new Cuidado();
        cuidado.setPet(pet);
        cuidado.setTipo(tipo);
        cuidado.setDescricao(descricao.trim());
        cuidado.setData(data);
        cuidado.setProximaData(proximaData);
        cuidado.setResponsavel(responsavel);
        cuidado.setObservacao(observacao);
        Banco.executar(() -> banco.cuidados().create(cuidado));
        return cuidado;
    }

    public Optional<Cuidado> buscar(int id) {
        return Optional.ofNullable(Banco.executar(() -> banco.cuidados().queryForId(id)));
    }

    /** Histórico do pet, do mais recente para o mais antigo. */
    public List<Cuidado> listarPorPet(int petId) {
        return Banco.executar(() -> banco.cuidados().queryBuilder()
                .orderBy("data", false).where().eq("pet_id", petId).query());
    }

    public List<Cuidado> listarPorPet(int petId, TipoCuidado tipo) {
        return Banco.executar(() -> banco.cuidados().queryBuilder()
                .orderBy("data", false).where().eq("pet_id", petId)
                .and().eq("tipo", tipo).query());
    }

    /** Nomes das vacinas já registradas para o pet (sem repetir). */
    public List<String> nomesDeVacinas(int petId) {
        return listarPorPet(petId, TipoCuidado.VACINA).stream()
                .map(Cuidado::getDescricao)
                .distinct()
                .toList();
    }

    /** Cuidados com retorno/reforço previsto entre hoje e a data limite, do mais próximo ao mais distante. */
    public List<Cuidado> proximosVencimentos(Date ate) {
        Validacao.obrigatorio(ate, "data limite");
        return Banco.executar(() -> banco.cuidados().queryBuilder()
                .orderBy("proximaData", true).where()
                .isNotNull("proximaData").and().between("proximaData", inicioDeHoje(), ate).query());
    }

    private static Date inicioDeHoje() {
        return Date.from(java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
    }

    public void atualizar(Cuidado cuidado, Usuario responsavel) {
        Validacao.obrigatorio(cuidado, "cuidado");
        Validacao.obrigatorio(responsavel, "responsável");
        Validacao.obrigatorio(cuidado.getDescricao(), "descrição");
        cuidado.setResponsavel(responsavel);
        if (Banco.executar(() -> banco.cuidados().update(cuidado)) == 0) {
            throw new IllegalArgumentException("Registro não encontrado.");
        }
    }

    public void remover(int id) {
        if (Banco.executar(() -> banco.cuidados().deleteById(id)) == 0) {
            throw new IllegalArgumentException("Registro não encontrado.");
        }
    }
}
