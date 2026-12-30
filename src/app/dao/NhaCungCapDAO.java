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
import app.model.NhaCungCap;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDAO {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng NhaCungCap
    private NhaCungCap docDong(ResultSet rs) throws SQLException {
        return new NhaCungCap(
                rs.getString("ma_ncc"),
                rs.getString("ten_ncc"),
                rs.getString("sdt"),
                rs.getString("email"),
                rs.getString("dia_chi"),
                rs.getString("trang_thai"));
    }

    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM nhacungcap"
                   + " WHERE ma_ncc LIKE ? OR ten_ncc LIKE ? OR sdt LIKE ?"
                   + " ORDER BY ma_ncc";
        List<NhaCungCap> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String key = "%" + tuKhoa + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<NhaCungCap> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(NhaCungCap ncc) throws SQLException {
        String sql = "INSERT INTO nhacungcap VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ncc.getMaNCC());
            ps.setString(2, ncc.getTenNCC());
            ps.setString(3, ncc.getSdt());
            ps.setString(4, ncc.getEmail());
            ps.setString(5, ncc.getDiaChi());
            ps.setString(6, ncc.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(NhaCungCap ncc) throws SQLException {
        String sql = "UPDATE nhacungcap SET ten_ncc=?, sdt=?, email=?,"
                   + " dia_chi=?, trang_thai=? WHERE ma_ncc=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getSdt());
            ps.setString(3, ncc.getEmail());
            ps.setString(4, ncc.getDiaChi());
            ps.setString(5, ncc.getTrangThai());
            ps.setString(6, ncc.getMaNCC());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maNCC) throws SQLException {
        String sql = "DELETE FROM nhacungcap WHERE ma_ncc = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNCC);
            return ps.executeUpdate() > 0;
        }
    }
}

