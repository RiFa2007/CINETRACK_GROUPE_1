package com.main.cinetrack.repository;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Salle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaceRepository implements IPlaceRepository {

    private static final String SQL_INSERT =
            "INSERT INTO places (idSalle, rangee, colonne) VALUES (?, ?, ?)";

    // Suppression logique : une place supprimée pour de vrai effacerait aussi, via la
    // contrainte ON DELETE CASCADE, tous les billets déjà vendus pour cette place.
    private static final String SQL_SUPPRIMER =
            "UPDATE places SET idDeleted = TRUE WHERE idSalle = ? AND rangee = ? AND colonne = ?";

    private static final String SQL_FIND_BY_ID =
            "SELECT idSalle, rangee, colonne, idDeleted FROM places "
                    + "WHERE idSalle = ? AND rangee = ? AND colonne = ?";

    private static final String SQL_FIND_ALL =
            "SELECT idSalle, rangee, colonne, idDeleted FROM places "
                    + "WHERE idDeleted IS NOT TRUE ORDER BY idSalle, rangee, colonne";

    private final DataBaseConnexion db;

    public PlaceRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Place place) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, place.getSalle().getIdSalle());
            ps.setString(2, place.getRangee());
            ps.setInt(3, place.getColonne());
            ps.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Ajout de la place impossible", e);
        }
    }

    @Override
    public void supprimer(int idSalle, String rangee, int colonne) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_SUPPRIMER)) {

            ps.setInt(1, idSalle);
            ps.setString(2, rangee);
            ps.setInt(3, colonne);

            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune place à supprimer pour idSalle=" + idSalle
                        + ", rangee=" + rangee + ", colonne=" + colonne);
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Suppression de la place impossible", e);
        }
    }

    @Override
    public Place findById(int idSalle, String rangee, int colonne) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_FIND_BY_ID)) {

            ps.setInt(1, idSalle);
            ps.setString(2, rangee);
            ps.setInt(3, colonne);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Lecture de la place impossible", e);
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

    /** Convertit la ligne courante du ResultSet en objet Place. */
    private Place mapper(ResultSet rs) throws SQLException {
        int idSalle = rs.getInt("idSalle");
        Salle salle = new Salle(idSalle, null, 0, null);
        return new Place(salle, rs.getString("rangee"), rs.getInt("colonne"), rs.getBoolean("idDeleted"));
    }
}
