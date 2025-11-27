package com.voting.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.voting.service.ElectionManager;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class ElectionCycleTest {

    private ElectionManager electionManager;
    private final String TEST_DATA_DIR = "test_data_cycle";

    @BeforeEach
    void setUp() {
        electionManager = new ElectionManager(TEST_DATA_DIR);
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteDirectory(new File(TEST_DATA_DIR));
    }

    @Test
    void testInitialStatus() {
        assertEquals(ElectionStatus.NOT_STARTED, electionManager.getStatus());
    }

    @Test
    void testStartNewElection() {
        electionManager.startNewElection("Election 2025");
        assertEquals(ElectionStatus.ACTIVE, electionManager.getStatus());
        assertEquals("Election 2025", electionManager.getElectionTitle());
    }

    @Test
    void testCloseElection() {
        electionManager.startNewElection("Election 2025");
        electionManager.closeElection();
        assertEquals(ElectionStatus.CLOSED, electionManager.getStatus());
    }

    @Test
    void testVotingBlockedWhenClosed() {
        electionManager.startNewElection("Election 2025");
        Candidate c1 = new Candidate("C1", "Candidate 1", "Party A");
        electionManager.addCandidate(c1);
        Voter v1 = new Voter("V1", "Voter 1");
        electionManager.registerVoter(v1);

        electionManager.closeElection();

        boolean voteResult = electionManager.castVote("V1", "C1");
        assertFalse(voteResult, "Vote should be rejected when election is closed");
    }

    @Test
    void testArchiving() {
        // 1. Start Election 1
        electionManager.startNewElection("Election 1");
        Candidate c1 = new Candidate("C1", "Candidate 1", "Party A");
        electionManager.addCandidate(c1);
        Voter v1 = new Voter("V1", "Voter 1");
        electionManager.registerVoter(v1);
        electionManager.castVote("V1", "C1");

        // 2. Start Election 2 (Should archive Election 1)
        electionManager.closeElection();
        electionManager.startNewElection("Election 2");

        // 3. Verify Archive Exists
        File historyDir = new File(TEST_DATA_DIR + "/history");
        assertTrue(historyDir.exists() && historyDir.isDirectory());
        File[] archives = historyDir.listFiles();
        assertNotNull(archives);
        assertTrue(archives.length > 0, "Should have at least one archive");

        // 4. Verify Election 2 is clean
        assertTrue(electionManager.getCandidates().isEmpty());
        assertTrue(electionManager.getVotes().isEmpty());
        // Voter V1 should be reset
        Voter v1Refreshed = electionManager.getVoter("V1").get();
        assertFalse(v1Refreshed.hasVoted());
    }

    @Test
    void testStartElectionWhileActive() {
        electionManager.startNewElection("Election 1");
        assertThrows(IllegalStateException.class, () -> {
            electionManager.startNewElection("Election 2");
        }, "Should throw exception if starting new election while one is active");
    }

    @Test
    void testCloseElectionWhenNotActive() {
        // Should not throw exception
        electionManager.closeElection();
        assertEquals(ElectionStatus.NOT_STARTED, electionManager.getStatus());
    }

    @Test
    void testArchiveEmptyElection() {
        electionManager.startNewElection("Empty Election");
        electionManager.closeElection();
        electionManager.startNewElection("Next Election");

        // Verify archive created even if empty (or check logic if it skips)
        // Current logic: if (!votes.isEmpty() || (status == ElectionStatus.CLOSED)) ->
        // archive
        // So it should archive.
        File historyDir = new File(TEST_DATA_DIR + "/history");
        File[] archives = historyDir.listFiles();
        assertNotNull(archives);
        assertTrue(archives.length > 0, "Should archive even if empty if it was closed");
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
