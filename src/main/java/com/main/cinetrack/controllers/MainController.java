package com.main.cinetrack.controllers;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.service.FilmService;
import com.main.cinetrack.service.SalleService;
import com.main.cinetrack.service.SeanceService;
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

    private DataBaseConnexion getDatabaseConnection(){
        Dotenv dotenv = Dotenv.load();
        String url = dotenv.get("URL");
        String user = dotenv.get("USER");
        String password =  dotenv.get("PASSWORD");

        return new DataBaseConnexion(url, user, password);
    }

    public FilmService getFilmService(){
        FilmRepository repository = new FilmRepository(getDatabaseConnection());
        return new FilmService(repository);
    }

    public SalleService getSalleSerivce(){
        SalleRepository repository = new SalleRepository(getDatabaseConnection());
        return new SalleService(repository);
    }

    public SeanceService getSeanceService(){
        SeanceRepository repository = new SeanceRepository(getDatabaseConnection());
        SalleRepository repositorySalle = new SalleRepository(getDatabaseConnection());
        FilmRepository repositoryFilm = new FilmRepository(getDatabaseConnection());
        return new SeanceService(repository);
    }

}