package bus;

import dao.CaLamViec_DAO;
import entity.CaLamViec;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.util.List;

public class CaLamViec_BUS {
    private final CaLamViec_DAO dao = new CaLamViec_DAO();

    public List<CaLamViec> getAllCaLamViec() throws SQLException {
        return dao.getAllCaLamViec();
    }

    public void kiemTraHopLe(CaLamViec x) throws SQLException {
        if (x == null) {
            throw new SQLException("Thông tin ca làm việc không hợp lệ.");
        }
        if (x.getMaCa() == null || !x.getMaCa().trim().matches("^CA\\d{2}$")) {
            throw new SQLException("Mã ca phải theo định dạng CAxx (ví dụ: CA01).");
        }
        if (x.getTenCa() == null || x.getTenCa().trim().isEmpty()) {
            throw new SQLException("Tên ca làm việc không được để trống.");
        }
        if (x.getGioBatDau() == null
                || x.getGioKetThuc() == null
                || !x.getGioKetThuc().isAfter(x.getGioBatDau())) {
            throw new SQLException("Giờ kết thúc ca phải sau giờ bắt đầu ca.");
        }
    }

    public boolean insertCaLamViec(CaLamViec x, TaiKhoan tk) throws SQLException {
        kiemTraHopLe(x);
        return dao.insertCaLamViec(x, tk);
    }

    public boolean updateCaLamViec(CaLamViec x, TaiKhoan tk) throws SQLException {
        kiemTraHopLe(x);
        return dao.updateCaLamViec(x, tk);
    }

    public boolean deleteCaLamViec(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Chưa chọn mã ca cần xóa.");
        }
        return dao.deleteCaLamViec(ma.trim(), tk);
    }
}
