package br.edu.ifsudestemg.agendamento.controller;

import br.edu.ifsudestemg.agendamento.App;
import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.dao.EspacoDAO;
import br.edu.ifsudestemg.agendamento.dao.impl.AulaDAOJDBC;
import br.edu.ifsudestemg.agendamento.dao.impl.EspacoDAOJDBC;
import br.edu.ifsudestemg.agendamento.exception.CapacidadeExcedidaException;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.Espaco;
import br.edu.ifsudestemg.agendamento.model.Instrutor;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;
import br.edu.ifsudestemg.agendamento.model.Usuario;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class AulaController {

    private final AulaDAO aulaDAO;
    private final EspacoDAO espacoDAO;

    @FXML private TextField txtTituloAula;
    @FXML private ComboBox<ModalidadeAula> cbModalidade;
    @FXML private ComboBox<Espaco> cbEspaco;
    @FXML private DatePicker dpDataAula;
    @FXML private TextField txtHoraInicio;
    @FXML private TextField txtHoraFim;
    @FXML private TextField txtVagas;
    @FXML private TextField txtValorInscricao;
    @FXML private TextArea txtDescricaoAula;
    @FXML private Label lblStatusAula;

    @FXML private TableView<AulaOficina> tabelaAulas;
    @FXML private TableColumn<AulaOficina, Long> colId;
    @FXML private TableColumn<AulaOficina, String> colTitulo;
    @FXML private TableColumn<AulaOficina, ModalidadeAula> colModalidade;
    @FXML private TableColumn<AulaOficina, Integer> colVagas;
    @FXML private TableColumn<AulaOficina, BigDecimal> colValor;

    public AulaController() {
        this(new AulaDAOJDBC(), new EspacoDAOJDBC());
    }

    public AulaController(AulaDAO aulaDAO, EspacoDAO espacoDAO) {
        this.aulaDAO = aulaDAO;
        this.espacoDAO = espacoDAO;
    }

    @FXML
    public void initialize() {
        configurarColunas();
        configurarComboEspaco();
        try {
            cbModalidade.getItems().setAll(ModalidadeAula.values());
            cbEspaco.getItems().setAll(espacoDAO.listarTodos());
            atualizarTabela();
        } catch (RuntimeException e) {
            mostrarStatus("Não foi possível carregar os dados: " + e.getMessage(), true);
        }
    }

    private void configurarComboEspaco() {
        cbEspaco.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Espaco item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNome() + " (Cap.: " + item.getCapacidadeMaxima() + ")");
            }
        });
        cbEspaco.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Espaco item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNome() + " (Cap.: " + item.getCapacidadeMaxima() + ")");
            }
        });
    }

    private void configurarColunas() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colModalidade.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getModalidade()));
        colVagas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVagasTotais()));
        colValor.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getValorInscricao()));
    }

    @FXML
    public void handleCadastrarAula() {
        Usuario logado = MainController.getUsuarioLogado();
        if (!(logado instanceof Instrutor instrutor)) {
            mostrarStatus("Sessão inválida: faça login como Instrutor.", true);
            return;
        }

        try {
            String titulo = txtTituloAula.getText() == null ? "" : txtTituloAula.getText().trim();
            String descricao = txtDescricaoAula.getText() == null ? "" : txtDescricaoAula.getText().trim();

            if (cbModalidade.getValue() == null) {
                mostrarStatus("Selecione a modalidade da aula.", true);
                return;
            }
            if (cbEspaco.getValue() == null) {
                mostrarStatus("Selecione um espaço físico.", true);
                return;
            }
            if (dpDataAula.getValue() == null) {
                mostrarStatus("Selecione a data da aula.", true);
                return;
            }
            LocalDate data = dpDataAula.getValue();
            if (data.isBefore(LocalDate.now())) {
                mostrarStatus("A data da aula não pode ser retroativa.", true);
                return;
            }

            LocalTime horaInicio = LocalTime.parse(txtHoraInicio.getText().trim());
            LocalTime horaFim = LocalTime.parse(txtHoraFim.getText().trim());
            LocalDateTime inicio = LocalDateTime.of(data, horaInicio);
            LocalDateTime fim = LocalDateTime.of(data, horaFim);

            int vagas = Integer.parseInt(txtVagas.getText().trim());
            String valorTexto = txtValorInscricao.getText().trim().replace(',', '.');
            BigDecimal valor = new BigDecimal(valorTexto);

            AulaOficina aula = new AulaOficina(
                    titulo,
                    cbModalidade.getValue(),
                    inicio,
                    fim,
                    vagas,
                    valor,
                    cbEspaco.getValue(),
                    instrutor
            );
            if (!descricao.isEmpty()) {
                aula.setDescricao(descricao);
            }

            aulaDAO.inserir(aula);
            mostrarStatus("Aula/oficina cadastrada com sucesso!", false);
            limparFormulario();
            atualizarTabela();
        } catch (DateTimeParseException e) {
            mostrarStatus("Informe os horários no formato HH:mm (ex: 14:00).", true);
        } catch (NumberFormatException e) {
            mostrarStatus("Vagas deve ser inteiro e valor deve ser numérico.", true);
        } catch (ValidacaoException | CapacidadeExcedidaException e) {
            mostrarStatus(e.getMessage(), true);
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao cadastrar aula: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleCancelarAula() {
        AulaOficina selecionada = tabelaAulas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarStatus("Selecione uma aula na tabela para removê-la.", true);
            return;
        }
        try {
            aulaDAO.deletarPorId(selecionada.getId());
            mostrarStatus("Aula removida com sucesso.", false);
            atualizarTabela();
        } catch (RuntimeException e) {
            mostrarStatus("Erro ao remover aula: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleVoltar() throws IOException {
        App.trocarTela("/view/MainView.fxml");
    }

    private void limparFormulario() {
        txtTituloAula.clear();
        cbModalidade.getSelectionModel().clearSelection();
        cbEspaco.getSelectionModel().clearSelection();
        dpDataAula.setValue(null);
        txtHoraInicio.clear();
        txtHoraFim.clear();
        txtVagas.clear();
        txtValorInscricao.clear();
        txtDescricaoAula.clear();
    }

    private void atualizarTabela() {
        Usuario logado = MainController.getUsuarioLogado();
        if (logado instanceof Instrutor inst && inst.getId() != null) {
            tabelaAulas.getItems().setAll(aulaDAO.listarPorInstrutor(inst.getId()));
        } else {
            tabelaAulas.getItems().setAll(aulaDAO.listarTodas());
        }
    }

    private void mostrarStatus(String msg, boolean erro) {
        lblStatusAula.setText(msg);
        lblStatusAula.setStyle(erro ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #0f766e;");
    }
}
