package controller;

import dao.CommandeDAO;
import view.components.AppTheme;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Contrôleur MVC — Statistiques.
 * Centralise les requêtes statistiques et la génération / impression du rapport.
 * Les vues n'instancient plus les DAO directement : elles passent par ce contrôleur.
 */
public class StatistiquesController {

    private final CommandeDAO commandeDAO = new CommandeDAO();

    // ----------------------------------------------------------
    // DONNÉES
    // ----------------------------------------------------------

    public double getChiffreAffaires(Date debut, Date fin) {
        valider(debut, fin);
        return commandeDAO.chiffreAffairesPeriode(debut, fin);
    }

    /** Retourne le top N produits : Object[]{ String nom, int qte, double ca } */
    public List<Object[]> getTopProduits(Date debut, Date fin, int limit) {
        valider(debut, fin);
        return commandeDAO.topProduits(debut, fin, limit);
    }

    /** Retourne le CA groupé par jour : Object[]{ String date, double ca } */
    public List<Object[]> getCaParJour(Date debut, Date fin) {
        valider(debut, fin);
        return commandeDAO.caParJour(debut, fin);
    }

    // ----------------------------------------------------------
    // IMPRESSION RAPPORT
    // ----------------------------------------------------------

    /**
     * Génère le texte du rapport statistiques, formaté 32 colonnes.
     */
    public String genererRapport(Date debut, Date fin) {
        valider(debut, fin);

        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat sdfNow  = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        final String SEP1 = "================================";
        final String SEP2 = "--------------------------------";

        double ca          = commandeDAO.chiffreAffairesPeriode(debut, fin);
        List<Object[]> top = commandeDAO.topProduits(debut, fin, 10);
        List<Object[]> parJour = commandeDAO.caParJour(debut, fin);

        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(SEP1).append("\n");
        sb.append(centre("ADANNA'S PLACE", 32)).append("\n");
        sb.append(centre("RAPPORT STATISTIQUES", 32)).append("\n");
        sb.append(SEP2).append("\n");
        sb.append(String.format("  Periode  : %s au %s\n",
            sdfDate.format(debut), sdfDate.format(fin)));
        sb.append(String.format("  Edite le : %s\n", sdfNow.format(new Date())));
        sb.append(SEP1).append("\n\n");

        sb.append(centre("CHIFFRE D'AFFAIRES", 32)).append("\n");
        sb.append(centre(AppTheme.formatPrice(ca), 32)).append("\n\n");

        if (!top.isEmpty()) {
            sb.append(SEP2).append("\n");
            sb.append("  TOP PRODUITS VENDUS\n").append(SEP2).append("\n");
            sb.append(String.format("  %-16s %5s %9s\n", "Produit", "Qte", "CA FCFA"));
            sb.append(SEP2).append("\n");
            int rank = 1;
            for (Object[] r : top) {
                String nom = String.valueOf(r[0]);
                if (nom.length() > 16) nom = nom.substring(0, 15) + ".";
                sb.append(String.format("  %d. %-14s %5s %9.0f\n",
                    rank++, nom, r[1], ((Number) r[2]).doubleValue()));
            }
            sb.append("\n");
        }

        if (!parJour.isEmpty()) {
            sb.append(SEP2).append("\n");
            sb.append("  CA PAR JOUR\n").append(SEP2).append("\n");
            sb.append(String.format("  %-14s %16s\n", "Date", "CA (FCFA)"));
            sb.append(SEP2).append("\n");
            for (Object[] r : parJour) {
                sb.append(String.format("  %-14s %16.0f\n",
                    r[0], ((Number) r[1]).doubleValue()));
            }
            sb.append("\n");
        }

        sb.append(SEP1).append("\n");
        return sb.toString();
    }

    /**
     * Imprime le rapport via l'imprimante système par défaut.
     * Fallback : sauvegarde dans ~/tickets_adanna/
     * @return chemin du fichier si sauvegardé, null si imprimé directement.
     */
    public String imprimerRapport(Date debut, Date fin) throws Exception {
        String contenu = genererRapport(debut, fin);

        try {
            javax.print.PrintService ps =
                javax.print.PrintServiceLookup.lookupDefaultPrintService();
            if (ps != null) {
                byte[] bytes = contenu.getBytes("UTF-8");
                javax.print.Doc doc = new javax.print.SimpleDoc(
                    bytes, javax.print.DocFlavor.BYTE_ARRAY.AUTOSENSE, null);
                ps.createPrintJob().print(doc,
                    new javax.print.attribute.HashPrintRequestAttributeSet());
                return null;
            }
        } catch (Exception ignored) {}

        // Fallback fichier
        File dossier = new File(System.getProperty("user.home")
            + File.separator + "tickets_adanna");
        dossier.mkdirs();
        String nom = "rapport_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";
        File f = new File(dossier, nom);
        try (FileWriter fw = new FileWriter(f, java.nio.charset.StandardCharsets.UTF_8)) {
            fw.write(contenu);
        }
        return f.getAbsolutePath();
    }

    // ----------------------------------------------------------
    // PRIVÉ
    // ----------------------------------------------------------

    private void valider(Date debut, Date fin) {
        if (debut == null || fin == null)
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        if (debut.after(fin))
            throw new IllegalArgumentException("La date de début doit être avant la date de fin.");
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
