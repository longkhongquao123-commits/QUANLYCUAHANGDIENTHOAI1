/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.ui;

/**
 *
 * @author ASUS
 */


import app.model.NhanVien;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final NhanVien currentUser;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(NhanVien user) {
        super("Quản lý cửa hàng điện thoại Huy Linh");
        this.currentUser = user;

        // --- Thanh tiêu đề trên cùng: thông tin người dùng + nút Đăng xuất ---
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel lblUser = new JLabel("Xin chào: " + user.getHoTen()
                + "  |  Vai trò: " + tenVaiTro(user.getVaiTro()));
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.addActionListener(e -> dangXuat());
        top.add(lblUser, BorderLayout.WEST);
        top.add(btnDangXuat, BorderLayout.EAST);

        // --- Phân quyền hiển thị tab theo 3 vai trò ---
        String role = user.getVaiTro();
        boolean isAdmin   = "ADMIN".equals(role);
        boolean isBanHang = "BAN_HANG".equals(role);
        boolean isKyThuat = "KY_THUAT".equals(role);

        // Tab Sản phẩm (TV 2): Admin & Kỹ thuật toàn quyền; Bán hàng chỉ xem
        if (isAdmin || isKyThuat || isBanHang) {
            boolean chiXem = isBanHang;
            // TODO (Giai đoạn 3): đổi thành new SanPhamPanel(chiXem)
            tabs.addTab("Sản phẩm", taoTabTam("Quản lý Sản phẩm (TV 2)",
                    chiXem ? "Chế độ: Chỉ xem & tìm kiếm" : "Chế độ: Toàn quyền CRUD"));
        }

        // Tab Khách hàng (TV 3): Admin & Bán hàng
        if (isAdmin || isBanHang) {
            // TODO (Giai đoạn 3): đổi thành new KhachHangPanel()
            tabs.addTab("Khách hàng", taoTabTam("Quản lý Khách hàng (TV 3)",
                    "Chế độ: Toàn quyền CRUD"));
        }

        // Tab Nhà cung cấp (TV 1): Admin & Kỹ thuật
        if (isAdmin || isKyThuat) {
            // TODO (Giai đoạn 3): đổi thành new NhaCungCapPanel()
            tabs.addTab("Nhà cung cấp", taoTabTam("Quản lý Nhà cung cấp (TV 1)",
                    "Chế độ: Toàn quyền CRUD"));
        }

        // Tab Đơn bán (TV 5): Admin & Bán hàng
        if (isAdmin || isBanHang) {
            // TODO (Giai đoạn 3): đổi thành new DonBanPanel()
            tabs.addTab("Đơn bán", taoTabTam("Quản lý Đơn bán & Trừ tồn kho (TV 5)",
                    "Chế độ: Toàn quyền CRUD"));
        }

        // Tab Nhân viên & Tài khoản (TV 4): Chỉ Admin
        if (isAdmin) {
            // TODO (Giai đoạn 3): đổi thành new NhanVienPanel(currentUser)
            tabs.addTab("Nhân viên & Tài khoản", taoTabTam("Quản lý Nhân viên & Tài khoản (TV 4)",
                    "Chế độ: Toàn quyền CRUD (chỉ Admin)"));
        }

        JPanel root = new JPanel(new BorderLayout());
        root.add(top, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
        setSize(900, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private JPanel taoTabTam(String tieuDe, String moTa) {
        JPanel p = new JPanel(new GridBagLayout());
        JLabel lbl = new JLabel("<html><center><h2>" + tieuDe + "</h2><p>"
                + moTa + "</p></center></html>");
        p.add(lbl);
        return p;
    }

    private String tenVaiTro(String vaiTro) {
        return switch (vaiTro) {
            case "ADMIN"    -> "Quản trị viên (Admin)";
            case "BAN_HANG" -> "Nhân viên bán hàng";
            case "KY_THUAT" -> "Nhân viên kỹ thuật";
            default         -> vaiTro;
        };
    }

    private void dangXuat() {
        int ok = JOptionPane.showConfirmDialog(this, "Bạn muốn đăng xuất?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            new LoginForm().setVisible(true);
        }
    }
}
    

