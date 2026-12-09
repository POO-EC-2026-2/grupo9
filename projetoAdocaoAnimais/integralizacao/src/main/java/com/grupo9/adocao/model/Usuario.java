package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/** Responsável pela atualização dos dados do sistema (funcionalidade 5). */
@DatabaseTable(tableName = "usuarios")
public class Usuario implements Identificavel {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private String nome;

    @DatabaseField(canBeNull = false, unique = true)
    private String login;

    @DatabaseField(canBeNull = false)
    private String senhaHash;

    @DatabaseField(canBeNull = false)
    private String salt;

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private PerfilUsuario perfil = PerfilUsuario.VOLUNTARIO;

    @DatabaseField(canBeNull = false)
    private boolean ativo = true;

    /** Exigido pelo ORMLite. */
    public Usuario() { }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() { return nome + " (" + login + ")"; }
}
