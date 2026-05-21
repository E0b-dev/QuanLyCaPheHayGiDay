package com.e0bpda;

import com.formdev.flatlaf.FlatLightLaf;
import com.e0bpda.ui.LoginForm;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            // Cài đặt giao diện hiện đại
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(() -> {
            // Giả sử bạn đã có LoginForm ở package ui
            new LoginForm().setVisible(true);
        });
    }
}