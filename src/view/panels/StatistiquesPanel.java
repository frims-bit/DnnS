package view.panels;

import controller.StatistiquesController;
import model.Utilisateur;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Statistiques : CA sur période, top produits, CA par jour.
 * Accessible uniquement à ADMIN et PROPRIETAIRE.
 * Le bouton "Imprimer rapport" est disponible pour les deux.
 */
public class StatistiquesPanel extends JPanel {

    private final Utilisateur             utilisateur;
    private final StatistiquesController  controller = new StatistiquesController();

    private JSpinner          dateDebut;
    private JSpinner          dateFin;
    private JLabel            lblCaTotal;
    private DefaultTableModel modelTopProduits;
    private DefaultTableModel modelCaJour;

    public StatistiquesPanel(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("◈  Statistiques");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        // Filtre période
        CardPanel filterCard = new CardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterCard.setPreferredSize(new Dimension(0, 58));

        JLabel lblDe = new JLabel("Du :");
        lblDe.setFont(AppTheme.FONT_BODY);
        dateDebut = new JSpinner(new SpinnerDateModel());
        dateDebut.setEditor(new JSpinner.DateEditor(dateDebut, "dd/MM/yyyy"));
        dateDebut.setPreferredSize(new Dimension(120, 30));

        JLabel lblA = new JLabel("  Au :");
        lblA.setFont(AppTheme.FONT_BODY);
        dateFin = new JSpinner(new SpinnerDateModel());
        dateFin.setEditor(new JSpinner.DateEditor(dateFin, "dd/MM/yyyy"));
        dateFin.setPreferredSize(new Dimension(120, 30));

        // Défaut : 30 derniers jours
        Calendar cal = Calendar.getInstance();
        dateFin.setValue(cal.getTime());
        cal.add(Calendar.DAY_OF_MONTH, -30);
        dateDebut.setValue(cal.getTime());

        RoundedButton btnRechercher = RoundedButton.primary("Rechercher");
        btnRechercher.addActionListener(e -> loadStats());

        filterCard.add(lblDe);
        filterCard.add(dateDebut);
        filterCard.add(lblA);
        filterCard.add(dateFin);
        filterCard.add(btnRechercher);

        // Bouton impression : ADMIN et PROPRIETAIRE
        if (utilisateur.peutImprimerStats()) {
            RoundedButton btnImprimer = RoundedButton.secondary("🖨 Imprimer rapport");
            btnImprimer.addActionListener(e -> imprimerRapport());
            filterCard.add(btnImprimer);
        }

        add(filterCard, BorderLayout.BEFORE_FIRST_LINE);

        // KPI CA
        lblCaTotal = new JLabel("0 FCFA");
        lblCaTotal.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblCaTotal.setForeground(AppTheme.SUCCESS);

        CardPanel caCard = new CardPanel();
        caCard.setLayout(new BorderLayout());
        caCard.setBorder(new EmptyBorder(14, 20, 14, 20));
        caCard.setPreferredSize(new Dimension(0, 90));

        JLabel caTitleLbl = new JLabel("Chiffre d'affaires sur la période");
        caTitleLbl.setFont(AppTheme.FONT_SUBTITLE);
        caTitleLbl.setForeground(AppTheme.TEXT_SECONDARY);
        caCard.add(caTitleLbl, BorderLayout.NORTH);
        caCard.add(lblCaTotal, BorderLayout.CENTER);

        JPanel centerContent = new JPanel(new BorderLayout(0, 12));
        centerContent.setOpaque(false);
        centerContent.add(caCard, BorderLayout.NORTH);

        JPanel bottomArea = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomArea.setOpaque(false);
        bottomArea.add(buildTopProduitsPanel());
        bottomArea.add(buildCaParJourPanel());
        centerContent.add(bottomArea, BorderLayout.CENTER);

        add(centerContent, BorderLayout.CENTER);
    }

    private JPanel buildTopProduitsPanel() {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, 8));
        JLabel titleLbl = new JLabel("Top 10 produits vendus");
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        titleLbl.setBorder(new EmptyBorder(14, 16, 6, 16));
        card.add(titleLbl, BorderLayout.NORTH);

        String[] cols = {"#", "Produit", "Qté vendue", "CA (FCFA)"};
        modelTopProduits = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ModernTable table = new ModernTable(modelTopProduits);
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setCellRenderer(new ModernTable.PriceRenderer());
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCaParJourPanel() {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, 8));
        JLabel titleLbl = new JLabel("CA par jour");
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        titleLbl.setBorder(new EmptyBorder(14, 16, 6, 16));
        card.add(titleLbl, BorderLayout.NORTH);

        String[] cols = {"Date", "CA (FCFA)"};
        modelCaJour = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ModernTable table = new ModernTable(modelCaJour);
        table.getColumnModel().getColumn(1).setCellRenderer(new ModernTable.PriceRenderer());
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ─────────────────────── CHARGEMENT STATS ───────────────────────
    private void loadStats() {
        Date debut, fin;
        try {
            debut = (Date) ((SpinnerDateModel) dateDebut.getModel()).getValue();
            fin   = (Date) ((SpinnerDateModel) dateFin.getModel()).getValue();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dates invalides.", "Erreur",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Aligner début à 00:00:00 et fin à 23:59:59
        Calendar cal = Calendar.getInstance();
        cal.setTime(debut);
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);      cal.set(Calendar.MILLISECOND, 0);
        debut = cal.getTime();
        cal.setTime(fin);
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);      cal.set(Calendar.MILLISECOND, 999);
        fin = cal.getTime();

        try {
            double ca = controller.getChiffreAffaires(debut, fin);
            lblCaTotal.setText(AppTheme.formatPrice(ca));

            modelTopProduits.setRowCount(0);
            List<Object[]> top = controller.getTopProduits(debut, fin, 10);
            int rank = 1;
            for (Object[] row : top)
                modelTopProduits.addRow(new Object[]{rank++, row[0], row[1], row[2]});
            if (top.isEmpty())
                JOptionPane.showMessageDialog(this,
                    "Aucune commande validée sur cette période.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);

            modelCaJour.setRowCount(0);
            for (Object[] row : controller.getCaParJour(debut, fin))
                modelCaJour.addRow(new Object[]{row[0], row[1]});

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erreur chargement statistiques :\n" + e.getMessage(),
                "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─────────────────────── IMPRESSION RAPPORT ───────────────────────
    private void imprimerRapport() {
        Date debut, fin;
        try {
            debut = (Date) ((SpinnerDateModel) dateDebut.getModel()).getValue();
            fin   = (Date) ((SpinnerDateModel) dateFin.getModel()).getValue();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dates invalides.", "Erreur",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Aligner
        Calendar cal = Calendar.getInstance();
        cal.setTime(debut);
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);      cal.set(Calendar.MILLISECOND, 0);
        debut = cal.getTime();
        cal.setTime(fin);
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);      cal.set(Calendar.MILLISECOND, 999);
        fin = cal.getTime();

        try {
            String rapport = controller.genererRapport(debut, fin);

            // Aperçu
            JTextArea area = new JTextArea(rapport);
            area.setFont(new Font("Courier New", Font.PLAIN, 12));
            area.setEditable(false);
            area.setBackground(Color.WHITE);
            JScrollPane scrollPane = new JScrollPane(area);
            scrollPane.setPreferredSize(new Dimension(420, 500));

            JPanel preview = new JPanel(new BorderLayout(0, 6));
            preview.add(new JLabel("  Aperçu du rapport — cliquez OK pour imprimer :"),
                BorderLayout.NORTH);
            preview.add(scrollPane, BorderLayout.CENTER);

            int choix = JOptionPane.showConfirmDialog(this, preview,
                "Rapport Statistiques", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

            if (choix == JOptionPane.OK_OPTION) {
                String fichier = controller.imprimerRapport(debut, fin);
                if (fichier != null) {
                    JOptionPane.showMessageDialog(this,
                        "Pas d'imprimante détectée.\nRapport sauvegardé :\n" + fichier,
                        "Sauvegardé", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Rapport envoyé à l'imprimante avec succès.",
                        "Impression OK", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur impression : " + ex.getMessage(), "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() { loadStats(); }
}
