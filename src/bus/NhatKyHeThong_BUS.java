package bus;

import dao.NhatKyHeThong_DAO;
import entity.NhatKyHeThong;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NhatKyHeThong_BUS {
    private final NhatKyHeThong_DAO dao = new NhatKyHeThong_DAO();

    public void ghiLog(String tenDangNhap, String maPhanCong, String hanhDong, String chiTiet)
            throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            return;
        }
        String maHanhDong =
                (hanhDong == null || hanhDong.trim().isEmpty()) ? "THAO_TAC" : hanhDong.trim();
        dao.ghiLog(tenDangNhap.trim(), maPhanCong, maHanhDong, chiTiet);
    }

    public List<NhatKyHeThong> timLog(LocalDate tuNgay, LocalDate denNgay, String tuKhoa)
            throws SQLException {
        return timLog(tuNgay, denNgay, tuKhoa, null);
    }

    public List<NhatKyHeThong> timLog(
            LocalDate tuNgay, LocalDate denNgay, String tuKhoa, TaiKhoan tk) throws SQLException {
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            throw new SQLException("Ngày kết thúc lọc nhật ký không được trước ngày bắt đầu.");
        }
        return dao.timLog(tuNgay, denNgay, tuKhoa, tk);
    }
}
