package view.panels;

import dao.CommandeDAO;
import dao.ProduitDAO;
import model.Produit;
import view.MainFrame;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Tableau de bord : KPIs, alertes stock, raccourcis.
 */
public class DashboardPanel extends JPanel {

    private MainFrame mainFrame;
    private JPanel kpiPanel;
    private JPanel alertPanel;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        // Titre
        JLabel title = new JLabel("Tableau de bord");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));

        JLabel subtitle = new JLabel("Vue d'ensemble de votre activité");
        subtitle.setFont(AppTheme.FONT_BODY);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(title);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // KPI cards
        kpiPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiPanel.setOpaque(false);
        kpiPanel.setPreferredSize(new Dimension(0, 110));

        JPanel centerContent = new JPanel(new BorderLayout(0, 16));
        centerContent.setOpaque(false);
        centerContent.add(kpiPanel, BorderLayout.NORTH);

        // Zone du bas: alertes + raccourcis
        JPanel bottomArea = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomArea.setOpaque(false);

        alertPanel = new JPanel();
        alertPanel.setOpaque(false);

        JPanel shortcutsPanel = buildShortcuts();
        bottomArea.add(alertPanel);
        bottomArea.add(shortcutsPanel);
        centerContent.add(bottomArea, BorderLayout.CENTER);

        add(centerContent, BorderLayout.CENTER);
    }

    private JPanel buildShortcuts() {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout());

        JLabel titleLbl = new JLabel("Accès rapide");
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_PRIMARY);
        titleLbl.setBorder(new EmptyBorder(16, 16, 10, 16));
        card.add(titleLbl, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(0, 12, 12, 12));

        String[][] shortcuts = {
            {"≡  Carte du jour", "menu"},
            {"◳  Nouvelle commande", "commandes"},
            {"◉  Produits", "produits"},
            {"◫  Stock", "stock"},
            {"◈  Statistiques", "statistiques"},
            {"! Alertes stock", "stock"}
        };

        for (String[] s : shortcuts) {
            RoundedButton btn = new RoundedButton(s[0], new Color(0xF1, 0xF5, 0xF9), new Color(0xDB, 0xEA, 0xFE), 8);
            btn.setForeground(AppTheme.TEXT_PRIMARY);
            final String panel = s[1];
            btn.addActionListener(e -> mainFrame.showPanel(panel));
            grid.add(btn);
        }

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        kpiPanel.removeAll();
        alertPanel.removeAll();

        try {
            ProduitDAO pDao = new ProduitDAO();
            CommandeDAO cDao = new CommandeDAO();

            List<Produit> allProduits = pDao.findAll();
            List<Produit> alertes = pDao.findEnAlerte();

            // CA aujourd'hui
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
            Date debut = cal.getTime();
            cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59);
            Date fin = cal.getTime();
            double caJour = cDao.chiffreAffairesPeriode(debut, fin);

            kpiPanel.add(buildKpiCard("Produits", String.valueOf(allProduits.size()), "articles", AppTheme.PRIMARY));
            kpiPanel.add(buildKpiCard("Alertes stock", String.valueOf(alertes.size()), "produits", AppTheme.DANGER));
            kpiPanel.add(buildKpiCard("CA du jour", AppTheme.formatPrice(caJour), "chiffre d'affaires", AppTheme.SUCCESS));
            kpiPanel.add(buildKpiCard("Catégories", String.valueOf(allProduits.stream()
                .map(p -> p.getCategorie().getId()).distinct().count()), "actives", AppTheme.WARNING));

            // Alertes panel
            buildAlertesPanel(alertes);

        } catch (Exception e) {
            kpiPanel.add(buildKpiCard("Connexion", "N/A", "base de données", AppTheme.DANGER));
        }

        kpiPanel.revalidate();
        kpiPanel.repaint();
        alertPanel.revalidate();
        alertPanel.repaint();
    }

    private JPanel buildKpiCard(String title, String value, String label, Color accentColor) {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout());

        // Barre de couleur en haut
        JPanel topAccent = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(accentColor);
                g.fillRect(0, 0, getWidth(), 4);
            }
        };
        topAccent.setOpaque(false);
        topAccent.setPreferredSize(new Dimension(0, 4));
        card.add(topAccent, BorderLayout.NORTH);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_SMALL);
        titleLbl.setForeground(AppTheme.TEXT_SECONDARY);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(accentColor);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(AppTheme.FONT_SMALL);
        labelLbl.setForeground(AppTheme.TEXT_SECONDARY);

        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(4));
        inner.add(valueLbl);
        inner.add(labelLbl);
        card.add(inner, BorderLayout.CENTER);

        return card;
    }

    private void buildAlertesPanel(List<Produit> alertes) {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout());
        alertPanel.setLayout(new BorderLayout());

        JLabel titleLbl = new JLabel("⚠  Alertes stock (" + alertes.size() + ")");
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(alertes.isEmpty() ? AppTheme.SUCCESS : AppTheme.WARNING);
        titleLbl.setBorder(new EmptyBorder(14, 16, 10, 16));
        card.add(titleLbl, BorderLayout.NORTH);

        if (alertes.isEmpty()) {
            JLabel ok = new JLabel("✓  Tous les stocks sont au-dessus du seuil.");
            ok.setFont(AppTheme.FONT_BODY);
            ok.setForeground(AppTheme.SUCCESS);
            ok.setBorder(new EmptyBorder(10, 16, 16, 16));
            card.add(ok, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setBorder(new EmptyBorder(0, 12, 12, 12));

            for (Produit p : alertes) {
                JPanel row = new JPanel(new BorderLayout());
                row.setOpaque(false);
                row.setBorder(new EmptyBorder(4, 4, 4, 4));

                JLabel nameLbl = new JLabel("• " + p.getNom());
                nameLbl.setFont(AppTheme.FONT_BODY);
                nameLbl.setForeground(AppTheme.TEXT_PRIMARY);

                JLabel stockLbl = new JLabel("Stock: " + p.getStockActuel() + " / Seuil: " + p.getSeuilAlerte());
                stockLbl.setFont(AppTheme.FONT_SMALL);
                stockLbl.setForeground(AppTheme.DANGER);

                row.add(nameLbl, BorderLayout.WEST);
                row.add(stockLbl, BorderLayout.EAST);
                list.add(row);
            }

            JScrollPane sp = new JScrollPane(list);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.setBorder(null);
            card.add(sp, BorderLayout.CENTER);
        }

        alertPanel.add(card, BorderLayout.CENTER);
    }
}
