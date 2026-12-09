package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

/** Pessoa interessada em adotar um pet (funcionalidade 2). */
@DatabaseTable(tableName = "adotantes")
public class Adotante implements Identificavel {

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private String nome;

    @DatabaseField(canBeNull = false)
    private String telefone;

    @DatabaseField
    private String endereco;

    @DatabaseField
    private String email;

    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date dataCadastro;

    /** Credenciais de acesso (o e-mail é o login). Ficam vazias para adotantes cadastrados só pela equipe. */
    @DatabaseField
    private String senhaHash;

    @DatabaseField
    private String salt;

    /** Exigido pelo ORMLite. */
    public Adotante() { }

    public Adotante(String nome, String telefone, String endereco) {
        this.nome = nome;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Date getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(Date dataCadastro) { this.dataCadastro = dataCadastro; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    /** Se o adotante tem login e senha para entrar no sistema. */
    public boolean isTemConta() { return senhaHash != null && !senhaHash.isBlank(); }

    @Override
    public String toString() { return nome; }
}
