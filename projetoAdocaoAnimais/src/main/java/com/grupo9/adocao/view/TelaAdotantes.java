package com.grupo9.adocao.view;

import com.grupo9.adocao.model.Adotante;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.AdotanteService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Lista de pessoas interessadas em adotar, com busca por nome (equipe). */
public class TelaAdotantes extends BorderPane {

    private final AdotanteService servico;
    private final TableView<Adotante> tabela = Componentes.tabela();
    private final TextField busca = Componentes.texto("Buscar por nome");

    public TelaAdotantes(AdotanteService servico, Runnable aoNovo, Consumer<Adotante> aoEditar) {
        this.servico = servico;
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho("Adotantes",
                "Pessoas interessadas em adotar. Dê dois cliques em uma linha para editar."));

        Componentes.colunas(tabela,
                Componentes.coluna("Nome", 180, Adotante::getNome),
                Componentes.coluna("Telefone", 120, Adotante::getTelefone),
                Componentes.coluna("E-mail", 180, a -> a.getEmail() == null ? "—" : a.getEmail()),
                Componentes.coluna("Endereço", 220, a -> a.getEndereco() == null ? "—" : a.getEndereco()),
                Componentes.coluna("Tem conta?", 90, a -> a.isTemConta() ? "Sim" : "Não"),
                Componentes.coluna("Cadastro", 100, a -> Componentes.data(a.getDataCadastro())));

        tabela.setRowFactory(t -> {
            TableRow<Adotante> linha = new TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !linha.isEmpty()) {
                    aoEditar.accept(linha.getItem());
                }
            });
            return linha;
        });
        busca.textProperty().addListener((o, antes, depois) -> carregar());
        HBox.setHgrow(busca, Priority.ALWAYS);

        HBox barra = new HBox(12, busca,
                Componentes.primario("Novo adotante", aoNovo),
                Componentes.secundario("Editar", () -> {
                    Adotante a = tabela.getSelectionModel().getSelectedItem();
                    if (a == null) {
                        Componentes.atencao(this, "Escolha um adotante", "Clique em uma pessoa da lista para editar.");
                    } else {
                        aoEditar.accept(a);
                    }
                }),
                Componentes.secundario("Remover", this::remover));
        barra.setAlignment(Pos.CENTER_LEFT);

        VBox centro = new VBox(14, barra, tabela);
        centro.setPadding(new Insets(0, 32, 32, 32));
        setCenter(centro);
        carregar();
    }

    private void carregar() {
        try {
            tabela.getItems().setAll(servico.buscarPorNome(busca.getText()));
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível carregar os adotantes.");
        }
    }

    private void remover() {
        Adotante a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) {
            Componentes.atencao(this, "Escolha um adotante", "Clique em uma pessoa da lista para remover.");
            return;
        }
        if (!Componentes.confirmar(this, "Remover " + a.getNome() + "?",
                "O cadastro será apagado.", "Remover")) {
            return;
        }
        try {
            servico.remover(a.getId());
        } catch (IllegalStateException | IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível remover", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível remover o adotante.");
        }
        carregar();
    }
}
