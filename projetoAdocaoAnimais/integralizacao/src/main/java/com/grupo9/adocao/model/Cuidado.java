package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

/** Registro de vacina, medicamento ou atendimento de um pet (funcionalidade 4). */
@DatabaseTable(tableName = "cuidados")
public class Cuidado implements Identificavel {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
    private Pet pet;

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private TipoCuidado tipo;

    /** Nome da vacina, do medicamento ou motivo do atendimento. */
    @DatabaseField(canBeNull = false)
    private String descricao;

    /** Data em que o cuidado foi realizado (ou do atendimento). */
    @DatabaseField(canBeNull = false, dataType = DataType.DATE_LONG)
    private Date data;

    /** Data prevista para o próximo reforço/retorno, se houver. */
    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date proximaData;

    @DatabaseField(foreign = true, foreignAutoRefresh = true)
    private Usuario responsavel;

    @DatabaseField
    private String observacao;

    /** Exigido pelo ORMLite. */
    public Cuidado() { }

    public int getId() { return id; }
    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }
    public TipoCuidado getTipo() { return tipo; }
    public void setTipo(TipoCuidado tipo) { this.tipo = tipo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }
    public Date getProximaData() { return proximaData; }
    public void setProximaData(Date proximaData) { this.proximaData = proximaData; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
