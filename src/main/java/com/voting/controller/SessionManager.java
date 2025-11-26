package com.voting.controller;

import com.voting.model.Voter;

public class SessionManager {
    private static Voter currentVoter;

    public static void setCurrentVoter(Voter voter) {
        currentVoter = voter;
    }

    public static Voter getCurrentVoter() {
        return currentVoter;
    }

    public static void clear() {
        currentVoter = null;
    }
}
