package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.service.DompetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class TugasPanel extends JPanel {
    private final DompetService service;
    private final Runnable onDataChanged;

    private final JTextField txtJudul = new JTextField(15);
    private final JTextField txtMatkul = new JTextField(15);
    private final JTextField txtTenggat = new JTextField("2026-12-05 23:59", 15);
    private final JComboBox<String> cbPrioritas = new JComboBox<>(new String[]{"TINGGI", "SEDANG", "RENDAH"});
    private final JCheckBox chkSelesai = new JCheckBox("Sudah Selesai");
    private final JButton btnSimpan = BlueTheme.primaryButton("Simpan");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = 0;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public TugasPanel(DompetService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(14, 14));
        setBackground(BlueTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BlueTheme.BG_CARD);
        formCard.setBorder(BlueTheme.cardBorder());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        int row = 0;
        JLabel title = new JLabel("Form Tugas Kuliah");
        title.setFont(BlueTheme.FONT_SUBTITLE);
        title.setForeground(BlueTheme.BLUE_PRIMARY);
        gbc.gridy = row++; formCard.add(title, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridy = row++; formCard.add(txtJudul, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Mata Kuliah:"), gbc);
        gbc.gridy = row++; formCard.add(txtMatkul, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Tenggat (YYYY-MM-DD HH:mm):"), gbc);
        gbc.gridy = row++; formCard.add(txtTenggat, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Prioritas:"), gbc);
        gbc.gridy = row++; formCard.add(cbPrioritas, gbc);

        chkSelesai.setBackground(BlueTheme.BG_CARD);
        gbc.gridy = row++; formCard.add(chkSelesai, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setBackground(BlueTheme.BG_CARD);
        JButton btnReset = BlueTheme.secondaryButton("Reset");
        JButton btnHapus = BlueTheme.secondaryButton("Hapus");
        btnHapus.setForeground(BlueTheme.DANGER_RED);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnReset);
        btnPanel.add(btnHapus);

        gbc.gridy = row; gbc.insets = new Insets(12, 4, 4, 4);
        formCard.add(btnPanel, gbc);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(BlueTheme.BG_CARD);
        rightPanel.setBorder(BlueTheme.cardBorder());

        JPanel topRight = new JPanel(new BorderLayout());
        topRight.setBackground(BlueTheme.BG_CARD);
        JLabel lblDaftar = new JLabel("Daftar Tugas & Total Pengeluaran per Tugas");
        lblDaftar.setFont(BlueTheme.FONT_SUBTITLE);
        JButton btnSelesaiCepat = BlueTheme.secondaryButton("Tandai Selesai");
        topRight.add(lblDaftar, BorderLayout.WEST);
        topRight.add(btnSelesaiCepat, BorderLayout.EAST);

        String[] cols = {"ID", "Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        BlueTheme.styleTable(table);

        rightPanel.add(topRight, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanTugas());
        btnReset.addActionListener(e -> resetForm());
        btnHapus.addActionListener(e -> hapusTugas());
        btnSelesaiCepat.addActionListener(e -> {
            if (selectedId == 0) {
                JOptionPane.showMessageDialog(this, "Pilih tugas di tabel terlebih dahulu.");
                return;
            }
            chkSelesai.setSelected(true);
            simpanTugas();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                selectedId = (int) tableModel.getValueAt(r, 0);
                txtJudul.setText(tableModel.getValueAt(r, 1).toString());
                txtMatkul.setText(tableModel.getValueAt(r, 2).toString());
                txtTenggat.setText(tableModel.getValueAt(r, 3).toString());
                cbPrioritas.setSelectedItem(tableModel.getValueAt(r, 4).toString());
                chkSelesai.setSelected("Selesai".equals(tableModel.getValueAt(r, 5).toString()));
            }
        });
    }

    public JButton getDefaultButton() { return btnSimpan; }

    private void simpanTugas() {
        String judul = txtJudul.getText().trim();
        String matkul = txtMatkul.getText().trim();
        if (judul.isEmpty() || matkul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tugas dan mata kuliah tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDateTime tenggat = LocalDateTime.parse(txtTenggat.getText().trim(), FMT);
            Tugas t = new Tugas(selectedId, judul, matkul, tenggat, (String) cbPrioritas.getSelectedItem(), chkSelesai.isSelected());
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    service.getRepo().saveTugas(t);
                    return null;
                }
                @Override protected void done() {
                    resetForm();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TugasPanel.this, "Data tugas berhasil disimpan!");
                }
            }.execute();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tenggat salah. Gunakan YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTugas() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pada tabel yang ingin dihapus.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus tugas ini? Transaksi terkait akan tetap ada sebagai transaksi umum.", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            int idDel = selectedId;
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    service.getRepo().deleteTugas(idDel);
                    return null;
                }
                @Override protected void done() {
                    resetForm();
                    onDataChanged.run();
                }
            }.execute();
        }
    }

    private void resetForm() {
        selectedId = 0;
        txtJudul.setText("");
        txtMatkul.setText("");
        chkSelesai.setSelected(false);
        table.clearSelection();
    }

    public void updateData(List<Tugas> tugasList, List<Transaksi> transaksiList, Map<Integer, Kategori> katMap) {
        tableModel.setRowCount(0);
        for (Tugas t : tugasList) {
            long totalBiaya = service.hitungBiayaTugas(t.getId(), transaksiList, katMap);
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getJudul(),
                    t.getMataKuliah(),
                    t.getTenggat().format(FMT),
                    t.getPrioritas(),
                    t.isSelesai() ? "Selesai" : "Belum Selesai",
                    BlueTheme.formatRupiah(totalBiaya)
            });
        }
    }
}