package dao;

import database.DatabaseManager;
import model.MouvementStock;
import model.Produit;
import model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des mouvements de stock.
 */
public class MouvementStockDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<MouvementStock> findAll() {
        List<MouvementStock> list = new ArrayList<>();
        String sql = "SELECT ms.*, p.nom AS produit_nom, p.prix_vente, p.stock_actuel, p.seuil_alerte, " +
                     "p.categorie_id, c.libelle AS cat_libelle " +
                     "FROM mouvements_stock ms " +
                     "JOIN produits p ON ms.produit_id = p.id " +
                     "JOIN categories c ON p.categorie_id = c.id " +
                     "ORDER BY ms.date_mouvement DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement mouvements: " + e.getMessage(), e);
        }
        return list;
    }

    private MouvementStock map(ResultSet rs) throws SQLException {
        MouvementStock m = new MouvementStock();
        m.setId(rs.getInt("id"));
        Categorie cat = new Categorie(rs.getInt("categorie_id"), rs.getString("cat_libelle"));
        Produit p = new Produit(rs.getInt("produit_id"), rs.getString("produit_nom"), cat,
                                rs.getDouble("prix_vente"), rs.getInt("stock_actuel"), rs.getInt("seuil_alerte"));
        m.setProduit(p);
        m.setType(MouvementStock.TypeMouvement.valueOf(rs.getString("type")));
        m.setQuantite(rs.getInt("quantite"));
        m.setDateMouvement(rs.getTimestamp("date_mouvement"));
        m.setMotif(rs.getString("motif"));
        return m;
    }

    public void save(MouvementStock m) {
        String sql = "INSERT INTO mouvements_stock (produit_id, type, quantite, date_mouvement, motif) VALUES (?,?,?,NOW(),?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getProduit().getId());
            ps.setString(2, m.getType().name());
            ps.setInt(3, m.getQuantite());
            ps.setString(4, m.getMotif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur sauvegarde mouvement: " + e.getMessage(), e);
        }
    }
}
