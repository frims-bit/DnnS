package view.panels;

import controller.ProduitController;
import model.Categorie;
import model.Produit;
import model.Utilisateur;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Gestion des produits et catégories.
 *
 * DROITS :
 *  ADMIN / CUISINIER  -> lecture + écriture (CRUD complet)
 *  PROPRIETAIRE       -> lecture seule (pas de boutons Ajouter/Modifier/Supprimer)
 *  CAISSIER           -> n'a pas accès à ce panel
 */
public class ProduitsPanel extends JPanel {

    private final Utilisateur       utilisateur;
    private final ProduitController controller = new ProduitController();

    private ModernTable       tableProduits;
    private DefaultTableModel modelProduits;
    private ModernTable       tableCats;
    private DefaultTableModel modelCats;
    private JTextField        searchProduit;

    public ProduitsPanel(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("◉  Gestion des Produits");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BUTTON);
        tabs.setBackground(AppTheme.CONTENT_BG);
        tabs.addTab("  Produits  ", buildProduitsTab());
        tabs.addTab("  Catégories  ", buildCatsTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ═══════════════════════ ONGLET PRODUITS ═══════════════════════

    private JPanel buildProduitsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel actionsBar = new JPanel(new BorderLayout(10, 0));
        actionsBar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        RoundedButton btnRefresh = RoundedButton.secondary("↺ Actualiser");
        btnRefresh.addActionListener(e -> loadProduits());
        leftActions.add(btnRefresh);

        // Boutons CRUD : uniquement si l'utilisateur peut modifier
        if (utilisateur.peutGererProduits()) {
            RoundedButton btnAdd  = RoundedButton.primary("+ Ajouter");
            RoundedButton btnEdit = RoundedButton.warning("✎ Modifier");
            RoundedButton btnDel  = RoundedButton.danger("✕ Supprimer");

            btnAdd.addActionListener(e -> { showProduitDialog(null); loadProduits(); });
            btnEdit.addActionListener(e -> {
                int row = tableProduits.getSelectedRow();
                if (row < 0) { showWarn("Sélectionnez un produit."); return; }
                int id = (int) modelProduits.getValueAt(row, 0);
                Produit p = controller.getProduitById(id);
                if (p != null) { showProduitDialog(p); loadProduits(); }
            });
            btnDel.addActionListener(e -> {
                int row = tableProduits.getSelectedRow();
                if (row < 0) { showWarn("Sélectionnez un produit."); return; }
                int id = (int) modelProduits.getValueAt(row, 0);
                String nom = (String) modelProduits.getValueAt(row, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Supprimer le produit \"" + nom + "\" ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    try { controller.supprimerProduit(id); loadProduits(); }
                    catch (Exception ex) { showError(ex.getMessage()); }
                }
            });

            leftActions.add(btnAdd);
            leftActions.add(btnEdit);
            leftActions.add(btnDel);
        }

        searchProduit = new JTextField(18);
        searchProduit.setFont(AppTheme.FONT_BODY);
        searchProduit.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        searchProduit.setPreferredSize(new Dimension(200, 34));
        searchProduit.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) {
                filterProduits(searchProduit.getText());
            }
        });

        actionsBar.add(leftActions, BorderLayout.WEST);
        actionsBar.add(searchProduit, BorderLayout.EAST);
        panel.add(actionsBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Nom", "Catégorie", "Prix (FCFA)", "Stock", "Seuil alerte"};
        modelProduits = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableProduits = new ModernTable(modelProduits);
        tableProduits.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableProduits.getColumnModel().getColumn(1).setPreferredWidth(200);
        tableProduits.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableProduits.getColumnModel().getColumn(3).setCellRenderer(new ModernTable.PriceRenderer());
        tableProduits.getColumnModel().getColumn(4).setCellRenderer(new ModernTable.StockRenderer(5));
        tableProduits.getColumnModel().getColumn(4).setPreferredWidth(80);
        tableProduits.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane sp = new JScrollPane(tableProduits);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private void showProduitDialog(Produit existing) {
        boolean isNew = (existing == null);
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
            isNew ? "Ajouter un produit" : "Modifier le produit", true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 10, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 5, 5, 5);

        List<Categorie> cats = controller.getAllCategories();
        JComboBox<Categorie> cbCat = new JComboBox<>(cats.toArray(new Categorie[0]));
        JTextField tfNom   = new JTextField(existing != null ? existing.getNom() : "", 20);
        JTextField tfPrix  = new JTextField(existing != null ? String.valueOf(existing.getPrixVente()) : "", 10);
        JTextField tfStock = new JTextField(existing != null ? String.valueOf(existing.getStockActuel()) : "0", 10);
        JTextField tfSeuil = new JTextField(existing != null ? String.valueOf(existing.getSeuilAlerte()) : "5", 10);

        if (existing != null) {
            for (int i = 0; i < cats.size(); i++) {
                if (cats.get(i).getId() == existing.getCategorie().getId()) { cbCat.setSelectedIndex(i); break; }
            }
        }

        addFormRow(form, gc, 0, "Nom :", tfNom);
        addFormRow(form, gc, 1, "Catégorie :", cbCat);
        addFormRow(form, gc, 2, "Prix de vente (FCFA) :", tfPrix);
        addFormRow(form, gc, 3, "Stock initial :", tfStock);
        addFormRow(form, gc, 4, "Seuil d'alerte :", tfSeuil);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        RoundedButton btnSave   = RoundedButton.success(isNew ? "Ajouter" : "Enregistrer");
        RoundedButton btnCancel = RoundedButton.secondary("Annuler");
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            try {
                String nom  = tfNom.getText().trim();
                double prix = Double.parseDouble(tfPrix.getText().trim());
                int stock   = Integer.parseInt(tfStock.getText().trim());
                int seuil   = Integer.parseInt(tfSeuil.getText().trim());
                Categorie cat = (Categorie) cbCat.getSelectedItem();
                if (isNew) controller.creerProduit(nom, cat, prix, stock, seuil);
                else       controller.modifierProduit(existing, nom, cat, prix, stock, seuil);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Valeurs numériques incorrectes.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void loadProduits() {
        modelProduits.setRowCount(0);
        try {
            for (Produit p : controller.getAllProduits()) {
                modelProduits.addRow(new Object[]{
                    p.getId(), p.getNom(), p.getCategorie().getLibelle(),
                    p.getPrixVente(), p.getStockActuel(), p.getSeuilAlerte()
                });
            }
        } catch (Exception e) { showError("Erreur chargement produits : " + e.getMessage()); }
    }

    private void filterProduits(String search) {
        modelProduits.setRowCount(0);
        try {
            for (Produit p : controller.rechercher(search)) {
                modelProduits.addRow(new Object[]{
                    p.getId(), p.getNom(), p.getCategorie().getLibelle(),
                    p.getPrixVente(), p.getStockActuel(), p.getSeuilAlerte()
                });
            }
        } catch (Exception ignored) {}
    }

    // ═══════════════════════ ONGLET CATÉGORIES ═══════════════════════

    private JPanel buildCatsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsBar.setOpaque(false);

        if (utilisateur.peutGererProduits()) {
            RoundedButton btnAdd  = RoundedButton.primary("+ Ajouter");
            RoundedButton btnEdit = RoundedButton.warning("✎ Modifier");
            RoundedButton btnDel  = RoundedButton.danger("✕ Supprimer");

            btnAdd.addActionListener(e -> {
                String lib = JOptionPane.showInputDialog(this, "Libellé de la catégorie :", "Ajouter",
                    JOptionPane.PLAIN_MESSAGE);
                if (lib != null && !lib.trim().isEmpty()) {
                    try { controller.creerCategorie(lib); loadCats(); }
                    catch (Exception ex) { showError(ex.getMessage()); }
                }
            });
            btnEdit.addActionListener(e -> {
                int row = tableCats.getSelectedRow();
                if (row < 0) { showWarn("Sélectionnez une catégorie."); return; }
                int id = (int) modelCats.getValueAt(row, 0);
                String current = (String) modelCats.getValueAt(row, 1);
                String lib = (String) JOptionPane.showInputDialog(this, "Nouveau libellé :", "Modifier",
                    JOptionPane.PLAIN_MESSAGE, null, null, current);
                if (lib != null && !lib.trim().isEmpty()) {
                    try { controller.modifierCategorie(id, lib); loadCats(); }
                    catch (Exception ex) { showError(ex.getMessage()); }
                }
            });
            btnDel.addActionListener(e -> {
                int row = tableCats.getSelectedRow();
                if (row < 0) { showWarn("Sélectionnez une catégorie."); return; }
                int id = (int) modelCats.getValueAt(row, 0);
                String lib = (String) modelCats.getValueAt(row, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Supprimer la catégorie \"" + lib + "\" ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    try { controller.supprimerCategorie(id); loadCats(); }
                    catch (Exception ex) { showError(ex.getMessage()); }
                }
            });
            actionsBar.add(btnAdd); actionsBar.add(btnEdit); actionsBar.add(btnDel);
        }
        panel.add(actionsBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Libellé"};
        modelCats = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableCats = new ModernTable(modelCats);
        tableCats.getColumnModel().getColumn(0).setPreferredWidth(60);
        JScrollPane sp = new JScrollPane(tableCats);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private void loadCats() {
        modelCats.setRowCount(0);
        try {
            for (Categorie c : controller.getAllCategories())
                modelCats.addRow(new Object[]{c.getId(), c.getLibelle()});
        } catch (Exception e) { showError("Erreur chargement catégories : " + e.getMessage()); }
    }

    // ═══════════════════════ HELPERS ═══════════════════════

    private void addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.3;
        JLabel lbl = new JLabel(label); lbl.setFont(AppTheme.FONT_BODY); form.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 0.7; field.setFont(AppTheme.FONT_BODY); form.add(field, gc);
    }

    private void showWarn(String msg)  { JOptionPane.showMessageDialog(this, msg, "Attention", JOptionPane.WARNING_MESSAGE); }
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Erreur",    JOptionPane.ERROR_MESSAGE);   }

    public void refresh() { loadProduits(); loadCats(); }
}
