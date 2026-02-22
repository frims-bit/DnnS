package view.components;

import java.awt.*;

/**
 * Thème visuel centralisé de l'application.
 * Définit les couleurs, polices et dimensions.
 */
public class AppTheme {

    // ===== COULEURS PRINCIPALES =====
    public static final Color SIDEBAR_BG      = new Color(0x1E, 0x20, 0x20);   // Anthracite très sombre
    public static final Color SIDEBAR_HOVER   = new Color(0x2C, 0x2F, 0x2F);   // Hover sidebar gris foncé
    public static final Color SIDEBAR_ACTIVE  = new Color(0x4A, 0x4A, 0x4A);   // Actif sidebar gris moyen
    public static final Color CONTENT_BG      = new Color(0xF2, 0xF3, 0xF5);   // Fond contenu gris très clair
    public static final Color CARD_BG         = Color.WHITE;
    public static final Color BORDER_COLOR    = new Color(0xDC, 0xDE, 0xE3);

    // ===== COULEURS ACCENT =====
    public static final Color PRIMARY         = new Color(0x52, 0x5C, 0x6B);   // Gris ardoise (anciennement bleu)
    public static final Color PRIMARY_HOVER   = new Color(0x3A, 0x42, 0x4F);
    public static final Color SUCCESS         = new Color(0x3D, 0x9A, 0x6E);   // Vert sauge discret
    public static final Color SUCCESS_HOVER   = new Color(0x2E, 0x7A, 0x55);
    public static final Color WARNING         = new Color(0xC0, 0x7A, 0x20);   // Ambre foncé
    public static final Color WARNING_HOVER   = new Color(0x9A, 0x60, 0x12);
    public static final Color DANGER          = new Color(0xB5, 0x3A, 0x3A);   // Rouge bordeaux
    public static final Color DANGER_HOVER    = new Color(0x8E, 0x28, 0x28);
    public static final Color SECONDARY       = new Color(0x6B, 0x73, 0x80);   // Gris neutre
    public static final Color SECONDARY_HOVER = new Color(0x4E, 0x55, 0x60);

    // ===== TEXTES =====
    public static final Color TEXT_PRIMARY    = new Color(0x1A, 0x1C, 0x1E);
    public static final Color TEXT_SECONDARY  = new Color(0x6B, 0x73, 0x80);
    public static final Color TEXT_SIDEBAR    = new Color(0xB8, 0xBD, 0xC5);
    public static final Color TEXT_WHITE      = Color.WHITE;

    // ===== TABLE =====
    public static final Color TABLE_HEADER_BG = new Color(0xF5, 0xF6, 0xF7);
    public static final Color TABLE_ALT_ROW   = new Color(0xF9, 0xFA, 0xFB);
    public static final Color TABLE_SELECT    = new Color(0xE2, 0xE5, 0xEA);
    public static final Color TABLE_ALERTE    = new Color(0xFB, 0xEC, 0xEC);

    // ===== BADGE =====
    public static final Color BADGE_ENCOURS   = new Color(0xFD, 0xF0, 0xD6);
    public static final Color BADGE_VALIDEE   = new Color(0xD6, 0xEE, 0xE3);
    public static final Color BADGE_ANNULEE   = new Color(0xF5, 0xDD, 0xDD);

    // ===== POLICES =====
    public static final Font FONT_TITLE       = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON      = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SIDEBAR     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SIDEBAR_CAT = new Font("Segoe UI", Font.BOLD, 10);
    public static final Font FONT_TABLE_HDR   = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_TABLE       = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LOGO        = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_CARD_PRICE  = new Font("Segoe UI", Font.BOLD, 15);

    // ===== DIMENSIONS =====
    public static final int SIDEBAR_WIDTH = 230;
    public static final int TOPBAR_HEIGHT = 60;
    public static final int BTN_HEIGHT    = 36;
    public static final int RADIUS        = 8;

    // ===== FORMAT DEVISE =====
    public static String formatPrice(double price) {
        return String.format("%,.0f FCFA", price);
    }
}
