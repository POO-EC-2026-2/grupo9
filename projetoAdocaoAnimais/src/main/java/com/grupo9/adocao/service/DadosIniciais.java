package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.PerfilUsuario;
import com.grupo9.adocao.model.TipoCuidado;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.Banco;

import java.util.Date;

/**
 * Preenche um banco vazio com dados de exemplo (pets, um adotante e um administrador),
 * para a aplicação abrir já com conteúdo. Não faz nada se o banco já tiver dados.
 */
public final class DadosIniciais {

    public static final String LOGIN_ADMIN = "admin";
    public static final String SENHA_ADMIN = "admin123"; // apenas para demonstração; troque após o primeiro uso
    public static final String EMAIL_DEMO = "adotante@exemplo.com";
    public static final String SENHA_DEMO = "adotante123";

    private DadosIniciais() { }

    /** Cria os dados de exemplo se o banco estiver vazio e devolve o adotante de demonstração. */
    public static Adotante semearSeVazio(Banco banco) {
        AdotanteService adotantes = new AdotanteService(banco);
        if (!adotantes.listar().isEmpty()) {
            return adotantes.listar().get(0);
        }

        Usuario admin = new UsuarioService(banco)
                .cadastrar("Administrador", LOGIN_ADMIN, SENHA_ADMIN, PerfilUsuario.ADMINISTRADOR);

        Adotante demo = new Adotante("Adotante de Demonstração", "(11) 90000-0000", "Rua Exemplo, 123");
        demo.setEmail(EMAIL_DEMO);
        adotantes.cadastrarComConta(demo, SENHA_DEMO);

        CadastroPetService pets = new CadastroPetService(banco);
        CuidadoService cuidados = new CuidadoService(banco);
        for (Pet exemplo : new PetServiceMemoria().listarPetsDisponiveis()) {
            pets.cadastrar(exemplo);
            for (String vacina : exemplo.getVacinas()) {
                cuidados.registrar(exemplo, TipoCuidado.VACINA, vacina, new Date(), null, admin, null);
            }
        }
        return demo;
    }
}
