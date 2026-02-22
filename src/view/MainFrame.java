package view;

import model.Utilisateur;
import view.components.*;
import view.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fenêtre principale.
 * Sidebar filtrée selon le rôle de l'utilisateur connecté.
 *
 * DROITS :
 *  ADMIN       -> tout + panel "Utilisateurs" (gestion des comptes)
 *  PROPRIETAIRE-> menu/carte, produits (lecture), stats
 *  CAISSIER    -> commandes (créer/valider/annuler + ticket)
 *  CUISINIER   -> commandes (lecture), produits/menu (CRUD), stock
 */
public class MainFrame extends JFrame {

    private final Utilisateur utilisateur;
    private JPanel contentArea;
    private ButtonGroup sidebarGroup;
    private JLabel lblTime;

    private DashboardPanel    dashboardPanel;
    private MenuPanel         menuPanel;
    private ProduitsPanel     produitsPanel;
    private StockPanel        stockPanel;
    private CommandePanel     commandePanel;
    private StatistiquesPanel statistiquesPanel;
    private UtilisateurPanel  utilisateurPanel;   // ADMIN seulement

    public MainFrame(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setTitle("Adanna's Place — " + utilisateur.getLogin()
                 + "  [" + utilisateur.getRole().getLibelle() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 700));
        initComponents();
        showPanel("dashboard");
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.CONTENT_BG);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(AppTheme.CONTENT_BG);
        mainArea.add(buildTopBar(), BorderLayout.NORTH);

        contentArea = new JPanel(new CardLayout());
        contentArea.setBackground(AppTheme.CONTENT_BG);
        contentArea.setBorder(new EmptyBorder(16, 20, 16, 20));

        dashboardPanel    = new DashboardPanel(this);
        menuPanel         = new MenuPanel(this);
        produitsPanel     = new ProduitsPanel(utilisateur);
        stockPanel        = new StockPanel(utilisateur);
        commandePanel     = new CommandePanel(utilisateur);
        statistiquesPanel = new StatistiquesPanel(utilisateur);

        contentArea.add(dashboardPanel,    "dashboard");
        contentArea.add(menuPanel,         "menu");
        contentArea.add(produitsPanel,     "produits");
        contentArea.add(stockPanel,        "stock");
        contentArea.add(commandePanel,     "commandes");
        contentArea.add(statistiquesPanel, "statistiques");

        // Panel utilisateurs : ADMIN seulement
        if (utilisateur.estAdmin()) {
            utilisateurPanel = new UtilisateurPanel(utilisateur);
            contentArea.add(utilisateurPanel, "utilisateurs");
        }

        mainArea.add(contentArea, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
        startClock();
    }

    // ================================================================
    // SIDEBAR — construite selon le rôle
    // ================================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(AppTheme.SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 0));
        sidebar.setLayout(new BorderLayout());

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        logoPanel.setOpaque(false);
        logoPanel.add(IconLoader.createIconLabel("logo.png", 32));
        JLabel logoLbl = new JLabel("Adanna's place");
        logoLbl.setFont(AppTheme.FONT_LOGO);
        logoLbl.setForeground(Color.WHITE);
        logoPanel.add(logoLbl);

        JSeparator sep1 = new JSeparator();
        sep1.setForeground(new Color(0x3A, 0x3D, 0x3D));

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(8, 10, 8, 10));

        sidebarGroup = new ButtonGroup();

        // ── MENU ──────────────────────────────────────────────
        addNavCategory(navPanel, "MENU");
        SidebarButton btnDash = addNavItem(navPanel, "Tableau de bord",
                IconLoader.getDashboardIcon(), "dashboard");
        // Carte du jour : visible par tous
        addNavItem(navPanel, "Carte du jour", IconLoader.getMenuIcon(), "menu");

        // ── GESTION ───────────────────────────────────────────
        navPanel.add(Box.createVerticalStrut(8));
        addNavCategory(navPanel, "GESTION");

        // Produits : tous sauf CAISSIER
        if (utilisateur.peutVoirProduits()
                && utilisateur.getRole() != Utilisateur.Role.CAISSIER) {
            addNavItem(navPanel, "Produits", IconLoader.getProductsIcon(), "produits");
        }
        // Stock : ADMIN, CUISINIER, PROPRIETAIRE, GESTIONNAIRE_STOCK
        if (utilisateur.peutVoirStock()) {
            addNavItem(navPanel, "Stock", IconLoader.getStockIcon(), "stock");
        }
        // Commandes : ADMIN, CAISSIER, CUISINIER
        if (utilisateur.peutVoirCommandes()) {
            addNavItem(navPanel, "Commandes", IconLoader.getOrdersIcon(), "commandes");
        }

        // ── ANALYSE ───────────────────────────────────────────
        if (utilisateur.peutVoirStatistiques()) {
            navPanel.add(Box.createVerticalStrut(8));
            addNavCategory(navPanel, "ANALYSE");
            addNavItem(navPanel, "Statistiques", IconLoader.getStatsIcon(), "statistiques");
        }

        // ── ADMINISTRATION ────────────────────────────────────
        if (utilisateur.estAdmin()) {
            navPanel.add(Box.createVerticalStrut(8));
            addNavCategory(navPanel, "ADMINISTRATION");
            addNavItem(navPanel, "Utilisateurs", IconLoader.createIconLabel("user.png", 16).getIcon() instanceof ImageIcon
                    ? (ImageIcon) IconLoader.createIconLabel("user.png", 16).getIcon()
                    : null,
                    "utilisateurs");
        }

        btnDash.setSelected(true);

        // ── FOOTER ────────────────────────────────────────────
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(10, 10, 16, 10));
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));

        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(0x3A, 0x3D, 0x3D));
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        footerPanel.add(sep2);
        footerPanel.add(Box.createVerticalStrut(12));

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        userInfo.setOpaque(false);
        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel userName = new JLabel(utilisateur.getLogin());
        userName.setFont(AppTheme.FONT_BUTTON);
        userName.setForeground(Color.WHITE);
        JLabel userRole = new JLabel(utilisateur.getRole().getLibelle());
        userRole.setFont(AppTheme.FONT_SMALL);
        userRole.setForeground(new Color(0x64, 0x74, 0x8B));
        userText.add(userName);
        userText.add(userRole);
        userInfo.add(IconLoader.createIconLabel("user.png", 24));
        userInfo.add(userText);
        footerPanel.add(userInfo);
        footerPanel.add(Box.createVerticalStrut(10));

        RoundedButton btnLogout = new RoundedButton("Déconnexion",
                new Color(0x30, 0x33, 0x33), new Color(0xB5, 0x3A, 0x3A));
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vous déconnecter ?", "Déconnexion",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        footerPanel.add(btnLogout);

        JPanel topPart = new JPanel(new BorderLayout());
        topPart.setOpaque(false);
        topPart.add(logoPanel, BorderLayout.NORTH);
        topPart.add(sep1, BorderLayout.CENTER);

        sidebar.add(topPart, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        sidebar.add(footerPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavCategory(JPanel panel, String text) {
        JLabel cat = new JLabel("  " + text);
        cat.setFont(AppTheme.FONT_SIDEBAR_CAT);
        cat.setForeground(new Color(0x5A, 0x5E, 0x5E));
        cat.setAlignmentX(Component.LEFT_ALIGNMENT);
        cat.setBorder(new EmptyBorder(4, 6, 2, 0));
        panel.add(cat);
    }

    private SidebarButton addNavItem(JPanel panel, String label, ImageIcon icon, String panelName) {
        SidebarButton btn = new SidebarButton(label, icon);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> showPanel(panelName));
        sidebarGroup.add(btn);
        panel.add(btn);
        panel.add(Box.createVerticalStrut(2));
        return btn;
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppTheme.CARD_BG);
        topBar.setPreferredSize(new Dimension(0, AppTheme.TOPBAR_HEIGHT));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_COLOR),
            new EmptyBorder(0, 20, 0, 20)));

        JLabel lblPageTitle = new JLabel("Tableau de bord");
        lblPageTitle.setFont(AppTheme.FONT_TITLE);
        lblPageTitle.setForeground(AppTheme.TEXT_PRIMARY);
        topBar.add(lblPageTitle, BorderLayout.WEST);

        lblTime = new JLabel();
        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBar.setOpaque(false);
        lblTime.setFont(AppTheme.FONT_BODY);
        lblTime.setForeground(AppTheme.TEXT_SECONDARY);
        rightBar.add(lblTime);
        topBar.add(rightBar, BorderLayout.EAST);
        return topBar;
    }

    private void startClock() {
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            String now = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy  —  HH:mm:ss",
                    java.util.Locale.FRENCH));
            lblTime.setText(now);
        });
        timer.start();
        timer.setInitialDelay(0);
    }

    public void showPanel(String name) {
        // Vérification des droits
        if (!aLeDroit(name)) {
            JOptionPane.showMessageDialog(this,
                "Accès refusé — votre rôle ne permet pas d'accéder à cette section.",
                "Accès refusé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CardLayout cl = (CardLayout) contentArea.getLayout();
        cl.show(contentArea, name);
        switch (name) {
            case "dashboard":    dashboardPanel.refresh();    break;
            case "menu":         menuPanel.refresh();         break;
            case "produits":     produitsPanel.refresh();     break;
            case "stock":        stockPanel.refresh();        break;
            case "commandes":    commandePanel.refresh();     break;
            case "statistiques": statistiquesPanel.refresh(); break;
            case "utilisateurs":
                if (utilisateurPanel != null) utilisateurPanel.refresh(); break;
        }
    }

    private boolean aLeDroit(String panel) {
        switch (panel) {
            case "utilisateurs": return utilisateur.estAdmin();
            case "statistiques": return utilisateur.peutVoirStatistiques();
            case "commandes":    return utilisateur.peutVoirCommandes();
            case "stock":        return utilisateur.peutVoirStock();
            case "produits":     return utilisateur.getRole() != Utilisateur.Role.CAISSIER;
            default:             return true;
        }
    }
}
