package app.ui;

import app.dao.DonBanDAO;
import app.dao.DonBanDAO.KhachChon;
import app.dao.DonBanDAO.SanPhamChon;
import app.model.DonBan;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DonBanPanel extends JPanel {

    private final DonBanDAO dao = new DonBanDAO();
    private final JTextField txtMaDon = new JTextField();
    private final JComboBox<KhachChon> cboKhach = new JComboBox<>();
    private final JComboBox<SanPhamChon> cboSanPham = new JComboBox<>();
    private final JTextField txtSoLuong = new JTextField();
    private final JTextField txtDonGia = new JTextField();
    private final JTextField txtTongTien = new JTextField();
    private final JTextField txtNgayBan = new JTextField();
    private final JTextField txtTim = new JTextField(25);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{
        "Mã đơn", "Mã KH", "Khách hàng", "Mã SP", "Sản phẩm", "SL", "Đơn giá", "Tổng tiền", "Ngày bán"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public DonBanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        themO(form, "Mã đơn:", txtMaDon);
        themO(form, "Khách hàng:", cboKhach);
        themO(form, "Sản phẩm:", cboSanPham);
        themO(form, "Số lượng:", txtSoLuong);
        themO(form, "Đơn giá:", txtDonGia);
        themO(form, "Tổng tiền:", txtTongTien);
        themO(form, "Ngày bán (yyyy-MM-dd):", txtNgayBan);
        txtDonGia.setEditable(false);
        txtTongTien.setEditable(false);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nut.add(taoNut("Thêm", this::them));
        nut.add(taoNut("Sửa", this::sua));
        nut.add(taoNut("Hủy đơn", this::xoa));
        nut.add(taoNut("Làm mới", this::napBang));
        nut.add(new JLabel("   Tìm:"));
        nut.add(txtTim);
        nut.add(taoNut("Tìm kiếm", this::taiDuLieuBang));
        txtTim.addActionListener(e -> taiDuLieuBang());

        JPanel tren = new JPanel(new BorderLayout());
        tren.add(form, BorderLayout.CENTER);
        tren.add(nut, BorderLayout.SOUTH);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiDong();
        });
        cboSanPham.addActionListener(e -> {
            SanPhamChon sp = (SanPhamChon) cboSanPham.getSelectedItem();
            txtDonGia.setText(sp == null ? "" : sp.gia().toPlainString());
            tinhTien();
        });
        txtSoLuong.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { tinhTien(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { tinhTien(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { tinhTien(); }
        });

        napBang();
    }

    /** MainFrame gọi khi chuyển sang tab này. */
    public void napBang() {
        try {
            cboKhach.removeAllItems();
            for (KhachChon k : dao.dsKhachHang()) cboKhach.addItem(k);
            cboSanPham.removeAllItems();
            for (SanPhamChon s : dao.dsSanPham()) cboSanPham.addItem(s);
        } catch (SQLException e) {
            baoLoi(e);
        }
        txtTim.setText("");
        taiDuLieuBang();
        lamTrongForm();
    }

    private void taiDuLieuBang() {
        try {
            model.setRowCount(0);
            for (Object[] dong : dao.timKiem(txtTim.getText())) model.addRow(dong);
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void lamTrongForm() {
        table.clearSelection();
        txtMaDon.setEditable(true);
        txtMaDon.setText("");
        txtSoLuong.setText("");
        txtNgayBan.setText(LocalDate.now().toString());
        if (cboKhach.getItemCount() > 0) cboKhach.setSelectedIndex(0);
        if (cboSanPham.getItemCount() > 0) cboSanPham.setSelectedIndex(0);
    }

    private void hienThiDong() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        txtMaDon.setText(String.valueOf(model.getValueAt(r, 0)));
        txtMaDon.setEditable(false);
        for (int i = 0; i < cboKhach.getItemCount(); i++) {
            if (cboKhach.getItemAt(i).ma().equals(model.getValueAt(r, 1))) cboKhach.setSelectedIndex(i);
        }
        for (int i = 0; i < cboSanPham.getItemCount(); i++) {
            if (cboSanPham.getItemAt(i).ma().equals(model.getValueAt(r, 3))) cboSanPham.setSelectedIndex(i);
        }
        txtSoLuong.setText(String.valueOf(model.getValueAt(r, 5)));
        txtDonGia.setText(String.valueOf(model.getValueAt(r, 6))); // giữ giá lúc bán
        txtNgayBan.setText(String.valueOf(model.getValueAt(r, 8)));
        tinhTien();
    }

    private void tinhTien() {
        try {
            BigDecimal gia = new BigDecimal(txtDonGia.getText());
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            txtTongTien.setText(gia.multiply(BigDecimal.valueOf(sl)).toPlainString());
        } catch (NumberFormatException e) {
            txtTongTien.setText("");
        }
    }

    /** Kiểm tra dữ liệu nhập; trả về null nếu không hợp lệ. */
    private DonBan docForm() {
        String ma = txtMaDon.getText().trim();
        KhachChon kh = (KhachChon) cboKhach.getSelectedItem();
        SanPhamChon sp = (SanPhamChon) cboSanPham.getSelectedItem();
        if (ma.isEmpty() || ma.length() > 20) return canhBao("Mã đơn phải có từ 1 đến 20 ký tự.");
        if (kh == null) return canhBao("Chưa có khách hàng để chọn.");
        if (sp == null) return canhBao("Chưa có sản phẩm để chọn.");
        int sl;
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
        } catch (NumberFormatException e) {
            return canhBao("Số lượng phải là số nguyên.");
        }
        if (sl <= 0) return canhBao("Số lượng phải lớn hơn 0.");
        LocalDate ngay;
        try {
            ngay = LocalDate.parse(txtNgayBan.getText().trim());
        } catch (DateTimeParseException e) {
            return canhBao("Ngày bán không hợp lệ (yyyy-MM-dd).");
        }
        return new DonBan(ma, kh.ma(), sp.ma(), sl, new BigDecimal(txtDonGia.getText()), ngay);
    }

    private void them() {
        if (table.getSelectedRow() >= 0) {
            canhBao("Bấm \"Làm mới\" trước khi lập đơn mới.");
            return;
        }
        DonBan d = docForm();
        if (d == null) return;
        SanPhamChon sp = (SanPhamChon) cboSanPham.getSelectedItem();
        if (d.getSoLuong() > sp.ton()) {
            canhBao("Chỉ còn " + sp.ton() + " sản phẩm trong kho.");
            return;
        }
        try {
            dao.them(d);
            napBang();
            thongBao("Đã thêm đơn bán.");
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            canhBao("Hãy chọn đơn cần sửa.");
            return;
        }
        DonBan d = docForm();
        if (d == null) return;
        try {
            dao.sua(d);
            napBang();
            thongBao("Đã cập nhật đơn bán.");
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void xoa() {
        if (table.getSelectedRow() < 0) {
            canhBao("Hãy chọn đơn cần hủy.");
            return;
        }
        String ma = txtMaDon.getText();
        if (JOptionPane.showConfirmDialog(this, "Hủy đơn " + ma + " và hoàn hàng về kho?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.xoa(ma);
            napBang();
            thongBao("Đã hủy đơn.");
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private static void themO(JPanel p, String nhan, JComponent o) {
        p.add(new JLabel(nhan));
        p.add(o);
    }

    private static JButton taoNut(String ten, Runnable viec) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> viec.run());
        return b;
    }

    private DonBan canhBao(String s) {
        JOptionPane.showMessageDialog(this, s, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        return null;
    }

    private void thongBao(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    private void baoLoi(SQLException e) {
        String s = e.getErrorCode() == 1062 ? "Mã đơn đã tồn tại." : "Lỗi CSDL: " + e.getMessage();
        JOptionPane.showMessageDialog(this, s, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Test Đơn bán");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new DonBanPanel());
            f.setSize(1000, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}