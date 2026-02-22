package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Bouton avec coins arrondis et effet hover.
 * Supporte plusieurs constructeurs et factory methods statiques.
 */
public class RoundedButton extends JButton {

    private Color bgNormal;
    private Color bgHover;
    private Color bgCurrent;
    private final int radius;

    // ── Constructeurs ─────────────────────────────────────────────────────────

    /** Constructeur complet avec rayon personnalisé. */
    public RoundedButton(String text, Color bgNormal, Color bgHover, int radius) {
        super(text);
        this.bgNormal  = bgNormal;
        this.bgHover   = bgHover;
        this.bgCurrent = bgNormal;
        this.radius    = radius;
        init();
    }

    /** Constructeur avec rayon par défaut. */
    public RoundedButton(String text, Color bgNormal, Color bgHover) {
        this(text, bgNormal, bgHover, AppTheme.RADIUS);
    }

    /** Constructeur minimal (même couleur hover). */
    public RoundedButton(String text, Color bg) {
        this(text, bg, bg.darker(), AppTheme.RADIUS);
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    private void init() {
        setFont(AppTheme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width, AppTheme.BTN_HEIGHT));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                bgCurrent = bgHover;
                repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                bgCurrent = bgNormal;
                repaint();
            }
        });
    }

    // ── Rendu ─────────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgCurrent);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        // Pas de bordure standard
    }

    // ── Factory methods ───────────────────────────────────────────────────────

    public static RoundedButton primary(String text) {
        return new RoundedButton(text, AppTheme.PRIMARY, AppTheme.PRIMARY_HOVER);
    }

    public static RoundedButton secondary(String text) {
        return new RoundedButton(text, AppTheme.SECONDARY, AppTheme.SECONDARY_HOVER);
    }

    public static RoundedButton success(String text) {
        return new RoundedButton(text, AppTheme.SUCCESS, AppTheme.SUCCESS_HOVER);
    }

    public static RoundedButton danger(String text) {
        return new RoundedButton(text, AppTheme.DANGER, AppTheme.DANGER_HOVER);
    }

    public static RoundedButton warning(String text) {
        return new RoundedButton(text, AppTheme.WARNING, AppTheme.WARNING_HOVER);
    }
}