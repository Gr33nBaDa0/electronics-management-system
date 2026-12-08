package entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HoaDon {
    private String maHoaDon;
    private KhachHang khachHang;
    private NhanVien nhanVien;
    private LocalDateTime ngayLap;
    private String hinhThucThanhToan;
    private String trangThaiThanhToan;
    private double thueSuatVAT;
    private PhanCongCa phanCongCa;
    private int diemSuDung;
    private ChuongTrinhKhuyenMai khuyenMai;
    private double soTienGiamKM;

    public HoaDon() {}

    public HoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public HoaDon(
            String maHoaDon,
            KhachHang khachHang,
            NhanVien nhanVien,
            LocalDateTime ngayLap,
            String hinhThucThanhToan,
            String trangThaiThanhToan,
            double thueSuatVAT,
            PhanCongCa phanCongCa,
            int diemSuDung) {
        this.maHoaDon = maHoaDon;
        this.khachHang = khachHang;
        this.nhanVien = nhanVien;
        this.ngayLap = ngayLap;
        this.hinhThucThanhToan = hinhThucThanhToan;
        this.trangThaiThanhToan = trangThaiThanhToan;
        this.thueSuatVAT = thueSuatVAT;
        this.phanCongCa = phanCongCa;
        this.diemSuDung = diemSuDung;
    }

    public HoaDon(
            String maHoaDon,
            KhachHang khachHang,
            NhanVien nhanVien,
            LocalDateTime ngayLap,
            String hinhThucThanhToan,
            String trangThaiThanhToan,
            double thueSuatVAT,
            PhanCongCa phanCongCa,
            int diemSuDung,
            ChuongTrinhKhuyenMai khuyenMai,
            double soTienGiamKM) {
        this(
                maHoaDon,
                khachHang,
                nhanVien,
                ngayLap,
                hinhThucThanhToan,
                trangThaiThanhToan,
                thueSuatVAT,
                phanCongCa,
                diemSuDung);
        this.khuyenMai = khuyenMai;
        this.soTienGiamKM = soTienGiamKM;
    }

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    private LocalDateTime ngayThanhToan;
    private Double soTienDaThu;

    public void setSoTienDaThu(Double soTienDaThu) {
        this.soTienDaThu = soTienDaThu;
    }

    public boolean apDungLamTronNghin() {
        return soTienDaThu != null || !"Đã thanh toán".equals(trangThaiThanhToan);
    }

    public LocalDateTime getNgayThanhToan() { return ngayThanhToan; }

    public void setNgayThanhToan(LocalDateTime ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public String getHinhThucThanhToan() {
        return hinhThucThanhToan;
    }

    public void setHinhThucThanhToan(String hinhThucThanhToan) {
        this.hinhThucThanhToan = hinhThucThanhToan;
    }

    public String getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public double getThueSuatVAT() {
        return thueSuatVAT;
    }

    public void setThueSuatVAT(double thueSuatVAT) {
        this.thueSuatVAT = thueSuatVAT;
    }

    public PhanCongCa getPhanCongCa() {
        return phanCongCa;
    }

    public void setPhanCongCa(PhanCongCa phanCongCa) {
        this.phanCongCa = phanCongCa;
    }

    public int getDiemSuDung() {
        return diemSuDung;
    }

    public void setDiemSuDung(int diemSuDung) {
        this.diemSuDung = diemSuDung;
    }

    public ChuongTrinhKhuyenMai getKhuyenMai() {
        return khuyenMai;
    }

    public void setKhuyenMai(ChuongTrinhKhuyenMai khuyenMai) {
        this.khuyenMai = khuyenMai;
    }

    public double getSoTienGiamKM() {
        return soTienGiamKM;
    }

    public void setSoTienGiamKM(double soTienGiamKM) {
        this.soTienGiamKM = soTienGiamKM;
    }

    public double getTongTienHang(List<ChiTietHoaDon> ds) {
        if (ds == null || ds.isEmpty()) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            if (d != null && !d.isLaQuaTang()) {
                tong = lamTronTien(tong + d.getTienHang());
            }
        }
        return lamTronTien(tong);
    }

    public double getTongGiamKhuyenMai(List<ChiTietHoaDon> ds) {
        double tongHang = getTongTienHang(ds);
        if (tongHang <= 0) {
            return 0.0;
        }
        double giam = 0.0;
        if (soTienGiamKM > 0) {
            giam = lamTronTien(soTienGiamKM);
        } else if (khuyenMai != null) {
            giam = lamTronTien(khuyenMai.tinhSoTienGiam(ds));
        }
        if (giam < 0) {
            giam = 0.0;
        }
        return lamTronTien(Math.min(giam, tongHang));
    }

    public double getTongTienSauKhuyenMai(List<ChiTietHoaDon> ds) {
        return lamTronTien(getTongTienHang(ds) - getTongGiamKhuyenMai(ds));
    }

    public double getTienGiamTuDiem() {
        return diemSuDung * 1000.0;
    }

    public double getTongTruocVAT(List<ChiTietHoaDon> ds) {
        return lamTronTien(getTongTienSauKhuyenMai(ds) - getTienGiamTuDiem());
    }

    public double getTienVAT(List<ChiTietHoaDon> ds) {
        return lamTronTien(getTongTruocVAT(ds) * thueSuatVAT);
    }

    public double getTongThanhToan(List<ChiTietHoaDon> ds) {
        if (soTienDaThu != null) return soTienDaThu;
        double tong = tongTruocLamTron(ds);
        return apDungLamTronNghin() ? lamTronNghin(tong) : tong;
    }

    private double tongTruocLamTron(List<ChiTietHoaDon> ds) {
        return lamTronTien(getTongTruocVAT(ds) + getTienVAT(ds));
    }

    public double getDieuChinhLamTron(List<ChiTietHoaDon> ds) {
        return lamTronTien(getTongThanhToan(ds) - tongTruocLamTron(ds));
    }

    public static double lamTronNghin(double soTien) {
        return Math.floor(lamTronTien(soTien) / 1000.0 + 0.5) * 1000.0;
    }

    public static boolean laBoiCuaNghin(double soTien) {
        return Double.isFinite(soTien) && soTien % 1000.0 == 0.0;
    }

    public int getDiemDuocCong(List<ChiTietHoaDon> ds) {
        return tinhDiemDuocCong(getTongThanhToan(ds));
    }

    public int getDiemSuDungToiDa(List<ChiTietHoaDon> ds, int soDuDiem) {
        return tinhDiemSuDungToiDa(getTongTienSauKhuyenMai(ds), soDuDiem);
    }

    public double getTienThua(List<ChiTietHoaDon> ds, double tienKhachDua) {
        return tinhTienThua(tienKhachDua, getTongThanhToan(ds));
    }

    public static double tinhTienThua(double tienKhachDua, double tongThanhToan) {
        return lamTronTien(tienKhachDua - tongThanhToan);
    }

    public List<Object[]> phanBoTienThucTra(List<ChiTietHoaDon> chiTiet) {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        if (chiTiet != null) {
            for (int i = 0; i < chiTiet.size(); i++) {
                ChiTietHoaDon item = chiTiet.get(i);
                if (item != null) {
                    ds.add(item);
                }
            }
        }
        // Sắp xếp dòng mua thường trước dòng quà tặng, sau đó theo mã sản phẩm tăng dần.
        for (int i = 0; i < ds.size() - 1; i++) {
            for (int j = i + 1; j < ds.size(); j++) {
                ChiTietHoaDon a = ds.get(i);
                ChiTietHoaDon b = ds.get(j);
                int cmpQuaTang = Boolean.compare(a.isLaQuaTang(), b.isLaQuaTang());
                String maA = a.getSanPham() == null || a.getSanPham().getMaSanPham() == null
                        ? ""
                        : a.getSanPham().getMaSanPham();
                String maB = b.getSanPham() == null || b.getSanPham().getMaSanPham() == null
                        ? ""
                        : b.getSanPham().getMaSanPham();
                if (cmpQuaTang > 0 || (cmpQuaTang == 0 && maA.compareTo(maB) > 0)) {
                    ds.set(i, b);
                    ds.set(j, a);
                }
            }
        }

        List<Object[]> kq = new ArrayList<>();
        double sauKM = getTongTienSauKhuyenMai(ds);
        double giam = getTongGiamKhuyenMai(ds);
        double hangHopLe = khuyenMai == null ? getTongTienHang(ds) : khuyenMai.tinhTongTienHangHopLe(ds);
        double luyKeHopLe = 0.0;
        double giamDaChia = 0.0;
        double tongThanhToan = getTongThanhToan(ds);
        int viTriMuaCuoi = -1;
        for (int i = 0; i < ds.size(); i++) {
            if (!ds.get(i).isLaQuaTang()) {
                viTriMuaCuoi = i;
            }
        }

        double daPhanBo = 0.0;
        double luyKeHang = 0.0;
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            String maSP = d.getSanPham() == null ? "" : d.getSanPham().getMaSanPham();
            if (d.isLaQuaTang()) {
                kq.add(new Object[] {maSP, 0.0});
            } else {
                double tienDong = d.getTienHang();
                if (hangHopLe > 0 && (khuyenMai == null || khuyenMai.apDungChoSanPham(maSP))) {
                    luyKeHopLe = lamTronTien(luyKeHopLe + tienDong);
                    double giamLuyKe = lamTronTien(giam * luyKeHopLe / hangHopLe);
                    tienDong -= giamLuyKe - giamDaChia;
                    giamDaChia = giamLuyKe;
                }
                luyKeHang = lamTronTien(luyKeHang + tienDong);
                double muc;
                if (i == viTriMuaCuoi) {
                    muc = tongThanhToan;
                } else if (sauKM <= 0) {
                    muc = 0.0;
                } else {
                    muc = lamTronTien(tongThanhToan * luyKeHang / sauKM);
                }
                double phanBoDong = lamTronTien(muc - daPhanBo);
                kq.add(new Object[] {maSP, phanBoDong});
                daPhanBo = lamTronTien(muc);
            }
        }
        return kq;
    }

    public static int tinhDiemDuocCong(double thanhToan) {
        double diem = lamTronTien(thanhToan) / 100000.0;
        diem = diem < 0 ? Math.ceil(diem) : Math.floor(diem);
        if (diem > Integer.MAX_VALUE || diem < Integer.MIN_VALUE)
            throw new ArithmeticException("Số điểm vượt giới hạn cho phép.");
        return (int) diem;
    }

    public static int tinhDiemSuDungToiDa(double sauGiam, int soDuDiem) {
        return (int) Math.max(0, Math.min(soDuDiem, Math.floor(lamTronTien(sauGiam) / 2000.0)));
    }

    public static double lamTronTien(double n) {
        if (!Double.isFinite(n) || !Double.isFinite(n * 100.0))
            throw new IllegalArgumentException("Số tiền không hợp lệ.");
        double giaTri = Math.abs(n) * 100.0;
        double ketQua = giaTri < 4503599627370496.0
                ? Math.floor(Math.nextUp(giaTri) + 0.5) : giaTri;
        double tien = Math.copySign(ketQua / 100.0, n);
        return tien == 0.0 ? 0.0 : tien;
    }

    public static int soSanhTien(double a, double b) {
        return Double.compare(lamTronTien(a), lamTronTien(b));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HoaDon)) return false;
        HoaDon that = (HoaDon) o;
        return java.util.Objects.equals(maHoaDon, that.maHoaDon);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(maHoaDon);
    }

    @Override
    public String toString() {
        return String.valueOf(maHoaDon);
    }
}
