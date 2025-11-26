package com.voting.model;

import java.time.LocalDateTime;

/**
 * Representa un voto individual emitido en la elección.
 * Registra el candidato seleccionado y la fecha/hora de emisión.
 */
public class Vote {
    private String candidateId;
    private LocalDateTime timestamp;

    /**
     * Constructor para emitir un voto.
     *
     * @param candidateId ID del candidato seleccionado.
     */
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
