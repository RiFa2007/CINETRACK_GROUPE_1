package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Tarif;

public class TarifRepository implements ITarifRepository {

    private final DataBaseConnexion db;

    private final String SQL_SELECT = "SELECT t.id, t.nom, t.montant " +
                                      "FROM tarifs t ";

    public TarifRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Tarif tarif) throws DaoException{
        String sql = "INSERT INTO tarifs (montant, nom) VALUES (?,?)";

        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(sql)){
            stmt.setDouble(1,tarif.getPrix());
            stmt.setString(2,tarif.getTypeTarif());

            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Ajout impossible dans la base de donnée ",e);
        }
    }

    @Override
    public void modifier(Tarif tarif) throws DaoException{
        String sql = "UPDATE tarifs SET montant = ?, nom = ? WHERE id = ?";

        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(sql)){

            stmt.setDouble(1,tarif.getPrix());
            stmt.setString(2,tarif.getTypeTarif());
            stmt.setInt(3,tarif.getIdTarif());

            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Mise à jour du tarif impossible",e);
        }

    }

    @Override
    public void supprimer(int id) throws DaoException{
        String sql = "DELETE FROM tarifs WHERE id = ?";

        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(sql)){

            stmt.setInt(1,id);
            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Mise à jour du tarif impossible",e);
        }

    }

    @Override
    public Tarif findById(int id) {
        String sql = SQL_SELECT + " WHERE id = ? ";

        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(SQL_SELECT)){

            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                return mapper(rs);
            }
            return null;
        }catch (Exception e){
            throw new DaoException("Erreur findAll",e);
        }

    }

    @Override
    public List<Tarif> findAll() {
        ArrayList<Tarif> tarifs = new ArrayList<>();
        try(Connection c = db.getConnection();
            PreparedStatement stmt = c.prepareStatement(SQL_SELECT)){

            ResultSet rs = stmt.executeQuery();

            while(rs.next()) {
                tarifs.add(mapper(rs));
            }

            return tarifs;

        }catch (Exception e){
            throw new DaoException("Erreur findAll",e);
        }
    }

    private Tarif mapper(ResultSet rs) throws SQLException {
        return new Tarif(rs.getInt("id"),
                        rs.getString("nom"),
                        (float) rs.getDouble("montant"));
    }

}
