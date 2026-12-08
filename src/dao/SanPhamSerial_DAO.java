package dao;

import connectDB.ConnectDB;

import entity.SanPham;
import entity.SanPhamSerial;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SanPhamSerial_DAO {

    private static final String SELECT_JOIN_SAN_PHAM =
            "SELECT sr.SoSerial, sr.MaSanPham, sr.MaPhieuNhap, sr.NgayNhap,"
                + " sr.TrangThai AS TrangThaiSerial, sr.MaHoaDonHienTai,"
                + " sp.TenSanPham, sp.LoaiHang, sp.ThuongHieu, sp.DonGiaBan, sp.GiaNhap,"
                + " sp.ThongSoKiThuat, sp.XuatXu, sp.TrangThai AS TrangThaiSP,"
                + " sp.ThoiHanBaoHanh, sp.SoLuongTon, sp.HinhAnh,"
                + " sp.MaVach, sp.QuanLySerial, sp.NgayNhapGanNhat"
                + " FROM dbo.SanPhamSerial sr"
                + " JOIN dbo.SanPham sp ON sp.MaSanPham = sr.MaSanPham";

    private static SanPhamSerial docSerialKemSanPham(ResultSet rs) throws SQLException {
        SanPham sp = new SanPham();
        sp.setMaSanPham(rs.getString("MaSanPham"));
        sp.setTenSanPham(rs.getString("TenSanPham"));
        sp.setLoaiHang(rs.getString("LoaiHang"));
        sp.setThuongHieu(rs.getString("ThuongHieu"));
        sp.setDonGiaBan(rs.getDouble("DonGiaBan"));
        sp.setGiaNhap(rs.getDouble("GiaNhap"));
        sp.setThongSoKiThuat(rs.getString("ThongSoKiThuat"));
        sp.setXuatXu(rs.getString("XuatXu"));
        sp.setTrangThai(rs.getString("TrangThaiSP"));
        sp.setThoiHanBaoHanh(rs.getInt("ThoiHanBaoHanh"));
        sp.setSoLuongTon(rs.getInt("SoLuongTon"));
        sp.setHinhAnh(rs.getString("HinhAnh"));
        sp.setMaVach(rs.getString("MaVach"));
        sp.setQuanLySerial(rs.getBoolean("QuanLySerial"));
        Date ngayNhapGanNhat = rs.getDate("NgayNhapGanNhat");
        sp.setNgayNhapGanNhat(ngayNhapGanNhat == null ? null : ngayNhapGanNhat.toLocalDate());

        SanPhamSerial sr = new SanPhamSerial();
        sr.setSoSerial(rs.getString("SoSerial"));
        sr.setSanPham(sp);
        sr.setMaPhieuNhap(rs.getString("MaPhieuNhap"));
        Timestamp ngayNhap = rs.getTimestamp("NgayNhap");
        sr.setNgayNhap(ngayNhap == null ? null : ngayNhap.toLocalDateTime());
        sr.setTrangThai(rs.getString("TrangThaiSerial"));
        sr.setMaHoaDonHienTai(rs.getString("MaHoaDonHienTai"));
        return sr;
    }

    private static List<String> chuanHoaDanhSachSerial(List<String> dsSerial) throws SQLException {
        List<String> dsChuan = new ArrayList<>();
        if (dsSerial == null) {
            return dsChuan;
        }
        for (String raw : dsSerial) {
            if (raw == null || raw.trim().isEmpty()) {
                throw new SQLException("Số Serial không được để trống.");
            }
            String so = raw.trim();
            if (so.length() > 40) {
                throw new SQLException("Số Serial tối đa 40 ký tự: " + so);
            }
            for (String daCo : dsChuan) {
                if (daCo.equalsIgnoreCase(so)) {
                    throw new SQLException("Trùng số Serial trong danh sách: " + so);
                }
            }
            dsChuan.add(so);
        }
        return dsChuan;
    }

    public static List<String> tachChuoiSerial(String chuoiSerial) {
        List<String> ds = new ArrayList<>();
        if (chuoiSerial == null || chuoiSerial.trim().isEmpty()) {
            return ds;
        }
        String[] phan = chuoiSerial.split("[;,\\r\\n]+");
        for (String p : phan) {
            String so = p.trim();
            if (!so.isEmpty()) {
                ds.add(so);
            }
        }
        return ds;
    }

    public static String gopChuoiSerial(List<String> dsSerial) {
        if (dsSerial == null || dsSerial.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (String s : dsSerial) {
            if (s == null || s.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(s.trim());
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    public List<SanPhamSerial> getTheoSanPham(String maSP, String trangThai) throws SQLException {
        return getTheoSanPham(ConnectDB.getConnection(), maSP, trangThai);
    }

    public List<SanPhamSerial> getTheoSanPham(Connection con, String maSP, String trangThai)
            throws SQLException {
        List<SanPhamSerial> ds = new ArrayList<>();
        if (maSP == null || maSP.trim().isEmpty()) {
            return ds;
        }
        boolean locTrangThai = trangThai != null && !trangThai.trim().isEmpty();
        String sql =
                SELECT_JOIN_SAN_PHAM
                        + " WHERE sr.MaSanPham = ?"
                        + (locTrangThai ? " AND sr.TrangThai = ?" : "")
                        + " ORDER BY sr.NgayNhap ASC, sr.SoSerial ASC";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maSP.trim());
            if (locTrangThai) {
                stmt.setString(2, trangThai.trim());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ds.add(docSerialKemSanPham(rs));
                }
            }
        }
        return ds;
    }

    public SanPhamSerial timTheoSerial(String soSerial) throws SQLException {
        return timTheoSerial(ConnectDB.getConnection(), soSerial);
    }

    public SanPhamSerial timTheoSerial(Connection con, String soSerial) throws SQLException {
        if (soSerial == null || soSerial.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_JOIN_SAN_PHAM + " WHERE sr.SoSerial = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, soSerial.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docSerialKemSanPham(rs);
                }
                return null;
            }
        }
    }

    public boolean tonTaiSerial(String soSerial) throws SQLException {
        return tonTaiSerial(ConnectDB.getConnection(), soSerial);
    }

    public boolean tonTaiSerial(Connection con, String soSerial) throws SQLException {
        if (soSerial == null || soSerial.trim().isEmpty()) {
            return false;
        }
        boolean giuKhoa = !con.getAutoCommit();
        String sql =
                "SELECT SoSerial FROM dbo.SanPhamSerial"
                        + (giuKhoa ? " WITH (UPDLOCK, HOLDLOCK)" : "")
                        + " WHERE SoSerial = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, soSerial.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void themDanhSachKhiDuyetNhap(
            Connection con, String maPhieuNhap, String maSP, List<String> dsSerial)
            throws SQLException {
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối SQL.");
        }
        if (maSP == null || maSP.trim().isEmpty()) {
            throw new SQLException("Mã sản phẩm không hợp lệ.");
        }
        if (dsSerial == null || dsSerial.isEmpty()) {
            throw new SQLException("Danh sách Serial nhập kho không được rỗng.");
        }
        List<String> dsChuan = chuanHoaDanhSachSerial(dsSerial);
        for (String soSerial : dsChuan) {
            if (tonTaiSerial(con, soSerial)) {
                throw new SQLException("Số Serial đã tồn tại trong hệ thống: " + soSerial);
            }
        }
        String sqlInsert =
                "INSERT INTO dbo.SanPhamSerial"
                        + " (SoSerial, MaSanPham, MaPhieuNhap, NgayNhap, TrangThai, MaHoaDonHienTai)"
                        + " VALUES (?, ?, ?, SYSDATETIME(), N'Trong kho', NULL)";
        try (PreparedStatement stmt = con.prepareStatement(sqlInsert)) {
            for (String soSerial : dsChuan) {
                stmt.setString(1, soSerial);
                stmt.setString(2, maSP.trim());
                if (maPhieuNhap == null || maPhieuNhap.trim().isEmpty()) {
                    stmt.setNull(3, Types.VARCHAR);
                } else {
                    stmt.setString(3, maPhieuNhap.trim());
                }
                stmt.executeUpdate();
            }
        }
        String sqlCapNhatNgayNhap =
                "UPDATE dbo.SanPham SET NgayNhapGanNhat = CAST(SYSDATETIME() AS DATE)"
                        + " WHERE MaSanPham = ?";
        try (PreparedStatement stmt = con.prepareStatement(sqlCapNhatNgayNhap)) {
            stmt.setString(1, maSP.trim());
            stmt.executeUpdate();
        }
    }

    public void capNhatTrangThaiBan(
            Connection con, List<String> dsSerial, String maHoaDon, String trangThaiMoi)
            throws SQLException {
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối SQL.");
        }
        if (dsSerial == null || dsSerial.isEmpty()) {
            return;
        }
        if (!"Giữ đơn nháp".equals(trangThaiMoi)
                && !"Đã bán".equals(trangThaiMoi)
                && !"Trong kho".equals(trangThaiMoi)) {
            throw new SQLException("Trạng thái Serial bán không hợp lệ: " + trangThaiMoi);
        }
        boolean traVeKho = "Trong kho".equals(trangThaiMoi);
        if (!traVeKho && (maHoaDon == null || maHoaDon.trim().isEmpty())) {
            throw new SQLException("Cần mã hóa đơn khi giữ hoặc bán Serial.");
        }
        String maHD = (maHoaDon == null || maHoaDon.trim().isEmpty()) ? null : maHoaDon.trim();
        List<String> dsChuan = chuanHoaDanhSachSerial(dsSerial);

        String sqlLock =
                "SELECT TrangThai, MaHoaDonHienTai FROM dbo.SanPhamSerial WITH (UPDLOCK, HOLDLOCK)"
                        + " WHERE SoSerial = ?";
        String sqlUpdate =
                "UPDATE dbo.SanPhamSerial SET TrangThai = ?, MaHoaDonHienTai = ?"
                        + " WHERE SoSerial = ?";

        try (PreparedStatement stmtLock = con.prepareStatement(sqlLock);
                PreparedStatement stmtUpdate = con.prepareStatement(sqlUpdate)) {
            for (String soSerial : dsChuan) {
                stmtLock.setString(1, soSerial);
                String ttHienTai;
                String hdHienTai;
                try (ResultSet rs = stmtLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy Serial: " + soSerial);
                    }
                    ttHienTai = rs.getString("TrangThai");
                    hdHienTai = rs.getString("MaHoaDonHienTai");
                }

                if (traVeKho) {
                    if ("Giữ đơn nháp".equals(ttHienTai)) {
                        if (maHD != null && hdHienTai != null && !maHD.equals(hdHienTai)) {
                            throw new SQLException(
                                    "Serial đang giữ bởi đơn khác ("
                                            + hdHienTai
                                            + "): "
                                            + soSerial);
                        }
                    } else if (!"Trong kho".equals(ttHienTai)) {
                        throw new SQLException(
                                "Không thể trả về kho Serial ở trạng thái '"
                                        + ttHienTai
                                        + "' khi hủy nháp: "
                                        + soSerial);
                    }
                    stmtUpdate.setString(1, "Trong kho");
                    stmtUpdate.setNull(2, Types.VARCHAR);
                    stmtUpdate.setString(3, soSerial);
                    stmtUpdate.executeUpdate();
                } else {
                    boolean hopLe =
                            "Trong kho".equals(ttHienTai)
                                    || ("Giữ đơn nháp".equals(ttHienTai)
                                            && maHD.equals(hdHienTai));
                    if (!hopLe) {
                        throw new SQLException(
                                "Serial không khả dụng ("
                                        + ttHienTai
                                        + "): "
                                        + soSerial);
                    }
                    stmtUpdate.setString(1, trangThaiMoi);
                    stmtUpdate.setString(2, maHD);
                    stmtUpdate.setString(3, soSerial);
                    stmtUpdate.executeUpdate();
                }
            }
        }
    }

    public void capNhatKhiHoanTatDoiTra(
            Connection con, List<String> dsSerial, boolean nguyenVen) throws SQLException {
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối SQL.");
        }
        if (dsSerial == null || dsSerial.isEmpty()) {
            return;
        }
        List<String> dsChuan = chuanHoaDanhSachSerial(dsSerial);
        String sqlLock =
                "SELECT TrangThai FROM dbo.SanPhamSerial WITH (UPDLOCK, HOLDLOCK)"
                        + " WHERE SoSerial = ?";
        String sqlUpdate =
                nguyenVen
                        ? "UPDATE dbo.SanPhamSerial SET TrangThai = N'Trong kho',"
                                + " MaHoaDonHienTai = NULL WHERE SoSerial = ?"
                        : "UPDATE dbo.SanPhamSerial SET TrangThai = N'Lỗi đổi trả'"
                                + " WHERE SoSerial = ?";

        try (PreparedStatement stmtLock = con.prepareStatement(sqlLock);
                PreparedStatement stmtUpdate = con.prepareStatement(sqlUpdate)) {
            for (String soSerial : dsChuan) {
                stmtLock.setString(1, soSerial);
                try (ResultSet rs = stmtLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy Serial đổi trả: " + soSerial);
                    }
                    String ttHienTai = rs.getString("TrangThai");
                    if (!"Đã bán".equals(ttHienTai)) {
                        throw new SQLException(
                                "Serial đổi trả không ở trạng thái Đã bán ("
                                        + ttHienTai
                                        + "): "
                                        + soSerial);
                    }
                }
                stmtUpdate.setString(1, soSerial);
                stmtUpdate.executeUpdate();
            }
        }
    }
}
