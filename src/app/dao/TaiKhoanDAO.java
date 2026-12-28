/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.dao;

/**
 *
 * @author ASUS
 */


import app.db.DBConnect;
import app.model.NhanVien;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.HexFormat;

public class TaiKhoanDAO {

    // Trả về đối tượng NhanVien nếu đúng tên đăng nhập + mật khẩu, null nếu sai
    public NhanVien dangNhap(String tenDN, char[] matKhau) throws SQLException {
        String sql = "SELECT ma_nv, ho_ten, sdt, vai_tro, ten_dn, salt, mat_khau, trang_thai"
                   + " FROM nhanvien WHERE ten_dn = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDN);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String salt = rs.getString("salt");
                String bam = sha256(salt + new String(matKhau));
                if (!bam.equals(rs.getString("mat_khau"))) return null;
                return new NhanVien(
                        rs.getString("ma_nv"),
                        rs.getString("ho_ten"),
                        rs.getString("sdt"),
                        rs.getString("vai_tro"),
                        rs.getString("ten_dn"),
                        rs.getString("trang_thai"));
            }
        }
    }

    // TV 4 gọi lại TaiKhoanDAO.sha256(salt + matKhau) khi tạo hoặc đổi mật khẩu
    public static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(b);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

