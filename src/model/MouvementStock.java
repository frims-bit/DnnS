package model;

import java.util.Date;

public class MouvementStock {

    public enum TypeMouvement { ENTREE, SORTIE }

    private int           id;
    private Produit       produit;
    private TypeMouvement type;
    private int           quantite;
    private Date          dateMouvement;
    private String        motif;

    public MouvementStock() {}

    public MouvementStock(Produit produit, TypeMouvement type, int quantite, String motif) {
        this.produit  = produit;
        this.type     = type;
        this.quantite = quantite;
        this.motif    = motif;
    }

    public int           getId()                         { return id; }
    public void          setId(int id)                   { this.id = id; }
    public Produit       getProduit()                    { return produit; }
    public void          setProduit(Produit p)           { this.produit = p; }
    public TypeMouvement getType()                       { return type; }
    public void          setType(TypeMouvement t)        { this.type = t; }
    public int           getQuantite()                   { return quantite; }
    public void          setQuantite(int q)              { this.quantite = q; }
    public Date          getDateMouvement()              { return dateMouvement; }
    public void          setDateMouvement(Date d)        { this.dateMouvement = d; }
    public String        getMotif()                      { return motif; }
    public void          setMotif(String m)              { this.motif = m; }
}
