package app.ui;

import app.dao.KhachHangDAO;
import app.model.KhachHang;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KhachHangPanel extends JPanel {

    KhachHangDAO dao = new KhachHangDAO();

    // Ô nhập liệu
    JTextField txtMa = new JTextField();
    JTextField txtTen = new JTextField();
    JTextField txtSdt = new JTextField();
    JTextField txtEmail = new JTextField();
    JTextField txtDiaChi = new JTextField();
    JTextField txtTim = new JTextField(15);
    JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Hoạt động", "Ngừng hoạt động"});

    // Nút bấm
    JButton btnThem = new JButton("Thêm");
    JButton btnSua = new JButton("Sửa");
    JButton btnXoa = new JButton("Xóa");
    JButton btnMoi = new JButton("Làm mới");
    JButton btnTim = new JButton("Tìm");

    // Bảng
    String[] cot = {"Mã KH", "Họ tên", "SĐT", "Email", "Địa chỉ", "Trạng thái"};
    DefaultTableModel model = new DefaultTableModel(cot, 0);
    JTable table = new JTable(model);

    public KhachHangPanel() {
        taoGiaoDien();
        ganSuKien();
        napBang();
    }

    void taoGiaoDien() {
        JPanel pNhap = new JPanel(new GridLayout(6, 2, 5, 5));
        pNhap.add(new JLabel("Mã KH"));      pNhap.add(txtMa);
        pNhap.add(new JLabel("Họ tên"));     pNhap.add(txtTen);
        pNhap.add(new JLabel("SĐT"));        pNhap.add(txtSdt);
        pNhap.add(new JLabel("Email"));      pNhap.add(txtEmail);
        pNhap.add(new JLabel("Địa chỉ"));    pNhap.add(txtDiaChi);
        pNhap.add(new JLabel("Trạng thái")); pNhap.add(cboTrangThai);

        JPanel pNut = new JPanel();
        pNut.add(btnThem);
        pNut.add(btnSua);
        pNut.add(btnXoa);
        pNut.add(btnMoi);
        pNut.add(txtTim);
        pNut.add(btnTim);

        JPanel pTren = new JPanel(new BorderLayout());
        pTren.add(pNhap, BorderLayout.CENTER);
        pTren.add(pNut, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(pTren, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setDefaultEditor(Object.class, null); // không cho sửa trên bảng
    }

    void ganSuKien() {
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> napBang());
        table.getSelectionModel().addListSelectionListener(e -> chonDong());
    }

    public void napBang() {
        model.setRowCount(0);
        try {
            for (KhachHang kh : dao.timKiem(txtTim.getText().trim())) {
                model.addRow(new Object[]{kh.getMaKh(), kh.getHoTen(), kh.getSdt(),
                    kh.getEmail(), kh.getDiaChi(), kh.getTrangThai()});
            }
        } catch (SQLException e) {
            thongBao("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    // Đưa dòng đang chọn lên các ô nhập
    void chonDong() {
        int i = table.getSelectedRow();
        if (i >= 0) {
            txtMa.setText(layO(i, 0));
            txtTen.setText(layO(i, 1));
            txtSdt.setText(layO(i, 2));
            txtEmail.setText(layO(i, 3));
            txtDiaChi.setText(layO(i, 4));
            cboTrangThai.setSelectedItem(layO(i, 5));
            txtMa.setEditable(false);
        }
    }

    String layO(int dong, int cotSo) {
        Object giaTri = model.getValueAt(dong, cotSo);
        if (giaTri == null) {
            return "";
        }
        return giaTri.toString();
    }

    // Kiểm tra dữ liệu nhập
    boolean kiemTra() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();

        if (ma.isEmpty() || ten.isEmpty()) {
            thongBao("Mã KH và họ tên không được để trống");
            return false;
        }
        if (ma.length() > 10) {
            thongBao("Mã KH tối đa 10 ký tự");
            return false;
        }
        if (!sdt.matches("0[0-9]{9}")) {
            thongBao("SĐT phải gồm 10 chữ số, bắt đầu bằng 0");
            return false;
        }
        if (!email.isEmpty() && !email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            thongBao("Email không đúng định dạng");
            return false;
        }
        return true;
    }

    KhachHang layDuLieu() {
        return new KhachHang(txtMa.getText().trim(), txtTen.getText().trim(),
                txtSdt.getText().trim(), txtEmail.getText().trim(),
                txtDiaChi.getText().trim(), cboTrangThai.getSelectedItem().toString());
    }

    void them() {
        if (!kiemTra()) {
            return;
        }
        try {
            dao.them(layDuLieu());
            thongBao("Thêm thành công");
            lamMoi();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                thongBao("Mã khách hàng đã tồn tại");
            } else {
                thongBao("Lỗi: " + e.getMessage());
            }
        }
    }

    void sua() {
        if (table.getSelectedRow() < 0) {
            thongBao("Hãy chọn khách hàng cần sửa");
            return;
        }
        if (!kiemTra()) {
            return;
        }
        try {
            if (dao.sua(layDuLieu())) {
                thongBao("Sửa thành công");
            } else {
                thongBao("Không có dữ liệu được lưu");
            }
            lamMoi();
        } catch (SQLException e) {
            thongBao("Lỗi: " + e.getMessage());
        }
    }

    void xoa() {
        if (table.getSelectedRow() < 0) {
            thongBao("Hãy chọn khách hàng cần xóa");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this, "Xóa khách hàng này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.xoa(txtMa.getText());
            lamMoi();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                thongBao("Khách hàng đã có đơn bán, không thể xóa");
            } else {
                thongBao("Lỗi: " + e.getMessage());
            }
        }
    }

    void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtTim.setText("");
        cboTrangThai.setSelectedIndex(0);
        txtMa.setEditable(true);
        table.clearSelection();
        napBang();
    }

    void thongBao(String noiDung) {
        JOptionPane.showMessageDialog(this, noiDung);
    }

    // Chạy thử riêng panel: Shift + F6
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Quản lý khách hàng");
            f.add(new KhachHangPanel());
            f.setSize(850, 550);
            f.setLocationRelativeTo(null);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
        });
    }
}