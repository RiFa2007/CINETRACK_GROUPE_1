package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Seance;

public class SeanceRepository implements ISeanceRepository {

    private static final String SQL_INSERT =
            "INSERT INTO seances (id_film, id_salle, date_seance, heure, places_dispo) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE seances SET id_film = ?, id_salle = ?, date_seance = ?, heure = ?, places_dispo = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM seances WHERE id = ?";

    private static final String SQL_SELECT_BASE =
            "SELECT s.id, s.id_film, s.id_salle, s.date_seance, s.heure, s.places_dispo, "
          + "       f.titre AS titre_film, sa.nom AS nom_salle "
          + "FROM seances s "
          + "LEFT JOIN films f ON s.id_film = f.id "
          + "LEFT JOIN salles sa ON s.id_salle = sa.id ";

    private static final String SQL_FIND_BY_ID =
            SQL_SELECT_BASE + "WHERE s.id = ?";

    private static final String SQL_FIND_ALL =
            SQL_SELECT_BASE + "ORDER BY s.date_seance, s.heure";

    private final DataBaseConnexion db;

    public SeanceRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Seance seance) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            remplirParametres(ps, seance);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    seance.setIdSeance(cles.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new DaoException("Ajout de la séance impossible", e);
        } catch (ClassNotFoundException e) {
            throw new DaoException("Driver PostgreSQL introuvable", e);
        }
    }

    @Override
    public void modifier(Seance seance) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {

            remplirParametres(ps, seance);
            ps.setInt(6, seance.getIdSeance());

            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune séance à modifier pour l'id " + seance.getIdSeance());
            }

        } catch (SQLException e) {
            throw new DaoException("Modification de la séance impossible : id=" + seance.getIdSeance(), e);
        } catch (ClassNotFoundException e) {
            throw new DaoException("Driver PostgreSQL introuvable", e);
        }
    }

    @Override
    public void supprimer(int id) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucune séance à supprimer pour l'id " + id);
            }

        } catch (SQLException e) {
            throw new DaoException("Suppression de la séance impossible : id=" + id, e);
        } catch (ClassNotFoundException e) {
            throw new DaoException("Driver PostgreSQL introuvable", e);
        }
    }

    @Override
    public Seance findById(int id) {
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_FIND_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Lecture de la séance impossible : id=" + id, e);
        }
    }

    @Override
    public List<Seance> findAll() {
        List<Seance> seances = new ArrayList<>();

        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                seances.add(mapper(rs));
            }
            return seances;

        } catch (SQLException | ClassNotFoundException e) {
            throw new DaoException("Lecture des séances impossible", e);
        }
    }

    private void remplirParametres(PreparedStatement ps, Seance seance) throws SQLException {
        ps.setInt(1, seance.getIdFilm());
        ps.setInt(2, seance.getIdSalle());
        ps.setString(3, seance.getDateSeance());
        ps.setString(4, seance.getHeure());
        ps.setInt(5, seance.getPlacesDispo());
    }

    private Seance mapper(ResultSet rs) throws SQLException {
        Seance seance = new Seance(
                rs.getInt("id"),
                rs.getInt("id_film"),
                rs.getInt("id_salle"),
                rs.getString("date_seance"),
                rs.getString("heure"),
                rs.getInt("places_dispo")
        );
        seance.setTitre(rs.getString("titre_film"));
        seance.setNomSalle(rs.getString("nom_salle"));
        return seance;
    }
}
