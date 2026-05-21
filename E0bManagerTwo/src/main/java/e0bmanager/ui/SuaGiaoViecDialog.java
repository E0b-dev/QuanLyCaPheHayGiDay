package e0bmanager.ui;

import com.formdev.flatlaf.FlatClientProperties;
import e0bmanager.client.UserClient;
import e0bmanager.dto.GiaoViecDTO;
import e0bmanager.panels.GiaoViecPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SuaGiaoViecDialog extends JDialog {

    private final UserClient userClient = new UserClient();
    private final int idTask;
    private final GiaoViecPanel parentPanel;

    private JTextField txtTenViec;
    private JComboBox<String> cbTrangThai;

    public SuaGiaoViecDialog(JPanel parent, int idTask,
                             String tenCu, String moTaCu, String trangThaiCu) {
        super((Window) SwingUtilities.getWindowAncestor(parent),
                "Chỉnh sửa công việc", ModalityType.APPLICATION_MODAL);
        this.idTask      = idTask;
        this.parentPanel = (GiaoViecPanel) parent;
        initComponents(tenCu, trangThaiCu);
        setSize(440, 260);
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void initComponents(String tenCu, String trangThaiCu) {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(24, 28, 20, 28));

        // ── Tiêu đề ──────────────────────────────────────
        JLabel lblTitle = new JLabel("Chỉnh sửa công việc");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBorder(new EmptyBorder(0, 0, 18, 0));
        main.add(lblTitle, BorderLayout.NORTH);

        // ── Form ──────────────────────────────────────────
        JPanel form = new JPanel(new GridLayout(2, 2, 14, 12));
        form.setOpaque(false);

        // Tên công việc
        form.add(lbl("Tên công việc:"));
        form.add(lbl("Trạng thái:"));

        txtTenViec = new JTextField(tenCu);
        txtTenViec.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTenViec.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        form.add(txtTenViec);

        cbTrangThai = new JComboBox<>(new String[]{"Chưa xong", "Đang làm", "Hoàn thành"});
        cbTrangThai.setSelectedItem(trangThaiCu);
        cbTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(cbTrangThai);

        main.add(form, BorderLayout.CENTER);

        // ── Nút bấm ───────────────────────────────────────
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setOpaque(false);
        pnlBtns.setBorder(new EmptyBorder(18, 0, 0, 0));

        JButton btnHuy = new JButton("Hủy");
        btnHuy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnHuy.addActionListener(e -> dispose());

        JButton btnLuu = new JButton("✎  Cập nhật");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLuu.putClientProperty(FlatClientProperties.STYLE,
                "background: #F59E0B; foreground: #FFFFFF;" +
                        "arc: 12; borderWidth: 0; focusWidth: 0; margin: 6,18,6,18;");
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.addActionListener(e -> updateTask());

        pnlBtns.add(btnHuy);
        pnlBtns.add(btnLuu);
        main.add(pnlBtns, BorderLayout.SOUTH);

        add(main);
        getRootPane().setDefaultButton(btnLuu);
    }

    private void updateTask() {
        String tenMoi = txtTenViec.getText().trim();
        if (tenMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên công việc không được để trống!");
            return;
        }

        GiaoViecDTO dto = new GiaoViecDTO();
        dto.setTenCongViec(tenMoi);
        dto.setTrangThai(cbTrangThai.getSelectedItem().toString());

        if (userClient.updateGiaoViec(idTask, dto)) {
            JOptionPane.showMessageDialog(this, "✅ Cập nhật thành công!");
            if (parentPanel != null) parentPanel.loadTaskData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Lỗi khi cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(71, 85, 105));
        return l;
    }
}