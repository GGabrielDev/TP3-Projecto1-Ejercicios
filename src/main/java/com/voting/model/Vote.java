package com.voting.model;

import java.time.LocalDateTime;

public class Vote {
    private String candidateId;
    private LocalDateTime timestamp;

    public Vote(String candidateId) {
        this.candidateId = candidateId;
        this.timestamp = LocalDateTime.now();
    }

    public String getCandidateId() {
        return candidateId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
