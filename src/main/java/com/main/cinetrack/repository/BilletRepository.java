package com.main.cinetrack.repository;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.PlaceIntrouvableException;
import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.exception.TarifIntrouvableException;
import com.main.cinetrack.model.*;

public class BilletRepository implements IBilletRepository {

    // Appelle la procédure stockée PostgreSQL qui fait tout le travail d'achat.
    // NB : syntaxe "CALL ..." en SQL brut, pas "{call ...}" : le pilote JDBC nb_client_admis
    // Postgres ne sait traiter l'escape JDBC que pour les FUNCTION, pas les PROCEDURE.
    private static final String SQL_ACHETER_BILLET = "CALL acheter_billet(?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE billets SET idseance = ?, idtarif = ?, nombre_de_client_admit = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM billets WHERE id = ?";


    private final String SQL_SELECT = "SELECT b.id AS id_billet, b.numero, b.nb_client_admis, " +      // nom de colonne supposé
                                        "b.rangee, b.colonne, " +                                      // "collone" dans ton code : à vérifier
                                        "se.id AS id, se.dateSeance, se.heure, se.placesdispo AS placesDispo, " + // nom supposé
                                        "s.nom AS nom_salle, s.capacite, s.equipment AS equipment, " +
                                        "f.titre AS titre_film, f.genre AS genre_film, f.duree, f.note, f.synopsis, " +
                                        "t.id AS id_tarif, t.nom AS nom_tarif, t.montant " +              // "prix" supposé
                                        "FROM billets b " +
                                        "JOIN seances se ON se.id = b.idseance " +
                                        "JOIN films f ON f.id = se.idfilm " +
                                        "JOIN salles s ON s.id = se.idsalle " +
                                        "JOIN tarifs t ON t.id = b.idtarif";

    private final DataBaseConnexion db;

    public BilletRepository(DataBaseConnexion db) {
        this.db = db;
    }


    @Override
    public boolean isPlaceDispo(Place place, Seance seance){
        String sql = "SELECT COUNT(*) as placesDispo FROM billets WHERE " +
                     "colonne = ? AND rangee = ? AND idseance = ? ";

        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(sql)){

            stmt.setInt(1,place.getColonne());
            stmt.setString(2,place.getRangee());
            stmt.setInt(3,seance.getIdSeance());

            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                return rs.getInt("placesDispo") < 1;
            }
            else{
                throw new Exception("aucune place dans le ");
            }

        } catch (Exception e) {
            throw new DaoException("Le compte est impossible",e);
        }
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
            ps.setInt(6, billet.getNombreDeClient());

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
        int idSeance = (billet.getSeance() != null) ? billet.getSeance().getIdSeance() : 0;
        int idTarif = (billet.getTarif() != null) ? billet.getTarif().getIdTarif() : 0;

        try (Connection connection = db.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQL_UPDATE)) {

            stmt.setInt(1, idSeance);
            stmt.setInt(2, idTarif);
            stmt.setInt(3, billet.getNombreDeClient());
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
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Billet> findAll() {

        ArrayList<Billet> billets = new ArrayList<>();

        try(Connection c = db.getConnection();
            PreparedStatement ps = c.prepareStatement(SQL_SELECT)) {

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                billets.add(mapperBillet(rs));
            }

            return billets;
        } catch (Exception e) {
            throw new DaoException("Lecture des billets imposible",e);
        }
    }
    protected Billet mapperBillet(ResultSet rs) throws SQLException {
        try {
            // Ordre du constructeur : (id, numero, nombreDeClientAdmin, tarif, place, seance)
            return new Billet(rs.getInt("id_billet"),
                    rs.getObject("numero", UUID.class),
                    rs.getInt("nb_client_admis"),
                    mapperTarif(rs),
                    mapperPlace(rs),
                    mapperSeance(rs));
        } catch (SQLException e) {
            throw new DaoException("Mapping invalide", e);
        }
    }

    private Tarif mapperTarif(ResultSet rs) throws SQLException {
        // Ordre du constructeur : (idTarif, typeTarif, prix)
        return new Tarif(rs.getInt("id_tarif"),
                rs.getString("nom_tarif"),
                rs.getFloat("montant"));
    }

    private Place mapperPlace(ResultSet rs) throws SQLException {
        // Ordre du constructeur : (salle, rangee, colonne)
        return new Place(mapperSalle(rs),
                rs.getString("rangee"),
                rs.getInt("colonne"));
    }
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
