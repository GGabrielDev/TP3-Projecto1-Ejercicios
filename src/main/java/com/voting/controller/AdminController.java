package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.service.ElectionManager;
import com.voting.service.SimulationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.Optional;

/**
 * Controlador del Panel de Administración.
 * Permite gestionar candidatos, iniciar/cerrar elecciones y ver resultados.
 */
public class AdminController {

    @FXML
    private TableView<Candidate> candidateTable;
    @FXML
    private TableColumn<Candidate, String> nameColumn;
    @FXML
    private TableColumn<Candidate, String> partyColumn;
    @FXML
    private TableColumn<Candidate, Integer> votesColumn;

    @FXML
    private TextField nameField;
    @FXML
    private TextField partyField;

    @FXML
    private Label statusLabel;

    private ElectionManager electionManager;

    @FXML
    public void initialize() {
        electionManager = ElectionManager.getInstance();

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        partyColumn.setCellValueFactory(new PropertyValueFactory<>("party"));
        votesColumn.setCellValueFactory(new PropertyValueFactory<>("voteCount"));

        refreshTable();
    }

    private void refreshTable() {
        candidateTable.setItems(FXCollections.observableArrayList(electionManager.getCandidates()));
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        if (statusLabel != null) {
            statusLabel.setText("Estado: " + electionManager.getStatus());
            switch (electionManager.getStatus()) {
                case ACTIVE:
                    statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 14px;");
                    break;
                case CLOSED:
                    statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 14px;");
                    break;
                default:
                    statusLabel.setStyle("-fx-text-fill: grey; -fx-font-weight: bold; -fx-font-size: 14px;");
            }
        }
    }

    /**
     * Maneja el evento de agregar un nuevo candidato.
     * Valida los campos y actualiza la tabla.
     */
    @FXML
    private void handleAddCandidate() {
        String name = nameField.getText();
        String party = partyField.getText();

        if (name != null && !name.trim().isEmpty() && party != null && !party.trim().isEmpty()) {
            // ID is generated or name-based for simplicity
            String id = name.toUpperCase().replaceAll("\\s+", "_") + "_" + System.currentTimeMillis();
            Candidate newCandidate = new Candidate(id, name, party);
            electionManager.addCandidate(newCandidate);

            nameField.clear();
            partyField.clear();
            refreshTable();
        }
    }

    @FXML
    private void handleDeleteCandidate() {
        Candidate selected = candidateTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            electionManager.removeCandidate(selected.getId());
            refreshTable();
        }
    }

    /**
     * Inicia un nuevo proceso electoral, archivando el anterior.
     */
    @FXML
    private void handleStartElection() {
        TextInputDialog dialog = new TextInputDialog("Elección " + java.time.Year.now());
        dialog.setTitle("Iniciar Nueva Elección");
        dialog.setHeaderText("Esto archivará los resultados actuales y reiniciará el sistema.");
        dialog.setContentText("Título de la nueva elección:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(title -> {
            try {
                electionManager.startNewElection(title);
                refreshTable(); // Refresh list (should be empty)
                showAlert(Alert.AlertType.INFORMATION, "Éxito", "Nueva elección iniciada: " + title);
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "No se pudo iniciar la elección: " + e.getMessage());
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleCloseElection() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cerrar Elección");
        alert.setHeaderText("¿Está seguro de cerrar la elección actual?");
        alert.setContentText("Los votantes ya no podrán emitir votos.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            electionManager.closeElection();
            refreshTable();
            showAlert(Alert.AlertType.INFORMATION, "Éxito", "La elección ha sido cerrada.");
        }
    }

    @FXML
    private void handleViewResults() throws IOException {
        Main.setRoot("view/results_view");
    }

    @FXML
    private void handleViewHistory() throws IOException {
        Main.setRoot("view/history_view");
    }

    /**
     * Ejecuta una simulación masiva de votos para pruebas.
     */
    @FXML
    private void handleSimulateVotes() {
        TextInputDialog dialog = new TextInputDialog("100");
        dialog.setTitle("Simulación de Votos");
        dialog.setHeaderText("Generar votos aleatorios y cerrar elección.");
        dialog.setContentText("Cantidad de votos:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(countStr -> {
            try {
                int count = Integer.parseInt(countStr);

                Alert progressAlert = new Alert(Alert.AlertType.INFORMATION);
                progressAlert.setTitle("Simulando");
                progressAlert.setHeaderText(null);
                progressAlert.setContentText("Generando " + count + " votos. Por favor espere...");
                progressAlert.getDialogPane().lookupButton(ButtonType.OK).setVisible(false);

                javafx.concurrent.Task<Void> task = new javafx.concurrent.Task<>() {
                    @Override
                    protected Void call() throws Exception {
                        SimulationService simService = new SimulationService(
                                electionManager);
                        simService.simulateVotes(count);
                        return null;
                    }
                };

                task.setOnSucceeded(e -> {
                    javafx.application.Platform.runLater(() -> {
                        progressAlert.close();
                        refreshTable();
                        candidateTable.refresh(); // Force visual refresh

                        ButtonType closeButton = new ButtonType("Cerrar",
                                javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
                        Alert successAlert = new Alert(Alert.AlertType.INFORMATION,
                                "Se generaron " + count + " votos y la elección se ha cerrado.",
                                closeButton);
                        successAlert.setTitle("Simulación Completada");
                        successAlert.setHeaderText(null);
                        successAlert.initOwner(candidateTable.getScene().getWindow());
                        successAlert.showAndWait();
                    });
                });

                task.setOnFailed(e -> {
                    progressAlert.close();
                    showAlert(Alert.AlertType.ERROR, "Error",
                            "Error en simulación: " + task.getException().getMessage());
                });

                new Thread(task).start();
                progressAlert.showAndWait();

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Por favor ingrese un número válido.");
            }
        });
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("view/main_view");
    }
}
