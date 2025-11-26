package com.voting.model;

/**
 * Enumera los posibles estados del ciclo de una elección.
 */
public enum ElectionStatus {
    /** La elección no ha comenzado. */
    NOT_STARTED,
    /** La elección está en curso y se aceptan votos. */
    ACTIVE,
    /** La elección ha finalizado y no se aceptan más votos. */
    CLOSED
}
