package model;

/**
 * Modèle Utilisateur.
 *
 * Rôles :
 *  ADMIN              -> accès complet
 *  PROPRIETAIRE       -> lecture : menu, produits, catégories, stats
 *  CAISSIER           -> commandes uniquement
 *  CUISINIER          -> commandes (lecture), produits/menu (CRUD), stock
 *  GESTIONNAIRE_STOCK -> produits (lecture + modif) + stock (entrées/sorties)
 */
public class Utilisateur {

    // ── Enum Rôle ────────────────────────────────────────────────────────────

    public enum Role {
        ADMIN("Administrateur"),
        PROPRIETAIRE("Propriétaire"),
        CAISSIER("Caissier"),
        CUISINIER("Cuisinier"),
        GESTIONNAIRE_STOCK("Gestionnaire Stock");

        private final String libelle;

        Role(String libelle) { this.libelle = libelle; }

        public String getLibelle() { return libelle; }

        /** Correspondance depuis le nom en base (colonne roles.nom). */
        public static Role fromNom(String nom) {
            if (nom == null) return CAISSIER;
            switch (nom.toUpperCase()) {
                case "ADMIN":              return ADMIN;
                case "PROPRIETAIRE":       return PROPRIETAIRE;
                case "CAISSIER":           return CAISSIER;
                case "CUISINIER":          return CUISINIER;
                case "GESTIONNAIRE_STOCK": return GESTIONNAIRE_STOCK;
                default:                   return CAISSIER;
            }
        }
    }

    // ── Champs ───────────────────────────────────────────────────────────────

    private int     id;
    private String  login;
    private String  motDePasse;
    private String  nomComplet;
    private Role    role;
    private int     roleId;
    private boolean actif;

    // ── Constructeurs ────────────────────────────────────────────────────────

    public Utilisateur() {}

    public Utilisateur(int id, String login, String motDePasse,
                       String nomComplet, Role role, int roleId, boolean actif) {
        this.id         = id;
        this.login      = login;
        this.motDePasse = motDePasse;
        this.nomComplet = nomComplet;
        this.role       = role;
        this.roleId     = roleId;
        this.actif      = actif;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public int     getId()          { return id; }
    public void    setId(int id)    { this.id = id; }

    public String  getLogin()               { return login; }
    public void    setLogin(String login)   { this.login = login; }

    public String  getMotDePasse()                  { return motDePasse; }
    public void    setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String  getNomComplet()                  { return nomComplet; }
    public void    setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public Role    getRole()            { return role; }
    public void    setRole(Role role)   { this.role = role; }

    public int     getRoleId()          { return roleId; }
    public void    setRoleId(int id)    { this.roleId = id; }

    public boolean isActif()            { return actif; }
    public void    setActif(boolean actif) { this.actif = actif; }

    // ── Droits / Permissions ─────────────────────────────────────────────────

    /** Vrai uniquement pour ADMIN. */
    public boolean estAdmin() {
        return role == Role.ADMIN;
    }

    /**
     * Peut voir la liste des produits dans la sidebar.
     * Tous sauf CAISSIER.
     */
    public boolean peutVoirProduits() {
        return role == Role.ADMIN
            || role == Role.PROPRIETAIRE
            || role == Role.CUISINIER
            || role == Role.GESTIONNAIRE_STOCK;
    }

    /**
     * Peut créer / modifier / supprimer des produits et catégories.
     * ADMIN, CUISINIER, GESTIONNAIRE_STOCK.
     */
    public boolean peutGererProduits() {
        return role == Role.ADMIN
            || role == Role.CUISINIER
            || role == Role.GESTIONNAIRE_STOCK;
    }

    /**
     * Peut voir l'onglet Stock.
     * ADMIN, CUISINIER, PROPRIETAIRE, GESTIONNAIRE_STOCK.
     */
    public boolean peutVoirStock() {
        return role == Role.ADMIN
            || role == Role.PROPRIETAIRE
            || role == Role.CUISINIER
            || role == Role.GESTIONNAIRE_STOCK;
    }

    /**
     * Peut enregistrer des entrées / sorties de stock.
     * ADMIN, CUISINIER, GESTIONNAIRE_STOCK.
     */
    public boolean peutGererStock() {
        return role == Role.ADMIN
            || role == Role.CUISINIER
            || role == Role.GESTIONNAIRE_STOCK;
    }

    /**
     * Peut voir les commandes.
     * ADMIN, CAISSIER, CUISINIER.
     */
    public boolean peutVoirCommandes() {
        return role == Role.ADMIN
            || role == Role.CAISSIER
            || role == Role.CUISINIER;
    }

    /**
     * Peut créer / modifier / annuler / valider des commandes.
     * ADMIN, CAISSIER.
     */
    public boolean peutGererCommandes() {
        return role == Role.ADMIN
            || role == Role.CAISSIER;
    }

    /**
     * Peut voir les statistiques.
     * ADMIN, PROPRIETAIRE.
     */
    public boolean peutVoirStatistiques() {
        return role == Role.ADMIN
            || role == Role.PROPRIETAIRE;
    }

    /**
     * Peut imprimer un ticket de caisse.
     * ADMIN, CAISSIER.
     */
    public boolean peutImprimerTicket() {
        return role == Role.ADMIN
            || role == Role.CAISSIER;
    }

    /**
     * Peut imprimer le rapport de statistiques.
     * ADMIN, PROPRIETAIRE.
     */
    public boolean peutImprimerStats() {
        return role == Role.ADMIN
            || role == Role.PROPRIETAIRE;
    }

    // ── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return nomComplet != null && !nomComplet.isEmpty() ? nomComplet : login;
    }
}
