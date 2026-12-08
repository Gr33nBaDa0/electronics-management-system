package dao;

import connectDB.ConnectDB;

import entity.SanPham;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SanPham_DAO {

    private static final String SQL_CHON_SAN_PHAM_HIEU_DUNG =
            "SELECT s.*, "
                    + "CASE WHEN s.QuanLySerial = 1 THEN COALESCE("
                    + "(SELECT MIN(CAST(sr.NgayNhap AS DATE)) "
                    + "FROM dbo.SanPhamSerial sr "
                    + "WHERE sr.MaSanPham = s.MaSanPham AND sr.TrangThai = N'Trong kho'), "
                    + "s.NgayNhapGanNhat) "
                    + "ELSE s.NgayNhapGanNhat END AS NgayTonHieuDung "
                    + "FROM dbo.SanPham s";

    private static String chuanHoaMaVach(String maVach, String maSanPham) {
        if (maVach != null && !maVach.trim().isEmpty()) {
            return maVach.trim();
        }
        String so = maSanPham == null ? "" : maSanPham.replaceAll("[^0-9]", "");
        return "89385059" + so;
    }

    static SanPham docSanPham(ResultSet rs) throws SQLException {
        SanPham sanPham = new SanPham();
        sanPham.setMaSanPham(rs.getString("MaSanPham"));
        sanPham.setTenSanPham(rs.getString("TenSanPham"));
        sanPham.setLoaiHang(rs.getString("LoaiHang"));
        sanPham.setThuongHieu(rs.getString("ThuongHieu"));
        sanPham.setDonGiaBan(rs.getDouble("DonGiaBan"));
        sanPham.setGiaNhap(rs.getDouble("GiaNhap"));
        sanPham.setThongSoKiThuat(rs.getString("ThongSoKiThuat"));
        sanPham.setXuatXu(rs.getString("XuatXu"));
        sanPham.setTrangThai(rs.getString("TrangThai"));
        sanPham.setThoiHanBaoHanh(rs.getInt("ThoiHanBaoHanh"));
        sanPham.setSoLuongTon(rs.getInt("SoLuongTon"));
        sanPham.setHinhAnh(rs.getString("HinhAnh"));
        sanPham.setMaVach(rs.getString("MaVach"));
        sanPham.setQuanLySerial(rs.getBoolean("QuanLySerial"));
        Date ngayNhap = rs.getDate("NgayNhapGanNhat");
        sanPham.setNgayNhapGanNhat(ngayNhap == null ? null : ngayNhap.toLocalDate());
        return sanPham;
    }

    private static SanPham docSanPhamHieuDung(ResultSet rs) throws SQLException {
        SanPham sanPham = docSanPham(rs);
        Date ngayTon = rs.getDate("NgayTonHieuDung");
        sanPham.setNgayNhapGanNhat(ngayTon == null ? null : ngayTon.toLocalDate());
        return sanPham;
    }

    /** Mã hiển thị trên form; không giữ chỗ trước khi người dùng Lưu. */
    public String layMaTiepTheo() throws SQLException {
        Connection con = ConnectDB.getConnection();
        return taoMaTiepTheo(con, false);
    }

    /** Khi thêm, gọi trong transaction và khóa phạm vi mã trên SQL Server. */
    private String taoMaTiepTheo(Connection con, boolean khoa) throws SQLException {
        if (con == null || con.isClosed()) throw new SQLException("Chưa kết nối SQL.");
        String sql =
                "SELECT MaSanPham FROM dbo.SanPham"
                        + (khoa ? " WITH (UPDLOCK,HOLDLOCK)" : "")
                        + " WHERE MaSanPham LIKE 'SP%' ORDER BY MaSanPham DESC";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String ma = rs.getString("MaSanPham");
                if (ma != null && ma.matches("(?i)SP[0-9]{4}"))
                    lonNhat = Math.max(lonNhat, Integer.parseInt(ma.substring(2)));
            }
        }
        if (lonNhat >= 9999) throw new SQLException("Đã hết dải mã sản phẩm (tối đa SP9999).");
        return String.format(java.util.Locale.ROOT, "SP%04d", lonNhat + 1);
    }

    public List<SanPham> getAllSanPham() throws SQLException {
        List<SanPham> ds = new ArrayList<>();
        String sql = SQL_CHON_SAN_PHAM_HIEU_DUNG + " ORDER BY s.MaSanPham";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ds.add(docSanPhamHieuDung(rs));
            }
        }
        return ds;
    }

    public static SanPham tim(Connection con, String ma) throws SQLException {
        String sql = "SELECT * FROM dbo.SanPham WHERE MaSanPham=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ma);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docSanPham(rs);
                } else {
                    return null;
                }
            }
        }
    }

    public SanPham timTheoMaHoacMaVach(String maHoacBarcode) throws SQLException {
        return timTheoMaHoacMaVach(ConnectDB.getConnection(), maHoacBarcode);
    }

    public SanPham timTheoMaHoacMaVach(Connection con, String maHoacBarcode) throws SQLException {
        if (maHoacBarcode == null || maHoacBarcode.trim().isEmpty()) {
            return null;
        }
        String khoaTim = maHoacBarcode.trim();
        String sql = SQL_CHON_SAN_PHAM_HIEU_DUNG + " WHERE s.MaSanPham = ? OR s.MaVach = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, khoaTim);
            stmt.setString(2, khoaTim);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docSanPhamHieuDung(rs);
                }
                return null;
            }
        }
    }

    public boolean insertSanPham(SanPham x, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            String maMoi = taoMaTiepTheo(con, true);
            if (!Double.isFinite(x.getDonGiaBan()) || x.getDonGiaBan() < 0
                    || !Double.isFinite(x.getGiaNhap()) || x.getGiaNhap() < 0
                    || x.getThoiHanBaoHanh() < 0) {
                throw new SQLException("Giá / bảo hành không được âm.");
            }
            String maVach = chuanHoaMaVach(x.getMaVach(), maMoi);
            String sql =
                    "INSERT INTO dbo.SanPham"
                        + " (MaSanPham,TenSanPham,LoaiHang,ThuongHieu,DonGiaBan,GiaNhap,ThongSoKiThuat,XuatXu,TrangThai,ThoiHanBaoHanh,SoLuongTon,HinhAnh,MaVach,QuanLySerial,NgayNhapGanNhat)"
                        + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, maMoi);
                stmt.setString(2, x.getTenSanPham());
                stmt.setString(3, x.getLoaiHang());
                stmt.setString(4, x.getThuongHieu());
                stmt.setDouble(5, x.getDonGiaBan());
                stmt.setDouble(6, x.getGiaNhap());
                stmt.setString(7, x.getThongSoKiThuat());
                stmt.setString(8, x.getXuatXu());
                stmt.setString(9, x.getTrangThai());
                stmt.setInt(10, x.getThoiHanBaoHanh());
                stmt.setInt(11, 0);
                stmt.setString(12, x.getHinhAnh());
                stmt.setString(13, maVach);
                stmt.setBoolean(14, x.isQuanLySerial());
                if (x.getNgayNhapGanNhat() == null) {
                    stmt.setNull(15, Types.DATE);
                } else {
                    stmt.setDate(15, Date.valueOf(x.getNgayNhapGanNhat()));
                }
                stmt.executeUpdate();
            }
            con.commit();
            x.setMaSanPham(maMoi);
            x.setMaVach(maVach);
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
        return true;
    }

    public boolean deleteSanPham(String ma, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            String sql =
                    "SELECT SoLuongTon FROM dbo.SanPham WITH (UPDLOCK,HOLDLOCK) WHERE MaSanPham=?";
            int ketQua3 = 0;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, ma);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ketQua3 = rs.getInt(1);
                    }
                }
            }
            if (ketQua3 != 0) {
                throw new SQLException("Chỉ xóa sản phẩm tồn 0, chưa có lịch sử.");
            }
            String sql2 = "DELETE FROM dbo.SanPham WHERE MaSanPham=?";
            int ketQua7;
            try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                stmt3.setString(1, ma);
                ketQua7 = stmt3.executeUpdate();
            }
            if (ketQua7 != 1) {
                throw new SQLException(
                        "Không tìm thấy dữ liệu. Chứng từ liên quan được giữ bởi khóa ngoại.");
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
        return true;
    }

    public static void doiTon(Connection con, String ma, int thayDoi) throws SQLException {
        String sql =
                "UPDATE dbo.SanPham SET SoLuongTon=SoLuongTon+? WHERE MaSanPham=? AND"
                        + " SoLuongTon+?>=0";
        int ketQua3;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, thayDoi);
            stmt.setString(2, ma);
            stmt.setInt(3, thayDoi);
            ketQua3 = stmt.executeUpdate();
        }
        if (ketQua3 != 1) {
            throw new SQLException("Không đủ tồn kho hoặc sản phẩm không tồn tại: " + ma);
        }
    }

    public boolean updateSanPham(SanPham x, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            if (!Double.isFinite(x.getDonGiaBan()) || x.getDonGiaBan() < 0
                    || !Double.isFinite(x.getGiaNhap()) || x.getGiaNhap() < 0
                    || x.getThoiHanBaoHanh() < 0) {
                throw new SQLException("Giá / bảo hành không được âm.");
            }
            String sqlKhoa =
                    "SELECT MaVach, QuanLySerial, SoLuongTon, NgayNhapGanNhat "
                            + "FROM dbo.SanPham WITH (UPDLOCK, HOLDLOCK) WHERE MaSanPham = ?";
            boolean tonTai = false;
            String maVachCu = null;
            boolean quanLySerialCu = false;
            int soLuongTonCu = 0;
            LocalDate ngayNhapRawCu = null;
            try (PreparedStatement stmtKhoa = con.prepareStatement(sqlKhoa)) {
                stmtKhoa.setString(1, x.getMaSanPham());
                try (ResultSet rs = stmtKhoa.executeQuery()) {
                    if (rs.next()) {
                        tonTai = true;
                        maVachCu = rs.getString("MaVach");
                        quanLySerialCu = rs.getBoolean("QuanLySerial");
                        soLuongTonCu = rs.getInt("SoLuongTon");
                        Date d = rs.getDate("NgayNhapGanNhat");
                        ngayNhapRawCu = d == null ? null : d.toLocalDate();
                    }
                }
            }
            if (!tonTai) {
                throw new SQLException("Không tìm thấy dữ liệu để sửa.");
            }

            int soSerialDaCo = 0;
            LocalDate ngaySerialTrongKhoCuNhat = null;
            String sqlSerial =
                    "SELECT COUNT(*), "
                            + "MIN(CASE WHEN TrangThai = N'Trong kho' "
                            + "THEN CAST(NgayNhap AS DATE) ELSE NULL END) "
                            + "FROM dbo.SanPhamSerial WHERE MaSanPham = ?";
            try (PreparedStatement stmtSr = con.prepareStatement(sqlSerial)) {
                stmtSr.setString(1, x.getMaSanPham());
                try (ResultSet rsSr = stmtSr.executeQuery()) {
                    if (rsSr.next()) {
                        soSerialDaCo = rsSr.getInt(1);
                        Date dSr = rsSr.getDate(2);
                        ngaySerialTrongKhoCuNhat = dSr == null ? null : dSr.toLocalDate();
                    }
                }
            }

            if (quanLySerialCu != x.isQuanLySerial()
                    && (soLuongTonCu != 0 || soSerialDaCo > 0)) {
                throw new SQLException(
                        "Không thể đổi chế độ Quản lý Serial khi sản phẩm đang còn tồn kho hoặc đã"
                                + " phát sinh mã Serial.");
            }

            String maVach =
                    (x.getMaVach() != null && !x.getMaVach().trim().isEmpty())
                            ? x.getMaVach().trim()
                            : chuanHoaMaVach(maVachCu, x.getMaSanPham());
            LocalDate ngayNhap;
            if (x.getNgayNhapGanNhat() == null) {
                ngayNhap = ngayNhapRawCu;
            } else if (quanLySerialCu
                    && ngayNhapRawCu != null
                    && ngaySerialTrongKhoCuNhat != null
                    && x.getNgayNhapGanNhat().equals(ngaySerialTrongKhoCuNhat)) {
                ngayNhap = ngayNhapRawCu;
            } else {
                ngayNhap = x.getNgayNhapGanNhat();
            }
            String sql2 =
                    "UPDATE dbo.SanPham SET"
                        + " TenSanPham=?,LoaiHang=?,ThuongHieu=?,DonGiaBan=?,GiaNhap=?,ThongSoKiThuat=?,XuatXu=?,TrangThai=?,ThoiHanBaoHanh=?,HinhAnh=?,MaVach=?,QuanLySerial=?,NgayNhapGanNhat=?"
                        + " WHERE MaSanPham=?";
            int ketQua6;
            try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                stmt3.setString(1, x.getTenSanPham());
                stmt3.setString(2, x.getLoaiHang());
                stmt3.setString(3, x.getThuongHieu());
                stmt3.setDouble(4, x.getDonGiaBan());
                stmt3.setDouble(5, x.getGiaNhap());
                stmt3.setString(6, x.getThongSoKiThuat());
                stmt3.setString(7, x.getXuatXu());
                stmt3.setString(8, x.getTrangThai());
                stmt3.setInt(9, x.getThoiHanBaoHanh());
                stmt3.setString(10, x.getHinhAnh());
                stmt3.setString(11, maVach);
                stmt3.setBoolean(12, x.isQuanLySerial());
                if (ngayNhap == null) {
                    stmt3.setNull(13, Types.DATE);
                } else {
                    stmt3.setDate(13, Date.valueOf(ngayNhap));
                }
                stmt3.setString(14, x.getMaSanPham());
                ketQua6 = stmt3.executeUpdate();
            }
            if (ketQua6 != 1) {
                throw new SQLException("Không tìm thấy dữ liệu để sửa.");
            }
            con.commit();
            x.setMaVach(maVach);
            x.setNgayNhapGanNhat(ngayNhap);
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
        return true;
    }
}
