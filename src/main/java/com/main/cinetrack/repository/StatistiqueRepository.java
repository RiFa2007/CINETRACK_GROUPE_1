package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;

public class StatistiqueRepository implements IStatistiqueRepository {

    private final DataBaseConnexion db;

    public StatistiqueRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public int compterBilletsVendus() {
        String sql = "SELECT COUNT(*) AS nb FROM billets";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nb");
            }
            return 0;

        } catch (Exception e) {
            throw new DaoException("Comptage des billets impossible", e);
        }
    }

    @Override
    public double chiffreAffairesTotal() {
        String sql = "SELECT COALESCE(SUM(t.montant * COALESCE(b.nb_client_admis, 1)), 0) AS total " +
                     "FROM billets b " +
                     "JOIN tarifs t ON t.id = b.idtarif";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0.0;

        } catch (Exception e) {
            throw new DaoException("Calcul du chiffre d'affaires impossible", e);
        }
    }

    @Override
    public int compterSeances() {
        String sql = "SELECT COUNT(*) AS nb FROM seances WHERE COALESCE(idDeleted, FALSE) = FALSE";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nb");
            }
            return 0;

        } catch (Exception e) {
            throw new DaoException("Comptage des seances impossible", e);
        }
    }

    @Override
    public int compterFilms() {
        String sql = "SELECT COUNT(*) AS nb FROM films";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nb");
            }
            return 0;

        } catch (Exception e) {
            throw new DaoException("Comptage des films impossible", e);
        }
    }
}
