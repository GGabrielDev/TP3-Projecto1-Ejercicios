package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import com.voting.model.Voter;

import java.util.List;
import java.util.Random;
import java.util.UUID;

public class SimulationService {
    private final ElectionManager electionManager;
    private final Random random;

    public SimulationService(ElectionManager electionManager) {
        this.electionManager = electionManager;
        this.random = new Random();
    }

    public void simulateVotes(int numberOfVotes) {
        List<Candidate> candidates = electionManager.getCandidates();
        if (candidates.isEmpty())
            return;

        for (int i = 0; i < numberOfVotes; i++) {
            // Create a fake voter
            String fakeId = "SIM-" + UUID.randomUUID().toString().substring(0, 8);
            Voter fakeVoter = new Voter(fakeId, "Simulated Voter " + i);
            electionManager.registerVoter(fakeVoter);

            // Pick a random candidate
            Candidate randomCandidate = candidates.get(random.nextInt(candidates.size()));

            // Cast vote
            electionManager.castVote(fakeId, randomCandidate.getId());
        }
    }
}
