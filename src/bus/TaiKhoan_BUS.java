package bus;

import dao.TaiKhoan_DAO;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.util.List;

public class TaiKhoan_BUS {
    private final TaiKhoan_DAO dao = new TaiKhoan_DAO();

    public List<TaiKhoan> getAllTaiKhoan(TaiKhoan taiKhoan) throws SQLException {
        return dao.getAllTaiKhoan(taiKhoan);
    }

    public TaiKhoan kiemTraDangNhap(String tenDangNhap, String matKhau) throws SQLException {
        if (tenDangNhap == null
                || tenDangNhap.trim().isEmpty()
                || matKhau == null
                || matKhau.isEmpty()) {
            return null;
        }
        return dao.kiemTraDangNhap(tenDangNhap.trim(), matKhau);
    }

    public void dangXuat(TaiKhoan taiKhoan) {
        dao.dangXuat(taiKhoan);
    }

    public void kiemTraQuyen(TaiKhoan taiKhoan, boolean canQuanLy) throws SQLException {
        dao.kiemTraQuyen(taiKhoan, canQuanLy);
    }

    public void updateMatKhau(String tenDangNhap, String matKhauMoi, TaiKhoan taiKhoan)
            throws SQLException {
        if (matKhauMoi == null || matKhauMoi.length() < 8 || matKhauMoi.length() > 20) {
            throw new SQLException("Mật khẩu mới phải từ 8 đến 20 ký tự.");
        }
        dao.updateMatKhau(tenDangNhap, matKhauMoi, taiKhoan);
    }

    public void doiMatKhauLanDauHoacTuDoi(
            TaiKhoan taiKhoan, String matKhauCu, String matKhauMoi) throws SQLException {
        if (matKhauMoi == null || matKhauMoi.length() < 8 || matKhauMoi.length() > 20) {
            throw new SQLException("Mật khẩu mới phải từ 8 đến 20 ký tự.");
        }
        if (matKhauCu != null && matKhauCu.equals(matKhauMoi)) {
            throw new SQLException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        dao.doiMatKhauLanDauHoacTuDoi(taiKhoan, matKhauCu, matKhauMoi);
    }

    public void capLaiMatKhauMacDinh(
            String tenDangNhap, String matKhauTam, TaiKhoan adminTk) throws SQLException {
        if (matKhauTam == null || matKhauTam.length() < 8 || matKhauTam.length() > 20) {
            throw new SQLException("Mật khẩu tạm phải từ 8 đến 20 ký tự.");
        }
        dao.capLaiMatKhauMacDinh(tenDangNhap, matKhauTam, adminTk);
    }
}
