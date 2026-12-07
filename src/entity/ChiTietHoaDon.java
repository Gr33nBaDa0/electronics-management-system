package entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChiTietHoaDon {
    private HoaDon hoaDon;
    private SanPham sanPham;
    private int soLuong;
    private ChuongTrinhKhuyenMai chuongTrinhKhuyenMai;
    private double donGia;
    private double giaVonLucBan;

    public double getGiaVonLucBan() { return giaVonLucBan; }
    public void setGiaVonLucBan(double giaVon) { this.giaVonLucBan = giaVon; }
    private boolean laQuaTang;
    private String danhSachSerial;

    public ChiTietHoaDon() {}

    public ChiTietHoaDon(HoaDon hoaDon) {
        this.hoaDon = hoaDon;
    }

    public ChiTietHoaDon(
            HoaDon hoaDon,
            SanPham sanPham,
            int soLuong,
            ChuongTrinhKhuyenMai chuongTrinhKhuyenMai,
            double donGia) {
        this.hoaDon = hoaDon;
        this.sanPham = sanPham;
        this.soLuong = soLuong;
        this.chuongTrinhKhuyenMai = chuongTrinhKhuyenMai;
        this.donGia = donGia;
    }

    public ChiTietHoaDon(
            HoaDon hoaDon,
            SanPham sanPham,
            int soLuong,
            double donGia,
            boolean laQuaTang,
            String danhSachSerial) {
        this.hoaDon = hoaDon;
        this.sanPham = sanPham;
        this.soLuong = soLuong;
        this.laQuaTang = laQuaTang;
        this.donGia = laQuaTang ? 0.0 : donGia;
        this.danhSachSerial = danhSachSerial;
    }

    public HoaDon getHoaDon() {
        return hoaDon;
    }

    public void setHoaDon(HoaDon hoaDon) {
        this.hoaDon = hoaDon;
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

    public ChuongTrinhKhuyenMai getChuongTrinhKhuyenMai() {
        return chuongTrinhKhuyenMai;
    }

    public void setChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai chuongTrinhKhuyenMai) {
        this.chuongTrinhKhuyenMai = chuongTrinhKhuyenMai;
    }

    public double getDonGia() {
        return laQuaTang ? 0.0 : donGia;
    }

    public void setDonGia(double donGia) {
        this.donGia = this.laQuaTang ? 0.0 : donGia;
    }

    public boolean isLaQuaTang() {
        return laQuaTang;
    }

    public void setLaQuaTang(boolean laQuaTang) {
        this.laQuaTang = laQuaTang;
        if (laQuaTang) {
            this.donGia = 0.0;
        }
    }

    public String getDanhSachSerial() {
        return danhSachSerial;
    }

    public void setDanhSachSerial(String danhSachSerial) {
        this.danhSachSerial =
                (danhSachSerial == null || danhSachSerial.trim().isEmpty())
                        ? null
                        : danhSachSerial.trim();
    }

    public List<String> tachDanhSachSerial() {
        List<String> ds = new ArrayList<>();
        if (danhSachSerial == null || danhSachSerial.trim().isEmpty()) {
            return ds;
        }
        String[] phan = danhSachSerial.split("[;,\\n\\r]+");
        for (int i = 0; i < phan.length; i++) {
            String so = phan[i].trim();
            if (!so.isEmpty()) {
                ds.add(so);
            }
        }
        return ds;
    }

    public double getGiamGia() {
        if (laQuaTang || chuongTrinhKhuyenMai == null) return 0.0;
        return HoaDon.lamTronTien(
                getDonGia() * soLuong * chuongTrinhKhuyenMai.getGiaTriGiam() / 100.0);
    }

    public double getThanhTienChiTiet() {
        if (laQuaTang) return 0.0;
        return HoaDon.lamTronTien(getTienHang() - getGiamGia());
    }

    public double getTienHang() {
        if (laQuaTang) return 0.0;
        return HoaDon.lamTronTien(donGia * soLuong);
    }

    public double getTienThucTraPhanBo(List<ChiTietHoaDon> ds, HoaDon h) {
        if (laQuaTang) return 0.0;
        for (Object[] dong : h.phanBoTienThucTra(ds)) {
            if (sanPham.getMaSanPham().equals(dong[0])) {
                return ((Number) dong[1]).doubleValue();
            }
        }
        throw new IllegalArgumentException("Dòng hàng không thuộc hóa đơn.");
    }

    public int getSoLuongConDuocTra(List<ChiTietDoiTra> cacLanTra) {
        int daTra = 0;
        for (ChiTietDoiTra d : cacLanTra) {
            ChiTietHoaDon goc = d.getChiTietHoaDon();
            PhieuDoiTra p = d.getPhieuDoiTra();
            if (p != null
                    && !"Từ chối".equals(p.getTrangThai())
                    && hoaDon.getMaHoaDon().equals(goc.getHoaDon().getMaHoaDon())
                    && sanPham.getMaSanPham().equals(goc.getSanPham().getMaSanPham())
                    && laQuaTang == d.isLaQuaTang()) {
                daTra += d.getSoLuongTra();
            }
        }
        return soLuong - daTra;
    }

    public LocalDate getHanBaoHanhThamKhao() {
        if (hoaDon == null
                || hoaDon.getNgayThanhToan() == null
                || sanPham == null
                || sanPham.getThoiHanBaoHanh() <= 0) {
            return null;
        }
        return hoaDon.getNgayThanhToan().toLocalDate().plusMonths(sanPham.getThoiHanBaoHanh());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChiTietHoaDon)) return false;
        ChiTietHoaDon that = (ChiTietHoaDon) o;
        String maHDA = hoaDon == null ? null : hoaDon.getMaHoaDon();
        String maHDB = that.hoaDon == null ? null : that.hoaDon.getMaHoaDon();
        String maSPA = sanPham == null ? null : sanPham.getMaSanPham();
        String maSPB = that.sanPham == null ? null : that.sanPham.getMaSanPham();
        return laQuaTang == that.laQuaTang
                && java.util.Objects.equals(maHDA, maHDB)
                && java.util.Objects.equals(maSPA, maSPB);
    }

    @Override
    public int hashCode() {
        String maHD = hoaDon == null ? null : hoaDon.getMaHoaDon();
        String maSP = sanPham == null ? null : sanPham.getMaSanPham();
        return java.util.Objects.hash(maHD, maSP, laQuaTang);
    }

    @Override
    public String toString() {
        if (sanPham == null) {
            return "";
        }
        String tienTo = laQuaTang ? "[Quà tặng khuyến mãi] " : "";
        return tienTo + sanPham.getMaSanPham() + " · " + sanPham.getTenSanPham() + " × " + soLuong;
    }
}
