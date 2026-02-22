package controller;

import dao.CommandeDAO;
import dao.ProduitDAO;
import model.Commande;
import model.LigneCommande;
import model.Produit;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC — Commandes.
 * Centralise toute la logique métier liée aux commandes :
 * création, ajout/retrait de lignes, validation, annulation, impression ticket.
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class CommandeController {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ProduitDAO  produitDAO  = new ProduitDAO();

    // ----------------------------------------------------------
    // CONSULTATION
    // ----------------------------------------------------------

    public List<Commande> getAllCommandes() {
        return commandeDAO.findAll();
    }

    public Commande getCommandeById(int id) {
        return commandeDAO.findById(id);
    }

    // ----------------------------------------------------------
    // CRÉATION
    // ----------------------------------------------------------

    public Commande creerCommande() {
        return commandeDAO.createCommande();
    }

    // ----------------------------------------------------------
    // LIGNES DE COMMANDE
    // ----------------------------------------------------------

    /**
     * Ajoute un produit à une commande EN_COURS.
     * Décrémente le stock, persiste la ligne, met à jour le total.
     */
    public void ajouterLigne(Commande commande, Produit produit, int quantite) {
        if (commande == null || commande.getEtat() != Commande.EtatCommande.EN_COURS)
            throw new IllegalStateException("La commande doit être EN_COURS.");
        if (produit == null)
            throw new IllegalArgumentException("Sélectionnez un produit.");
        if (quantite <= 0)
            throw new IllegalArgumentException("La quantité doit être > 0.");
        if (quantite > produit.getStockActuel())
            throw new IllegalStateException("Stock insuffisant ! Disponible : " + produit.getStockActuel());

        LigneCommande ligne = new LigneCommande(produit, quantite);
        commandeDAO.addLigne(commande.getId(), ligne);
        produitDAO.updateStock(produit.getId(), produit.getStockActuel() - quantite);
        recalculerTotal(commande.getId());
    }

    /**
     * Retire une ligne, remet le stock, recalcule le total.
     */
    public void retirerLigne(Commande commande, int ligneId) {
        if (commande == null || commande.getEtat() != Commande.EtatCommande.EN_COURS)
            throw new IllegalStateException("La commande doit être EN_COURS.");

        LigneCommande ligne = commande.getLignes().stream()
            .filter(l -> l.getId() == ligneId).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Ligne introuvable."));

        Produit p = produitDAO.findById(ligne.getProduit().getId());
        if (p != null) produitDAO.updateStock(p.getId(), p.getStockActuel() + ligne.getQuantite());

        commandeDAO.deleteLigne(ligneId);
        recalculerTotal(commande.getId());
    }

    // ----------------------------------------------------------
    // VALIDATION / ANNULATION
    // ----------------------------------------------------------

    public void validerCommande(Commande commande) {
        if (commande == null)
            throw new IllegalArgumentException("Commande introuvable.");
        if (commande.getEtat() != Commande.EtatCommande.EN_COURS)
            throw new IllegalStateException("La commande n'est pas EN_COURS.");
        if (commande.getLignes() == null || commande.getLignes().isEmpty())
            throw new IllegalStateException("Ajoutez au moins un produit avant de valider.");

        commandeDAO.updateEtatAndTotal(commande.getId(),
            Commande.EtatCommande.VALIDEE, commande.getTotal());
    }

    public void annulerCommande(Commande commande) {
        if (commande == null)
            throw new IllegalArgumentException("Commande introuvable.");
        if (commande.getEtat() != Commande.EtatCommande.EN_COURS)
            throw new IllegalStateException("Seules les commandes EN_COURS peuvent être annulées.");

        // Restituer les stocks
        for (LigneCommande l : commande.getLignes()) {
            Produit p = produitDAO.findById(l.getProduit().getId());
            if (p != null) produitDAO.updateStock(p.getId(), p.getStockActuel() + l.getQuantite());
        }
        commandeDAO.updateEtatAndTotal(commande.getId(),
            Commande.EtatCommande.ANNULEE, commande.getTotal());
    }

    // ----------------------------------------------------------
    // UTILITAIRES VUE
    // ----------------------------------------------------------

    /** Recharge une commande fraîche depuis la base (avec ses lignes). */
    public Commande recharger(Commande commande) {
        if (commande == null) return null;
        return commandeDAO.findById(commande.getId());
    }

    /** Liste des produits ayant du stock disponible (pour le dialog d'ajout). */
    public List<Produit> getProduitsDisponibles() {
        return produitDAO.findAll().stream()
            .filter(p -> p.getStockActuel() > 0)
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------
    // IMPRESSION TICKET
    // ----------------------------------------------------------

    /**
     * Génère le texte du ticket de caisse, formaté 32 colonnes.
     */
    public String genererTicket(Commande commande) {
        if (commande == null) throw new IllegalArgumentException("Commande introuvable.");

        // S'assurer que les lignes sont chargées
        if (commande.getLignes() == null || commande.getLignes().isEmpty()) {
            commande = commandeDAO.findById(commande.getId());
        }

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        final String SEP1 = "================================";
        final String SEP2 = "--------------------------------";

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append(SEP1).append("\n");
        sb.append(centre("ADANNA'S PLACE", 32)).append("\n");
        sb.append(centre("Restaurant & Bar", 32)).append("\n");
        sb.append(centre("Lome, Togo", 32)).append("\n");
        sb.append(SEP2).append("\n");
        sb.append(String.format("  Ticket N : %05d\n", commande.getId()));
        sb.append(String.format("  Date     : %s\n",
            commande.getDateCommande() != null ? sdf.format(commande.getDateCommande()) : "-"));
        sb.append(String.format("  Etat     : %s\n", commande.getEtat().name()));
        sb.append(SEP2).append("\n");
        sb.append(String.format("  %-18s %4s %8s\n", "ARTICLE", "QTE", "MONTANT"));
        sb.append(SEP2).append("\n");

        for (LigneCommande l : commande.getLignes()) {
            String nom = l.getProduit().getNom();
            if (nom.length() > 18) nom = nom.substring(0, 17) + ".";
            sb.append(String.format("  %-18s %4d %8.0f\n",
                nom, l.getQuantite(), l.getMontantLigne()));
            sb.append(String.format("    @ %.0f FCFA l'unite\n", l.getPrixUnitaire()));
        }

        sb.append(SEP1).append("\n");
        sb.append(String.format("  %-22s %8.0f\n", "TOTAL (FCFA)", commande.getTotal()));
        sb.append(SEP1).append("\n");
        sb.append(centre("Merci de votre visite !", 32)).append("\n");
        sb.append(centre("A bientot chez Adanna's Place", 32)).append("\n");
        sb.append(SEP1).append("\n\n");

        return sb.toString();
    }

    /**
     * Envoie le ticket à l'imprimante par défaut.
     * Si aucune imprimante n'est disponible, sauvegarde dans ~/tickets_adanna/
     * @return chemin du fichier si sauvegardé, null si imprimé directement.
     */
    public String imprimerTicket(Commande commande) throws Exception {
        String contenu = genererTicket(commande);

        // Tentative d'impression système
        try {
            javax.print.PrintService ps =
                javax.print.PrintServiceLookup.lookupDefaultPrintService();
            if (ps != null) {
                byte[] bytes = contenu.getBytes("UTF-8");
                javax.print.Doc doc = new javax.print.SimpleDoc(
                    bytes, javax.print.DocFlavor.BYTE_ARRAY.AUTOSENSE, null);
                ps.createPrintJob().print(doc,
                    new javax.print.attribute.HashPrintRequestAttributeSet());
                return null; // succès — pas de fichier
            }
        } catch (Exception ignored) {}

        // Fallback : fichier texte
        java.io.File dossier = new java.io.File(
            System.getProperty("user.home") + java.io.File.separator + "tickets_adanna");
        dossier.mkdirs();
        java.io.File f = new java.io.File(dossier,
            String.format("ticket_%05d_%d.txt", commande.getId(), System.currentTimeMillis()));
        try (java.io.FileWriter fw = new java.io.FileWriter(f, java.nio.charset.StandardCharsets.UTF_8)) {
            fw.write(contenu);
        }
        return f.getAbsolutePath();
    }

    // ----------------------------------------------------------
    // STATISTIQUES (délégation, utilisées par StatistiquesController)
    // ----------------------------------------------------------

    public double chiffreAffairesPeriode(Date debut, Date fin) {
        return commandeDAO.chiffreAffairesPeriode(debut, fin);
    }

    public List<Object[]> topProduits(Date debut, Date fin, int limit) {
        return commandeDAO.topProduits(debut, fin, limit);
    }

    public List<Object[]> caParJour(Date debut, Date fin) {
        return commandeDAO.caParJour(debut, fin);
    }

    // ----------------------------------------------------------
    // PRIVÉ
    // ----------------------------------------------------------

    private void recalculerTotal(int commandeId) {
        Commande c = commandeDAO.findById(commandeId);
        double total = c.getLignes().stream()
            .mapToDouble(LigneCommande::getMontantLigne).sum();
        commandeDAO.updateEtatAndTotal(commandeId, Commande.EtatCommande.EN_COURS, total);
    }

    private String centre(String texte, int largeur) {
        if (texte.length() >= largeur) return texte;
        int pad = (largeur - texte.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) sb.append(' ');
        sb.append(texte);
        return sb.toString();
    }
}
