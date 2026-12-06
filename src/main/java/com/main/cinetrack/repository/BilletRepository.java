package com.main.cinetrack.repository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.UUID;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.PlaceIntrouvableException;
import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.model.Billet;

public class BilletRepository implements IBilletRepository {

    /** Appelle la procédure stockée PostgreSQL qui fait tout le travail d'achat. */
    private static final String SQL_ACHETER_BILLET = "{call acheter_billet(?, ?, ?, ?, ?)}";

    private final DataBaseConnexion db;

    public BilletRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Billet billet) throws PlaceReserveeException, PlacesInsuffisantesException {
        UUID numero = billet.getNumero() != null ? billet.getNumero() : UUID.randomUUID();

        try (Connection cn = db.getConnection();
             CallableStatement cs = cn.prepareCall(SQL_ACHETER_BILLET)) {

            cs.setObject(1, numero);
            cs.setInt(2, billet.getSeance().getIdSeance());
            cs.setInt(3, billet.getPlace().getId());

            if (billet.getUtilisateur() != null) {
                cs.setInt(4, billet.getUtilisateur().getId());
            } else {
                cs.setNull(4, Types.INTEGER);
            }

            cs.setBigDecimal(5, BigDecimal.valueOf(billet.getTarif().getPrix()));

            cs.execute();

            // Le billet est bien créé : on garde le numéro généré sur l'objet.
            billet.setNumero(numero);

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
