package model;

public class Categorie {

    private int    id;
    private String libelle;

    public Categorie() {}

    public Categorie(int id, String libelle) {
        this.id      = id;
        this.libelle = libelle;
    }

    /** Constructeur sans id (nouvelle catégorie). */
    public Categorie(String libelle) {
        this.libelle = libelle;
    }

    public int    getId()              { return id; }
    public void   setId(int id)        { this.id = id; }
    public String getLibelle()         { return libelle; }
    public void   setLibelle(String l) { this.libelle = l; }

    @Override
    public String toString() { return libelle; }
}
