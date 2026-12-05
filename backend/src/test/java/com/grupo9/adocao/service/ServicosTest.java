package com.grupo9.adocao.service;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Cuidado;
import com.grupo9.adocao.model.PerfilUsuario;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.StatusAdocao;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.model.TipoCuidado;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.Banco;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServicosTest {

    private Banco banco;
    private CadastroPetService pets;
    private AdotanteService adotantes;
    private AdocaoService adocoes;
    private CuidadoService cuidados;
    private UsuarioService usuarios;
    private Usuario admin;

    @BeforeEach
    void abrirBanco() {
        banco = Banco.emMemoria();
        pets = new CadastroPetService(banco);
        adotantes = new AdotanteService(banco);
        adocoes = new AdocaoService(banco);
        cuidados = new CuidadoService(banco);
        usuarios = new UsuarioService(banco);
        admin = usuarios.cadastrar("Ana", "ana", "senha123", PerfilUsuario.ADMINISTRADOR);
    }

    @AfterEach
    void fecharBanco() {
        banco.close();
    }

    private Pet novoPet(String nome) {
        Pet pet = new Pet(0, nome, "Cachorro", "Macho", "Médio", "2 anos", "Descrição",
                "/imagens/a.jpg", "/imagens/b.jpg");
        return pets.cadastrar(pet);
    }

    private Adotante novoAdotante(String nome) {
        return adotantes.cadastrar(new Adotante(nome, "(11) 99999-0000", "Rua A, 1"));
    }

    // --- 1. Pets ---

    @Test
    void cadastraEBuscaPetComFotos() {
        Pet salvo = novoPet("Thor");
        assertTrue(salvo.getId() > 0);

        Pet lido = pets.buscar(salvo.getId()).orElseThrow();
        assertEquals("Thor", lido.getNome());
        assertEquals(StatusPet.DISPONIVEL, lido.getStatus());
        assertEquals(List.of("/imagens/a.jpg", "/imagens/b.jpg"), lido.getFotos());
        assertEquals("/imagens/a.jpg", lido.getCaminhoImagem());
    }

    @Test
    void rejeitaPetSemNome() {
        Pet pet = new Pet();
        assertThrows(IllegalArgumentException.class, () -> pets.cadastrar(pet));
    }

    @Test
    void filtraPorStatusEEspecie() {
        Pet thor = novoPet("Thor");
        Pet gato = pets.cadastrar(new Pet(0, "Mel", "Gato", "Fêmea", "Pequeno", "1 ano", ""));
        pets.alterarStatus(thor.getId(), StatusPet.ADOTADO);

        assertEquals(1, pets.listar(StatusPet.DISPONIVEL, null).size());
        assertEquals(1, pets.listar(null, "gato").size());
        assertEquals(gato.getId(), pets.listar(StatusPet.DISPONIVEL, "Gato").get(0).getId());
        assertTrue(pets.listar(StatusPet.ADOTADO, "Gato").isEmpty());
    }

    @Test
    void atualizaERemovePet() {
        Pet pet = novoPet("Thor");
        pet.setNome("Thor II");
        pets.atualizar(pet);
        assertEquals("Thor II", pets.buscar(pet.getId()).orElseThrow().getNome());

        pets.remover(pet.getId());
        assertTrue(pets.buscar(pet.getId()).isEmpty());
    }

    @Test
    void naoRemovePetComSolicitacao() {
        Pet pet = novoPet("Thor");
        adocoes.solicitar(pet, novoAdotante("Carlos"));
        assertThrows(IllegalStateException.class, () -> pets.remover(pet.getId()));
    }

    // --- 2. Adotantes ---

    @Test
    void cadastraAdotanteEBuscaPorNome() {
        novoAdotante("Maria Silva");
        novoAdotante("João Souza");
        assertEquals(2, adotantes.listar().size());
        assertEquals(1, adotantes.buscarPorNome("silva").size());
    }

    @Test
    void validaDadosDoAdotante() {
        assertThrows(IllegalArgumentException.class,
                () -> adotantes.cadastrar(new Adotante("", "123", "Rua")));
        assertThrows(IllegalArgumentException.class,
                () -> adotantes.cadastrar(new Adotante("Ana", "", "Rua")));
        Adotante emailRuim = new Adotante("Ana", "123", "Rua");
        emailRuim.setEmail("sem-arroba");
        assertThrows(IllegalArgumentException.class, () -> adotantes.cadastrar(emailRuim));
    }

    // --- 3. Adoções ---

    @Test
    void solicitaAdocaoEImpedePedidoDuplicado() {
        Pet pet = novoPet("Thor");
        Adotante carlos = novoAdotante("Carlos");

        SolicitacaoAdocao s = adocoes.solicitar(pet, carlos);
        assertEquals(StatusAdocao.PENDENTE, s.getStatus());
        assertThrows(IllegalStateException.class, () -> adocoes.solicitar(pet, carlos));
        assertEquals(1, adocoes.listarPorStatus(StatusAdocao.PENDENTE).size());
        assertEquals(1, adocoes.listarPorAdotante(carlos.getId()).size());
    }

    @Test
    void aprovarMarcaPetComoAdotadoERecusaOsOutrosPedidos() {
        Pet pet = novoPet("Thor");
        SolicitacaoAdocao a = adocoes.solicitar(pet, novoAdotante("Carlos"));
        SolicitacaoAdocao b = adocoes.solicitar(pet, novoAdotante("Davi"));

        adocoes.atualizarStatus(a.getId(), StatusAdocao.APROVADA, admin, "Visita ok");

        assertEquals(StatusAdocao.APROVADA, adocoes.buscar(a.getId()).orElseThrow().getStatus());
        SolicitacaoAdocao outra = adocoes.buscar(b.getId()).orElseThrow();
        assertEquals(StatusAdocao.RECUSADA, outra.getStatus());
        assertEquals(admin.getId(), outra.getResponsavel().getId());
        assertEquals(StatusPet.ADOTADO, pets.buscar(pet.getId()).orElseThrow().getStatus());
    }

    @Test
    void solicitacaoEncerradaNaoMudaMaisENaoAceitaPetIndisponivel() {
        Pet pet = novoPet("Thor");
        Adotante carlos = novoAdotante("Carlos");
        SolicitacaoAdocao s = adocoes.solicitar(pet, carlos);
        adocoes.atualizarStatus(s.getId(), StatusAdocao.EM_ANALISE, admin, null);
        adocoes.atualizarStatus(s.getId(), StatusAdocao.APROVADA, admin, null);

        assertThrows(IllegalStateException.class,
                () -> adocoes.atualizarStatus(s.getId(), StatusAdocao.RECUSADA, admin, null));
        assertThrows(IllegalStateException.class, () -> adocoes.solicitar(pet, novoAdotante("Davi")));
    }

    @Test
    void exigeResponsavelAtivoParaAtualizar() {
        Pet pet = novoPet("Thor");
        SolicitacaoAdocao s = adocoes.solicitar(pet, novoAdotante("Carlos"));

        assertThrows(IllegalArgumentException.class,
                () -> adocoes.atualizarStatus(s.getId(), StatusAdocao.EM_ANALISE, null, null));

        usuarios.desativar(admin.getId());
        Usuario inativo = usuarios.buscar(admin.getId()).orElseThrow();
        assertThrows(IllegalStateException.class,
                () -> adocoes.atualizarStatus(s.getId(), StatusAdocao.EM_ANALISE, inativo, null));
    }

    // --- 4. Cuidados ---

    @Test
    void registraCuidadosEListaPorTipo() {
        Pet pet = novoPet("Thor");
        Date hoje = new Date();
        cuidados.registrar(pet, TipoCuidado.VACINA, "V10", hoje, null, admin, null);
        cuidados.registrar(pet, TipoCuidado.VACINA, "Antirrábica", hoje, null, admin, null);
        cuidados.registrar(pet, TipoCuidado.MEDICAMENTO, "Vermífugo", hoje, null, admin, "1 comprimido");

        assertEquals(3, cuidados.listarPorPet(pet.getId()).size());
        assertEquals(2, cuidados.listarPorPet(pet.getId(), TipoCuidado.VACINA).size());
        assertEquals(List.of("V10", "Antirrábica").size(), cuidados.nomesDeVacinas(pet.getId()).size());
    }

    @Test
    void encontraProximosVencimentos() {
        Pet pet = novoPet("Thor");
        long dia = 24L * 60 * 60 * 1000;
        Date agora = new Date();
        cuidados.registrar(pet, TipoCuidado.VACINA, "V10 reforço", new Date(agora.getTime() - dia),
                new Date(agora.getTime() + 5 * dia), admin, null);
        cuidados.registrar(pet, TipoCuidado.ATENDIMENTO, "Retorno", agora,
                new Date(agora.getTime() + 60 * dia), admin, null);

        List<Cuidado> proximos = cuidados.proximosVencimentos(new Date(agora.getTime() + 30 * dia));
        assertEquals(1, proximos.size());
        assertEquals("V10 reforço", proximos.get(0).getDescricao());
    }

    @Test
    void rejeitaProximaDataAnteriorAoRegistro() {
        Pet pet = novoPet("Thor");
        Date agora = new Date();
        assertThrows(IllegalArgumentException.class, () -> cuidados.registrar(pet, TipoCuidado.VACINA,
                "V10", agora, new Date(agora.getTime() - 1000), admin, null));
    }

    // --- 5. Usuários ---

    @Test
    void autenticaComSenhaCorretaEBloqueiaInativos() {
        assertTrue(usuarios.autenticar("ANA", "senha123").isPresent());
        assertTrue(usuarios.autenticar("ana", "errada").isEmpty());

        usuarios.desativar(admin.getId());
        assertTrue(usuarios.autenticar("ana", "senha123").isEmpty());
        usuarios.reativar(admin.getId());
        assertTrue(usuarios.autenticar("ana", "senha123").isPresent());
    }

    @Test
    void impedeLoginRepetidoESenhaCurta() {
        assertThrows(IllegalArgumentException.class,
                () -> usuarios.cadastrar("Outra Ana", "ana", "senha123", PerfilUsuario.VOLUNTARIO));
        assertThrows(IllegalArgumentException.class,
                () -> usuarios.cadastrar("Beto", "beto", "123", PerfilUsuario.VOLUNTARIO));
    }

    @Test
    void alteraSenhaSemGuardarTextoPuro() {
        usuarios.alterarSenha(admin.getId(), "novaSenha1");
        assertTrue(usuarios.autenticar("ana", "senha123").isEmpty());
        assertTrue(usuarios.autenticar("ana", "novaSenha1").isPresent());
        assertNotEquals("novaSenha1", usuarios.buscar(admin.getId()).orElseThrow().getSenhaHash());
    }

    // --- Integração com as telas ---

    @Test
    void servicoDasTelasUsaOBanco() {
        Adotante carlos = novoAdotante("Carlos");
        Pet pet = novoPet("Thor");
        cuidados.registrar(pet, TipoCuidado.VACINA, "V10", new Date(), null, admin, null);
        PetService servico = new PetServiceSqlite(banco, carlos);

        List<Pet> disponiveis = servico.listarPetsDisponiveis();
        assertEquals(1, disponiveis.size());
        assertEquals(List.of("V10"), disponiveis.get(0).getVacinas());

        assertTrue(servico.solicitarAdocao(pet));
        assertFalse(servico.solicitarAdocao(pet));
        assertEquals(1, servico.listarSolicitacoes().size());

        servico.enviarPergunta(pet, "Ele late muito?");
        assertEquals(List.of("Ele late muito?"), servico.listarPerguntas(pet));
    }

    @Test
    void dadosIniciaisSaoCriadosUmaVezSo() {
        try (Banco outro = Banco.emMemoria()) {
            Adotante primeiro = DadosIniciais.semearSeVazio(outro);
            Adotante segundo = DadosIniciais.semearSeVazio(outro);
            assertEquals(primeiro.getId(), segundo.getId());
            assertEquals(5, new CadastroPetService(outro).listar().size());
            assertTrue(new UsuarioService(outro)
                    .autenticar(DadosIniciais.LOGIN_ADMIN, DadosIniciais.SENHA_ADMIN).isPresent());
            assertTrue(new AdotanteService(outro)
                    .autenticar(DadosIniciais.EMAIL_DEMO, DadosIniciais.SENHA_DEMO).isPresent());
        }
    }

    // --- Contas de adotante, acesso e permissões ---

    @Test
    void adotanteCriaContaEEntraComEmailESenha() {
        Adotante novo = new Adotante("Maria", "(11) 98888-0000", "Rua B, 2");
        novo.setEmail("  Maria@Exemplo.COM ");
        adotantes.cadastrarComConta(novo, "segredo1");

        assertEquals("maria@exemplo.com", novo.getEmail());
        assertTrue(novo.isTemConta());
        assertTrue(adotantes.autenticar("MARIA@exemplo.com", "segredo1").isPresent());
        assertTrue(adotantes.autenticar("maria@exemplo.com", "errada").isEmpty());
    }

    @Test
    void contaExigeEmailSenhaValidaEEmailUnico() {
        Adotante semEmail = new Adotante("Ana", "123", "Rua");
        assertThrows(IllegalArgumentException.class, () -> adotantes.cadastrarComConta(semEmail, "segredo1"));

        Adotante senhaCurta = new Adotante("Ana", "123", "Rua");
        senhaCurta.setEmail("ana@x.com");
        assertThrows(IllegalArgumentException.class, () -> adotantes.cadastrarComConta(senhaCurta, "123"));

        Adotante primeiro = new Adotante("Ana", "123", "Rua");
        primeiro.setEmail("ana@x.com");
        adotantes.cadastrarComConta(primeiro, "segredo1");
        Adotante repetido = new Adotante("Outra Ana", "456", "Rua 2");
        repetido.setEmail("ANA@x.com");
        assertThrows(IllegalArgumentException.class, () -> adotantes.cadastrarComConta(repetido, "segredo1"));
    }

    @Test
    void adotanteCadastradoPelaEquipeNaoTemLogin() {
        Adotante semConta = novoAdotante("Carlos");
        assertFalse(semConta.isTemConta());
        assertTrue(adotantes.autenticar("carlos", "qualquer").isEmpty());
    }

    @Test
    void acessoServiceEntraComoEquipeOuComoAdotante() {
        Adotante maria = new Adotante("Maria", "123", "Rua");
        maria.setEmail("maria@x.com");
        adotantes.cadastrarComConta(maria, "segredo1");
        AcessoService acesso = new AcessoService(banco);

        Sessao equipe = acesso.entrar("ana", "senha123").orElseThrow();
        assertFalse(equipe.isAdotante());
        assertEquals("Administrador", equipe.getPapel());

        Sessao adotante = acesso.entrar("maria@x.com", "segredo1").orElseThrow();
        assertTrue(adotante.isAdotante());
        assertEquals("Maria", adotante.getNome());

        assertTrue(acesso.entrar("maria@x.com", "errada").isEmpty());
        assertTrue(acesso.entrar("", "x").isEmpty());
    }

    @Test
    void permissoesDependemDoPerfil() {
        Usuario voluntario = usuarios.cadastrar("Vera", "vera", "senha123", PerfilUsuario.VOLUNTARIO);
        Usuario vet = usuarios.cadastrar("Vitor", "vitor", "senha123", PerfilUsuario.VETERINARIO);

        Sessao s = Sessao.daEquipe(admin);
        assertTrue(s.podeGerenciarPets() && s.podeGerenciarUsuarios() && s.podeControlarAdocoes()
                && s.podeGerenciarAdotantes() && s.podeRegistrarCuidados());

        s = Sessao.daEquipe(voluntario);
        assertTrue(s.podeControlarAdocoes() && s.podeGerenciarAdotantes());
        assertFalse(s.podeGerenciarPets() || s.podeGerenciarUsuarios() || s.podeRegistrarCuidados());

        s = Sessao.daEquipe(vet);
        assertTrue(s.podeRegistrarCuidados());
        assertFalse(s.podeGerenciarPets() || s.podeControlarAdocoes() || s.podeGerenciarAdotantes());

        s = Sessao.doAdotante(novoAdotante("Carlos"));
        assertFalse(s.podeGerenciarPets() || s.podeControlarAdocoes() || s.podeRegistrarCuidados());
    }
}
