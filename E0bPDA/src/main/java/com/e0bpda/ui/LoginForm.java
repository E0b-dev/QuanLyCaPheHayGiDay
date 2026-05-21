package com.e0bpda.ui;


import com.formdev.flatlaf.FlatClientProperties;
import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.UserDTO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    // Màu sắc chủ đạo
    private final Color PRIMARY_COLOR = new Color(44, 62, 80); // Xanh sẫm
    private final Color ACCENT_COLOR = new Color(26, 188, 156);  // Xanh ngọc (Nút bấm)

    public LoginForm() {
        initComponents();
        setAppLogo();
        setTitle("E0b PDA - Đăng nhập hệ thống");
        setSize(400, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initComponents() {
        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(Color.WHITE);

        // --- 1. Header Section (Logo/Title) ---
        JPanel pnlHeader = new JPanel(new GridBagLayout());
        pnlHeader.setBackground(PRIMARY_COLOR);
        pnlHeader.setPreferredSize(new Dimension(400, 150));

        JLabel lblLogo = new JLabel("E0b PDA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblLogo.setForeground(Color.WHITE);
        pnlHeader.add(lblLogo);

        // --- 2. Body Section (Form) ---
        JPanel pnlBody = new JPanel(new GridBagLayout());
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;

        // Label hướng dẫn
        JLabel lblHint = new JLabel("Đăng nhập để bắt đầu ca làm việc");
        lblHint.setForeground(Color.GRAY);
        gbc.gridy = 0;
        pnlBody.add(lblHint, gbc);

        // Username
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(0, 45));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tên đăng nhập");
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #f5f6f7");
        gbc.gridy = 1;
        pnlBody.add(txtUsername, gbc);

        // Password
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 45));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #f5f6f7; showRevealButton: true");
        gbc.gridy = 2;
        pnlBody.add(txtPassword, gbc);

        // Login Button
        btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setPreferredSize(new Dimension(0, 50));
        btnLogin.setBackground(ACCENT_COLOR);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 0");

        btnLogin.addActionListener(this::handleLogin);
        gbc.gridy = 3;
        gbc.insets = new Insets(30, 0, 10, 0);
        pnlBody.add(btnLogin, gbc);

        pnlMain.add(pnlHeader, BorderLayout.NORTH);
        pnlMain.add(pnlBody, BorderLayout.CENTER);
        add(pnlMain);

        // Enter key to login
        getRootPane().setDefaultButton(btnLogin);
    }

    // Khai báo client trong LoginForm
    private final OrderClient orderClient = new OrderClient();

    private void handleLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tài khoản và mật khẩu!");
            return;
        }

        // Gọi API qua OrderClient
        UserDTO user = orderClient.login(username, password);

        if (user != null) {
            // Đăng nhập thành công
            // 1. Lưu thông tin nhân viên vào Session để dùng cho việc tính doanh thu sau này
            // SessionManager.currentUser = user;

            JOptionPane.showMessageDialog(this, "Chào mừng nhân viên: " + user.getfullname());

            // 2. Mở màn hình Sơ đồ bàn
            // new TableMapForm().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void setAppLogo() {
        try {
            // Thay đổi "/icons/logo.png" thành đường dẫn đúng tới file ảnh của bạn
            java.net.URL iconURL = getClass().getResource("/icons/logo.png");
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                this.setIconImage(icon.getImage()); // Set logo cho Window/Taskbar
            } else {
                System.err.println("Không tìm thấy file logo!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}