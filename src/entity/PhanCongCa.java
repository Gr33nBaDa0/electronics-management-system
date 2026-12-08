package entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PhanCongCa {
    public static final int[] MENH_GIA = {
        500000, 200000, 100000, 50000, 20000, 10000, 5000, 2000, 1000
    };

    private String maPhanCong;
    private NhanVien nhanVien;
    private LocalDate ngay;
    private String ghiChu;
    private CaLamViec caLamViec;
    private double tienQuyDauCa;
    private double tienMatThucDem;
    private String trangThai;
    private LocalDateTime gioMoCa;
    private LocalDateTime gioDongCa;
    private String maQuay;
    private String menhGiaDauCa;
    private String menhGiaCuoiCa;

    public PhanCongCa() {}

    public PhanCongCa(String maPhanCong) {
        this.maPhanCong = maPhanCong;
    }

    public PhanCongCa(
            String maPhanCong,
            NhanVien nhanVien,
            LocalDate ngay,
            String ghiChu,
            CaLamViec caLamViec,
            double tienQuyDauCa,
            double tienMatThucDem,
            String trangThai,
            LocalDateTime gioMoCa,
            LocalDateTime gioDongCa) {
        this.maPhanCong = maPhanCong;
        this.nhanVien = nhanVien;
        this.ngay = ngay;
        this.ghiChu = ghiChu;
        this.caLamViec = caLamViec;
        this.tienQuyDauCa = tienQuyDauCa;
        this.tienMatThucDem = tienMatThucDem;
        this.trangThai = trangThai;
        this.gioMoCa = gioMoCa;
        this.gioDongCa = gioDongCa;
    }

    public String getMaPhanCong() {
        return maPhanCong;
    }

    public void setMaPhanCong(String maPhanCong) {
        this.maPhanCong = maPhanCong;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public LocalDate getNgay() {
        return ngay;
    }

    public void setNgay(LocalDate ngay) {
        this.ngay = ngay;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public CaLamViec getCaLamViec() {
        return caLamViec;
    }

    public void setCaLamViec(CaLamViec caLamViec) {
        this.caLamViec = caLamViec;
    }

    public double getTienQuyDauCa() {
        return tienQuyDauCa;
    }

    public void setTienQuyDauCa(double tienQuyDauCa) {
        this.tienQuyDauCa = tienQuyDauCa;
    }

    public double getTienMatThucDem() {
        return tienMatThucDem;
    }

    public void setTienMatThucDem(double tienMatThucDem) {
        this.tienMatThucDem = tienMatThucDem;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getGioMoCa() {
        return gioMoCa;
    }

    public void setGioMoCa(LocalDateTime gioMoCa) {
        this.gioMoCa = gioMoCa;
    }

    public LocalDateTime getGioDongCa() {
        return gioDongCa;
    }

    public void setGioDongCa(LocalDateTime gioDongCa) {
        this.gioDongCa = gioDongCa;
    }

    public boolean coGiuKet() {
        return maQuay != null && !maQuay.isBlank();
    }

    public String getMaQuay() {
        return maQuay;
    }

    public void setMaQuay(String maQuay) {
        this.maQuay = maQuay;
    }

    public String getMenhGiaDauCa() {
        return menhGiaDauCa;
    }

    public void setMenhGiaDauCa(String menhGiaDauCa) {
        this.menhGiaDauCa = menhGiaDauCa;
    }

    public String getMenhGiaCuoiCa() {
        return menhGiaCuoiCa;
    }

    public void setMenhGiaCuoiCa(String menhGiaCuoiCa) {
        this.menhGiaCuoiCa = menhGiaCuoiCa;
    }

    public static String taoChuoiMenhGia(int[] soTo) {
        if (soTo == null || soTo.length != MENH_GIA.length) {
            throw new IllegalArgumentException(
                    "Mảng số tờ phải gồm đúng " + MENH_GIA.length + " mệnh giá.");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MENH_GIA.length; i++) {
            if (soTo[i] < 0) {
                throw new IllegalArgumentException(
                        "Số tờ mệnh giá " + MENH_GIA[i] + " không được âm.");
            }
            if (i > 0) sb.append(';');
            sb.append(MENH_GIA[i]).append(':').append(soTo[i]);
        }
        return sb.toString();
    }

    public static int[] tachChuoiMenhGia(String chuoi) {
        int[] ketQua = new int[MENH_GIA.length];
        if (chuoi == null || chuoi.isBlank()) {
            return ketQua;
        }
        String[] cacCap = chuoi.split(";");
        for (String cap : cacCap) {
            String muc = cap.trim();
            if (muc.isEmpty()) continue;
            int dauHaiCham = muc.indexOf(':');
            if (dauHaiCham <= 0 || dauHaiCham >= muc.length() - 1) continue;
            int menhGia = Integer.parseInt(muc.substring(0, dauHaiCham).trim());
            int soTo = Integer.parseInt(muc.substring(dauHaiCham + 1).trim());
            if (soTo < 0) {
                throw new IllegalArgumentException("Số tờ mệnh giá không được âm.");
            }
            for (int i = 0; i < MENH_GIA.length; i++) {
                if (MENH_GIA[i] == menhGia) {
                    ketQua[i] = soTo;
                    break;
                }
            }
        }
        return ketQua;
    }

    public static double tinhTongTuChuoiMenhGia(String chuoi) {
        int[] soTo = tachChuoiMenhGia(chuoi);
        double tong = 0;
        for (int i = 0; i < MENH_GIA.length; i++) {
            tong += (double) MENH_GIA[i] * soTo[i];
        }
        return HoaDon.lamTronTien(tong);
    }

    /** DAO đã lọc hóa đơn tiền mặt đã thanh toán đúng ca trước khi truyền vào. */
    public double getTongThuTienMat(java.util.Collection<Double> tienCacHoaDon) {
        double tong = 0;
        for (double tien : tienCacHoaDon) tong = HoaDon.lamTronTien(tong + tien);
        return tong;
    }
    /** Chỉ tiền của phiếu hoàn tất bằng tiền mặt, ghi nhận hoàn trong ca này. */
    public double getTongHoanTienMat(java.util.Collection<Double> tienCacPhieu) {
        double tong = 0;
        for (double tien : tienCacPhieu) tong = HoaDon.lamTronTien(tong + tien);
        return tong;
    }
    public double getTienMatLyThuyet(double tongThu, double tongHoan) {
        return HoaDon.lamTronTien(tienQuyDauCa + tongThu - tongHoan);
    }
    public double getChenhLechTienMat(double tienLyThuyet) {
        return tinhChenhLechTienMat(tienMatThucDem, tienLyThuyet);
    }
    public static double tinhChenhLechTienMat(double tienDem, double tienLyThuyet) {
        return HoaDon.lamTronTien(tienDem - tienLyThuyet);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhanCongCa)) return false;
        PhanCongCa that = (PhanCongCa) o;
        return java.util.Objects.equals(maPhanCong, that.maPhanCong);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(maPhanCong);
    }

    @Override
    public String toString() {
        return String.valueOf(maPhanCong);
    }
}
