package com.voting.controller;

import javafx.fxml.FXML;
import java.io.IOException;
import com.voting.service.ElectionManager;
import com.voting.Main;

/**
 * Controlador de la vista principal (Home).
 * Gestiona la navegación hacia el login de votantes o el panel de
 * administración.
 */
public class MainController {

    @FXML
    private void handleVoterLogin() throws IOException {
        if (ElectionManager.getInstance().getStatus() != com.voting.model.ElectionStatus.ACTIVE) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("Elección No Activa");
            alert.setHeaderText(null);
            alert.setContentText(
                    "No hay una elección activa en este momento. Por favor, espere a que el administrador inicie una.");
            alert.showAndWait();
            return;
        }
        Main.setRoot("view/voter_login");
    }

    @FXML
    private void handleAdminLogin() throws IOException {
        // In a real app, ask for password here
        com.voting.Main.setRoot("view/admin_view");
    }
}
