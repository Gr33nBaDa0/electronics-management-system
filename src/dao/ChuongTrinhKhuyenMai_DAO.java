package dao;

import connectDB.ConnectDB;

import entity.ChuongTrinhKhuyenMai;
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
import java.util.Locale;

public class ChuongTrinhKhuyenMai_DAO {

    public String layMaTiepTheo() throws SQLException {
        return taoMaTiepTheo(ConnectDB.getConnection(), false);
    }

    private String taoMaTiepTheo(Connection con, boolean khoa) throws SQLException {
        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối SQL.");
        }
        String tienTo = "KM" + LocalDate.now().getYear();
        String sql =
                "SELECT MaKhuyenMai FROM dbo.ChuongTrinhKhuyenMai"
                        + (khoa ? " WITH (UPDLOCK,HOLDLOCK)" : "")
                        + " WHERE MaKhuyenMai LIKE ? ORDER BY MaKhuyenMai DESC";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tienTo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String ma = rs.getString("MaKhuyenMai");
                    if (ma != null && ma.matches("(?i)" + tienTo + "[0-9]{3}")) {
                        lonNhat = Math.max(lonNhat, Integer.parseInt(ma.substring(tienTo.length())));
                    }
                }
            }
        }
        if (lonNhat >= 999) {
            throw new SQLException(
                    "Đã hết dải mã khuyến mãi năm " + LocalDate.now().getYear() + ".");
        }
        return tienTo + String.format(Locale.ROOT, "%03d", lonNhat + 1);
    }

    private static ChuongTrinhKhuyenMai docChuongTrinh(ResultSet rs) throws SQLException {
        ChuongTrinhKhuyenMai khuyenMai = new ChuongTrinhKhuyenMai();
        khuyenMai.setMaKhuyenMai(rs.getString("MaKhuyenMai"));
        khuyenMai.setTenChuongTrinh(rs.getString("TenChuongTrinh"));
        khuyenMai.setGiaTriGiam(rs.getDouble("GiaTriGiam"));
        Date batDau = rs.getDate("NgayBatDau");
        Date ketThuc = rs.getDate("NgayKetThuc");
        khuyenMai.setNgayBatDau(batDau == null ? null : batDau.toLocalDate());
        khuyenMai.setNgayKetThuc(ketThuc == null ? null : ketThuc.toLocalDate());
        khuyenMai.setTrangThai(rs.getString("TrangThai"));
        khuyenMai.setMucTieu(rs.getString("MucTieu"));
        String loai = rs.getString("LoaiKhuyenMai");
        khuyenMai.setLoaiKhuyenMai(
                (loai == null || loai.trim().isEmpty())
                        ? ChuongTrinhKhuyenMai.GIAM_PHAN_TRAM
                        : loai.trim());
        khuyenMai.setDonToiThieu(rs.getDouble("DonToiThieu"));
        double giamTran = rs.getDouble("GiamToiDa");
        khuyenMai.setGiamToiDa(rs.wasNull() ? null : Double.valueOf(giamTran));
        khuyenMai.setMaSanPhamTang(rs.getString("MaSanPhamTang"));
        khuyenMai.setSoLuongTang(rs.getInt("SoLuongTang"));
        return khuyenMai;
    }

    private static List<String> docDsMaSanPham(Connection con, String maKhuyenMai)
            throws SQLException {
        List<String> dsMa = new ArrayList<>();
        String sql =
                "SELECT MaSanPham FROM dbo.KhuyenMai_SanPham WHERE MaKhuyenMai = ? ORDER BY MaSanPham";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maKhuyenMai);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String maSP = rs.getString("MaSanPham");
                    if (maSP != null && !maSP.trim().isEmpty()) {
                        String chuan = maSP.trim();
                        if (!dsMa.contains(chuan)) {
                            dsMa.add(chuan);
                        }
                    }
                }
            }
        }
        return dsMa;
    }

    private static void napTatCaSanPhamApDung(Connection con, List<ChuongTrinhKhuyenMai> dsKM)
            throws SQLException {
        if (dsKM == null || dsKM.isEmpty()) {
            return;
        }
        for (int i = 0; i < dsKM.size(); i++) {
            dsKM.get(i).setDsMaSanPham(new ArrayList<>());
        }
        String sql =
                "SELECT MaKhuyenMai, MaSanPham FROM dbo.KhuyenMai_SanPham ORDER BY MaKhuyenMai, MaSanPham";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String maKM = rs.getString("MaKhuyenMai");
                String maSP = rs.getString("MaSanPham");
                if (maKM == null || maSP == null || maSP.trim().isEmpty()) {
                    continue;
                }
                String spChuan = maSP.trim();
                for (int i = 0; i < dsKM.size(); i++) {
                    ChuongTrinhKhuyenMai km = dsKM.get(i);
                    if (maKM.equals(km.getMaKhuyenMai())) {
                        if (!km.getDsMaSanPham().contains(spChuan)) {
                            km.getDsMaSanPham().add(spChuan);
                        }
                        break;
                    }
                }
            }
        }
    }

    public List<ChuongTrinhKhuyenMai> getAllChuongTrinhKhuyenMai() throws SQLException {
        Connection con = ConnectDB.getConnection();
        return getAllChuongTrinhKhuyenMai(con);
    }

    public List<ChuongTrinhKhuyenMai> getAllChuongTrinhKhuyenMai(Connection con)
            throws SQLException {
        List<ChuongTrinhKhuyenMai> ds = new ArrayList<>();
        String sql = "SELECT * FROM dbo.ChuongTrinhKhuyenMai ORDER BY MaKhuyenMai DESC";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ds.add(docChuongTrinh(rs));
            }
        }
        napTatCaSanPhamApDung(con, ds);
        return ds;
    }

    public ChuongTrinhKhuyenMai tim(String ma) throws SQLException {
        return tim(ConnectDB.getConnection(), ma);
    }

    public static ChuongTrinhKhuyenMai tim(Connection con, String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM dbo.ChuongTrinhKhuyenMai WHERE MaKhuyenMai = ?";
        ChuongTrinhKhuyenMai khuyenMai = null;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ma.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    khuyenMai = docChuongTrinh(rs);
                }
            }
        }
        if (khuyenMai != null) {
            khuyenMai.setDsMaSanPham(docDsMaSanPham(con, khuyenMai.getMaKhuyenMai()));
        }
        return khuyenMai;
    }

    public List<ChuongTrinhKhuyenMai> getDangApDungChoSanPham(String maSP, LocalDate ngay)
            throws SQLException {
        List<ChuongTrinhKhuyenMai> ketQua = new ArrayList<>();
        if (maSP == null || maSP.trim().isEmpty() || ngay == null) {
            return ketQua;
        }
        List<ChuongTrinhKhuyenMai> tatCa = getAllChuongTrinhKhuyenMai();
        String maChuan = maSP.trim();
        for (int i = 0; i < tatCa.size(); i++) {
            ChuongTrinhKhuyenMai km = tatCa.get(i);
            if (km.isDangHieuLuc(ngay) && km.apDungChoSanPham(maChuan)) {
                ketQua.add(km);
            }
        }
        return ketQua;
    }

    public List<ChuongTrinhKhuyenMai> getDangHieuLuc(LocalDate ngay) throws SQLException {
        List<ChuongTrinhKhuyenMai> ketQua = new ArrayList<>();
        if (ngay == null) {
            return ketQua;
        }
        List<ChuongTrinhKhuyenMai> tatCa = getAllChuongTrinhKhuyenMai();
        for (int i = 0; i < tatCa.size(); i++) {
            ChuongTrinhKhuyenMai km = tatCa.get(i);
            if (km.isDangHieuLuc(ngay)) {
                ketQua.add(km);
            }
        }
        return ketQua;
    }

    public static boolean hieuLuc(ChuongTrinhKhuyenMai x, LocalDate ngay) {
        return x != null && x.isDangHieuLuc(ngay);
    }

    private void kiemTraHopLeChuongTrinh(Connection con, ChuongTrinhKhuyenMai x)
            throws SQLException {
        if (x == null) {
            throw new SQLException("Thông tin chương trình khuyến mãi rỗng.");
        }
        if (x.getTenChuongTrinh() == null || x.getTenChuongTrinh().trim().isEmpty()) {
            throw new SQLException("Vui lòng nhập tên chương trình khuyến mãi.");
        }
        if (x.getNgayBatDau() == null || x.getNgayKetThuc() == null) {
            throw new SQLException("Vui lòng nhập đầy đủ ngày bắt đầu và ngày kết thúc.");
        }
        if (x.getNgayKetThuc().isBefore(x.getNgayBatDau())) {
            throw new SQLException("Ngày kết thúc không được nhỏ hơn ngày bắt đầu.");
        }
        if (!Double.isFinite(x.getDonToiThieu()) || x.getDonToiThieu() < 0) {
            throw new SQLException("Đơn tối thiểu không được âm.");
        }
        if (x.getMucTieu() == null || x.getMucTieu().trim().isEmpty()) {
            x.setMucTieu("Giải phóng hàng tồn kho");
        }
        String loai = x.getLoaiKhuyenMai();
        if (loai == null || loai.trim().isEmpty()) {
            loai = ChuongTrinhKhuyenMai.GIAM_PHAN_TRAM;
            x.setLoaiKhuyenMai(loai);
        }
        if (ChuongTrinhKhuyenMai.GIAM_PHAN_TRAM.equals(loai)) {
            if (!Double.isFinite(x.getGiaTriGiam())
                    || x.getGiaTriGiam() <= 0
                    || x.getGiaTriGiam() > 100.0) {
                throw new SQLException("Mức giảm theo % phải lớn hơn 0 và tối đa 100%.");
            }
            if (x.getGiamToiDa() != null
                    && (!Double.isFinite(x.getGiamToiDa().doubleValue())
                            || x.getGiamToiDa().doubleValue() <= 0)) {
                throw new SQLException("Mức giảm tối đa phải lớn hơn 0 (hoặc để trống).");
            }
            x.setMaSanPhamTang(null);
            x.setSoLuongTang(0);
        } else if (ChuongTrinhKhuyenMai.GIAM_TIEN.equals(loai)) {
            if (!Double.isFinite(x.getGiaTriGiam()) || x.getGiaTriGiam() <= 0) {
                throw new SQLException("Số tiền giảm trực tiếp phải lớn hơn 0.");
            }
            if (x.getGiamToiDa() != null
                    && (!Double.isFinite(x.getGiamToiDa().doubleValue())
                            || x.getGiamToiDa().doubleValue() <= 0)) {
                throw new SQLException("Mức giảm tối đa phải lớn hơn 0 (hoặc để trống).");
            }
            x.setMaSanPhamTang(null);
            x.setSoLuongTang(0);
        } else if (ChuongTrinhKhuyenMai.MUA_TANG.equals(loai)) {
            if (x.getMaSanPhamTang() == null || x.getMaSanPhamTang().trim().isEmpty()) {
                throw new SQLException("Vui lòng chọn sản phẩm tặng kèm cho chương trình Mua tặng.");
            }
            if (x.getSoLuongTang() <= 0) {
                throw new SQLException("Số lượng sản phẩm tặng kèm phải lớn hơn 0.");
            }
            SanPham spTang = SanPham_DAO.tim(con, x.getMaSanPhamTang().trim());
            if (spTang == null) {
                throw new SQLException(
                        "Sản phẩm tặng kèm không tồn tại: " + x.getMaSanPhamTang());
            }
            x.setMaSanPhamTang(spTang.getMaSanPham());
            x.setGiaTriGiam(0.0);
            x.setGiamToiDa(null);
        } else {
            throw new SQLException("Loại khuyến mãi không hợp lệ: " + loai);
        }
    }

    private void ghiKhuyenMaiSanPham(
            Connection con, String maKhuyenMai, List<String> dsMaSanPham) throws SQLException {
        String sqlXoa = "DELETE FROM dbo.KhuyenMai_SanPham WHERE MaKhuyenMai = ?";
        try (PreparedStatement stmtXoa = con.prepareStatement(sqlXoa)) {
            stmtXoa.setString(1, maKhuyenMai);
            stmtXoa.executeUpdate();
        }
        if (dsMaSanPham == null || dsMaSanPham.isEmpty()) {
            return;
        }
        List<String> daGhi = new ArrayList<>();
        String sqlThem =
                "INSERT INTO dbo.KhuyenMai_SanPham (MaKhuyenMai, MaSanPham) VALUES (?, ?)";
        try (PreparedStatement stmtThem = con.prepareStatement(sqlThem)) {
            for (int i = 0; i < dsMaSanPham.size(); i++) {
                String maSP = dsMaSanPham.get(i);
                if (maSP == null || maSP.trim().isEmpty()) {
                    continue;
                }
                String spChuan = maSP.trim();
                if (daGhi.contains(spChuan)) {
                    continue;
                }
                SanPham tonTai = SanPham_DAO.tim(con, spChuan);
                if (tonTai == null) {
                    throw new SQLException("Sản phẩm áp dụng không tồn tại: " + spChuan);
                }
                daGhi.add(spChuan);
                stmtThem.setString(1, maKhuyenMai);
                stmtThem.setString(2, spChuan);
                stmtThem.executeUpdate();
            }
        }
    }

    private int demHoaDonSuDung(Connection con, String maKhuyenMai, boolean khoa)
            throws SQLException {
        String sql =
                "SELECT COUNT(*) FROM dbo.HoaDon"
                        + (khoa ? " WITH (UPDLOCK,HOLDLOCK)" : "")
                        + " WHERE MaKhuyenMai = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maKhuyenMai);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean themChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        return insertChuongTrinhKhuyenMai(x, tk);
    }

    public boolean insertChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            kiemTraHopLeChuongTrinh(con, x);
            String maMoi = taoMaTiepTheo(con, true);
            String sql =
                    "INSERT INTO dbo.ChuongTrinhKhuyenMai ("
                            + "MaKhuyenMai, TenChuongTrinh, GiaTriGiam, NgayBatDau, NgayKetThuc, "
                            + "TrangThai, MucTieu, LoaiKhuyenMai, DonToiThieu, GiamToiDa, "
                            + "MaSanPhamTang, SoLuongTang"
                            + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, maMoi);
                stmt.setString(2, x.getTenChuongTrinh().trim());
                stmt.setDouble(3, x.getGiaTriGiam());
                stmt.setDate(4, Date.valueOf(x.getNgayBatDau()));
                stmt.setDate(5, Date.valueOf(x.getNgayKetThuc()));
                stmt.setString(6, x.getTrangThai());
                stmt.setString(7, x.getMucTieu());
                stmt.setString(8, x.getLoaiKhuyenMai());
                stmt.setDouble(9, x.getDonToiThieu());
                if (x.getGiamToiDa() == null) {
                    stmt.setNull(10, Types.FLOAT);
                } else {
                    stmt.setDouble(10, x.getGiamToiDa().doubleValue());
                }
                if (x.getMaSanPhamTang() == null) {
                    stmt.setNull(11, Types.VARCHAR);
                } else {
                    stmt.setString(11, x.getMaSanPhamTang());
                }
                stmt.setInt(12, x.getSoLuongTang());
                stmt.executeUpdate();
            }
            ghiKhuyenMaiSanPham(con, maMoi, x.getDsMaSanPham());
            con.commit();
            x.setMaKhuyenMai(maMoi);
        } catch (SQLException | RuntimeException e) {
            ConnectDB.rollbackAnToan(con, e);
            throw e;
        } finally {
            ConnectDB.khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }

    private static boolean cungTapMa(List<String> dsA, List<String> dsB) {
        List<String> docNhatA = new ArrayList<>();
        if (dsA != null) {
            for (int i = 0; i < dsA.size(); i++) {
                String ma = dsA.get(i);
                if (ma != null && !docNhatA.contains(ma)) docNhatA.add(ma);
            }
        }
        List<String> docNhatB = new ArrayList<>();
        if (dsB != null) {
            for (int i = 0; i < dsB.size(); i++) {
                String ma = dsB.get(i);
                if (ma != null && !docNhatB.contains(ma)) docNhatB.add(ma);
            }
        }
        if (docNhatA.size() != docNhatB.size()) return false;
        for (int i = 0; i < docNhatA.size(); i++) {
            if (!docNhatB.contains(docNhatA.get(i))) return false;
        }
        return true;
    }

    public boolean suaChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        return updateChuongTrinhKhuyenMai(x, tk);
    }

    public boolean updateChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            kiemTraHopLeChuongTrinh(con, x);
            ChuongTrinhKhuyenMai cu = tim(con, x.getMaKhuyenMai());
            if (cu == null) {
                throw new SQLException("Không tìm thấy chương trình khuyến mãi để sửa.");
            }
            boolean doiQuyTacCotLoi =
                    !soSanhBangChuoi(cu.getLoaiKhuyenMai(), x.getLoaiKhuyenMai())
                            || Double.compare(cu.getGiaTriGiam(), x.getGiaTriGiam()) != 0
                            || Double.compare(cu.getDonToiThieu(), x.getDonToiThieu()) != 0
                            || !java.util.Objects.equals(cu.getGiamToiDa(), x.getGiamToiDa())
                            || !soSanhBangChuoi(cu.getMaSanPhamTang(), x.getMaSanPhamTang())
                            || cu.getSoLuongTang() != x.getSoLuongTang()
                            || !cungTapMa(cu.getDsMaSanPham(), x.getDsMaSanPham());
            if (doiQuyTacCotLoi && demHoaDonSuDung(con, x.getMaKhuyenMai(), true) > 0) {
                throw new SQLException(
                        "Khuyến mãi đã áp dụng trong hóa đơn. Hãy tạo chương trình mới nếu muốn đổi loại, mức ưu đãi hoặc danh sách hàng áp dụng.");
            }
            String sql =
                    "UPDATE dbo.ChuongTrinhKhuyenMai SET "
                            + "TenChuongTrinh=?, GiaTriGiam=?, NgayBatDau=?, NgayKetThuc=?, "
                            + "TrangThai=?, MucTieu=?, LoaiKhuyenMai=?, DonToiThieu=?, GiamToiDa=?, "
                            + "MaSanPhamTang=?, SoLuongTang=? "
                            + "WHERE MaKhuyenMai=?";
            int ketQua;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, x.getTenChuongTrinh().trim());
                stmt.setDouble(2, x.getGiaTriGiam());
                stmt.setDate(3, Date.valueOf(x.getNgayBatDau()));
                stmt.setDate(4, Date.valueOf(x.getNgayKetThuc()));
                stmt.setString(5, x.getTrangThai());
                stmt.setString(6, x.getMucTieu());
                stmt.setString(7, x.getLoaiKhuyenMai());
                stmt.setDouble(8, x.getDonToiThieu());
                if (x.getGiamToiDa() == null) {
                    stmt.setNull(9, Types.FLOAT);
                } else {
                    stmt.setDouble(9, x.getGiamToiDa().doubleValue());
                }
                if (x.getMaSanPhamTang() == null) {
                    stmt.setNull(10, Types.VARCHAR);
                } else {
                    stmt.setString(10, x.getMaSanPhamTang());
                }
                stmt.setInt(11, x.getSoLuongTang());
                stmt.setString(12, x.getMaKhuyenMai());
                ketQua = stmt.executeUpdate();
            }
            if (ketQua != 1) {
                throw new SQLException("Không tìm thấy dữ liệu để sửa.");
            }
            ghiKhuyenMaiSanPham(con, x.getMaKhuyenMai(), x.getDsMaSanPham());
            con.commit();
        } catch (SQLException | RuntimeException e) {
            ConnectDB.rollbackAnToan(con, e);
            throw e;
        } finally {
            ConnectDB.khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }

    public boolean suaChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        return updateChuongTrinhKhuyenMai(x, tk);
    }

    public boolean updateChuongTrinhKhuyenMai(ChuongTrinhKhuyenMai x, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            kiemTraHopLeChuongTrinh(con, x);
            ChuongTrinhKhuyenMai cu = tim(con, x.getMaKhuyenMai());
            if (cu == null) {
                throw new SQLException("Không tìm thấy chương trình khuyến mãi để sửa.");
            }
            boolean doiQuyTacCotLoi =
                    !soSanhBangChuoi(cu.getLoaiKhuyenMai(), x.getLoaiKhuyenMai())
                            || Double.compare(cu.getGiaTriGiam(), x.getGiaTriGiam()) != 0
                            || !soSanhBangChuoi(cu.getMaSanPhamTang(), x.getMaSanPhamTang())
                            || cu.getSoLuongTang() != x.getSoLuongTang();
            if (doiQuyTacCotLoi && demHoaDonSuDung(con, x.getMaKhuyenMai(), true) > 0) {
                throw new SQLException(
                        "Khuyến mãi đã áp dụng trong hóa đơn. Hãy tạo chương trình mới nếu muốn đổi loại hoặc mức ưu đãi.");
            }
            String sql =
                    "UPDATE dbo.ChuongTrinhKhuyenMai SET "
                            + "TenChuongTrinh=?, GiaTriGiam=?, NgayBatDau=?, NgayKetThuc=?, "
                            + "TrangThai=?, MucTieu=?, LoaiKhuyenMai=?, DonToiThieu=?, GiamToiDa=?, "
                            + "MaSanPhamTang=?, SoLuongTang=? "
                            + "WHERE MaKhuyenMai=?";
            int ketQua;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, x.getTenChuongTrinh().trim());
                stmt.setDouble(2, x.getGiaTriGiam());
                stmt.setDate(3, Date.valueOf(x.getNgayBatDau()));
                stmt.setDate(4, Date.valueOf(x.getNgayKetThuc()));
                stmt.setString(5, x.getTrangThai());
                stmt.setString(6, x.getMucTieu());
                stmt.setString(7, x.getLoaiKhuyenMai());
                stmt.setDouble(8, x.getDonToiThieu());
                if (x.getGiamToiDa() == null) {
                    stmt.setNull(9, Types.FLOAT);
                } else {
                    stmt.setDouble(9, x.getGiamToiDa().doubleValue());
                }
                if (x.getMaSanPhamTang() == null) {
                    stmt.setNull(10, Types.VARCHAR);
                } else {
                    stmt.setString(10, x.getMaSanPhamTang());
                }
                stmt.setInt(11, x.getSoLuongTang());
                stmt.setString(12, x.getMaKhuyenMai());
                ketQua = stmt.executeUpdate();
            }
            if (ketQua != 1) {
                throw new SQLException("Không tìm thấy dữ liệu để sửa.");
            }
            ghiKhuyenMaiSanPham(con, x.getMaKhuyenMai(), x.getDsMaSanPham());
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

    public boolean deleteChuongTrinhKhuyenMai(String ma, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            int soHoaDon = demHoaDonSuDung(con, ma, true);
            if (soHoaDon > 0) {
                throw new SQLException(
                        "Chương trình đã áp dụng cho "
                                + soHoaDon
                                + " hóa đơn, không thể xóa. Vui lòng chuyển sang Tạm ngưng hoặc Hết hạn.");
            }
            String sqlXoaSP = "DELETE FROM dbo.KhuyenMai_SanPham WHERE MaKhuyenMai = ?";
            try (PreparedStatement stmtSP = con.prepareStatement(sqlXoaSP)) {
                stmtSP.setString(1, ma);
                stmtSP.executeUpdate();
            }
            String sql = "DELETE FROM dbo.ChuongTrinhKhuyenMai WHERE MaKhuyenMai = ?";
            int ketQua;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, ma);
                ketQua = stmt.executeUpdate();
            }
            if (ketQua != 1) {
                throw new SQLException("Không tìm thấy chương trình khuyến mãi cần xóa.");
            }
            con.commit();
        } catch (SQLException | RuntimeException e) {
            ConnectDB.rollbackAnToan(con, e);
            throw e;
        } finally {
            ConnectDB.khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
        return true;
    }

    private static boolean soSanhBangChuoi(String a, String b) {
        String sa = a == null ? "" : a.trim();
        String sb = b == null ? "" : b.trim();
        return sa.equals(sb);
    }
}
