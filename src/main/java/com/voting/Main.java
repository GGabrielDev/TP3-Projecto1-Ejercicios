package com.voting;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase principal de la aplicación JavaFX.
 * Inicializa la ventana principal y gestiona la navegación entre vistas.
 */
public class Main extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("view/main_view"), 900, 600);
        scene.getStylesheets().add(getClass().getResource("view/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Sistema de Votación Electrónica");
        stage.setMinWidth(1280);
        stage.setMinHeight(720);
        stage.show();
    }

    /**
     * Cambia la vista raíz de la escena actual.
     *
     * @param fxml Nombre del archivo FXML a cargar (sin extensión).
     * @throws IOException Si no se puede cargar el archivo FXML.
     */
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
