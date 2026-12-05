package dao;

import connectDB.ConnectDB;

import entity.NhanVien;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TaiKhoan_DAO {
    public List<TaiKhoan> getAllTaiKhoan() throws SQLException {
        List<TaiKhoan> danhSach = new ArrayList<>();
        String sql =
                "SELECT tk.*, nv.HoTen, nv.VaiTro, nv.SDT, nv.Email, nv.DiaChi, "
                        + "nv.SoCCCD, nv.HinhTheNV, nv.GioiTinh, nv.NgaySinh, nv.NgayBatDauLV "
                        + "FROM dbo.TaiKhoan tk JOIN dbo.NhanVien nv "
                        + "ON tk.MaNhanVien = nv.MaNhanVien ORDER BY tk.TenDangNhap";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String user = rs.getString("TenDangNhap");
                String pass = rs.getString("MatKhau");
                String quyen = rs.getString("Quyen");
                boolean lanDau = rs.getBoolean("LanDauDangNhap");
                String maNhanVien = rs.getString("MaNhanVien");
                NhanVien nv = new NhanVien(maNhanVien);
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
                danhSach.add(new TaiKhoan(user, quyen, pass, nv, lanDau));
            }
        }
        return danhSach;
    }

    public TaiKhoan kiemTraDangNhap(String tenDangNhap, String matKhau) throws SQLException {
        String sql =
                "SELECT tk.*, nv.HoTen, nv.VaiTro, nv.SDT, nv.Email, nv.DiaChi, "
                        + "nv.SoCCCD, nv.HinhTheNV, nv.GioiTinh, nv.NgaySinh, nv.NgayBatDauLV "
                        + "FROM dbo.TaiKhoan tk JOIN dbo.NhanVien nv "
                        + "ON tk.MaNhanVien = nv.MaNhanVien "
                        + "WHERE tk.TenDangNhap = ? AND tk.MatKhau = ?";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tenDangNhap.trim());
            stmt.setString(2, matKhau);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !matKhau.equals(rs.getString("MatKhau"))) {
                    return null;
                }
                String user = rs.getString("TenDangNhap");
                String pass = rs.getString("MatKhau");
                String quyen = rs.getString("Quyen");
                boolean lanDau = rs.getBoolean("LanDauDangNhap");
                String maNhanVien = rs.getString("MaNhanVien");
                NhanVien nv = new NhanVien(maNhanVien);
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
                TaiKhoan tk = new TaiKhoan(user, quyen, pass, nv, lanDau);
                String vaiTro = tk.getNhanVien().getVaiTro();
                boolean hopLe =
                        ("ADMIN".equals(tk.getQuyen()) && "Quản lý".equals(vaiTro))
                                || ("BAN_HANG".equals(tk.getQuyen()) && "Bán hàng".equals(vaiTro));
                if (!hopLe) {
                    throw new SQLException("Quyền tài khoản chưa khớp vai trò nhân viên.");
                }
                return tk;
            }
        }
    }

    public boolean insertTaiKhoan(TaiKhoan tk) throws SQLException {
        String sql =
                "INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhau, Quyen, MaNhanVien, LanDauDangNhap)"
                        + " VALUES (?, ?, ?, ?, ?)";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tk.getTenDangNhap().trim());
            stmt.setString(2, tk.getMatKhau());
            stmt.setString(3, tk.getQuyen());
            stmt.setString(4, tk.getNhanVien().getMaNhanVien().trim());
            stmt.setBoolean(5, tk.isLanDauDangNhap());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateMatKhau(String tenDangNhap, String matKhauMoi) throws SQLException {
        String sql = "UPDATE dbo.TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ?";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, matKhauMoi);
            stmt.setString(2, tenDangNhap.trim());
            return stmt.executeUpdate() > 0;
        }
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

    // Các màn hình mới dùng lại cách truy vấn ở các phương thức phía trên.
    public void kiemTraQuyen(TaiKhoan taiKhoan, boolean canQuanLy) throws SQLException {
        if (taiKhoan == null || taiKhoan.getNhanVien() == null) {
            throw new SQLException("Vui lòng đăng nhập trước.");
        }
        TaiKhoan hienTai = kiemTraDangNhap(taiKhoan.getTenDangNhap(), taiKhoan.getMatKhau());
        if (hienTai == null
                || !hienTai.getNhanVien()
                        .getMaNhanVien()
                        .equals(taiKhoan.getNhanVien().getMaNhanVien())
                || !hienTai.getQuyen().equals(taiKhoan.getQuyen())) {
            throw new SQLException("Thông tin tài khoản đã thay đổi. Vui lòng đăng nhập lại.");
        }
        if (canQuanLy && !"ADMIN".equals(hienTai.getQuyen())) {
            throw new SQLException("Chỉ quản lý được thực hiện chức năng này.");
        }
    }

    public List<TaiKhoan> getAllTaiKhoan(TaiKhoan taiKhoan) throws SQLException {
        kiemTraQuyen(taiKhoan, true);
        return getAllTaiKhoan();
    }

    public void updateMatKhau(String tenDangNhap, String matKhauMoi, TaiKhoan taiKhoan)
            throws SQLException {
        kiemTraQuyen(taiKhoan, !tenDangNhap.equals(taiKhoan.getTenDangNhap()));
        if (matKhauMoi == null || matKhauMoi.isEmpty() || matKhauMoi.length() > 128) {
            throw new SQLException("Mật khẩu từ 1 đến 128 ký tự.");
        }
        if (!updateMatKhau(tenDangNhap, matKhauMoi)) {
            throw new SQLException("Không tìm thấy tài khoản cần đổi mật khẩu.");
        }
        if (tenDangNhap.equals(taiKhoan.getTenDangNhap())) {
            taiKhoan.setMatKhau(matKhauMoi);
        }
    }

    public void doiMatKhauLanDauHoacTuDoi(String tenDangNhap, String matKhauCu, String matKhauMoi)
            throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            throw new SQLException("Tên đăng nhập không hợp lệ.");
        }
        if (matKhauCu == null) {
            throw new SQLException("Vui lòng nhập mật khẩu hiện tại.");
        }
        if (matKhauMoi == null || matKhauMoi.length() < 6 || matKhauMoi.length() > 128) {
            throw new SQLException("Mật khẩu mới phải từ 6 đến 128 ký tự.");
        }
        if (matKhauMoi.equals(matKhauCu)) {
            throw new SQLException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        String user = tenDangNhap.trim();
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            String sqlKiemTra =
                    "SELECT TenDangNhap, MatKhau FROM dbo.TaiKhoan WITH (UPDLOCK, HOLDLOCK) WHERE"
                            + " TenDangNhap = ?";
            String userDb;
            try (PreparedStatement stmt = con.prepareStatement(sqlKiemTra)) {
                stmt.setString(1, user);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy tài khoản: " + user);
                    }
                    String passDb = rs.getString("MatKhau");
                    if (!matKhauCu.equals(passDb)) {
                        throw new SQLException("Mật khẩu hiện tại không chính xác.");
                    }
                    userDb = rs.getString("TenDangNhap");
                }
            }
            String sqlCapNhat =
                    "UPDATE dbo.TaiKhoan SET MatKhau = ?, LanDauDangNhap = 0 WHERE TenDangNhap = ?";
            try (PreparedStatement stmt = con.prepareStatement(sqlCapNhat)) {
                stmt.setString(1, matKhauMoi);
                stmt.setString(2, userDb);
                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Không thể cập nhật mật khẩu.");
                }
            }
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            userDb,
                            null,
                            "Đổi mật khẩu",
                            "Tài khoản " + userDb + " tự đổi mật khẩu");
            con.commit();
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
            String sql =
                    "UPDATE dbo.TaiKhoan SET MatKhau = ?, LanDauDangNhap = 1 WHERE TenDangNhap = ?";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, matKhauTam);
                stmt.setString(2, user);
                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Không tìm thấy tài khoản cần cấp lại mật khẩu.");
                }
            }
            if (user.equalsIgnoreCase(adminTk.getTenDangNhap().trim())) {
                adminTk.setMatKhau(matKhauTam);
                adminTk.setLanDauDangNhap(true);
            }
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            adminTk.getTenDangNhap(),
                            null,
                            "Cấp lại mật khẩu",
                            "Cấp lại mật khẩu mặc định cho tài khoản " + user);
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
        }
    }
}
