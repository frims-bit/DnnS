package controller;

import dao.UtilisateurDAO;
import model.Utilisateur;

/**
 * Contrôleur MVC — Authentification et session.
 */
public class AuthController {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private static Utilisateur utilisateurConnecte;

    public boolean connecter(String login, String motDePasse) {
        if (login == null || login.trim().isEmpty())
            throw new IllegalArgumentException("L'identifiant est obligatoire.");
        if (motDePasse == null || motDePasse.isEmpty())
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");

        Utilisateur u = utilisateurDAO.authenticate(login.trim(), motDePasse);
        if (u != null) {
            utilisateurConnecte = u;
            return true;
        }
        return false;
    }

    public void deconnecter() { utilisateurConnecte = null; }

    public static Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public static boolean estConnecte() { return utilisateurConnecte != null; }
}
