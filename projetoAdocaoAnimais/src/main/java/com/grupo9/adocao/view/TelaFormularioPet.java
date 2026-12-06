package com.grupo9.adocao.view;

import com.grupo9.adocao.model.Pet;
import com.grupo9.adocao.model.StatusPet;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.CadastroPetService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Formulário para cadastrar um pet novo ou editar um existente (só administrador). */
public class TelaFormularioPet extends BorderPane {

    private static final String PASTA_FOTOS = "fotos";

    private final ObservableList<String> fotos = FXCollections.observableArrayList();
    private final Label erro = Componentes.erro();

    public TelaFormularioPet(CadastroPetService servico, Pet existente,
                             Consumer<Pet> aoSalvar, Runnable aoCancelar) {
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho(existente == null ? "Novo pet" : "Editar " + existente.getNome(),
                "Os campos com * são obrigatórios. Vacinas e medicamentos são registrados em \"Cuidados\"."));

        TextField nome = Componentes.texto("Nome do pet");
        ComboBox<String> especie = Componentes.combo(
                comValorAtual(List.of("Cachorro", "Gato"), existente == null ? null : existente.getEspecie()), s -> s);
        ComboBox<String> sexo = Componentes.combo(
                comValorAtual(List.of("Macho", "Fêmea"), existente == null ? null : existente.getSexo()), s -> s);
        ComboBox<String> porte = Componentes.combo(
                comValorAtual(List.of("Pequeno", "Médio", "Grande"), existente == null ? null : existente.getPorte()), s -> s);
        TextField idade = Componentes.texto("ex.: 3 anos, 6 meses");

        TextArea descricao = new TextArea();
        descricao.setPromptText("Conte um pouco sobre a personalidade do pet");
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        descricao.getStyleClass().add("campo-pergunta");

        CheckBox castrado = new CheckBox("Castrado");
        CheckBox vermifugado = new CheckBox("Vermifugado");
        CheckBox criancas = new CheckBox("Convive bem com crianças");
        CheckBox outrosAnimais = new CheckBox("Convive bem com outros animais");

        TextArea observacoes = new TextArea();
        observacoes.setPromptText("Cuidados especiais, medos, rotina...");
        observacoes.setPrefRowCount(3);
        observacoes.setWrapText(true);
        observacoes.getStyleClass().add("campo-pergunta");

        ComboBox<StatusPet> status = Componentes.combo(List.of(StatusPet.values()), StatusPet::getRotulo);
        status.setValue(StatusPet.DISPONIVEL);

        if (existente != null) {
            nome.setText(existente.getNome());
            especie.setValue(existente.getEspecie());
            sexo.setValue(existente.getSexo());
            porte.setValue(existente.getPorte());
            idade.setText(existente.getIdade() == null ? "" : existente.getIdade());
            descricao.setText(existente.getDescricao() == null ? "" : existente.getDescricao());
            castrado.setSelected(existente.isCastrado());
            vermifugado.setSelected(existente.isVermifugado());
            criancas.setSelected(existente.isConviveComCriancas());
            outrosAnimais.setSelected(existente.isConviveComOutrosAnimais());
            observacoes.setText(existente.getObservacoes() == null ? "" : existente.getObservacoes());
            status.setValue(existente.getStatus());
            fotos.setAll(existente.getFotos());
        }

        HBox linhaBasica = new HBox(14, crescer(Componentes.campo("Espécie *", especie)),
                crescer(Componentes.campo("Sexo *", sexo)), crescer(Componentes.campo("Porte *", porte)));

        VBox dados = Componentes.cartao(14,
                Componentes.tituloSecao("Dados do pet"),
                Componentes.campo("Nome *", nome), linhaBasica,
                Componentes.campo("Idade", idade),
                Componentes.campo("Descrição", descricao));
        if (existente != null) {
            dados.getChildren().add(Componentes.campo("Situação", status));
        }

        VBox saude = Componentes.cartao(10,
                Componentes.tituloSecao("Saúde e comportamento"),
                castrado, vermifugado, criancas, outrosAnimais,
                Componentes.campo("Observações", observacoes));

        VBox cartaoFotos = Componentes.cartao(10,
                Componentes.tituloSecao("Fotos"), montarFotos());

        Runnable salvar = () -> {
            erro.setText("");
            try {
                Pet p = existente == null ? new Pet() : servico.buscar(existente.getId()).orElse(existente);
                p.setNome(nome.getText().trim());
                p.setEspecie(especie.getValue());
                p.setSexo(sexo.getValue());
                p.setPorte(porte.getValue());
                p.setIdade(idade.getText().trim());
                p.setDescricao(descricao.getText().trim());
                p.setFotos(fotos.toArray(new String[0]));
                p.setCastrado(castrado.isSelected());
                p.setVermifugado(vermifugado.isSelected());
                p.setConviveComCriancas(criancas.isSelected());
                p.setConviveComOutrosAnimais(outrosAnimais.isSelected());
                p.setObservacoes(observacoes.getText().trim());
                if (existente != null) {
                    p.setStatus(status.getValue());
                    servico.atualizar(p);
                } else {
                    servico.cadastrar(p);
                }
                aoSalvar.accept(p);
            } catch (IllegalArgumentException | IllegalStateException e) {
                erro.setText(e.getMessage());
            } catch (ErroBanco e) {
                erro.setText("Não foi possível salvar. Tente novamente.");
            }
        };

        HBox botoes = new HBox(12, Componentes.primario("Salvar", salvar),
                Componentes.secundario("Cancelar", aoCancelar));
        botoes.setAlignment(Pos.CENTER_LEFT);

        VBox coluna = new VBox(18, dados, saude, cartaoFotos, erro, botoes);
        coluna.setMaxWidth(720);
        VBox centro = new VBox(coluna);
        centro.setAlignment(Pos.TOP_CENTER);
        centro.setPadding(new Insets(8, 32, 32, 32));
        setCenter(Componentes.rolavel(centro));
    }

    private VBox montarFotos() {
        ListView<String> lista = new ListView<>(fotos);
        lista.setPrefHeight(130);
        lista.setPlaceholder(new Label("Nenhuma foto. Sem foto, o pet aparece com a inicial do nome."));
        lista.setCellFactory(l -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(String item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? null : item.substring(item.lastIndexOf('/') + 1));
            }
        });

        Button adicionar = Componentes.secundario("Adicionar fotos", () -> {
            FileChooser escolha = new FileChooser();
            escolha.setTitle("Escolher fotos do pet");
            escolha.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imagens", "*.jpg", "*.jpeg", "*.png", "*.gif"));
            List<File> arquivos = escolha.showOpenMultipleDialog(Componentes.janela(this));
            if (arquivos == null) {
                return;
            }
            try {
                for (File arquivo : arquivos) {
                    fotos.add(guardarFoto(arquivo));
                }
            } catch (IOException e) {
                erro.setText("Não foi possível copiar a foto: " + e.getMessage());
            }
        });
        Button remover = Componentes.secundario("Remover foto", () -> {
            String selecionada = lista.getSelectionModel().getSelectedItem();
            if (selecionada != null) {
                fotos.remove(selecionada);
            }
        });
        Button subir = Componentes.secundario("Tornar principal", () -> {
            int i = lista.getSelectionModel().getSelectedIndex();
            if (i > 0) {
                String foto = fotos.remove(i);
                fotos.add(0, foto);
                lista.getSelectionModel().select(0);
            }
        });

        Label dica = new Label("A primeira foto aparece no bloco da tela inicial.");
        dica.getStyleClass().add("subtitulo");
        HBox acoes = new HBox(10, adicionar, subir, remover);
        return new VBox(10, lista, acoes, dica);
    }

    /** Copia a foto para a pasta "fotos" ao lado do banco e devolve o endereço da cópia. */
    private static String guardarFoto(File origem) throws IOException {
        Path pasta = Path.of(PASTA_FOTOS);
        Files.createDirectories(pasta);
        String nomeSeguro = origem.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        Path destino = pasta.resolve(System.currentTimeMillis() + "-" + nomeSeguro);
        Files.copy(origem.toPath(), destino);
        return destino.toAbsolutePath().toUri().toString();
    }

    private static List<String> comValorAtual(List<String> opcoes, String atual) {
        List<String> lista = new ArrayList<>(opcoes);
        if (atual != null && !atual.isBlank() && !lista.contains(atual)) {
            lista.add(atual);
        }
        return lista;
    }

    private static VBox crescer(VBox caixa) {
        HBox.setHgrow(caixa, javafx.scene.layout.Priority.ALWAYS);
        return caixa;
    }
}
