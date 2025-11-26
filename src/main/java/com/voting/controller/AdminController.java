package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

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
    private TextField photoField;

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
    }

    @FXML
    private void handleAddCandidate() {
        String name = nameField.getText();
        String party = partyField.getText();
        String photo = photoField.getText();

        if (name != null && !name.trim().isEmpty() && party != null && !party.trim().isEmpty()) {
            // ID is generated or name-based for simplicity
            String id = name.toUpperCase().replaceAll("\\s+", "_") + "_" + System.currentTimeMillis();
            Candidate newCandidate = new Candidate(id, name, party, photo);
            electionManager.addCandidate(newCandidate);

            nameField.clear();
            partyField.clear();
            photoField.clear();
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

    @FXML
    private void handleViewResults() throws IOException {
        Main.setRoot("view/results_view");
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("view/main_view");
    }
}
