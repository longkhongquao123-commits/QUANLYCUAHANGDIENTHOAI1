/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.model;

/**
 *
 * @author ASUS
 */


public class NhaCungCap {
    private String maNCC;
    private String tenNCC;
    private String sdt;
    private String email;
    private String diaChi;
    private String trangThai;

    public NhaCungCap(String maNCC, String tenNCC, String sdt,
                      String email, String diaChi, String trangThai) {
        this.maNCC = maNCC;
        this.tenNCC = tenNCC;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
        this.trangThai = trangThai;
    }

    public String getMaNCC()     { return maNCC; }
    public String getTenNCC()    { return tenNCC; }
    public String getSdt()       { return sdt; }
    public String getEmail()     { return email; }
    public String getDiaChi()    { return diaChi; }
    public String getTrangThai() { return trangThai; }
}
    

