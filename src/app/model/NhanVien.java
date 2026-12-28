/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.model;

/**
 *
 * @author ASUS
 */


public class NhanVien {
    private String maNV;
    private String hoTen;
    private String sdt;
    private String vaiTro;     // ADMIN | BAN_HANG | KY_THUAT
    private String tenDN;
    private String trangThai;  // Đang làm | Đã khóa | Nghỉ việc

    public NhanVien(String maNV, String hoTen, String sdt,
                    String vaiTro, String tenDN, String trangThai) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.vaiTro = vaiTro;
        this.tenDN = tenDN;
        this.trangThai = trangThai;
    }

    public String getMaNV()      { return maNV; }
    public String getHoTen()     { return hoTen; }
    public String getSdt()       { return sdt; }
    public String getVaiTro()    { return vaiTro; }
    public String getTenDN()     { return tenDN; }
    public String getTrangThai() { return trangThai; }
}
    

