package com.e0bpda.panels;

import com.e0bpda.client.OrderClient;
import com.e0bpda.dto.*;
import com.e0bpda.ui.MainForm;
import com.e0bpda.ui.SoDoBanDialog;
import com.e0bpda.ui.SplitOrderDialog;
import com.e0bpda.utils.SessionManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MenuPanel extends JPanel {
    private JPanel pnlCategory, pnlProducts, pnlCartList;
    private JLabel lblCartTitle;
    private JButton btnOrder, btnCheckout;
    private OrderClient orderClient = new OrderClient();
    private int currentTableId;
    private MainForm mainForm;
    private List<CartItem> cartList = new ArrayList<>();
    private static MenuPanel instance;
    private List<SanPhamDTO> allProducts = new ArrayList<>();
    private int currentHoaDonId;
    public MenuPanel(MainForm mainForm,int hoaDonId) {
        this.mainForm = mainForm;
        instance = this;
        this.currentHoaDonId = hoaDonId;
        setLayout(new BorderLayout());
        initComponents();
        loadCategories();
    }
    public static MenuPanel getInstance() {
        return instance;
    }
    private void initComponents() {
        setLayout(new BorderLayout());

        // --- BÊN TRÁI: DANH MỤC ---
        pnlCategory = new JPanel();
        pnlCategory.setLayout(new BoxLayout(pnlCategory, BoxLayout.Y_AXIS));
        pnlCategory.setBackground(Color.WHITE);
        pnlCategory.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        JScrollPane scrollCate = new JScrollPane(pnlCategory);
        scrollCate.setPreferredSize(new Dimension(160, 0));
        scrollCate.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));

        // --- Ở GIỮA: THANH TÌM KIẾM + DANH SÁCH MÓN ---
        JPanel pnlCenter = new JPanel(new BorderLayout());

        // Panel chứa thanh tìm kiếm
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlSearch.setBackground(new Color(245, 245, 245));
        JTextField txtSearch = new JTextField(20);
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm món...");
        txtSearch.putClientProperty("JTextField.showClearButton", true);
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent evt) {
                filterProducts(txtSearch.getText());
            }
        });
        pnlSearch.add(txtSearch);

        pnlProducts = new JPanel(new GridLayout(0, 3, 10, 10));
        pnlProducts.setBackground(new Color(245, 245, 245));
        pnlProducts.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JScrollPane scrollProducts = new JScrollPane(pnlProducts);
        scrollProducts.setBorder(null);

        pnlCenter.add(pnlSearch, BorderLayout.NORTH);
        pnlCenter.add(scrollProducts, BorderLayout.CENTER);

        // --- BÊN PHẢI: GIỎ HÀNG + NÚT TÙY CHỌN ---
        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setPreferredSize(new Dimension(320, 0));
        pnlRight.setBackground(Color.WHITE);
        pnlRight.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY));

        // Header bên phải: Tiêu đề + Nút 3 chấm
        JPanel pnlRightHeader = new JPanel(new BorderLayout());
        pnlRightHeader.setBackground(Color.WHITE);
        pnlRightHeader.setPreferredSize(new Dimension(0, 50));

        lblCartTitle = new JLabel("  Giỏ hàng");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton btnOptions = new JButton("⋮");
        btnOptions.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnOptions.setBorderPainted(false);
        btnOptions.setContentAreaFilled(false);
        btnOptions.setFocusPainted(false);
        btnOptions.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemSplit = new JMenuItem("Tách đơn");
        itemSplit.addActionListener(e -> {
            onSplitOrderClicked();
        });
        JMenuItem itemCancel = new JMenuItem("Hủy đơn");
        itemCancel.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc chắn muốn hủy đơn hàng này?", "Xác nhận", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Giả sử bạn truyền hoaDonId vào MenuPanel khi khởi tạo
                boolean success = orderClient.cancelOrder(this.currentHoaDonId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Đã hủy đơn thành công!");
                    // Quay lại màn hình chính hoặc đóng panel hiện tại
                    MainForm mainForm = (MainForm) SwingUtilities.getWindowAncestor(this);
                    if (mainForm != null) mainForm.showSoDoBan(); // Quay lại sơ đồ bàn
                } else {
                    JOptionPane.showMessageDialog(this, "Hủy đơn thất bại!");
                }
            }
        });
        popup.add(itemSplit);
        popup.add(itemCancel);
        btnOptions.addActionListener(e -> popup.show(btnOptions, 0, btnOptions.getHeight()));

        pnlRightHeader.add(lblCartTitle, BorderLayout.CENTER);
        pnlRightHeader.add(btnOptions, BorderLayout.EAST);
        pnlRight.add(pnlRightHeader, BorderLayout.NORTH);

        pnlCartList = new JPanel();
        pnlCartList.setLayout(new BoxLayout(pnlCartList, BoxLayout.Y_AXIS));
        pnlCartList.setBackground(Color.WHITE);
        pnlRight.add(new JScrollPane(pnlCartList), BorderLayout.CENTER);

        // Nút Gửi Order & Thanh toán
        JPanel pnlActions = new JPanel(new GridLayout(1, 2, 5, 0));
        pnlActions.setPreferredSize(new Dimension(0, 70));
        pnlActions.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        pnlActions.setBackground(Color.WHITE);

        btnOrder = new JButton("Gửi Order");
        btnOrder.setBackground(new Color(46, 204, 113));
        btnOrder.setForeground(Color.WHITE);
        btnOrder.setFocusPainted(false);
        btnOrder.addActionListener(e -> handleOrder());

        btnCheckout = new JButton("Thanh toán");
        btnCheckout.setBackground(new Color(52, 152, 219));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFocusPainted(false);
        btnCheckout.addActionListener(e -> handleCheckoutAction());


        pnlActions.add(btnOrder);
        pnlActions.add(btnCheckout);
        pnlRight.add(pnlActions, BorderLayout.SOUTH);

        // Add các panel chính vào frame
        add(scrollCate, BorderLayout.WEST);
        add(pnlCenter, BorderLayout.CENTER);
        add(pnlRight, BorderLayout.EAST);
    }
    public void setSelectedTable(int tableId, Integer hoaDonId, int trangThai) {
        this.currentTableId = tableId;
        this.currentHoaDonId = (hoaDonId != null) ? hoaDonId : -1; // CẬP NHẬT CHÍNH XÁC Ở ĐÂY
        this.cartList.clear();

        System.out.println("Đã chọn Bàn: " + tableId + " | Hóa đơn ID: " + this.currentHoaDonId);
        if (trangThai == 1) { // Bàn có khách
            new Thread(() -> {
                try {
                    // 1. Lấy thông tin bàn để biết hóa đơn ID hiện tại là bao nhiêu
                    BanAnDTO tableInfo = orderClient.getTableInfo(tableId);
                    if (tableInfo != null) {
                        // CẬP NHẬT QUAN TRỌNG Ở ĐÂY
                        this.currentHoaDonId = tableInfo.getHoaDonId();
                    }

                    // 2. Load chi tiết món ăn
                    List<CartItemDTO> oldItems = orderClient.getActiveDetails(tableId);
                    SwingUtilities.invokeLater(() -> {
                        if (oldItems != null) {
                            for (CartItemDTO item : oldItems) {
                                cartList.add(new CartItem(item.getSanPham(), item.getSoLuong(), true));
                            }
                        }
                        updateCartUi();
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            // Bàn trống: Reset ID hóa đơn về 0 hoặc -1 để tránh dùng nhầm ID cũ
            this.currentHoaDonId = -1;
            updateCartUi();
        }
    }
    private void onSplitOrderClicked() {
        // Lọc các món có thể tách (ví dụ: chỉ những món đã order thành công)
        List<CartItem> itemsToSelect = cartList.stream()
                .filter(item -> item.isOrdered)
                .collect(Collectors.toList());

        if (itemsToSelect.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có món nào để tách!");
            return;
        }

        SplitOrderDialog dialog = new SplitOrderDialog((JFrame) SwingUtilities.getWindowAncestor(this), itemsToSelect);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            List<SplitOrMergeRequest.ItemDetail> itemsToSplit = dialog.getSelectedItems();
            if (!itemsToSplit.isEmpty()) {
                // Chuyển sang Bước 3: Mở SoDoBanDialog (Sẽ làm ở bước tới)
                openTableSelectionDialog(itemsToSplit);
            }
        }
    }

    private void openTableSelectionDialog(List<SplitOrMergeRequest.ItemDetail> items) {
        SoDoBanDialog dialog = new SoDoBanDialog((JFrame) SwingUtilities.getWindowAncestor(this), targetTableId -> {
            // Callback này sẽ chạy khi người dùng click vào một bàn trong SoDoBanDialog
            executeSplitOrder(targetTableId, items);
        });
        dialog.setVisible(true);
    }
    private void addToCart(SanPhamDTO sp) {
        // Tìm xem món này đã có trong danh sách "chưa gửi" chưa
        for (CartItem item : cartList) {
            if (!item.isOrdered && item.product.getMaSanPham() == sp.getMaSanPham()) {
                item.quantity++;
                updateCartUi();
                return;
            }
        }
        // Nếu chưa có hoặc món cũ đã gửi bếp rồi thì thêm dòng mới với isOrdered = false
        cartList.add(new CartItem(sp, 1, false));
        mainForm.setNavigationEnabled(false); // Khóa điều hướng khi có món mới
        updateCartUi();
    }

    private void updateCartUi() {
        pnlCartList.removeAll();
        double total = 0;
        boolean hasNewItems = false;

        for (CartItem item : cartList) {
            JPanel pnlItem = new JPanel(new BorderLayout(5, 0));
            pnlItem.setMaximumSize(new Dimension(310, 50));
            pnlItem.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));

            // UI cho món đã gửi bếp
            if (item.isOrdered) {
                pnlItem.setBackground(new Color(248, 249, 250));
                JLabel lblStatus = new JLabel(" ✓ ");
                lblStatus.setForeground(new Color(40, 167, 69));
                pnlItem.add(lblStatus, BorderLayout.WEST);
            } else {
                // UI cho món mới đang chọn
                hasNewItems = true;
                pnlItem.setBackground(Color.WHITE);
                JButton btnDel = new JButton(" X ");
                btnDel.setForeground(Color.RED);
                btnDel.setBorder(null);
                btnDel.setContentAreaFilled(false);
                btnDel.addActionListener(e -> {
                    cartList.remove(item);
                    checkAndUnlockNavigation(); // Kiểm tra để mở khóa nếu hết món mới
                    updateCartUi();
                });
                pnlItem.add(btnDel, BorderLayout.WEST);
            }

            JLabel lblInfo = new JLabel(String.format(" %s x%d", item.product.getTenSanPham(), item.quantity));
            if (item.isOrdered) lblInfo.setForeground(Color.GRAY);

            JLabel lblSum = new JLabel(String.format("%,.0f đ ", item.product.getGia().doubleValue() * item.quantity));

            pnlItem.add(lblInfo, BorderLayout.CENTER);
            pnlItem.add(lblSum, BorderLayout.EAST);

            pnlCartList.add(pnlItem);
            total += item.product.getGia().doubleValue() * item.quantity;
        }

        lblCartTitle.setText(String.format("  Tổng: %,.0f đ", total));
        btnOrder.setEnabled(hasNewItems); // Chỉ cho bấm Gửi nếu có món mới

        pnlCartList.revalidate();
        pnlCartList.repaint();
    }
    private void checkAndUnlockNavigation() {
        boolean hasNewItems = cartList.stream().anyMatch(item -> !item.isOrdered);
        if (!hasNewItems) {
            mainForm.setNavigationEnabled(true);
        }
    }

    private void handleOrder() {
        // Lọc ra danh sách món MỚI để gửi lên bếp
        List<OrderRequest.OrderItem> newItems = cartList.stream()
                .filter(item -> !item.isOrdered)
                .map(item -> new OrderRequest.OrderItem(item.product.getMaSanPham(), item.quantity))
                .collect(Collectors.toList());

        if (newItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có món mới để gửi!");
            return;
        }

        int ans = JOptionPane.showConfirmDialog(this, "Gửi " + newItems.size() + " món mới đến bếp?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ans == JOptionPane.YES_OPTION) {
            int staffId = (SessionManager.currentUser != null) ? SessionManager.currentUser.getId() : 1;
            OrderRequest request = new OrderRequest(currentTableId, staffId, newItems);

            new Thread(() -> {
                boolean success = orderClient.sendOrderToServer(request);
                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Gửi bếp thành công!");
                        mainForm.setNavigationEnabled(true);
                        mainForm.showSoDoBan();
                    } else {
                        JOptionPane.showMessageDialog(this, "Lỗi kết nối Server!");
                    }
                });
            }).start();
        }
    }

    // Các hàm loadCategories, loadProducts, createProductCard giữ nguyên như cũ...
    // (Lưu ý: Nhớ copy lại các hàm đó vào đây để code chạy được)

    public static class CartItem {
        public SanPhamDTO product;
        public int quantity;
        boolean isOrdered;

        CartItem(SanPhamDTO p, int q, boolean ordered) {
            this.product = p;
            this.quantity = q;
            this.isOrdered = ordered;
        }
    }
    public void loadCategories() {
        new Thread(() -> {
            try {
                List<DanhMucDTO> categories = orderClient.getAllCategories();
                SwingUtilities.invokeLater(() -> {
                    pnlCategory.removeAll();
                    if (categories != null) {
                        for (DanhMucDTO dm : categories) {
                            JButton btn = new JButton(dm.getTenDanhMuc());
                            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                            btn.setMaximumSize(new Dimension(145, 45));
                            btn.setFocusPainted(false);
                            btn.setBackground(Color.WHITE);
                            btn.addActionListener(e -> loadProducts(dm.getMaDanhMuc()));
                            pnlCategory.add(btn);
                            pnlCategory.add(Box.createVerticalStrut(8));
                        }
                        if (!categories.isEmpty()) loadProducts(categories.get(0).getMaDanhMuc());
                    }
                    pnlCategory.revalidate(); pnlCategory.repaint();
                });
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
    private void loadProducts(int maDM) {
        filterProducts("");
        new Thread(() -> {
            try {
                List<SanPhamDTO> products = orderClient.getProductsByCategory(maDM);
                this.allProducts = products;
                SwingUtilities.invokeLater(() -> {
                    pnlProducts.removeAll();
                    if (products != null) {
                        for (SanPhamDTO sp : products) {
                            pnlProducts.add(createProductCard(sp));
                        }
                    }
                    pnlProducts.revalidate(); pnlProducts.repaint();
                });
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
    // Trong MenuPanel.java
    public void loadOrderDetails(Integer hoaDonId) {
        // Gọi API để lấy danh sách món ăn đã order của hóa đơn này
        new Thread(() -> {
            List<CartItemDTO> items = orderClient.getActiveDetails(hoaDonId);
            SwingUtilities.invokeLater(() -> {
                this.cartList.clear();
                if (items != null) {
                    for (CartItemDTO item : items) {
                        this.cartList.add(new CartItem(item.getSanPham(), item.getSoLuong(), true));
                    }
                }
                updateCartUi(); // Cập nhật giỏ hàng hiển thị
            });
        }).start();
    }
    private JPanel createProductCard(SanPhamDTO sp) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblImg = new JLabel("Loading...", SwingConstants.CENTER);
        lblImg.setPreferredSize(new Dimension(100, 100));

        new Thread(() -> {
            try {
                String fileName = (sp.getHinhAnh() != null) ? sp.getHinhAnh() : "default.png";
                Image img = ImageIO.read(new URL("http://localhost:8080/images/" + fileName));
                if (img != null) {
                    ImageIcon icon = new ImageIcon(img.getScaledInstance(120, 90, Image.SCALE_SMOOTH));
                    SwingUtilities.invokeLater(() -> { lblImg.setIcon(icon); lblImg.setText(""); });
                }
            } catch (Exception e) { SwingUtilities.invokeLater(() -> lblImg.setText("No Image")); }
        }).start();

        JLabel lblName = new JLabel(sp.getTenSanPham(), SwingConstants.CENTER);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel lblPrice = new JLabel(String.format("%,.0f đ", sp.getGia().doubleValue()), SwingConstants.CENTER);
        lblPrice.setForeground(new Color(0, 102, 178));

        JPanel pnlInfo = new JPanel(new GridLayout(2, 1));
        pnlInfo.setOpaque(false);
        pnlInfo.add(lblName);
        pnlInfo.add(lblPrice);

        card.add(lblImg, BorderLayout.CENTER);
        card.add(pnlInfo, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { addToCart(sp); }
        });
        return card;
    }
    private void filterProducts(String keyword) {
        // 1. Xóa hết sản phẩm hiện tại trên giao diện
        pnlProducts.removeAll();

        // 2. Lọc danh sách
        String lowerKeyword = keyword.toLowerCase().trim();

        for (SanPhamDTO sp : allProducts) {
            // Kiểm tra tên sản phẩm có chứa từ khóa không
            if (sp.getTenSanPham().toLowerCase().contains(lowerKeyword)) {
                // Nếu khớp, thêm lại vào panel (bạn gọi lại hàm hiển thị item của bạn ở đây)
                pnlProducts.add(createProductCard(sp));
            }
        }

        // 3. Refresh lại giao diện
        pnlProducts.revalidate();
        pnlProducts.repaint();
    }
    private void executeSplitOrder(int targetTableId, List<SplitOrMergeRequest.ItemDetail> items) {
        // 1. Kiểm tra trạng thái bàn đích (giả sử bạn có hàm lấy thông tin bàn)
        BanAnDTO targetTable = orderClient.getTableInfo(targetTableId);
        boolean isMerge = (targetTable.getTrangThai() == 1);

        if (isMerge) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bàn " + targetTable.getTenBan() + " đã có khách. Bạn có muốn gộp món vào không?",
                    "Xác nhận gộp đơn", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return; // Hủy nếu người dùng không đồng ý
        }

        // 2. Gọi API
        new Thread(() -> {
            SplitOrMergeRequest request = new SplitOrMergeRequest(
                    this.currentHoaDonId, targetTableId, items, isMerge);

            boolean success = orderClient.splitOrMergeOrder(request);

            SwingUtilities.invokeLater(() -> {
                if (success) {
                    JOptionPane.showMessageDialog(this, isMerge ? "Gộp đơn thành công!" : "Tách đơn thành công!");
                    loadData(); // Tải lại MenuPanel để làm mới giỏ hàng
                    mainForm.showSoDoBan(); // Quay về sơ đồ bàn
                } else {
                    JOptionPane.showMessageDialog(this, "Có lỗi xảy ra, vui lòng thử lại!");
                }
            });
        }).start();
    }
    public void loadData() {
        // Gọi lại phương thức hiển thị giỏ hàng hoặc load chi tiết hóa đơn
        // Nếu bạn đang hiển thị hóa đơn hiện tại:
        loadOrderDetails(this.currentHoaDonId);

        // Nếu bạn cần refresh danh mục hoặc sản phẩm:
        loadCategories();
    }
    private void handleCheckoutAction() {
        // 1. Kiểm tra xem có món mới chưa gửi bếp không
        boolean hasUnorderedItems = cartList.stream().anyMatch(item -> !item.isOrdered);
        if (hasUnorderedItems) {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Giỏ hàng có món chưa gửi bếp. Bạn có muốn gửi nốt rồi thanh toán không?",
                    "Cảnh báo", JOptionPane.YES_NO_CANCEL_OPTION);

            if (opt == JOptionPane.YES_OPTION) {
                handleOrder(); // Gọi hàm gửi bếp trước
                return;
            } else if (opt == JOptionPane.CANCEL_OPTION) {
                return;
            }
            // Nếu chọn NO thì tiếp tục thanh toán bỏ qua món mới
        }

        // 2. Xác nhận tổng tiền
        double total = cartList.stream()
                .mapToDouble(item -> item.product.getGia().doubleValue() * item.quantity)
                .sum();

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Tổng cộng: %,.0f đ\nXác nhận thanh toán và mở bàn?", total),
                "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                boolean success = orderClient.checkoutOrder(this.currentHoaDonId);
                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Thanh toán thành công! Bàn đã trống.");
                        mainForm.showSoDoBan(); // Quay lại sơ đồ bàn để thấy bàn đã xanh (trống)
                    } else {
                        JOptionPane.showMessageDialog(this, "Lỗi kết nối khi thanh toán!");
                    }
                });
            }).start();
        }
    }
}