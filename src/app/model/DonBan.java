package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DonBan {
    private final String maDon, maKh, maSp;
    private final int soLuong;
    private final BigDecimal donGia;
    private final LocalDate ngayBan;

    public DonBan(String maDon, String maKh, String maSp, int soLuong,
                  BigDecimal donGia, LocalDate ngayBan) {
        this.maDon = maDon;
        this.maKh = maKh;
        this.maSp = maSp;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.ngayBan = ngayBan;
    }

    public String getMaDon() { return maDon; }
    public String getMaKh() { return maKh; }
    public String getMaSp() { return maSp; }
    public int getSoLuong() { return soLuong; }
    public BigDecimal getDonGia() { return donGia; }
    public LocalDate getNgayBan() { return ngayBan; }

    public BigDecimal getTongTien() {
        return donGia.multiply(BigDecimal.valueOf(soLuong));
    }
}