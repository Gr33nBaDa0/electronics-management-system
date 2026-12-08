package entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class SanPhamSerial {
    private String soSerial;
    private SanPham sanPham;
    private String maPhieuNhap;
    private LocalDateTime ngayNhap;
    private String trangThai;
    private String maHoaDonHienTai;

    public SanPhamSerial() {}

    public SanPhamSerial(String soSerial) {
        this.soSerial = soSerial;
    }

    public SanPhamSerial(String soSerial, SanPham sanPham, String maPhieuNhap, LocalDateTime ngayNhap,
            String trangThai, String maHoaDonHienTai) {
        this.soSerial = soSerial;
        this.sanPham = sanPham;
        this.maPhieuNhap = maPhieuNhap;
        this.ngayNhap = ngayNhap;
        this.trangThai = trangThai;
        this.maHoaDonHienTai = maHoaDonHienTai;
    }

    public String getSoSerial() {
        return soSerial;
    }

    public void setSoSerial(String soSerial) {
        this.soSerial = soSerial;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public String getMaPhieuNhap() {
        return maPhieuNhap;
    }

    public void setMaPhieuNhap(String maPhieuNhap) {
        this.maPhieuNhap = maPhieuNhap;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaHoaDonHienTai() {
        return maHoaDonHienTai;
    }

    public void setMaHoaDonHienTai(String maHoaDonHienTai) {
        this.maHoaDonHienTai = maHoaDonHienTai;
    }

    public int getSoNgayTon(LocalDate homNay) {
        if (ngayNhap == null || homNay == null) {
            return 0;
        }
        return Math.max(0, (int) ChronoUnit.DAYS.between(ngayNhap.toLocalDate(), homNay));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SanPhamSerial)) return false;
        SanPhamSerial that = (SanPhamSerial) o;
        return java.util.Objects.equals(soSerial, that.soSerial);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(soSerial);
    }

    @Override
    public String toString() {
        return soSerial == null ? "" : soSerial;
    }
}
