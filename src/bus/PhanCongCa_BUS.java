package bus;

import dao.PhanCongCa_DAO;
import entity.PhanCongCa;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PhanCongCa_BUS {
    private final PhanCongCa_DAO dao = new PhanCongCa_DAO();

    public List<PhanCongCa> getAllPhanCongCa(TaiKhoan tk) throws SQLException {
        return dao.getAllPhanCongCa(tk);
    }

    public void kiemTraMangMenhGia(int[] soTo9MenhGia) throws SQLException {
        if (soTo9MenhGia == null || soTo9MenhGia.length != PhanCongCa.MENH_GIA.length) {
            throw new SQLException(
                    "Bảng kiểm đếm cần đủ " + PhanCongCa.MENH_GIA.length + " mệnh giá tiền VNĐ.");
        }
        for (int i = 0; i < soTo9MenhGia.length; i++) {
            if (soTo9MenhGia[i] < 0) {
                throw new SQLException(
                        "Số tờ mệnh giá " + PhanCongCa.MENH_GIA[i] + " đ không được âm.");
            }
        }
    }

    public void phanCong(String nv, String ca, LocalDate ngay, String ghiChu, TaiKhoan tk)
            throws SQLException {
        phanCong(nv, ca, ngay, "QUAY_01", ghiChu, tk);
    }

    public void phanCong(
            String nv, String ca, LocalDate ngay, String maQuay, String ghiChu, TaiKhoan tk)
            throws SQLException {
        if (nv == null || nv.trim().isEmpty() || ca == null || ca.trim().isEmpty()) {
            throw new SQLException("Vui lòng chọn đầy đủ nhân viên và ca làm việc.");
        }
        if (ngay == null || ngay.isBefore(LocalDate.now())) {
            throw new SQLException("Không phân công ngày quá khứ.");
        }
        String quay = (maQuay == null || maQuay.trim().isEmpty()) ? "QUAY_01" : maQuay.trim();
        dao.phanCong(nv.trim(), ca.trim(), ngay, quay, ghiChu, tk);
    }

    public PhanCongCa timCaDangMoCuaNhanVien(String maNV) throws SQLException {
        if (maNV == null || maNV.trim().isEmpty()) {
            return null;
        }
        return dao.timCaDangMoCuaNhanVien(maNV.trim());
    }

    public PhanCongCa timCaHomNayDeDangNhap(String maNV, LocalDate homNay) throws SQLException {
        if (maNV == null || maNV.trim().isEmpty()) {
            return null;
        }
        LocalDate ngay = homNay == null ? LocalDate.now() : homNay;
        return dao.timCaHomNayDeDangNhap(maNV.trim(), ngay);
    }

    public PhanCongCa kiemTraXungDotQuay(String maQuay, String maNVHienTai) throws SQLException {
        return dao.kiemTraXungDotQuay(maQuay, maNVHienTai);
    }

    public void moCaVoiMenhGia(String maPhanCong, int[] soTo9MenhGia, TaiKhoan tk)
            throws SQLException {
        if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
            throw new SQLException("Mã phân công ca không hợp lệ.");
        }
        kiemTraMangMenhGia(soTo9MenhGia);
        dao.moCaVoiMenhGia(maPhanCong.trim(), soTo9MenhGia, tk);
    }

    public void dongCaVoiMenhGia(
            String maPhanCong, int[] soTo9MenhGia, String giaiTrinh, TaiKhoan tk)
            throws SQLException {
        if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
            throw new SQLException("Mã phân công ca không hợp lệ.");
        }
        kiemTraMangMenhGia(soTo9MenhGia);
        dao.dongCaVoiMenhGia(maPhanCong.trim(), soTo9MenhGia, giaiTrinh, tk);
    }

    public void xoa(String id, TaiKhoan tk) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new SQLException("Chưa chọn phân công ca cần xóa.");
        }
        dao.xoa(id.trim(), tk);
    }

    public void moCa(String id, double quy, TaiKhoan tk) throws SQLException {
        if (quy < 0) {
            throw new SQLException("Tiền quỹ đầu ca không được âm.");
        }
        dao.moCa(id, quy, tk);
    }

    public double tienLyThuyet(String pc, TaiKhoan tk) throws SQLException {
        return dao.tienLyThuyet(pc, tk);
    }

    public void dongCa(String id, double dem, String lyDo, TaiKhoan tk) throws SQLException {
        if (dem < 0) {
            throw new SQLException("Tiền mặt thực đếm cuối ca không được âm.");
        }
        dao.dongCa(id, dem, lyDo, tk);
    }
}
