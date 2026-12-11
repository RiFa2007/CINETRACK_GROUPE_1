package com.main.cinetrack.repository;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.database.DataBaseConnexion;

public class SeanceRepository implements ISeanceRepository {

    private final DataBaseConnexion db;

    public SeanceRepository(DataBaseConnexion db) {
        this.db = db;
    }

    private final String SQL_FIND = "SELECT s.nom as nom_salle, s.capacite, s.equipment, f.titre as titre_film, " +
            "f.genre as genre_film, f.duree, f.note, f.synopsis, " +
            "se.id, se.dateSeance, se.heure, se.placesDispo " +
            "FROM seances se " +
            "JOIN films f ON f.id = se.idFilm " +
            "JOIN salles s ON s.id = se.idSalle ";

    @Override
    public void ajouter(Seance seance) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO seances (idSalle,idFilm,dateSeance,heure,placesDispo) VALUES (?,?,?,?,?)";

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, seance.getSalle().getIdSalle());
            stmt.setInt(2, seance.getFilm().getIdFilm());
            stmt.setDate(3, Date.valueOf(seance.getDateSeance()));
            stmt.setTime(4, Time.valueOf(seance.getHeure())); // LocalTime -> Time
            stmt.setInt(5, seance.getPlacesDispo());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    @Override
    public void modifier(Seance seance) {
        String sql = "UPDATE seances SET idfilm = ?, idsalle = ?, dateSeance = ?, heure = ?, placesDispo = ? " +
                "WHERE id = ?";

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, seance.getFilm().getIdFilm());
            stmt.setInt(2, seance.getSalle().getIdSalle());
            stmt.setDate(3, Date.valueOf(seance.getDateSeance()));
            stmt.setTime(4, Time.valueOf(seance.getHeure()));
            stmt.setInt(5, seance.getPlacesDispo());
            stmt.setInt(6, seance.getIdSeance());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    @Override
    public void supprimer(int id) {
        String sql = "DELETE FROM seances WHERE id = ?";

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new DaoException("La base de donnée ne répond pas", e);
        }
    }

    @Override
    public List<Seance> findByDate(String date) {
        List<Seance> liste = new ArrayList<>();
        String sql =SQL_FIND +
                "WHERE TO_CHAR(dateseance, 'YYYY-MM-DD') ILIKE ? ORDER BY heure";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // ✅ Conversion String → java.sql.Date
            ps.setString(1, "%"+ date+ "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperSeance(rs));
                }
            }

        } catch (Exception e) {
            throw new DaoException("Aucune seance pour cette date",e);
        }
        return liste;
    }

    @Override
    public List<Seance> troisProchaineSeance() {
        List<Seance> liste = new ArrayList<>();

        String sql = SQL_FIND+
                "WHERE dateseance > NOW() " +
                "ORDER BY dateseance ASC LIMIT 3";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                liste.add(mapperSeance(rs));
            }
            return liste;
        } catch (Exception e) {
            throw new DaoException("Aucune seance programée",e);
        }
    }


    @Override
    public Seance findById(int id) {
        String sql = SQL_FIND + "WHERE se.id = ?";

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {          // indispensable avant de lire
                    return mapperSeance(rs);
                }
                return null;              // aucune séance trouvée
            }
        } catch (Exception e) {
            throw new DaoException("Lecture de la table impossible", e);
        }
    }

    @Override
    public List<Seance> findAll() {

        ArrayList<Seance> seances = new ArrayList<>();

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_FIND)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    seances.add(mapperSeance(rs));
                }
                return seances;
            }
        } catch (Exception e) {
            throw new DaoException("Lecture de la table impossible", e);
        }
    }

    // Mappers privés
    protected Seance mapperSeance(ResultSet rs) throws SQLException {
        try {
            LocalDate date = rs.getObject("dateSeance", LocalDate.class);
            LocalTime heure = rs.getObject("heure", LocalTime.class);

            // Ordre du constructeur : (id, salle, film, date, heure, places)
            return new Seance(rs.getInt("id"),
                    mapperSalle(rs),
                    mapperFilm(rs),
                    date,
                    heure,
                    rs.getInt("placesDispo"));
        } catch (SQLException e) {
            throw new DaoException("Mapping invalide", e);
        }
    }

    protected Salle mapperSalle(ResultSet rs) throws SQLException {
        return new Salle(rs.getString("nom_salle"),
                rs.getInt("capacite"),
                new SalleRepository(db).lireEquipement(rs.getArray("equipment")));
    }

    protected Film mapperFilm(ResultSet rs) throws SQLException {
        return new Film(rs.getString("titre_film"),
                rs.getString("genre_film"),
                rs.getInt("duree"),
                rs.getInt("note"),
                rs.getString("synopsis"),
                null);
    }
}