package com.dompetdeadline.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.prefs.Preferences;

public class BlueTheme {
    private static final Preferences PREFS = Preferences.userNodeForPackage(BlueTheme.class);
    private static final String KEY_DARK = "dark_mode";

    public static Color BG_MAIN = new Color(0xDAE5FA);
    public static Color BG_CARD = new Color(0xF8FBFF);
    public static Color BLUE_SOFT = new Color(0xDCE9FC);
    public static Color BLUE_BORDER = new Color(0xB9D2F5);
    public static Color BLUE_PRIMARY = new Color(0x1677FF);
    public static Color BLUE_ACCENT = new Color(0x4096FF);
    public static Color DANGER_RED = new Color(0xE05263);
    public static Color TEXT_DARK = new Color(0x10233F);
    public static Color TEXT_MUTED = new Color(0x566E91);

    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_NUMBER = new Font(FONT_FAMILY, Font.BOLD, 24);

    public static boolean isDarkMode() {
        return PREFS.getBoolean(KEY_DARK, false);
    }

    public static void setDarkMode(boolean dark) {
        PREFS.putBoolean(KEY_DARK, dark);
        setup();
    }

    public static void setup() {
        if (isDarkMode()) {
            FlatDarkLaf.setup();
            BG_MAIN = new Color(0x0F1726);
            BG_CARD = new Color(0x172236);
            BLUE_SOFT = new Color(0x20314D);
            BLUE_BORDER = new Color(0x2D456B);
            BLUE_PRIMARY = new Color(0x2B86FF);
            BLUE_ACCENT = new Color(0x5CA4FF);
            DANGER_RED = new Color(0xF06A78);
            TEXT_DARK = new Color(0xE8F1FC);
            TEXT_MUTED = new Color(0x8FA7C7);
        } else {
            FlatLightLaf.setup();
            BG_MAIN = new Color(0xDAE5FA);
            BG_CARD = new Color(0xF8FBFF);
            BLUE_SOFT = new Color(0xDCE9FC);
            BLUE_BORDER = new Color(0xB9D2F5);
            BLUE_PRIMARY = new Color(0x1677FF);
            BLUE_ACCENT = new Color(0x4096FF);
            DANGER_RED = new Color(0xE05263);
            TEXT_DARK = new Color(0x10233F);
            TEXT_MUTED = new Color(0x566E91);
        }

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Panel.background", BG_MAIN);
        UIManager.put("Table.background", BG_CARD);
        UIManager.put("Table.alternateRowColor", isDarkMode() ? new Color(0x1B283F) : new Color(0xF0F6FF));
        UIManager.put("Table.foreground", TEXT_DARK);
        UIManager.put("Table.selectionBackground", BLUE_SOFT);
        UIManager.put("Table.selectionForeground", TEXT_DARK);
        UIManager.put("TableHeader.background", BLUE_SOFT);
        UIManager.put("TableHeader.foreground", TEXT_DARK);
        UIManager.put("Component.focusColor", BLUE_ACCENT);
        UIManager.put("Component.borderColor", BLUE_BORDER);
        UIManager.put("Component.arc", 14);
        UIManager.put("Button.arc", 14);
        UIManager.put("TextComponent.arc", 12);
    }

    public static Border cardBorder() {
        return new CompoundBorder(
                new SoftGlowCardBorder(),
                new EmptyBorder(16, 18, 16, 18)
        );
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color left = hovered ? new Color(0x47E2FF) : new Color(0x28C8FF);
                Color right = hovered ? new Color(0x2986FF) : new Color(0x1677FF);

                GradientPaint gp = new GradientPaint(0, 0, left, getWidth(), getHeight(), right);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(new Color(255, 255, 255, 95));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
                g2.dispose();

                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BLUE_SOFT);
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(BLUE_BORDER, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(FONT_BODY);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_DARK);
        table.setGridColor(new Color(0xEBF3FE));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.setAutoCreateRowSorter(true);
    }

    public static String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(nominal);
    }

    /**
     * Border kartu melengkung dengan bayangan luar saja (tidak menimpa isi paintComponent)
     */
    private static class SoftGlowCardBorder extends AbstractBorder {
        private static final int SHADOW = 5;

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cardW = width - SHADOW;
            int cardH = height - SHADOW;

            // Area dalam kartu dikecualikan agar tidak menimpa grafik kustom
            Area innerCard = new Area(new RoundRectangle2D.Float(x, y, cardW, cardH, 18, 18));

            for (int i = SHADOW; i >= 1; i--) {
                int alpha = isDarkMode() ? (20 - i * 3) : (22 - i * 4);
                g2.setColor(new Color(22, 65, 140, Math.max(alpha, 3)));
                Area shadowRing = new Area(new RoundRectangle2D.Float(x + i / 2f, y + i, cardW, cardH, 18, 18));
                shadowRing.subtract(innerCard);
                g2.fill(shadowRing);
            }

            // Garis tepi biru lembut
            g2.setColor(BLUE_BORDER);
            g2.drawRoundRect(x, y, cardW - 1, cardH - 1, 18, 18);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, SHADOW + 2, SHADOW + 2);
        }
    }
}