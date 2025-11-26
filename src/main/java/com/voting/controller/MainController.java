package com.voting.controller;

import javafx.fxml.FXML;
import java.io.IOException;

public class MainController {

    @FXML
    private void handleVoterLogin() throws IOException {
        System.out.println("Voter login clicked");
        // TODO: Navigate to Voter Login
    }

    @FXML
    private void handleAdminLogin() throws IOException {
        // In a real app, ask for password here
        com.voting.Main.setRoot("view/admin_view");
    }
}
