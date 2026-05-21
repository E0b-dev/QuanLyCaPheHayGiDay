package com.e0bpda.panels;

import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.BanAnDTO;
import com.e0bpda.ui.MainForm;
import com.e0bpda.ui.TableSelectionCallback;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SoDoBanPanel extends JPanel {
    private int khuVucId;
    private MainForm mainForm;
    private OrderClient orderClient = new OrderClient();
    private boolean isSelectionMode = false;
    private TableSelectionCallback selectionCallback;

    public SoDoBanPanel(MainForm mainForm, int khuVucId) {
        this.mainForm = mainForm;
        this.khuVucId = khuVucId;

        // Cấu hình Layout
        setLayout(new GridLayout(0, 6, 20, 30));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        setBackground(Color.WHITE);

        // Load dữ liệu lần đầu
        loadData();
    }

    /**
     * Hàm làm mới dữ liệu từ Server.
     * Được gọi mỗi khi MainForm hiển thị sơ đồ bàn.
     */
    public void loadData() {
        new Thread(() -> {
            try {
                // Gọi API lấy danh sách bàn (bao gồm trạng thái và tổng tiền thực tế)
                List<BanAnDTO> list = orderClient.getTablesByKhuVuc(khuVucId);

                SwingUtilities.invokeLater(() -> {
                    this.removeAll();
                    if (list != null) {
                        for (BanAnDTO ban : list) {
                            this.add(createTableItem(ban));
                        }
                    }
                    this.revalidate();
                    this.repaint();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private JPanel createTableItem(BanAnDTO ban) {
        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setOpaque(false);
        item.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Thêm khoảng cách cho đẹp
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 1. Icon bàn
        boolean isActive = (ban.getTrangThai() == 1);
        String iconFile = isActive ? "table_active.png" : "table_empty.png";

        JLabel lblIcon = new JLabel();
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            // Lưu ý: Nếu đường dẫn file gặp lỗi khi đóng gói jar, hãy dùng getClass().getResource(...)
            ImageIcon icon = new ImageIcon(new ImageIcon("src/main/resources/icons/" + iconFile)
                    .getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH));
            lblIcon.setIcon(icon);
        } catch (Exception e) {
            lblIcon.setText("📷"); // Icon thay thế nếu không tìm thấy file
        }

        // 2. Tên bàn
        JLabel lblName = new JLabel(ban.getTenBan());
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblName.setForeground(new Color(51, 51, 51));

        // 3. Thông tin giá tiền (Format tiền tệ với dấu phẩy)
        String statusText;
        Color statusColor;

        if (isActive) {
            // Dùng %,.0f để định dạng số tiền (ví dụ: 25,000 đ)
            statusText = String.format("%,.0f đ", ban.getTongTien());
            statusColor = new Color(220, 53, 69); // Đỏ nếu có khách
        } else {
            statusText = "Trống";
            statusColor = Color.GRAY; // Xám nếu bàn trống
        }

        JLabel lblStatus = new JLabel(statusText);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(statusColor);

        // Thêm các thành phần
        item.add(lblIcon);
        item.add(Box.createVerticalStrut(8));
        item.add(lblName);
        item.add(Box.createVerticalStrut(2));
        item.add(lblStatus);

        // Sự kiện click (Giữ nguyên)
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onTableClicked(ban);
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                item.setOpaque(true);
                item.setBackground(new Color(240, 240, 240));
                item.repaint();
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                item.setOpaque(false);
                item.repaint();
            }
        });

        return item;
    }
    public void setSelectionMode(TableSelectionCallback callback) {
        this.isSelectionMode = true;
        this.selectionCallback = callback;
    }
    public void onTableClicked(BanAnDTO ban) {
        if (isSelectionMode) {
            if (selectionCallback != null) {
                selectionCallback.onTableSelected(ban.getId());
            }
        } else {
            // Fix: Xử lý null bằng cách ép kiểu hoặc đặt mặc định là -1
            Integer idHoaDon = (ban.getHoaDonId() != null) ? ban.getHoaDonId() : -1;

            // Gọi MainForm với tham số đã được xử lý
            mainForm.showOrderMenu(ban.getTenBan(), ban.getId(), idHoaDon, ban.getTrangThai());
        }
    }
}