package com.grupo9.adocao.fabrica;

import com.grupo9.adocao.model.Especie;
import com.grupo9.adocao.model.Pet;

import java.util.List;

/**
 * Padrão FACTORY: centraliza a criação de {@link Pet} por espécie e valida os valores
 * de sexo e porte (os mesmos oferecidos no formulário de cadastro).
 * O id fica 0: quem gera é o banco, ao cadastrar pelo {@code CadastroPetService}.
 */
public final class PetFactory {

    public static final List<String> SEXOS = List.of("Macho", "Fêmea");
    public static final List<String> PORTES = List.of("Pequeno", "Médio", "Grande");

    private PetFactory() { }

    public static Pet criarCachorro(String nome, String sexo, String porte, String idade, String descricao) {
        return criar(Especie.CACHORRO, nome, sexo, porte, idade, descricao);
    }

    public static Pet criarGato(String nome, String sexo, String porte, String idade, String descricao) {
        return criar(Especie.GATO, nome, sexo, porte, idade, descricao);
    }

    public static Pet criar(Especie especie, String nome, String sexo, String porte,
                            String idade, String descricao) {
        if (especie == null) {
            throw new IllegalArgumentException("O campo \"espécie\" é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O campo \"nome\" é obrigatório.");
        }
        exigirUmDe(sexo, SEXOS, "sexo");
        exigirUmDe(porte, PORTES, "porte");
        return new Pet(0, nome.trim(), especie.getRotulo(), sexo, porte, idade, descricao);
    }

    private static void exigirUmDe(String valor, List<String> aceitos, String campo) {
        if (valor == null || !aceitos.contains(valor)) {
            throw new IllegalArgumentException("Valor inválido para \"" + campo + "\": use um de " + aceitos + ".");
        }
    }
}
