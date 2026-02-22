package model;

public class LigneCommande {

    private int     id;
    private Produit produit;
    private int     quantite;
    private double  prixUnitaire;
    private double  montantLigne;

    public LigneCommande() {}

    /** Constructeur utilisé lors de l'ajout depuis l'interface. */
    public LigneCommande(Produit produit, int quantite) {
        this.produit      = produit;
        this.quantite     = quantite;
        this.prixUnitaire = produit.getPrixVente();
        this.montantLigne = prixUnitaire * quantite;
    }

    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }
    public Produit getProduit()                { return produit; }
    public void   setProduit(Produit p)        { this.produit = p; }
    public int    getQuantite()                { return quantite; }
    public void   setQuantite(int q)           { this.quantite = q; }
    public double getPrixUnitaire()            { return prixUnitaire; }
    public void   setPrixUnitaire(double p)    { this.prixUnitaire = p; }
    public double getMontantLigne()            { return montantLigne; }
    public void   setMontantLigne(double m)    { this.montantLigne = m; }
}
