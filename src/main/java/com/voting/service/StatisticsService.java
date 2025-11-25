package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatisticsService {
    private final ElectionManager electionManager;

    public StatisticsService(ElectionManager electionManager) {
        this.electionManager = electionManager;
    }

    public Map<String, Double> getPercentagePerCandidate() {
        List<Candidate> candidates = electionManager.getCandidates();
        int totalVotes = candidates.stream().mapToInt(Candidate::getVoteCount).sum();

        Map<String, Double> percentages = new HashMap<>();
        if (totalVotes == 0) {
            candidates.forEach(c -> percentages.put(c.getId(), 0.0));
            return percentages;
        }

        for (Candidate c : candidates) {
            double percentage = (double) c.getVoteCount() / totalVotes * 100.0;
            percentages.put(c.getId(), percentage);
        }
        return percentages;
    }

    public Candidate getWinner() {
        return electionManager.getCandidates().stream()
                .max(Comparator.comparingInt(Candidate::getVoteCount))
                .orElse(null);
    }

    public int getTotalVotes() {
        return electionManager.getCandidates().stream().mapToInt(Candidate::getVoteCount).sum();
    }

    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== REPORTE DE ELECCIÓN ===\n");
        report.append("Total de Votos: ").append(getTotalVotes()).append("\n\n");

        Map<String, Double> percentages = getPercentagePerCandidate();
        List<Candidate> sortedCandidates = electionManager.getCandidates().stream()
                .sorted(Comparator.comparingInt(Candidate::getVoteCount).reversed())
                .collect(Collectors.toList());

        for (Candidate c : sortedCandidates) {
            report.append(String.format("%s (%s): %d votos (%.2f%%)\n",
                    c.getName(), c.getParty(), c.getVoteCount(), percentages.get(c.getId())));
        }

        Candidate winner = getWinner();
        if (winner != null) {
            report.append("\nGANADOR: ").append(winner.getName()).append("\n");
        }

        return report.toString();
    }
}
