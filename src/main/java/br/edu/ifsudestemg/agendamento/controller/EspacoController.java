package br.edu.ifsudestemg.agendamento.controller;

import java.io.IOException;
import java.math.BigDecimal;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.EspacoDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.EspacoDAOJDBC;
import br.edu.ifsudestemg.agendamento.model.Espaco;
import br.edu.ifsudestemg.agendamento.model.TipoEspaco;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da tela de gestão de espaços físicos pelo Proprietário (EspacoView.fxml).
 */
public class EspacoController {

    // Inversão de Dependência: declara apenas a interface DAO
    private final EspacoDAO espacoDAO;

    @FXML
    private TextField txtNomeEspaco;

    @FXML
    private ComboBox<TipoEspaco> cbTipoEspaco;

    @FXML
    private TextField txtCapacidade;

    @FXML
    private TextField txtValorHora;

    
    @FXML
    private TextField txtLogradouro;

    @FXML
    private TextField txtNumero;

    @FXML
    private TextField txtComplemento;

    @FXML
    private TextField txtBairro;

    @FXML
    private TextField txtCep;

    @FXML
    private TextField txtCidade;

    @FXML
    private TextField txtUf;

    @FXML
    private TextArea txtDescricao;

    @FXML
    private Label lblStatusEspaco;

    @FXML
    private TableView<Espaco> tabelaEspacos;

    @FXML
    private TableColumn<Espaco, Long> colId;

    @FXML
    private TableColumn<Espaco, String> colNome;

    @FXML
    private TableColumn<Espaco, TipoEspaco> colTipo;

    @FXML
    private TableColumn<Espaco, Integer> colCapacidade;

    @FXML
    private TableColumn<Espaco, BigDecimal> colValorHora;

    public EspacoController() {
        this(new EspacoDAOJDBC());
    }

    public EspacoController(EspacoDAO espacoDAO) {
        this.espacoDAO = espacoDAO;
    }

    @FXML
    public void initialize() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (cbTipoEspaco != null) {
            cbTipoEspaco.getItems().setAll(TipoEspaco.values());
        }
    }

    @FXML
    public void handleSalvarEspaco() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusEspaco != null) {
            lblStatusEspaco.setText("Salvar espaço pendente de implementação (" + espacoDAO.getClass().getSimpleName() + ").");
        }
    }

    @FXML
    public void handleExcluirEspaco() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblStatusEspaco != null) {
            lblStatusEspaco.setText("Exclusão de espaço pendente de implementação.");
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/MainView.fxml");
    }
}
