package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.PlaceIntrouvableException;
import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.exception.TarifIntrouvableException;
import com.main.cinetrack.model.Billet;

public class BilletRepository implements IBilletRepository {

    // Appelle la procédure stockée PostgreSQL qui fait tout le travail d'achat.
    // NB : syntaxe "CALL ..." en SQL brut, pas "{call ...}" : le pilote JDBC
    // Postgres ne sait traiter l'escape JDBC que pour les FUNCTION, pas les PROCEDURE.
    private static final String SQL_ACHETER_BILLET = "CALL acheter_billet(?, ?, ?, ?, ?, ?)";

    private final DataBaseConnexion db;

    public BilletRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Billet billet) throws PlaceReserveeException, PlacesInsuffisantesException {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_ACHETER_BILLET)) {

            ps.setInt(1, billet.getSeance().getIdSeance());
            ps.setInt(2, billet.getPlace().getSalle().getIdSalle());
            ps.setString(3, billet.getPlace().getRangee());
            ps.setInt(4, billet.getPlace().getColonne());
            ps.setInt(5, billet.getTarif().getIdTarif());
            ps.setInt(6, billet.getNombreDeClientAdmin());

            ps.execute();
            // Le numéro (UUID) et l'id du billet sont générés par la base ; on ne les
            // relit pas ici (la procédure ne les renvoie pas en paramètre OUT).

        } catch (SQLException e) {
            lancerExceptionMetier(e);
        } catch (ClassNotFoundException e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    /**
     * Traduit les RAISE EXCEPTION de la procédure 'acheter_billet' (identifiés par un
     * préfixe dans le message, ex: "PLACE_DEJA_RESERVEE: ...") en exceptions métier.
     * Cette méthode ne retourne jamais normalement : elle lève toujours une exception.
     */
    private void lancerExceptionMetier(SQLException e) throws PlaceReserveeException, PlacesInsuffisantesException {
        String message = e.getMessage() != null ? e.getMessage() : "";

        if (message.contains("SEANCE_INTROUVABLE")) {
            throw new SeanceIntrouvableException(message);
        }
        if (message.contains("PLACE_INTROUVABLE")) {
            throw new PlaceIntrouvableException(message);
        }
        if (message.contains("TARIF_INTROUVABLE")) {
            throw new TarifIntrouvableException(message);
        }
        if (message.contains("PLACES_INSUFFISANTES")) {
            throw new PlacesInsuffisantesException(message);
        }
        if (message.contains("PLACE_DEJA_RESERVEE")) {
            throw new PlaceReserveeException(message);
        }
        throw new DaoException("La base de donnée ne répond pas", e);
    }

    @Override
    public void modifier(Billet billet) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void supprimer(UUID id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Billet findById(UUID id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Billet> findAll() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
