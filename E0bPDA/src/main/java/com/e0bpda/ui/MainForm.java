package com.e0bpda.ui;

import com.e0bpda.BottomNavigationBar;
import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.KhuVucDTO;
import com.e0bpda.panels.DashboardPanel;
import com.e0bpda.panels.HoaDonPanel;
import com.e0bpda.panels.MenuPanel;
import com.e0bpda.panels.SoDoBanPanel;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainForm extends JFrame {
    private JPanel pnlContent;
    private CardLayout cardLayout;
    private JPanel pnlTaskbar;

    private MenuPanel menuPanel;
    private HoaDonPanel hoaDonPanel;
    private DashboardPanel dashboardPanel;
    private BottomNavigationBar bottomNav;

    private List<SoDoBanPanel> dsSoDoBan = new ArrayList<>();
    private OrderClient orderClient = new OrderClient();

    // Biến trạng thái để khóa điều hướng
    private boolean isEditingOrder = false;

    public MainForm() {
        initComponents();

        setTitle("E0b PDA - Quản lý Order");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadDynamicTabs();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- 1. TASKBAR ---
        pnlTaskbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        pnlTaskbar.setPreferredSize(new Dimension(0, 65));
        pnlTaskbar.setBackground(new Color(242, 242, 242));
        add(pnlTaskbar, BorderLayout.NORTH);

        // --- 2. CONTENT AREA ---
        cardLayout = new CardLayout();
        pnlContent = new JPanel(cardLayout);

       // menuPanel = new MenuPanel(this);
        hoaDonPanel = new HoaDonPanel(this);
        dashboardPanel = new DashboardPanel();

        pnlContent.add(new JScrollPane(hoaDonPanel), "CARD_HOADON");
        //pnlContent.add(menuPanel, "CARD_ORDER");
        pnlContent.add(dashboardPanel, "CARD_DASHBOARD");

        add(pnlContent, BorderLayout.CENTER);

        // --- 3. BOTTOM NAVIGATION ---
        bottomNav = new BottomNavigationBar();
        add(bottomNav, BorderLayout.SOUTH);

        bottomNav.addKhuVucActionListener(e -> showSoDoBan());
        bottomNav.addNhaHangActionListener(e -> switchTab("CARD_DASHBOARD"));
    }

    private void loadDynamicTabs() {
        new Thread(() -> {
            try {
                List<KhuVucDTO> listKV = orderClient.getAllKhuVuc();
                if (listKV != null) {
                    SwingUtilities.invokeLater(() -> {
                        pnlTaskbar.removeAll();
                        JButton btnHoaDon = createTabButton("Hóa đơn", true);
                        btnHoaDon.setName("CARD_HOADON");
                        btnHoaDon.addActionListener(e -> switchTab("CARD_HOADON"));
                        pnlTaskbar.add(btnHoaDon);

                        for (KhuVucDTO kv : listKV) {
                            String cardName = "CARD_KV_" + kv.getId();

                            // Kiểm tra tên khu vực, nếu null thì để mặc định
                            String tenKV = (kv.getTen_khu_vuc() != null && !kv.getTen_khu_vuc().isEmpty())
                                    ? kv.getTen_khu_vuc()
                                    : "Khu vực " + kv.getId();

                            JButton btn = createTabButton(tenKV, false); // Truyền tên đã kiểm tra vào
                            btn.setName(cardName); // Quan trọng: Đặt tên card làm Name của nút
                            btn.addActionListener(e -> switchTab(cardName));
                            pnlTaskbar.add(btn);

                            SoDoBanPanel sodo = new SoDoBanPanel(this, kv.getId());
                            dsSoDoBan.add(sodo);
                            pnlContent.add(new JScrollPane(sodo), cardName);
                        }
                        pnlTaskbar.revalidate();
                        pnlTaskbar.repaint();
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }

    public void switchTab(String cardName) {
        // KIỂM TRA: Nếu đang edit order thì không cho chuyển tab
        if (isEditingOrder) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng 'Xác nhận' hoặc 'Hủy' đơn hàng đang dở trước khi chuyển màn hình!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cardName.equals("CARD_DASHBOARD") || cardName.equals("CARD_ORDER")) {
            pnlTaskbar.setVisible(false);
        } else {
            pnlTaskbar.setVisible(true);
            updateTaskbarActiveButton(cardName);
        }

        cardLayout.show(pnlContent, cardName);
        this.revalidate();
        this.repaint();
    }

    /**
     * @param idBan ID của bàn
     * @param trangThai Trạng thái bàn (0: Trống, 1: Có khách)
     */
// Trong MainForm.java
    public void showOrderMenu(String tenBan, int idBan, Integer idHoaDon, int trangThai) {
        System.out.println("DEBUG NAVIGATION: Tên Bàn=" + tenBan + " | ID Bàn=" + idBan + " | ID Hóa Đơn=" + idHoaDon);
        if (menuPanel == null) {
            menuPanel = new MenuPanel(this, idHoaDon);
            pnlContent.add(menuPanel, "CARD_ORDER");
        }

        // Gọi hàm cập nhật dữ liệu của MenuPanel
        menuPanel.setSelectedTable(idBan, idHoaDon, trangThai);
        switchTab("CARD_ORDER");
        pnlTaskbar.setVisible(false);
    }

    public void showSoDoBan() {
        if (isEditingOrder) {
            switchTab(""); // Kích hoạt thông báo chặn
            return;
        }

        pnlTaskbar.setVisible(true);
        if (dsSoDoBan != null) {
            for (SoDoBanPanel sodo : dsSoDoBan) {
                sodo.loadData();
            }
        }
        // Mặc định quay về khu vực đầu tiên
        if (!dsSoDoBan.isEmpty()) {
            cardLayout.show(pnlContent, "CARD_KV_1");
        }
    }

    /**
     * Khóa hoặc mở khóa toàn bộ thanh điều hướng
     */
    public void setNavigationEnabled(boolean enabled) {
        this.isEditingOrder = !enabled; // Nếu disable nav tức là đang edit

        // Khóa Taskbar (các tầng)
        for (Component c : pnlTaskbar.getComponents()) {
            c.setEnabled(enabled);
        }

        // Khóa BottomNav (Khu vực, Nhà hàng)
        bottomNav.setEnabled(enabled);
        for (Component c : bottomNav.getComponents()) {
            c.setEnabled(enabled);
        }
    }

    private void updateTaskbarActiveButton(String cardName) {
        for (Component c : pnlTaskbar.getComponents()) {
            if (c instanceof JButton) {
                JButton btn = (JButton) c;
                if (cardName.equals(btn.getName())) setButtonActiveStyle(btn);
                else setButtonInactiveStyle(btn);
            }
        }
    }

    private JButton createTabButton(String text, boolean isActive) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(120, 45));
        btn.setFocusPainted(false);
        if (isActive) setButtonActiveStyle(btn);
        else setButtonInactiveStyle(btn);
        return btn;
    }

    private void setButtonActiveStyle(JButton btn) {
        btn.setBackground(new Color(0, 102, 178));
        btn.setForeground(Color.WHITE);
    }

    private void setButtonInactiveStyle(JButton btn) {
        btn.setBackground(new Color(230, 230, 230));
        btn.setForeground(Color.BLACK);
    }
    // Trong MainForm.java
// Trong MainForm.java
    public void showMenuPanelWithOrder(Integer hoaDonId) {
        // 1. Tạo mới MenuPanel với ID được chọn
        menuPanel = new MenuPanel(this, hoaDonId);
        // 2. Thêm vào CardLayout với một cái tên động hoặc thay thế panel cũ
        pnlContent.add(menuPanel, "CARD_ORDER");
        cardLayout.show(pnlContent, "CARD_ORDER");
        // 4. Ẩn thanh tab
        pnlTaskbar.setVisible(false);

        this.revalidate();
        this.repaint();
    }
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
        } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(() -> new MainForm().setVisible(true));
    }
}