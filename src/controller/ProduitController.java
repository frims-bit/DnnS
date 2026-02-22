package controller;

import dao.CategorieDAO;
import dao.ProduitDAO;
import model.Categorie;
import model.Produit;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC — Produits & Catégories.
 * Centralise la logique métier : validation des données, CRUD, recherche.
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class ProduitController {

    private final ProduitDAO   produitDAO   = new ProduitDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    // ----------------------------------------------------------
    // PRODUITS — CONSULTATION
    // ----------------------------------------------------------

    public List<Produit> getAllProduits() {
        return produitDAO.findAll();
    }

    public Produit getProduitById(int id) {
        return produitDAO.findById(id);
    }

    public List<Produit> getProduitsByCategorie(int categorieId) {
        return produitDAO.findByCategorie(categorieId);
    }

    public List<Produit> getProduitsEnAlerte() {
        return produitDAO.findEnAlerte();
    }

    /** Filtre en mémoire sur le nom et le libellé de catégorie. */
    public List<Produit> rechercher(String texte) {
        String r = texte.toLowerCase().trim();
        return produitDAO.findAll().stream()
            .filter(p -> p.getNom().toLowerCase().contains(r)
                      || p.getCategorie().getLibelle().toLowerCase().contains(r))
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------
    // PRODUITS — CRUD
    // ----------------------------------------------------------

    public void creerProduit(String nom, Categorie categorie,
                              double prix, int stock, int seuilAlerte) {
        validerProduit(nom, prix, stock);
        produitDAO.save(new Produit(0, nom, categorie, prix, stock, seuilAlerte));
    }

    public void modifierProduit(Produit produit, String nom, Categorie categorie,
                                 double prix, int stock, int seuilAlerte) {
        validerProduit(nom, prix, stock);
        produit.setNom(nom);
        produit.setCategorie(categorie);
        produit.setPrixVente(prix);
        produit.setStockActuel(stock);
        produit.setSeuilAlerte(seuilAlerte);
        produitDAO.update(produit);
    }

    /** @throws IllegalStateException si le produit est lié à des commandes */
    public void supprimerProduit(int id) {
        produitDAO.delete(id);
    }

    // ----------------------------------------------------------
    // CATÉGORIES — CONSULTATION
    // ----------------------------------------------------------

    public List<Categorie> getAllCategories() {
        return categorieDAO.findAll();
    }

    public Categorie getCategorieById(int id) {
        return categorieDAO.findById(id);
    }

    // ----------------------------------------------------------
    // CATÉGORIES — CRUD
    // ----------------------------------------------------------

    public void creerCategorie(String libelle) {
        if (libelle == null || libelle.trim().isEmpty())
            throw new IllegalArgumentException("Le libellé est obligatoire.");
        categorieDAO.save(new Categorie(libelle.trim()));
    }

    public void modifierCategorie(int id, String libelle) {
        if (libelle == null || libelle.trim().isEmpty())
            throw new IllegalArgumentException("Le libellé est obligatoire.");
        categorieDAO.update(new Categorie(id, libelle.trim()));
    }

    /** @throws IllegalStateException si des produits sont rattachés à cette catégorie */
    public void supprimerCategorie(int id) {
        categorieDAO.delete(id);
    }

    // ----------------------------------------------------------
    // PRIVÉ
    // ----------------------------------------------------------

    private void validerProduit(String nom, double prix, int stock) {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Le nom du produit est obligatoire.");
        if (prix <= 0)
            throw new IllegalArgumentException("Le prix doit être strictement positif.");
        if (stock < 0)
            throw new IllegalArgumentException("Le stock ne peut pas être négatif.");
    }
}
