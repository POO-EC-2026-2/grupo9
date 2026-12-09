package com.grupo9.adocao.model;

import com.grupo9.adocao.contrato.Adotavel;
import com.grupo9.adocao.contrato.Identificavel;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Pet cadastrado no sistema (funcionalidade 1).
 * É ao mesmo tempo o modelo usado pelas telas e a entidade gravada no SQLite via ORMLite.
 */
@DatabaseTable(tableName = "pets")
public class Pet implements Identificavel, Adotavel {

    private static final String SEPARADOR_FOTOS = "|";

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private String nome;

    @DatabaseField(canBeNull = false)
    private String especie;

    @DatabaseField(canBeNull = false)
    private String sexo;

    @DatabaseField(canBeNull = false)
    private String porte;

    @DatabaseField
    private String idade;

    @DatabaseField(width = 2000)
    private String descricao;

    /** Caminhos das fotos separados por "|"; a primeira aparece no bloco da tela inicial. */
    @DatabaseField
    private String fotos = "";

    // Saúde e comportamento
    @DatabaseField
    private boolean castrado;
    @DatabaseField
    private boolean vermifugado;
    @DatabaseField
    private boolean conviveComCriancas;
    @DatabaseField
    private boolean conviveComOutrosAnimais;
    @DatabaseField(width = 2000)
    private String observacoes = "";

    @DatabaseField(canBeNull = false, dataType = DataType.ENUM_STRING)
    private StatusPet status = StatusPet.DISPONIVEL;

    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date dataCadastro;

    /**
     * Nomes das vacinas, para exibição. Não é gravado na tabela de pets:
     * vem dos registros de {@link Cuidado} do tipo VACINA.
     */
    private List<String> vacinas = new ArrayList<>();

    /** Exigido pelo ORMLite. */
    public Pet() { }

    public Pet(int id, String nome, String especie, String sexo, String porte,
               String idade, String descricao, String... fotos) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.sexo = sexo;
        this.porte = porte;
        this.idade = idade;
        this.descricao = descricao;
        setFotos(fotos);
    }

    public int getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getPorte() { return porte; }
    public void setPorte(String porte) { this.porte = porte; }

    public String getIdade() { return idade; }
    public void setIdade(String idade) { this.idade = idade; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public List<String> getFotos() {
        if (fotos == null || fotos.isBlank()) {
            return List.of();
        }
        return List.of(fotos.split("\\" + SEPARADOR_FOTOS));
    }

    public void setFotos(String... fotos) {
        this.fotos = String.join(SEPARADOR_FOTOS, Arrays.asList(fotos));
    }

    /** Foto principal, ou null se o pet não tiver foto. */
    public String getCaminhoImagem() {
        List<String> lista = getFotos();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<String> getVacinas() { return vacinas; }
    public void setVacinas(String... vacinas) { this.vacinas = List.of(vacinas); }

    public boolean isCastrado() { return castrado; }
    public void setCastrado(boolean castrado) { this.castrado = castrado; }

    public boolean isVermifugado() { return vermifugado; }
    public void setVermifugado(boolean vermifugado) { this.vermifugado = vermifugado; }

    public boolean isConviveComCriancas() { return conviveComCriancas; }
    public void setConviveComCriancas(boolean conviveComCriancas) { this.conviveComCriancas = conviveComCriancas; }

    public boolean isConviveComOutrosAnimais() { return conviveComOutrosAnimais; }
    public void setConviveComOutrosAnimais(boolean conviveComOutrosAnimais) { this.conviveComOutrosAnimais = conviveComOutrosAnimais; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public StatusPet getStatus() { return status; }
    public void setStatus(StatusPet status) { this.status = status; }

    public Date getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(Date dataCadastro) { this.dataCadastro = dataCadastro; }

    // ---- Adotavel (contrato da arquitetura) ----

    @Override public boolean estaDisponivel() { return status == StatusPet.DISPONIVEL; }
    @Override public void marcarComoAdotado() { status = StatusPet.ADOTADO; }
    @Override public void marcarComoIndisponivel() { status = StatusPet.INDISPONIVEL; }
    @Override public void marcarComoDisponivel() { status = StatusPet.DISPONIVEL; }

    // ---- Polimorfismo por espécie ----

    /** Espécie como enum; o campo gravado no banco continua sendo o texto {@code especie}. */
    public Especie getTipoEspecie() { return Especie.de(especie); }

    public String emitirSom() { return getTipoEspecie().emitirSom(); }

    @Override
    public String toString() { return nome + " (" + especie + ")"; }
}
