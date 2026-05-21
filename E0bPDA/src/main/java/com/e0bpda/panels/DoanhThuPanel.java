package com.e0bpda.panels;

import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.DashboardStatsDTO;

import javax.swing.*;
import java.awt.*;

public class DoanhThuPanel extends JPanel {
    private DashboardPanel parent;
    private OrderClient client;

    // Khai báo các nhãn dữ liệu để cập nhật từ hàm loadData
    private JLabel lblTongDT, lblDaRut, lblConLai, lblCountDaRut, lblCountChuaRut;

    public DoanhThuPanel(DashboardPanel parent) {
        this.parent = parent;
        this.client = new OrderClient(); // Khởi tạo client
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        initComponents();
        loadData(); // Tự động load dữ liệu khi panel được tạo
    }

    private void initComponents() {
        // --- Toolbar phía trên ---
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setBackground(Color.WHITE);
        pnlToolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));
        String dateStr = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        JLabel lblToday = new JLabel("Báo cáo ngày: " + dateStr);
        lblToday.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblToday.setForeground(Color.GRAY);

        // Nhóm nút bên trái
        JPanel pnlLeftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlLeftActions.setOpaque(false);

        JButton btnBack = new JButton("← Quay lại");
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> parent.showMenu());

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadData());

        pnlLeftActions.add(btnBack);
        pnlLeftActions.add(btnRefresh);
        pnlLeftActions.add(lblToday); // Thêm vào cạnh nút Refresh

        pnlToolbar.add(pnlLeftActions, BorderLayout.WEST);
        add(pnlToolbar, BorderLayout.NORTH);

        // --- Phần nội dung ---
        JPanel pnlContent = new JPanel();
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));
        pnlContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnlContent.setOpaque(false);

        // Khởi tạo các nhãn với giá trị mặc định
        lblTongDT = new JLabel("0 VNĐ");
        lblDaRut = new JLabel("0 VNĐ");
        lblConLai = new JLabel("0 VNĐ");
        lblCountDaRut = new JLabel("0");
        lblCountChuaRut = new JLabel("0");

        // Row 1: Doanh thu
        JPanel pnlRow1 = new JPanel(new GridLayout(1, 3, 15, 0));
        pnlRow1.setOpaque(false);
        pnlRow1.add(createHorizontalCard("Tổng doanh thu (0+2)", lblTongDT, new Color(52, 152, 219)));
        pnlRow1.add(createHorizontalCard("Doanh thu đã rút (2)", lblDaRut, new Color(46, 204, 113)));
        pnlRow1.add(createHorizontalCard("Doanh thu hiện còn (0)", lblConLai, new Color(230, 126, 34)));

        // Row 2: Số hóa đơn
        JPanel pnlRow2 = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlRow2.setOpaque(false);
        pnlRow2.add(createHorizontalCard("HĐ đã rút", lblCountDaRut, new Color(155, 89, 182)));
        pnlRow2.add(createHorizontalCard("HĐ chưa rút", lblCountChuaRut, new Color(149, 165, 166)));

        pnlContent.add(pnlRow1);
        pnlContent.add(Box.createVerticalStrut(20));
        pnlContent.add(pnlRow2);

        JScrollPane scrollPane = new JScrollPane(pnlContent);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    // Sửa lại hàm này để nhận JLabel thay vì String value
    private JPanel createHorizontalCard(String title, JLabel lblValue, Color color) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel pnlAccent = new JPanel();
        pnlAccent.setBackground(color);
        pnlAccent.setPreferredSize(new Dimension(5, 0));
        card.add(pnlAccent, BorderLayout.WEST);

        JPanel pnlInfo = new JPanel(new GridLayout(2, 1));
        pnlInfo.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(100, 100, 100));
        pnlInfo.add(lblTitle);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlInfo.add(lblValue);

        card.add(pnlInfo, BorderLayout.CENTER);
        return card;
    }

    private void loadData() {
        // Hiệu ứng giả lập đang tải
        lblTongDT.setText("Đang tải...");

        new Thread(() -> {
            try {
                DashboardStatsDTO stats = client.getDashboardStats();
                if (stats != null) {
                    SwingUtilities.invokeLater(() -> {
                        lblTongDT.setText(String.format("%,.0f VNĐ", stats.getTongDoanhThu()));
                        lblDaRut.setText(String.format("%,.0f VNĐ", stats.getDoanhThuDaRut()));
                        lblConLai.setText(String.format("%,.0f VNĐ", stats.getDoanhThuConLai()));
                        lblCountDaRut.setText(String.valueOf(stats.getSoHdDaRut()));
                        lblCountChuaRut.setText(String.valueOf(stats.getSoHdChuaRut()));
                    });
                } else {
                    SwingUtilities.invokeLater(() -> lblTongDT.setText("Lỗi dữ liệu!"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> lblTongDT.setText("Lỗi kết nối!"));
            }
        }).start();
    }
}