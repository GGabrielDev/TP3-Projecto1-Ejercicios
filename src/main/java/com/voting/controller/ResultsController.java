package com.voting.controller;

import com.voting.Main;
import com.voting.model.Candidate;
import com.voting.model.CandidateResult;
import com.voting.service.ElectionManager;
import com.voting.service.StatisticsService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controlador para la vista de resultados en tiempo real.
 * Muestra tablas y gráficos con el estado actual de la votación.
 */
public class ResultsController {

    @FXML
    private PieChart pieChart;
    @FXML
    private TableView<CandidateResult> resultsTable;
    @FXML
    private TableColumn<CandidateResult, String> nameColumn;
    @FXML
    private TableColumn<CandidateResult, String> partyColumn;
    @FXML
    private TableColumn<CandidateResult, Integer> votesColumn;
    @FXML
    private TableColumn<CandidateResult, String> percentageColumn;
    @FXML
    private Label winnerLabel;
    @FXML
    private Label totalVotesLabel;

    private ElectionManager electionManager;
    private StatisticsService statisticsService;

    @FXML
    public void initialize() {
        electionManager = ElectionManager.getInstance();
        statisticsService = new StatisticsService(electionManager);

        setupTable();
        loadData();
    }

    private void setupTable() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        partyColumn.setCellValueFactory(new PropertyValueFactory<>("party"));
        votesColumn.setCellValueFactory(new PropertyValueFactory<>("votes"));
        percentageColumn.setCellValueFactory(new PropertyValueFactory<>("percentage"));

        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    /**
     * Carga los datos de la elección y actualiza la tabla y el gráfico.
     */
    private void loadData() {
        List<Candidate> candidates = electionManager.getCandidates();
        Map<String, Double> percentages = statisticsService.getPercentagePerCandidate();
        int totalVotes = statisticsService.getTotalVotes();

        // Populate Table
        ObservableList<CandidateResult> tableData = FXCollections.observableArrayList();
        // Populate Chart
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

        for (Candidate c : candidates) {
            double pct = percentages.getOrDefault(c.getId(), 0.0);
            tableData.add(new CandidateResult(c.getName(), c.getParty(), c.getVoteCount(), pct));

            if (c.getVoteCount() > 0) {
                chartData.add(new PieChart.Data(c.getName() + " (" + c.getVoteCount() + ")", c.getVoteCount()));
            }
        }

        resultsTable.setItems(tableData);
        pieChart.setData(chartData);
        totalVotesLabel.setText("Total de Votos: " + totalVotes);

        // Winner
        Candidate winner = statisticsService.getWinner();
        if (winner != null && totalVotes > 0) {
            winnerLabel.setText("Ganador Virtual: " + winner.getName() + " (" + winner.getParty() + ")");
        } else {
            winnerLabel.setText("Ganador Virtual: N/A");
        }
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("view/admin_view");
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }
}
