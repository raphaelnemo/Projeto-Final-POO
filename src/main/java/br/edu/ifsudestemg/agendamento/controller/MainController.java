package br.edu.ifsudestemg.agendamento.controller;

import java.io.IOException;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.UsuarioDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.UsuarioDAOJDBC;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controlador da tela inicial (MainView.fxml) responsável pelo login,
 * cadastro inicial de usuários e navegação entre os módulos.
 */
public class MainController {

    // Inversão de Dependência: declara apenas a interface DAO
    private final UsuarioDAO usuarioDAO;

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private ComboBox<String> cbTipoUsuario;

    @FXML
    private TextField txtCpfCnpj;

    @FXML
    private TextField txtTelefone;

    @FXML
    private TextField txtDadoEspecifico;

    @FXML
    private Button btnEntrar;

    @FXML
    private Button btnCadastrar;

    @FXML
    private Label lblMensagem;

    public MainController() {
        this(new UsuarioDAOJDBC());
    }

    public MainController(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @FXML
    public void initialize() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (cbTipoUsuario != null) {
            cbTipoUsuario.getItems().setAll("PROPRIETARIO", "INSTRUTOR", "ALUNO");
        }
    }

    @FXML
    public void handleEntrar() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblMensagem != null) {
            lblMensagem.setText("Autenticação pendente de implementação (" + usuarioDAO.getClass().getSimpleName() + ").");
        }
    }

    @FXML
    public void handleCadastrarUsuario() {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        if (lblMensagem != null) {
            lblMensagem.setText("Cadastro de usuário pendente de implementação.");
        }
    }

    @FXML
    public void abrirModuloEspacos() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/EspacoView.fxml");
    }

    @FXML
    public void abrirModuloAulas() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/AulaView.fxml");
    }

    @FXML
    public void abrirModuloAgendamentos() throws IOException {
        // TODO: Guilherme - Validar entradas e ligar eventos FXML
        App.trocarTela("/view/AgendamentoView.fxml");
    }
}
