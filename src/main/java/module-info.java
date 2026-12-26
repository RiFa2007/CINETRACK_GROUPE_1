module com.main.cinetrack {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires io.github.cdimascio.dotenv.java;
    requires java.rmi;
    requires jfxtras.controls;
    requires org.junit.jupiter.api;

    opens com.main.cinetrack to javafx.fxml;
    exports com.main.cinetrack.main;
    opens com.main.cinetrack.main to javafx.fxml;
    opens com.main.cinetrack.controllers to javafx.fxml;
    opens com.main.cinetrack.controllers.SalleController to javafx.fxml;
    opens com.main.cinetrack.controllers.FilmControllers to javafx.fxml;
    opens com.main.cinetrack.controllers.SeanceControllers to javafx.fxml;
    opens com.main.cinetrack.controllers.BilletControllers to javafx.fxml;
    opens com.main.cinetrack.controllers.TarifController to javafx.fxml;
    opens com.main.cinetrack.model to javafx.base;
    opens com.main.cinetrack.service to org.junit.platform.commons;
    opens com.main.cinetrack.repository to org.junit.platform.commons;
    opens com.main.cinetrack.exception to org.junit.platform.commons;
}