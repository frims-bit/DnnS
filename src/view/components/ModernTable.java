package view.components;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * JTable avec style moderne : en-tête coloré, lignes alternées,
 * sélection discrète, et renderers spécialisés.
 *
 * Inner classes exposées :
 *   PriceRenderer  — affiche un double en FCFA
 *   StockRenderer  — colorie la cellule stock selon le seuil
 *   BadgeRenderer  — badge coloré pour les états (EN_COURS, VALIDEE, ANNULEE, ENTREE, SORTIE...)
 */
public class ModernTable extends JTable {

    public ModernTable(TableModel model) {
        super(model);
        styleTable();
    }

    private void styleTable() {
        setFont(AppTheme.FONT_TABLE);
        setRowHeight(32);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(AppTheme.TABLE_SELECT);
        setSelectionForeground(AppTheme.TEXT_PRIMARY);
        setFillsViewportHeight(true);
        setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        // En-tête
        JTableHeader header = getTableHeader();
        header.setFont(AppTheme.FONT_TABLE_HDR);
        header.setBackground(AppTheme.TABLE_HEADER_BG);
        header.setForeground(AppTheme.TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_COLOR));
        header.setReorderingAllowed(false);

        // Renderer par défaut avec lignes alternées
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : AppTheme.TABLE_ALT_ROW);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    // =====================================================================
    // INNER RENDERERS
    // =====================================================================

    /** Affiche un nombre formaté en FCFA aligné à droite. */
    public static class PriceRenderer extends DefaultTableCellRenderer {
        public PriceRenderer() { setHorizontalAlignment(RIGHT); }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            String txt = "";
            if (value instanceof Number) {
                txt = AppTheme.formatPrice(((Number) value).doubleValue());
            } else if (value != null) {
                txt = value.toString();
            }
            Component c = super.getTableCellRendererComponent(
                    table, txt, isSelected, hasFocus, row, column);
            if (!isSelected)
                c.setBackground(row % 2 == 0 ? Color.WHITE : AppTheme.TABLE_ALT_ROW);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return c;
        }
    }

    /**
     * Colorie la cellule de stock selon la valeur du seuil dans une autre colonne.
     * @param seuilColumnIndex index de la colonne qui contient le seuil d'alerte
     */
    public static class StockRenderer extends DefaultTableCellRenderer {
        private final int seuilCol;

        public StockRenderer(int seuilColumnIndex) {
            this.seuilCol = seuilColumnIndex;
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

            if (!isSelected && value instanceof Number) {
                int stock = ((Number) value).intValue();
                int seuil = 0;
                try {
                    Object seuilVal = table.getModel().getValueAt(row, seuilCol);
                    if (seuilVal instanceof Number)
                        seuil = ((Number) seuilVal).intValue();
                } catch (Exception ignored) {}

                if (stock == 0) {
                    c.setBackground(new Color(0xFF, 0xDD, 0xDD));
                    setForeground(AppTheme.DANGER);
                } else if (stock <= seuil) {
                    c.setBackground(new Color(0xFF, 0xF3, 0xCD));
                    setForeground(AppTheme.WARNING);
                } else {
                    c.setBackground(new Color(0xD6, 0xEE, 0xE3));
                    setForeground(AppTheme.SUCCESS);
                }
            }
            return c;
        }
    }

    /**
     * Badge coloré selon la valeur textuelle de la cellule.
     * Utilisé pour les états de commande (EN_COURS, VALIDEE, ANNULEE)
     * et les types de mouvement (ENTREE, SORTIE).
     */
    public static class BadgeRenderer extends DefaultTableCellRenderer {
        public BadgeRenderer() { setHorizontalAlignment(CENTER); }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            String txt = value != null ? value.toString() : "";

            // Choisir couleurs selon valeur
            Color bg, fg;
            switch (txt) {
                case "VALIDEE":
                case "ENTREE":
                    bg = new Color(0xD6, 0xEE, 0xE3);
                    fg = new Color(0x2E, 0x7A, 0x55);
                    break;
                case "ANNULEE":
                case "SORTIE":
                    bg = new Color(0xFF, 0xDD, 0xDD);
                    fg = AppTheme.DANGER;
                    break;
                case "EN_COURS":
                default:
                    bg = new Color(0xFF, 0xF3, 0xCD);
                    fg = new Color(0x92, 0x60, 0x00);
                    break;
            }

            // Label badge arrondi
            JLabel badge = new JLabel(txt, CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    if (!isSelected) g2.setColor(bg);
                    else g2.setColor(table.getSelectionBackground());
                    g2.fillRoundRect(2, 4, getWidth()-4, getHeight()-8, 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badge.setForeground(isSelected ? table.getSelectionForeground() : fg);
            badge.setOpaque(false);

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected
                ? table.getSelectionBackground()
                : (row % 2 == 0 ? Color.WHITE : AppTheme.TABLE_ALT_ROW));
            wrapper.add(badge);
            return wrapper;
        }
    }
}
