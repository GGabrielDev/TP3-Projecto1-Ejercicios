package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import com.voting.model.Voter;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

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
        card.setSpacing(10);
        card.setPrefWidth(200);
        card.setPrefHeight(250);

        // Photo (Placeholder or Real)
        ImageView photoView = new ImageView();
        photoView.setFitHeight(100);
        photoView.setFitWidth(100);
        photoView.setPreserveRatio(true);

        // Simple logic to load image or placeholder
        try {
            if (candidate.getPhotoPath() != null && !candidate.getPhotoPath().isEmpty()) {
                photoView.setImage(new Image(candidate.getPhotoPath(), true)); // background loading
            } else {
                // Use a default icon or just empty
                // For now, let's leave it empty or set a color square
            }
        } catch (Exception e) {
            // Ignore image load errors
        }

        Label nameLabel = new Label(candidate.getName());
        nameLabel.getStyleClass().add("candidate-name");
        nameLabel.setWrapText(true);

        Label partyLabel = new Label(candidate.getParty());
        partyLabel.getStyleClass().add("candidate-party");
        partyLabel.setWrapText(true);

        Button voteButton = new Button("VOTAR");
        voteButton.getStyleClass().add("button-vote");
        voteButton.setOnAction(e -> handleVote(candidate));

        card.getChildren().addAll(photoView, nameLabel, partyLabel, voteButton);
        return card;
    }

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
