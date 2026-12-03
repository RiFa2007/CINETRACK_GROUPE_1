package com.main.cinetrack.repository;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Salle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlaceRepository implements IPlaceRepository {

    private static final String SQL_INSERT =
            "INSERT INTO places (idSalle, reservee) VALUES (?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE places SET idSalle = ?, reservee = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM places WHERE id = ?";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, idSalle, reservee FROM places WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, idSalle, reservee FROM places ORDER BY id";

    private static final String SQL_RESERVER =
            "UPDATE places SET reservee = TRUE WHERE id = ?";

    private final DataBaseConnexion db;

    public PlaceRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Place place) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, place.getSalle().getIdSalle());
            ps.setBoolean(2, place.getReservee());
            ps.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Ajout de la place impossible", e);
        }
    }

    @Override
    public void modifier(Place place) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {

            ps.setInt(1, place.getSalle().getIdSalle());
            ps.setBoolean(2, place.getReservee());
            ps.setInt(3, place.getId());

            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune place à modifier pour l'id " + place.getId());
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Modification de la place impossible : id=" + place.getId(), e);
        }
    }

    @Override
    public void supprimer(int id) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune place à supprimer pour l'id " + id);
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Suppression de la place impossible : id=" + id, e);
        }
    }

    @Override
    public Place findById(int id) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Lecture de la place impossible : id=" + id, e);
        }
    }

    @Override
    public List<Place> findAll() {
        List<Place> places = new ArrayList<>();

        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                places.add(mapper(rs));
            }
            return places;

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Lecture des places impossible", e);
        }
    }

    @Override
    public void reserverPlace(int id) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_RESERVER)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune place à réserver pour l'id " + id);
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Réservation de la place impossible : id=" + id, e);
        }
    }

    /** Convertit la ligne courante du ResultSet en objet Place. */
    private Place mapper(ResultSet rs) throws SQLException {
        int idSalle = rs.getInt("idSalle");
        Salle salle = new Salle(idSalle, null, 0, null);
        return new Place(rs.getInt("id"), salle, rs.getBoolean("reservee"));
    }
}
