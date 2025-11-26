package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import com.voting.model.ElectionStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {

    private ElectionManager electionManager;
    private SimulationService simulationService;
    private final String TEST_DATA_DIR = "test_data_sim";

    @BeforeEach
    void setUp() {
        electionManager = new ElectionManager(TEST_DATA_DIR);
        simulationService = new SimulationService(electionManager);
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteDirectory(new File(TEST_DATA_DIR));
    }

    @Test
    void testSimulateVotes() {
        // 1. Setup Election
        electionManager.startNewElection("Sim Election");
        Candidate c1 = new Candidate("C1", "Candidate 1", "Party A", "photo");
        Candidate c2 = new Candidate("C2", "Candidate 2", "Party B", "photo");
        electionManager.addCandidate(c1);
        electionManager.addCandidate(c2);

        // 2. Run Simulation
        int votesToSimulate = 50;
        simulationService.simulateVotes(votesToSimulate);

        // 3. Verify Results
        assertEquals(ElectionStatus.CLOSED, electionManager.getStatus(), "Election should be closed after simulation");

        int totalVotes = electionManager.getVotes().size();
        assertEquals(votesToSimulate, totalVotes, "Should have exactly " + votesToSimulate + " votes");

        // Verify candidates received votes (probabilistic, but likely > 0 for 50 votes)
        int c1Votes = electionManager.getCandidates().get(0).getVoteCount();
        int c2Votes = electionManager.getCandidates().get(1).getVoteCount();
        assertEquals(votesToSimulate, c1Votes + c2Votes, "Sum of candidate votes should match total");
    }

    @Test
    void testSimulateWithNoCandidates() {
        electionManager.startNewElection("Empty Election");
        assertThrows(IllegalStateException.class, () -> {
            simulationService.simulateVotes(10);
        });
    }

    private void deleteDirectory(File file) throws IOException {
        if (file.isDirectory()) {
            try (var stream = Files.walk(file.toPath())) {
                stream.sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        }
    }
}
