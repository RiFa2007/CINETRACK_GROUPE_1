package com.main.cinetrack.controllers;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.repository.*;
import com.main.cinetrack.service.*;
import io.github.cdimascio.dotenv.Dotenv;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.nio.file.FileSystemAlreadyExistsException;

public class MainController {

    @FXML
    private StackPane contentArea;

    private static StackPane staticContentArea;

    @FXML
    public void initialize() {
        staticContentArea = contentArea;
    }

    public static void changePage(String page) throws IOException {
        staticContentArea.getChildren().clear();
        FXMLLoader loader = new FXMLLoader(
                MainController.class.getResource("/com/main/cinetrack/" + page + ".fxml"));
        Parent parent = loader.load();
        staticContentArea.getChildren().add(parent);
    }


}