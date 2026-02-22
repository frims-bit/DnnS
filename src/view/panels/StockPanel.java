package view.panels;

import controller.StockController;
import model.MouvementStock;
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
 * Gestion du stock.
 *
 * DROITS :
 *  ADMIN / CUISINIER  -> voir + faire des mouvements (entrée/sortie)
 *  PROPRIETAIRE       -> voir uniquement (lecture seule)
 */
public class StockPanel extends JPanel {

    private final Utilisateur    utilisateur;
    private final StockController controller = new StockController();

    private DefaultTableModel modelHistorique;
    private DefaultTableModel modelAlertes;

    public StockPanel(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("◫  Gestion du Stock");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BUTTON);
        tabs.addTab("  Mouvements  ", buildMouvementsTab());
        tabs.addTab("  ⚠ Alertes  ",  buildAlertesTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildMouvementsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsBar.setOpaque(false);

        RoundedButton btnRefresh = RoundedButton.secondary("↺ Actualiser");
        btnRefresh.addActionListener(e -> loadHistorique());
        actionsBar.add(btnRefresh);

        // Entrée/Sortie : ADMIN et CUISINIER seulement
        if (utilisateur.peutGererStock()) {
            RoundedButton btnEntree = RoundedButton.success("▲ Entrée stock");
            RoundedButton btnSortie = RoundedButton.danger("▼ Sortie stock");
            btnEntree.addActionListener(e -> showMouvementDialog(MouvementStock.TypeMouvement.ENTREE));
            btnSortie.addActionListener(e -> showMouvementDialog(MouvementStock.TypeMouvement.SORTIE));
            actionsBar.add(btnEntree);
            actionsBar.add(btnSortie);
        }
        panel.add(actionsBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Produit", "Type", "Quantité", "Date", "Motif"};
        modelHistorique = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ModernTable tableHistorique = new ModernTable(modelHistorique);
        tableHistorique.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableHistorique.getColumnModel().getColumn(1).setPreferredWidth(200);
        tableHistorique.getColumnModel().getColumn(2).setCellRenderer(new ModernTable.BadgeRenderer());
        tableHistorique.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableHistorique.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableHistorique.getColumnModel().getColumn(4).setPreferredWidth(150);

        JScrollPane sp = new JScrollPane(tableHistorique);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAlertesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsBar.setOpaque(false);
        RoundedButton btnRefresh = RoundedButton.secondary("↺ Actualiser");
        btnRefresh.addActionListener(e -> loadAlertes());
        actionsBar.add(btnRefresh);
        panel.add(actionsBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Produit", "Catégorie", "Stock actuel", "Seuil d'alerte", "Déficit"};
        modelAlertes = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ModernTable tableAlertes = new ModernTable(modelAlertes);
        tableAlertes.getColumnModel().getColumn(3).setCellRenderer(new ModernTable.StockRenderer(4));

        JScrollPane sp = new JScrollPane(tableAlertes);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private void showMouvementDialog(MouvementStock.TypeMouvement type) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
            type == MouvementStock.TypeMouvement.ENTREE ? "Entrée de stock" : "Sortie de stock", true);
        dialog.setSize(380, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 10, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 6, 6, 6);

        List<Produit> produits = controller.getAllProduits();
        JComboBox<Produit> cbProduit = new JComboBox<>(produits.toArray(new Produit[0]));
        JTextField tfQte   = new JTextField("1", 10);
        JTextField tfMotif = new JTextField("", 20);

        JLabel lblStock = new JLabel();
        lblStock.setFont(AppTheme.FONT_SMALL);
        lblStock.setForeground(AppTheme.TEXT_SECONDARY);
        updateStockLabel(lblStock, (Produit) cbProduit.getSelectedItem());
        cbProduit.addActionListener(e2 -> updateStockLabel(lblStock, (Produit) cbProduit.getSelectedItem()));

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0.35; form.add(new JLabel("Produit :"), gc);
        gc.gridx = 1; gc.weightx = 0.65; form.add(cbProduit, gc);
        gc.gridx = 0; gc.gridy = 1; form.add(lblStock, gc);
        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0.35; form.add(new JLabel("Quantité :"), gc);
        gc.gridx = 1; gc.weightx = 0.65; form.add(tfQte, gc);
        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0.35; form.add(new JLabel("Motif :"), gc);
        gc.gridx = 1; gc.weightx = 0.65; form.add(tfMotif, gc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        Color btnColor = type == MouvementStock.TypeMouvement.ENTREE ? AppTheme.SUCCESS : AppTheme.DANGER;
        Color btnHover = type == MouvementStock.TypeMouvement.ENTREE ? AppTheme.SUCCESS_HOVER : AppTheme.DANGER_HOVER;
        RoundedButton btnOk    = new RoundedButton("Confirmer", btnColor, btnHover);
        RoundedButton btnAnnul = RoundedButton.secondary("Annuler");
        btnPanel.add(btnAnnul);
        btnPanel.add(btnOk);
        btnAnnul.addActionListener(e -> dialog.dispose());

        btnOk.addActionListener(e -> {
            try {
                Produit p = (Produit) cbProduit.getSelectedItem();
                int qte   = Integer.parseInt(tfQte.getText().trim());
                String mot = tfMotif.getText().trim();
                if (type == MouvementStock.TypeMouvement.ENTREE)
                    controller.entreeStock(p, qte, mot);
                else
                    controller.sortieStock(p, qte, mot);
                dialog.dispose();
                loadHistorique();
                loadAlertes();
                JOptionPane.showMessageDialog(this, "Mouvement enregistré avec succès.",
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Quantité invalide.", "Erreur",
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

    private void updateStockLabel(JLabel lbl, Produit p) {
        if (p != null) lbl.setText("Stock actuel : " + p.getStockActuel());
    }

    private void loadHistorique() {
        modelHistorique.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try {
            for (MouvementStock m : controller.getHistorique()) {
                modelHistorique.addRow(new Object[]{
                    m.getId(), m.getProduit().getNom(), m.getType().name(),
                    m.getQuantite(),
                    m.getDateMouvement() != null ? sdf.format(m.getDateMouvement()) : "",
                    m.getMotif()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement : " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAlertes() {
        modelAlertes.setRowCount(0);
        try {
            for (Produit p : controller.getProduitsEnAlerte()) {
                modelAlertes.addRow(new Object[]{
                    p.getId(), p.getNom(), p.getCategorie().getLibelle(),
                    p.getStockActuel(), p.getSeuilAlerte(),
                    p.getSeuilAlerte() - p.getStockActuel()
                });
            }
        } catch (Exception ignored) {}
    }

    public void refresh() { loadHistorique(); loadAlertes(); }
}
