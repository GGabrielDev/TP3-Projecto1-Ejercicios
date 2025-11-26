package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {
    private ElectionManager electionManager;
    private SimulationService simulationService;

    private static final String TEST_DATA_DIR = "test_data";

    @BeforeEach
    void setUp() {
        deleteDirectory(new File(TEST_DATA_DIR));

        electionManager = new ElectionManager(TEST_DATA_DIR);
        simulationService = new SimulationService(electionManager);
    }

    @AfterEach
    void tearDown() {
        deleteDirectory(new File(TEST_DATA_DIR));
    }

    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
            directory.delete();
        }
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
