package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

/** Pergunta de um adotante sobre um pet (usada na tela de perfil). */
@DatabaseTable(tableName = "perguntas")
public class Pergunta implements Identificavel {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
    private Pet pet;

    @DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
    private Adotante adotante;

    @DatabaseField(canBeNull = false)
    private String texto;

    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date data;

    /** Exigido pelo ORMLite. */
    public Pergunta() { }

    public Pergunta(Pet pet, Adotante adotante, String texto) {
        this.pet = pet;
        this.adotante = adotante;
        this.texto = texto;
        this.data = new Date();
    }

    public int getId() { return id; }
    public Pet getPet() { return pet; }
    public Adotante getAdotante() { return adotante; }
    public String getTexto() { return texto; }
    public Date getData() { return data; }
}
