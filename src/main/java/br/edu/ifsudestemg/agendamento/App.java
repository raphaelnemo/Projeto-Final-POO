package br.edu.ifsudestemg.agendamento;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Classe principal da aplicação JavaFX.
 * Carrega a tela inicial (MainView.fxml) e disponibiliza método utilitário para troca de cenas.
 */
public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("Sistema de Agendamento Flexível de Aulas e Oficinas");
        trocarTela("/view/MainView.fxml");
        primaryStage.show();
    }

    /**
     * Carrega um arquivo FXML do diretório resources/view e atualiza a cena principal.
     *
     * @param caminhoFxml Caminho relativo dentro de resources (ex: "/view/MainView.fxml")
     * @throws IOException Caso o arquivo FXML não seja encontrado ou falhe ao carregar
     */
    public static void trocarTela(String caminhoFxml) throws IOException {
        URL fxmlUrl = App.class.getResource(caminhoFxml);
        if (fxmlUrl == null) {
            throw new IOException("Arquivo FXML não encontrado: " + caminhoFxml);
        }
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
