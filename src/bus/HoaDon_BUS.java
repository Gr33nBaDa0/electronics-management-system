package bus;

import dao.HoaDon_DAO;
import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class HoaDon_BUS {
    private final HoaDon_DAO dao = new HoaDon_DAO();

    public HoaDon tim(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return null;
        }
        return dao.tim(ma.trim());
    }

    public List<HoaDon> timKiem(
            String tuKhoa, LocalDate tu, LocalDate den, String trangThai, String hinhThuc)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày tìm kiếm hóa đơn không hợp lệ.");
        }
        return dao.timKiem(tuKhoa, tu, den, trangThai, hinhThuc);
    }

    public List<HoaDon> timTheoPhanCong(String maPhanCong, String trangThai) throws SQLException {
        return dao.timTheoPhanCong(maPhanCong, trangThai);
    }

    public int huyTatCaDonNhapTrongCa(String maPhanCong, TaiKhoan tk) throws SQLException {
        return dao.huyTatCaDonNhapTrongCa(maPhanCong, tk);
    }

    public List<Object[]> topSanPhamBanChay(int gioiHan) throws SQLException {
        int mucGioiHan = gioiHan <= 0 ? 8 : gioiHan;
        LocalDate den = LocalDate.now();
        return dao.topSanPhamBanChay(mucGioiHan, den.minusDays(29), den, null, null);
    }

    public List<Object[]> topSanPhamBanChay(int gioiHan, LocalDate tu, LocalDate den, String maNV, String maPC) throws SQLException {
        return dao.topSanPhamBanChay(gioiHan, tu, den, maNV, maPC);
    }

    public void kiemTraGioHangHopLe(HoaDon h, List<ChiTietHoaDon> ds) throws SQLException {
        if (h == null) {
            throw new SQLException("Thông tin hóa đơn không hợp lệ.");
        }
        if (ds == null || ds.isEmpty()) {
            throw new SQLException("Giỏ hàng chưa có sản phẩm nào.");
        }
        int soDongMua = 0;
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            if (d == null || d.getSanPham() == null) {
                throw new SQLException("Dòng sản phẩm trong giỏ không hợp lệ.");
            }
            if (d.getSoLuong() <= 0) {
                throw new SQLException(
                        "Số lượng của '" + d.getSanPham().getTenSanPham() + "' phải lớn hơn 0.");
            }
            if (!d.isLaQuaTang()) {
                soDongMua++;
            }
            if (d.getSanPham().isQuanLySerial()) {
                List<String> serials = d.tachDanhSachSerial();
                if (!serials.isEmpty() && serials.size() != d.getSoLuong()) {
                    throw new SQLException(
                            "Sản phẩm '"
                                    + d.getSanPham().getTenSanPham()
                                    + "' cần đủ "
                                    + d.getSoLuong()
                                    + " mã Serial/IMEI.");
                }
            }
        }
        if (soDongMua == 0) {
            throw new SQLException("Hóa đơn phải có ít nhất một sản phẩm mua chính.");
        }
        if (h.getDiemSuDung() < 0) {
            throw new SQLException("Điểm tích lũy sử dụng không được âm.");
        }
    }

    public ChuongTrinhKhuyenMai goiYKhuyenMaiTotNhat(
            List<ChuongTrinhKhuyenMai> dsKM, List<ChiTietHoaDon> gio, LocalDate ngay) {
        if (dsKM == null || gio == null || gio.isEmpty()) {
            return null;
        }
        LocalDate mocNgay = ngay == null ? LocalDate.now() : ngay;
        ChuongTrinhKhuyenMai totNhat = null;
        double loiIchCaoNhat = -1.0;
        for (int i = 0; i < dsKM.size(); i++) {
            ChuongTrinhKhuyenMai km = dsKM.get(i);
            if (km == null || !km.duDieuKienApDung(gio, mocNgay)) {
                continue;
            }
            double loiIch = km.tinhSoTienGiam(gio);
            if ("MUA_TANG".equalsIgnoreCase(km.getLoaiKhuyenMai()) && loiIch <= 0) {
                loiIch = 1.0;
            }
            if (loiIch > loiIchCaoNhat) {
                loiIchCaoNhat = loiIch;
                totNhat = km;
            }
        }
        return totNhat;
    }

    public String luuNhap(HoaDon h, List<ChiTietHoaDon> ds, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new SQLException("Phiên đăng nhập không hợp lệ.");
        }
        kiemTraGioHangHopLe(h, ds);
        return dao.luuNhap(h, ds, tk);
    }

    public double thanhToan(
            String ma, String hinhThuc, double tienNhan, boolean xacNhanQR, double tongDaHienThi, TaiKhoan tk)
            throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Mã hóa đơn cần thanh toán không hợp lệ.");
        }
        if (!"Tiền mặt".equals(hinhThuc) && !"Chuyển khoản QR".equals(hinhThuc)) {
            throw new SQLException("Hình thức thanh toán không hợp lệ.");
        }
        if ("Chuyển khoản QR".equals(hinhThuc) && !xacNhanQR) {
            throw new SQLException("Chưa xác nhận tiền chuyển khoản đã vào.");
        }
        return dao.thanhToan(ma.trim(), hinhThuc, tienNhan, xacNhanQR, tongDaHienThi, tk);
    }

    public void huy(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Chưa chọn hóa đơn cần hủy.");
        }
        dao.huy(ma.trim(), tk);
    }
}
