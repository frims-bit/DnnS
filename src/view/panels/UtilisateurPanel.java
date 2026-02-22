package view.panels;

import dao.UtilisateurDAO;
import model.Utilisateur;
import view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Gestion des utilisateurs — accessible uniquement à l'ADMIN.
 * Permet de créer, modifier le rôle/mdp, activer/désactiver et supprimer des comptes.
 */
public class UtilisateurPanel extends JPanel {

    private final Utilisateur     adminConnecte;
    private final UtilisateurDAO  dao = new UtilisateurDAO();

    private ModernTable       table;
    private DefaultTableModel model;

    // Cache des rôles disponibles : Object[]{ int id, String nom, String desc }
    private List<Object[]> roles;

    public UtilisateurPanel(Utilisateur adminConnecte) {
        this.adminConnecte = adminConnecte;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("◎  Gestion des Utilisateurs");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        // Barre d'actions
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsBar.setOpaque(false);

        RoundedButton btnRefresh = RoundedButton.secondary("↺ Actualiser");
        RoundedButton btnAdd     = RoundedButton.primary("+ Ajouter");
        RoundedButton btnEdit    = RoundedButton.warning("✎ Modifier");
        RoundedButton btnToggle  = RoundedButton.secondary("⏸ Activer/Désactiver");
        RoundedButton btnDel     = RoundedButton.danger("✕ Supprimer");

        btnRefresh.addActionListener(e -> loadUsers());
        btnAdd.addActionListener(e  -> showUserDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Sélectionnez un utilisateur."); return; }
            int id = (int) model.getValueAt(row, 0);
            showUserDialog(findUserInDao(id));
        });
        btnToggle.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Sélectionnez un utilisateur."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (id == adminConnecte.getId()) { warn("Vous ne pouvez pas vous désactiver vous-même."); return; }
            boolean actuel = "Oui".equals(model.getValueAt(row, 4));
            dao.setActif(id, !actuel);
            loadUsers();
        });
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Sélectionnez un utilisateur."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (id == adminConnecte.getId()) { warn("Vous ne pouvez pas vous supprimer vous-même."); return; }
            String login = (String) model.getValueAt(row, 1);
            int ok = JOptionPane.showConfirmDialog(this,
                "Supprimer l'utilisateur \"" + login + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                try { dao.delete(id); loadUsers(); }
                catch (Exception ex) { error(ex.getMessage()); }
            }
        });

        actionsBar.add(btnRefresh);
        actionsBar.add(btnAdd);
        actionsBar.add(btnEdit);
        actionsBar.add(btnToggle);
        actionsBar.add(btnDel);
        add(actionsBar, BorderLayout.BEFORE_FIRST_LINE);

        // Table
        String[] cols = {"ID", "Login", "Nom complet", "Rôle", "Actif"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new ModernTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(AppTheme.CARD_BG);
        add(sp, BorderLayout.CENTER);
    }

    private void showUserDialog(Utilisateur existing) {
        boolean isNew = (existing == null);
        JDialog dialog = new JDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            isNew ? "Ajouter un utilisateur" : "Modifier l'utilisateur", true);
        dialog.setSize(400, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Charger les rôles
        if (roles == null) roles = dao.findAllRoles();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 10, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 6, 6, 6);

        JTextField tfLogin  = new JTextField(existing != null ? existing.getLogin()      : "", 20);
        JTextField tfNom    = new JTextField(existing != null ? existing.getNomComplet()  : "", 20);
        JPasswordField tfMdp = new JPasswordField(20);

        // ComboBox rôles
        String[] roleNames = roles.stream().map(r -> (String) r[1]).toArray(String[]::new);
        JComboBox<String> cbRole = new JComboBox<>(roleNames);
        if (existing != null) {
            for (int i = 0; i < roles.size(); i++) {
                if ((int) roles.get(i)[0] == existing.getRoleId()) { cbRole.setSelectedIndex(i); break; }
            }
        }

        // Si modification : login non modifiable, mdp facultatif
        if (!isNew) {
            tfLogin.setEditable(false);
            tfLogin.setBackground(new Color(0xF0, 0xF0, 0xF0));
        }

        addRow(form, gc, 0, "Login :", tfLogin);
        addRow(form, gc, 1, "Nom complet :", tfNom);
        addRow(form, gc, 2, isNew ? "Mot de passe :" : "Nouveau mdp (laisser vide) :", tfMdp);
        addRow(form, gc, 3, "Rôle :", cbRole);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        RoundedButton btnSave   = RoundedButton.success(isNew ? "Ajouter" : "Enregistrer");
        RoundedButton btnCancel = RoundedButton.secondary("Annuler");
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            String login   = tfLogin.getText().trim();
            String nom     = tfNom.getText().trim();
            String mdp     = new String(tfMdp.getPassword()).trim();
            int    roleIdx = cbRole.getSelectedIndex();
            int    roleId  = (int) roles.get(roleIdx)[0];
            String roleNom = (String) roles.get(roleIdx)[1];

            if (login.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Login obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE); return; }
            if (isNew && mdp.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Mot de passe obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE); return; }

            try {
                if (isNew) {
                    Utilisateur u = new Utilisateur();
                    u.setLogin(login);
                    u.setNomComplet(nom.isEmpty() ? login : nom);
                    u.setMotDePasse(mdp);
                    u.setRoleId(roleId);
                    u.setRole(Utilisateur.Role.fromNom(roleNom));
                    dao.save(u);
                } else {
                    existing.setNomComplet(nom.isEmpty() ? existing.getLogin() : nom);
                    existing.setMotDePasse(mdp.isEmpty() ? null : mdp);
                    existing.setRoleId(roleId);
                    existing.setRole(Utilisateur.Role.fromNom(roleNom));
                    dao.update(existing);
                }
                dialog.dispose();
                loadUsers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void loadUsers() {
        model.setRowCount(0);
        try {
            for (Utilisateur u : dao.findAll()) {
                model.addRow(new Object[]{
                    u.getId(), u.getLogin(), u.getNomComplet(),
                    u.getRole() != null ? u.getRole().getLibelle() : "?",
                    u.isActif() ? "Oui" : "Non"
                });
            }
        } catch (Exception e) {
            error("Erreur chargement : " + e.getMessage());
        }
    }

    /** Charge un utilisateur par id (re-query simple via findAll). */
    private Utilisateur findUserInDao(int id) {
        try {
            return dao.findAll().stream()
                .filter(u -> u.getId() == id).findFirst().orElse(null);
        } catch (Exception e) { return null; }
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.35;
        JLabel lbl = new JLabel(label); lbl.setFont(AppTheme.FONT_BODY); form.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 0.65; field.setFont(AppTheme.FONT_BODY); form.add(field, gc);
    }

    private void warn(String msg)  { JOptionPane.showMessageDialog(this, msg, "Attention", JOptionPane.WARNING_MESSAGE); }
    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Erreur",    JOptionPane.ERROR_MESSAGE);   }

    public void refresh() { loadUsers(); }
}
