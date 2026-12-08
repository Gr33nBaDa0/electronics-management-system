package dao;

import connectDB.ConnectDB;

import entity.KhachHang;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KhachHang_DAO {

    private static Connection layKetNoi() throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean hopLe = false;
        if (con != null) {
            try {
                hopLe = !con.isClosed() && con.isValid(2);
            } catch (SQLException | AbstractMethodError ignore) {
                hopLe = false;
            }
        }
        if (!hopLe) {
            ConnectDB.dongKetNoi();
            con = ConnectDB.getConnection();
        }
        if (con == null || con.isClosed()) {
            throw new SQLException(
                    "Chưa kết nối được SQL Server. Vui lòng kiểm tra dịch vụ cơ sở dữ liệu.");
        }
        return con;
    }

    private static KhachHang docKhachHang(ResultSet rs) throws SQLException {
        KhachHang khachHang = new KhachHang();
        khachHang.setMaKhachHang(rs.getString("MaKhachHang"));
        khachHang.setHoTen(rs.getString("HoTen"));
        khachHang.setSoDienThoai(rs.getString("SoDienThoai"));
        khachHang.setDiaChi(rs.getString("DiaChi"));
        khachHang.setDiemTichLuy(rs.getInt("DiemTichLuy"));
        khachHang.setEmail(rs.getString("Email"));
        return khachHang;
    }

    private static String chuanHoaTuyChon(String giaTri) {
        if (giaTri == null) return null;
        String chuan = giaTri.trim();
        return chuan.isEmpty() ? null : chuan;
    }

    private static void ganChuoiTuyChon(PreparedStatement stmt, int viTri, String giaTri, int kieuSql)
            throws SQLException {
        String chuan = chuanHoaTuyChon(giaTri);
        if (chuan == null) {
            stmt.setNull(viTri, kieuSql);
        } else {
            stmt.setString(viTri, chuan);
        }
    }

    private static void kiemTraTrungSoDienThoai(Connection con, String sdt, String maBoQua)
            throws SQLException {
        String sql =
                "SELECT MaKhachHang FROM dbo.KhachHang WITH (UPDLOCK, HOLDLOCK) WHERE"
                        + " SoDienThoai = ?"
                        + (maBoQua == null ? "" : " AND MaKhachHang <> ?");
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, sdt);
            if (maBoQua != null) {
                stmt.setString(2, maBoQua);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String maTrung = rs.getString("MaKhachHang");
                    throw new SQLException(
                            "Số điện thoại "
                                    + sdt
                                    + " đã được đăng ký cho khách hàng "
                                    + maTrung
                                    + ".");
                }
            }
        }
    }

    private static void rollbackAnToan(Connection con, Throwable loiGoc) {
        try {
            con.rollback();
        } catch (SQLException ex) {
            if (loiGoc != null) {
                loiGoc.addSuppressed(ex);
            }
        }
    }

    private static void khoiPhucKetNoi(Connection con, boolean tuDongCommitCu, int mucCoLapCu) {
        try {
            con.setAutoCommit(tuDongCommitCu);
        } catch (SQLException ignore) {
        }
        try {
            con.setTransactionIsolation(mucCoLapCu);
        } catch (SQLException ignore) {
        }
    }

    /** Mã hiển thị trên form; không giữ chỗ trước khi người dùng Lưu. */
    public String layMaTiepTheo() throws SQLException {
        return taoMaTiepTheo(layKetNoi(), false);
    }

    /** Sinh mã khách hàng theo năm hiện hành dạng KH2026xxxx, khóa phạm vi khi ghi. */
    private String taoMaTiepTheo(Connection con, boolean khoa) throws SQLException {
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối được SQL Server.");
        }
        int nam = LocalDate.now().getYear();
        String tienTo = "KH" + nam;
        String sql =
                "SELECT TOP (1) MaKhachHang FROM dbo.KhachHang"
                        + (khoa ? " WITH (UPDLOCK,HOLDLOCK)" : "")
                        + " WHERE MaKhachHang LIKE ? ORDER BY MaKhachHang DESC";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tienTo + "[0-9][0-9][0-9][0-9]");
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String ma = rs.getString(1);
                    if (ma != null && ma.length() > tienTo.length()) {
                        lonNhat = Integer.parseInt(ma.substring(tienTo.length()));
                    }
                }
            }
        }
        if (lonNhat >= 9999) {
            throw new SQLException("Đã hết dải mã KH năm " + nam + ".");
        }
        return tienTo + String.format(Locale.ROOT, "%04d", lonNhat + 1);
    }

    public List<KhachHang> getAllKhachHang() throws SQLException {
        List<KhachHang> ds = new ArrayList<>();
        String sql = "SELECT * FROM dbo.KhachHang ORDER BY MaKhachHang";
        Connection con = layKetNoi();
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ds.add(docKhachHang(rs));
            }
        }
        return ds;
    }

    /** Tra cứu trực tiếp theo SĐT tận dụng chỉ mục UNIQUE của cột SoDienThoai. */
    public KhachHang timTheoSoDienThoai(String sdt) throws SQLException {
        if (sdt == null || sdt.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM dbo.KhachHang WHERE SoDienThoai = ?";
        Connection con = layKetNoi();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, sdt.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? docKhachHang(rs) : null;
            }
        }
    }

    /** Tra cứu trực tiếp một khách hàng theo mã (dùng khi POS cần làm mới điểm tích lũy). */
    public KhachHang timTheoMa(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return null;
        }
        return tim(layKetNoi(), ma.trim());
    }

    /** Tìm nhanh tối đa {@code gioiHan} khách hàng theo SĐT, mã hoặc họ tên ngay tại SQL Server. */
    public List<KhachHang> timNhanh(String tuKhoa, int gioiHan) throws SQLException {
        List<KhachHang> ds = new ArrayList<>();
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return ds;
        }
        String sach = tuKhoa.trim();
        int top = Math.max(1, Math.min(gioiHan, 50));
        String mau = "%" + sach + "%";
        String mauBatDau = sach + "%";
        String sql =
                "SELECT TOP ("
                        + top
                        + ") * FROM dbo.KhachHang"
                        + " WHERE SoDienThoai LIKE ? OR MaKhachHang LIKE ? OR HoTen LIKE ?"
                        + " ORDER BY CASE WHEN SoDienThoai = ? THEN 0"
                        + " WHEN SoDienThoai LIKE ? THEN 1"
                        + " WHEN MaKhachHang = ? THEN 2 ELSE 3 END, SoDienThoai, MaKhachHang";
        Connection con = layKetNoi();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, mau);
            stmt.setString(2, mau);
            stmt.setString(3, mau);
            stmt.setString(4, sach);
            stmt.setString(5, mauBatDau);
            stmt.setString(6, sach);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ds.add(docKhachHang(rs));
                }
            }
        }
        return ds;
    }

    static KhachHang tim(Connection con, String ma) throws SQLException {
        String sql = "SELECT * FROM dbo.KhachHang WHERE MaKhachHang=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ma);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? docKhachHang(rs) : null;
            }
        }
    }

    public boolean insertKhachHang(KhachHang x, TaiKhoan tk) throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String hoTen = x.getHoTen() == null ? "" : x.getHoTen().trim();
            String sdt = x.getSoDienThoai() == null ? "" : x.getSoDienThoai().trim();
            String diaChi = chuanHoaTuyChon(x.getDiaChi());
            String email = chuanHoaTuyChon(x.getEmail());

            kiemTraTrungSoDienThoai(con, sdt, null);
            String maMoi = taoMaTiepTheo(con, true);
            String sql =
                    "INSERT INTO dbo.KhachHang"
                            + " (MaKhachHang,HoTen,SoDienThoai,DiaChi,DiemTichLuy,Email) VALUES"
                            + " (?,?,?,?,?,?)";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, maMoi);
                stmt.setString(2, hoTen);
                stmt.setString(3, sdt);
                ganChuoiTuyChon(stmt, 4, diaChi, Types.NVARCHAR);
                stmt.setInt(5, 0);
                ganChuoiTuyChon(stmt, 6, email, Types.VARCHAR);
                stmt.executeUpdate();
            }
            con.commit();
            x.setMaKhachHang(maMoi);
            x.setHoTen(hoTen);
            x.setSoDienThoai(sdt);
            x.setDiaChi(diaChi);
            x.setEmail(email);
            x.setDiemTichLuy(0);
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }

    public boolean deleteKhachHang(String ma, TaiKhoan tk) throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            String sqlKiemTraHD = "SELECT TOP (1) 1 FROM dbo.HoaDon WHERE MaKhachHang=?";
            try (PreparedStatement stmtHD = con.prepareStatement(sqlKiemTraHD)) {
                stmtHD.setString(1, ma);
                try (ResultSet rsHD = stmtHD.executeQuery()) {
                    if (rsHD.next()) {
                        throw new SQLException(
                                "Không thể xóa khách hàng "
                                        + ma
                                        + " vì đã phát sinh hóa đơn mua hàng.");
                    }
                }
            }
            String sql = "DELETE FROM dbo.KhachHang WHERE MaKhachHang=?";
            int soDongXoa;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, ma);
                soDongXoa = stmt.executeUpdate();
            } catch (SQLException fkEx) {
                if (fkEx.getErrorCode() == 547) {
                    throw new SQLException(
                            "Không thể xóa khách hàng "
                                    + ma
                                    + " vì đang gắn với chứng từ liên quan.");
                }
                throw fkEx;
            }
            if (soDongXoa != 1) {
                throw new SQLException("Không tìm thấy khách hàng cần xóa.");
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }

    public static void doiDiem(Connection con, String ma, int thayDoi) throws SQLException {
        String sql =
                "UPDATE dbo.KhachHang SET DiemTichLuy=DiemTichLuy+? WHERE MaKhachHang=? AND"
                        + " DiemTichLuy+?>=0";
        int soDongCapNhat;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, thayDoi);
            stmt.setString(2, ma);
            stmt.setInt(3, thayDoi);
            soDongCapNhat = stmt.executeUpdate();
        }
        if (soDongCapNhat != 1) {
            throw new SQLException(
                    "Không đủ điểm để sử dụng / thu hồi. Vui lòng xử lý điểm trước.");
        }
    }

    public boolean updateKhachHang(KhachHang x, TaiKhoan tk) throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String maKH = x.getMaKhachHang().trim();
            String hoTen = x.getHoTen() == null ? "" : x.getHoTen().trim();
            String sdt = x.getSoDienThoai() == null ? "" : x.getSoDienThoai().trim();
            String diaChi = chuanHoaTuyChon(x.getDiaChi());
            String email = chuanHoaTuyChon(x.getEmail());

            kiemTraTrungSoDienThoai(con, sdt, maKH);
            String sqlCapNhat =
                    "UPDATE dbo.KhachHang SET HoTen=?,SoDienThoai=?,DiaChi=?,Email=? WHERE"
                            + " MaKhachHang=?";
            int soDongCapNhat;
            try (PreparedStatement stmtCapNhat = con.prepareStatement(sqlCapNhat)) {
                stmtCapNhat.setString(1, hoTen);
                stmtCapNhat.setString(2, sdt);
                ganChuoiTuyChon(stmtCapNhat, 3, diaChi, Types.NVARCHAR);
                ganChuoiTuyChon(stmtCapNhat, 4, email, Types.VARCHAR);
                stmtCapNhat.setString(5, maKH);
                soDongCapNhat = stmtCapNhat.executeUpdate();
            }
            if (soDongCapNhat != 1) {
                throw new SQLException("Không tìm thấy dữ liệu để sửa.");
            }
            con.commit();
            x.setMaKhachHang(maKH);
            x.setHoTen(hoTen);
            x.setSoDienThoai(sdt);
            x.setDiaChi(diaChi);
            x.setEmail(email);
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }
}
