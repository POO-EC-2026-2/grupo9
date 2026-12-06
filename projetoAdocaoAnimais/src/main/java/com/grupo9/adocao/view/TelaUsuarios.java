package com.grupo9.adocao.view;

import com.grupo9.adocao.model.PerfilUsuario;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.UsuarioService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Gerenciamento dos responsáveis pela atualização dos dados (só administrador). */
public class TelaUsuarios extends BorderPane {

    private final UsuarioService servico;
    private final Usuario atual;
    private final TableView<Usuario> tabela = Componentes.tabela();

    private final TextField nome = Componentes.texto("Nome completo");
    private final TextField login = Componentes.texto("ex.: maria");
    private final PasswordField senha = Componentes.senha("Mínimo de 6 caracteres");
    private final ComboBox<PerfilUsuario> perfil =
            Componentes.combo(List.of(PerfilUsuario.values()), PerfilUsuario::getRotulo);
    private final Label erroNovo = Componentes.erro();

    private final PasswordField novaSenha = Componentes.senha("Nova senha do usuário selecionado");

    public TelaUsuarios(UsuarioService servico, Usuario atual) {
        this.servico = servico;
        this.atual = atual;
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho("Usuários da equipe",
                "Cadastre quem pode atualizar os dados do sistema e controle o acesso de cada um."));

        Componentes.colunas(tabela,
                Componentes.coluna("Nome", 200, Usuario::getNome),
                Componentes.coluna("Login", 140, Usuario::getLogin),
                Componentes.coluna("Perfil", 130, u -> u.getPerfil().getRotulo()),
                Componentes.coluna("Situação", 100, u -> u.isAtivo() ? "Ativo" : "Inativo"));
        tabela.setMinHeight(180);

        perfil.setValue(PerfilUsuario.VOLUNTARIO);

        HBox linhaForm = new HBox(14,
                crescer(Componentes.campo("Nome *", nome)),
                crescer(Componentes.campo("Login *", login)),
                crescer(Componentes.campo("Senha *", senha)),
                crescer(Componentes.campo("Perfil *", perfil)));
        VBox novo = Componentes.cartao(12, Componentes.tituloSecao("Novo usuário"), linhaForm, erroNovo,
                Componentes.primario("Cadastrar", this::cadastrar));

        HBox.setHgrow(novaSenha, Priority.ALWAYS);
        HBox acoes = new HBox(12,
                Componentes.secundario("Ativar / desativar", this::alternarAtivo),
                novaSenha,
                Componentes.secundario("Alterar senha", this::alterarSenha));
        acoes.setAlignment(Pos.CENTER_LEFT);

        Label dica = new Label("Quem é desativado não consegue mais entrar, mas o histórico do que fez é mantido. "
                + "Administrador: tudo · Voluntário: adoções e adotantes · Veterinário: cuidados.");
        dica.getStyleClass().add("subtitulo");
        dica.setWrapText(true);

        VBox centro = new VBox(14, tabela, acoes, dica, novo);
        centro.setPadding(new Insets(0, 32, 32, 32));
        setCenter(Componentes.rolavel(centro));
        carregar();
    }

    private void carregar() {
        try {
            tabela.getItems().setAll(servico.listar());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível carregar os usuários.");
        }
    }

    private void cadastrar() {
        erroNovo.setText("");
        try {
            servico.cadastrar(nome.getText(), login.getText(), senha.getText(), perfil.getValue());
            nome.clear();
            login.clear();
            senha.clear();
            perfil.setValue(PerfilUsuario.VOLUNTARIO);
            carregar();
            Componentes.sucesso(this, "Usuário cadastrado", "Já pode entrar no sistema com o login criado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            erroNovo.setText(e.getMessage());
        } catch (ErroBanco e) {
            erroNovo.setText("Não foi possível salvar. Tente novamente.");
        }
    }

    private Usuario selecionado() {
        Usuario u = tabela.getSelectionModel().getSelectedItem();
        if (u == null) {
            Componentes.atencao(this, "Escolha um usuário", "Clique em um usuário da lista primeiro.");
        }
        return u;
    }

    private void alternarAtivo() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        if (u.getId() == atual.getId()) {
            Componentes.atencao(this, "Ação não permitida", "Você não pode desativar o seu próprio usuário.");
            return;
        }
        try {
            if (u.isAtivo()) {
                servico.desativar(u.getId());
            } else {
                servico.reativar(u.getId());
            }
        } catch (IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível alterar", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível salvar a alteração.");
        }
        carregar();
    }

    private void alterarSenha() {
        Usuario u = selecionado();
        if (u == null) {
            return;
        }
        try {
            servico.alterarSenha(u.getId(), novaSenha.getText());
            novaSenha.clear();
            Componentes.sucesso(this, "Senha alterada", "A nova senha de " + u.getNome() + " já vale.");
        } catch (IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível alterar", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível salvar a alteração.");
        }
    }

    private static VBox crescer(VBox caixa) {
        HBox.setHgrow(caixa, Priority.ALWAYS);
        return caixa;
    }
}
