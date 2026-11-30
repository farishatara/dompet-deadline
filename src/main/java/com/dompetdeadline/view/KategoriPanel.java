package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.service.DompetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KategoriPanel extends JPanel {
    private final DompetService service;
    private final Runnable onDataChanged;
    private final JTextField txtNama = new JTextField(15);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"PENGELUARAN", "PEMASUKAN"});
    private final JButton btnSimpan = BlueTheme.primaryButton("Simpan");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = 0;

    public KategoriPanel(DompetService service, Runnable onDataChanged) {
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
        JLabel title = new JLabel("Kelola Kategori");
        title.setFont(BlueTheme.FONT_SUBTITLE);
        title.setForeground(BlueTheme.BLUE_PRIMARY);
        gbc.gridy = row++; formCard.add(title, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Nama Kategori:"), gbc);
        gbc.gridy = row++; formCard.add(txtNama, gbc);

        gbc.gridy = row++; formCard.add(new JLabel("Jenis:"), gbc);
        gbc.gridy = row++; formCard.add(cbJenis, gbc);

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

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Kategori", "Jenis"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        BlueTheme.styleTable(table);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(BlueTheme.BG_CARD);
        rightPanel.setBorder(BlueTheme.cardBorder());
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanKategori());
        btnReset.addActionListener(e -> resetForm());
        btnHapus.addActionListener(e -> hapusKategori());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                selectedId = (int) tableModel.getValueAt(r, 0);
                txtNama.setText(tableModel.getValueAt(r, 1).toString());
                cbJenis.setSelectedItem(tableModel.getValueAt(r, 2).toString());
            }
        });
    }

    public JButton getDefaultButton() { return btnSimpan; }

    private void simpanKategori() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                service.getRepo().saveKategori(new Kategori(selectedId, nama, (String) cbJenis.getSelectedItem()));
                return null;
            }
            @Override protected void done() {
                resetForm();
                onDataChanged.run();
                JOptionPane.showMessageDialog(KategoriPanel.this, "Kategori berhasil disimpan!");
            }
        }.execute();
    }

    private void hapusKategori() {
        if (selectedId == 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori pada tabel yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus kategori ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int idDel = selectedId;
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    service.getRepo().deleteKategori(idDel);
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
        txtNama.setText("");
        table.clearSelection();
    }

    public void updateData(List<Kategori> list) {
        tableModel.setRowCount(0);
        for (Kategori k : list) {
            tableModel.addRow(new Object[]{k.getId(), k.getNama(), k.getJenis()});
        }
    }
}