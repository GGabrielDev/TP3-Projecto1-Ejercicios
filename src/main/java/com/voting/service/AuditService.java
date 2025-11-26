package com.voting.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servicio de auditoría para registrar eventos importantes del sistema.
 * Escribe logs tanto en la consola como en un archivo de texto.
 */
public class AuditService {
    private static final String LOG_FILE = "data/audit.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Registra una acción en el log de auditoría.
     *
     * @param action  Tipo de acción (ej. VOTE_CAST, ELECTION_START).
     * @param details Detalles adicionales del evento.
     */
    private boolean enabled = true;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Registra una acción en el log de auditoría.
     *
     * @param action  Tipo de acción (ej. VOTE_CAST, ELECTION_START).
     * @param details Detalles adicionales del evento.
     */
    public void log(String action, String details) {
        if (!enabled)
            return;
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logEntry = String.format("[%s] [%s] %s", timestamp, action, details);

        System.out.println(logEntry); // Also print to console

        try (FileWriter fw = new FileWriter(LOG_FILE, true);
                PrintWriter pw = new PrintWriter(fw)) {
            pw.println(logEntry);
        } catch (IOException e) {
            System.err.println("Error writing to audit log: " + e.getMessage());
        }
    }
}
