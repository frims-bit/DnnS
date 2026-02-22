package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Bouton de navigation de la sidebar.
 * Extend JToggleButton pour gérer la sélection (actif/inactif) via ButtonGroup.
 */
public class SidebarButton extends JToggleButton {

    private static final Color BG_NORMAL   = new Color(0, 0, 0, 0);
    private static final Color BG_HOVER    = AppTheme.SIDEBAR_HOVER;
    private static final Color BG_SELECTED = AppTheme.SIDEBAR_ACTIVE;

    public SidebarButton(String label, ImageIcon icon) {
        super(label);
        if (icon != null) setIcon(icon);
        init();
    }

    private void init() {
        setFont(AppTheme.FONT_SIDEBAR);
        setForeground(AppTheme.TEXT_SIDEBAR);
        setHorizontalAlignment(SwingConstants.LEFT);
        setIconTextGap(10);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        setPreferredSize(new Dimension(0, 38));
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { repaint(); }
            @Override public void mouseExited(MouseEvent e)  { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg;
        if (isSelected()) {
            bg = BG_SELECTED;
            setForeground(Color.WHITE);
        } else if (getModel().isRollover()) {
            bg = BG_HOVER;
            setForeground(Color.WHITE);
        } else {
            bg = BG_NORMAL;
            setForeground(AppTheme.TEXT_SIDEBAR);
        }

        if (bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
        }

        // Indicateur gauche si sélectionné
        if (isSelected()) {
            g2.setColor(AppTheme.PRIMARY);
            g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
