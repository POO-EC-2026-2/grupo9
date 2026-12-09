package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

/** Pedido de adoção de um pet por um adotante (funcionalidade 3). */
@DatabaseTable(tableName = "solicitacoes_adocao")
public class SolicitacaoAdocao implements Identificavel {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
    private Pet pet;

    @DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
    private Adotante adotante;

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private StatusAdocao status = StatusAdocao.PENDENTE;

    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date dataSolicitacao;

    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date dataAtualizacao;

    /** Último responsável que alterou o status. */
    @DatabaseField(foreign = true, foreignAutoRefresh = true)
    private Usuario responsavel;

    @DatabaseField
    private String observacao;

    /** Exigido pelo ORMLite. */
    public SolicitacaoAdocao() { }

    public SolicitacaoAdocao(Pet pet, Adotante adotante) {
        this.pet = pet;
        this.adotante = adotante;
        this.dataSolicitacao = new Date();
        this.dataAtualizacao = this.dataSolicitacao;
    }

    public int getId() { return id; }
    public Pet getPet() { return pet; }
    public Adotante getAdotante() { return adotante; }
    public StatusAdocao getStatus() { return status; }
    public void setStatus(StatusAdocao status) { this.status = status; }
    public Date getDataSolicitacao() { return dataSolicitacao; }
    public Date getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(Date dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
