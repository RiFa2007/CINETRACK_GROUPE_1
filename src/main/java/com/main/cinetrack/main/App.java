package com.main.cinetrack.main;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.repository.*;
import com.main.cinetrack.service.*;
import io.github.cdimascio.dotenv.Dotenv;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {
    private static Scene  scene;
    /**
     * The main entry point for all JavaFX applications.
     * The start method is called after the init method has returned,
     * and after the system is ready for the application to begin running.
     *
     * <p>
     * NOTE: This method is called on the JavaFX Application Thread.
     * </p>
     *
     * @param primaryStage the primary stage for this application, onto which
     *                     the application scene can be set.
     *                     Applications may create other stages, if needed, but they will not be
     *                     primary stages.
     * @throws Exception if something goes wrong
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/main/cinetrack/login.fxml"));
        scene = new Scene(fxmlLoader.load());
        primaryStage.setScene(scene);
//        primaryStage.setResizable(false);
        Image appIcon = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/com/main/images/movie.png"))
        );
        primaryStage.getIcons().add(appIcon);
        primaryStage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/main/cinetrack/" + fxml + ".fxml"));
        return loader.load();
    }
    private static DataBaseConnexion getDatabaseConnection(){
        Dotenv dotenv = Dotenv.load();
        String url = dotenv.get("URL");
        String user = dotenv.get("USER");
        String password =  dotenv.get("PASSWORD");

        return new DataBaseConnexion(url, user, password);
    }

    public static FilmService getFilmService(){
        FilmRepository repository = new FilmRepository(getDatabaseConnection());
        return new FilmService(repository);
    }

    public static SalleService getSalleService(){
        SalleRepository repository = new SalleRepository(getDatabaseConnection());
        return new SalleService(repository);
    }

    public static SeanceService getSeanceService(){
        DataBaseConnexion connection = getDatabaseConnection();
        SeanceRepository repository = new SeanceRepository(connection);
        SalleRepository repositorySalle = new SalleRepository(connection);
        FilmRepository repositoryFilm = new FilmRepository(connection);
        return new SeanceService(repository, repositoryFilm, repositorySalle);
    }

    public static BilletService getBilletService(){
        BilletRepository repository = new BilletRepository(getDatabaseConnection());
        return new BilletService(repository);
    }

    public static TarifService getTarifService(){
        TarifRepository repository = new TarifRepository(getDatabaseConnection());
        return new TarifService(repository);
    }

    public static PlaceService getPlaceService(){
        PlaceRepository repository = new PlaceRepository(getDatabaseConnection());
        return new PlaceService(repository);
    }

    public static AuthService getAuthService(){
        UtilisateurRepository repository = new UtilisateurRepository(getDatabaseConnection());
        return new AuthService(repository);
    }

    public static UtilisateurService getUtilisateurService(){
        UtilisateurRepository repository = new UtilisateurRepository(getDatabaseConnection());
        return new UtilisateurService(repository);
    }

}
