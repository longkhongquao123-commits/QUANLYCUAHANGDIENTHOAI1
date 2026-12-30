/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.ui;

/**
 *
 * @author ASUS
 */


import app.dao.NhaCungCapDAO;
import app.model.NhaCungCap;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class NhaCungCapPanel extends JPanel {
    private JTextField txtMa = new JTextField(10);
    private JTextField txtTen = new JTextField(16);
    private JTextField txtSdt = new JTextField(12);
    private JTextField txtEmail = new JTextField(16);
    private JTextField txtDiaChi = new JTextField(16);
    private JComboBox<String> cboTrangThai = new JComboBox<>(new String[] {
            "Đang hợp tác", "Ngừng hợp tác" });
    private JTextField txtTim = new JTextField(14);
    private JLabel lblTong = new JLabel();

    private DefaultTableModel model = new DefaultTableModel(new String[] {
            "Mã NCC", "Tên NCC", "Số ĐT", "Email", "Địa chỉ", "Trạng thái" }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable tbl = new JTable(model);
    private NhaCungCapDAO dao = new NhaCungCapDAO();

    public NhaCungCapPanel() {
        // --- Form nhập: lưới 3 hàng x 2 cặp (nhãn, ô nhập) ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin nhà cung cấp"));
        o(form, 0, 0, "Mã NCC:", txtMa);
        o(form, 0, 2, "Tên NCC:", txtTen);
        o(form, 1, 0, "Số ĐT:", txtSdt);
        o(form, 1, 2, "Email:", txtEmail);
        o(form, 2, 0, "Địa chỉ:", txtDiaChi);
        o(form, 2, 2, "Trạng thái:", cboTrangThai);

        // --- Hàng nút và ô tìm kiếm ---
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (String t : new String[] { "Thêm", "Sửa", "Xóa", "Làm mới" }) {
            JButton b = new JButton(t);
            b.addActionListener(e -> xuLy(t));
            nut.add(b);
        }
        nut.add(Box.createHorizontalStrut(20));
        nut.add(new JLabel("Tìm:")); nut.add(txtTim);
        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> napBang());
        nut.add(btnTim);

        JPanel tren = new JPanel(new BorderLayout());
        tren.add(form, BorderLayout.CENTER);
        tren.add(nut, BorderLayout.SOUTH);

        // --- Bảng: chọn 1 dòng thì đổ dữ liệu lên form ---
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setRowHeight(22);
        int[] rong = { 70, 150, 95, 150, 160, 100 };
        for (int i = 0; i < rong.length; i++)
            tbl.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });

        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        add(lblTong, BorderLayout.SOUTH);
        napBang();
    }

    // Thêm cặp (nhãn, ô nhập) vào hàng r, cột c của GridBagLayout
    private void o(JPanel p, int r, int c, String nhan, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = r; g.insets = new Insets(3, 6, 3, 6);
        g.gridx = c; g.anchor = GridBagConstraints.WEST; g.ipadx = 6;
        p.add(new JLabel(nhan), g);
        g.ipadx = 0;
        g.gridx = c + 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        p.add(comp, g);
    }

    // Đọc CSDL (qua DAO) rồi đổ vào JTable
    public void napBang() {
        try {
            List<NhaCungCap> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            for (NhaCungCap ncc : ds) {
                model.addRow(new Object[] {
                    ncc.getMaNCC(),
                    ncc.getTenNCC(),
                    ncc.getSdt(),
                    ncc.getEmail() == null ? "" : ncc.getEmail(),
                    ncc.getDiaChi() == null ? "" : ncc.getDiaChi(),
                    ncc.getTrangThai()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " nhà cung cấp");
        } catch (SQLException e) {
            loi("Không đọc được dữ liệu:\n" + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtMa.setEditable(false); // không sửa khóa chính
        txtTen.setText(model.getValueAt(r, 1).toString());
        txtSdt.setText(model.getValueAt(r, 2).toString());
        txtEmail.setText(model.getValueAt(r, 3).toString());
        txtDiaChi.setText(model.getValueAt(r, 4).toString());
        cboTrangThai.setSelectedItem(model.getValueAt(r, 5));
    }

    private void xuLy(String lenh) {
        try {
            switch (lenh) {
                case "Thêm" -> {
                    NhaCungCap ncc = docForm();
                    if (ncc != null && dao.them(ncc))
                        thongBao("Đã thêm " + ncc.getMaNCC());
                }
                case "Sửa" -> {
                    NhaCungCap ncc = docForm();
                    if (ncc != null && dao.sua(ncc))
                        thongBao("Đã cập nhật " + ncc.getMaNCC());
                }
                case "Xóa" -> xoaNCC();
                default -> lamMoi();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                loi("Mã NCC đã tồn tại!");
            else
                loi("Lỗi CSDL: " + e.getMessage());
        }
    }

    private void xoaNCC() throws SQLException {
        String ma = txtMa.getText().trim();
        if (ma.isEmpty()) {
            loi("Chọn nhà cung cấp cần xóa!");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Xóa nhà cung cấp " + ma + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION && dao.xoa(ma))
            thongBao("Đã xóa " + ma);
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private NhaCungCap docForm() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();
        String diaChi = txtDiaChi.getText().trim();

        if (ma.isEmpty()) {
            loi("Chưa nhập mã nhà cung cấp!");
            return null;
        }
        if (ten.isEmpty()) {
            loi("Chưa nhập tên nhà cung cấp!");
            return null;
        }
        if (!sdt.matches("\\d{10,11}")) {
            loi("Số điện thoại gồm 10 hoặc 11 chữ số!");
            return null;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            loi("Email không hợp lệ!");
            return null;
        }
        return new NhaCungCap(ma, ten, sdt, email, diaChi,
                (String) cboTrangThai.getSelectedItem());
    }

    private void lamMoi() {
        tbl.clearSelection();
        txtMa.setText("");
        txtTen.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtMa.setEditable(true);
        cboTrangThai.setSelectedIndex(0);
        txtMa.requestFocus();
    }

    private void thongBao(String s) {
        napBang();
        lamMoi();
        JOptionPane.showMessageDialog(this, s, "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loi(String s) {
        JOptionPane.showMessageDialog(this, s, "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // Hàm main tạm để tự chạy test độc lập (Shift + F6)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Test Quản lý Nhà cung cấp");
            f.setContentPane(new NhaCungCapPanel());
            f.setSize(760, 440);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}

