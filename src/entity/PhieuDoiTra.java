package entity;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuDoiTra {
    private String maPhieuDoiTra;
    private HoaDon hoaDonGoc;
    private NhanVien nhanVienLap;
    private NhanVien quanLyDuyet;
    private PhanCongCa phanCongHoanTien;
    private LocalDateTime ngayLap;
    private String lyDo;
    private String trangThai;
    private LocalDateTime ngayDuyet;
    private String lyDoTuChoi;

    public PhieuDoiTra() {}

    public PhieuDoiTra(String maPhieuDoiTra) {
        this.maPhieuDoiTra = maPhieuDoiTra;
    }

    public PhieuDoiTra(
            String maPhieuDoiTra,
            HoaDon hoaDonGoc,
            NhanVien nhanVienLap,
            NhanVien quanLyDuyet,
            PhanCongCa phanCongHoanTien,
            LocalDateTime ngayLap,
            String lyDo,
            String trangThai,
            LocalDateTime ngayDuyet,
            String lyDoTuChoi) {
        this.maPhieuDoiTra = maPhieuDoiTra;
        this.hoaDonGoc = hoaDonGoc;
        this.nhanVienLap = nhanVienLap;
        this.quanLyDuyet = quanLyDuyet;
        this.phanCongHoanTien = phanCongHoanTien;
        this.ngayLap = ngayLap;
        this.lyDo = lyDo;
        this.trangThai = trangThai;
        this.ngayDuyet = ngayDuyet;
        this.lyDoTuChoi = lyDoTuChoi;
    }

    public String getMaPhieuDoiTra() {
        return maPhieuDoiTra;
    }

    public void setMaPhieuDoiTra(String maPhieuDoiTra) {
        this.maPhieuDoiTra = maPhieuDoiTra;
    }

    public HoaDon getHoaDonGoc() {
        return hoaDonGoc;
    }

    public void setHoaDonGoc(HoaDon hoaDonGoc) {
        this.hoaDonGoc = hoaDonGoc;
    }

    public NhanVien getNhanVienLap() {
        return nhanVienLap;
    }

    public void setNhanVienLap(NhanVien nhanVienLap) {
        this.nhanVienLap = nhanVienLap;
    }

    public NhanVien getQuanLyDuyet() {
        return quanLyDuyet;
    }

    public void setQuanLyDuyet(NhanVien quanLyDuyet) {
        this.quanLyDuyet = quanLyDuyet;
    }

    public PhanCongCa getPhanCongHoanTien() {
        return phanCongHoanTien;
    }

    public void setPhanCongHoanTien(PhanCongCa phanCongHoanTien) {
        this.phanCongHoanTien = phanCongHoanTien;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayDuyet() {
        return ngayDuyet;
    }

    public void setNgayDuyet(LocalDateTime ngayDuyet) {
        this.ngayDuyet = ngayDuyet;
    }

    public String getLyDoTuChoi() {
        return lyDoTuChoi;
    }

    public void setLyDoTuChoi(String lyDoTuChoi) {
        this.lyDoTuChoi = lyDoTuChoi;
    }

    /** Điểm đã dùng được hoàn lại theo tỷ lệ tiền trả, có tính các lần trả trước. */
    public int getDiemHoanLai(
            double tongTienHoaDon, double tienDaHoan, double tienHoanLanNay, int diemDaHoan) {
        if (hoaDonGoc == null || hoaDonGoc.getKhachHang() == null) return 0;
        return tinhDiemTheoTienHoan(hoaDonGoc.getDiemSuDung(), tongTienHoaDon,
                tienDaHoan, tienHoanLanNay, diemDaHoan);
    }

    /** Điểm đã được cộng cần thu hồi theo cùng tỷ lệ tiền trả. */
    public int getDiemThuHoi(
            double tongTienHoaDon, double tienDaHoan, double tienHoanLanNay, int diemDaThu) {
        if (hoaDonGoc == null || hoaDonGoc.getKhachHang() == null) return 0;
        return tinhDiemTheoTienHoan(HoaDon.tinhDiemDuocCong(tongTienHoaDon), tongTienHoaDon,
                tienDaHoan, tienHoanLanNay, diemDaThu);
    }

    private int tinhDiemTheoTienHoan(int tongDiem, double tongTienHoaDon,
            double tienDaHoan, double tienHoanLanNay, int diemDaXuLy) {
        if (!Double.isFinite(tongTienHoaDon) || tongTienHoaDon <= 0
                || !Double.isFinite(tienDaHoan) || tienDaHoan < 0
                || !Double.isFinite(tienHoanLanNay) || tienHoanLanNay < 0
                || tongDiem < 0 || diemDaXuLy < 0 || diemDaXuLy > tongDiem
                || HoaDon.soSanhTien(tienDaHoan + tienHoanLanNay, tongTienHoaDon) > 0) {
            throw new IllegalArgumentException("Dữ liệu tính điểm đổi trả không hợp lệ.");
        }
        // Quy đổi sang đơn vị xu (0.01) bằng số nguyên lớn để phép chia tỷ lệ không sai số làm tròn.
        if (tongTienHoaDon * 100.0 >= Long.MAX_VALUE) {
            throw new IllegalArgumentException("Số tiền vượt giới hạn tính điểm.");
        }
        long tongTienXu = Math.round(HoaDon.lamTronTien(tongTienHoaDon) * 100.0);
        long tienHoanXu = Math.round(HoaDon.lamTronTien(tienDaHoan + tienHoanLanNay) * 100.0);
        if (tongTienXu <= 0) {
            throw new IllegalArgumentException("Số tiền hóa đơn phải lớn hơn 0 sau làm tròn.");
        }
        int diemLuyKe = BigInteger.valueOf(tongDiem).multiply(BigInteger.valueOf(tienHoanXu))
                .divide(BigInteger.valueOf(tongTienXu)).intValueExact();
        int diemLanNay = diemLuyKe - diemDaXuLy;
        if (diemLanNay < 0) {
            throw new IllegalArgumentException("Điểm hoàn trước đây không nhất quán.");
        }
        return diemLanNay;
    }

    /** Cộng dồn tiền hoàn các dòng chi tiết đã làm tròn chuẩn tiền tệ. */
    public double getTongTienHoan(java.util.Collection<Double> tienCacDong) {
        if (tienCacDong == null) return 0.0;
        double tong = 0.0;
        for (Double tien : tienCacDong) {
            if (tien != null) tong = HoaDon.lamTronTien(tong + tien);
        }
        return tong;
    }

    /**
     * Phân bổ lại tiền hoàn và điểm thưởng lũy kế cho toàn bộ lịch sử đổi trả của hóa đơn gốc.
     * Mỗi phần tử kết quả: {maPhieu, List<{maSP, tienHoan, laQuaTang, loaiTinhTrang}>, tongHoan, diemHoan, diemThu}.
     * Chỉ tính các phiếu đã Hoàn tất và phiếu đang dự tính (maDuTinh, nếu có), theo thứ tự ngày lập rồi mã phiếu.
     */
    public java.util.List<Object[]> tinhKetQua(
            java.util.List<ChiTietHoaDon> dongGoc,
            java.util.List<PhieuDoiTra> lichSu,
            java.util.List<ChiTietDoiTra> cacDongTra, String maDuTinh) {
        if (hoaDonGoc == null) throw new IllegalArgumentException("Thiếu hóa đơn gốc.");
        if (dongGoc == null || lichSu == null || cacDongTra == null) {
            throw new IllegalArgumentException("Thiếu dữ liệu tính kết quả đổi trả.");
        }
        java.util.List<PhieuDoiTra> thuTu = new java.util.ArrayList<>();
        for (PhieuDoiTra p : lichSu) {
            if (p == null || p.getMaPhieuDoiTra() == null) continue;
            if ("Hoàn tất".equals(p.getTrangThai())
                    || (p.getMaPhieuDoiTra().equals(maDuTinh)
                        && !"Từ chối".equals(p.getTrangThai()))) thuTu.add(p);
        }
        // Sắp xếp danh sách bản sao theo thứ tự thời gian lập phiếu rồi mã phiếu.
        for (int i = 0; i < thuTu.size() - 1; i++) {
            for (int j = i + 1; j < thuTu.size(); j++) {
                PhieuDoiTra a = thuTu.get(i), b = thuTu.get(j);
                if (a.getNgayLap() == null || b.getNgayLap() == null)
                    throw new IllegalArgumentException("Phiếu thiếu ngày lập.");
                int soSanh = a.getNgayLap().compareTo(b.getNgayLap());
                if (soSanh > 0 || (soSanh == 0
                        && a.getMaPhieuDoiTra().compareTo(b.getMaPhieuDoiTra()) > 0)) {
                    thuTu.set(i, b);
                    thuTu.set(j, a);
                }
            }
        }
        java.util.List<Object[]> ketQua = new java.util.ArrayList<>();
        // Mỗi dòng lũy kế: {khóa (mã SP + là quà tặng), số lượng đã trả, tiền đã hoàn}.
        java.util.List<Object[]> luyKe = new java.util.ArrayList<>();
        java.util.List<Object[]> phanBo = hoaDonGoc.phanBoTienThucTra(dongGoc);
        double tongHoaDon = hoaDonGoc.getTongThanhToan(dongGoc), tienDaHoan = 0;
        int diemDaHoan = 0, diemDaThu = 0;
        for (PhieuDoiTra p : thuTu) {
            if (p.getHoaDonGoc() == null || !hoaDonGoc.getMaHoaDon()
                    .equals(p.getHoaDonGoc().getMaHoaDon()))
                throw new IllegalArgumentException("Phiếu không thuộc hóa đơn gốc.");
            java.util.List<Object[]> tienCacDong = new java.util.ArrayList<>();
            java.util.List<Double> cacKhoanTien = new java.util.ArrayList<>();
            for (ChiTietDoiTra d : cacDongTra) {
                if (d == null
                        || d.getPhieuDoiTra() == null
                        || !p.getMaPhieuDoiTra().equals(d.getPhieuDoiTra().getMaPhieuDoiTra())) {
                    continue;
                }
                if (d.getChiTietHoaDon() == null
                        || d.getChiTietHoaDon().getSanPham() == null
                        || d.getChiTietHoaDon().getSanPham().getMaSanPham() == null) {
                    throw new IllegalArgumentException("Dòng đổi trả thiếu thông tin sản phẩm.");
                }
                String maSP = d.getChiTietHoaDon().getSanPham().getMaSanPham();
                boolean quaTang = d.isLaQuaTang();
                ChiTietHoaDon goc = null;
                for (ChiTietHoaDon g : dongGoc) {
                    if (maSP.equals(g.getSanPham().getMaSanPham()) && quaTang == g.isLaQuaTang()) {
                        goc = g;
                        break;
                    }
                }
                if (goc == null) throw new IllegalArgumentException("Sản phẩm ngoài hóa đơn gốc.");
                double tienDong = 0;
                if (!quaTang) {
                    for (Object[] dong : phanBo) {
                        if (maSP.equals(dong[0])) {
                            tienDong = ((Number) dong[1]).doubleValue();
                            break;
                        }
                    }
                }
                String khoaDong = maSP + "|" + (quaTang ? "1" : "0");
                Object[] daTra = null;
                for (Object[] dong : luyKe) {
                    if (khoaDong.equals(dong[0])) { daTra = dong; break; }
                }
                if (daTra == null) {
                    daTra = new Object[] {khoaDong, 0, 0.0};
                    luyKe.add(daTra);
                }
                ChiTietDoiTra chiTiet =
                        new ChiTietDoiTra(
                                p,
                                goc,
                                d.getSoLuongTra(),
                                d.getTinhTrangHang(),
                                quaTang,
                                d.getLoaiTinhTrang(),
                                d.getDanhSachSerialTra());
                double tien = chiTiet.getTienHoan(tienDong,
                        ((Number) daTra[1]).intValue(), ((Number) daTra[2]).doubleValue());
                daTra[1] = ((Number) daTra[1]).intValue() + d.getSoLuongTra();
                daTra[2] = HoaDon.lamTronTien(((Number) daTra[2]).doubleValue() + tien);
                tienCacDong.add(
                        new Object[] {
                            maSP,
                            tien,
                            Boolean.valueOf(quaTang),
                            chiTiet.getLoaiTinhTrang()
                        });
                cacKhoanTien.add(tien);
            }
            if (tienCacDong.isEmpty()) throw new IllegalArgumentException("Phiếu chưa có dòng trả.");
            double hoanLanNay = getTongTienHoan(cacKhoanTien);
            if (tongHoaDon <= 0 || HoaDon.soSanhTien(tienDaHoan + hoanLanNay, tongHoaDon) > 0)
                throw new IllegalArgumentException("Tổng tiền hoàn vượt tiền thực trả.");
            // Dùng chính hóa đơn gốc đã tải đủ thông tin khách hàng và điểm sử dụng.
            PhieuDoiTra phieu = new PhieuDoiTra(p.getMaPhieuDoiTra());
            phieu.setHoaDonGoc(hoaDonGoc);
            int diemHoan = phieu.getDiemHoanLai(tongHoaDon, tienDaHoan, hoanLanNay, diemDaHoan);
            int diemThu = phieu.getDiemThuHoi(tongHoaDon, tienDaHoan, hoanLanNay, diemDaThu);
            ketQua.add(new Object[] {p.getMaPhieuDoiTra(), tienCacDong, hoanLanNay, diemHoan, diemThu});
            tienDaHoan = HoaDon.lamTronTien(tienDaHoan + hoanLanNay);
            diemDaHoan += diemHoan;
            diemDaThu += diemThu;
        }
        return ketQua;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhieuDoiTra)) return false;
        PhieuDoiTra that = (PhieuDoiTra) o;
        return Objects.equals(maPhieuDoiTra, that.maPhieuDoiTra);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maPhieuDoiTra);
    }

    @Override
    public String toString() {
        return String.valueOf(maPhieuDoiTra);
    }
}
