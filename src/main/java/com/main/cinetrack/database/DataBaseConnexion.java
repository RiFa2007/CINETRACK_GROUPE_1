package com.main.cinetrack.database;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnexion {
    private String url;
    private String user;
    private String password;

    public DataBaseConnexion() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.url = dotenv.get("URL");
        this.user = dotenv.get("USER");
        this.password = dotenv.get("PASSWORD");
    }

    public Connection getConnection() throws SQLException, ClassNotFoundException {
        if (url == null || url.trim().isEmpty()) {
            throw new SQLException("Configuration BD manquante : renseignez URL, USER et PASSWORD dans le fichier .env");
        }try{
        return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

}
