package bus;

import dao.SanPham_DAO;
import entity.SanPham;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class SanPham_BUS {
    private final SanPham_DAO dao = new SanPham_DAO();

    public String layMaTiepTheo() throws SQLException {
        return dao.layMaTiepTheo();
    }

    public List<SanPham> getAllSanPham() throws SQLException {
        return dao.getAllSanPham();
    }

    public SanPham timTheoMaHoacMaVach(String maHoacBarcode) throws SQLException {
        if (maHoacBarcode == null || maHoacBarcode.trim().isEmpty()) {
            return null;
        }
        return dao.timTheoMaHoacMaVach(maHoacBarcode.trim());
    }

    public int tinhTuoiTonNgay(SanPham sp, LocalDate homNay) {
        if (sp == null || sp.getSoLuongTon() <= 0 || sp.getNgayNhapGanNhat() == null) {
            return 0;
        }
        LocalDate moc = homNay == null ? LocalDate.now() : homNay;
        long ngay = ChronoUnit.DAYS.between(sp.getNgayNhapGanNhat(), moc);
        return ngay < 0 ? 0 : (int) ngay;
    }

    public void kiemTraHopLe(SanPham x) throws SQLException {
        if (x == null) {
            throw new SQLException("Thông tin sản phẩm không hợp lệ.");
        }
        if (x.getTenSanPham() == null || x.getTenSanPham().trim().isEmpty()) {
            throw new SQLException("Tên sản phẩm không được để trống.");
        }
        if (x.getLoaiHang() == null || x.getLoaiHang().trim().isEmpty()) {
            throw new SQLException("Loại hàng không được để trống.");
        }
        if (x.getThuongHieu() == null || x.getThuongHieu().trim().isEmpty()) {
            throw new SQLException("Thương hiệu không được để trống.");
        }
        if (x.getMaVach() == null || x.getMaVach().trim().isEmpty()) {
            throw new SQLException("Mã vạch sản phẩm không được để trống.");
        }
        if (x.getDonGiaBan() <= 0 || x.getGiaNhap() < 0) {
            throw new SQLException("Đơn giá bán phải > 0 và giá nhập không được âm.");
        }
        if (x.getThoiHanBaoHanh() < 0) {
            throw new SQLException("Thời hạn bảo hành không được âm.");
        }
    }

    public boolean insertSanPham(SanPham x, TaiKhoan tk) throws SQLException {
        kiemTraHopLe(x);
        return dao.insertSanPham(x, tk);
    }

    public boolean updateSanPham(SanPham x, TaiKhoan tk) throws SQLException {
        kiemTraHopLe(x);
        return dao.updateSanPham(x, tk);
    }

    public boolean deleteSanPham(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Chưa chọn mã sản phẩm cần xóa.");
        }
        return dao.deleteSanPham(ma.trim(), tk);
    }
}
