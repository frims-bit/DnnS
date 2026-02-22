package dao;

import database.DatabaseManager;
import model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DAO pour la gestion des commandes et lignes de commande.
 */
public class CommandeDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Commande> findAll() {
        List<Commande> list = new ArrayList<>();
        String sql = "SELECT * FROM commandes ORDER BY date_commande DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Commande c = mapCommande(rs);
                list.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement commandes: " + e.getMessage(), e);
        }
        return list;
    }

    public Commande findById(int id) {
        String sql = "SELECT * FROM commandes WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Commande c = mapCommande(rs);
                    c.setLignes(findLignesByCommandeId(id));
                    return c;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche commande: " + e.getMessage(), e);
        }
        return null;
    }

    private Commande mapCommande(ResultSet rs) throws SQLException {
        Commande c = new Commande();
        c.setId(rs.getInt("id"));
        c.setDateCommande(rs.getTimestamp("date_commande"));
        c.setEtat(Commande.EtatCommande.valueOf(rs.getString("etat")));
        c.setTotal(rs.getDouble("total"));
        return c;
    }

    public List<LigneCommande> findLignesByCommandeId(int commandeId) {
        List<LigneCommande> list = new ArrayList<>();
        String sql = "SELECT lc.*, p.nom AS produit_nom, p.prix_vente, p.stock_actuel, p.seuil_alerte, " +
                     "p.categorie_id, c.libelle AS cat_libelle " +
                     "FROM lignes_commande lc " +
                     "JOIN produits p ON lc.produit_id = p.id " +
                     "JOIN categories c ON p.categorie_id = c.id " +
                     "WHERE lc.commande_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneCommande l = new LigneCommande();
                    l.setId(rs.getInt("id"));
                    Categorie cat = new Categorie(rs.getInt("categorie_id"), rs.getString("cat_libelle"));
                    Produit p = new Produit(rs.getInt("produit_id"), rs.getString("produit_nom"), cat,
                                           rs.getDouble("prix_vente"), rs.getInt("stock_actuel"), rs.getInt("seuil_alerte"));
                    l.setProduit(p);
                    l.setQuantite(rs.getInt("quantite"));
                    l.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                    l.setMontantLigne(rs.getDouble("montant_ligne"));
                    list.add(l);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement lignes commande: " + e.getMessage(), e);
        }
        return list;
    }

    public Commande createCommande() {
        String sql = "INSERT INTO commandes (date_commande, etat, total) VALUES (NOW(), 'EN_COURS', 0)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Commande c = new Commande();
                    c.setId(rs.getInt(1));
                    return c;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur création commande: " + e.getMessage(), e);
        }
        return null;
    }

    public void addLigne(int commandeId, LigneCommande ligne) {
        String sql = "INSERT INTO lignes_commande (commande_id, produit_id, quantite, prix_unitaire, montant_ligne) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, commandeId);
            ps.setInt(2, ligne.getProduit().getId());
            ps.setInt(3, ligne.getQuantite());
            ps.setDouble(4, ligne.getPrixUnitaire());
            ps.setDouble(5, ligne.getMontantLigne());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) ligne.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur ajout ligne commande: " + e.getMessage(), e);
        }
    }

    public void deleteLigne(int ligneId) {
        String sql = "DELETE FROM lignes_commande WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, ligneId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression ligne: " + e.getMessage(), e);
        }
    }

    public void updateLigneQuantite(int ligneId, int qte, double montant) {
        String sql = "UPDATE lignes_commande SET quantite=?, montant_ligne=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, qte);
            ps.setDouble(2, montant);
            ps.setInt(3, ligneId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour ligne: " + e.getMessage(), e);
        }
    }

    public void updateEtatAndTotal(int commandeId, Commande.EtatCommande etat, double total) {
        String sql = "UPDATE commandes SET etat=?, total=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, etat.name());
            ps.setDouble(2, total);
            ps.setInt(3, commandeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour commande: " + e.getMessage(), e);
        }
    }

    // ---- Statistiques ----

    public double chiffreAffairesPeriode(Date debut, Date fin) {
        String sql = "SELECT COALESCE(SUM(total),0) FROM commandes WHERE etat='VALIDEE' AND date_commande BETWEEN ? AND ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(debut.getTime()));
            ps.setTimestamp(2, new Timestamp(fin.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur statistiques CA: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<Object[]> topProduits(Date debut, Date fin, int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.nom, SUM(lc.quantite) AS total_vendu, SUM(lc.montant_ligne) AS ca " +
                     "FROM lignes_commande lc " +
                     "JOIN commandes co ON lc.commande_id = co.id " +
                     "JOIN produits p ON lc.produit_id = p.id " +
                     "WHERE co.etat='VALIDEE' AND co.date_commande BETWEEN ? AND ? " +
                     "GROUP BY p.id, p.nom ORDER BY total_vendu DESC LIMIT ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(debut.getTime()));
            ps.setTimestamp(2, new Timestamp(fin.getTime()));
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString("nom"), rs.getInt("total_vendu"), rs.getDouble("ca")});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur top produits: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Object[]> caParJour(Date debut, Date fin) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT DATE(date_commande) AS jour, SUM(total) AS ca " +
                     "FROM commandes WHERE etat='VALIDEE' AND date_commande BETWEEN ? AND ? " +
                     "GROUP BY DATE(date_commande) ORDER BY jour";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(debut.getTime()));
            ps.setTimestamp(2, new Timestamp(fin.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString("jour"), rs.getDouble("ca")});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur CA par jour: " + e.getMessage(), e);
        }
        return list;
    }
}
