package model;

public class Produit {

    private int       id;
    private String    nom;
    private Categorie categorie;
    private double    prixVente;
    private int       stockActuel;
    private int       seuilAlerte;

    public Produit() {}

    public Produit(int id, String nom, Categorie categorie,
                   double prixVente, int stockActuel, int seuilAlerte) {
        this.id          = id;
        this.nom         = nom;
        this.categorie   = categorie;
        this.prixVente   = prixVente;
        this.stockActuel = stockActuel;
        this.seuilAlerte = seuilAlerte;
    }

    public int       getId()                    { return id; }
    public void      setId(int id)              { this.id = id; }
    public String    getNom()                   { return nom; }
    public void      setNom(String nom)         { this.nom = nom; }
    public Categorie getCategorie()             { return categorie; }
    public void      setCategorie(Categorie c)  { this.categorie = c; }
    public double    getPrixVente()             { return prixVente; }
    public void      setPrixVente(double p)     { this.prixVente = p; }
    public int       getStockActuel()           { return stockActuel; }
    public void      setStockActuel(int s)      { this.stockActuel = s; }
    public int       getSeuilAlerte()           { return seuilAlerte; }
    public void      setSeuilAlerte(int s)      { this.seuilAlerte = s; }

    /** Vrai si le stock est en dessous ou égal au seuil d'alerte. */
    public boolean isEnAlerte() {
        return stockActuel <= seuilAlerte;
    }

    @Override
    public String toString() { return nom; }
}
