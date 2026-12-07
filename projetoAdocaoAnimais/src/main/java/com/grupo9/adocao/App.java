package com.grupo9.adocao;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.persistencia.Banco;
import com.grupo9.adocao.service.AcessoService;
import com.grupo9.adocao.service.AdocaoService;
import com.grupo9.adocao.service.AdotanteService;
import com.grupo9.adocao.service.CadastroPetService;
import com.grupo9.adocao.service.CuidadoService;
import com.grupo9.adocao.service.DadosIniciais;
import com.grupo9.adocao.service.PetService;
import com.grupo9.adocao.service.PetServiceSqlite;
import com.grupo9.adocao.service.Sessao;
import com.grupo9.adocao.service.UsuarioService;
import com.grupo9.adocao.view.Aviso;
import com.grupo9.adocao.view.MenuLateral;
import com.grupo9.adocao.view.PerfilPet;
import com.grupo9.adocao.view.Rodape;
import com.grupo9.adocao.view.TelaAdotantes;
import com.grupo9.adocao.view.TelaCadastroAdotante;
import com.grupo9.adocao.view.TelaCuidados;
import com.grupo9.adocao.view.TelaFormularioPet;
import com.grupo9.adocao.view.TelaGerenciarPets;
import com.grupo9.adocao.view.TelaInicialAdotante;
import com.grupo9.adocao.view.TelaLogin;
import com.grupo9.adocao.view.TelaSolicitacoes;
import com.grupo9.adocao.view.TelaUsuarios;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.List;

/**
 * Ponto de entrada do front.
 * Começa na tela de login. Depois de entrar, a janela tem menu lateral, rodapé e uma área
 * central que troca de tela; o menu depende de quem entrou (adotante ou equipe).
 */
public class App extends Application {

    private Banco banco;
    private AcessoService acesso;
    private AdotanteService adotanteService;
    private CadastroPetService petCadastroService;
    private AdocaoService adocaoService;
    private CuidadoService cuidadoService;
    private UsuarioService usuarioService;

    private Sessao sessao;
    private PetService petService; // só existe enquanto um adotante está logado

    private final BorderPane layout = new BorderPane();
    private Stage janela;
    private MenuLateral menu;
    private Runnable telaAtual; // usada pelo botão Voltar do perfil

    @Override
    public void init() {
        // O arquivo adocao.db é criado na pasta de onde o programa foi iniciado.
        banco = Banco.arquivo("adocao.db");
        DadosIniciais.semearSeVazio(banco);

        acesso = new AcessoService(banco);
        adotanteService = new AdotanteService(banco);
        petCadastroService = new CadastroPetService(banco);
        adocaoService = new AdocaoService(banco);
        cuidadoService = new CuidadoService(banco);
        usuarioService = new UsuarioService(banco);
    }

    @Override
    public void stop() {
        if (banco != null) {
            banco.close();
        }
    }

    @Override
    public void start(Stage stage) {
        janela = stage;
        layout.setBottom(new Rodape());

        Scene cena = new Scene(layout, 1180, 720);
        cena.getStylesheets().add(App.class.getResource("estilo.css").toExternalForm());

        stage.setTitle("Sistema de Adoção");
        stage.setMinWidth(1120);
        stage.setMinHeight(560);
        stage.setScene(cena);
        irParaLogin();
        stage.show();
    }

    // ---------- entrada e saída ----------

    private void irParaLogin() {
        sessao = null;
        petService = null;
        menu = null;
        layout.setLeft(null);
        mostrar(new TelaLogin(acesso, this::aoEntrar, this::mostrarCriarConta));
    }

    private void mostrarCriarConta() {
        mostrar(new TelaCadastroAdotante(TelaCadastroAdotante.Modo.CRIAR_CONTA, null, adotanteService,
                novo -> {
                    Aviso.mostrar(janela, Aviso.Tipo.SUCESSO, null, "Conta criada!",
                            "Tudo certo, " + novo.getNome() + ". Entre com seu e-mail e senha para escolher um pet.",
                            "Entrar");
                    irParaLogin();
                },
                this::irParaLogin));
    }

    private void aoEntrar(Sessao nova) {
        sessao = nova;
        if (nova.isAdotante()) {
            montarAreaDoAdotante();
        } else {
            montarAreaDaEquipe();
        }
    }

    private void sair() {
        boolean sair = Aviso.confirmar(janela, "Já vai?",
                "Deseja mesmo sair da conta? Os pets vão sentir sua falta!", "Sair", "Ficar");
        if (sair) {
            irParaLogin();
        }
    }

    private void mostrar(Node tela) {
        layout.setCenter(tela);
    }

    // ---------- área do adotante ----------

    private void montarAreaDoAdotante() {
        petService = new PetServiceSqlite(banco, sessao.getAdotante());

        menu = new MenuLateral("Sistema de Adoção");
        menu.adicionarUsuario(sessao.getNome(), sessao.getPapel());

        menu.adicionarSecao("Escolher animal");
        Button todos = menu.adicionarItem("Todos os pets", () -> mostrarPets(null));
        menu.adicionarItem("Cachorros", () -> mostrarPets("Cachorro"));
        menu.adicionarItem("Gatos", () -> mostrarPets("Gato"));

        menu.adicionarSecao("Minha conta");
        menu.adicionarItem("Minhas solicitações", this::mostrarSolicitacoes);
        menu.adicionarItem("Editar cadastro", this::mostrarEditarCadastro);

        menu.adicionarEspaco();
        menu.adicionarAcao("Sair da conta", this::sair);

        layout.setLeft(menu);
        menu.selecionar(todos);
        mostrarPets(null);
    }

    /** especie == null mostra todos os pets. */
    private void mostrarPets(String especie) {
        telaAtual = () -> mostrarPets(especie);
        List<Pet> pets = petService.listarPetsDisponiveis().stream()
                .filter(p -> especie == null || p.getEspecie().equalsIgnoreCase(especie))
                .toList();

        if (especie == null) {
            mostrar(new TelaInicialAdotante(pets, this::abrirPerfil));
        } else {
            String plural = especie.equals("Gato") ? "Gatos" : "Cachorros";
            mostrar(new TelaInicialAdotante(plural + " para adoção",
                    "Clique em um pet para ver o perfil completo.",
                    "Nenhum pet desta espécie disponível no momento.", pets, this::abrirPerfil));
        }
    }

    private void mostrarSolicitacoes() {
        telaAtual = this::mostrarSolicitacoes;
        mostrar(new TelaInicialAdotante("Minhas solicitações",
                "Pets que você pediu para adotar. A ONG vai entrar em contato.",
                "Você ainda não pediu para adotar nenhum pet.",
                petService.listarSolicitacoes(), this::abrirPerfil));
    }

    private void mostrarEditarCadastro() {
        mostrar(new TelaCadastroAdotante(TelaCadastroAdotante.Modo.EDITAR_PROPRIO, sessao.getAdotante(),
                adotanteService,
                atualizado -> {
                    sessao = Sessao.doAdotante(atualizado);
                    Aviso.mostrar(janela, Aviso.Tipo.SUCESSO, null, "Cadastro atualizado",
                            "Seus dados foram salvos.", "Ok");
                    mostrarPets(null);
                },
                () -> mostrarPets(null)));
    }

    private void abrirPerfil(Pet pet) {
        Runnable voltar = telaAtual;
        mostrar(new PerfilPet(pet, petService, () -> adotar(pet), voltar));
    }

    private void adotar(Pet pet) {
        // "o Thor" / "a Mel"
        String artigo = pet.getSexo().equalsIgnoreCase("Fêmea") ? "a" : "o";
        String nome = artigo + " " + pet.getNome();

        if (petService.solicitarAdocao(pet)) {
            Aviso.mostrar(janela, Aviso.Tipo.SUCESSO, pet,
                    "Pedido enviado!",
                    "Que alegria! Seu pedido para adotar " + nome + " foi enviado. "
                            + "A ONG vai analisar e entrar em contato com você em breve.",
                    "Oba!");
        } else {
            Aviso.mostrar(janela, Aviso.Tipo.ATENCAO, pet,
                    "Você já pediu para adotar " + nome,
                    "Seu pedido está em análise. Você pode acompanhar em \"Minhas solicitações\", no menu ao lado.",
                    "Entendi");
        }
    }

    // ---------- área da equipe ----------

    private void montarAreaDaEquipe() {
        menu = new MenuLateral("Sistema de Adoção");
        menu.adicionarUsuario(sessao.getNome(), sessao.getPapel());

        Button primeiro = null;
        Runnable abrirPrimeiro = null;

        if (sessao.podeControlarAdocoes()) {
            menu.adicionarSecao("Adoções");
            primeiro = menu.adicionarItem("Solicitações", this::mostrarSolicitacoesDaEquipe);
            abrirPrimeiro = this::mostrarSolicitacoesDaEquipe;
        }
        if (sessao.podeGerenciarPets() || sessao.podeGerenciarAdotantes()) {
            menu.adicionarSecao("Cadastros");
            if (sessao.podeGerenciarPets()) {
                Button pets = menu.adicionarItem("Pets", this::mostrarPetsDaEquipe);
                if (primeiro == null) {
                    primeiro = pets;
                    abrirPrimeiro = this::mostrarPetsDaEquipe;
                }
            }
            if (sessao.podeGerenciarAdotantes()) {
                menu.adicionarItem("Adotantes", this::mostrarAdotantesDaEquipe);
            }
        }
        if (sessao.podeRegistrarCuidados()) {
            menu.adicionarSecao("Saúde");
            Button cuidados = menu.adicionarItem("Cuidados", this::mostrarCuidados);
            if (primeiro == null) {
                primeiro = cuidados;
                abrirPrimeiro = this::mostrarCuidados;
            }
        }
        if (sessao.podeGerenciarUsuarios()) {
            menu.adicionarSecao("Administração");
            menu.adicionarItem("Usuários", this::mostrarUsuarios);
        }

        menu.adicionarEspaco();
        menu.adicionarAcao("Sair da conta", this::sair);

        layout.setLeft(menu);
        menu.selecionar(primeiro);
        abrirPrimeiro.run();
    }

    private void mostrarSolicitacoesDaEquipe() {
        mostrar(new TelaSolicitacoes(adocaoService, sessao.getUsuario()));
    }

    private void mostrarPetsDaEquipe() {
        mostrar(new TelaGerenciarPets(petCadastroService, () -> abrirFormularioPet(null), this::abrirFormularioPet));
    }

    private void abrirFormularioPet(Pet pet) {
        mostrar(new TelaFormularioPet(petCadastroService, pet,
                salvo -> {
                    Aviso.mostrar(janela, Aviso.Tipo.SUCESSO, salvo,
                            pet == null ? "Pet cadastrado!" : "Pet atualizado!",
                            salvo.getNome() + " foi salvo com sucesso.", "Ok");
                    mostrarPetsDaEquipe();
                },
                this::mostrarPetsDaEquipe));
    }

    private void mostrarAdotantesDaEquipe() {
        mostrar(new TelaAdotantes(adotanteService, () -> abrirFormularioAdotante(null), this::abrirFormularioAdotante));
    }

    private void abrirFormularioAdotante(Adotante adotante) {
        mostrar(new TelaCadastroAdotante(TelaCadastroAdotante.Modo.CADASTRO_PELA_EQUIPE, adotante, adotanteService,
                salvo -> {
                    Aviso.mostrar(janela, Aviso.Tipo.SUCESSO, null, "Adotante salvo",
                            salvo.getNome() + " foi salvo com sucesso.", "Ok");
                    mostrarAdotantesDaEquipe();
                },
                this::mostrarAdotantesDaEquipe));
    }

    private void mostrarCuidados() {
        mostrar(new TelaCuidados(cuidadoService, petCadastroService, sessao.getUsuario()));
    }

    private void mostrarUsuarios() {
        mostrar(new TelaUsuarios(usuarioService, sessao.getUsuario()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
