package app.dao;

import app.db.DBConnect;
import app.model.KhachHang;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {

    // Tìm kiếm (từ khóa rỗng thì lấy tất cả)
    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        List<KhachHang> ds = new ArrayList<>();
        String sql = "SELECT * FROM khachhang WHERE ma_kh LIKE ? OR ho_ten LIKE ? OR sdt LIKE ?";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            ps.setString(2, "%" + tuKhoa + "%");
            ps.setString(3, "%" + tuKhoa + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KhachHang kh = new KhachHang();
                    kh.setMaKh(rs.getString("ma_kh"));
                    kh.setHoTen(rs.getString("ho_ten"));
                    kh.setSdt(rs.getString("sdt"));
                    kh.setEmail(rs.getString("email"));
                    kh.setDiaChi(rs.getString("dia_chi"));
                    kh.setTrangThai(rs.getString("trang_thai"));
                    ds.add(kh);
                }
            }
        }
        return ds;
    }

    // Thêm
    public boolean them(KhachHang kh) throws SQLException {
        String sql = "INSERT INTO khachhang(ma_kh, ho_ten, sdt, email, dia_chi, trang_thai) "
                + "VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kh.getMaKh());
            ps.setString(2, kh.getHoTen());
            ps.setString(3, kh.getSdt());
            ps.setString(4, kh.getEmail());
            ps.setString(5, kh.getDiaChi());
            ps.setString(6, kh.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    // Sửa
    public boolean sua(KhachHang kh) throws SQLException {
        String sql = "UPDATE khachhang SET ho_ten=?, sdt=?, email=?, dia_chi=?, trang_thai=? "
                + "WHERE ma_kh=?";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());
            ps.setString(5, kh.getTrangThai());
            ps.setString(6, kh.getMaKh());
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa
    public boolean xoa(String maKh) throws SQLException {
        String sql = "DELETE FROM khachhang WHERE ma_kh=?";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maKh);
            return ps.executeUpdate() > 0;
        }
    }
}