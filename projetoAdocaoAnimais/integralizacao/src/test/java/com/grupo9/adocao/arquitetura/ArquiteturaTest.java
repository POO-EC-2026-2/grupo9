package com.grupo9.adocao.arquitetura;

import com.grupo9.adocao.contrato.Adotavel;
import com.grupo9.adocao.fabrica.PetFactory;
import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Especie;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.triagem.CriterioTriagem;
import com.grupo9.adocao.triagem.Triagem;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Testes das classes de arquitetura (não precisam de banco). */
class ArquiteturaTest {

    private Adotante adotanteCompleto() {
        Adotante a = new Adotante("Ana", "(11) 90000-0000", "Rua A, 1");
        a.setEmail("ana@exemplo.com");
        return a;
    }

    @Test
    void especieEPolimorfica() {
        assertEquals("Au au!", Especie.CACHORRO.emitirSom());
        assertEquals("Miau!", Especie.GATO.emitirSom());
        assertEquals(Especie.GATO, Especie.de("gato"));
        assertEquals(Especie.OUTRA, Especie.de("Coelho"));
        assertEquals(Especie.OUTRA, Especie.de(null));
    }

    @Test
    void petUsaOContratoAdotavel() {
        Pet pet = PetFactory.criarCachorro("Thor", "Macho", "Grande", "3 anos", "Brincalhão");
        Adotavel adotavel = pet;
        assertTrue(adotavel.estaDisponivel());
        adotavel.marcarComoAdotado();
        assertEquals(StatusPet.ADOTADO, pet.getStatus());
        assertFalse(adotavel.estaDisponivel());
        adotavel.marcarComoIndisponivel();
        assertEquals(StatusPet.INDISPONIVEL, pet.getStatus());
        adotavel.marcarComoDisponivel();
        assertTrue(pet.estaDisponivel());
    }

    @Test
    void petEmiteSomPelaEspecie() {
        assertEquals("Au au!", PetFactory.criarCachorro("Thor", "Macho", "Grande", "3 anos", "").emitirSom());
        assertEquals("Miau!", PetFactory.criarGato("Mel", "Fêmea", "Pequeno", "4 anos", "").emitirSom());
    }

    @Test
    void fabricaCriaPetCompativelComOCadastro() {
        Pet pet = PetFactory.criarGato("  Mel ", "Fêmea", "Pequeno", "4 anos", "Calma");
        assertEquals(0, pet.getId());
        assertEquals("Mel", pet.getNome());
        assertEquals("Gato", pet.getEspecie());
        assertEquals(StatusPet.DISPONIVEL, pet.getStatus());
        assertTrue(pet.getFotos().isEmpty());
    }

    @Test
    void fabricaRecusaValoresForaDoFormulario() {
        assertThrows(IllegalArgumentException.class,
                () -> PetFactory.criarCachorro("Rex", "Macho", "Gigante", "1 ano", ""));
        assertThrows(IllegalArgumentException.class,
                () -> PetFactory.criarCachorro("Rex", "X", "Grande", "1 ano", ""));
        assertThrows(IllegalArgumentException.class,
                () -> PetFactory.criarCachorro(" ", "Macho", "Grande", "1 ano", ""));
        assertThrows(IllegalArgumentException.class,
                () -> PetFactory.criar(null, "Rex", "Macho", "Grande", "1 ano", ""));
    }

    @Test
    void triagemPadraoSemAlertas() {
        Pet pet = PetFactory.criarCachorro("Thor", "Macho", "Grande", "3 anos", "");
        pet.setVermifugado(true);
        assertTrue(Triagem.padrao().semAlertas(pet, adotanteCompleto()));
    }

    @Test
    void triagemPadraoAcusaProblemas() {
        Pet pet = PetFactory.criarCachorro("Thor", "Macho", "Grande", "3 anos", "");
        pet.marcarComoAdotado();
        Adotante semEmail = new Adotante("Beto", "(11) 98888-0000", "Rua B, 2");

        List<String> alertas = Triagem.padrao().avaliar(pet, semEmail);

        assertEquals(3, alertas.size());
    }

    @Test
    void triagemAceitaCriterioNovo() {
        CriterioTriagem soGatos = (p, a) ->
                p.getTipoEspecie() == Especie.GATO ? Optional.empty() : Optional.of("Só gatos.");
        Triagem triagem = new Triagem().adicionar(soGatos);
        Pet cachorro = PetFactory.criarCachorro("Thor", "Macho", "Grande", "3 anos", "");

        assertEquals(List.of("Só gatos."), triagem.avaliar(cachorro, adotanteCompleto()));
    }

    @Test
    void triagemExigePetEAdotante() {
        assertThrows(IllegalArgumentException.class, () -> Triagem.padrao().avaliar(null, adotanteCompleto()));
    }
}
