package br.edu.ifsudestemg.agendamento.controller;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.EspacoDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.EspacoDAOJDBC;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.model.Endereco;
import br.edu.ifsudestemg.agendamento.model.Espaco;
import br.edu.ifsudestemg.agendamento.model.Proprietario;
import br.edu.ifsudestemg.agendamento.model.TipoEspaco;
import br.edu.ifsudestemg.agendamento.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class EspacoController {

    private final EspacoDAO espacoDAO;

    @FXML private TextField txtNomeEspaco;
    @FXML private ComboBox<TipoEspaco> cbTipoEspaco;
    @FXML private TextField txtCapacidade;
    @FXML private TextField txtValorHora;
    @FXML private TextField txtLogradouro;
    @FXML private TextField txtNumero;
    @FXML private TextField txtComplemento;
    @FXML private TextField txtBairro;
    @FXML private TextField txtCep;
    @FXML private TextField txtCidade;
    @FXML private TextField txtUf;
    @FXML private TextArea txtDescricao;
    @FXML private Label lblStatusEspaco;

    @FXML private TableView<Espaco> tabelaEspacos;
    @FXML private TableColumn<Espaco, Long> colId;
    @FXML private TableColumn<Espaco, String> colNome;
    @FXML private TableColumn<Espaco, TipoEspaco> colTipo;
    @FXML private TableColumn<Espaco, Integer> colCapacidade;
    @FXML private TableColumn<Espaco, BigDecimal> colValorHora;

    private final ObservableList<Espaco> listaEspacos = FXCollections.observableArrayList();
    private Espaco espacoSelecionado;

    public EspacoController() {
        this(new EspacoDAOJDBC());
    }

    public EspacoController(EspacoDAO espacoDAO) {
        this.espacoDAO = espacoDAO;
    }

    @FXML
    public void initialize() {
        cbTipoEspaco.getItems().setAll(TipoEspaco.values());

        txtCapacidade.setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("\\d{0,6}") ? c : null));
        txtValorHora.setTextFormatter(new TextFormatter<>(c ->
                c.getControlNewText().matches("\\d{0,7}([.,]\\d{0,2})?") ? c : null));
        txtUf.setTextFormatter(new TextFormatter<>(c -> {
            c.setText(c.getText().toUpperCase());
            return c.getControlNewText().length() <= 2 ? c : null;
        }));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoEspaco"));
        colCapacidade.setCellValueFactory(new PropertyValueFactory<>("capacidadeMaxima"));
        colValorHora.setCellValueFactory(new PropertyValueFactory<>("valorHora"));

        NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        colValorHora.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : moeda.format(v));
            }
        });

        tabelaEspacos.setItems(listaEspacos);
        tabelaEspacos.getSelectionModel().selectedItemProperty()
                .addListener((obs, antigo, novo) -> preencherFormulario(novo));

        carregarTabela();
    }

    @FXML
    public void handleSalvarEspaco() {
        Usuario logado = MainController.getUsuarioLogado();
        if (!(logado instanceof Proprietario proprietario)) {
            mostrarStatus("Sessão inválida: faça login como Proprietário.", true);
            return;
        }

        if (texto(txtCapacidade).isEmpty() || texto(txtValorHora).isEmpty()) {
            mostrarStatus("Preencha capacidade e valor por hora.", true);
            return;
        }
        if (texto(txtLogradouro).isEmpty() || texto(txtCidade).isEmpty() || texto(txtUf).length() != 2 || texto(txtCep).isEmpty()) {
            mostrarStatus("Preencha logradouro, cidade, UF (2 letras) e CEP.", true);
            return;
        }

        try {
            int capacidade = Integer.parseInt(texto(txtCapacidade));
            BigDecimal valorHora = new BigDecimal(texto(txtValorHora).replace(",", "."));

            Endereco endereco = new Endereco(
                    texto(txtLogradouro),
                    texto(txtNumero).isEmpty() ? "S/N" : texto(txtNumero),
                    texto(txtComplemento).isEmpty() ? null : texto(txtComplemento),
                    texto(txtBairro).isEmpty() ? "Centro" : texto(txtBairro),
                    texto(txtCidade),
                    texto(txtUf).toUpperCase(),
                    texto(txtCep)
            );

            Espaco espaco = (espacoSelecionado != null) ? espacoSelecionado : new Espaco();
            espaco.setNome(texto(txtNomeEspaco));
            espaco.setTipoEspaco(cbTipoEspaco.getValue());
            espaco.setCapacidadeMaxima(capacidade);
            espaco.setValorHora(valorHora);
            espaco.setDescricao(txtDescricao.getText() == null ? null : txtDescricao.getText().trim());
            espaco.setEndereco(endereco);
            espaco.setProprietario(proprietario);

            if (espaco.getId() == null) {
                espacoDAO.inserir(espaco);
                mostrarStatus("Espaço cadastrado com sucesso!", false);
            } else {
                espacoDAO.atualizar(espaco);
                mostrarStatus("Espaço atualizado com sucesso!", false);
            }
            limparFormulario();
            carregarTabela();
        } catch (ValidacaoException e) {
            mostrarStatus(e.getMessage(), true);
        } catch (NumberFormatException e) {
            mostrarStatus("Capacidade ou valor por hora inválido.", true);
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao salvar espaço: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleExcluirEspaco() {
        Espaco sel = tabelaEspacos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarStatus("Selecione um espaço na tabela para excluir.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Deseja realmente excluir o espaço \"" + sel.getNome() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar exclusão");
        Optional<ButtonType> r = confirm.showAndWait();
        if (r.isEmpty() || r.get() != ButtonType.YES) {
            return;
        }

        try {
            espacoDAO.deletarPorId(sel.getId());
            mostrarStatus("Espaço excluído com sucesso.", false);
            limparFormulario();
            carregarTabela();
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao excluir espaço: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        App.trocarTela("/view/MainView.fxml");
    }

    private void carregarTabela() {
        try {
            Usuario logado = MainController.getUsuarioLogado();
            if (logado instanceof Proprietario prop && prop.getId() != null) {
                listaEspacos.setAll(espacoDAO.listarPorProprietario(prop.getId()));
            } else {
                listaEspacos.setAll(espacoDAO.listarTodos());
            }
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao carregar espaços: " + e.getMessage(), true);
        }
    }

    private void preencherFormulario(Espaco e) {
        espacoSelecionado = e;
        if (e == null) {
            return;
        }
        txtNomeEspaco.setText(e.getNome());
        cbTipoEspaco.setValue(e.getTipoEspaco());
        txtCapacidade.setText(String.valueOf(e.getCapacidadeMaxima()));
        txtValorHora.setText(e.getValorHora() == null ? "" : e.getValorHora().toPlainString());
        txtDescricao.setText(e.getDescricao() == null ? "" : e.getDescricao());
        if (e.getEndereco() != null) {
            txtLogradouro.setText(nvl(e.getEndereco().getLogradouro()));
            txtNumero.setText(nvl(e.getEndereco().getNumero()));
            txtComplemento.setText(nvl(e.getEndereco().getComplemento()));
            txtBairro.setText(nvl(e.getEndereco().getBairro()));
            txtCep.setText(nvl(e.getEndereco().getCep()));
            txtCidade.setText(nvl(e.getEndereco().getCidade()));
            txtUf.setText(nvl(e.getEndereco().getUf()));
        }
        mostrarStatus("Editando espaço ID " + e.getId() + " (clique em Salvar para atualizar).", false);
    }

    private void limparFormulario() {
        espacoSelecionado = null;
        tabelaEspacos.getSelectionModel().clearSelection();
        txtNomeEspaco.clear();
        cbTipoEspaco.setValue(null);
        txtCapacidade.clear();
        txtValorHora.clear();
        txtLogradouro.clear();
        txtNumero.clear();
        txtComplemento.clear();
        txtBairro.clear();
        txtCep.clear();
        txtCidade.clear();
        txtUf.clear();
        txtDescricao.clear();
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private void mostrarStatus(String msg, boolean erro) {
        lblStatusEspaco.setText(msg);
        lblStatusEspaco.setStyle(erro ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #0f766e;");
    }
}
