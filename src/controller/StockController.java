package controller;

import dao.MouvementStockDAO;
import dao.ProduitDAO;
import model.MouvementStock;
import model.Produit;

import java.util.List;

/**
 * Contrôleur MVC — Stock.
 * Centralise la logique métier des mouvements de stock (entrées, sorties, alertes).
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class StockController {

    private final MouvementStockDAO mouvementDAO = new MouvementStockDAO();
    private final ProduitDAO        produitDAO   = new ProduitDAO();

    // ----------------------------------------------------------
    // CONSULTATION
    // ----------------------------------------------------------

    public List<MouvementStock> getHistorique() {
        return mouvementDAO.findAll();
    }

    public List<Produit> getAllProduits() {
        return produitDAO.findAll();
    }

    public List<Produit> getProduitsEnAlerte() {
        return produitDAO.findEnAlerte();
    }

    // ----------------------------------------------------------
    // MOUVEMENTS
    // ----------------------------------------------------------

    /**
     * Enregistre une entrée de stock (réapprovisionnement).
     * Incrémente le stock du produit.
     */
    public void entreeStock(Produit produit, int quantite, String motif) {
        valider(produit, quantite);
        mouvementDAO.save(new MouvementStock(produit, MouvementStock.TypeMouvement.ENTREE, quantite, motif));
        produitDAO.updateStock(produit.getId(), produit.getStockActuel() + quantite);
    }

    /**
     * Enregistre une sortie de stock (perte, correction).
     * Décrémente le stock du produit.
     * @throws IllegalStateException si stock insuffisant
     */
    public void sortieStock(Produit produit, int quantite, String motif) {
        valider(produit, quantite);
        if (quantite > produit.getStockActuel())
            throw new IllegalStateException(
                "Stock insuffisant ! Disponible : " + produit.getStockActuel());
        mouvementDAO.save(new MouvementStock(produit, MouvementStock.TypeMouvement.SORTIE, quantite, motif));
        produitDAO.updateStock(produit.getId(), produit.getStockActuel() - quantite);
    }

    // ----------------------------------------------------------
    // PRIVÉ
    // ----------------------------------------------------------

    private void valider(Produit produit, int quantite) {
        if (produit == null)
            throw new IllegalArgumentException("Sélectionnez un produit.");
        if (quantite <= 0)
            throw new IllegalArgumentException("La quantité doit être > 0.");
    }
}
