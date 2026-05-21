package com.e0bpda.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DashboardPanel extends JPanel {
    private CardLayout cardLayout;
    private JPanel pnlContainer; // Panel chính chứa các "trang"
    private JPanel pnlMenu;      // Panel chứa lưới các nút chức năng

    public DashboardPanel() {
        initComponents();
    }

    private void initComponents() {
        cardLayout = new CardLayout();
        pnlContainer = new JPanel(cardLayout);
        setLayout(new BorderLayout());

        // --- 1. TRANG MENU CHÍNH ---
        pnlMenu = new JPanel(new BorderLayout());
        pnlMenu.setBackground(new Color(245, 245, 245));

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setPreferredSize(new Dimension(0, 80));
        pnlHeader.setBackground(Color.WHITE);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JLabel lblUser = new JLabel("<html><b>Chanh Dev</b><br/><span style='color:gray'>chanhdev@ipos.vn</span></html>");
        pnlHeader.add(lblUser, BorderLayout.WEST);
        pnlMenu.add(pnlHeader, BorderLayout.NORTH);

        // Grid Chức năng
        JPanel pnlGrid = new JPanel(new GridLayout(0, 4, 15, 15));
        pnlGrid.setOpaque(false);
        pnlGrid.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Thêm nút Trang chủ với sự kiện chuyển sang DoanhThuPanel
        JPanel btnTrangChu = createFunctionNode("Trang chủ", "🏠", new Color(52, 152, 219));
        btnTrangChu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(pnlContainer, "PAGE_DOANH_THU");
            }
        });

        pnlGrid.add(btnTrangChu);
        pnlGrid.add(createFunctionNode("Nhà hàng", "🏪", new Color(46, 204, 113)));
        pnlGrid.add(createFunctionNode("Thực đơn", "📋", new Color(230, 126, 34)));
        pnlGrid.add(createFunctionNode("Nhân viên", "👥", new Color(155, 89, 182)));
        pnlGrid.add(createFunctionNode("Báo cáo", "📊", new Color(231, 76, 60)));
        pnlGrid.add(createFunctionNode("Thiết bị", "📱", new Color(149, 165, 166)));

        pnlMenu.add(new JScrollPane(pnlGrid), BorderLayout.CENTER);

        // --- 2. TRANG DOANH THU ---
        DoanhThuPanel doanhThuPanel = new DoanhThuPanel(this); // Truyền 'this' để có thể quay lại menu

        // Thêm vào Container
        pnlContainer.add(pnlMenu, "PAGE_MENU");
        pnlContainer.add(doanhThuPanel, "PAGE_DOANH_THU");

        add(pnlContainer, BorderLayout.CENTER);
    }

    // Hàm hỗ trợ quay lại Menu chính từ các trang con
    public void showMenu() {
        cardLayout.show(pnlContainer, "PAGE_MENU");
    }

    private JPanel createFunctionNode(String title, String emojiIcon, Color color) {
        JPanel node = new JPanel(new BorderLayout(0, 8));
        node.setBackground(Color.WHITE);
        node.setPreferredSize(new Dimension(100, 100));

        JLabel lblIcon = new JLabel(emojiIcon, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 35));
        lblIcon.setForeground(color);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        node.add(lblIcon, BorderLayout.CENTER);
        node.add(lblTitle, BorderLayout.SOUTH);

        node.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        node.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return node;
    }
}