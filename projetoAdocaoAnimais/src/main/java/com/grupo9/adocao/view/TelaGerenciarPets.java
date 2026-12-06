package com.grupo9.adocao.view;

import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.CadastroPetService;
import javafx.geometry.Insets;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Lista de todos os pets com ações de cadastrar, editar e remover (só administrador). */
public class TelaGerenciarPets extends BorderPane {

    private final CadastroPetService servico;
    private final TableView<Pet> tabela = Componentes.tabela();

    public TelaGerenciarPets(CadastroPetService servico, Runnable aoNovo, Consumer<Pet> aoEditar) {
        this.servico = servico;
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho("Pets cadastrados",
                "Cadastre, edite e acompanhe os animais. Dê dois cliques em um pet para editar."));

        Componentes.colunas(tabela,
                Componentes.coluna("Nome", 180, Pet::getNome),
                Componentes.coluna("Espécie", 100, Pet::getEspecie),
                Componentes.coluna("Sexo", 90, Pet::getSexo),
                Componentes.coluna("Porte", 90, Pet::getPorte),
                Componentes.coluna("Idade", 110, p -> p.getIdade() == null ? "—" : p.getIdade()),
                Componentes.coluna("Situação", 120, p -> p.getStatus().getRotulo()));

        tabela.setRowFactory(t -> {
            TableRow<Pet> linha = new TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !linha.isEmpty()) {
                    aoEditar.accept(linha.getItem());
                }
            });
            return linha;
        });

        HBox barra = new HBox(12,
                Componentes.primario("Novo pet", aoNovo),
                Componentes.secundario("Editar", () -> {
                    Pet p = tabela.getSelectionModel().getSelectedItem();
                    if (p == null) {
                        Componentes.atencao(this, "Escolha um pet", "Clique em um pet da lista para editar.");
                    } else {
                        aoEditar.accept(p);
                    }
                }),
                Componentes.secundario("Remover", this::remover));

        VBox centro = new VBox(14, barra, tabela);
        centro.setPadding(new Insets(0, 32, 32, 32));
        setCenter(centro);
        carregar();
    }

    private void carregar() {
        try {
            tabela.getItems().setAll(servico.listar());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível carregar os pets.");
        }
    }

    private void remover() {
        Pet p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            Componentes.atencao(this, "Escolha um pet", "Clique em um pet da lista para remover.");
            return;
        }
        if (!Componentes.confirmar(this, "Remover " + p.getNome() + "?",
                "O cadastro, os cuidados e as perguntas deste pet serão apagados.", "Remover")) {
            return;
        }
        try {
            servico.remover(p.getId());
        } catch (IllegalStateException | IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível remover", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível remover o pet.");
        }
        carregar();
    }
}
