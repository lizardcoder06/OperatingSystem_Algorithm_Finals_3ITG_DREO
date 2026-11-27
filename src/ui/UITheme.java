package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * UI Theme constants and styling helpers for a clean, modern
 * light white / grey / black minimalistic palette.
 *
 *
 *
 * Student guide:
 * A shared toolbox of colors, fonts, borders, buttons, and table styles.
 * How the code works: 
 * Static constants can be used without constructing a UITheme. Its private constructor prevents
 * instances. createCardBorder() and createSectionBorder() make reusable borders;
 * createPrimaryButton(), createSecondaryButton(), and createNavButton() create FlatButton objects.
 * styleTable() applies common table formatting. FlatButton.paintComponent() chooses colors for hover,
 * press, and navigation selection.
 * File connections: 
 * Used throughout the ui package, including MainFrame, AboutDialog, both scheduling panels, and both
 * graph panels. Changing a shared constant affects the components that use it.
 */
public final class UITheme {

    // Color Palette
    public static final Color BG_MAIN = new Color(245, 246, 248);       // Light grey background
    public static final Color BG_CARD = new Color(255, 255, 255);       // Pure white container
    public static final Color BG_HEADER = new Color(250, 250, 250);     // Very light off-white
    public static final Color BG_INPUT = new Color(255, 255, 255);      // Input field background
    public static final Color BG_HOVER = new Color(238, 240, 244);      // Hover highlight

    public static final Color TEXT_PRIMARY = new Color(24, 28, 36);     // Dark charcoal/almost black
    public static final Color TEXT_SECONDARY = new Color(100, 110, 125);// Neutral mid grey
    public static final Color TEXT_MUTED = new Color(150, 158, 170);    // Light muted grey

    public static final Color BORDER_LIGHT = new Color(225, 229, 235);  // Subtle container border
    public static final Color BORDER_DARK = new Color(180, 185, 195);   // Focused / dark border

    // Dark Blue Palette for Selected / Active States
    public static final Color DARK_BLUE_PRIMARY = new Color(20, 50, 95);  // Dark Blue (#14325F)
    public static final Color DARK_BLUE_HOVER = new Color(30, 65, 120);   // Slightly lighter Dark Blue
    public static final Color DARK_BLUE_PRESSED = new Color(12, 35, 70);  // Deep Dark Blue

    public static final Color BTN_PRIMARY_BG = DARK_BLUE_PRIMARY;
    public static final Color BTN_PRIMARY_FG = new Color(255, 255, 255);// White text
    public static final Color BTN_SECONDARY_BG = new Color(238, 240, 244);
    public static final Color BTN_SECONDARY_FG = new Color(24, 28, 36);

    public static final Color ACCENT_BAR_1 = new Color(20, 50, 95);     // Dark Blue
    public static final Color ACCENT_BAR_2 = new Color(45, 80, 130);
    public static final Color ACCENT_BAR_3 = new Color(75, 110, 160);
    public static final Color ACCENT_BAR_4 = new Color(120, 150, 190);
    public static final Color ACCENT_BAR_IDLE = new Color(230, 232, 236);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private UITheme() {}

    public static Border createCardBorder() {
        return new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        );
    }

    public static Border createSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                title,
                0,
                0,
                FONT_HEADER,
                TEXT_PRIMARY
        );
    }

    public static class FlatButton extends JButton {
        private final Color defaultBg;
        private final Color defaultFg;
        private final Color hoverBg;
        private final Color pressedBg;
        private final Color borderColor;
        private boolean isNavSelected = false;

        public FlatButton(String text, Color defaultBg, Color defaultFg, Color hoverBg, Color pressedBg, Color borderColor) {
            super(text);
            this.defaultBg = defaultBg;
            this.defaultFg = defaultFg;
            this.hoverBg = hoverBg;
            this.pressedBg = pressedBg;
            this.borderColor = borderColor;

            setFont(FONT_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(defaultFg);
        }

        public void setNavSelected(boolean selected) {
            this.isNavSelected = selected;
            repaint();
        }

        public boolean isNavSelected() {
            return isNavSelected;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            ButtonModel model = getModel();
            Color bg;
            Color fg;

            if (isNavSelected) {
                bg = model.isPressed() ? DARK_BLUE_PRESSED : DARK_BLUE_PRIMARY;
                fg = Color.WHITE;
            } else if (model.isSelected() || model.isPressed()) {
                bg = pressedBg != null ? pressedBg : DARK_BLUE_PRESSED;
                fg = Color.WHITE;
            } else if (model.isRollover()) {
                bg = hoverBg != null ? hoverBg : DARK_BLUE_HOVER;
                fg = (defaultBg.equals(DARK_BLUE_PRIMARY)) ? Color.WHITE : TEXT_PRIMARY;
            } else {
                bg = defaultBg;
                fg = defaultFg;
            }

            // Fill background with rounded corners
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

            // Draw border if defined and not selected/pressed
            if (borderColor != null && !isNavSelected && !model.isPressed() && !model.isSelected()) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
            }

            g2.dispose();

            setForeground(fg);
            super.paintComponent(g);
        }
    }

    public static FlatButton createPrimaryButton(String text) {
        FlatButton btn = new FlatButton(
                text,
                DARK_BLUE_PRIMARY,
                Color.WHITE,
                DARK_BLUE_HOVER,
                DARK_BLUE_PRESSED,
                null
        );
        btn.setFont(FONT_BOLD);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static FlatButton createSecondaryButton(String text) {
        FlatButton btn = new FlatButton(
                text,
                BTN_SECONDARY_BG,
                BTN_SECONDARY_FG,
                new Color(225, 230, 240),
                DARK_BLUE_PRESSED,
                BORDER_LIGHT
        );
        btn.setFont(FONT_REGULAR);
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        return btn;
    }

    public static FlatButton createNavButton(String text) {
        FlatButton btn = new FlatButton(
                text,
                BTN_SECONDARY_BG,
                TEXT_PRIMARY,
                new Color(225, 230, 240),
                DARK_BLUE_PRESSED,
                BORDER_LIGHT
        );
        btn.setFont(FONT_BOLD);
        btn.setPreferredSize(new Dimension(150, 34));
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(24);
        table.setGridColor(BORDER_LIGHT);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(DARK_BLUE_PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(BG_HEADER);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setBorder(new LineBorder(BORDER_LIGHT, 1));
    }
}
