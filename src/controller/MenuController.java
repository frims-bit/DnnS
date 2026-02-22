package controller;

import dao.CategorieDAO;
import dao.ProduitDAO;
import model.Categorie;
import model.Produit;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC — Carte du jour (MenuPanel).
 * Fournit les produits et catégories pour l'affichage de la carte.
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class MenuController {

    private final ProduitDAO   produitDAO   = new ProduitDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    public List<Produit> getAllProduits() {
        return produitDAO.findAll();
    }

    public List<Categorie> getAllCategories() {
        return categorieDAO.findAll();
    }

    public List<Produit> getProduitsByCategorie(int categorieId) {
        return produitDAO.findByCategorie(categorieId);
    }

    /** Filtre en mémoire sur le nom. */
    public List<Produit> rechercher(List<Produit> source, String texte) {
        if (texte == null || texte.trim().isEmpty()) return source;
        String r = texte.toLowerCase().trim();
        return source.stream()
            .filter(p -> p.getNom().toLowerCase().contains(r)
                      || p.getCategorie().getLibelle().toLowerCase().contains(r))
            .collect(Collectors.toList());
    }
}
