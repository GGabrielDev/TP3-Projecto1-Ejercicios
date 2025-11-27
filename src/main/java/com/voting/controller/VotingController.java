package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.service.ElectionManager;
import com.voting.model.Voter;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

/**
 * Controlador de la interfaz de votación (Boleta Electrónica).
 * Muestra las tarjetas de los candidatos y permite al usuario emitir su voto.
 */
public class VotingController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private FlowPane candidatesContainer;
    @FXML
    private ScrollPane scrollPane;

    private ElectionManager electionManager;
    private Voter currentVoter;

    @FXML
    public void initialize() {
        electionManager = ElectionManager.getInstance();
        currentVoter = SessionManager.getCurrentVoter();

        if (currentVoter == null) {
            // Should not happen if flow is correct, but safety check
            try {
                Main.setRoot("view/voter_login");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        welcomeLabel.setText("Bienvenido, " + currentVoter.getName());

        // Make FlowPane responsive
        scrollPane.setFitToWidth(true);
        candidatesContainer.prefWidthProperty().bind(scrollPane.widthProperty());

        loadCandidates();
    }

    /**
     * Carga y muestra las tarjetas de los candidatos disponibles.
     */
    private void loadCandidates() {
        List<Candidate> candidates = electionManager.getCandidates();
        candidatesContainer.getChildren().clear();

        for (Candidate candidate : candidates) {
            VBox card = createCandidateCard(candidate);
            candidatesContainer.getChildren().add(card);
        }
    }

    private VBox createCandidateCard(Candidate candidate) {
        VBox card = new VBox();
        card.getStyleClass().add("candidate-card");
        card.setAlignment(Pos.CENTER);
        card.setSpacing(15);
        card.setPrefWidth(220);
        card.setPrefHeight(280);

        // Generate a deterministic color based on candidate ID
        String colorHex = generateColor(candidate.getName());
        String initial = candidate.getName().substring(0, 1).toUpperCase();

        // Avatar Circle
        Label avatar = new Label(initial);
        avatar.setStyle("-fx-background-color: " + colorHex
                + "; -fx-text-fill: white; -fx-font-size: 40px; -fx-font-weight: bold; -fx-background-radius: 50%; -fx-min-width: 80px; -fx-min-height: 80px; -fx-alignment: center;");

        Label nameLabel = new Label(candidate.getName());
        nameLabel.getStyleClass().add("candidate-name");
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label partyLabel = new Label(candidate.getParty());
        partyLabel.getStyleClass().add("candidate-party");
        partyLabel.setWrapText(true);
        partyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

        Button voteButton = new Button("VOTAR");
        voteButton.getStyleClass().add("button-vote");
        voteButton.setOnAction(e -> handleVote(candidate));
        voteButton.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(avatar, nameLabel, partyLabel, voteButton);
        return card;
    }

    private String generateColor(String input) {
        int hash = input.hashCode();
        int r = (hash & 0xFF0000) >> 16;
        int g = (hash & 0x00FF00) >> 8;
        int b = hash & 0x0000FF;
        // Ensure color is not too light
        return String.format("#%02x%02x%02x", (r % 200), (g % 200), (b % 200));
    }

    /**
     * Procesa el voto del usuario por un candidato específico.
     *
     * @param candidate El candidato seleccionado.
     */
    private void handleVote(Candidate candidate) {
        boolean success = electionManager.castVote(currentVoter.getId(), candidate.getId());

        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Voto Registrado", "Su voto ha sido registrado exitosamente.");
            logout();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo registrar su voto. Es posible que ya haya votado.");
            logout();
        }
    }

    private void logout() {
        SessionManager.clear();
        try {
            Main.setRoot("view/main_view");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
