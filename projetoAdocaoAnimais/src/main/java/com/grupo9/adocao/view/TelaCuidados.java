package com.grupo9.adocao.view;

import com.grupo9.adocao.model.Cuidado;
import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.TipoCuidado;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.CadastroPetService;
import com.grupo9.adocao.service.CuidadoService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/** Registro de vacinas, medicamentos e atendimentos de cada pet (veterinário e administrador). */
public class TelaCuidados extends BorderPane {

    private static final int DIAS_AVISO = 30;

    private final CuidadoService cuidados;
    private final Usuario responsavel;
    private final ComboBox<Pet> pets;
    private final TableView<Cuidado> tabela = Componentes.tabela();
    private final VBox proximos = new VBox(4);
    private final Label erro = Componentes.erro();

    private final ComboBox<TipoCuidado> tipo = Componentes.combo(List.of(TipoCuidado.values()), TipoCuidado::getRotulo);
    private final TextField descricao = Componentes.texto("Nome da vacina, do medicamento ou motivo");
    private final DatePicker data = new DatePicker(LocalDate.now());
    private final DatePicker proxima = new DatePicker();
    private final TextField observacao = Componentes.texto("Dose, laudo, instruções...");

    public TelaCuidados(CuidadoService cuidados, CadastroPetService servicoPets, Usuario responsavel) {
        this.cuidados = cuidados;
        this.responsavel = responsavel;
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho("Cuidados com a saúde",
                "Consulte e registre vacinas, medicamentos e atendimentos de cada pet."));

        pets = Componentes.combo(servicoPets.listar(), p -> p.getNome() + " (" + p.getEspecie() + ")");
        pets.setPromptText("Escolha um pet");
        pets.setOnAction(e -> carregar());

        tipo.setValue(TipoCuidado.VACINA);
        data.getStyleClass().add("campo");
        proxima.getStyleClass().add("campo");
        proxima.setPromptText("opcional");
        data.setMaxWidth(Double.MAX_VALUE);
        proxima.setMaxWidth(Double.MAX_VALUE);

        Componentes.colunas(tabela,
                Componentes.coluna("Data", 90, c -> Componentes.data(c.getData())),
                Componentes.coluna("Tipo", 110, c -> c.getTipo().getRotulo()),
                Componentes.coluna("Descrição", 200, Cuidado::getDescricao),
                Componentes.coluna("Próxima data", 100, c -> Componentes.data(c.getProximaData())),
                Componentes.coluna("Registrado por", 140,
                        c -> c.getResponsavel() == null ? "—" : c.getResponsavel().getNome()),
                Componentes.coluna("Observação", 200, c -> c.getObservacao() == null ? "" : c.getObservacao()));

        Button remover = Componentes.secundario("Remover registro", this::remover);
        HBox barraPet = new HBox(12, pets, remover);
        barraPet.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(pets, Priority.ALWAYS);

        HBox linhaForm = new HBox(14,
                crescer(Componentes.campo("Tipo", tipo)),
                crescer(Componentes.campo("Descrição *", descricao)),
                crescer(Componentes.campo("Data *", data)),
                crescer(Componentes.campo("Próxima data", proxima)));
        VBox formulario = Componentes.cartao(12,
                Componentes.tituloSecao("Novo registro"), linhaForm,
                Componentes.campo("Observação", observacao), erro,
                Componentes.primario("Registrar", this::registrar));

        VBox cartaoProximos = Componentes.cartao(6,
                Componentes.tituloSecao("Retornos e reforços nos próximos " + DIAS_AVISO + " dias"), proximos);

        VBox centro = new VBox(14, barraPet, tabela, formulario, cartaoProximos);
        tabela.setMinHeight(180);
        centro.setPadding(new Insets(0, 32, 32, 32));
        setCenter(Componentes.rolavel(centro));

        if (pets.getItems().isEmpty()) {
            pets.setPromptText("Nenhum pet cadastrado");
        } else {
            pets.getSelectionModel().selectFirst();
        }
        carregar();
    }

    private void carregar() {
        try {
            Pet pet = pets.getValue();
            tabela.getItems().setAll(pet == null ? List.of() : cuidados.listarPorPet(pet.getId()));

            proximos.getChildren().clear();
            Date limite = Componentes.paraDate(LocalDate.now().plusDays(DIAS_AVISO));
            List<Cuidado> lista = cuidados.proximosVencimentos(limite);
            if (lista.isEmpty()) {
                Label vazio = new Label("Nenhum retorno ou reforço previsto.");
                vazio.getStyleClass().add("subtitulo");
                proximos.getChildren().add(vazio);
            }
            for (Cuidado c : lista) {
                Label linha = new Label(Componentes.data(c.getProximaData()) + "  ·  " + c.getPet().getNome()
                        + " — " + c.getDescricao() + " (" + c.getTipo().getRotulo() + ")");
                linha.getStyleClass().add("valor");
                proximos.getChildren().add(linha);
            }
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível carregar os cuidados.");
        }
    }

    private void registrar() {
        erro.setText("");
        Pet pet = pets.getValue();
        if (pet == null) {
            erro.setText("Escolha um pet antes de registrar.");
            return;
        }
        try {
            cuidados.registrar(pet, tipo.getValue(), descricao.getText(),
                    Componentes.paraDate(data.getValue()), Componentes.paraDate(proxima.getValue()),
                    responsavel, observacao.getText().isBlank() ? null : observacao.getText().trim());
            descricao.clear();
            observacao.clear();
            proxima.setValue(null);
            carregar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            erro.setText(e.getMessage());
        } catch (ErroBanco e) {
            erro.setText("Não foi possível salvar. Tente novamente.");
        }
    }

    private void remover() {
        Cuidado c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) {
            Componentes.atencao(this, "Escolha um registro", "Clique em um registro da lista para remover.");
            return;
        }
        if (!Componentes.confirmar(this, "Remover este registro?",
                c.getTipo().getRotulo() + ": " + c.getDescricao(), "Remover")) {
            return;
        }
        try {
            cuidados.remover(c.getId());
        } catch (IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível remover", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível remover o registro.");
        }
        carregar();
    }

    private static VBox crescer(VBox caixa) {
        HBox.setHgrow(caixa, Priority.ALWAYS);
        return caixa;
    }
}
