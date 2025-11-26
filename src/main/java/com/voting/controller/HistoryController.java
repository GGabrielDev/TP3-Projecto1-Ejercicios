package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.model.CandidateResult;
import com.voting.model.ElectionManager;
import com.voting.model.Vote;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador para visualizar el historial de elecciones pasadas.
 * Permite navegar por elecciones archivadas y ver sus resultados.
 */
public class HistoryController {

    @FXML
    private ListView<String> historyList;
    @FXML
    private TableView<CandidateResult> resultsTable;
    @FXML
    private TableColumn<CandidateResult, String> nameColumn;
    @FXML
    private TableColumn<CandidateResult, String> partyColumn;
    @FXML
    private TableColumn<CandidateResult, Integer> votesColumn;
    @FXML
    private TableColumn<CandidateResult, Double> percentageColumn;
    @FXML
    private javafx.scene.chart.PieChart pieChart;

    private final String historyDirPath = "data/history";
    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        setupTable();
        loadHistoryList();

        historyList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadElectionDetails(newVal);
            }
        });
    }

    private void setupTable() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        partyColumn.setCellValueFactory(new PropertyValueFactory<>("party"));
        votesColumn.setCellValueFactory(new PropertyValueFactory<>("votes"));
        percentageColumn.setCellValueFactory(new PropertyValueFactory<>("percentage"));

        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void loadHistoryList() {
        File historyDir = new File(historyDirPath);
        if (historyDir.exists() && historyDir.isDirectory()) {
            String[] directories = historyDir.list((current, name) -> new File(current, name).isDirectory());
            if (directories != null) {
                Arrays.sort(directories); // Sort by name (timestamp)
                historyList.setItems(FXCollections.observableArrayList(directories));
            }
        }
    }

    /**
     * Carga los detalles de una elección archivada específica.
     *
     * @param folderName Nombre de la carpeta del archivo.
     */
    private void loadElectionDetails(String folderName) {
        String path = historyDirPath + "/" + folderName;
        try {
            // Load Candidates
            Type candidateListType = new TypeToken<ArrayList<Candidate>>() {
            }.getType();
            List<Candidate> candidates = gson.fromJson(new FileReader(path + "/candidates.json"), candidateListType);

            // Load Votes
            // Note: We might not need to load votes if we trust the candidate vote counts,
            // but for accuracy we should probably recount or rely on archived candidate
            // state.
            // In our current implementation, Candidate objects store their vote count.
            // So loading candidates is enough to get the results at that time.

            int totalVotes = candidates.stream().mapToInt(Candidate::getVoteCount).sum();

            ObservableList<CandidateResult> data = FXCollections.observableArrayList();
            ObservableList<javafx.scene.chart.PieChart.Data> chartData = FXCollections.observableArrayList();

            for (Candidate c : candidates) {
                double pct = totalVotes > 0 ? (double) c.getVoteCount() / totalVotes * 100 : 0;
                data.add(new CandidateResult(c.getName(), c.getParty(), c.getVoteCount(), pct));

                if (c.getVoteCount() > 0) {
                    chartData.add(new javafx.scene.chart.PieChart.Data(c.getName() + " (" + c.getVoteCount() + ")",
                            c.getVoteCount()));
                }
            }

            resultsTable.setItems(data);
            pieChart.setData(chartData);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("view/admin_view");
    }
}
