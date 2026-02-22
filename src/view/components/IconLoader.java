package view.components;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Chargeur d'icônes centralisé.
 * Si l'image est introuvable, retourne un label texte unicode en fallback.
 */
public class IconLoader {

    private IconLoader() {}

    /**
     * Crée un JLabel avec une icône chargée depuis le classpath.
     * Si l'image n'existe pas, retourne un label avec un caractère unicode.
     */
    public static JLabel createIconLabel(String filename, int size) {
        ImageIcon icon = loadIcon(filename, size);
        if (icon != null) return new JLabel(icon);
        // Fallback : label vide (icône silencieusement ignorée)
        return new JLabel();
    }

    /** Icône pour le tableau de bord. */
    public static ImageIcon getDashboardIcon() {
        return makeTextIcon("⊞", 14);
    }

    /** Icône pour le menu/carte. */
    public static ImageIcon getMenuIcon() {
        return makeTextIcon("≡", 14);
    }

    /** Icône pour les produits. */
    public static ImageIcon getProductsIcon() {
        return makeTextIcon("◉", 14);
    }

    /** Icône pour le stock. */
    public static ImageIcon getStockIcon() {
        return makeTextIcon("◫", 14);
    }

    /** Icône pour les commandes. */
    public static ImageIcon getOrdersIcon() {
        return makeTextIcon("◳", 14);
    }

    /** Icône pour les statistiques. */
    public static ImageIcon getStatsIcon() {
        return makeTextIcon("◈", 14);
    }

    /** Icône pour les utilisateurs. */
    public static ImageIcon getUserIcon() {
        return makeTextIcon("◎", 14);
    }

    // ─── Privé ──────────────────────────────────────────────────────────

    private static ImageIcon loadIcon(String filename, int size) {
        try {
            URL url = IconLoader.class.getClassLoader().getResource("icons/" + filename);
            if (url == null) url = IconLoader.class.getResource("/icons/" + filename);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * Crée une ImageIcon à partir d'un caractère unicode peint sur un BufferedImage.
     * Permet d'avoir de vraies icônes même sans fichiers images.
     */
    private static ImageIcon makeTextIcon(String text, int size) {
        int dim = size + 4;
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(dim, dim,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(AppTheme.TEXT_SIDEBAR);
        g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, size));
        FontMetrics fm = g2.getFontMetrics();
        int x = (dim - fm.stringWidth(text)) / 2;
        int y = (dim - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);
        g2.dispose();
        return new ImageIcon(img);
    }
}
