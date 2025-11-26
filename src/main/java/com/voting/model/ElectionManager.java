package com.voting.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import com.voting.service.AuditService;
import com.voting.util.LocalDateTimeAdapter;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ElectionManager {
    private List<Candidate> candidates;
    private List<Voter> voters;
    private List<Vote> votes;
    private String electionTitle;

    private final String dataDir;
    private final String candidatesFile;
    private final String votersFile;
    private final String votesFile;

    private final Gson gson;
    private final AuditService auditService;

    private static ElectionManager instance;

    public static ElectionManager getInstance() {
        if (instance == null) {
            instance = new ElectionManager("data");
        }
        return instance;
    }

    public ElectionManager() {
        this("data");
    }

    public ElectionManager(String dataDir) {
        this.dataDir = dataDir;
        this.candidatesFile = dataDir + "/candidates.json";
        this.votersFile = dataDir + "/voters.json";
        this.votesFile = dataDir + "/votes.json";

        this.candidates = new ArrayList<>();
        this.voters = new ArrayList<>();
        this.votes = new ArrayList<>();
        this.gson = new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        this.auditService = new AuditService();
        this.electionTitle = "Elección General 2025";

        createDataDir();
        loadData();
    }

    private void createDataDir() {
        File dir = new File(this.dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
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

    public boolean authenticateVoter(String id, String password) {
        Optional<Voter> voter = getVoter(id);
        // In a real app, hash the password!
        return voter.isPresent() && !voter.get().hasVoted() &&
                (voter.get().getPassword() == null || voter.get().getPassword().equals(password));
    }

    // --- Voting Process ---
    public boolean castVote(String voterId, String candidateId) {
        Optional<Voter> voterOpt = getVoter(voterId);
        Optional<Candidate> candidateOpt = candidates.stream().filter(c -> c.getId().equals(candidateId)).findFirst();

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
        saveToFile(candidates, candidatesFile);
    }

    private void saveVoters() {
        saveToFile(voters, votersFile);
    }

    private void saveVotes() {
        saveToFile(votes, votesFile);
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
    }
}
