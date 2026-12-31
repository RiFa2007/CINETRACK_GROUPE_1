package com.main.cinetrack.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.model.Role;
import com.main.cinetrack.model.Utilisateur;

public class UtilisateurRepository implements IUtilisateurRepository {

    private final DataBaseConnexion db;

    private static final String SQL_SELECT =
            "SELECT id, user_name, mot_de_passe, role FROM utilisateurs";

    public UtilisateurRepository(DataBaseConnexion db) {
        this.db = db;
    }

    @Override
    public void ajouter(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateurs (user_name, mot_de_passe, role) VALUES (?, ?, ?::user_role)";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, utilisateur.getUserName());
            // Le modele Utilisateur n'expose pas le mot de passe, on insere une valeur vide
            // le temps que la gestion du mot de passe soit faite par le chef.
            stmt.setString(2, "");
            stmt.setObject(3, roleVersDb(utilisateur.getRole()), Types.OTHER);

            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Ajout utilisateur impossible", e);
        }
    }

    @Override
    public void modifier(Utilisateur utilisateur) {
        String sql = "UPDATE utilisateurs SET user_name = ?, role = ?::user_role WHERE id = ?";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, utilisateur.getUserName());
            stmt.setObject(2, roleVersDb(utilisateur.getRole()), Types.OTHER);
            stmt.setInt(3, utilisateur.getId());

            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Modification utilisateur impossible", e);
        }
    }

    @Override
    public void supprimer(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id = ?";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.execute();

        } catch (Exception e) {
            throw new DaoException("Suppression utilisateur impossible", e);
        }
    }

    @Override
    public Utilisateur findById(int id) {
        String sql = SQL_SELECT + " WHERE id = ?";

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapper(rs);
            }
            return null;

        } catch (Exception e) {
            throw new DaoException("Lecture utilisateur impossible", e);
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        List<Utilisateur> utilisateurs = new ArrayList<>();

        try (Connection c = db.getConnection();
             PreparedStatement stmt = c.prepareStatement(SQL_SELECT)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                utilisateurs.add(mapper(rs));
            }
            return utilisateurs;

        } catch (Exception e) {
            throw new DaoException("Lecture des utilisateurs impossible", e);
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getString("user_name"),
                rs.getString("mot_de_passe"),
                rs.getInt("id"),
                roleDepuisDb(rs.getString("role"))
        );
    }

    // L'enum PostgreSQL utilise 'RESPONSABLE', l'enum Java utilise 'GESTIONNAIRE' :
    // on fait la conversion dans les deux sens pour que le code Java reste coherent.
    private String roleVersDb(Role role) {
        if (role == Role.GESTIONNAIRE) {
            return "RESPONSABLE";
        }
        return role.name();
    }

    private Role roleDepuisDb(String roleDb) {
        if ("RESPONSABLE".equalsIgnoreCase(roleDb)) {
            return Role.GESTIONNAIRE;
        }
        return Role.valueOf(roleDb.toUpperCase());
    }
}
