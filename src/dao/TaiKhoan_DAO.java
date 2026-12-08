package dao;

import connectDB.ConnectDB;

import entity.NhanVien;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class TaiKhoan_DAO {
    // Salt cũng đánh dấu lần đổi mật khẩu gần nhất. Phiên chỉ tồn tại sau khi đăng nhập thành công.
    private static final Map<TaiKhoan, byte[]> PHIEN =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final String BAM_MAT_KHAU =
            "HASHBYTES('SHA2_256', %s + CONVERT(VARBINARY(256), CONVERT(NVARCHAR(128), ?)))";
    private static final String CHON_TAI_KHOAN =
            "SELECT tk.TenDangNhap, tk.Quyen, tk.MaNhanVien, tk.LanDauDangNhap, tk.MatKhauSalt,"
                    + " nv.HoTen, nv.VaiTro, nv.SDT, nv.Email, nv.DiaChi,"
                    + " nv.SoCCCD, nv.HinhTheNV, nv.GioiTinh, nv.NgaySinh, nv.NgayBatDauLV"
                    + " FROM dbo.TaiKhoan tk JOIN dbo.NhanVien nv ON tk.MaNhanVien = nv.MaNhanVien";

    private TaiKhoan docTaiKhoan(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien(rs.getString("MaNhanVien"));
        nv.setHoTen(rs.getString("HoTen"));
        nv.setVaiTro(rs.getString("VaiTro"));
        nv.setSdt(rs.getString("SDT"));
        nv.setEmail(rs.getString("Email"));
        nv.setDiaChi(rs.getString("DiaChi"));
        nv.setSoCCCD(rs.getString("SoCCCD"));
        nv.setHinhTheNV(rs.getBytes("HinhTheNV"));
        nv.setGioiTinh(rs.getString("GioiTinh"));
        Date ngaySinh = rs.getDate("NgaySinh");
        Date ngayBatDau = rs.getDate("NgayBatDauLV");
        nv.setNgaySinh(ngaySinh == null ? null : ngaySinh.toLocalDate());
        nv.setNgayBatDauLV(ngayBatDau == null ? null : ngayBatDau.toLocalDate());
        return new TaiKhoan(rs.getString("TenDangNhap"), rs.getString("Quyen"), null, nv,
                rs.getBoolean("LanDauDangNhap"));
    }

    public List<TaiKhoan> getAllTaiKhoan() throws SQLException {
        List<TaiKhoan> danhSach = new ArrayList<>();
        String sql = CHON_TAI_KHOAN + " ORDER BY tk.TenDangNhap";
        try (PreparedStatement stmt = ConnectDB.getConnection().prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) danhSach.add(docTaiKhoan(rs));
        }
        return danhSach;
    }

    public TaiKhoan kiemTraDangNhap(String tenDangNhap, String matKhau) throws SQLException {
        if (tenDangNhap == null || matKhau == null || matKhau.isEmpty() || matKhau.length() > 128) {
            return null;
        }
        String sql = CHON_TAI_KHOAN + " WHERE tk.TenDangNhap = ? AND tk.MatKhauHash = "
                + BAM_MAT_KHAU.formatted("tk.MatKhauSalt");
        try (PreparedStatement stmt = ConnectDB.getConnection().prepareStatement(sql)) {
            stmt.setString(1, tenDangNhap.trim());
            stmt.setNString(2, matKhau);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) return null;
                TaiKhoan tk = docTaiKhoan(rs);
                if (!quyenHopLe(tk.getQuyen(), tk.getNhanVien().getVaiTro())) {
                    throw new SQLException("Quyền tài khoản chưa khớp vai trò nhân viên.");
                }
                PHIEN.put(tk, rs.getBytes("MatKhauSalt"));
                return tk;
            }
        }
    }

    private static boolean quyenHopLe(String quyen, String vaiTro) {
        return ("ADMIN".equals(quyen) && "Quản lý".equals(vaiTro))
                || ("BAN_HANG".equals(quyen) && "Bán hàng".equals(vaiTro));
    }

    private static void kiemTraDoDaiMatKhau(String matKhau) throws SQLException {
        if (matKhau == null || matKhau.isEmpty() || matKhau.length() > 128) {
            throw new SQLException("Mật khẩu từ 1 đến 128 ký tự.");
        }
    }

    public boolean insertTaiKhoan(TaiKhoan tk) throws SQLException {
        return insertTaiKhoan(ConnectDB.getConnection(), tk, tk.getQuyen(),
                tk.getNhanVien().getMaNhanVien());
    }

    boolean insertTaiKhoan(Connection con, TaiKhoan tk, String quyen, String maNhanVien)
            throws SQLException {
        kiemTraDoDaiMatKhau(tk.getMatKhau());
        String sql = "DECLARE @salt BINARY(16) = CRYPT_GEN_RANDOM(16);"
                + " INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhauSalt, MatKhauHash, Quyen,"
                + " MaNhanVien, LanDauDangNhap) VALUES (?, @salt, "
                + BAM_MAT_KHAU.formatted("@salt") + ", ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tk.getTenDangNhap().trim());
            stmt.setNString(2, tk.getMatKhau());
            stmt.setString(3, quyen);
            stmt.setString(4, maNhanVien.trim());
            stmt.setBoolean(5, tk.isLanDauDangNhap());
            return stmt.executeUpdate() > 0;
        }
    }

    private byte[] capNhatMatKhau(Connection con, String user, String matKhauMoi,
            Boolean lanDau, String matKhauCu) throws SQLException {
        kiemTraDoDaiMatKhau(matKhauMoi);
        String sql = "DECLARE @salt BINARY(16) = CRYPT_GEN_RANDOM(16);"
                + " UPDATE dbo.TaiKhoan SET MatKhauSalt = @salt, MatKhauHash = "
                + BAM_MAT_KHAU.formatted("@salt")
                + ", LanDauDangNhap = COALESCE(?, LanDauDangNhap)"
                + " OUTPUT inserted.MatKhauSalt WHERE TenDangNhap = ?"
                + (matKhauCu == null ? "" : " AND MatKhauHash = " + BAM_MAT_KHAU.formatted("MatKhauSalt"));
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setNString(1, matKhauMoi);
            if (lanDau == null) stmt.setNull(2, Types.BIT);
            else stmt.setBoolean(2, lanDau);
            stmt.setString(3, user.trim());
            if (matKhauCu != null) stmt.setNString(4, matKhauCu);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        }
    }

    public boolean updateMatKhau(String tenDangNhap, String matKhauMoi) throws SQLException {
        return capNhatMatKhau(ConnectDB.getConnection(), tenDangNhap, matKhauMoi, null, null) != null;
    }

    public boolean updateQuyen(String tenDangNhap, String quyenMoi) throws SQLException {
        String sql = "UPDATE dbo.TaiKhoan SET Quyen = ? WHERE TenDangNhap = ?";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, quyenMoi);
            stmt.setString(2, tenDangNhap.trim());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteTaiKhoan(String tenDangNhap) throws SQLException {
        String sql = "DELETE FROM dbo.TaiKhoan WHERE TenDangNhap = ?";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tenDangNhap.trim());
            return stmt.executeUpdate() > 0;
        }
    }

    public void kiemTraQuyen(TaiKhoan taiKhoan, boolean canQuanLy) throws SQLException {
        byte[] saltPhien = taiKhoan == null ? null : PHIEN.get(taiKhoan);
        if (saltPhien == null || taiKhoan.getNhanVien() == null) {
            throw new SQLException("Vui lòng đăng nhập trước.");
        }
        String sql = "SELECT tk.Quyen, tk.MaNhanVien, tk.MatKhauSalt, nv.VaiTro"
                + " FROM dbo.TaiKhoan tk JOIN dbo.NhanVien nv ON tk.MaNhanVien = nv.MaNhanVien"
                + " WHERE tk.TenDangNhap = ?";
        try (PreparedStatement stmt = ConnectDB.getConnection().prepareStatement(sql)) {
            stmt.setString(1, taiKhoan.getTenDangNhap());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()
                        || !rs.getString("MaNhanVien").equals(taiKhoan.getNhanVien().getMaNhanVien())
                        || !rs.getString("Quyen").equals(taiKhoan.getQuyen())
                        || !quyenHopLe(rs.getString("Quyen"), rs.getString("VaiTro"))
                        || !Arrays.equals(saltPhien, rs.getBytes("MatKhauSalt"))) {
                    throw new SQLException("Thông tin tài khoản đã thay đổi. Vui lòng đăng nhập lại.");
                }
                if (canQuanLy && !"ADMIN".equals(rs.getString("Quyen"))) {
                    throw new SQLException("Chỉ quản lý được thực hiện chức năng này.");
                }
            }
        }
    }

    public List<TaiKhoan> getAllTaiKhoan(TaiKhoan taiKhoan) throws SQLException {
        kiemTraQuyen(taiKhoan, true);
        return getAllTaiKhoan();
    }

    public void updateMatKhau(String tenDangNhap, String matKhauMoi, TaiKhoan taiKhoan)
            throws SQLException {
        boolean tuDoi = taiKhoan != null && tenDangNhap.equals(taiKhoan.getTenDangNhap());
        kiemTraQuyen(taiKhoan, !tuDoi);
        byte[] salt = capNhatMatKhau(ConnectDB.getConnection(), tenDangNhap, matKhauMoi, null, null);
        if (salt == null) throw new SQLException("Không tìm thấy tài khoản cần đổi mật khẩu.");
        if (tuDoi) PHIEN.put(taiKhoan, salt);
    }

    public void doiMatKhauLanDauHoacTuDoi(TaiKhoan taiKhoan, String matKhauCu, String matKhauMoi)
            throws SQLException {
        kiemTraDoDaiMatKhau(matKhauCu);
        if (matKhauMoi == null || matKhauMoi.length() < 6 || matKhauMoi.length() > 128) {
            throw new SQLException("Mật khẩu mới phải từ 6 đến 128 ký tự.");
        }
        if (matKhauMoi.equals(matKhauCu)) {
            throw new SQLException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            kiemTraQuyen(taiKhoan, false);
            String user = taiKhoan.getTenDangNhap();
            byte[] salt = capNhatMatKhau(con, user, matKhauMoi, false, matKhauCu);
            if (salt == null) throw new SQLException("Mật khẩu hiện tại không chính xác.");
            new NhatKyHeThong_DAO().ghiLog(con, user, null, "Đổi mật khẩu",
                    "Tài khoản " + user + " tự đổi mật khẩu");
            con.commit();
            PHIEN.put(taiKhoan, salt);
            taiKhoan.setLanDauDangNhap(false);
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
        }
    }

    public void capLaiMatKhauMacDinh(String tenDangNhap, String matKhauTam, TaiKhoan adminTk)
            throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            throw new SQLException("Tên đăng nhập cần cấp lại mật khẩu không hợp lệ.");
        }
        if (matKhauTam == null || matKhauTam.isEmpty() || matKhauTam.length() > 128) {
            throw new SQLException("Mật khẩu tạm phải từ 1 đến 128 ký tự.");
        }
        String user = tenDangNhap.trim();
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            kiemTraQuyen(adminTk, true);
            byte[] salt = capNhatMatKhau(con, user, matKhauTam, true, null);
            if (salt == null) throw new SQLException("Không tìm thấy tài khoản cần cấp lại mật khẩu.");
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            adminTk.getTenDangNhap(),
                            null,
                            "Cấp lại mật khẩu",
                            "Cấp lại mật khẩu mặc định cho tài khoản " + user);
            con.commit();
            if (user.equalsIgnoreCase(adminTk.getTenDangNhap())) {
                PHIEN.put(adminTk, salt);
                adminTk.setLanDauDangNhap(true);
            }
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
        }
    }
}
