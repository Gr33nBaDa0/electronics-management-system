package bus;

import dao.ChuongTrinhKhuyenMai_DAO;
import entity.ChuongTrinhKhuyenMai;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChuongTrinhKhuyenMai_BUS {
    private final ChuongTrinhKhuyenMai_DAO dao = new ChuongTrinhKhuyenMai_DAO();

    public String layMaTiepTheo() throws SQLException {
        return dao.layMaTiepTheo();
    }

    public List<ChuongTrinhKhuyenMai> getAllChuongTrinhKhuyenMai() throws SQLException {
        return dao.getAllChuongTrinhKhuyenMai();
    }

    public ChuongTrinhKhuyenMai tim(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return null;
        }
        return dao.tim(ma.trim());
    }

    public List<ChuongTrinhKhuyenMai> getDangApDungChoSanPham(String maSP, LocalDate ngay)
            throws SQLException {
        if (maSP == null || maSP.trim().isEmpty()) {
            return new ArrayList<>();
        }
        LocalDate moc = ngay == null ? LocalDate.now() : ngay;
        return dao.getDangApDungChoSanPham(maSP.trim(), moc);
    }

    public List<ChuongTrinhKhuyenMai> getDangHieuLuc(LocalDate ngay) throws SQLException {
        LocalDate moc = ngay == null ? LocalDate.now() : ngay;
        return dao.getDangHieuLuc(moc);
    }

    public static boolean hieuLuc(ChuongTrinhKhuyenMai x, LocalDate ngay) {
        return ChuongTrinhKhuyenMai_DAO.hieuLuc(x, ngay);
    }

    public void kiemTraHopLe(ChuongTrinhKhuyenMai x) throws SQLException {
        if (x == null) {
            throw new SQLException("Thông tin chương trình khuyến mãi không hợp lệ.");
        }
        if (x.getTenChuongTrinh() == null || x.getTenChuongTrinh().trim().isEmpty()) {
            throw new SQLException("Tên chương trình khuyến mãi không được để trống.");
        }
        if (x.getMucTieu() == null || x.getMucTieu().trim().isEmpty()) {
            throw new SQLException("Vui lòng chọn hoặc nhập mục tiêu kinh doanh của khuyến mãi.");
        }
        if (x.getNgayBatDau() == null
                || x.getNgayKetThuc() == null
                || x.getNgayKetThuc().isBefore(x.getNgayBatDau())) {
            throw new SQLException("Ngày kết thúc khuyến mãi không được trước ngày bắt đầu.");
        }
        if (x.getDonToiThieu() < 0) {
            throw new SQLException("Giá trị đơn tối thiểu không được âm.");
        }
        String loai = x.getLoaiKhuyenMai();
        if ("GIAM_PHAN_TRAM".equalsIgnoreCase(loai)) {
            if (x.getGiaTriGiam() <= 0 || x.getGiaTriGiam() > 100) {
                throw new SQLException("Phần trăm giảm giá phải nằm trong khoảng (0, 100].");
            }
        } else if ("GIAM_TIEN".equalsIgnoreCase(loai)) {
            if (x.getGiaTriGiam() <= 0) {
                throw new SQLException("Số tiền giảm trực tiếp phải lớn hơn 0.");
            }
        } else if ("MUA_TANG".equalsIgnoreCase(loai)) {
            if (x.getMaSanPhamTang() == null
                    || x.getMaSanPhamTang().trim().isEmpty()
                    || x.getSoLuongTang() <= 0) {
                throw new SQLException("Khuyến mãi Mua tặng cần chọn sản phẩm tặng và số lượng > 0.");
            }
        } else {
            throw new SQLException("Loại khuyến mãi không hợp lệ.");
        }
    }

    public boolean themChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(x);
        return dao.themChuongTrinhKhuyenMai(x, tk);
    }

    public boolean insertChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(x);
        return dao.insertChuongTrinhKhuyenMai(x, tk);
    }

    public boolean suaChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(x);
        return dao.suaChuongTrinhKhuyenMai(x, tk);
    }

    public boolean updateChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(x);
        return dao.updateChuongTrinhKhuyenMai(x, tk);
    }

    public boolean deleteChuongTrinhKhuyenMai(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Chưa chọn mã khuyến mãi cần xóa.");
        }
        return dao.deleteChuongTrinhKhuyenMai(ma.trim(), tk);
    }
}
