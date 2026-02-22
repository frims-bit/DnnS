package dao;

import database.DatabaseManager;
import model.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO Utilisateurs.
 * Jointure avec la table 'roles' pour récupérer le nom du rôle.
 * Table : utilisateurs (id, login, mot_de_passe, nom_complet, role_id, actif)
 */
public class UtilisateurDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private static final String SELECT_BASE =
        "SELECT u.*, r.nom AS role_nom FROM utilisateurs u " +
        "JOIN roles r ON u.role_id = r.id ";

    private Utilisateur map(ResultSet rs) throws SQLException {
        return new Utilisateur(
            rs.getInt("id"),
            rs.getString("login"),
            rs.getString("mot_de_passe"),
            rs.getString("nom_complet"),
            Utilisateur.Role.fromNom(rs.getString("role_nom")),
            rs.getInt("role_id"),
            rs.getBoolean("actif")
        );
    }

    /** Authentification — retourne null si identifiants incorrects ou compte inactif. */
    public Utilisateur authenticate(String login, String motDePasse) {
        String sql = SELECT_BASE + "WHERE u.login = ? AND u.mot_de_passe = ? AND u.actif = TRUE";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur authentification : " + e.getMessage(), e);
        }
        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY u.login";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement utilisateurs : " + e.getMessage(), e);
        }
        return list;
    }

    public boolean loginExists(String login) {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE login = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur vérification login : " + e.getMessage(), e);
        }
        return false;
    }

    /** Crée un nouvel utilisateur. role_id correspond à l'id dans la table roles. */
    public void save(Utilisateur u) {
        if (loginExists(u.getLogin()))
            throw new IllegalArgumentException("Le login '" + u.getLogin() + "' existe déjà.");
        String sql = "INSERT INTO utilisateurs (login, mot_de_passe, nom_complet, role_id, actif) VALUES (?,?,?,?,TRUE)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getNomComplet() != null ? u.getNomComplet() : u.getLogin());
            ps.setInt(4, u.getRoleId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur création utilisateur : " + e.getMessage(), e);
        }
    }

    /**
     * Modifie le rôle et optionnellement le mot de passe.
     * Si motDePasse est vide/null, le mot de passe n'est pas modifié.
     */
    public void update(Utilisateur u) {
        boolean changerMdp = u.getMotDePasse() != null && !u.getMotDePasse().trim().isEmpty();
        String sql = changerMdp
            ? "UPDATE utilisateurs SET mot_de_passe=?, nom_complet=?, role_id=? WHERE id=?"
            : "UPDATE utilisateurs SET nom_complet=?, role_id=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            if (changerMdp) {
                ps.setString(1, u.getMotDePasse().trim());
                ps.setString(2, u.getNomComplet());
                ps.setInt(3, u.getRoleId());
                ps.setInt(4, u.getId());
            } else {
                ps.setString(1, u.getNomComplet());
                ps.setInt(2, u.getRoleId());
                ps.setInt(3, u.getId());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur mise à jour utilisateur : " + e.getMessage(), e);
        }
    }

    public void setActif(int id, boolean actif) {
        String sql = "UPDATE utilisateurs SET actif=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur activation/désactivation : " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression : " + e.getMessage(), e);
        }
    }

    /** Retourne la liste des rôles disponibles : int[]{id}, String nom */
    public List<Object[]> findAllRoles() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id, nom, description FROM roles ORDER BY id";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(new Object[]{ rs.getInt("id"), rs.getString("nom"), rs.getString("description") });
        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement rôles : " + e.getMessage(), e);
        }
        return list;
    }
}
