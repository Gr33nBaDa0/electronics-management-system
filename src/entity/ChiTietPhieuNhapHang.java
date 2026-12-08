package entity;

import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuNhapHang {
    private PhieuNhapHang phieuNhapHang;
    private SanPham sanPham;
    private int soLuong;
    private double donGiaNhap;
    private String danhSachSerialTam;

    public ChiTietPhieuNhapHang() {}

    public ChiTietPhieuNhapHang(PhieuNhapHang phieuNhapHang) {
        this.phieuNhapHang = phieuNhapHang;
    }

    public ChiTietPhieuNhapHang(
            PhieuNhapHang phieuNhapHang, SanPham sanPham, int soLuong, double donGiaNhap) {
        this.phieuNhapHang = phieuNhapHang;
        this.sanPham = sanPham;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
    }

    public ChiTietPhieuNhapHang(
            PhieuNhapHang phieuNhapHang,
            SanPham sanPham,
            int soLuong,
            double donGiaNhap,
            String danhSachSerialTam) {
        this(phieuNhapHang, sanPham, soLuong, donGiaNhap);
        this.danhSachSerialTam = danhSachSerialTam;
    }

    public PhieuNhapHang getPhieuNhapHang() {
        return phieuNhapHang;
    }

    public void setPhieuNhapHang(PhieuNhapHang phieuNhapHang) {
        this.phieuNhapHang = phieuNhapHang;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getDonGiaNhap() {
        return donGiaNhap;
    }

    public void setDonGiaNhap(double donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
    }

    public String getDanhSachSerialTam() {
        return danhSachSerialTam;
    }

    public void setDanhSachSerialTam(String danhSachSerialTam) {
        this.danhSachSerialTam = danhSachSerialTam;
    }

    public List<String> tachDanhSachSerial() {
        List<String> ketQua = new ArrayList<>();
        if (danhSachSerialTam == null || danhSachSerialTam.trim().isEmpty()) {
            return ketQua;
        }
        String[] phan = danhSachSerialTam.split("[;,\\n\\r]+");
        for (String p : phan) {
            String so = p.trim();
            if (!so.isEmpty()) {
                ketQua.add(so);
            }
        }
        return ketQua;
    }

    public double getThanhTien() {
        return donGiaNhap * soLuong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChiTietPhieuNhapHang)) return false;
        ChiTietPhieuNhapHang that = (ChiTietPhieuNhapHang) o;
        String maPNA = phieuNhapHang == null ? null : phieuNhapHang.getMaPhieuNhap();
        String maPNB = that.phieuNhapHang == null ? null : that.phieuNhapHang.getMaPhieuNhap();
        String maSPA = sanPham == null ? null : sanPham.getMaSanPham();
        String maSPB = that.sanPham == null ? null : that.sanPham.getMaSanPham();
        return java.util.Objects.equals(maPNA, maPNB)
                && java.util.Objects.equals(maSPA, maSPB);
    }

    @Override
    public int hashCode() {
        String maPN = phieuNhapHang == null ? null : phieuNhapHang.getMaPhieuNhap();
        String maSP = sanPham == null ? null : sanPham.getMaSanPham();
        return java.util.Objects.hash(maPN, maSP);
    }

    @Override
    public String toString() {
        return String.valueOf(phieuNhapHang);
    }
}
