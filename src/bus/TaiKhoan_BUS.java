package bus;

import dao.TaiKhoan_DAO;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.util.List;

public class TaiKhoan_BUS {
    private final TaiKhoan_DAO dao = new TaiKhoan_DAO();

    public List<TaiKhoan> getAllTaiKhoan() throws SQLException {
        return dao.getAllTaiKhoan();
    }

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

    public void kiemTraQuyen(TaiKhoan taiKhoan, boolean canQuanLy) throws SQLException {
        dao.kiemTraQuyen(taiKhoan, canQuanLy);
    }

    public boolean insertTaiKhoan(TaiKhoan tk) throws SQLException {
        if (tk == null
                || tk.getTenDangNhap() == null
                || tk.getTenDangNhap().trim().isEmpty()
                || tk.getMatKhau() == null
                || tk.getMatKhau().trim().length() < 6) {
            throw new SQLException("Tài khoản hoặc mật khẩu không hợp lệ (tối thiểu 6 ký tự).");
        }
        return dao.insertTaiKhoan(tk);
    }

    public boolean updateMatKhau(String tenDangNhap, String matKhauMoi) throws SQLException {
        if (matKhauMoi == null || matKhauMoi.trim().length() < 6) {
            throw new SQLException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        return dao.updateMatKhau(tenDangNhap, matKhauMoi);
    }

    public void updateMatKhau(String tenDangNhap, String matKhauMoi, TaiKhoan taiKhoan)
            throws SQLException {
        if (matKhauMoi == null || matKhauMoi.trim().length() < 6) {
            throw new SQLException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        dao.updateMatKhau(tenDangNhap, matKhauMoi, taiKhoan);
    }

    public boolean updateQuyen(String tenDangNhap, String quyenMoi) throws SQLException {
        return dao.updateQuyen(tenDangNhap, quyenMoi);
    }

    public boolean deleteTaiKhoan(String tenDangNhap) throws SQLException {
        return dao.deleteTaiKhoan(tenDangNhap);
    }

    public void doiMatKhauLanDauHoacTuDoi(
            String tenDangNhap, String matKhauCu, String matKhauMoi) throws SQLException {
        if (matKhauMoi == null || matKhauMoi.trim().length() < 6) {
            throw new SQLException("Mật khẩu mới phải có tối thiểu 6 ký tự.");
        }
        if (matKhauCu != null && matKhauCu.equals(matKhauMoi)) {
            throw new SQLException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        dao.doiMatKhauLanDauHoacTuDoi(tenDangNhap, matKhauCu, matKhauMoi);
    }

    public void capLaiMatKhauMacDinh(
            String tenDangNhap, String matKhauTam, TaiKhoan adminTk) throws SQLException {
        dao.capLaiMatKhauMacDinh(tenDangNhap, matKhauTam, adminTk);
    }
}
