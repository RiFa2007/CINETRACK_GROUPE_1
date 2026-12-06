package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Tarif;

public class BilletRepository implements IBilletRepository {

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
    public void ajouter(Billet billet) {
        UUID numero = (billet.getNumero() != null) ? billet.getNumero() : UUID.randomUUID();
        billet.setNumero(numero);

        int idSeance = (billet.getSeance() != null) ? billet.getSeance().getIdSeance() : 0;
        int idTarif = (billet.getTarif() != null) ? billet.getTarif().getIdTarif() : 0;

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_INSERT)) {

            stmt.setObject(1, billet.getNumero());
            stmt.setInt(2, idSeance);
            stmt.setInt(3, idTarif);
            stmt.setInt(4, billet.getNombreDeClientAdmin());

            stmt.executeUpdate();
        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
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