package view.panels;

import controller.CommandeController;
import model.Commande;
import model.LigneCommande;
import model.Produit;
import model.Utilisateur;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Gestion des commandes.
 *
 * DROITS selon rôle :
 *  ADMIN / CAISSIER  -> créer, ajouter produits, valider, annuler, imprimer ticket
 *  CUISINIER         -> voir uniquement (lecture seule)
 *  PROPRIETAIRE      -> n'a pas accès à ce panel (filtré dans MainFrame)
 */
public class CommandePanel extends JPanel {

    private final Utilisateur          utilisateur;
    private final CommandeController   controller = new CommandeController();

    private ModernTable        tableCommandes;
    private DefaultTableModel  modelCommandes;
    private ModernTable        tableLignes;
    private DefaultTableModel  modelLignes;
    private JLabel             lblTotal;
    private Commande           commandeActive;

    public CommandePanel(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("◳  Gestion des Commandes");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(420);
        split.setDividerSize(6);
        split.setOpaque(false);
        split.setBorder(null);
        split.setLeftComponent(buildListeCommandes());
        split.setRightComponent(buildDetailCommande());
        add(split, BorderLayout.CENTER);
    }

    // ───────────────────────── LISTE COMMANDES ─────────────────────────
    private JPanel buildListeCommandes() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsBar.setOpaque(false);

        // Bouton "Nouvelle commande" : ADMIN et CAISSIER seulement
        if (utilisateur.peutGererCommandes()) {
            RoundedButton btnNew = RoundedButton.primary("+ Nouvelle");
            btnNew.addActionListener(e -> {
                try {
                    commandeActive = controller.creerCommande();
                    loadCommandes();
                    displayLignes(commandeActive);
                    JOptionPane.showMessageDialog(this,
                        "Commande #" + commandeActive.getId() + " créée.", "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                }
            });
            actionsBar.add(btnNew);
        }

        RoundedButton btnRefresh = RoundedButton.secondary("↺ Actualiser");
        btnRefresh.addActionListener(e -> loadCommandes());
        actionsBar.add(btnRefresh);
        panel.add(actionsBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Date", "État", "Total (FCFA)"};
        modelCommandes = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableCommandes = new ModernTable(modelCommandes);
        tableCommandes.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableCommandes.getColumnModel().getColumn(1).setPreferredWidth(130);
        tableCommandes.getColumnModel().getColumn(2).setCellRenderer(new ModernTable.BadgeRenderer());
        tableCommandes.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableCommandes.getColumnModel().getColumn(3).setCellRenderer(new ModernTable.PriceRenderer());

        tableCommandes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tableCommandes.getSelectedRow();
                if (row >= 0) {
                    int id = (int) modelCommandes.getValueAt(row, 0);
                    commandeActive = controller.getCommandeById(id);
                    displayLignes(commandeActive);
                }
            }
        });

        JScrollPane sp = new JScrollPane(tableCommandes);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ───────────────────────── DÉTAIL COMMANDE ─────────────────────────
    private JPanel buildDetailCommande() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 8, 0, 0));

        // En-tête total
        CardPanel header = new CardPanel(false);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 14, 10, 14));
        header.setPreferredSize(new Dimension(0, 50));
        JLabel titleLbl = new JLabel("Détail de la commande");
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        header.add(titleLbl, BorderLayout.WEST);
        lblTotal = new JLabel("Total : 0 FCFA");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(AppTheme.PRIMARY);
        header.add(lblTotal, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // Table lignes
        String[] cols = {"ID", "Produit", "Qté", "Prix unit.", "Montant"};
        modelLignes = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLignes = new ModernTable(modelLignes);
        tableLignes.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableLignes.getColumnModel().getColumn(1).setPreferredWidth(160);
        tableLignes.getColumnModel().getColumn(3).setCellRenderer(new ModernTable.PriceRenderer());
        tableLignes.getColumnModel().getColumn(4).setCellRenderer(new ModernTable.PriceRenderer());
        JScrollPane sp = new JScrollPane(tableLignes);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);

        // Barre d'actions
        JPanel ligneActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligneActions.setOpaque(false);

        // Actions réservées à ADMIN et CAISSIER
        if (utilisateur.peutGererCommandes()) {
            RoundedButton btnAddLigne = RoundedButton.primary("+ Ajouter produit");
            btnAddLigne.addActionListener(e -> {
                if (commandeActive == null || commandeActive.getEtat() != Commande.EtatCommande.EN_COURS) {
                    showWarn("Sélectionnez une commande EN_COURS."); return;
                }
                showAddLigneDialog();
            });

            RoundedButton btnDelLigne = RoundedButton.danger("✕ Retirer");
            btnDelLigne.addActionListener(e -> {
                int row = tableLignes.getSelectedRow();
                if (row < 0) { showWarn("Sélectionnez une ligne."); return; }
                int ligneId = (int) modelLignes.getValueAt(row, 0);
                try {
                    controller.retirerLigne(commandeActive, ligneId);
                    commandeActive = controller.recharger(commandeActive);
                    displayLignes(commandeActive);
                    loadCommandes();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });

            RoundedButton btnValidate = RoundedButton.success("✓ Valider");
            btnValidate.addActionListener(e -> {
                if (commandeActive == null) { showWarn("Aucune commande sélectionnée."); return; }
                int ok = JOptionPane.showConfirmDialog(this,
                    "Valider la commande #" + commandeActive.getId() + " ?\nTotal : "
                    + AppTheme.formatPrice(commandeActive.getTotal()),
                    "Confirmation", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    try {
                        controller.validerCommande(commandeActive);
                        commandeActive = controller.recharger(commandeActive);
                        displayLignes(commandeActive);
                        loadCommandes();
                        JOptionPane.showMessageDialog(this, "Commande validée !", "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            RoundedButton btnCancel = RoundedButton.warning("✗ Annuler");
            btnCancel.addActionListener(e -> {
                if (commandeActive == null) { showWarn("Aucune commande sélectionnée."); return; }
                int ok = JOptionPane.showConfirmDialog(this,
                    "Annuler la commande #" + commandeActive.getId() + " ? Les stocks seront remis.",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (ok == JOptionPane.YES_OPTION) {
                    try {
                        controller.annulerCommande(commandeActive);
                        commandeActive = controller.recharger(commandeActive);
                        displayLignes(commandeActive);
                        loadCommandes();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            ligneActions.add(btnAddLigne);
            ligneActions.add(btnDelLigne);
            ligneActions.add(btnValidate);
            ligneActions.add(btnCancel);
        }

        // Bouton impression ticket : ADMIN et CAISSIER
        if (utilisateur.peutImprimerTicket()) {
            RoundedButton btnTicket = RoundedButton.secondary("🖨 Imprimer ticket");
            btnTicket.addActionListener(e -> imprimerTicket());
            ligneActions.add(btnTicket);
        }

        panel.add(ligneActions, BorderLayout.SOUTH);
        return panel;
    }

    // ───────────────────────── IMPRESSION TICKET ─────────────────────────
    private void imprimerTicket() {
        if (commandeActive == null) { showWarn("Sélectionnez une commande."); return; }
        try {
            Commande full = controller.recharger(commandeActive);
            String ticket = controller.genererTicket(full);

            // Aperçu dans une fenêtre Courier New
            JTextArea area = new JTextArea(ticket);
            area.setFont(new Font("Courier New", Font.PLAIN, 12));
            area.setEditable(false);
            area.setBackground(Color.WHITE);
            JScrollPane scrollPane = new JScrollPane(area);
            scrollPane.setPreferredSize(new Dimension(400, 480));

            JPanel preview = new JPanel(new BorderLayout(0, 6));
            preview.add(new JLabel("  Aperçu du ticket — cliquez OK pour imprimer :"),
                BorderLayout.NORTH);
            preview.add(scrollPane, BorderLayout.CENTER);

            int choix = JOptionPane.showConfirmDialog(this, preview,
                "Ticket — Commande #" + full.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (choix == JOptionPane.OK_OPTION) {
                String fichier = controller.imprimerTicket(full);
                if (fichier != null) {
                    JOptionPane.showMessageDialog(this,
                        "Pas d'imprimante détectée.\nTicket sauvegardé :\n" + fichier,
                        "Sauvegardé", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Ticket envoyé à l'imprimante avec succès.",
                        "Impression OK", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur impression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ───────────────────────── DIALOG AJOUT PRODUIT ─────────────────────
    private void showAddLigneDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
            "Ajouter un produit", true);
        dialog.setSize(380, 230);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 10, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 6, 6, 6);

        List<Produit> produits = controller.getProduitsDisponibles();
        JComboBox<Produit> cbProduit = new JComboBox<>(produits.toArray(new Produit[0]));
        JLabel lblDispo = new JLabel();
        lblDispo.setFont(AppTheme.FONT_SMALL);
        lblDispo.setForeground(AppTheme.TEXT_SECONDARY);
        updateDispoLabel(lblDispo, (Produit) cbProduit.getSelectedItem());
        cbProduit.addActionListener(e2 -> updateDispoLabel(lblDispo, (Produit) cbProduit.getSelectedItem()));

        JSpinner spQte = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));

        gc.gridx = 0; gc.gridy = 0; form.add(new JLabel("Produit :"), gc);
        gc.gridx = 1; form.add(cbProduit, gc);
        gc.gridx = 0; gc.gridy = 1; form.add(new JLabel("Disponible :"), gc);
        gc.gridx = 1; form.add(lblDispo, gc);
        gc.gridx = 0; gc.gridy = 2; form.add(new JLabel("Quantité :"), gc);
        gc.gridx = 1; form.add(spQte, gc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        RoundedButton btnOk    = RoundedButton.primary("Ajouter");
        RoundedButton btnAnnul = RoundedButton.secondary("Annuler");
        btnPanel.add(btnAnnul);
        btnPanel.add(btnOk);
        btnAnnul.addActionListener(e -> dialog.dispose());
        btnOk.addActionListener(e -> {
            Produit p = (Produit) cbProduit.getSelectedItem();
            int qte = (int) spQte.getValue();
            try {
                controller.ajouterLigne(commandeActive, p, qte);
                commandeActive = controller.recharger(commandeActive);
                dialog.dispose();
                displayLignes(commandeActive);
                loadCommandes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void updateDispoLabel(JLabel lbl, Produit p) {
        if (p != null)
            lbl.setText(p.getStockActuel() + " unités  |  " + AppTheme.formatPrice(p.getPrixVente()));
    }

    private void displayLignes(Commande c) {
        modelLignes.setRowCount(0);
        if (c == null) { lblTotal.setText("Total : 0 FCFA"); return; }
        for (LigneCommande l : c.getLignes()) {
            modelLignes.addRow(new Object[]{
                l.getId(), l.getProduit().getNom(),
                l.getQuantite(), l.getPrixUnitaire(), l.getMontantLigne()
            });
        }
        lblTotal.setText("Total : " + AppTheme.formatPrice(c.getTotal()));
    }

    private void loadCommandes() {
        modelCommandes.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try {
            for (Commande c : controller.getAllCommandes()) {
                modelCommandes.addRow(new Object[]{
                    c.getId(),
                    c.getDateCommande() != null ? sdf.format(c.getDateCommande()) : "",
                    c.getEtat().name(),
                    c.getTotal()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement : " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Attention", JOptionPane.WARNING_MESSAGE);
    }

    public void refresh() {
        loadCommandes();
        if (commandeActive != null) {
            commandeActive = controller.recharger(commandeActive);
            displayLignes(commandeActive);
        }
    }
}
