package controller;

import dao.CommandeDAO;
import dao.ProduitDAO;
import model.Produit;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Contrôleur MVC — Tableau de bord.
 * Fournit les KPIs agrégés : CA du jour, nb produits, alertes, nb catégories.
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class DashboardController {

    private final ProduitDAO  produitDAO  = new ProduitDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();

    public int getNbProduits() {
        return produitDAO.findAll().size();
    }

    public List<Produit> getProduitsEnAlerte() {
        return produitDAO.findEnAlerte();
    }

    public double getChiffreAffairesJour() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date debut = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date fin = cal.getTime();

        return commandeDAO.chiffreAffairesPeriode(debut, fin);
    }

    public long getNbCategories() {
        return produitDAO.findAll().stream()
            .map(p -> p.getCategorie().getId())
            .distinct()
            .count();
    }
}
