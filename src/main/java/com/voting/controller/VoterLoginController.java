package com.voting.controller;

import com.voting.Main;
import com.voting.service.ElectionManager;
import com.voting.model.Voter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.Optional;

/**
 * Controlador para el inicio de sesión de votantes.
 * Valida la identidad del votante antes de permitirle acceder a la boleta.
 */
public class VoterLoginController {

    @FXML
    private TextField voterIdField;
    @FXML
    private TextField nameField;
    @FXML
    private Label errorLabel;

    private ElectionManager electionManager;

    @FXML
    public void initialize() {
        electionManager = ElectionManager.getInstance();
        errorLabel.setVisible(false);
    }

    /**
     * Maneja el intento de login del votante.
     * Verifica si el votante ya votó o si es un nuevo registro.
     */
    @FXML
    private void handleLogin() throws IOException {
        String id = voterIdField.getText();
        String name = nameField.getText();

        if (id == null || id.trim().isEmpty()) {
            showError("Por favor ingrese su Cédula / ID");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            showError("Por favor ingrese su Nombre");
            return;
        }

        Optional<Voter> voterOpt = electionManager.getVoter(id);

        if (voterOpt.isPresent()) {
            Voter voter = voterOpt.get();
            if (voter.hasVoted()) {
                showError("Este votante ya ha emitido su voto.");
            } else {
                // Update name if changed? For now, let's just use the existing one or update
                // it.
                // Let's update it to match what they typed, assuming they might correct a typo.
                voter.setName(name);
                electionManager.registerVoter(voter); // Save changes

                proceedToVote(voter);
            }
        } else {
            // New Voter
            Voter newVoter = new Voter(id, name);
            electionManager.registerVoter(newVoter);
            proceedToVote(newVoter);
        }
    }

    private void proceedToVote(Voter voter) throws IOException {
        SessionManager.setCurrentVoter(voter);
        Main.setRoot("view/ballot_view");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("view/main_view");
    }
}
