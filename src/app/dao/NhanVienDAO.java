package app.dao;

import app.db.DBConnect;
import app.model.NhanVien;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NhanVienDAO {

    // Tìm theo mã, họ tên, SĐT hoặc tên đăng nhập; từ khóa rỗng = lấy tất cả
    public List<NhanVien> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT ma_nv, ho_ten, sdt, vai_tro, ten_dn, trang_thai FROM nhanvien"
                   + " WHERE ma_nv LIKE ? OR ho_ten LIKE ? OR sdt LIKE ? OR ten_dn LIKE ?"
                   + " ORDER BY ma_nv";
        List<NhanVien> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String key = "%" + tuKhoa + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new NhanVien(
                            rs.getString("ma_nv"),
                            rs.getString("ho_ten"),
                            rs.getString("sdt"),
                            rs.getString("vai_tro"),
                            rs.getString("ten_dn"),
                            rs.getString("trang_thai")));
                }
            }
        }
        return ds;
    }

    // Sinh salt ngẫu nhiên 32 ký tự
    private String taoSalt() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public boolean them(NhanVien nv, String matKhau) throws SQLException {
        String sql = "INSERT INTO nhanvien (ma_nv, ho_ten, sdt, vai_tro, ten_dn,"
                   + " salt, mat_khau, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String salt = taoSalt();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv.getMaNV());
            ps.setString(2, nv.getHoTen());
            ps.setString(3, nv.getSdt());
            ps.setString(4, nv.getVaiTro());
            ps.setString(5, nv.getTenDN());
            ps.setString(6, salt);
            ps.setString(7, TaiKhoanDAO.sha256(salt + matKhau));
            ps.setString(8, nv.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    // Sửa thông tin, giữ nguyên mật khẩu
    public boolean sua(NhanVien nv) throws SQLException {
        String sql = "UPDATE nhanvien SET ho_ten=?, sdt=?, vai_tro=?, ten_dn=?, trang_thai=?"
                   + " WHERE ma_nv=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getSdt());
            ps.setString(3, nv.getVaiTro());
            ps.setString(4, nv.getTenDN());
            ps.setString(5, nv.getTrangThai());
            ps.setString(6, nv.getMaNV());
            return ps.executeUpdate() > 0;
        }
    }

    // Đổi mật khẩu: sinh salt mới rồi băm
    public boolean doiMatKhau(String maNV, String matKhau) throws SQLException {
        String sql = "UPDATE nhanvien SET salt=?, mat_khau=? WHERE ma_nv=?";
        String salt = taoSalt();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, salt);
            ps.setString(2, TaiKhoanDAO.sha256(salt + matKhau));
            ps.setString(3, maNV);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maNV) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM nhanvien WHERE ma_nv = ?")) {
            ps.setString(1, maNV);
            return ps.executeUpdate() > 0;
        }
    }
}