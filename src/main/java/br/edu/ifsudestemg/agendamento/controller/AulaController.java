package br.edu.ifsudestemg.agendamento.controller;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.dao.EspacoDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.AulaDAOJDBC;
import br.edu.ifsudestemg.agendamento.dao.impl.EspacoDAOJDBC;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.Espaco;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Controlador da tela de criação de aulas e oficinas pelo Instrutor (AulaView.fxml).
 */
public class AulaController {

    // Inversão de Dependência: declara apenas as interfaces DAO
    private final AulaDAO aulaDAO;
    private final EspacoDAO espacoDAO;

    @FXML
    private TextField txtTituloAula;

    @FXML
    private ComboBox<ModalidadeAula> cbModalidade;

    @FXML
    private ComboBox<Espaco> cbEspaco;

    @FXML
    private DatePicker dpDataAula;

    @FXML
    private TextField txtHoraInicio;

    @FXML
    private TextField txtHoraFim;

    @FXML
    private TextField txtVagas;

    @FXML
    private TextField txtValorInscricao;

    @FXML
    private TextArea txtDescricaoAula;

    @FXML
    private Label lblStatusAula;

    @FXML
    private TableView<AulaOficina> tabelaAulas;

    @FXML
    private TableColumn<AulaOficina, Long> colId;

    @FXML
    private TableColumn<AulaOficina, String> colTitulo;

    @FXML
    private TableColumn<AulaOficina, ModalidadeAula> colModalidade;

    @FXML
    private TableColumn<AulaOficina, Integer> colVagas;

    @FXML
    private TableColumn<AulaOficina, BigDecimal> colValor;

    public AulaController() {
        this(new AulaDAOJDBC(), new EspacoDAOJDBC());
    }

    public AulaController(AulaDAO aulaDAO, EspacoDAO espacoDAO) {
        this.aulaDAO = aulaDAO;
        this.espacoDAO = espacoDAO;
    }

    @FXML
    public void initialize() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (cbModalidade != null) {
            cbModalidade.getItems().setAll(ModalidadeAula.values());
        }
        if (cbEspaco != null) {
            cbEspaco.getItems().setAll(espacoDAO.listarTodos());
        }
    }

    @FXML
    public void handleCadastrarAula() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusAula != null) {
            lblStatusAula.setText("Cadastro de aula pendente de implementação (" + aulaDAO.getClass().getSimpleName() + ").");
        }
    }

    @FXML
    public void handleCancelarAula() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusAula != null) {
            lblStatusAula.setText("Remoção de aula pendente de implementação.");
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/MainView.fxml");
    }
}
