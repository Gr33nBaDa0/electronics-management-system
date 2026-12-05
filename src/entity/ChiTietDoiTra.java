package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChiTietDoiTra {
    private PhieuDoiTra phieuDoiTra;
    private ChiTietHoaDon chiTietHoaDon;
    private int soLuongTra;
    private String tinhTrangHang;
    private boolean laQuaTang;
    private String loaiTinhTrang = "Nguyên vẹn";
    private String danhSachSerialTra;

    public ChiTietDoiTra() {}

    public ChiTietDoiTra(PhieuDoiTra phieuDoiTra) {
        this.phieuDoiTra = phieuDoiTra;
    }

    public ChiTietDoiTra(
            PhieuDoiTra phieuDoiTra,
            ChiTietHoaDon chiTietHoaDon,
            int soLuongTra,
            String tinhTrangHang) {
        this.phieuDoiTra = phieuDoiTra;
        setChiTietHoaDon(chiTietHoaDon);
        this.soLuongTra = soLuongTra;
        setTinhTrangHang(tinhTrangHang);
    }

    public ChiTietDoiTra(
            PhieuDoiTra phieuDoiTra,
            ChiTietHoaDon chiTietHoaDon,
            int soLuongTra,
            String tinhTrangHang,
            boolean laQuaTang,
            String loaiTinhTrang,
            String danhSachSerialTra) {
        this.phieuDoiTra = phieuDoiTra;
        this.chiTietHoaDon = chiTietHoaDon;
        this.soLuongTra = soLuongTra;
        this.tinhTrangHang = tinhTrangHang;
        this.laQuaTang = laQuaTang;
        setLoaiTinhTrang(loaiTinhTrang);
        setDanhSachSerialTra(danhSachSerialTra);
    }

    public PhieuDoiTra getPhieuDoiTra() {
        return phieuDoiTra;
    }

    public void setPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
        this.phieuDoiTra = phieuDoiTra;
    }

    public ChiTietHoaDon getChiTietHoaDon() {
        return chiTietHoaDon;
    }

    public void setChiTietHoaDon(ChiTietHoaDon chiTietHoaDon) {
        this.chiTietHoaDon = chiTietHoaDon;
        if (chiTietHoaDon != null) {
            this.laQuaTang = chiTietHoaDon.isLaQuaTang();
        }
    }

    public int getSoLuongTra() {
        return soLuongTra;
    }

    public void setSoLuongTra(int soLuongTra) {
        this.soLuongTra = soLuongTra;
    }

    public String getTinhTrangHang() {
        return tinhTrangHang;
    }

    public void setTinhTrangHang(String tinhTrangHang) {
        this.tinhTrangHang = tinhTrangHang == null ? null : tinhTrangHang.trim();
        if (this.tinhTrangHang != null) {
            if ("Lỗi".equals(this.tinhTrangHang) || "Lỗi đổi trả".equals(this.tinhTrangHang)) {
                this.loaiTinhTrang = this.tinhTrangHang;
            } else if ("Nguyên vẹn".equals(this.tinhTrangHang)
                    && (this.loaiTinhTrang == null || this.loaiTinhTrang.trim().isEmpty())) {
                this.loaiTinhTrang = "Nguyên vẹn";
            }
        }
    }

    public boolean isLaQuaTang() {
        return laQuaTang;
    }

    public void setLaQuaTang(boolean laQuaTang) {
        this.laQuaTang = laQuaTang;
    }

    public String getLoaiTinhTrang() {
        return loaiTinhTrang;
    }

    public void setLoaiTinhTrang(String loaiTinhTrang) {
        if (loaiTinhTrang == null || loaiTinhTrang.trim().isEmpty()) {
            this.loaiTinhTrang = "Nguyên vẹn";
        } else {
            String chuan = loaiTinhTrang.trim();
            if ("Lỗi đổi trả".equals(chuan)) {
                this.loaiTinhTrang = "Lỗi đổi trả";
            } else if ("Lỗi".equals(chuan)) {
                this.loaiTinhTrang = "Lỗi";
            } else {
                this.loaiTinhTrang = chuan;
            }
        }
        if (this.tinhTrangHang == null || this.tinhTrangHang.trim().isEmpty()) {
            this.tinhTrangHang = this.loaiTinhTrang;
        }
    }

    public boolean isNguyenVen() {
        return loaiTinhTrang != null && "Nguyên vẹn".equals(loaiTinhTrang.trim());
    }

    public String getDanhSachSerialTra() {
        return danhSachSerialTra;
    }

    public void setDanhSachSerialTra(String danhSachSerialTra) {
        this.danhSachSerialTra =
                (danhSachSerialTra == null || danhSachSerialTra.trim().isEmpty())
                        ? null
                        : danhSachSerialTra.trim();
    }

    public List<String> tachDanhSachSerialTra() {
        List<String> ds = new ArrayList<>();
        if (danhSachSerialTra == null || danhSachSerialTra.trim().isEmpty()) {
            return ds;
        }
        String[] phan = danhSachSerialTra.split("[;,\\n\\r]+");
        for (int i = 0; i < phan.length; i++) {
            String so = phan[i].trim();
            if (!so.isEmpty()) {
                ds.add(so);
            }
        }
        return ds;
    }

    /** Tính tiền hoàn từ phần tiền gốc và lịch sử trả do DAO cung cấp. */
    public double getTienHoan(
            double tienPhanBoDongGoc, int soLuongDaTra, double tienDaHoan) {
        if (chiTietHoaDon == null || chiTietHoaDon.getSoLuong() <= 0
                || soLuongTra <= 0 || soLuongDaTra < 0
                || soLuongTra > chiTietHoaDon.getSoLuong() - soLuongDaTra
                || !Double.isFinite(tienPhanBoDongGoc) || tienPhanBoDongGoc < 0
                || !Double.isFinite(tienDaHoan) || tienDaHoan < 0) {
            throw new IllegalArgumentException("Dữ liệu tính tiền hoàn không hợp lệ.");
        }
        double tien = HoaDon.lamTronTien(
                tienLuyKe(tienPhanBoDongGoc,
                        soLuongDaTra + soLuongTra, chiTietHoaDon.getSoLuong()) - tienDaHoan);
        if (tien < 0) {
            throw new IllegalArgumentException("Số tiền hoàn trước đây không nhất quán.");
        }
        return tien;
    }

    public static double tienLuyKe(double tienDong, int soDaTra, int soLuongGoc) {
        if (soLuongGoc <= 0) throw new IllegalArgumentException("Số lượng gốc phải lớn hơn 0.");
        return HoaDon.lamTronTien(tienDong * soDaTra / soLuongGoc);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChiTietDoiTra)) return false;
        ChiTietDoiTra that = (ChiTietDoiTra) o;
        String maPhieuA = phieuDoiTra == null ? null : phieuDoiTra.getMaPhieuDoiTra();
        String maPhieuB = that.phieuDoiTra == null ? null : that.phieuDoiTra.getMaPhieuDoiTra();
        String maHDA =
                (chiTietHoaDon == null || chiTietHoaDon.getHoaDon() == null)
                        ? null
                        : chiTietHoaDon.getHoaDon().getMaHoaDon();
        String maHDB =
                (that.chiTietHoaDon == null || that.chiTietHoaDon.getHoaDon() == null)
                        ? null
                        : that.chiTietHoaDon.getHoaDon().getMaHoaDon();
        String maSPA =
                (chiTietHoaDon == null || chiTietHoaDon.getSanPham() == null)
                        ? null
                        : chiTietHoaDon.getSanPham().getMaSanPham();
        String maSPB =
                (that.chiTietHoaDon == null || that.chiTietHoaDon.getSanPham() == null)
                        ? null
                        : that.chiTietHoaDon.getSanPham().getMaSanPham();
        return laQuaTang == that.laQuaTang
                && Objects.equals(maPhieuA, maPhieuB)
                && Objects.equals(maHDA, maHDB)
                && Objects.equals(maSPA, maSPB)
                && Objects.equals(loaiTinhTrang, that.loaiTinhTrang);
    }

    @Override
    public int hashCode() {
        String maPhieu = phieuDoiTra == null ? null : phieuDoiTra.getMaPhieuDoiTra();
        String maHD =
                (chiTietHoaDon == null || chiTietHoaDon.getHoaDon() == null)
                        ? null
                        : chiTietHoaDon.getHoaDon().getMaHoaDon();
        String maSP =
                (chiTietHoaDon == null || chiTietHoaDon.getSanPham() == null)
                        ? null
                        : chiTietHoaDon.getSanPham().getMaSanPham();
        return Objects.hash(maPhieu, maHD, maSP, Boolean.valueOf(laQuaTang), loaiTinhTrang);
    }

    @Override
    public String toString() {
        return String.valueOf(phieuDoiTra);
    }
}
