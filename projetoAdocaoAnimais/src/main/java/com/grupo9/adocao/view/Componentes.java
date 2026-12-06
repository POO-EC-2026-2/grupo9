package com.grupo9.adocao.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.function.Function;

/** Peças reutilizadas pelas telas de formulário e de listagem. */
final class Componentes {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Componentes() { }

    // ---------- datas ----------

    static String data(Date data) {
        return data == null ? "—" : data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(DATA);
    }

    static Date paraDate(LocalDate data) {
        return data == null ? null : Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    // ---------- janela e avisos ----------

    static Window janela(Node no) {
        return no.getScene() == null ? null : no.getScene().getWindow();
    }

    static void atencao(Node origem, String titulo, String mensagem) {
        Aviso.mostrar(janela(origem), Aviso.Tipo.ATENCAO, null, titulo, mensagem, "Entendi");
    }

    static void sucesso(Node origem, String titulo, String mensagem) {
        Aviso.mostrar(janela(origem), Aviso.Tipo.SUCESSO, null, titulo, mensagem, "Ok");
    }

    static boolean confirmar(Node origem, String titulo, String mensagem, String sim) {
        return Aviso.confirmar(janela(origem), titulo, mensagem, sim, "Cancelar");
    }

    // ---------- textos e campos ----------

    static VBox cabecalho(String titulo, String subtitulo) {
        Label t = new Label(titulo);
        t.getStyleClass().add("titulo");
        Label s = new Label(subtitulo);
        s.getStyleClass().add("subtitulo");
        s.setWrapText(true);
        VBox caixa = new VBox(4, t, s);
        caixa.setPadding(new Insets(24, 32, 16, 32));
        return caixa;
    }

    static Label tituloSecao(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("secao-titulo");
        return l;
    }

    static VBox campo(String rotulo, Node entrada) {
        Label l = new Label(rotulo);
        l.getStyleClass().add("rotulo");
        return new VBox(4, l, entrada);
    }

    static TextField texto(String dica) {
        TextField t = new TextField();
        t.setPromptText(dica);
        t.getStyleClass().add("campo");
        return t;
    }

    static PasswordField senha(String dica) {
        PasswordField s = new PasswordField();
        s.setPromptText(dica);
        s.getStyleClass().add("campo");
        return s;
    }

    /** Mensagem de erro que só ocupa espaço quando tem texto. */
    static Label erro() {
        Label l = new Label();
        l.getStyleClass().add("erro");
        l.setWrapText(true);
        l.managedProperty().bind(l.textProperty().isNotEmpty());
        l.visibleProperty().bind(l.textProperty().isNotEmpty());
        return l;
    }

    static <T> ComboBox<T> combo(Collection<T> itens, Function<T, String> rotulo) {
        ComboBox<T> combo = new ComboBox<>(FXCollections.observableArrayList(itens));
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : rotulo.apply(item);
            }

            @Override
            public T fromString(String texto) {
                return null;
            }
        });
        combo.getStyleClass().add("campo");
        combo.setMaxWidth(Double.MAX_VALUE);
        return combo;
    }

    // ---------- botões ----------

    static Button primario(String texto, Runnable acao) {
        return botao(texto, "botao-primario", acao);
    }

    static Button secundario(String texto, Runnable acao) {
        return botao(texto, "botao-secundario", acao);
    }

    private static Button botao(String texto, String estilo, Runnable acao) {
        Button b = new Button(texto);
        b.getStyleClass().addAll(estilo, "botao-largo");
        b.setOnAction(e -> acao.run());
        return b;
    }

    // ---------- tabelas ----------

    static <T> TableView<T> tabela() {
        TableView<T> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nada por aqui ainda."));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        return tabela;
    }

    static <T> TableColumn<T, String> coluna(String titulo, double largura, Function<T, String> valor) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setCellValueFactory(dados -> new SimpleStringProperty(valor.apply(dados.getValue())));
        return c;
    }

    @SafeVarargs
    static <T> void colunas(TableView<T> tabela, TableColumn<T, String>... colunas) {
        tabela.getColumns().addAll(colunas);
    }

    // ---------- layout ----------

    /** Conteúdo com barra de rolagem vertical, para formulários longos. */
    static ScrollPane rolavel(Node conteudo) {
        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("rolagem");
        return rolagem;
    }

    /** Cartão branco que agrupa um formulário ou uma tabela. */
    static VBox cartao(double espacamento, Node... filhos) {
        VBox cartao = new VBox(espacamento, filhos);
        cartao.getStyleClass().add("secao");
        return cartao;
    }
}
