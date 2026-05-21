package com.e0bpda.ui;

import com.e0bpda.panels.MenuPanel;
import com.e0bpda.dto.SplitOrMergeRequest;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SplitOrderDialog extends JDialog {
    private List<JSpinner> spinners = new ArrayList<>();
    private List<MenuPanel.CartItem> items;
    private boolean confirmed = false;

    public SplitOrderDialog(JFrame parent, List<MenuPanel.CartItem> items) {
        super(parent, "Chọn món muốn tách", true);
        this.items = items;
        setLayout(new BorderLayout(10, 10));

        JPanel pnlList = new JPanel(new GridLayout(0, 3, 10, 5));
        pnlList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        pnlList.add(new JLabel("Tên món", SwingConstants.CENTER));
        pnlList.add(new JLabel("Tách", SwingConstants.CENTER));
        pnlList.add(new JLabel("Hiện có", SwingConstants.CENTER));

        for (MenuPanel.CartItem item : items) {
            pnlList.add(new JLabel(item.product.getTenSanPham()));
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, item.quantity, 1));
            spinners.add(spinner);
            pnlList.add(spinner);
            pnlList.add(new JLabel(String.valueOf(item.quantity), SwingConstants.CENTER));
        }

        JButton btnNext = new JButton("Tiếp theo (Chọn bàn)");
        btnNext.addActionListener(e -> {
            if (isAnySelected()) {
                confirmed = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn số lượng món cần tách!");
            }
        });

        add(new JScrollPane(pnlList), BorderLayout.CENTER);
        add(btnNext, BorderLayout.SOUTH);

        setSize(400, 350);
        setLocationRelativeTo(parent);
    }

    private boolean isAnySelected() {
        return spinners.stream().anyMatch(s -> (int)s.getValue() > 0);
    }

    public boolean isConfirmed() { return confirmed; }

    public List<SplitOrMergeRequest.ItemDetail> getSelectedItems() {
        List<SplitOrMergeRequest.ItemDetail> selected = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            int qty = (int) spinners.get(i).getValue();
            if (qty > 0) {
                // Đảm bảo getMaSanPham() khớp với getter trong SanPhamDTO
                selected.add(new SplitOrMergeRequest.ItemDetail(items.get(i).product.getMaSanPham(), qty));
            }
        }
        return selected;
    }
}