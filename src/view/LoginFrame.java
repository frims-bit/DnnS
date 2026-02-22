package view;

import dao.UtilisateurDAO;
import model.Utilisateur;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Écran de connexion avec design moderne.
 */
public class LoginFrame extends JFrame {

    private JTextField txtLogin;
    private JPasswordField txtPassword;
    private RoundedButton btnLogin;
    private JLabel lblError;

    public LoginFrame() {
        setTitle("ADANNA'S — Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.SIDEBAR_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        // ===== PANNEAU GAUCHE (branding) =====
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dégradé anthracite sobre
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x1E, 0x20, 0x20),
                                                     0, getHeight(), new Color(0x13, 0x14, 0x14));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth()+20, getHeight(), 16, 16));
                g2.dispose();
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(400, 0));
        leftPanel.setLayout(new GridBagLayout());

        JPanel brandContent = new JPanel();
        brandContent.setOpaque(false);
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));

        // Logo / icône
        JLabel logoIcon = IconLoader.createIconLabel("logo.png", 80);
        if (logoIcon.getIcon() == null) {
            // Fallback si l'icône ne charge pas
            logoIcon = new JLabel("◈", SwingConstants.CENTER);
            logoIcon.setFont(new Font("Segoe UI", Font.BOLD, 56));
            logoIcon.setForeground(new Color(0x8A, 0x8F, 0x98));
        }
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("ADANNA'S PLACE ");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 28));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Gestion simplifiée de votre restaurant");
        tagline.setFont(AppTheme.FONT_BODY);
        tagline.setForeground(new Color(0x8A, 0x8F, 0x98));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandContent.add(logoIcon);
        brandContent.add(Box.createVerticalStrut(12));
        brandContent.add(appName);
        brandContent.add(Box.createVerticalStrut(8));
        brandContent.add(tagline);

        // Features
        brandContent.add(Box.createVerticalStrut(40));
        String[] features = {};
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(AppTheme.FONT_BODY);
            fl.setForeground(new Color(0xCB, 0xD5, 0xE1));
            fl.setAlignmentX(Component.CENTER_ALIGNMENT);
            brandContent.add(fl);
            brandContent.add(Box.createVerticalStrut(8));
        }

        leftPanel.add(brandContent);

        // ===== PANNEAU DROIT (formulaire) =====
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new GridBagLayout());

        JPanel formCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x2B, 0x2E, 0x2E));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        formCard.setOpaque(false);
        formCard.setPreferredSize(new Dimension(320, 380));
        formCard.setLayout(new BorderLayout());

        JPanel formInner = new JPanel();
        formInner.setOpaque(false);
        formInner.setLayout(new BoxLayout(formInner, BoxLayout.Y_AXIS));
        formInner.setBorder(new EmptyBorder(32, 32, 32, 32));

        JLabel title = new JLabel("Connexion");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Entrez vos identifiants pour continuer");
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(new Color(0x8A, 0x8F, 0x98));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        formInner.add(title);
        formInner.add(Box.createVerticalStrut(4));
        formInner.add(subtitle);
        formInner.add(Box.createVerticalStrut(28));

        // Champs de saisie
        formInner.add(createInputLabel("Identifiant"));
        formInner.add(Box.createVerticalStrut(6));
        txtLogin = createStyledTextField("Votre login...");
        txtLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formInner.add(txtLogin);

        formInner.add(Box.createVerticalStrut(16));
        formInner.add(createInputLabel("Mot de passe"));
        formInner.add(Box.createVerticalStrut(6));
        txtPassword = new JPasswordField();
        stylePasswordField(txtPassword, "••••••••");
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formInner.add(txtPassword);

        formInner.add(Box.createVerticalStrut(8));

        // Label erreur
        lblError = new JLabel("");
        lblError.setFont(AppTheme.FONT_SMALL);
        lblError.setForeground(new Color(0xF8, 0x71, 0x71));
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        formInner.add(lblError);

        formInner.add(Box.createVerticalStrut(16));

        btnLogin = new RoundedButton("Se connecter", AppTheme.PRIMARY, AppTheme.PRIMARY_HOVER, 8);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formInner.add(btnLogin);

        formCard.add(formInner, BorderLayout.CENTER);
        rightPanel.add(formCard);

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        // ===== BOUTON FERMER =====
        JButton closeBtn = new JButton("×");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        closeBtn.setForeground(new Color(0x94, 0xA3, 0xB8));
        closeBtn.setBorderPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        topBar.setOpaque(false);
        topBar.add(closeBtn);
        root.add(topBar, BorderLayout.NORTH);

        // Drag window
        addDragSupport(root);

        // Actions
        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });
        txtLogin.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) txtPassword.requestFocus();
            }
        });
    }

    private JLabel createInputLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(new Color(0xCB, 0xD5, 0xE1));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x22, 0x25, 0x25));
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),8,8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setFont(AppTheme.FONT_BODY);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x55, 0x5A, 0x5A), 1, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        tf.setText(placeholder);
        tf.setForeground(new Color(0x6A, 0x70, 0x70));
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(Color.WHITE);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(new Color(0x6A, 0x70, 0x70));
                }
            }
        });
        return tf;
    }

    private void stylePasswordField(JPasswordField pf, String placeholder) {
        pf.setOpaque(false);
        pf.setFont(AppTheme.FONT_BODY);
        pf.setForeground(new Color(0x6A, 0x70, 0x70));
        pf.setCaretColor(Color.WHITE);
        pf.setEchoChar((char)0);
        pf.setText(placeholder);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x55, 0x5A, 0x5A), 1, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        pf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(pf.getPassword()).equals(placeholder)) {
                    pf.setText("");
                    pf.setEchoChar('•');
                    pf.setForeground(Color.WHITE);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (new String(pf.getPassword()).isEmpty()) {
                    pf.setEchoChar((char)0);
                    pf.setText(placeholder);
                    pf.setForeground(new Color(0x6A, 0x70, 0x70));
                }
            }
        });
    }

    private void addDragSupport(JPanel root) {
        final Point[] dragStart = {null};
        root.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { dragStart[0] = e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart[0] != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - dragStart[0].x,
                                loc.y + e.getY() - dragStart[0].y);
                }
            }
        });
    }

    private void doLogin() {
        String login = txtLogin.getText().trim();
        char[] pwd = txtPassword.getPassword();
        String password = new String(pwd);

        if (login.isEmpty() || login.equals("Votre login...")) {
            lblError.setText("⚠ Veuillez saisir votre identifiant.");
            return;
        }
        if (password.isEmpty() || password.equals("••••••••")) {
            lblError.setText("⚠ Veuillez saisir votre mot de passe.");
            return;
        }

        try {
            UtilisateurDAO dao = new UtilisateurDAO();
            Utilisateur user = dao.authenticate(login, password);
            if (user != null) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(user);
                    mainFrame.setVisible(true);
                });
            } else {
                lblError.setText("⚠ Identifiant ou mot de passe incorrect.");
                txtPassword.setText("");
            }
        } catch (Exception ex) {
            lblError.setText("⚠ Erreur de connexion : " + ex.getMessage());
        }
    }
}
