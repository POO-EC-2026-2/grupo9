package com.grupo9.adocao.view;

import com.grupo9.adocao.model.SolicitacaoAdocao;
import com.grupo9.adocao.model.StatusAdocao;
import com.grupo9.adocao.model.Usuario;
import com.grupo9.adocao.persistencia.ErroBanco;
import com.grupo9.adocao.service.AdocaoService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** Controle das adoções: a equipe consulta os pedidos e atualiza o status. */
public class TelaSolicitacoes extends BorderPane {

    private final AdocaoService servico;
    private final Usuario responsavel;
    private final TableView<SolicitacaoAdocao> tabela = Componentes.tabela();
    private final ComboBox<String> filtro;
    private final TextField observacao = Componentes.texto("Observação (opcional): motivo, resultado da visita...");
    private final Button analise;
    private final Button aprovar;
    private final Button recusar;

    public TelaSolicitacoes(AdocaoService servico, Usuario responsavel) {
        this.servico = servico;
        this.responsavel = responsavel;
        getStyleClass().add("tela");
        setTop(Componentes.cabecalho("Solicitações de adoção",
                "Consulte os pedidos e atualize a situação de cada um."));

        List<String> opcoes = new ArrayList<>();
        opcoes.add("Todas as solicitações");
        for (StatusAdocao s : StatusAdocao.values()) {
            opcoes.add(s.getRotulo());
        }
        filtro = Componentes.combo(opcoes, s -> s);
        filtro.setValue(opcoes.get(0));
        filtro.setOnAction(e -> carregar());

        Componentes.colunas(tabela,
                Componentes.coluna("Data", 90, s -> Componentes.data(s.getDataSolicitacao())),
                Componentes.coluna("Pet", 120, s -> s.getPet().getNome()),
                Componentes.coluna("Adotante", 170, s -> s.getAdotante().getNome()),
                Componentes.coluna("Telefone", 120, s -> s.getAdotante().getTelefone()),
                Componentes.coluna("Situação", 100, s -> s.getStatus().getRotulo()),
                Componentes.coluna("Atualizado por", 130,
                        s -> s.getResponsavel() == null ? "—" : s.getResponsavel().getNome()),
                Componentes.coluna("Observação", 200,
                        s -> s.getObservacao() == null ? "" : s.getObservacao()));

        analise = Componentes.secundario("Em análise", () -> mudar(StatusAdocao.EM_ANALISE));
        aprovar = Componentes.primario("Aprovar adoção", () -> mudar(StatusAdocao.APROVADA));
        recusar = Componentes.secundario("Recusar", () -> mudar(StatusAdocao.RECUSADA));
        atualizarBotoes();
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> atualizarBotoes());

        HBox.setHgrow(observacao, Priority.ALWAYS);
        HBox acoes = new HBox(12, observacao, analise, aprovar, recusar);
        acoes.setAlignment(Pos.CENTER_LEFT);

        Label dica = new Label("Ao aprovar, o pet passa a \"Adotado\" e os outros pedidos abertos para ele são recusados.");
        dica.getStyleClass().add("subtitulo");

        VBox centro = new VBox(14, filtro, tabela, acoes, dica);
        centro.setPadding(new Insets(0, 32, 32, 32));
        setCenter(centro);
        carregar();
    }

    private void carregar() {
        try {
            int escolhido = filtro.getSelectionModel().getSelectedIndex();
            tabela.getItems().setAll(escolhido <= 0
                    ? servico.listar()
                    : servico.listarPorStatus(StatusAdocao.values()[escolhido - 1]));
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível carregar as solicitações.");
        }
    }

    private void atualizarBotoes() {
        SolicitacaoAdocao s = tabela.getSelectionModel().getSelectedItem();
        boolean desligar = s == null || !s.getStatus().isAberta();
        analise.setDisable(desligar || s.getStatus() == StatusAdocao.EM_ANALISE);
        aprovar.setDisable(desligar);
        recusar.setDisable(desligar);
    }

    private void mudar(StatusAdocao novo) {
        SolicitacaoAdocao s = tabela.getSelectionModel().getSelectedItem();
        if (s == null) {
            Componentes.atencao(this, "Escolha uma solicitação", "Clique em um pedido da lista primeiro.");
            return;
        }
        if (novo == StatusAdocao.APROVADA && !Componentes.confirmar(this,
                "Aprovar a adoção de " + s.getPet().getNome() + "?",
                s.getAdotante().getNome() + " será o(a) adotante, e os outros pedidos para este pet serão recusados.",
                "Aprovar")) {
            return;
        }
        try {
            String texto = observacao.getText().isBlank() ? null : observacao.getText().trim();
            servico.atualizarStatus(s.getId(), novo, responsavel, texto);
            observacao.clear();
            if (novo == StatusAdocao.APROVADA) {
                Componentes.sucesso(this, "Adoção aprovada!", s.getPet().getNome() + " encontrou um lar.");
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            Componentes.atencao(this, "Não foi possível atualizar", e.getMessage());
        } catch (ErroBanco e) {
            Componentes.atencao(this, "Erro", "Não foi possível salvar a alteração.");
        }
        carregar();
    }
}
