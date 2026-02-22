package view.panels;

import dao.CategorieDAO;
import dao.ProduitDAO;
import model.Categorie;
import model.Produit;
import view.MainFrame;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Panneau "Carte du jour" : affichage des produits par catégorie sous forme de cartes.
 */
public class MenuPanel extends JPanel {

    private MainFrame mainFrame;
    private JPanel tabsPanel;
    private JPanel cardsArea;
    private JTextField searchField;
    private List<Produit> allProduits;
    private List<Categorie> categories;
    private int selectedCatId = -1;  // -1 = toutes les catégories

    public MenuPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        // ===== EN-TÊTE =====
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titleZone = new JPanel();
        titleZone.setOpaque(false);
        titleZone.setLayout(new BoxLayout(titleZone, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("≡  Carte du jour");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Tous les produits disponibles");
        subtitle.setFont(AppTheme.FONT_BODY);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        titleZone.add(title);
        titleZone.add(subtitle);
        header.add(titleZone, BorderLayout.WEST);

        // Barre de recherche
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchBar.setOpaque(false);
        searchField = new JTextField(20);
        searchField.setFont(AppTheme.FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        searchField.setPreferredSize(new Dimension(220, 36));
        // Placeholder
        searchField.setText("🔍 Rechercher un produit...");
        searchField.setForeground(AppTheme.TEXT_SECONDARY);
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().startsWith("🔍")) {
                    searchField.setText("");
                    searchField.setForeground(AppTheme.TEXT_PRIMARY);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("🔍 Rechercher un produit...");
                    searchField.setForeground(AppTheme.TEXT_SECONDARY);
                }
            }
        });
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterAndDisplay();
            }
        });

        RoundedButton btnCommande = RoundedButton.primary("+ Nouvelle commande");
        btnCommande.addActionListener(e -> mainFrame.showPanel("commandes"));
        btnCommande.setPreferredSize(new Dimension(180, 36));

        searchBar.add(searchField);
        searchBar.add(Box.createHorizontalStrut(10));
        searchBar.add(btnCommande);
        header.add(searchBar, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ===== CONTENU =====
        JPanel mainContent = new JPanel(new BorderLayout(0, 12));
        mainContent.setOpaque(false);

        // Onglets catégories
        tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabsPanel.setOpaque(false);
        mainContent.add(tabsPanel, BorderLayout.NORTH);

        // Grille de cartes produits
        cardsArea = new JPanel();
        cardsArea.setOpaque(false);
        cardsArea.setLayout(new WrapLayout(FlowLayout.LEFT, 12, 12));

        JScrollPane scrollPane = new JScrollPane(cardsArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainContent.add(scrollPane, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            ProduitDAO pDao = new ProduitDAO();
            CategorieDAO cDao = new CategorieDAO();
            allProduits = pDao.findAll();
            categories = cDao.findAll();
        } catch (Exception e) {
            allProduits = new java.util.ArrayList<>();
            categories = new java.util.ArrayList<>();
        }
        buildTabs();
        filterAndDisplay();
    }

    private void buildTabs() {
        tabsPanel.removeAll();

        // Onglet "Tout"
        tabsPanel.add(buildCategoryTab("Tout  (" + allProduits.size() + ")", -1, selectedCatId == -1));

        for (Categorie cat : categories) {
            long count = allProduits.stream().filter(p -> p.getCategorie().getId() == cat.getId()).count();
            if (count > 0) {
                tabsPanel.add(buildCategoryTab(cat.getLibelle() + "  (" + count + ")", cat.getId(), selectedCatId == cat.getId()));
            }
        }

        tabsPanel.revalidate();
        tabsPanel.repaint();
    }

    private JPanel buildCategoryTab(String label, int catId, boolean active) {
        JPanel tab = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = active ? AppTheme.PRIMARY : AppTheme.CARD_BG;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                if (!active) {
                    g2.setColor(AppTheme.BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1));
                    g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth()-1, getHeight()-1, 20, 20));
                }
                g2.dispose();
            }
        };
        tab.setOpaque(false);
        tab.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 6));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(label);
        lbl.setFont(active ? AppTheme.FONT_BUTTON : AppTheme.FONT_BODY);
        lbl.setForeground(active ? Color.WHITE : AppTheme.TEXT_SECONDARY);
        tab.add(lbl);

        // Hover
        tab.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) { tab.setBorder(null); tab.repaint(); }
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedCatId = catId;
                buildTabs();
                filterAndDisplay();
            }
        });

        return tab;
    }

    private void filterAndDisplay() {
        String search = searchField.getText().trim();
        if (search.startsWith("🔍")) search = "";

        cardsArea.removeAll();

        for (Produit p : allProduits) {
            boolean matchCat    = (selectedCatId == -1 || p.getCategorie().getId() == selectedCatId);
            boolean matchSearch = search.isEmpty() || p.getNom().toLowerCase().contains(search.toLowerCase());
            if (matchCat && matchSearch) {
                cardsArea.add(buildProductCard(p));
            }
        }

        if (cardsArea.getComponentCount() == 0) {
            JLabel noResult = new JLabel("Aucun produit trouvé.");
            noResult.setFont(AppTheme.FONT_BODY);
            noResult.setForeground(AppTheme.TEXT_SECONDARY);
            noResult.setBorder(new EmptyBorder(20, 0, 0, 0));
            cardsArea.add(noResult);
        }

        cardsArea.revalidate();
        cardsArea.repaint();
    }

    private JPanel buildProductCard(Produit p) {
        final boolean alerte = p.isEnAlerte();

        JPanel card = new JPanel() {
            private Color bg = AppTheme.CARD_BG;
            private boolean hovering = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovering = true;
                        bg = new Color(0xF0, 0xF7, 0xFF);
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovering = false;
                        bg = AppTheme.CARD_BG;
                        repaint();
                    }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Ombre
                if (hovering) {
                    for (int i = 4; i >= 1; i--) {
                        g2.setColor(new Color(0, 0, 0, 8));
                        g2.fill(new RoundRectangle2D.Double(i, i, getWidth()-i, getHeight()-i, 12, 12));
                    }
                }

                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth()-2, getHeight()-2, 12, 12));

                // Bordure d'alerte
                if (alerte) {
                    g2.setColor(new Color(0xFE, 0xC8, 0xC8));
                    g2.setStroke(new BasicStroke(1.5f));
                } else {
                    g2.setColor(hovering ? AppTheme.PRIMARY : AppTheme.BORDER_COLOR);
                    g2.setStroke(new BasicStroke(hovering ? 1.5f : 1f));
                }
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth()-3, getHeight()-3, 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(190, 170));

        // Bande catégorie en haut
        JPanel catBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Couleur selon catégorie
                Color c = getCatColor(p.getCategorie().getLibelle());
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight()+10, 12, 12));
                g2.dispose();
            }
        };
        catBar.setOpaque(false);
        catBar.setPreferredSize(new Dimension(0, 32));
        catBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 7));

        JLabel catLbl = new JLabel(getCatEmoji(p.getCategorie().getLibelle()) + "  " + p.getCategorie().getLibelle());
        catLbl.setFont(AppTheme.FONT_SMALL);
        catLbl.setForeground(Color.WHITE);
        catBar.add(catLbl);
        card.add(catBar, BorderLayout.NORTH);

        // Contenu
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel nomLbl = new JLabel("<html><b>" + p.getNom() + "</b></html>");
        nomLbl.setFont(AppTheme.FONT_BODY);
        nomLbl.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel prixLbl = new JLabel(AppTheme.formatPrice(p.getPrixVente()));
        prixLbl.setFont(AppTheme.FONT_CARD_PRICE);
        prixLbl.setForeground(AppTheme.PRIMARY);

        JLabel stockInfo = new JLabel();
        if (alerte) {
            stockInfo.setText("⚠ Stock: " + p.getStockActuel());
            stockInfo.setForeground(AppTheme.DANGER);
        } else {
            stockInfo.setText("✓ Stock: " + p.getStockActuel());
            stockInfo.setForeground(AppTheme.SUCCESS);
        }
        stockInfo.setFont(AppTheme.FONT_SMALL);

        content.add(nomLbl);
        content.add(Box.createVerticalStrut(6));
        content.add(prixLbl);
        content.add(Box.createVerticalStrut(4));
        content.add(stockInfo);
        content.add(Box.createVerticalGlue());

        card.add(content, BorderLayout.CENTER);

        // Bouton commander
        JPanel btnArea = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        btnArea.setOpaque(false);
        RoundedButton btnCmd = p.getStockActuel() > 0
            ? RoundedButton.primary("Commander")
            : new RoundedButton("Rupture", AppTheme.DANGER, AppTheme.DANGER);
        btnCmd.setEnabled(p.getStockActuel() > 0);
        btnCmd.setPreferredSize(new Dimension(160, 30));
        if (p.getStockActuel() > 0) {
            btnCmd.addActionListener(e -> mainFrame.showPanel("commandes"));
        }
        btnArea.add(btnCmd);
        card.add(btnArea, BorderLayout.SOUTH);

        return card;
    }

    private Color getCatColor(String libelle) {
        if (libelle == null) return AppTheme.SECONDARY;
        switch (libelle.toLowerCase()) {
            case "boissons":  return new Color(0x3A, 0x6E, 0xA0);  // Bleu acier discret
            case "plats":     return new Color(0x8B, 0x4A, 0x2A);  // Brun chaleureux
            case "desserts":  return new Color(0x8B, 0x45, 0x6A);  // Prune
            case "entrées":   return new Color(0x3A, 0x7A, 0x5E);  // Vert forêt
            case "snacks":    return new Color(0x8B, 0x6A, 0x25);  // Or foncé
            default:          return AppTheme.SECONDARY;
        }
    }

    private String getCatEmoji(String libelle) {
        if (libelle == null) return "◉";
        switch (libelle.toLowerCase()) {
            case "boissons": return "◎";
            case "plats":    return "◆";
            case "desserts": return "◇";
            case "entrées":  return "◈";
            case "snacks":   return "▣";
            default:         return "◉";
        }
    }

    /**
     * Layout qui permet le retour à la ligne des composants (Wrap).
     */
    static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension min = layoutSize(target, false);
            min.width -= (getHgap() + 1);
            return min;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;
                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int maxW = targetWidth - (insets.left + insets.right + hgap * 2);
                int width = 0, height = 0, rowH = 0, rowW = 0;
                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component c = target.getComponent(i);
                    if (c.isVisible()) {
                        Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                        if (rowW + d.width > maxW) {
                            width = Math.max(width, rowW);
                            height += rowH + vgap;
                            rowW = 0; rowH = 0;
                        }
                        rowW += d.width + hgap;
                        rowH = Math.max(rowH, d.height);
                    }
                }
                width = Math.max(width, rowW);
                height += rowH + insets.top + insets.bottom + vgap * 2;
                return new Dimension(width, height);
            }
        }
    }
}
