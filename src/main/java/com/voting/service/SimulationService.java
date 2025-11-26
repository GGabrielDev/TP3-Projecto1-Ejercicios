package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import com.voting.model.Voter;

import java.util.List;
import java.util.Random;

/**
 * Servicio para simular cargas masivas de votos.
 * Útil para pruebas de estrés y demostraciones.
 */
public class SimulationService {

    private final ElectionManager electionManager;
    private final Random random;

    public SimulationService(ElectionManager electionManager) {
        this.electionManager = electionManager;
        this.random = new Random();
    }

    /**
     * Simula una cantidad específica de votos aleatorios.
     * Genera votantes ficticios y asigna votos al azar a los candidatos existentes.
     * Cierra la elección automáticamente al finalizar.
     *
     * @param numberOfVotes Cantidad de votos a simular.
     */
    public void simulateVotes(int numberOfVotes) {
        List<Candidate> candidates = electionManager.getCandidates();
        if (candidates.isEmpty()) {
            throw new IllegalStateException("No candidates available for simulation.");
        }

        electionManager.setAutoSave(false); // Disable auto-save for performance
        electionManager.setAuditEnabled(false); // Disable audit logging for performance
        try {
            for (int i = 0; i < numberOfVotes; i++) {
                // Generate a fake voter
                String voterId = "SIM_" + System.currentTimeMillis() + "_" + i;
                Voter simVoter = new Voter(voterId, "Simulated Voter " + i);
                electionManager.registerVoter(simVoter);

                // Pick a random candidate
                Candidate randomCandidate = candidates.get(random.nextInt(candidates.size()));

                // Cast vote
                electionManager.castVote(voterId, randomCandidate.getId());
            }
        } finally {
            electionManager.setAutoSave(true); // Re-enable auto-save (triggers save)
            electionManager.setAuditEnabled(true);
        }

        // Auto-close election as requested
        electionManager.closeElection();
    }
}
