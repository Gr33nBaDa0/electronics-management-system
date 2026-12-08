package bus;

import dao.PhieuNhapHang_DAO;
import entity.ChiTietPhieuNhapHang;
import entity.PhieuNhapHang;
import entity.TaiKhoan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class PhieuNhapHang_BUS {
    public static final String HEADER_CSV_MAU = PhieuNhapHang_DAO.HEADER_CSV_MAU;

    private final PhieuNhapHang_DAO dao = new PhieuNhapHang_DAO();

    public List<PhieuNhapHang> getAllPhieuNhapHang() throws SQLException {
        return dao.getAllPhieuNhapHang();
    }

    public void kiemTraHopLe(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds) throws SQLException {
        if (p == null) {
            throw new SQLException("Thông tin phiếu nhập hàng không hợp lệ.");
        }
        if (p.getNhaCungCap() == null || p.getNhaCungCap().trim().isEmpty()) {
            throw new SQLException("Nhà cung cấp không được để trống.");
        }
        if (ds == null || ds.isEmpty()) {
            throw new SQLException("Phiếu nhập hàng phải có ít nhất một dòng chi tiết.");
        }
        for (int i = 0; i < ds.size(); i++) {
            ChiTietPhieuNhapHang d = ds.get(i);
            if (d == null || d.getSanPham() == null) {
                throw new SQLException("Dòng sản phẩm nhập kho không hợp lệ.");
            }
            if (d.getSoLuong() <= 0 || d.getDonGiaNhap() <= 0) {
                throw new SQLException(
                        "Số lượng và đơn giá nhập của '"
                                + d.getSanPham().getTenSanPham()
                                + "' phải lớn hơn 0.");
            }
        }
    }

    public String them(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(p, ds);
        return dao.them(p, ds, tk);
    }

    public String capNhat(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(p, ds);
        return dao.capNhat(p, ds, tk);
    }

    public String luu(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        kiemTraHopLe(p, ds);
        return dao.luu(p, ds, tk);
    }

    public void xoa(String id, TaiKhoan tk) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new SQLException("Chưa chọn phiếu nhập hàng cần xóa.");
        }
        dao.xoa(id.trim(), tk);
    }

    public void duyet(String id, boolean dongY, String lyDo, TaiKhoan tk) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new SQLException("Chưa chọn phiếu nhập hàng cần duyệt.");
        }
        if (!dongY && (lyDo == null || lyDo.trim().isEmpty())) {
            throw new SQLException("Khi từ chối phiếu nhập kho cần nhập lý do từ chối.");
        }
        dao.duyet(id.trim(), dongY, lyDo, tk);
    }

    public List<ChiTietPhieuNhapHang> docVaKiemTraFileCSV(Path file) throws Exception {
        if (file == null || !Files.isRegularFile(file)) {
            throw new SQLException("Không tìm thấy file CSV nhập hàng đã chọn.");
        }
        return dao.docVaKiemTraFileCSV(file);
    }

    public Path xuatFileMauCSV() throws IOException {
        return dao.xuatFileMauCSV();
    }

    public Path xuatFileMauCSV(Path fileDich) throws IOException {
        return dao.xuatFileMauCSV(fileDich);
    }

    public static Path layDuongDanXuatMacDinh(String tenFile) throws IOException {
        return PhieuNhapHang_DAO.layDuongDanXuatMacDinh(tenFile);
    }
}
