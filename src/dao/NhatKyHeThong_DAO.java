package dao;

import connectDB.ConnectDB;

import entity.NhatKyHeThong;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NhatKyHeThong_DAO {

    public void ghiLog(
            Connection con,
            String tenDangNhap,
            String maPhanCong,
            String hanhDong,
            String chiTiet)
            throws SQLException {
        if (con == null) {
            throw new SQLException("Chưa có kết nối cơ sở dữ liệu để ghi nhật ký.");
        }
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            throw new SQLException("Thiếu tên đăng nhập khi ghi nhật ký.");
        }
        if (hanhDong == null || hanhDong.trim().isEmpty()) {
            throw new SQLException("Thiếu hành động khi ghi nhật ký.");
        }
        String hanhDongChuan = catChuoi(hanhDong.trim(), 40);
        String sql =
                "INSERT INTO dbo.NhatKyHeThong (TenDangNhap, MaPhanCong, HanhDong, ThoiGian,"
                        + " ChiTiet) VALUES (?, ?, ?, SYSDATETIME(), ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tenDangNhap.trim());
            if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
                stmt.setNull(2, Types.VARCHAR);
            } else {
                stmt.setString(2, catChuoi(maPhanCong.trim(), 20));
            }
            stmt.setString(3, hanhDongChuan);
            if (chiTiet == null || chiTiet.trim().isEmpty()) {
                stmt.setNull(4, Types.NVARCHAR);
            } else {
                stmt.setString(4, catChuoi(chiTiet.trim(), 255));
            }
            stmt.executeUpdate();
        }
    }

    public void ghiLog(String tenDangNhap, String maPhanCong, String hanhDong, String chiTiet)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        ghiLog(con, tenDangNhap, maPhanCong, hanhDong, chiTiet);
    }

    public List<NhatKyHeThong> timLog(LocalDate tuNgay, LocalDate denNgay, String tuKhoa)
            throws SQLException {
        return timLog(tuNgay, denNgay, tuKhoa, null);
    }

    public List<NhatKyHeThong> timLog(
            LocalDate tuNgay, LocalDate denNgay, String tuKhoa, TaiKhoan tk) throws SQLException {
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            throw new SQLException("Ngày kết thúc không được nhỏ hơn ngày bắt đầu.");
        }
        boolean chiXemCuaMinh = tk != null && !"ADMIN".equals(tk.getQuyen());
        if (chiXemCuaMinh
                && (tk.getTenDangNhap() == null || tk.getTenDangNhap().trim().isEmpty())) {
            throw new SQLException("Thiếu thông tin tài khoản khi tra cứu nhật ký.");
        }
        List<NhatKyHeThong> ds = new ArrayList<>();
        String tuKhoaChuan = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase(Locale.ROOT);
        String mauTim = "%" + tuKhoaChuan + "%";
        String sql =
                "SELECT MaLog, TenDangNhap, MaPhanCong, HanhDong, ThoiGian, ChiTiet "
                        + "FROM dbo.NhatKyHeThong "
                        + "WHERE (? = 0 OR CAST(ThoiGian AS DATE) >= ?) "
                        + "AND (? = 0 OR CAST(ThoiGian AS DATE) <= ?) "
                        + "AND (? = '' "
                        + "OR LOWER(ISNULL(TenDangNhap, '')) LIKE ? "
                        + "OR LOWER(ISNULL(MaPhanCong, '')) LIKE ? "
                        + "OR LOWER(ISNULL(HanhDong, N'')) LIKE ? "
                        + "OR LOWER(ISNULL(ChiTiet, N'')) LIKE ?) "
                        + (chiXemCuaMinh ? "AND TenDangNhap = ? " : "")
                        + "ORDER BY ThoiGian DESC, MaLog DESC";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, tuNgay == null ? 0 : 1);
            stmt.setDate(
                    2, Date.valueOf(tuNgay == null ? LocalDate.of(1900, 1, 1) : tuNgay));
            stmt.setInt(3, denNgay == null ? 0 : 1);
            stmt.setDate(
                    4, Date.valueOf(denNgay == null ? LocalDate.of(9999, 12, 31) : denNgay));
            stmt.setString(5, tuKhoaChuan);
            stmt.setString(6, mauTim);
            stmt.setString(7, mauTim);
            stmt.setString(8, mauTim);
            stmt.setString(9, mauTim);
            if (chiXemCuaMinh) {
                stmt.setString(10, tk.getTenDangNhap().trim());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    NhatKyHeThong log = new NhatKyHeThong();
                    log.setMaLog(rs.getLong("MaLog"));
                    log.setTenDangNhap(rs.getString("TenDangNhap"));
                    log.setMaPhanCong(rs.getString("MaPhanCong"));
                    log.setHanhDong(rs.getString("HanhDong"));
                    Timestamp tg = rs.getTimestamp("ThoiGian");
                    log.setThoiGian(tg == null ? null : tg.toLocalDateTime());
                    log.setChiTiet(rs.getString("ChiTiet"));
                    ds.add(log);
                }
            }
        }
        return ds;
    }

    private static String catChuoi(String s, int doDaiToiDa) {
        if (s == null || s.length() <= doDaiToiDa) {
            return s;
        }
        return s.substring(0, doDaiToiDa);
    }
}
