package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import com.voting.model.Voter;

import java.util.List;
import java.util.Random;

public class SimulationService {

    private final ElectionManager electionManager;
    private final Random random;

    public SimulationService(ElectionManager electionManager) {
        this.electionManager = electionManager;
        this.random = new Random();
    }

    public void simulateVotes(int numberOfVotes) {
        List<Candidate> candidates = electionManager.getCandidates();
        if (candidates.isEmpty()) {
            throw new IllegalStateException("No candidates available for simulation.");
        }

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

        // Auto-close election as requested
        electionManager.closeElection();
    }
}
