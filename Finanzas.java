package com.mycompany.finanzas;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;

public class Finanzas {
    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup();
            UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        } catch (Exception e) {
            // Fallback si FlatLaf no está disponible
        }
        SwingUtilities.invokeLater(() -> {
            VistaFinanzas vista = new VistaFinanzas();
            vista.setLocationRelativeTo(null);
            vista.setVisible(true);
        });
    }
}
