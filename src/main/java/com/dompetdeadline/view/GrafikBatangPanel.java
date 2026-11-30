package com.dompetdeadline.view;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class GrafikBatangPanel extends JPanel {
    private Map<String, Long> data = new LinkedHashMap<>();

    private static final Color[] BAR_COLORS = {
            new Color(0x0E2A4D), // Deep Midnight Navy
            new Color(0x165B8E), // Ocean Blue
            new Color(0x196F7E), // Deep Teal
            new Color(0x278B6E), // Seafoam Emerald
            new Color(0x3CA56A)  // Fresh Leaf Green
    };

    public GrafikBatangPanel() {
        setOpaque(false);
        setBorder(BlueTheme.cardBorder());
        setPreferredSize(new Dimension(600, 270));
    }

    public void setData(Map<String, Long> data) {
        this.data = data != null ? data : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gambar latar kartu membulat di belakang grafik
        g2.setColor(BlueTheme.BG_CARD);
        g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 18, 18);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 78;
        int padRight = 28;
        int padTop = 46;
        int padBottom = 50;

        g2.setColor(BlueTheme.TEXT_DARK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString("PENGELUARAN PER KATEGORI", 18, 26);

        if (data.isEmpty()) {
            g2.setColor(BlueTheme.TEXT_MUTED);
            g2.setFont(BlueTheme.FONT_BODY);
            String msg = "Belum ada data pengeluaran pada bulan yang dipilih.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2 + 8);
            g2.dispose();
            return;
        }

        int chartW = w - padLeft - padRight;
        int chartH = h - padTop - padBottom;
        long maxVal = 1L;
        for (Long v : data.values()) {
            if (v > maxVal) maxVal = v;
        }

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i <= 4; i++) {
            int y = padTop + chartH - (i * chartH / 4);
            long tickVal = maxVal * i / 4;

            g2.setColor(BlueTheme.BLUE_SOFT);
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            g2.setColor(BlueTheme.TEXT_MUTED);
            String labelY = "Rp" + (tickVal / 1000) + "rb";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(labelY, padLeft - fm.stringWidth(labelY) - 10, y + 4);
        }

        g2.setColor(BlueTheme.BLUE_BORDER);
        g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

        int count = data.size();
        int slotW = chartW / count;
        int barW = Math.min(60, Math.max(24, slotW - 22));

        int idx = 0;
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            long val = entry.getValue();
            int barH = Math.max(6, (int) ((double) val / maxVal * chartH));
            int x = padLeft + idx * slotW + (slotW - barW) / 2;
            int y = padTop + chartH - barH;

            Color baseColor = BAR_COLORS[idx % BAR_COLORS.length];
            Color topColor = baseColor.brighter();
            GradientPaint gp = new GradientPaint(x, y, topColor, x, y + barH, baseColor);
            g2.setPaint(gp);
            g2.fillRoundRect(x, y, barW, barH, 12, 12);

            g2.setColor(BlueTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String valStr = (val / 1000) + "k";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(valStr, x + (barW - fm.stringWidth(valStr)) / 2, y - 6);

            String kat = entry.getKey();
            if (kat.length() > 13) kat = kat.substring(0, 11) + "..";
            g2.setColor(BlueTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fmKat = g2.getFontMetrics();
            g2.drawString(kat, x + (barW - fmKat.stringWidth(kat)) / 2, padTop + chartH + 20);

            idx++;
        }
        g2.dispose();
    }
}