package com.voting.service;

import com.voting.model.Candidate;
import com.voting.model.ElectionManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StatisticsServiceTest {
    private ElectionManager electionManager;
    private StatisticsService statisticsService;

    private static final String TEST_DATA_DIR = "test_data";

    @BeforeEach
    void setUp() {
        deleteDirectory(new File(TEST_DATA_DIR));

        electionManager = new ElectionManager(TEST_DATA_DIR);
        statisticsService = new StatisticsService(electionManager);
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
    void testPercentageCalculation() {
        Candidate c1 = new Candidate("C1", "Alice", "A", "");
        Candidate c2 = new Candidate("C2", "Bob", "B", "");

        electionManager.addCandidate(c1);
        electionManager.addCandidate(c2);

        // Simulate votes: 3 for Alice, 1 for Bob
        c1.incrementVote();
        c1.incrementVote();
        c1.incrementVote();
        c2.incrementVote();

        Map<String, Double> stats = statisticsService.getPercentagePerCandidate();

        assertEquals(75.0, stats.get("C1"));
        assertEquals(25.0, stats.get("C2"));
    }

    @Test
    void testWinner() {
        Candidate c1 = new Candidate("C1", "Alice", "A", "");
        Candidate c2 = new Candidate("C2", "Bob", "B", "");

        electionManager.addCandidate(c1);
        electionManager.addCandidate(c2);

        c1.incrementVote();
        c1.incrementVote();
        c2.incrementVote();

        assertEquals("Alice", statisticsService.getWinner().getName());
    }
}
