package com.voting.model;

import java.util.Objects;

/**
 * Representa un candidato en el sistema de votación.
 * Almacena información básica como nombre, partido y conteo de votos.
 */
public class Candidate {
    private String id;
    private String name;
    private String party;
    private int voteCount;

    /**
     * Constructor para crear un nuevo candidato.
     *
     * @param id    Identificador único del candidato.
     * @param name  Nombre completo del candidato.
     * @param party Partido político al que pertenece.
     */
    public Candidate(String id, String name, String party) {
        this.id = id;
        this.name = name;
        this.party = party;
        this.voteCount = 0;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public int getVoteCount() {
        return voteCount;
    }

    /**
     * Incrementa el conteo de votos del candidato en uno.
     */
    public void incrementVote() {
        this.voteCount++;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Candidate candidate = (Candidate) o;
        return Objects.equals(id, candidate.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + party + ")";
    }
}
