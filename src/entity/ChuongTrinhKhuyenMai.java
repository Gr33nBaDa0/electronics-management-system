package entity;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChuongTrinhKhuyenMai {
    public static final String GIAM_PHAN_TRAM = "GIAM_PHAN_TRAM",
            GIAM_TIEN = "GIAM_TIEN",
            MUA_TANG = "MUA_TANG";

    private String maKhuyenMai;
    private String tenChuongTrinh;
    private double giaTriGiam;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private String trangThai;
    private String mucTieu = "Giải phóng hàng tồn kho";
    private String loaiKhuyenMai = GIAM_PHAN_TRAM;
    private double donToiThieu;
    private Double giamToiDa;
    private String maSanPhamTang;
    private int soLuongTang;
    private List<String> dsMaSanPham = new ArrayList<>();

    public ChuongTrinhKhuyenMai() {}

    public ChuongTrinhKhuyenMai(String maKhuyenMai) {
        this.maKhuyenMai = maKhuyenMai;
    }

    public ChuongTrinhKhuyenMai(
            String maKhuyenMai,
            String tenChuongTrinh,
            double giaTriGiam,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            String trangThai) {
        this.maKhuyenMai = maKhuyenMai;
        this.tenChuongTrinh = tenChuongTrinh;
        this.giaTriGiam = giaTriGiam;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.trangThai = trangThai;
    }

    public ChuongTrinhKhuyenMai(
            String maKhuyenMai,
            String tenChuongTrinh,
            double giaTriGiam,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            String trangThai,
            String mucTieu,
            String loaiKhuyenMai,
            double donToiThieu,
            Double giamToiDa,
            String maSanPhamTang,
            int soLuongTang) {
        this(maKhuyenMai, tenChuongTrinh, giaTriGiam, ngayBatDau, ngayKetThuc, trangThai);
        this.mucTieu =
                (mucTieu == null || mucTieu.trim().isEmpty())
                        ? "Giải phóng hàng tồn kho"
                        : mucTieu.trim();
        this.loaiKhuyenMai =
                (loaiKhuyenMai == null || loaiKhuyenMai.trim().isEmpty())
                        ? GIAM_PHAN_TRAM
                        : loaiKhuyenMai.trim();
        this.donToiThieu = donToiThieu;
        this.giamToiDa = giamToiDa;
        this.maSanPhamTang = maSanPhamTang;
        this.soLuongTang = soLuongTang;
    }

    public String getMaKhuyenMai() {
        return maKhuyenMai;
    }

    public void setMaKhuyenMai(String maKhuyenMai) {
        this.maKhuyenMai = maKhuyenMai;
    }

    public String getTenChuongTrinh() {
        return tenChuongTrinh;
    }

    public void setTenChuongTrinh(String tenChuongTrinh) {
        this.tenChuongTrinh = tenChuongTrinh;
    }

    public double getGiaTriGiam() {
        return giaTriGiam;
    }

    public void setGiaTriGiam(double giaTriGiam) {
        this.giaTriGiam = giaTriGiam;
    }

    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMucTieu() {
        return mucTieu;
    }

    public void setMucTieu(String mucTieu) {
        this.mucTieu =
                (mucTieu == null || mucTieu.trim().isEmpty())
                        ? "Giải phóng hàng tồn kho"
                        : mucTieu.trim();
    }

    public String getLoaiKhuyenMai() {
        return loaiKhuyenMai;
    }

    public void setLoaiKhuyenMai(String loaiKhuyenMai) {
        this.loaiKhuyenMai = loaiKhuyenMai == null ? null : loaiKhuyenMai.trim();
    }

    public double getDonToiThieu() {
        return donToiThieu;
    }

    public void setDonToiThieu(double donToiThieu) {
        this.donToiThieu = donToiThieu;
    }

    public Double getGiamToiDa() {
        return giamToiDa;
    }

    public void setGiamToiDa(Double giamToiDa) {
        this.giamToiDa = giamToiDa;
    }

    public String getMaSanPhamTang() {
        return maSanPhamTang;
    }

    public void setMaSanPhamTang(String maSanPhamTang) {
        this.maSanPhamTang =
                (maSanPhamTang == null || maSanPhamTang.trim().isEmpty())
                        ? null
                        : maSanPhamTang.trim();
    }

    public int getSoLuongTang() {
        return soLuongTang;
    }

    public void setSoLuongTang(int soLuongTang) {
        this.soLuongTang = soLuongTang;
    }

    public List<String> getDsMaSanPham() {
        return dsMaSanPham;
    }

    public void setDsMaSanPham(List<String> dsMaSanPham) {
        this.dsMaSanPham = dsMaSanPham == null ? new ArrayList<>() : new ArrayList<>(dsMaSanPham);
    }

    public boolean isDangHieuLuc(LocalDate ngay) {
        if (ngay == null || ngayBatDau == null || ngayKetThuc == null) {
            return false;
        }
        if (!"Đang áp dụng".equals(trangThai)
                || ngay.isBefore(ngayBatDau)
                || ngay.isAfter(ngayKetThuc)) {
            return false;
        }
        if (!Double.isFinite(donToiThieu) || donToiThieu < 0) {
            return false;
        }
        if (GIAM_PHAN_TRAM.equals(loaiKhuyenMai)) {
            return Double.isFinite(giaTriGiam) && giaTriGiam > 0 && giaTriGiam <= 100.0;
        }
        if (GIAM_TIEN.equals(loaiKhuyenMai)) {
            return Double.isFinite(giaTriGiam) && giaTriGiam > 0;
        }
        if (MUA_TANG.equals(loaiKhuyenMai)) {
            return maSanPhamTang != null && !maSanPhamTang.isBlank() && soLuongTang > 0;
        }
        return false;
    }

    public boolean apDungChoSanPham(String maSP) {
        if (maSP == null || maSP.isBlank()) {
            return false;
        }
        if (dsMaSanPham == null || dsMaSanPham.isEmpty()) {
            return true;
        }
        String maChuan = maSP.trim();
        for (int i = 0; i < dsMaSanPham.size(); i++) {
            String p = dsMaSanPham.get(i);
            if (p != null && maChuan.equalsIgnoreCase(p.trim())) {
                return true;
            }
        }
        return false;
    }

    public double tinhTongTienHangHopLe(List<ChiTietHoaDon> gio) {
        if (gio == null || gio.isEmpty()) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (d == null || d.getSanPham() == null) {
                continue;
            }
            if (d.getDonGia() <= 0 || d.getSoLuong() <= 0) {
                continue;
            }
            if (apDungChoSanPham(d.getSanPham().getMaSanPham())) {
                tong = HoaDon.lamTronTien(tong + d.getTienHang());
            }
        }
        return HoaDon.lamTronTien(tong);
    }

    public double tinhTongTienHangToanGio(List<ChiTietHoaDon> gio) {
        if (gio == null || gio.isEmpty()) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (d == null || d.getSanPham() == null) {
                continue;
            }
            if (d.getDonGia() <= 0 || d.getSoLuong() <= 0) {
                continue;
            }
            tong = HoaDon.lamTronTien(tong + d.getTienHang());
        }
        return HoaDon.lamTronTien(tong);
    }

    public boolean duTonQuaTang(SanPham qua, int soLuongDaMuaCungMa) {
        if (!MUA_TANG.equals(getLoaiKhuyenMai())) return true;
        return qua != null && qua.getMaSanPham().equalsIgnoreCase(getMaSanPhamTang())
                && "Đang bán".equals(qua.getTrangThai()) && getSoLuongTang() > 0
                && (long) soLuongDaMuaCungMa + getSoLuongTang() <= qua.getSoLuongTon();
    }

    public boolean duDieuKienApDung(List<ChiTietHoaDon> gio, LocalDate ngay) {
        if (!isDangHieuLuc(ngay) || gio == null || gio.isEmpty()) {
            return false;
        }
        boolean coSanPhamHopLe = false;
        double tongToanGio = 0.0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (d == null || d.getSanPham() == null) {
                continue;
            }
            if (d.getDonGia() <= 0 || d.getSoLuong() <= 0) {
                continue;
            }
            tongToanGio = HoaDon.lamTronTien(tongToanGio + d.getTienHang());
            if (apDungChoSanPham(d.getSanPham().getMaSanPham())) {
                coSanPhamHopLe = true;
            }
        }
        return coSanPhamHopLe && HoaDon.soSanhTien(tongToanGio, donToiThieu) >= 0;
    }

    public double tinhSoTienGiam(List<ChiTietHoaDon> gio) {
        if (MUA_TANG.equals(loaiKhuyenMai)) {
            return 0.0;
        }
        if (donToiThieu > 0 && HoaDon.soSanhTien(tinhTongTienHangToanGio(gio), donToiThieu) < 0) {
            return 0.0;
        }
        double tienHopLe = tinhTongTienHangHopLe(gio);
        if (tienHopLe <= 0) {
            return 0.0;
        }
        if (GIAM_PHAN_TRAM.equals(loaiKhuyenMai)) {
            double giam = HoaDon.lamTronTien(tienHopLe * giaTriGiam / 100.0);
            if (giamToiDa != null && giamToiDa > 0) {
                giam = Math.min(giam, giamToiDa);
            }
            return HoaDon.lamTronTien(Math.min(giam, tienHopLe));
        }
        if (GIAM_TIEN.equals(loaiKhuyenMai)) {
            double giam = giaTriGiam;
            if (giamToiDa != null && giamToiDa > 0) {
                giam = Math.min(giam, giamToiDa);
            }
            return HoaDon.lamTronTien(Math.min(giam, tienHopLe));
        }
        return 0.0;
    }

    public double tinhGiaSauGiamCho1SanPham(SanPham sp) {
        return tinhGiaSauGiamCho1SanPham(sp, false);
    }

    public double tinhGiaSauGiamCho1SanPham(SanPham sp, boolean xemThamKhao) {
        if (sp == null) {
            return 0.0;
        }
        double giaGoc = HoaDon.lamTronTien(Math.max(0.0, sp.getDonGiaBan()));
        if (!apDungChoSanPham(sp.getMaSanPham())) {
            return giaGoc;
        }
        if (!xemThamKhao && donToiThieu > 0 && HoaDon.soSanhTien(giaGoc, donToiThieu) < 0) {
            return giaGoc;
        }
        if (MUA_TANG.equals(loaiKhuyenMai)) {
            return giaGoc;
        }
        if (GIAM_PHAN_TRAM.equals(loaiKhuyenMai)) {
            double giam = HoaDon.lamTronTien(giaGoc * giaTriGiam / 100.0);
            if (giamToiDa != null && giamToiDa > 0) {
                giam = Math.min(giam, giamToiDa);
            }
            giam = Math.min(giam, giaGoc);
            return HoaDon.lamTronTien(giaGoc - giam);
        }
        if (GIAM_TIEN.equals(loaiKhuyenMai)) {
            double giam = giaTriGiam;
            if (giamToiDa != null && giamToiDa > 0) {
                giam = Math.min(giam, giamToiDa);
            }
            giam = Math.min(giam, giaGoc);
            return HoaDon.lamTronTien(giaGoc - giam);
        }
        return giaGoc;
    }

    public String getTenLoaiHienThi() {
        if (GIAM_PHAN_TRAM.equals(loaiKhuyenMai)) {
            return "Giảm theo %";
        }
        if (GIAM_TIEN.equals(loaiKhuyenMai)) {
            return "Giảm tiền trực tiếp";
        }
        if (MUA_TANG.equals(loaiKhuyenMai)) {
            return "Mua sản phẩm tặng sản phẩm";
        }
        return String.valueOf(loaiKhuyenMai);
    }

    public String getTomTatUuDai() {
        if (MUA_TANG.equals(loaiKhuyenMai)) {
            String spTang =
                    (maSanPhamTang == null || maSanPhamTang.isBlank())
                            ? "Quà tặng"
                            : maSanPhamTang.trim();
            String s = "Tặng " + soLuongTang + " × " + spTang;
            if (donToiThieu > 0) {
                s += " cho đơn từ " + dinhDangSo(donToiThieu) + " đ";
            }
            return s;
        }
        if (GIAM_TIEN.equals(loaiKhuyenMai)) {
            String s = "Giảm " + dinhDangSo(giaTriGiam) + " đ";
            if (giamToiDa != null
                    && giamToiDa > 0
                    && HoaDon.soSanhTien(giamToiDa, giaTriGiam) < 0) {
                s += " (tối đa " + dinhDangSo(giamToiDa) + " đ)";
            }
            if (donToiThieu > 0) {
                s += " cho đơn từ " + dinhDangSo(donToiThieu) + " đ";
            }
            return s;
        }
        String s = "Giảm " + dinhDangSo(giaTriGiam) + "%";
        if (giamToiDa != null && giamToiDa > 0) {
            s += " (tối đa " + dinhDangSo(giamToiDa) + " đ)";
        }
        if (donToiThieu > 0) {
            s +=
                    (giamToiDa != null && giamToiDa > 0 ? " · đơn từ " : " cho đơn từ ")
                            + dinhDangSo(donToiThieu)
                            + " đ";
        }
        return s;
    }

    private static String dinhDangSo(double n) {
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.US);
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", sym).format(Math.round(HoaDon.lamTronTien(n)));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChuongTrinhKhuyenMai)) return false;
        ChuongTrinhKhuyenMai that = (ChuongTrinhKhuyenMai) o;
        return java.util.Objects.equals(maKhuyenMai, that.maKhuyenMai);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(maKhuyenMai);
    }

    @Override
    public String toString() {
        return String.valueOf(tenChuongTrinh);
    }
}
