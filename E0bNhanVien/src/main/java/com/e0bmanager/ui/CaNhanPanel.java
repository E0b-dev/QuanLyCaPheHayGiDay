package com.e0bmanager.ui;

import com.e0bmanager.client.StaffApiClient;
import com.e0bmanager.dto.AccountDTO;
import com.formdev.flatlaf.FlatClientProperties;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

/**
 * Panel Cá Nhân cho app Nhân Viên (E0bNhanVien).
 * Thiết kế tương đương CaNhanPanel của E0bManagerTwo:
 *   - Sidebar: avatar tròn + 3 nút điều hướng
 *   - Card INFO: hiển thị đầy đủ thông tin tài khoản
 *   - Card SECURITY: đổi avatar + đổi mật khẩu
 */
public class CaNhanPanel extends JPanel {

    // ── Màu sắc theo theme tím của E0bNhanVien ──────────────────────────────
    private static final Color BG           = new Color(245, 246, 250);
    private static final Color SIDEBAR_BG   = new Color(236, 240, 241);
    private static final Color PURPLE_DARK  = new Color(88,  61, 172);
    private static final Color PURPLE_LIGHT = new Color(130, 90, 230);
    private static final Color WHITE        = Color.WHITE;
    private static final Color TEXT_DARK    = new Color(22,  27,  46);
    private static final Color TEXT_GRAY    = new Color(120, 130, 150);
    private static final Color RED          = new Color(239, 68,  68);
    private static final Color GREEN        = new Color(16, 185, 129);

    // ── Tên các card ────────────────────────────────────────────────────────
    private static final String CARD_INFO     = "INFO";
    private static final String CARD_SECURITY = "SECURITY";

    // ── State ────────────────────────────────────────────────────────────────
    private final AccountDTO account;
    private final StaffApiClient apiClient = new StaffApiClient();
    private String currentAvatarBase64;

    // ── Components thông tin ────────────────────────────────────────────────
    private CircleAvatarLabel lblAvatar;
    private JLabel lblIdValue, lblUserValue, lblFullNameValue,
            lblRoleValue, lblEmailValue;

    // ── Components bảo mật ──────────────────────────────────────────────────
    private JPasswordField txtOldPass, txtNewPass, txtConfirmPass;

    // ── CardLayout ──────────────────────────────────────────────────────────
    private CardLayout cardLayout;
    private JPanel     pnlCards;

    // ── Constructor ─────────────────────────────────────────────────────────
    public CaNhanPanel(AccountDTO account) {
        this.account = account;
        initComponents();
        loadData();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════════════

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Tiêu đề trang
        JLabel lblTitle = new JLabel("HỒ SƠ CÁ NHÂN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(TEXT_DARK);
        add(lblTitle, BorderLayout.NORTH);

        // Layout 2 cột: sidebar trái + nội dung phải
        JPanel pnlMain = new JPanel(new BorderLayout(30, 0));
        pnlMain.setOpaque(false);
        pnlMain.add(buildSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        pnlCards   = new JPanel(cardLayout);
        pnlCards.setOpaque(false);
        pnlCards.add(buildInfoPanel(),     CARD_INFO);
        pnlCards.add(buildSecurityPanel(), CARD_SECURITY);
        cardLayout.show(pnlCards, CARD_INFO);

        pnlMain.add(pnlCards, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(pnlMain);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel pnl = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SIDEBAR_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
            }
        };
        pnl.setOpaque(false);
        pnl.setPreferredSize(new Dimension(240, 550));
        pnl.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));

        // Avatar tròn
        lblAvatar = new CircleAvatarLabel(account);
        lblAvatar.setPreferredSize(new Dimension(150, 150));
        lblAvatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblAvatar.setToolTipText("Click để phóng to ảnh");
        lblAvatar.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showLargeAvatar(); }
        });

        // Tên + role
        JLabel lblName = new JLabel(account.getFullname() != null ? account.getFullname() : account.getUsername());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(TEXT_DARK);

        JLabel lblRoleBadge = new JLabel(account.getRole() != null ? account.getRole() : "Nhân viên");
        lblRoleBadge.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRoleBadge.setForeground(PURPLE_DARK);

        // Nút điều hướng
        JButton btnInfo     = createSidebarBtn("👤  Thông tin chung");
        JButton btnSecurity = createSidebarBtn("🔐  Bảo mật & Ảnh");
        JButton btnLogout   = createSidebarBtn("🚪  Đăng xuất");
        btnLogout.setForeground(RED);

        btnInfo.addActionListener(e     -> cardLayout.show(pnlCards, CARD_INFO));
        btnSecurity.addActionListener(e -> cardLayout.show(pnlCards, CARD_SECURITY));
        btnLogout.addActionListener(e   -> handleLogout());

        pnl.add(Box.createVerticalStrut(10));
        pnl.add(lblAvatar);
        pnl.add(Box.createVerticalStrut(8));
        pnl.add(lblName);
        pnl.add(lblRoleBadge);
        pnl.add(Box.createVerticalStrut(10));
        pnl.add(btnInfo);
        pnl.add(new JSeparator(SwingConstants.HORIZONTAL));
        pnl.add(btnSecurity);
        pnl.add(new JSeparator(SwingConstants.HORIZONTAL));
        pnl.add(btnLogout);
        return pnl;
    }

    // ── Card thông tin ───────────────────────────────────────────────────────
    private JPanel buildInfoPanel() {
        JPanel pnl = new JPanel(new BorderLayout(0, 24));
        pnl.setBackground(WHITE);
        pnl.setBorder(new EmptyBorder(32, 40, 32, 40));
        pnl.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        // Header
        JLabel lblTitle = new JLabel("Chi tiết tài khoản");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(PURPLE_DARK);
        pnl.add(lblTitle, BorderLayout.NORTH);

        // Lưới thông tin
        JPanel grid = new JPanel(new GridLayout(5, 2, 10, 22));
        grid.setOpaque(false);

        grid.add(infoLabel("ID tài khoản:"));
        lblIdValue       = valueLabel("---"); grid.add(lblIdValue);

        grid.add(infoLabel("Tên đăng nhập:"));
        lblUserValue     = valueLabel("---"); grid.add(lblUserValue);

        grid.add(infoLabel("Họ và tên:"));
        lblFullNameValue = valueLabel("---"); grid.add(lblFullNameValue);

        grid.add(infoLabel("Vai trò:"));
        lblRoleValue     = valueLabel("---"); grid.add(lblRoleValue);

        grid.add(infoLabel("Email:"));
        lblEmailValue    = valueLabel("---"); grid.add(lblEmailValue);

        pnl.add(grid, BorderLayout.CENTER);

        // Ghi chú nhỏ
        JLabel note = new JLabel("Liên hệ quản lý để cập nhật thông tin cá nhân.");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        note.setForeground(TEXT_GRAY);
        pnl.add(note, BorderLayout.SOUTH);

        return pnl;
    }

    // ── Card bảo mật ─────────────────────────────────────────────────────────
    private JPanel buildSecurityPanel() {
        JPanel pnl = new JPanel(new BorderLayout(0, 20));
        pnl.setBackground(WHITE);
        pnl.setBorder(new EmptyBorder(32, 40, 32, 40));
        pnl.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        // Header
        JLabel lblTitle = new JLabel("Cập nhật bảo mật & Ảnh đại diện");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(231, 76, 60));
        pnl.add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Nút chọn ảnh
        JButton btnUpload = new JButton("📁  Chọn ảnh đại diện mới");
        btnUpload.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnUpload.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; background: #EDE9FE; foreground: #583DAC; borderWidth: 0; focusWidth: 0;");
        btnUpload.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUpload.setAlignmentX(LEFT_ALIGNMENT);
        btnUpload.addActionListener(e -> chooseNewAvatar());

        // Fields mật khẩu
        txtOldPass     = createPassField("🔒  Mật khẩu hiện tại");
        txtNewPass     = createPassField("🆕  Mật khẩu mới (tối thiểu 6 ký tự)");
        txtConfirmPass = createPassField("✅  Nhập lại mật khẩu mới");

        // Nút lưu
        JButton btnSave = new JButton("Lưu thay đổi");
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSave.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #27ae60; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0;");
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setAlignmentX(LEFT_ALIGNMENT);
        btnSave.addActionListener(e -> handleSave(btnSave));

        form.add(btnUpload);
        form.add(Box.createVerticalStrut(20));
        form.add(fieldPanel("Mật khẩu hiện tại", txtOldPass));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldPanel("Mật khẩu mới", txtNewPass));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldPanel("Xác nhận mật khẩu mới", txtConfirmPass));
        form.add(Box.createVerticalStrut(24));
        form.add(btnSave);

        pnl.add(form, BorderLayout.CENTER);
        return pnl;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  LOGIC
    // ════════════════════════════════════════════════════════════════════════

    /** Điền dữ liệu từ account vào các label */
    private void loadData() {
        lblIdValue.setText("ACC-" + account.getId());
        lblUserValue.setText(account.getUsername());
        lblFullNameValue.setText(account.getFullname() != null ? account.getFullname() : "Chưa cập nhật");
        lblRoleValue.setText(account.getRole()     != null ? account.getRole()     : "Nhân viên");
        lblEmailValue.setText(account.getEmail()   != null ? account.getEmail()    : "Chưa cập nhật");

        // Load avatar nếu có (sẽ bổ sung sau khi server hỗ trợ trả về avatar cho account)
        if (currentAvatarBase64 != null && !currentAvatarBase64.isEmpty()) {
            lblAvatar.setAvatarBase64(currentAvatarBase64);
        }
        lblAvatar.repaint();
    }

    /** Chọn ảnh từ máy, encode base64, hiện lên sidebar */
    private void chooseNewAvatar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Ảnh (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                byte[] bytes = Files.readAllBytes(file.toPath());
                currentAvatarBase64 = Base64.getEncoder().encodeToString(bytes);
                lblAvatar.setAvatarBase64(currentAvatarBase64);
                lblAvatar.repaint();
                JOptionPane.showMessageDialog(this,
                        "Đã chọn ảnh! Nhấn \"Lưu thay đổi\" để hoàn tất.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi đọc file ảnh: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Lưu: đổi avatar và/hoặc mật khẩu */
    private void handleSave(JButton btnSave) {
        String oldPass  = new String(txtOldPass.getPassword());
        String newPass  = new String(txtNewPass.getPassword());
        String confirm  = new String(txtConfirmPass.getPassword());

        boolean hasAvatar   = currentAvatarBase64 != null && !currentAvatarBase64.isEmpty();
        boolean hasPassword = !newPass.isEmpty();

        // Validate
        if (!hasAvatar && !hasPassword) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có thay đổi nào để lưu.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (hasPassword) {
            if (oldPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu hiện tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.length() < 6) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 6 ký tự!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!newPass.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                txtConfirmPass.requestFocus();
                return;
            }
        }

        btnSave.setEnabled(false);
        btnSave.setText("Đang xử lý...");

        final String finalNewPass = hasPassword ? newPass : null;
        final String finalOldPass = oldPass;
        final boolean doPass      = hasPassword;
        final boolean doAvatar    = hasAvatar;

        new Thread(() -> {
            try {
                // Bước 1: Xác minh mật khẩu cũ nếu đổi MK
                if (doPass) {
                    boolean valid = apiClient.xacMinhMatKhau(account.getUsername(), finalOldPass);
                    if (!valid) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                            resetBtn(btnSave);
                        });
                        return;
                    }
                    apiClient.doiMatKhau(Long.valueOf(account.getId()), finalNewPass);
                }

                // Bước 2: Cập nhật avatar nếu có
                if (doAvatar) {
                    apiClient.capNhatAvatar(Long.valueOf(account.getId()), currentAvatarBase64);
                }

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "✅  Cập nhật thành công!" + (doPass ? "\nVui lòng đăng nhập lại nếu đổi mật khẩu." : ""),
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    // Xóa các trường mật khẩu
                    txtOldPass.setText(""); txtNewPass.setText(""); txtConfirmPass.setText("");
                    resetBtn(btnSave);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                    resetBtn(btnSave);
                });
            }
        }).start();
    }

    private void handleLogout() {
        int opt = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
            SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
        }
    }

    private void showLargeAvatar() {
        if (currentAvatarBase64 == null) {
            JOptionPane.showMessageDialog(this, "Chưa có ảnh đại diện.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JDialog dial = new JDialog((Frame) null, "Ảnh đại diện", true);
        ImageIcon icon = decodeBase64ToIcon(currentAvatarBase64, 400, 400);
        if (icon != null) dial.add(new JLabel(icon));
        dial.pack();
        dial.setLocationRelativeTo(this);
        dial.setVisible(true);
    }

    private void resetBtn(JButton btn) {
        btn.setEnabled(true);
        btn.setText("Lưu thay đổi");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private ImageIcon decodeBase64ToIcon(String base64, int w, int h) {
        try {
            byte[] b = Base64.getDecoder().decode(base64);
            return new ImageIcon(ImageIO.read(new ByteArrayInputStream(b))
                    .getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) { return null; }
    }

    private JLabel infoLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(TEXT_GRAY);
        return l;
    }

    private JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEXT_DARK);
        return l;
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(TEXT_DARK);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 44));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }

    private JPasswordField createPassField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        pf.putClientProperty(FlatClientProperties.STYLE, "arc: 12; showRevealButton: true");
        pf.setAlignmentX(LEFT_ALIGNMENT);
        return pf;
    }

    private JPanel fieldPanel(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_GRAY);
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  INNER CLASS: Avatar tròn (tương đương CircleAvatar trong E0bManagerTwo)
    //  — hiển thị chữ cái đầu khi chưa có ảnh, hiển thị ảnh base64 khi có
    // ════════════════════════════════════════════════════════════════════════
    private class CircleAvatarLabel extends JLabel {
        private final AccountDTO acc;
        private String base64;

        CircleAvatarLabel(AccountDTO acc) {
            this.acc = acc;
            setOpaque(false);
        }

        void setAvatarBase64(String b64) { this.base64 = b64; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight());

            if (base64 != null && !base64.isEmpty()) {
                // Hiển thị ảnh base64 cắt tròn
                try {
                    byte[] bytes = Base64.getDecoder().decode(base64);
                    BufferedImage src = ImageIO.read(new ByteArrayInputStream(bytes));
                    if (src != null) {
                        // Viền gradient tím
                        g2.setPaint(new GradientPaint(0, 0, PURPLE_DARK, d, d, PURPLE_LIGHT));
                        g2.fillOval(0, 0, d - 1, d - 1);

                        // Mask tròn
                        BufferedImage mask = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D gm = mask.createGraphics();
                        gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        gm.fill(new Ellipse2D.Double(3, 3, d - 6, d - 6));
                        gm.dispose();

                        BufferedImage img = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D gi = img.createGraphics();
                        gi.drawImage(src.getScaledInstance(d, d, Image.SCALE_SMOOTH), 0, 0, null);
                        gi.setComposite(AlphaComposite.DstIn);
                        gi.drawImage(mask, 0, 0, null);
                        gi.dispose();
                        g2.drawImage(img, 0, 0, null);
                        g2.dispose();
                        return;
                    }
                } catch (Exception ignored) {}
            }

            // Fallback: chữ cái đầu trên nền gradient tím
            g2.setPaint(new GradientPaint(0, 0, PURPLE_DARK, d, d, PURPLE_LIGHT));
            g2.fillOval(0, 0, d - 1, d - 1);
            g2.setColor(WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, d / 3));
            FontMetrics fm = g2.getFontMetrics();
            String init = (acc.getFullname() != null && !acc.getFullname().isEmpty())
                    ? String.valueOf(acc.getFullname().charAt(0)).toUpperCase() : "U";
            g2.drawString(init,
                    (d - fm.stringWidth(init)) / 2,
                    (d + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
