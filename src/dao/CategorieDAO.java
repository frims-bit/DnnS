package dao;

import database.DatabaseManager;
import model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des catégories en base de données.
 */
public class CategorieDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Categorie> findAll() {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY libelle";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Categorie(rs.getInt("id"), rs.getString("libelle")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement catégories: " + e.getMessage(), e);
        }
        return list;
    }

    public Categorie findById(int id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Categorie(rs.getInt("id"), rs.getString("libelle"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche catégorie: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean existsByLibelle(String libelle) {
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(libelle) = LOWER(?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, libelle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur vérification catégorie: " + e.getMessage(), e);
        }
        return false;
    }

    public void save(Categorie c) {
        if (existsByLibelle(c.getLibelle()))
            throw new IllegalArgumentException("La catégorie '" + c.getLibelle() + "' existe déjà.");
        String sql = "INSERT INTO categories (libelle) VALUES (?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getLibelle());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur sauvegarde catégorie: " + e.getMessage(), e);
        }
    }

    public void update(Categorie c) {
        String sql = "UPDATE categories SET libelle = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, c.getLibelle());
            ps.setInt(2, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour catégorie: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        // Vérifier s'il y a des produits liés
        String check = "SELECT COUNT(*) FROM produits WHERE categorie_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(check)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    throw new IllegalStateException("Impossible de supprimer : des produits sont rattachés à cette catégorie.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur vérification avant suppression: " + e.getMessage(), e);
        }
        String sql = "DELETE FROM categories WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression catégorie: " + e.getMessage(), e);
        }
    }
}
