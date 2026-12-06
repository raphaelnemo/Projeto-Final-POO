package br.edu.ifsudestemg.agendamento.controller;

import java.io.IOException;
import java.math.BigDecimal;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.AgendamentoDAO;
import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.AgendamentoDAOJDBC;
import br.edu.ifsudestemg.agendamento.dao.impl.AulaDAOJDBC;
import br.edu.ifsudestemg.agendamento.model.Agendamento;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;
import br.edu.ifsudestemg.agendamento.model.StatusAgendamento;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador da tela de inscrição e consulta de aulas pelo Aluno (AgendamentoView.fxml).
 */
public class AgendamentoController {

    // Inversão de Dependência: declara apenas as interfaces DAO
    private final AgendamentoDAO agendamentoDAO;
    private final AulaDAO aulaDAO;

    @FXML
    private ComboBox<ModalidadeAula> cbFiltroModalidade;

    @FXML
    private ComboBox<AulaOficina> cbAulaDisponivel;

    @FXML
    private TextField txtObservacoes;

    @FXML
    private Label lblStatusAgendamento;

    @FXML
    private TableView<Agendamento> tabelaAgendamentos;

    @FXML
    private TableColumn<Agendamento, Long> colId;

    @FXML
    private TableColumn<Agendamento, String> colAula;

    @FXML
    private TableColumn<Agendamento, StatusAgendamento> colStatus;

    @FXML
    private TableColumn<Agendamento, BigDecimal> colValorPago;

    public AgendamentoController() {
        this(new AgendamentoDAOJDBC(), new AulaDAOJDBC());
    }

    public AgendamentoController(AgendamentoDAO agendamentoDAO, AulaDAO aulaDAO) {
        this.agendamentoDAO = agendamentoDAO;
        this.aulaDAO = aulaDAO;
    }

    @FXML
    public void initialize() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (cbAulaDisponivel != null) {
            cbAulaDisponivel.getItems().setAll(aulaDAO.listarTodas());
        }
    }

    @FXML
    public void handleConfirmarInscricao() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusAgendamento != null) {
            lblStatusAgendamento.setText("Inscrição pendente de implementação (" + agendamentoDAO.getClass().getSimpleName() + ").");
        }
    }

    @FXML
    public void handleCancelarInscricao() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusAgendamento != null) {
            lblStatusAgendamento.setText("Cancelamento de inscrição pendente de implementação.");
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/MainView.fxml");
    }
}