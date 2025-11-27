package com.voting.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.voting.service.ElectionManager;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

class ElectionManagerTest {
    private ElectionManager electionManager;

    private static final String TEST_DATA_DIR = "test_data";

    @BeforeEach
    void setUp() {
        // Clean up data files before each test
        deleteDirectory(new File(TEST_DATA_DIR));

        electionManager = new ElectionManager(TEST_DATA_DIR);
        electionManager.startNewElection("Test Election");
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
    void testAddCandidate() {
        Candidate c = new Candidate("C1", "Alice", "Party A");
        electionManager.addCandidate(c);

        assertEquals(1, electionManager.getCandidates().size());
        assertEquals("Alice", electionManager.getCandidates().get(0).getName());
    }

    @Test
    void testRegisterVoter() {
        Voter v = new Voter("12345678", "Bob");
        electionManager.registerVoter(v);

        assertTrue(electionManager.getVoter("12345678").isPresent());
    }

    @Test
    void testCastVote() {
        Candidate c = new Candidate("C1", "Alice", "Party A");
        electionManager.addCandidate(c);

        Voter v = new Voter("12345678", "Bob");
        electionManager.registerVoter(v);

        boolean success = electionManager.castVote("12345678", "C1");

        assertTrue(success);
        assertEquals(1, electionManager.getCandidates().get(0).getVoteCount());
        assertTrue(electionManager.getVoter("12345678").get().hasVoted());
    }

    @Test
    void testDoubleVoteFails() {
        Candidate c = new Candidate("C1", "Alice", "Party A");
        electionManager.addCandidate(c);

        Voter v = new Voter("12345678", "Bob");
        electionManager.registerVoter(v);

        electionManager.castVote("12345678", "C1");
        boolean secondVote = electionManager.castVote("12345678", "C1");

        assertFalse(secondVote);
        assertEquals(1, electionManager.getCandidates().get(0).getVoteCount());
    }
}
