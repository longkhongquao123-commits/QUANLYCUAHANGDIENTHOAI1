package app.ui;

import app.dao.NhanVienDAO;
import app.model.NhanVien;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class NhanVienPanel extends JPanel {
    private final NhanVien currentUser;   // người đang đăng nhập
    private final NhanVienDAO dao = new NhanVienDAO();

    private final JTextField txtMa = new JTextField(10);
    private final JTextField txtTen = new JTextField(16);
    private final JTextField txtSdt = new JTextField(12);
    private final JTextField txtTenDN = new JTextField(12);
    private final JPasswordField txtMK = new JPasswordField(12);
    private final JComboBox<String> cboVaiTro = new JComboBox<>(new String[] {
            "ADMIN", "BAN_HANG", "KY_THUAT" });
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[] {
            "Đang làm", "Đã khóa", "Nghỉ việc" });
    private final JTextField txtTim = new JTextField(14);
    private final JLabel lblTong = new JLabel();

    private final DefaultTableModel model = new DefaultTableModel(new String[] {
            "Mã NV", "Họ tên", "Số ĐT", "Vai trò", "Tên đăng nhập", "Trạng thái" }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public NhanVienPanel(NhanVien currentUser) {
        this.currentUser = currentUser;

        // Form nhập: mỗi hàng 2 cặp (nhãn, ô nhập)
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin nhân viên & tài khoản"));
        themO(form, "Mã NV:", txtMa);
        themO(form, "Họ tên:", txtTen);
        themO(form, "Số ĐT:", txtSdt);
        themO(form, "Vai trò:", cboVaiTro);
        themO(form, "Tên đăng nhập:", txtTenDN);
        themO(form, "Mật khẩu:", txtMK);
        themO(form, "Trạng thái:", cboTrangThai);
        form.add(new JLabel("(Khi sửa: để trống"));
        form.add(new JLabel("mật khẩu = giữ cũ)"));

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        JButton btnTim = new JButton("Tìm");
        btnThem.addActionListener(e -> luu(true));
        btnSua.addActionListener(e -> luu(false));
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { txtTim.setText(""); napBang(); lamMoi(); });
        btnTim.addActionListener(e -> napBang());
        nut.add(btnThem);
        nut.add(btnSua);
        nut.add(btnXoa);
        nut.add(btnMoi);
        nut.add(Box.createHorizontalStrut(20));
        nut.add(txtTim);
        nut.add(btnTim);

        JPanel tren = new JPanel(new BorderLayout());
        tren.add(form, BorderLayout.CENTER);
        tren.add(nut, BorderLayout.SOUTH);

        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.getSelectionModel().addListSelectionListener(e -> chonDong());

        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        add(lblTong, BorderLayout.SOUTH);
        napBang();
    }

    private void themO(JPanel p, String nhan, JComponent o) {
        p.add(new JLabel(nhan));
        p.add(o);
    }

    public void napBang() {
        try {
            List<NhanVien> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            for (NhanVien nv : ds) {
                model.addRow(new Object[] { nv.getMaNV(), nv.getHoTen(), nv.getSdt(),
                        nv.getVaiTro(), nv.getTenDN(), nv.getTrangThai() });
            }
            lblTong.setText("Tổng số: " + ds.size() + " nhân viên");
        } catch (SQLException e) {
            loi("Không đọc được dữ liệu:\n" + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtMa.setEditable(false);   // không cho sửa khóa chính
        txtTen.setText(model.getValueAt(r, 1).toString());
        txtSdt.setText(model.getValueAt(r, 2).toString());
        cboVaiTro.setSelectedItem(model.getValueAt(r, 3));
        txtTenDN.setText(model.getValueAt(r, 4).toString());
        cboTrangThai.setSelectedItem(model.getValueAt(r, 5));
        txtMK.setText("");
    }

    // Dùng chung cho Thêm và Sửa
    private void luu(boolean laThem) {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String tenDN = txtTenDN.getText().trim();
        String mk = new String(txtMK.getPassword());
        String vaiTro = (String) cboVaiTro.getSelectedItem();
        String trangThai = (String) cboTrangThai.getSelectedItem();

        if (!laThem && tbl.getSelectedRow() < 0) { loi("Chọn nhân viên cần sửa!"); return; }
        if (ma.isEmpty() || ten.isEmpty() || tenDN.isEmpty()) {
            loi("Mã NV, họ tên và tên đăng nhập không được để trống!");
            return;
        }
        if (ma.length() > 10 || ten.length() > 100 || tenDN.length() > 30) {
            loi("Mã tối đa 10, họ tên 100, tên đăng nhập 30 ký tự!");
            return;
        }
        if (!sdt.matches("0\\d{9}")) { loi("Số điện thoại gồm 10 chữ số, bắt đầu bằng 0!"); return; }
        if ((laThem || !mk.isEmpty()) && mk.length() < 6) {
            loi("Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }
        // Không tự khóa hoặc tự hạ quyền tài khoản đang đăng nhập
        if (!laThem && ma.equalsIgnoreCase(currentUser.getMaNV())
                && (!"ADMIN".equals(vaiTro) || !"Đang làm".equals(trangThai))) {
            loi("Không thể tự đổi vai trò hoặc khóa tài khoản đang đăng nhập!");
            return;
        }

        NhanVien nv = new NhanVien(ma, ten, sdt, vaiTro, tenDN, trangThai);
        try {
            if (laThem) {
                dao.them(nv, mk);
                xong("Đã thêm " + ma);
            } else {
                dao.sua(nv);
                if (!mk.isEmpty()) {
                    dao.doiMatKhau(ma, mk);
                }
                xong("Đã cập nhật " + ma);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) loi("Mã NV hoặc tên đăng nhập đã tồn tại!");
            else loi("Lỗi CSDL: " + e.getMessage());
        }
    }

    private void xoa() {
        if (tbl.getSelectedRow() < 0) { loi("Chọn nhân viên cần xóa!"); return; }
        String ma = txtMa.getText().trim();
        if (ma.equalsIgnoreCase(currentUser.getMaNV())) {
            loi("Không thể xóa tài khoản đang đăng nhập!");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this, "Xóa nhân viên " + ma + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;
        try {
            if (dao.xoa(ma)) xong("Đã xóa " + ma);
        } catch (SQLException e) {
            loi("Lỗi CSDL: " + e.getMessage());
        }
    }

    private void lamMoi() {
        tbl.clearSelection();
        txtMa.setText("");
        txtTen.setText("");
        txtSdt.setText("");
        txtTenDN.setText("");
        txtMK.setText("");
        txtMa.setEditable(true);
        cboVaiTro.setSelectedIndex(1);
        cboTrangThai.setSelectedIndex(0);
    }

    private void xong(String s) {
        napBang();
        lamMoi();
        JOptionPane.showMessageDialog(this, s);
    }

    private void loi(String s) {
        JOptionPane.showMessageDialog(this, s, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    // Chạy thử riêng màn hình này (Shift + F6), giả sử admin NV01 đang đăng nhập
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NhanVien admin = new NhanVien("NV01", "Admin", "0901111111",
                    "ADMIN", "admin", "Đang làm");
            JFrame f = new JFrame("Test Quản lý Nhân viên");
            f.setContentPane(new NhanVienPanel(admin));
            f.setSize(850, 500);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}