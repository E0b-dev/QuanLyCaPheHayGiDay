package com.e0bpda.panels;

import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.HoaDonDTO;
import com.e0bpda.ui.MainForm;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class HoaDonPanel extends JPanel {
    private OrderClient orderClient = new OrderClient();
    private Timer refreshTimer;
    private MainForm mainForm; // Cần tham chiếu đến MainForm để gọi showOrderMenu

    public HoaDonPanel(MainForm mainForm) {
        this.mainForm = mainForm; // Truyền từ Constructor
        initComponents();
        loadInvoices();
    }

    private void initComponents() {
        setLayout(new GridLayout(0, 4, 15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 245, 245));
        refreshTimer = new Timer(5000, e -> loadInvoices());
        refreshTimer.start();
    }

    public void loadInvoices() {
        new Thread(() -> {
            List<HoaDonDTO> invoices = orderClient.getActiveInvoices();
            SwingUtilities.invokeLater(() -> {
                this.removeAll();
                if (invoices != null) {
                    for (HoaDonDTO invoice : invoices) {
                        this.add(createInvoiceCard(invoice));
                    }
                }
                this.revalidate();
                this.repaint();
            });
        }).start();
    }

    private JPanel createInvoiceCard(HoaDonDTO hd) {
        String timeElapsed = "Đang tính...";
        String dateCreated = "--:-- --/--";

        if (hd.getNgayTao() != null) {
            long minutes = java.time.Duration.between(hd.getNgayTao(), java.time.LocalDateTime.now()).toMinutes();
            if (minutes < 60) {
                timeElapsed = minutes + " phút";
            } else {
                timeElapsed = (minutes / 60) + "h " + (minutes % 60) + "m";
            }
            dateCreated = hd.getNgayTao().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM"));
        }

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.setBackground(new Color(215, 235, 248));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel pnlInfo = new JPanel(new GridLayout(3, 1));
        pnlInfo.setOpaque(false);

        pnlInfo.add(new JLabel(hd.getTenBan(), SwingConstants.CENTER));
        pnlInfo.add(new JLabel("Đã ngồi: " + timeElapsed, SwingConstants.CENTER));
        pnlInfo.add(new JLabel(dateCreated, SwingConstants.CENTER));

        card.add(pnlInfo, BorderLayout.CENTER);

        // FIX LỖI CLICK: Sử dụng trực tiếp dữ liệu từ 'hd' thay vì JTable
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Lấy trực tiếp từ đối tượng hd đã được truyền vào hàm createInvoiceCard
                int idBan = hd.getBanId() ;
                int idHoaDon = (hd.getId() != null) ? hd.getId() : 0;

                System.out.println("DEBUG CLICK: Bàn=" + idBan + ", Hóa Đơn=" + idHoaDon);

                if (idBan > 0 && mainForm != null) {
                    mainForm.showOrderMenu(hd.getTenBan(), idBan, idHoaDon, 1);
                } else {
                    JOptionPane.showMessageDialog(null, "Lỗi: Không tìm thấy thông tin bàn!");
                }
            }
        });

        return card;
    }

    public void stopTimer() {
        if (refreshTimer != null) refreshTimer.stop();
    }
}