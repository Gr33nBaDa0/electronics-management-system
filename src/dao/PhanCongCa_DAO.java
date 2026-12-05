package dao;

import connectDB.ConnectDB;

import entity.CaLamViec;
import entity.NhanVien;
import entity.PhanCongCa;
import entity.TaiKhoan;

import until.InHoaDon;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PhanCongCa_DAO {

    private PhanCongCa docPhanCongCa(ResultSet r) throws SQLException {
        PhanCongCa x = new PhanCongCa(r.getString("MaPhanCong"));
        NhanVien nv = new NhanVien(r.getString("MaNhanVien"));
        nv.setHoTen(r.getString("HoTen"));
        x.setNhanVien(nv);
        Date ngay = r.getDate("Ngay");
        x.setNgay(ngay == null ? null : ngay.toLocalDate());
        x.setGhiChu(r.getString("GhiChu"));
        CaLamViec ca = new CaLamViec(r.getString("MaCa"));
        ca.setTenCa(r.getString("TenCa"));
        Time gioBD = r.getTime("GioBatDau");
        Time gioKT = r.getTime("GioKetThuc");
        if (gioBD != null) ca.setGioBatDau(gioBD.toLocalTime());
        if (gioKT != null) ca.setGioKetThuc(gioKT.toLocalTime());
        x.setCaLamViec(ca);
        x.setTienQuyDauCa(r.getDouble("TienQuyDauCa"));
        x.setTienMatThucDem(r.getDouble("TienMatThucDem"));
        x.setTrangThai(r.getString("TrangThai"));
        Timestamp gioMo = r.getTimestamp("GioMoCa");
        x.setGioMoCa(gioMo == null ? null : gioMo.toLocalDateTime());
        Timestamp gioDong = r.getTimestamp("GioDongCa");
        x.setGioDongCa(gioDong == null ? null : gioDong.toLocalDateTime());
        x.setMaQuay(r.getString("MaQuay"));
        x.setMenhGiaDauCa(r.getString("MenhGiaDauCa"));
        x.setMenhGiaCuoiCa(r.getString("MenhGiaCuoiCa"));
        return x;
    }

    public List<PhanCongCa> getAllPhanCongCa(TaiKhoan tk) throws SQLException {
        List<PhanCongCa> ds = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        String sql =
                "SELECT p.*, c.TenCa, c.GioBatDau, c.GioKetThuc, n.HoTen "
                        + "FROM dbo.PhanCongCa p "
                        + "JOIN dbo.CaLamViec c ON c.MaCa = p.MaCa "
                        + "JOIN dbo.NhanVien n ON n.MaNhanVien = p.MaNhanVien "
                        + "WHERE (? = 'ADMIN' OR p.MaNhanVien = ?) "
                        + "ORDER BY p.Ngay DESC, p.MaCa, p.MaNhanVien";
        try (PreparedStatement s = con.prepareStatement(sql)) {
            s.setString(1, tk.getQuyen());
            s.setString(2, tk.getNhanVien().getMaNhanVien());
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ds.add(docPhanCongCa(r));
                }
            }
        }
        return ds;
    }

    /** PC + ngày phân công yyyyMMdd + thứ tự 4 số trong ngày. Giữ nguyên mã cũ. */
    private String taoMaPhanCong(Connection con, LocalDate ngay) throws SQLException {
        String dau = "PC" + ngay.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        String sql =
                "SELECT MaPhanCong FROM dbo.PhanCongCa WITH (UPDLOCK,HOLDLOCK)"
                        + " WHERE MaPhanCong LIKE ? ORDER BY MaPhanCong DESC";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, dau + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("MaPhanCong");
                    if (ma != null && ma.matches("(?i)" + dau + "[0-9]{4}"))
                        lonNhat = Math.max(lonNhat, Integer.parseInt(ma.substring(dau.length())));
                }
            }
        }
        if (lonNhat >= 9999) throw new SQLException("Ngày này đã hết dải mã phân công 0001–9999.");
        return dau + String.format(java.util.Locale.ROOT, "%04d", lonNhat + 1);
    }

    public void phanCong(String nv, String ca, LocalDate ngay, String ghiChu, TaiKhoan tk)
            throws SQLException {
        phanCong(nv, ca, ngay, "QUAY_01", ghiChu, tk);
    }

    public void phanCong(
            String nv, String ca, LocalDate ngay, String maQuay, String ghiChu, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            if (ngay.isBefore(LocalDate.now())) {
                throw new SQLException("Không phân công ngày quá khứ.");
            }
            String maPhanCong = taoMaPhanCong(con, ngay);
            String sql2 =
                    "SELECT MaNhanVien FROM dbo.NhanVien WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaNhanVien=?";
            String ketQua3 = null;
            try (PreparedStatement stmt = con.prepareStatement(sql2)) {
                stmt.setString(1, nv);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ketQua3 = rs.getString(1);
                    }
                }
            }
            if (ketQua3 == null) {
                throw new SQLException("Nhân viên không tồn tại.");
            }
            String sql =
                    "SELECT COUNT(*) FROM dbo.PhanCongCa p JOIN dbo.CaLamViec a ON a.MaCa=p.MaCa"
                        + " JOIN dbo.CaLamViec b ON b.MaCa=? WHERE p.MaNhanVien=? AND p.Ngay=? AND"
                        + " a.GioBatDau<b.GioKetThuc AND a.GioKetThuc>b.GioBatDau";
            int ketQua7 = 0;
            try (PreparedStatement stmt3 = con.prepareStatement(sql)) {
                stmt3.setString(1, ca);
                stmt3.setString(2, nv);
                stmt3.setDate(3, Date.valueOf(ngay));
                try (ResultSet rs2 = stmt3.executeQuery()) {
                    if (rs2.next()) {
                        ketQua7 = rs2.getInt(1);
                    }
                }
            }
            if (ketQua7 != 0) {
                throw new SQLException("Ca đã trùng hoặc chồng giờ với phân công hiện có.");
            }
            String quayChuan =
                    (maQuay == null || maQuay.trim().isEmpty()) ? null : maQuay.trim();
            String sql4 =
                    "INSERT INTO dbo.PhanCongCa(MaPhanCong,MaNhanVien,Ngay,MaCa,MaQuay,GhiChu)"
                            + " VALUES(?,?,?,?,?,?)";
            try (PreparedStatement stmt4 = con.prepareStatement(sql4)) {
                stmt4.setString(1, maPhanCong);
                stmt4.setString(2, nv);
                stmt4.setDate(3, Date.valueOf(ngay));
                stmt4.setString(4, ca);
                if (quayChuan == null) {
                    stmt4.setNull(5, Types.VARCHAR);
                } else {
                    stmt4.setString(5, quayChuan);
                }
                stmt4.setString(6, ghiChu);
                stmt4.executeUpdate();
            }
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            tk.getTenDangNhap(),
                            maPhanCong,
                            "Phân công ca",
                            "Phân công "
                                    + nv
                                    + " ca "
                                    + ca
                                    + " ngày "
                                    + ngay
                                    + " tại "
                                    + (quayChuan == null ? "Không giữ két" : quayChuan));
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public PhanCongCa timCaDangMoCuaNhanVien(String maNV) throws SQLException {
        if (maNV == null || maNV.trim().isEmpty()) {
            return null;
        }
        String sql =
                "SELECT TOP 1 p.*, c.TenCa, c.GioBatDau, c.GioKetThuc, n.HoTen "
                        + "FROM dbo.PhanCongCa p "
                        + "JOIN dbo.CaLamViec c ON c.MaCa = p.MaCa "
                        + "JOIN dbo.NhanVien n ON n.MaNhanVien = p.MaNhanVien "
                        + "WHERE p.MaNhanVien = ? AND p.TrangThai = N'Đang mở' "
                        + "ORDER BY p.Ngay ASC, c.GioBatDau ASC, p.MaPhanCong ASC";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maNV.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docPhanCongCa(rs);
                }
            }
        }
        return null;
    }

    public PhanCongCa timCaHomNayDeDangNhap(String maNV, LocalDate homNay) throws SQLException {
        if (maNV == null || maNV.trim().isEmpty() || homNay == null) {
            return null;
        }
        String sql =
                "SELECT TOP 1 p.*, c.TenCa, c.GioBatDau, c.GioKetThuc, n.HoTen "
                        + "FROM dbo.PhanCongCa p "
                        + "JOIN dbo.CaLamViec c ON c.MaCa = p.MaCa "
                        + "JOIN dbo.NhanVien n ON n.MaNhanVien = p.MaNhanVien "
                        + "WHERE p.MaNhanVien = ? AND p.Ngay = ? "
                        + "AND p.TrangThai IN (N'Đang mở', N'Chưa mở') "
                        + "ORDER BY CASE WHEN p.TrangThai = N'Đang mở' THEN 0 ELSE 1 END ASC, "
                        + "c.GioBatDau ASC, p.MaPhanCong ASC";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maNV.trim());
            stmt.setDate(2, Date.valueOf(homNay));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docPhanCongCa(rs);
                }
            }
        }
        return null;
    }

    public PhanCongCa kiemTraXungDotQuay(String maQuay, String maNVHienTai) throws SQLException {
        if (maQuay == null || maQuay.isBlank()) {
            return null;
        }
        String sql =
                "SELECT TOP 1 p.*, c.TenCa, c.GioBatDau, c.GioKetThuc, n.HoTen "
                        + "FROM dbo.PhanCongCa p "
                        + "JOIN dbo.CaLamViec c ON c.MaCa = p.MaCa "
                        + "JOIN dbo.NhanVien n ON n.MaNhanVien = p.MaNhanVien "
                        + "WHERE p.TrangThai = N'Đang mở' AND p.MaQuay = ? AND p.MaNhanVien <> ? "
                        + "ORDER BY p.Ngay ASC, p.GioMoCa ASC";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maQuay.trim());
            stmt.setString(2, maNVHienTai == null ? "" : maNVHienTai.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return docPhanCongCa(rs);
                }
            }
        }
        return null;
    }

    public void moCaVoiMenhGia(String maPhanCong, int[] soTo9MenhGia, TaiKhoan tk)
            throws SQLException {
        if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
            throw new SQLException("Mã phân công ca không hợp lệ.");
        }
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String nvDangNhap = tk.getNhanVien().getMaNhanVien();
            String maPC = maPhanCong.trim();

            String sqlLayCa =
                    "SELECT MaNhanVien, MaCa, TrangThai, MaQuay "
                            + "FROM dbo.PhanCongCa WITH (UPDLOCK, HOLDLOCK) "
                            + "WHERE MaPhanCong = ?";
            String maNVCa;
            String maCa;
            String trangThai;
            String maQuay;
            try (PreparedStatement stmt = con.prepareStatement(sqlLayCa)) {
                stmt.setString(1, maPC);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy phân công ca: " + maPC);
                    }
                    maNVCa = rs.getString("MaNhanVien");
                    maCa = rs.getString("MaCa");
                    trangThai = rs.getString("TrangThai");
                    maQuay = rs.getString("MaQuay");
                }
            }

            if (!nvDangNhap.equals(maNVCa)) {
                throw new SQLException("Chỉ nhân viên được phân công mới được mở ca này.");
            }
            if (!"Chưa mở".equals(trangThai)) {
                throw new SQLException("Ca này không ở trạng thái Chưa mở.");
            }

            String sqlCaCu =
                    "SELECT TOP 1 MaPhanCong FROM dbo.PhanCongCa WITH (UPDLOCK, HOLDLOCK) "
                            + "WHERE MaNhanVien = ? AND TrangThai = N'Đang mở' AND MaPhanCong <> ?";
            try (PreparedStatement stmt = con.prepareStatement(sqlCaCu)) {
                stmt.setString(1, maNVCa);
                stmt.setString(2, maPC);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Nhân viên còn ca đang mở ("
                                        + rs.getString("MaPhanCong")
                                        + ") chưa kết ca!");
                    }
                }
            }

            boolean khongGiuKet = (maQuay == null || maQuay.isBlank());
            if (!khongGiuKet) {
                String quayTrim = maQuay.trim();
                String sqlXungDot =
                        "SELECT TOP 1 MaNhanVien FROM dbo.PhanCongCa WITH (UPDLOCK, HOLDLOCK) "
                                + "WHERE TrangThai = N'Đang mở' AND MaQuay = ? AND MaNhanVien <> ?";
                try (PreparedStatement stmt = con.prepareStatement(sqlXungDot)) {
                    stmt.setString(1, quayTrim);
                    stmt.setString(2, maNVCa);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            String nvKhac = rs.getString("MaNhanVien");
                            throw new SQLException(
                                    "Quầy "
                                            + quayTrim
                                            + " đang có ca mở của nhân viên "
                                            + nvKhac
                                            + " chưa kết ca!");
                        }
                    }
                }
            }

            int[] mangSoTo = (khongGiuKet && soTo9MenhGia == null) ? new int[9] : soTo9MenhGia;
            String chuoiMenhGia;
            try {
                chuoiMenhGia = PhanCongCa.taoChuoiMenhGia(mangSoTo);
            } catch (IllegalArgumentException ex) {
                throw new SQLException(ex.getMessage(), ex);
            }
            double quy = PhanCongCa.tinhTongTuChuoiMenhGia(chuoiMenhGia);

            String sqlMo =
                    "UPDATE dbo.PhanCongCa SET TrangThai = N'Đang mở', TienQuyDauCa = ?, "
                            + "MenhGiaDauCa = ?, GioMoCa = SYSDATETIME() "
                            + "WHERE MaPhanCong = ? AND TrangThai = N'Chưa mở'";
            try (PreparedStatement stmt = con.prepareStatement(sqlMo)) {
                stmt.setDouble(1, quy);
                stmt.setString(2, chuoiMenhGia);
                stmt.setString(3, maPC);
                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Không thể mở ca làm việc.");
                }
            }

            String chiTietLog =
                    "Mở ca "
                            + maCa
                            + " tại "
                            + (khongGiuKet ? "Không giữ két" : maQuay.trim())
                            + ", quỹ đầu ca: "
                            + InHoaDon.tien(quy)
                            + "đ";
            new NhatKyHeThong_DAO().ghiLog(con, tk.getTenDangNhap(), maPC, "Mở ca", chiTietLog);
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public void dongCaVoiMenhGia(
            String maPhanCong, int[] soTo9MenhGia, String giaiTrinh, TaiKhoan tk)
            throws SQLException {
        if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
            throw new SQLException("Mã phân công ca không hợp lệ.");
        }
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String maPC = maPhanCong.trim();

            String sqlLayCa =
                    "SELECT MaNhanVien, MaCa, MaQuay, GhiChu, TrangThai "
                            + "FROM dbo.PhanCongCa WITH (UPDLOCK, HOLDLOCK) "
                            + "WHERE MaPhanCong = ?";
            String maNVCa;
            String maCa;
            String maQuay;
            String ghiChuCu;
            String trangThai;
            try (PreparedStatement stmt = con.prepareStatement(sqlLayCa)) {
                stmt.setString(1, maPC);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy phân công ca: " + maPC);
                    }
                    maNVCa = rs.getString("MaNhanVien");
                    maCa = rs.getString("MaCa");
                    maQuay = rs.getString("MaQuay");
                    ghiChuCu = rs.getString("GhiChu");
                    trangThai = rs.getString("TrangThai");
                }
            }

            if (!"Đang mở".equals(trangThai)) {
                throw new SQLException("Chỉ được đóng ca đang ở trạng thái Đang mở.");
            }
            boolean chinhChu = tk.getNhanVien().getMaNhanVien().equals(maNVCa);
            boolean laAdmin = "ADMIN".equals(tk.getQuyen());
            if (!chinhChu && !laAdmin) {
                throw new SQLException(
                        "Chỉ nhân viên của ca hoặc Quản lý mới được thực hiện đóng ca này.");
            }

            boolean khongGiuKet = (maQuay == null || maQuay.isBlank());
            int[] mangSoTo = (khongGiuKet && soTo9MenhGia == null) ? new int[9] : soTo9MenhGia;
            String chuoiMenhGia;
            try {
                chuoiMenhGia = PhanCongCa.taoChuoiMenhGia(mangSoTo);
            } catch (IllegalArgumentException ex) {
                throw new SQLException(ex.getMessage(), ex);
            }
            double thucDem = PhanCongCa.tinhTongTuChuoiMenhGia(chuoiMenhGia);
            double tienLyThuyet = tienLyThuyet(con, maPC);

            String lyDoTrim = giaiTrinh == null ? "" : giaiTrinh.trim();
            if (InHoaDon.soSanhTien(thucDem, tienLyThuyet) != 0 && lyDoTrim.isEmpty()) {
                throw new SQLException("Có chênh lệch tiền mặt, bắt buộc nhập giải trình!");
            }

            String ghiChuMoi = ghiChuCu;
            if (!lyDoTrim.isEmpty()) {
                if (ghiChuCu == null || ghiChuCu.trim().isEmpty()) {
                    ghiChuMoi = lyDoTrim;
                } else {
                    ghiChuMoi = ghiChuCu.trim() + " | Giải trình: " + lyDoTrim;
                }
                if (ghiChuMoi.length() > 255) {
                    ghiChuMoi = ghiChuMoi.substring(0, 255);
                }
            }

            String sqlDong =
                    "UPDATE dbo.PhanCongCa SET TienMatThucDem = ?, MenhGiaCuoiCa = ?, GhiChu = ?, "
                            + "GioDongCa = SYSDATETIME(), TrangThai = N'Đã đóng' "
                            + "WHERE MaPhanCong = ? AND TrangThai = N'Đang mở'";
            try (PreparedStatement stmt = con.prepareStatement(sqlDong)) {
                stmt.setDouble(1, thucDem);
                stmt.setString(2, chuoiMenhGia);
                if (ghiChuMoi == null) {
                    stmt.setNull(3, Types.NVARCHAR);
                } else {
                    stmt.setString(3, ghiChuMoi);
                }
                stmt.setString(4, maPC);
                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Không thể cập nhật đóng ca.");
                }
            }

            String hanhDongLog = (!chinhChu && laAdmin) ? "Đóng ca cưỡng chế" : "Đóng ca";
            String chiTietLog =
                    "Đóng ca "
                            + maCa
                            + " ("
                            + maNVCa
                            + ") tại "
                            + (khongGiuKet ? "Không giữ két" : maQuay.trim())
                            + ", lý thuyết: "
                            + InHoaDon.tien(tienLyThuyet)
                            + "đ, thực đếm: "
                            + InHoaDon.tien(thucDem)
                            + "đ"
                            + (lyDoTrim.isEmpty() ? "" : ", giải trình: " + lyDoTrim);
            new NhatKyHeThong_DAO()
                    .ghiLog(con, tk.getTenDangNhap(), maPC, hanhDongLog, chiTietLog);
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public void xoa(String id, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            String sql = "DELETE FROM dbo.PhanCongCa WHERE MaPhanCong=? AND TrangThai=N'Chưa mở'";
            int ketQua3;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, id);
                ketQua3 = stmt.executeUpdate();
            }
            if (ketQua3 != 1) {
                throw new SQLException("Chỉ xóa phân công chưa mở, chưa có chứng từ.");
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public void moCa(String id, double quy, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            if (!Double.isFinite(quy) || quy < 0) {
                throw new SQLException("Quỹ đầu ca không được âm.");
            }
            String nv = tk.getNhanVien().getMaNhanVien();
            String sql =
                    "SELECT MaNhanVien FROM dbo.NhanVien WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaNhanVien=?";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, nv);
                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                }
            }
            String sql2 =
                    "SELECT COUNT(*) FROM dbo.PhanCongCa WHERE MaNhanVien=? AND TrangThai=N'Đang"
                            + " mở'";
            int ketQua7 = 0;
            try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                stmt3.setString(1, nv);
                try (ResultSet rs2 = stmt3.executeQuery()) {
                    if (rs2.next()) {
                        ketQua7 = rs2.getInt(1);
                    }
                }
            }
            if (ketQua7 != 0) {
                throw new SQLException("Bạn còn ca đang mở. Đóng ca cũ trước.");
            }
            String sql3 =
                    "UPDATE dbo.PhanCongCa SET"
                            + " TienQuyDauCa=?,GioMoCa=SYSDATETIME(),TrangThai=N'Đang mở' WHERE"
                            + " MaPhanCong=? AND MaNhanVien=? AND Ngay=CAST(GETDATE() AS DATE) AND"
                            + " TrangThai=N'Chưa mở'";
            int ketQua11;
            try (PreparedStatement stmt4 = con.prepareStatement(sql3)) {
                stmt4.setDouble(1, quy);
                stmt4.setString(2, id);
                stmt4.setString(3, nv);
                ketQua11 = stmt4.executeUpdate();
            }
            if (ketQua11 != 1) {
                throw new SQLException("Chỉ mở ca của mình, đúng ngày và chưa mở.");
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public double tienLyThuyet(String pc, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        String sql = "SELECT MaNhanVien FROM dbo.PhanCongCa WHERE MaPhanCong=?";
        String ketQua3 = null;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, pc);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ketQua3 = rs.getString(1);
                }
            }
        }
        String nv = ketQua3;
        if (!("ADMIN".equals(tk.getQuyen())) && !(tk.getNhanVien().getMaNhanVien().equals(nv))) {
            throw new SQLException("Không được xem quỹ ca khác.");
        }
        return tienLyThuyet(con, pc);
    }

    static double tienLyThuyet(Connection con, String pc) throws SQLException {
        PhanCongCa ca = new PhanCongCa(pc);
        try (PreparedStatement stmt =
                con.prepareStatement(
                        "SELECT TienQuyDauCa FROM dbo.PhanCongCa WHERE MaPhanCong=?")) {
            stmt.setString(1, pc);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) ca.setTienQuyDauCa(rs.getDouble(1));
            }
        }
        List<String> maHoaDon = new ArrayList<>();
        String query =
                "SELECT MaHoaDon FROM dbo.HoaDon WHERE MaPhanCong=?"
                        + " AND TrangThaiThanhToan=N'Đã thanh toán' AND HinhThucThanhToan=N'Tiền"
                        + " mặt'";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, pc);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) maHoaDon.add(rs.getString(1));
            }
        }
        List<Double> tienThu = new ArrayList<>();
        for (String ma : maHoaDon) {
            entity.HoaDon h = HoaDon_DAO.tim(con, ma, false);
            tienThu.add(h.getTongThanhToan(new ChiTietHoaDon_DAO().getTheoHoaDon(con, ma)));
        }
        List<String> maPhieuHoan = new ArrayList<>();
        query =
                "SELECT p.MaPhieuDoiTra FROM dbo.PhieuDoiTra p"
                    + " JOIN dbo.HoaDon h ON h.MaHoaDon=p.MaHoaDonGoc WHERE p.MaPhanCongHoanTien=?"
                    + " AND p.TrangThai=N'Hoàn tất' AND h.HinhThucThanhToan=N'Tiền mặt'";
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, pc);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) maPhieuHoan.add(rs.getString(1));
            }
        }
        List<Double> tienHoan = new ArrayList<>();
        for (String ma : maPhieuHoan) {
            tienHoan.add(new ChiTietDoiTra_DAO().getTongTienHoan(con, ma));
        }
        return ca.getTienMatLyThuyet(
                ca.getTongThuTienMat(tienThu), ca.getTongHoanTienMat(tienHoan));
    }

    public void dongCa(String id, double dem, String lyDo, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String sql =
                    "SELECT MaNhanVien FROM dbo.PhanCongCa WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaPhanCong=? AND TrangThai=N'Đang mở'";
            String ketQua3 = null;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ketQua3 = rs.getString(1);
                    }
                }
            }
            String nv = ketQua3;
            if (!(tk.getNhanVien().getMaNhanVien().equals(nv))) {
                throw new SQLException("Chỉ đóng ca đang mở của mình.");
            }
            if (!Double.isFinite(dem) || dem < 0) {
                throw new SQLException("Tiền thực đếm không được âm.");
            }
            double lt = tienLyThuyet(con, id);
            if (InHoaDon.soSanhTien(dem, lt) != 0 && (lyDo == null || lyDo.trim().isEmpty())) {
                throw new SQLException("Có chênh lệch, cần nhập giải trình.");
            }
            String sql2 =
                    "UPDATE dbo.PhanCongCa SET"
                        + " TienMatThucDem=?,GhiChu=?,GioDongCa=SYSDATETIME(),TrangThai=N'Đã đóng'"
                        + " WHERE MaPhanCong=?";
            try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                stmt3.setDouble(1, dem);
                stmt3.setString(2, lyDo);
                stmt3.setString(3, id);
                stmt3.executeUpdate();
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public String layMaCaDangMo(Connection con, TaiKhoan taiKhoan) throws SQLException {
        String sql =
                "SELECT MaPhanCong FROM dbo.PhanCongCa WITH (UPDLOCK,HOLDLOCK) WHERE MaNhanVien = ?"
                        + " AND Ngay = CAST(GETDATE() AS DATE) AND TrangThai = N'Đang mở'";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, taiKhoan.getNhanVien().getMaNhanVien());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("MaPhanCong");
                }
            }
        }
        throw new SQLException("Bạn chưa mở ca hôm nay. Vào mục Ca làm việc để mở ca.");
    }
}
