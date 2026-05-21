package com.e0bpda.ui;

import com.e0bpda.panels.SoDoBanPanel;
import javax.swing.*;
import java.awt.*;

public class SoDoBanDialog extends JDialog {
    private TableSelectionCallback callback;

    public SoDoBanDialog(JFrame parent, TableSelectionCallback callback) {
        super(parent, "Chọn bàn đích để chuyển món", true);
        this.callback = callback;

        setLayout(new BorderLayout());

        // Tạo panel sơ đồ bàn
        // Lưu ý: MainForm cần có phương thức getter hoặc được truyền vào
        SoDoBanPanel soDoBanPanel = new SoDoBanPanel((MainForm) parent, 1);

        // Kích hoạt chế độ chọn bàn (isSelectionMode = true)
        soDoBanPanel.setSelectionMode(id -> {
            callback.onTableSelected(id);
            dispose(); // Tự động đóng dialog sau khi chọn
        });

        // Thêm tiêu đề hướng dẫn
        JLabel lblHint = new JLabel("Vui lòng chọn bàn đích trong sơ đồ dưới đây", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHint.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        add(lblHint, BorderLayout.NORTH);
        add(new JScrollPane(soDoBanPanel), BorderLayout.CENTER);

        setSize(800, 600);
        setLocationRelativeTo(parent);
    }
}