package com.voting.model;

/**
 * Clase auxiliar para transportar datos de resultados de candidatos a la vista.
 */
public class CandidateResult {
    private String name;
    private String party;
    private int votes;
    private String percentage;

    public CandidateResult(String name, String party, int votes, double percentage) {
        this.name = name;
        this.party = party;
        this.votes = votes;
        this.percentage = String.format("%.2f%%", percentage);
    }

    public String getName() {
        return name;
    }

    public String getParty() {
        return party;
    }

    public int getVotes() {
        return votes;
    }

    public String getPercentage() {
        return percentage;
    }
}
