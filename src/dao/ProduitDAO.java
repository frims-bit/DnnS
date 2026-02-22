package dao;

import database.DatabaseManager;
import model.Categorie;
import model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des produits en base de données.
 */
public class ProduitDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Produit map(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie(rs.getInt("categorie_id"), rs.getString("cat_libelle"));
        return new Produit(
            rs.getInt("id"),
            rs.getString("nom"),
            cat,
            rs.getDouble("prix_vente"),
            rs.getInt("stock_actuel"),
            rs.getInt("seuil_alerte")
        );
    }

    private static final String SELECT_BASE =
        "SELECT p.*, c.libelle AS cat_libelle FROM produits p " +
        "JOIN categories c ON p.categorie_id = c.id ";

    public List<Produit> findAll() {
        List<Produit> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BASE + "ORDER BY c.libelle, p.nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement produits: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Produit> findByCategorie(int categorieId) {
        List<Produit> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.categorie_id = ? ORDER BY p.nom";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement produits par catégorie: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Produit> findEnAlerte() {
        List<Produit> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.stock_actuel <= p.seuil_alerte ORDER BY p.stock_actuel";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement alertes: " + e.getMessage(), e);
        }
        return list;
    }

    public Produit findById(int id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche produit: " + e.getMessage(), e);
        }
        return null;
    }

    public void save(Produit p) {
        String sql = "INSERT INTO produits (nom, categorie_id, prix_vente, stock_actuel, seuil_alerte) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setInt(2, p.getCategorie().getId());
            ps.setDouble(3, p.getPrixVente());
            ps.setInt(4, p.getStockActuel());
            ps.setInt(5, p.getSeuilAlerte());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur sauvegarde produit: " + e.getMessage(), e);
        }
    }

    public void update(Produit p) {
        String sql = "UPDATE produits SET nom=?, categorie_id=?, prix_vente=?, stock_actuel=?, seuil_alerte=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setInt(2, p.getCategorie().getId());
            ps.setDouble(3, p.getPrixVente());
            ps.setInt(4, p.getStockActuel());
            ps.setInt(5, p.getSeuilAlerte());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour produit: " + e.getMessage(), e);
        }
    }

    public void updateStock(int produitId, int newStock) {
        String sql = "UPDATE produits SET stock_actuel = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, produitId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour stock: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        // Vérifier les dépendances
        String check = "SELECT COUNT(*) FROM lignes_commande WHERE produit_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(check)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    throw new IllegalStateException("Impossible de supprimer : ce produit est lié à des commandes.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur vérification avant suppression: " + e.getMessage(), e);
        }
        String sql = "DELETE FROM produits WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression produit: " + e.getMessage(), e);
        }
    }
}
