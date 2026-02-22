package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Commande {

    public enum EtatCommande { EN_COURS, VALIDEE, ANNULEE }

    private int              id;
    private Date             dateCommande;
    private EtatCommande     etat;
    private double           total;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() {}

    public int           getId()                      { return id; }
    public void          setId(int id)                { this.id = id; }
    public Date          getDateCommande()            { return dateCommande; }
    public void          setDateCommande(Date d)      { this.dateCommande = d; }
    public EtatCommande  getEtat()                    { return etat; }
    public void          setEtat(EtatCommande e)      { this.etat = e; }
    public double        getTotal()                   { return total; }
    public void          setTotal(double t)           { this.total = t; }
    public List<LigneCommande> getLignes()            { return lignes; }
    public void          setLignes(List<LigneCommande> l) { this.lignes = l != null ? l : new ArrayList<>(); }
}
