package app.dao;

import app.db.DBConnect;
import app.model.DonBan;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonBanDAO {

    public record KhachChon(String ma, String ten) {
        @Override public String toString() { return ma + " - " + ten; }
    }

    public record SanPhamChon(String ma, String ten, BigDecimal gia, int ton) {
        @Override public String toString() { return ma + " - " + ten + " (tồn: " + ton + ")"; }
    }

    public List<KhachChon> dsKhachHang() throws SQLException {
        List<KhachChon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT ma_kh, ten_kh FROM khachhang ORDER BY ma_kh");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new KhachChon(rs.getString(1), rs.getString(2)));
        }
        return ds;
    }

    public List<SanPhamChon> dsSanPham() throws SQLException {
        List<SanPhamChon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT ma_sp, ten_sp, gia_ban, so_luong_ton FROM sanpham ORDER BY ma_sp");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new SanPhamChon(rs.getString(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4)));
            }
        }
        return ds;
    }

    /** Trả về các dòng cho JTable; từ khóa rỗng thì lấy tất cả. */
    public List<Object[]> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT d.ma_don, d.ma_kh, k.ten_kh, d.ma_sp, s.ten_sp, d.so_luong, "
                + "d.don_gia, d.tong_tien, d.ngay_ban FROM donban d "
                + "LEFT JOIN khachhang k ON k.ma_kh = d.ma_kh "
                + "LEFT JOIN sanpham s ON s.ma_sp = d.ma_sp "
                + "WHERE d.ma_don LIKE ? OR d.ma_kh LIKE ? OR k.ten_kh LIKE ? OR s.ten_sp LIKE ? "
                + "ORDER BY d.ngay_ban DESC, d.ma_don";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, "%" + tuKhoa.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] dong = new Object[9];
                    for (int i = 0; i < 9; i++) dong[i] = rs.getObject(i + 1);
                    ds.add(dong);
                }
            }
        }
        return ds;
    }

    public void them(DonBan d) throws SQLException {
        giaoDich(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO donban(ma_don, ma_kh, ma_sp, so_luong, don_gia, tong_tien, ngay_ban) "
                    + "VALUES(?,?,?,?,?,?,?)")) {
                ps.setString(1, d.getMaDon());
                ps.setString(2, d.getMaKh());
                ps.setString(3, d.getMaSp());
                ps.setInt(4, d.getSoLuong());
                ps.setBigDecimal(5, d.getDonGia());
                ps.setBigDecimal(6, d.getTongTien());
                ps.setDate(7, Date.valueOf(d.getNgayBan()));
                ps.executeUpdate();
            }
            truKho(c, d.getMaSp(), d.getSoLuong());
        });
    }

    public void sua(DonBan d) throws SQLException {
        giaoDich(c -> {
            hoanKho(c, d.getMaDon()); // trả số lượng cũ trước, rồi trừ số lượng mới
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE donban SET ma_kh=?, ma_sp=?, so_luong=?, don_gia=?, tong_tien=?, ngay_ban=? "
                    + "WHERE ma_don=?")) {
                ps.setString(1, d.getMaKh());
                ps.setString(2, d.getMaSp());
                ps.setInt(3, d.getSoLuong());
                ps.setBigDecimal(4, d.getDonGia());
                ps.setBigDecimal(5, d.getTongTien());
                ps.setDate(6, Date.valueOf(d.getNgayBan()));
                ps.setString(7, d.getMaDon());
                ps.executeUpdate();
            }
            truKho(c, d.getMaSp(), d.getSoLuong());
        });
    }

    public void xoa(String maDon) throws SQLException {
        giaoDich(c -> {
            hoanKho(c, maDon);
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM donban WHERE ma_don=?")) {
                ps.setString(1, maDon);
                ps.executeUpdate();
            }
        });
    }

    private interface CongViec {
        void chay(Connection c) throws SQLException;
    }

    private void giaoDich(CongViec viec) throws SQLException {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                viec.chay(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Điều kiện so_luong_ton >= ? chặn bán quá tồn, kể cả khi 2 máy bán cùng lúc
    private void truKho(Connection c, String maSp, int soLuong) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE sanpham SET so_luong_ton = so_luong_ton - ? WHERE ma_sp=? AND so_luong_ton >= ?")) {
            ps.setInt(1, soLuong);
            ps.setString(2, maSp);
            ps.setInt(3, soLuong);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Số lượng tồn kho không đủ hoặc sản phẩm không tồn tại.");
            }
        }
    }

    private void hoanKho(Connection c, String maDon) throws SQLException {
        String maSp;
        int soLuong;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT ma_sp, so_luong FROM donban WHERE ma_don=? FOR UPDATE")) {
            ps.setString(1, maDon);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy đơn " + maDon);
                maSp = rs.getString(1);
                soLuong = rs.getInt(2);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE sanpham SET so_luong_ton = so_luong_ton + ? WHERE ma_sp=?")) {
            ps.setInt(1, soLuong);
            ps.setString(2, maSp);
            ps.executeUpdate();
        }
    }
}