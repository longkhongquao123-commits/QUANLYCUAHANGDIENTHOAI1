package app.model;

public class KhachHang {
    // Thuộc tính, tương ứng các cột trong bảng khachhang
    private String maKh, hoTen, sdt, email, diaChi, trangThai;

    public KhachHang() {
    }

    public KhachHang(String maKh, String hoTen, String sdt,
            String email, String diaChi, String trangThai) {
        this.maKh = maKh;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
        this.trangThai = trangThai;
    }

    // Getter
    public String getMaKh() { return maKh; }
    public String getHoTen() { return hoTen; }
    public String getSdt() { return sdt; }
    public String getEmail() { return email; }
    public String getDiaChi() { return diaChi; }
    public String getTrangThai() { return trangThai; }

    // Setter
    public void setMaKh(String maKh) { this.maKh = maKh; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public void setEmail(String email) { this.email = email; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}