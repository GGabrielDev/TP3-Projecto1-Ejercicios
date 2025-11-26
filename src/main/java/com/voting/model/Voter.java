package com.voting.model;

import java.util.Objects;

/**
 * Representa un votante registrado en el sistema.
 * Mantiene el estado de si ya ha emitido su voto.
 */
public class Voter {
    private String id; // DNI
    private String name;
    private boolean hasVoted;

    /**
     * Constructor para crear un nuevo votante.
     *
     * @param id   Identificador único (DNI o similar).
     * @param name Nombre completo del votante.
     */
    public Voter(String id, String name) {
        this.id = id;
        this.name = name;
        this.hasVoted = false;
    }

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

    /**
     * Verifica si el votante ya ha participado en la elección actual.
     *
     * @return true si ya votó, false en caso contrario.
     */
    public boolean hasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Voter voter = (Voter) o;
        return Objects.equals(id, voter.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
