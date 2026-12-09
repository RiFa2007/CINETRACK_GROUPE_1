package com.main.cinetrack.repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.*;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Tarif;

public class BilletRepository implements IBilletRepository {

    /** Appelle la procédure stockée PostgreSQL qui fait tout le travail d'achat. */
    private static final String SQL_ACHETER_BILLET = "{call acheter_billet(?, ?, ?, ?, ?)}";

    private final DataBaseConnexion db;

    public BilletRepository(DataBaseConnexion db) {
        this.db = db;
    }

    private static final String COLONNES = "id, idseance, idtarif, nombre_de_client_admit";

    private static final String SQL_FIND =
            "SELECT " + COLONNES + " FROM billets ";

    private static final String SQL_INSERT =
            "INSERT INTO billets (id, idseance, idtarif, nombre_de_client_admit) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE billets SET idseance = ?, idtarif = ?, nombre_de_client_admit = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM billets WHERE id = ?";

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
        int idSeance = (billet.getSeance() != null) ? billet.getSeance().getIdSeance() : 0;
        int idTarif = (billet.getTarif() != null) ? billet.getTarif().getIdTarif() : 0;

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_UPDATE)) {

            stmt.setInt(1, idSeance);
            stmt.setInt(2, idTarif);
            stmt.setInt(3, billet.getNombreDeClientAdmin());
            stmt.setObject(4, billet.getNumero());

            stmt.executeUpdate();
        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    @Override
    public void supprimer(UUID id) {
        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_DELETE)) {

            stmt.setObject(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    @Override
    public Billet findById(UUID id) {
        String sql = SQL_FIND + "WHERE id = ?";

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setObject(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapperBillet(rs);
                }
                return null;
            }
        } catch (Exception e) {
            throw new DaoException("Lecture de la table impossible", e);
        }
    }

    @Override
    public List<Billet> findAll() {
        ArrayList<Billet> billets = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_FIND);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                billets.add(mapperBillet(rs));
            }
            return billets;
        } catch (Exception e) {
            throw new DaoException("Lecture de la table impossible", e);
        }
    }

    private Billet mapperBillet(ResultSet rs) throws SQLException {
        try {
            UUID numero = rs.getObject("id", UUID.class);
            int idSeance = rs.getInt("idseance");
            int idTarif = rs.getInt("idtarif");
            int nbClients = rs.getInt("nombre_de_client_admit");

            Seance seance = new Seance();
            seance.setIdSeance(idSeance);

            Tarif tarif = new Tarif();
            tarif.setIdTarif(idTarif);

            Place place = null;

            return new Billet(numero, nbClients, tarif, place, seance);
        } catch (SQLException e) {
            throw new DaoException("Mapping invalide", e);
        }
    }
}