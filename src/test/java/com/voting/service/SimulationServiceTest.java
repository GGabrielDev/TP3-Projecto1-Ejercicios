package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {
    private ElectionManager electionManager;
    private SimulationService simulationService;

    @BeforeEach
    void setUp() {
        new File("data/candidates.json").delete();
        new File("data/voters.json").delete();
        new File("data/votes.json").delete();

        electionManager = new ElectionManager();
        simulationService = new SimulationService(electionManager);
    }

    @Test
    void testSimulateVotes() {
        Candidate c1 = new Candidate("C1", "Alice", "A", "");
        electionManager.addCandidate(c1);

        simulationService.simulateVotes(100);

        assertEquals(100, electionManager.getVotes().size());
        assertEquals(100, electionManager.getCandidates().get(0).getVoteCount());
    }
}
