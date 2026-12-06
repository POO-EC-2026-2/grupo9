package com.grupo9.adocao.view;

import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.AcessoService;
import com.grupo9.adocao.service.Sessao;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.function.Consumer;

/** Tela de entrada: serve para a equipe (usuário) e para adotantes (e-mail). */
public class TelaLogin extends StackPane {

    public TelaLogin(AcessoService acesso, Consumer<Sessao> aoEntrar, Runnable aoCriarConta) {
        getStyleClass().add("tela");

        Label titulo = new Label("Sistema de Adoção");
        titulo.getStyleClass().add("titulo");
        Label subtitulo = new Label("Entre para encontrar seu novo amigo.");
        subtitulo.getStyleClass().add("subtitulo");

        TextField login = Componentes.texto("seu@email.com ou usuário");
        PasswordField senha = Componentes.senha("Senha");
        Label erro = Componentes.erro();

        Runnable entrar = () -> {
            try {
                Optional<Sessao> sessao = acesso.entrar(login.getText(), senha.getText());
                if (sessao.isPresent()) {
                    aoEntrar.accept(sessao.get());
                } else {
                    erro.setText("E-mail/usuário ou senha incorretos.");
                    senha.clear();
                }
            } catch (ErroBanco e) {
                erro.setText("Não foi possível acessar o banco de dados.");
            }
        };
        Button botaoEntrar = Componentes.primario("Entrar", entrar);
        botaoEntrar.setDefaultButton(true);
        senha.setOnAction(e -> entrar.run());

        Button criarConta = Componentes.secundario("Criar conta de adotante", aoCriarConta);
        criarConta.setStyle("-fx-min-width: 230px; -fx-pref-width: 230px;");

        Label ou = new Label("Ainda não tem conta?");
        ou.getStyleClass().add("subtitulo");

        VBox cartao = Componentes.cartao(14, titulo, subtitulo,
                Componentes.campo("E-mail ou usuário", login),
                Componentes.campo("Senha", senha),
                erro, botaoEntrar, ou, criarConta);
        cartao.setAlignment(Pos.CENTER);
        cartao.setMaxWidth(420);
        cartao.setMaxHeight(VBox.USE_PREF_SIZE);
        cartao.setPadding(new Insets(32));

        getChildren().add(cartao);
        setAlignment(Pos.CENTER);
    }
}
