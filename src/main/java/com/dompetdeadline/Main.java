package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.view.BlueTheme;
import com.dompetdeadline.view.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initDatabase();
        SwingUtilities.invokeLater(() -> {
            BlueTheme.setup();
            new MainFrame().setVisible(true);
        });
    }
}