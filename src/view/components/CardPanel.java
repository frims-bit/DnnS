package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panneau carte avec fond blanc, coins arrondis et ombre légère.
 */
public class CardPanel extends JPanel {

    private final boolean shadow;

    public CardPanel() {
        this(true);
    }

    public CardPanel(boolean shadow) {
        this.shadow = shadow;
        setOpaque(false);
        setBackground(AppTheme.CARD_BG);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = 10;
        int x = shadow ? 2 : 0;
        int y = shadow ? 2 : 0;
        int w = getWidth()  - (shadow ? 4 : 0);
        int h = getHeight() - (shadow ? 4 : 0);

        // Ombre légère
        if (shadow) {
            for (int i = 3; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, 6));
                g2.fill(new RoundRectangle2D.Double(x + i, y + i, w, h, arc, arc));
            }
        }

        // Fond blanc
        g2.setColor(AppTheme.CARD_BG);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));

        // Bordure fine
        g2.setColor(AppTheme.BORDER_COLOR);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, arc, arc));

        g2.dispose();
        super.paintComponent(g);
    }
}
