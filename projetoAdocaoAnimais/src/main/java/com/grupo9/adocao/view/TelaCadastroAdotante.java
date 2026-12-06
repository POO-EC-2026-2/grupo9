package com.grupo9.adocao.view;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.AdotanteService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Formulário de adotante: criar a própria conta, editar o próprio cadastro ou cadastro feito pela equipe. */
public class TelaCadastroAdotante extends BorderPane {

    public enum Modo {
        /** Adotante criando a conta (e-mail e senha obrigatórios). */
        CRIAR_CONTA,
        /** Adotante logado alterando os próprios dados (senha opcional). */
        EDITAR_PROPRIO,
        /** Equipe cadastrando ou editando uma pessoa interessada, sem login. */
        CADASTRO_PELA_EQUIPE
    }

    public TelaCadastroAdotante(Modo modo, Adotante existente, AdotanteService servico,
                                Consumer<Adotante> aoSalvar, Runnable aoCancelar) {
        getStyleClass().add("tela");

        String titulo;
        String subtitulo;
        switch (modo) {
            case CRIAR_CONTA -> {
                titulo = "Criar conta de adotante";
                subtitulo = "Preencha seus dados para poder pedir a adoção de um pet.";
            }
            case EDITAR_PROPRIO -> {
                titulo = "Editar cadastro";
                subtitulo = "Atualize seu nome, telefone, endereço ou senha.";
            }
            default -> {
                titulo = existente == null ? "Novo adotante" : "Editar adotante";
                subtitulo = "Dados da pessoa interessada em adotar.";
            }
        }
        setTop(Componentes.cabecalho(titulo, subtitulo));

        boolean comSenha = modo != Modo.CADASTRO_PELA_EQUIPE;
        boolean emailObrigatorio = comSenha;

        TextField nome = Componentes.texto("Nome completo");
        TextField telefone = Componentes.texto("(00) 00000-0000");
        TextField endereco = Componentes.texto("Rua, número, bairro, cidade");
        TextField email = Componentes.texto("seu@email.com");
        PasswordField senha = Componentes.senha(modo == Modo.EDITAR_PROPRIO
                ? "Deixe em branco para manter a atual" : "Mínimo de 6 caracteres");
        PasswordField confirmar = Componentes.senha("Repita a senha");
        Label erro = Componentes.erro();

        if (existente != null) {
            nome.setText(existente.getNome());
            telefone.setText(existente.getTelefone());
            endereco.setText(existente.getEndereco());
            email.setText(existente.getEmail() == null ? "" : existente.getEmail());
        }

        VBox formulario = Componentes.cartao(14,
                Componentes.campo("Nome *", nome),
                Componentes.campo("Telefone *", telefone),
                Componentes.campo("Endereço *", endereco),
                Componentes.campo(emailObrigatorio ? "E-mail * (usado para entrar)" : "E-mail", email));
        if (comSenha) {
            formulario.getChildren().addAll(
                    Componentes.campo(modo == Modo.EDITAR_PROPRIO ? "Nova senha" : "Senha *", senha),
                    Componentes.campo(modo == Modo.EDITAR_PROPRIO ? "Confirmar nova senha" : "Confirmar senha *", confirmar));
        }

        Runnable salvar = () -> {
            erro.setText("");
            try {
                if (comSenha && !senha.getText().equals(confirmar.getText())) {
                    erro.setText("As senhas não conferem.");
                    return;
                }
                Adotante a = existente == null
                        ? new Adotante()
                        : servico.buscar(existente.getId()).orElse(existente);
                a.setNome(nome.getText().trim());
                a.setTelefone(telefone.getText().trim());
                a.setEndereco(endereco.getText().trim());
                a.setEmail(email.getText().trim());

                switch (modo) {
                    case CRIAR_CONTA -> servico.cadastrarComConta(a, senha.getText());
                    case EDITAR_PROPRIO -> {
                        servico.atualizar(a);
                        if (!senha.getText().isEmpty()) {
                            servico.alterarSenha(a.getId(), senha.getText());
                        }
                    }
                    default -> {
                        if (a.getId() == 0) {
                            servico.cadastrar(a);
                        } else {
                            servico.atualizar(a);
                        }
                    }
                }
                aoSalvar.accept(a);
            } catch (IllegalArgumentException | IllegalStateException e) {
                erro.setText(e.getMessage());
            } catch (ErroBanco e) {
                erro.setText("Não foi possível salvar. Tente novamente.");
            }
        };

        HBox botoes = new HBox(12,
                Componentes.primario("Salvar", salvar),
                Componentes.secundario(modo == Modo.CRIAR_CONTA ? "Voltar" : "Cancelar", aoCancelar));
        botoes.setAlignment(Pos.CENTER_LEFT);
        formulario.getChildren().addAll(erro, botoes);
        formulario.setMaxWidth(560);

        VBox centro = new VBox(formulario);
        centro.setPadding(new Insets(8, 32, 32, 32));
        centro.setAlignment(Pos.TOP_CENTER);
        setCenter(Componentes.rolavel(centro));
    }
}
