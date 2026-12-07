package br.edu.ifsudestemg.agendamento.controller;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.UsuarioDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.UsuarioDAOJDBC;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.model.Aluno;
import br.edu.ifsudestemg.agendamento.model.Instrutor;
import br.edu.ifsudestemg.agendamento.model.Proprietario;
import br.edu.ifsudestemg.agendamento.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    private final UsuarioDAO usuarioDAO;
    private static Usuario usuarioLogado;

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private TextField txtCpfCnpj;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtDadoEspecifico;
    @FXML private ComboBox<String> cbTipoUsuario;
    @FXML private Button btnEntrar;
    @FXML private Button btnCadastrar;
    @FXML private Label lblMensagem;

    public MainController() {
        this(new UsuarioDAOJDBC());
    }

    public MainController(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    @FXML
    public void initialize() {
        cbTipoUsuario.getItems().setAll("PROPRIETARIO", "INSTRUTOR", "ALUNO");

        cbTipoUsuario.valueProperty().addListener((obs, antigo, novo) -> {
            removerErro(cbTipoUsuario);
            if ("PROPRIETARIO".equals(novo)) {
                txtDadoEspecifico.setPromptText("Chave PIX (obrigatória)");
            } else if ("INSTRUTOR".equals(novo)) {
                txtDadoEspecifico.setPromptText("Especialidade (obrigatória)");
            } else if ("ALUNO".equals(novo)) {
                txtDadoEspecifico.setPromptText("Matrícula (obrigatória)");
            } else {
                txtDadoEspecifico.setPromptText("Conforme o perfil");
            }
        });

        txtNome.textProperty().addListener((o, a, n) -> removerErro(txtNome));
        txtEmail.textProperty().addListener((o, a, n) -> removerErro(txtEmail));
        txtSenha.textProperty().addListener((o, a, n) -> removerErro(txtSenha));
        txtCpfCnpj.textProperty().addListener((o, a, n) -> removerErro(txtCpfCnpj));
        txtDadoEspecifico.textProperty().addListener((o, a, n) -> removerErro(txtDadoEspecifico));

        txtSenha.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                handleEntrar();
            }
        });

        if (usuarioLogado != null) {
            mostrar("Sessão ativa: " + usuarioLogado.getNome() + " (" + usuarioLogado.getTipoPerfil() + ")", false);
        }
    }

    @FXML
    public void handleEntrar() {
        String email = texto(txtEmail).toLowerCase();
        String senha = txtSenha.getText();

        if (email.isEmpty() || !email.contains("@")) {
            marcarErro(txtEmail);
            mostrar("Informe um e-mail válido para entrar.", true);
            return;
        }
        if (senha == null || senha.length() < 6) {
            marcarErro(txtSenha);
            mostrar("Informe uma senha com pelo menos 6 caracteres.", true);
            return;
        }

        try {
            Optional<Usuario> encontrado = usuarioDAO.buscarPorEmailESenha(email, senha);
            if (encontrado.isEmpty()) {
                marcarErro(txtEmail);
                marcarErro(txtSenha);
                mostrar("E-mail ou senha incorretos.", true);
                return;
            }
            usuarioLogado = encontrado.get();
            txtSenha.clear();
            mostrar("Bem-vindo(a), " + usuarioLogado.getNome() + " [" + usuarioLogado.getTipoPerfil() + "]!", false);
        } catch (RuntimeException e) {
            mostrar("Erro ao autenticar: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleCadastrarUsuario() {
        String perfil = cbTipoUsuario.getValue();
        if (perfil == null) {
            marcarErro(cbTipoUsuario);
            mostrar("Selecione o perfil (PROPRIETARIO, INSTRUTOR ou ALUNO).", true);
            return;
        }

        String nome = texto(txtNome);
        String email = texto(txtEmail).toLowerCase();
        String senha = txtSenha.getText();
        String cpfCnpj = texto(txtCpfCnpj);
        String telefone = texto(txtTelefone);
        String dadoEspecifico = texto(txtDadoEspecifico);

        try {
            Usuario novoUsuario;
            switch (perfil) {
                case "PROPRIETARIO":
                    novoUsuario = new Proprietario(nome, email, senha, cpfCnpj, dadoEspecifico);
                    break;
                case "INSTRUTOR":
                    novoUsuario = new Instrutor(nome, email, senha, cpfCnpj, dadoEspecifico);
                    break;
                case "ALUNO":
                    if (dadoEspecifico.isEmpty()) {
                        marcarErro(txtDadoEspecifico);
                        throw new ValidacaoException("A matrícula do aluno é obrigatória.");
                    }
                    novoUsuario = new Aluno(nome, email, senha, cpfCnpj, dadoEspecifico);
                    break;
                default:
                    throw new ValidacaoException("Perfil inválido.");
            }
            if (!telefone.isEmpty()) {
                novoUsuario.setTelefone(telefone);
            }

            usuarioDAO.inserir(novoUsuario);
            usuarioLogado = novoUsuario;
            limparFormulario();
            mostrar("Cadastro concluído! Logado como " + usuarioLogado.getNome() + " (" + perfil + ").", false);
        } catch (ValidacaoException e) {
            mostrar(e.getMessage(), true);
        } catch (RuntimeException e) {
            mostrar("Erro ao cadastrar usuário: " + e.getMessage(), true);
        }
    }

    @FXML
    public void abrirModuloEspacos() throws IOException {
        if (podeAbrir("PROPRIETARIO")) {
            App.trocarTela("/view/EspacoView.fxml");
        }
    }

    @FXML
    public void abrirModuloAulas() throws IOException {
        if (podeAbrir("INSTRUTOR")) {
            App.trocarTela("/view/AulaView.fxml");
        }
    }

    @FXML
    public void abrirModuloAgendamentos() throws IOException {
        if (podeAbrir("ALUNO")) {
            App.trocarTela("/view/AgendamentoView.fxml");
        }
    }

    private boolean podeAbrir(String perfilExigido) {
        if (usuarioLogado == null) {
            mostrar("Faça login ou cadastre-se antes de acessar os módulos.", true);
            return false;
        }
        if (!perfilExigido.equals(usuarioLogado.getTipoPerfil())) {
            mostrar("Acesso restrito: este módulo exige perfil " + perfilExigido + " (você está como " + usuarioLogado.getTipoPerfil() + ").", true);
            return false;
        }
        return true;
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private void limparFormulario() {
        txtNome.clear();
        txtEmail.clear();
        txtSenha.clear();
        txtCpfCnpj.clear();
        txtTelefone.clear();
        txtDadoEspecifico.clear();
        cbTipoUsuario.setValue(null);
    }

    private void mostrar(String msg, boolean erro) {
        lblMensagem.setText(msg);
        lblMensagem.setStyle(erro ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #0f766e;");
    }

    private void marcarErro(Control c) {
        c.setStyle("-fx-border-color: #b91c1c; -fx-border-width: 1.5;");
    }

    private void removerErro(Control c) {
        c.setStyle("");
    }
}
