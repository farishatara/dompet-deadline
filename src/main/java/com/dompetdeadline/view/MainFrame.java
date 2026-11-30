package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.DompetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MainFrame extends JFrame {
    private static final int ICON_DASHBOARD = 0;
    private static final int ICON_TRANSAKSI = 1;
    private static final int ICON_TUGAS = 2;
    private static final int ICON_KATEGORI = 3;

    private final DompetService service = new DompetService();
    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;
    private final KategoriPanel kategoriPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final List<RailNavButton> navButtons = new ArrayList<>();

    private final JLabel lblPageTitle = new JLabel("Dashboard");

    private final Set<Integer> sudahDinotifikasi = new HashSet<>();
    private List<Tugas> cachedTugas = new ArrayList<>();
    private javax.swing.Timer reminderTimer;

    public MainFrame() {
        setTitle("Dompet Deadline — Keuangan & Tenggat Mahasiswa");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1080, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        DotGridCanvas rootCanvas = new DotGridCanvas();
        rootCanvas.setLayout(new BorderLayout(18, 0));
        rootCanvas.setBorder(new EmptyBorder(18, 18, 18, 22));
        setContentPane(rootCanvas);

        JPanel railWrapper = new JPanel(new GridBagLayout());
        railWrapper.setOpaque(false);

        FloatingRailPanel floatingRail = new FloatingRailPanel();
        floatingRail.setLayout(new BoxLayout(floatingRail, BoxLayout.Y_AXIS));
        floatingRail.setBorder(new EmptyBorder(18, 12, 18, 12));
        floatingRail.setPreferredSize(new Dimension(122, 540));

        dashboardPanel = new DashboardPanel(this::refreshAllData);
        transaksiPanel = new TransaksiPanel(service, this::refreshAllData);
        tugasPanel = new TugasPanel(service, this::refreshAllData);
        kategoriPanel = new KategoriPanel(service, this::refreshAllData);

        dashboardPanel.setOpaque(false);
        transaksiPanel.setOpaque(false);
        tugasPanel.setOpaque(false);
        kategoriPanel.setOpaque(false);

        contentArea.setOpaque(false);
        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(transaksiPanel, "TRANSAKSI");
        contentArea.add(tugasPanel, "TUGAS");
        contentArea.add(kategoriPanel, "KATEGORI");

        addRailItem(floatingRail, "DASHBOARD", ICON_DASHBOARD, "Dashboard", null);
        floatingRail.add(Box.createVerticalStrut(12));
        addRailItem(floatingRail, "TRANSAKSI", ICON_TRANSAKSI, "Transaksi", transaksiPanel.getDefaultButton());
        floatingRail.add(Box.createVerticalStrut(12));
        addRailItem(floatingRail, "TUGAS", ICON_TUGAS, "Tugas", tugasPanel.getDefaultButton());
        floatingRail.add(Box.createVerticalStrut(12));
        addRailItem(floatingRail, "KATEGORI", ICON_KATEGORI, "Kategori", kategoriPanel.getDefaultButton());
        floatingRail.add(Box.createVerticalGlue());

        railWrapper.add(floatingRail);
        rootCanvas.add(railWrapper, BorderLayout.WEST);

        JPanel rightArea = new JPanel(new BorderLayout(0, 12));
        rightArea.setOpaque(false);

        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(2, 6, 4, 6));

        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        leftHeader.setOpaque(false);
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblPageTitle.setForeground(BlueTheme.TEXT_DARK);
        leftHeader.add(lblPageTitle);

        ThemeSwitchPill themeSwitch = new ThemeSwitchPill();
        themeSwitch.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                gantiTema();
            }
        });
        leftHeader.add(themeSwitch);

        JPanel brandRight = new JPanel();
        brandRight.setLayout(new BoxLayout(brandRight, BoxLayout.Y_AXIS));
        brandRight.setOpaque(false);

        JLabel lblBrand = new JLabel("DOMPET DEADLINE");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(BlueTheme.TEXT_DARK);
        lblBrand.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel lblBadge = new JLabel("  STUDENT PLANNER  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x5282D8));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadge.setForeground(Color.WHITE);
        lblBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
        lblBadge.setAlignmentX(Component.RIGHT_ALIGNMENT);

        brandRight.add(lblBrand);
        brandRight.add(Box.createVerticalStrut(4));
        brandRight.add(lblBadge);

        topBar.add(leftHeader, BorderLayout.WEST);
        topBar.add(brandRight, BorderLayout.EAST);

        rightArea.add(topBar, BorderLayout.NORTH);
        rightArea.add(contentArea, BorderLayout.CENTER);

        rootCanvas.add(rightArea, BorderLayout.CENTER);

        if (!navButtons.isEmpty()) {
            navButtons.get(0).setActive(true);
        }

        refreshAllData();
        mulaiTimerPengingat();
    }

    private void addRailItem(JPanel rail, String label, int iconType, String pageTitle, JButton defaultBtn) {
        RailNavButton btn = new RailNavButton(label, iconType);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(98, 86));
        btn.setPreferredSize(new Dimension(98, 86));
        btn.addActionListener(e -> {
            for (RailNavButton nb : navButtons) {
                nb.setActive(false);
            }
            btn.setActive(true);
            cardLayout.show(contentArea, label);
            lblPageTitle.setText(pageTitle);
            getRootPane().setDefaultButton(defaultBtn);
        });
        navButtons.add(btn);
        rail.add(btn);
    }

    private static class DotGridCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(BlueTheme.BG_MAIN);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(BlueTheme.isDarkMode() ? new Color(0x1E2D47) : new Color(0xB4C7EE));
            int step = 20;
            for (int x = 12; x < getWidth(); x += step) {
                for (int y = 12; y < getHeight(); y += step) {
                    g2.fillOval(x, y, 2, 2);
                }
            }
            g2.dispose();
        }
    }

    private static class FloatingRailPanel extends JPanel {
        public FloatingRailPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight() - 6;

            for (int i = 5; i >= 1; i--) {
                g2.setColor(new Color(18, 42, 92, 26 - i * 4));
                g2.fillRoundRect(i, i + 1, w, h, 32, 32);
            }

            Color top = BlueTheme.isDarkMode() ? new Color(0x1E2D4A) : new Color(0x5B7CB8);
            Color bot = BlueTheme.isDarkMode() ? new Color(0x141F35) : new Color(0x3D5B94);
            GradientPaint gp = new GradientPaint(0, 0, top, 0, h, bot);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 32, 32);

            g2.setColor(new Color(255, 255, 255, 55));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 32, 32);
            g2.dispose();
        }
    }

    private static class RailNavButton extends JButton {
        private final String labelText;
        private final int iconType;
        private boolean active = false;

        public RailNavButton(String labelText, int iconType) {
            this.labelText = labelText;
            this.iconType = iconType;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight();

            if (active) {
                g2.setColor(new Color(40, 225, 255, 65));
                g2.fillRoundRect(0, 0, w, h, 24, 24);

                GradientPaint gp = new GradientPaint(0, 0, new Color(0x4CF2FF), 0, h, new Color(0x18B6F6));
                g2.setPaint(gp);
                g2.fillRoundRect(3, 3, w - 6, h - 6, 20, 20);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 32));
                g2.fillRoundRect(3, 3, w - 6, h - 6, 20, 20);
            }

            Color fg = active ? new Color(0x09223B) : new Color(0xEDF4FF);
            g2.setColor(fg);
            g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int cx = w / 2;
            int cy = 30;
            switch (iconType) {
                case ICON_DASHBOARD:
                    g2.drawPolyline(new int[]{cx - 11, cx - 4, cx + 2, cx + 11}, new int[]{cy + 6, cy - 2, cy + 3, cy - 7}, 4);
                    g2.drawPolyline(new int[]{cx + 6, cx + 11, cx + 11}, new int[]{cy - 7, cy - 7, cy - 2}, 3);
                    break;
                case ICON_TRANSAKSI:
                    g2.drawRoundRect(cx - 11, cy - 8, 22, 16, 5, 5);
                    g2.drawLine(cx - 11, cy - 2, cx + 11, cy - 2);
                    g2.fillOval(cx + 4, cy + 2, 3, 3);
                    break;
                case ICON_TUGAS:
                    g2.drawRoundRect(cx - 9, cy - 10, 18, 20, 4, 4);
                    g2.drawPolyline(new int[]{cx - 4, cx - 1, cx + 5}, new int[]{cy, cy + 3, cy - 4}, 3);
                    break;
                case ICON_KATEGORI:
                    g2.drawRoundRect(cx - 10, cy - 9, 8, 8, 3, 3);
                    g2.drawRoundRect(cx + 2, cy - 9, 8, 8, 3, 3);
                    g2.drawRoundRect(cx - 10, cy + 2, 8, 8, 3, 3);
                    g2.drawRoundRect(cx + 2, cy + 2, 8, 8, 3, 3);
                    break;
                default:
                    break;
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(labelText)) / 2;
            g2.drawString(labelText, tx, 64);

            g2.dispose();
        }
    }

    private static class ThemeSwitchPill extends JPanel {
        public ThemeSwitchPill() {
            setOpaque(false);
            setPreferredSize(new Dimension(164, 34));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean dark = BlueTheme.isDarkMode();
            g2.setColor(dark ? new Color(0x1E2D4A) : new Color(0xC5D7F7));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 34, 34);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(BlueTheme.TEXT_DARK);
            g2.drawString(dark ? "MODE TERANG" : "MODE GELAP", 16, 21);

            int trackX = getWidth() - 48;
            g2.setColor(dark ? new Color(0x28C8FF) : new Color(0x5275B5));
            g2.fillRoundRect(trackX, 6, 40, 22, 22, 22);

            g2.setColor(Color.WHITE);
            int knobX = dark ? (trackX + 20) : (trackX + 3);
            g2.fillOval(knobX, 8, 18, 18);

            g2.dispose();
        }
    }

    private void gantiTema() {
        BlueTheme.setDarkMode(!BlueTheme.isDarkMode());
        if (reminderTimer != null) {
            reminderTimer.stop();
        }
        MainFrame baru = new MainFrame();
        baru.setExtendedState(this.getExtendedState());
        baru.setVisible(true);
        dispose();
    }

    private void refreshAllData() {
        new SwingWorker<Void, Void>() {
            List<Kategori> katList;
            List<Tugas> tgsList;
            List<Transaksi> trList;

            @Override
            protected Void doInBackground() throws Exception {
                katList = service.getRepo().findAllKategori();
                tgsList = service.getRepo().findAllTugas();
                trList = service.getRepo().findAllTransaksi();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cachedTugas = tgsList;
                    Map<Integer, Kategori> katMap = new HashMap<>();
                    for (Kategori k : katList) {
                        katMap.put(k.getId(), k);
                    }

                    Map<Integer, Tugas> tgsMap = new HashMap<>();
                    for (Tugas t : tgsList) {
                        tgsMap.put(t.getId(), t);
                    }

                    dashboardPanel.updateData(service, tgsList, trList, katMap);
                    transaksiPanel.updateData(katList, tgsList, trList, katMap, tgsMap);
                    tugasPanel.updateData(tgsList, trList, katMap);
                    kategoriPanel.updateData(katList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void mulaiTimerPengingat() {
        reminderTimer = new javax.swing.Timer(30_000, e -> cekTenggatMendesak());
        reminderTimer.setInitialDelay(3_000);
        reminderTimer.start();
    }

    private void cekTenggatMendesak() {
        List<Tugas> mendesak = service.getTugasMendesak24Jam(cachedTugas, LocalDateTime.now());
        for (Tugas t : mendesak) {
            if (!sudahDinotifikasi.contains(t.getId())) {
                sudahDinotifikasi.add(t.getId());
                kirimNotifikasi("Pengingat Tenggat < 24 Jam!", t.getJudul() + " (" + t.getMataKuliah() + ")");
            }
        }
    }

    private void kirimNotifikasi(String judul, String pesan) {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                Image img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = (Graphics2D) img.getGraphics();
                g2.setColor(BlueTheme.BLUE_PRIMARY);
                g2.fillOval(0, 0, 16, 16);
                g2.dispose();

                TrayIcon icon = new TrayIcon(img, "Dompet Deadline");
                icon.setImageAutoSize(true);
                tray.add(icon);
                icon.displayMessage(judul, pesan, TrayIcon.MessageType.WARNING);
                return;
            } catch (Exception ignored) {
            }
        }
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.WARNING_MESSAGE);
    }
}