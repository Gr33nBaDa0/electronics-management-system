package bus;

import dao.SaoLuu_DAO;
import entity.TaiKhoan;

import java.sql.SQLException;

public class SaoLuu_BUS {
    private final SaoLuu_DAO dao = new SaoLuu_DAO();

    public String saoLuu(String duongDan, TaiKhoan tk) throws SQLException {
        if (duongDan == null || duongDan.trim().isEmpty()) {
            throw new SQLException("Đường dẫn tệp sao lưu (.bak) không được để trống.");
        }
        return dao.saoLuu(duongDan.trim(), tk);
    }

    public void kiemTra(String path, TaiKhoan tk) throws SQLException {
        if (path == null || path.trim().isEmpty()) {
            throw new SQLException("Vui lòng chọn tệp sao lưu (.bak) cần kiểm tra.");
        }
        dao.kiemTra(path.trim(), tk);
    }
}
