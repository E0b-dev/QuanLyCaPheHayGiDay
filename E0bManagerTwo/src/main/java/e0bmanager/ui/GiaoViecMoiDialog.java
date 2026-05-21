package e0bmanager.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.toedter.calendar.JDateChooser;
import e0bmanager.client.UserClient;
import e0bmanager.dto.GiaoViecDTO;
import e0bmanager.dto.LichLamViecDTO;
import e0bmanager.panels.GiaoViecPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dialog giao công việc mới.
 * Lấy danh sách nhân viên từ API lịch làm việc theo ngày đã chọn,
 * nhóm theo khung giờ (Sáng/Chiều/Tối) giống WorkSchedulePanel.
 */
public class GiaoViecMoiDialog extends JDialog {

    private final UserClient userClient = new UserClient();
    private final GiaoViecPanel parentPanel;

    private JDateChooser dcNgay;
    private JComboBox<String> cbNhomCa;       // Chọn nhóm ca (Sáng/Chiều/Tối)
    private JComboBox<String> cbNhanVien;     // Nhân viên trong nhóm ca đó
    private JTextField txtTenViec;
    private JTextArea txtMoTa;
    private JLabel lblSoNguoi;

    // Map tên hiển thị → LichLamViecDTO để lấy nhanVienId
    private final List<LichLamViecDTO> currentCaList = new ArrayList<>();

    // Dữ liệu lịch của ngày đang chọn
    private List<LichLamViecDTO> allLichHienTai = new ArrayList<>();

    public GiaoViecMoiDialog(JPanel parent) {
        super((Window) SwingUtilities.getWindowAncestor(parent),
                "Giao công việc mới", ModalityType.APPLICATION_MODAL);
        this.parentPanel = (GiaoViecPanel) parent;
        initComponents();
        setSize(520, 520);
        setResizable(false);
        setLocationRelativeTo(parent);
        // Load lần đầu với ngày hôm nay
        loadLichTheoNgay();
    }

    private void initComponents() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(24, 28, 20, 28));

        // ── Tiêu đề ──────────────────────────────────────
        JLabel lblTitle = new JLabel("Giao công việc mới");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBorder(new EmptyBorder(0, 0, 18, 0));
        main.add(lblTitle, BorderLayout.NORTH);

        // ── Form ──────────────────────────────────────────
        JPanel form = new JPanel(new GridLayout(0, 2, 14, 12));
        form.setOpaque(false);

        // Ngày thực hiện
        form.add(lbl("Ngày thực hiện:"));
        dcNgay = new JDateChooser(new java.util.Date());
        dcNgay.setDateFormatString("dd/MM/yyyy");
        dcNgay.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dcNgay.addPropertyChangeListener("date", e -> loadLichTheoNgay());
        form.add(dcNgay);

        // Nhóm ca
        form.add(lbl("Nhóm ca:"));
        cbNhomCa = new JComboBox<>(new String[]{"🌅 Ca Sáng (trước 12:00)",
                "☀️ Ca Chiều (12:00–17:00)",
                "🌙 Ca Tối (từ 17:00)"});
        cbNhomCa.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbNhomCa.addActionListener(e -> locNhanVienTheoCa());
        form.add(cbNhomCa);

        // Nhân viên
        form.add(lbl("Nhân viên trực ca:"));
        cbNhanVien = new JComboBox<>();
        cbNhanVien.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(cbNhanVien);

        // Label số người trực
        form.add(new JLabel());
        lblSoNguoi = new JLabel("");
        lblSoNguoi.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSoNguoi.setForeground(new Color(100, 116, 139));
        form.add(lblSoNguoi);

        // Tên công việc
        form.add(lbl("Tên công việc:"));
        txtTenViec = new JTextField();
        txtTenViec.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTenViec.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        txtTenViec.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên công việc...");
        form.add(txtTenViec);

        // Mô tả — chiếm 2 cột
        JPanel pnlMoTa = new JPanel(new BorderLayout(0, 6));
        pnlMoTa.setOpaque(false);
        pnlMoTa.add(lbl("Mô tả chi tiết:"), BorderLayout.NORTH);
        txtMoTa = new JTextArea(4, 20);
        txtMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        JScrollPane scrollMoTa = new JScrollPane(txtMoTa);
        scrollMoTa.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true));
        pnlMoTa.add(scrollMoTa, BorderLayout.CENTER);

        // Ghép form + mô tả
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 14));
        pnlCenter.setOpaque(false);
        pnlCenter.add(form,    BorderLayout.NORTH);
        pnlCenter.add(pnlMoTa, BorderLayout.CENTER);
        main.add(pnlCenter, BorderLayout.CENTER);

        // ── Nút bấm ───────────────────────────────────────
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setOpaque(false);
        pnlBtns.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton btnHuy = new JButton("Hủy");
        btnHuy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnHuy.addActionListener(e -> dispose());

        JButton btnLuu = new JButton("✔  Giao việc");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLuu.putClientProperty(FlatClientProperties.STYLE,
                "background: #10B981; foreground: #FFFFFF;" +
                        "arc: 12; borderWidth: 0; focusWidth: 0; margin: 6,18,6,18;");
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.addActionListener(e -> saveTask());

        pnlBtns.add(btnHuy);
        pnlBtns.add(btnLuu);
        main.add(pnlBtns, BorderLayout.SOUTH);

        add(main);
    }

    // ── Logic ────────────────────────────────────────────

    /** Load toàn bộ lịch của ngày được chọn từ API */
    private void loadLichTheoNgay() {
        if (dcNgay.getDate() == null) return;
        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(dcNgay.getDate());

        new Thread(() -> {
            List<LichLamViecDTO> list = userClient.getScheduleByDate(dateStr);
            SwingUtilities.invokeLater(() -> {
                allLichHienTai = (list != null) ? list : new ArrayList<>();
                locNhanVienTheoCa();
            });
        }).start();
    }

    /**
     * Lọc nhân viên theo nhóm ca đang chọn.
     * Dùng cùng logic parseGio() như WorkSchedulePanel:
     *   gioVao < 12  → Ca Sáng
     *   12 ≤ gioVao < 17 → Ca Chiều
     *   gioVao ≥ 17 → Ca Tối
     */
    private void locNhanVienTheoCa() {
        cbNhanVien.removeAllItems();
        currentCaList.clear();

        int nhomIdx = cbNhomCa.getSelectedIndex(); // 0=Sáng, 1=Chiều, 2=Tối

        for (LichLamViecDTO dto : allLichHienTai) {
            int gio = parseGio(dto.getGioVao(), dto.getCaLam());
            boolean match = switch (nhomIdx) {
                case 0 -> gio < 12;
                case 1 -> gio >= 12 && gio < 17;
                case 2 -> gio >= 17;
                default -> false;
            };
            if (match) {
                String gioHienThi = (dto.getGioVao() != null && dto.getGioRa() != null)
                        ? dto.getGioVao() + "→" + dto.getGioRa() + "  " : "";
                cbNhanVien.addItem(dto.getHoTen() + "  (" + gioHienThi + dto.getChucVu() + ")");
                currentCaList.add(dto);
            }
        }

        if (currentCaList.isEmpty()) {
            cbNhanVien.addItem("── Không có nhân viên trực ca này ──");
            lblSoNguoi.setText("Không có ai trong ca này ngày đã chọn");
        } else {
            lblSoNguoi.setText("Có " + currentCaList.size() + " nhân viên trực ca này");
        }
    }

    private void saveTask() {
        if (currentCaList.isEmpty() || cbNhanVien.getSelectedIndex() < 0
                || cbNhanVien.getSelectedIndex() >= currentCaList.size()) {
            JOptionPane.showMessageDialog(this, "Không có nhân viên hợp lệ trong ca này!");
            return;
        }
        String tenViec = txtTenViec.getText().trim();
        if (tenViec.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên công việc!");
            return;
        }

        LichLamViecDTO selected = currentCaList.get(cbNhanVien.getSelectedIndex());

        // Lấy tên ca đang hiển thị để lưu vào giao_viec
        String tenCa = selected.getCaLam() != null ? selected.getCaLam()
                : cbNhomCa.getSelectedItem().toString().replaceAll("^[^ ]+ ", "");

        // Convert ngày
        LocalDate ngay = dcNgay.getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        GiaoViecDTO dto = new GiaoViecDTO();
        dto.setNhanVienId(selected.getNhanVienId());
        dto.setTenCongViec(tenViec);
        dto.setNgayThucHien(ngay);
        dto.setCaLamViec(tenCa);
        dto.setTrangThai("Chưa xong");

        if (userClient.addGiaoViec(dto)) {
            JOptionPane.showMessageDialog(this, "✅ Giao việc thành công!");
            if (parentPanel != null) parentPanel.loadTaskData();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Lỗi khi giao việc!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Giống hàm parseGio trong WorkSchedulePanel */
    private int parseGio(String gioVao, String tenCa) {
        if (gioVao != null && gioVao.contains(":")) {
            try { return Integer.parseInt(gioVao.split(":")[0]); }
            catch (Exception ignored) {}
        }
        // Fallback cho dữ liệu cũ
        if (tenCa != null) {
            String lower = tenCa.toLowerCase();
            if (lower.contains("sáng"))  return 8;
            if (lower.contains("chiều")) return 13;
            if (lower.contains("tối"))   return 18;
        }
        return 0;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(71, 85, 105));
        return l;
    }
}