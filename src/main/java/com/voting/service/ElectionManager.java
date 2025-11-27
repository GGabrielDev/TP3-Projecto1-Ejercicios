package com.voting.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import com.voting.model.Candidate;
import com.voting.model.ElectionStatus;
import com.voting.model.Vote;
import com.voting.model.Voter;
import com.voting.util.LocalDateTimeAdapter;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Clase Singleton que gestiona todo el ciclo de vida de la elección.
 * Controla candidatos, votantes, votos y el estado de la elección.
 * Maneja la persistencia de datos y el archivado de elecciones pasadas.
 */
public class ElectionManager {
    private List<Candidate> candidates;
    private List<Voter> voters;
    private List<Vote> votes;
    private String electionTitle;

    private ElectionStatus status;
    private final String dataDir;
    private final String historyDir;
    private final String candidatesFile;
    private final String votersFile;
    private final String votesFile;
    private final String metadataFile;

    private final Gson gson;
    private final AuditService auditService;

    private static ElectionManager instance;

    /**
     * Obtiene la instancia única del ElectionManager.
     *
     * @return La instancia singleton.
     */
    public static ElectionManager getInstance() {
        if (instance == null) {
            instance = new ElectionManager("data");
        }
        return instance;
    }

    public ElectionManager() {
        this("data");
    }

    private boolean autoSave = true;

    private static class ElectionMetadata {
        String electionTitle;
        ElectionStatus status;

        public ElectionMetadata(String electionTitle, ElectionStatus status) {
            this.electionTitle = electionTitle;
            this.status = status;
        }
    }

    public ElectionManager(String dataDir) {
        this.dataDir = dataDir;
        this.historyDir = dataDir + "/history";
        this.candidatesFile = dataDir + "/candidates.json";
        this.votersFile = dataDir + "/voters.json";
        this.votesFile = dataDir + "/votes.json";
        this.metadataFile = dataDir + "/metadata.json";

        this.candidates = new ArrayList<>();
        this.voters = new ArrayList<>();
        this.votes = new ArrayList<>();
        this.gson = new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        this.auditService = new AuditService();

        createDataDir();
        loadData();
        loadMetadata(); // Load metadata after data

        if (this.electionTitle == null) {
            this.electionTitle = "Elección General";
        }
        if (this.status == null) {
            this.status = ElectionStatus.NOT_STARTED;
        }
    }

    public void setAutoSave(boolean autoSave) {
        this.autoSave = autoSave;
        if (autoSave) {
            saveCandidates();
            saveVotes();
            saveVoters();
            saveMetadata();
        }
    }

    public void setAuditEnabled(boolean enabled) {
        this.auditService.setEnabled(enabled);
    }

    private void createDataDir() {
        File dir = new File(this.dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File history = new File(this.historyDir);
        if (!history.exists()) {
            history.mkdirs();
        }
    }

    public ElectionStatus getStatus() {
        return status;
    }

    /**
     * Inicia un nuevo ciclo electoral.
     * Archiva la elección actual si existe y reinicia los datos.
     *
     * @param title Título de la nueva elección.
     * @throws IllegalStateException Si ya hay una elección activa.
     */
    public void startNewElection(String title) {
        if (status == ElectionStatus.ACTIVE) {
            throw new IllegalStateException("Cannot start a new election while one is active.");
        }

        // Archive if there was previous data (and it wasn't just empty/fresh)
        if (!votes.isEmpty() || (status == ElectionStatus.CLOSED)) {
            archiveCurrentElection();
        }

        this.electionTitle = title;
        this.candidates.clear();
        this.votes.clear();

        // Reset voters status
        for (Voter v : voters) {
            v.setHasVoted(false);
        }

        this.status = ElectionStatus.ACTIVE;

        saveCandidates();
        saveVotes();
        saveVoters();
        saveMetadata();

        auditService.log("ELECTION_START", "Started new election: " + title);
    }

    /**
     * Cierra la elección actual, impidiendo nuevos votos.
     */
    public void closeElection() {
        if (status != ElectionStatus.ACTIVE) {
            return;
        }
        this.status = ElectionStatus.CLOSED;
        saveMetadata();
        auditService.log("ELECTION_CLOSE", "Closed election: " + electionTitle);
    }

    private void archiveCurrentElection() {
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String safeTitle = (electionTitle != null ? electionTitle : "Unknown_Election").replaceAll("\\s+", "_");
        String archivePath = historyDir + "/" + timestamp + "_" + safeTitle;
        File archiveFolder = new File(archivePath);
        if (!archiveFolder.mkdirs()) {
            System.err.println("Failed to create archive directory: " + archivePath);
            return;
        }

        saveToFile(candidates, archivePath + "/candidates.json");
        saveToFile(votes, archivePath + "/votes.json");
        saveToFile(voters, archivePath + "/voters.json"); // Snapshot of voters at that time

        // Also archive metadata for completeness
        try (Writer writer = new FileWriter(archivePath + "/metadata.json")) {
            gson.toJson(new ElectionMetadata(electionTitle, status), writer);
        } catch (IOException e) {
            e.printStackTrace();
        }

        auditService.log("ELECTION_ARCHIVE", "Archived election to: " + archivePath);
    }

    // --- Candidate Management ---
    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);
        saveCandidates();
        auditService.log("ADD_CANDIDATE", "Added candidate: " + candidate.getName());
    }

    public void removeCandidate(String candidateId) {
        candidates.removeIf(c -> c.getId().equals(candidateId));
        saveCandidates();
        auditService.log("REMOVE_CANDIDATE", "Removed candidate ID: " + candidateId);
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(candidates);
    }

    // --- Voter Management ---
    public void registerVoter(Voter voter) {
        if (getVoter(voter.getId()).isEmpty()) {
            voters.add(voter);
            saveVoters();
            auditService.log("REGISTER_VOTER", "Registered voter: " + voter.getId());
        }
    }

    public Optional<Voter> getVoter(String id) {
        return voters.stream().filter(v -> v.getId().equals(id)).findFirst();
    }

    // authenticateVoter removed as password authentication is no longer required

    // --- Voting Process ---
    /**
     * Registra un voto de un votante para un candidato.
     *
     * @param voterId     ID del votante.
     * @param candidateId ID del candidato seleccionado.
     * @return true si el voto fue exitoso, false si falló (elección cerrada, ya
     *         votó, etc.).
     */
    public boolean castVote(String voterId, String candidateId) {
        Optional<Voter> voterOpt = getVoter(voterId);
        Optional<Candidate> candidateOpt = candidates.stream().filter(c -> c.getId().equals(candidateId)).findFirst();

        if (status != ElectionStatus.ACTIVE) {
            auditService.log("VOTE_FAILED", "Attempt to vote while election is not ACTIVE. Status: " + status);
            return false;
        }

        if (voterOpt.isPresent() && candidateOpt.isPresent() && !voterOpt.get().hasVoted()) {
            Vote vote = new Vote(candidateId);
            votes.add(vote);

            Candidate candidate = candidateOpt.get();
            candidate.incrementVote();

            Voter voter = voterOpt.get();
            voter.setHasVoted(true);

            saveVotes();
            saveCandidates(); // Update vote counts
            saveVoters(); // Update hasVoted status

            auditService.log("VOTE_CAST", "Voter " + voterId + " voted for candidate " + candidateId);
            return true;
        }
        auditService.log("VOTE_FAILED", "Failed vote attempt by " + voterId);
        return false;
    }

    public List<Vote> getVotes() {
        return new ArrayList<>(votes);
    }

    // --- Persistence ---
    private void saveCandidates() {
        if (autoSave)
            saveToFile(candidates, candidatesFile);
    }

    private void saveVoters() {
        if (autoSave)
            saveToFile(voters, votersFile);
    }

    private void saveVotes() {
        if (autoSave)
            saveToFile(votes, votesFile);
    }

    private void saveMetadata() {
        if (autoSave) {
            try (Writer writer = new FileWriter(metadataFile)) {
                gson.toJson(new ElectionMetadata(electionTitle, status), writer);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private <T> void saveToFile(List<T> list, String filename) {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(list, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        candidates = loadFromFile(candidatesFile, new TypeToken<List<Candidate>>() {
        }.getType());
        voters = loadFromFile(votersFile, new TypeToken<List<Voter>>() {
        }.getType());
        votes = loadFromFile(votesFile, new TypeToken<List<Vote>>() {
        }.getType());

        // Re-sync vote counts from loaded candidates if needed, or trust the file
        if (candidates == null)
            candidates = new ArrayList<>();
        if (voters == null)
            voters = new ArrayList<>();
        if (votes == null)
            votes = new ArrayList<>();
    }

    private void loadMetadata() {
        File file = new File(metadataFile);
        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                ElectionMetadata meta = gson.fromJson(reader, ElectionMetadata.class);
                if (meta != null) {
                    this.electionTitle = meta.electionTitle;
                    this.status = meta.status;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private <T> List<T> loadFromFile(String filename, Type type) {
        File file = new File(filename);
        if (!file.exists())
            return new ArrayList<>();

        try (Reader reader = new FileReader(file)) {
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public String getElectionTitle() {
        return electionTitle;
    }

    public void setElectionTitle(String electionTitle) {
        this.electionTitle = electionTitle;
        saveMetadata();
    }
}
