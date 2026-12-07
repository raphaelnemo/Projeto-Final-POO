package br.edu.ifsudestemg.agendamento.controller;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.AgendamentoDAO;
import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.AgendamentoDAOJDBC;
import br.edu.ifsudestemg.agendamento.dao.impl.AulaDAOJDBC;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.model.Agendamento;
import br.edu.ifsudestemg.agendamento.model.Aluno;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;
import br.edu.ifsudestemg.agendamento.model.StatusAgendamento;
import br.edu.ifsudestemg.agendamento.model.Usuario;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AgendamentoController {

    private final AgendamentoDAO agendamentoDAO;
    private final AulaDAO aulaDAO;

    @FXML private ComboBox<ModalidadeAula> cbFiltroModalidade;
    @FXML private ComboBox<AulaOficina> cbAulaDisponivel;
    @FXML private TextField txtObservacoes;
    @FXML private Label lblStatusAgendamento;

    @FXML private TableView<Agendamento> tabelaAgendamentos;
    @FXML private TableColumn<Agendamento, Long> colId;
    @FXML private TableColumn<Agendamento, String> colAula;
    @FXML private TableColumn<Agendamento, StatusAgendamento> colStatus;
    @FXML private TableColumn<Agendamento, BigDecimal> colValorPago;

    public AgendamentoController() {
        this(new AgendamentoDAOJDBC(), new AulaDAOJDBC());
    }

    public AgendamentoController(AgendamentoDAO agendamentoDAO, AulaDAO aulaDAO) {
        this.agendamentoDAO = agendamentoDAO;
        this.aulaDAO = aulaDAO;
    }

    @FXML
    public void initialize() {
        configurarColunas();
        configurarCombos();
        try {
            cbFiltroModalidade.getItems().setAll(ModalidadeAula.values());
            cbAulaDisponivel.getItems().setAll(aulaDAO.listarTodas());
            atualizarTabela();
        } catch (RuntimeException e) {
            mostrarStatus("Não foi possível carregar os dados: " + e.getMessage(), true);
        }
    }

    private void configurarCombos() {
        cbFiltroModalidade.valueProperty().addListener((obs, antigo, modalidade) -> {
            try {
                if (modalidade == null) {
                    cbAulaDisponivel.getItems().setAll(aulaDAO.listarTodas());
                } else {
                    cbAulaDisponivel.getItems().setAll(aulaDAO.filtrarPorModalidade(modalidade));
                }
            } catch (RuntimeException e) {
                mostrarStatus("Erro ao filtrar aulas: " + e.getMessage(), true);
            }
        });

        cbAulaDisponivel.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AulaOficina item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitulo() + " (" + item.getModalidade() + " - R$ " + item.getValorInscricao() + ")");
            }
        });
        cbAulaDisponivel.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(AulaOficina item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitulo() + " (" + item.getModalidade() + " - R$ " + item.getValorInscricao() + ")");
            }
        });
    }

    private void configurarColunas() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colAula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAulaOficina() != null ? c.getValue().getAulaOficina().getTitulo() : "-"
        ));
        colStatus.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatus()));
        colValorPago.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getValorPago()));
    }

    @FXML
    public void handleConfirmarInscricao() {
        Usuario logado = MainController.getUsuarioLogado();
        if (!(logado instanceof Aluno aluno)) {
            mostrarStatus("Sessão inválida: faça login como Aluno.", true);
            return;
        }

        AulaOficina aula = cbAulaDisponivel.getValue();
        if (aula == null) {
            mostrarStatus("Selecione uma aula ou oficina.", true);
            cbAulaDisponivel.requestFocus();
            return;
        }

        String observacoes = txtObservacoes.getText() == null ? null : txtObservacoes.getText().trim();

        try {
            BigDecimal valor = aula.getValorInscricao() != null ? aula.getValorInscricao() : BigDecimal.ZERO;
            Agendamento novo = new Agendamento(
                    null,
                    LocalDateTime.now(),
                    StatusAgendamento.CONFIRMADO,
                    valor,
                    observacoes,
                    aula,
                    aluno
            );
            agendamentoDAO.inserir(novo);
            mostrarStatus("Inscrição confirmada com sucesso!", false);
            txtObservacoes.clear();
            cbAulaDisponivel.getSelectionModel().clearSelection();
            atualizarTabela();
        } catch (ValidacaoException e) {
            mostrarStatus(e.getMessage(), true);
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao realizar inscrição: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleCancelarInscricao() {
        Agendamento selecionado = tabelaAgendamentos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarStatus("Selecione uma inscrição na tabela para cancelar.", true);
            return;
        }
        try {
            agendamentoDAO.deletarPorId(selecionado.getId());
            mostrarStatus("Inscrição cancelada com sucesso.", false);
            atualizarTabela();
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao cancelar inscrição: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        App.trocarTela("/view/MainView.fxml");
    }

    private void atualizarTabela() {
        Usuario logado = MainController.getUsuarioLogado();
        if (logado instanceof Aluno aluno && aluno.getId() != null) {
            tabelaAgendamentos.getItems().setAll(agendamentoDAO.listarPorAluno(aluno.getId()));
        } else {
            tabelaAgendamentos.getItems().setAll(agendamentoDAO.listarTodos());
        }
    }

    private void mostrarStatus(String msg, boolean erro) {
        lblStatusAgendamento.setText(msg);
        lblStatusAgendamento.setStyle(erro ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #0f766e;");
    }
}
