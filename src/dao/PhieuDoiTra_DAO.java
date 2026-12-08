package dao;

import connectDB.ConnectDB;

import entity.ChiTietDoiTra;
import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.NhanVien;
import entity.PhanCongCa;
import entity.PhieuDoiTra;
import entity.SanPham;
import entity.SanPhamSerial;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class PhieuDoiTra_DAO {

    private static final int HAN_DOI_TRA_MAC_DINH = 7;
    private static final String LOI_THU_HOI_QUA_TANG =
            "Đơn hàng sau khi trả không còn đủ điều kiện nhận quà khuyến mãi. Vui lòng thêm dòng thu hồi sản phẩm quà tặng kèm theo!";

    private static Connection layKetNoi() throws SQLException {
        Connection con = ConnectDB.getConnection();
        if (con == null || con.isClosed()) {
            throw new SQLException(
                    "Chưa kết nối được SQL Server. Vui lòng kiểm tra dịch vụ cơ sở dữ liệu.");
        }
        return con;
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

    private static String taoMaTiepTheo(Connection con) throws SQLException {
        String sql =
                "SELECT MaPhieuDoiTra FROM dbo.PhieuDoiTra WITH (UPDLOCK, HOLDLOCK)"
                        + " WHERE MaPhieuDoiTra LIKE 'DT%'";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String ma = rs.getString("MaPhieuDoiTra");
                if (ma != null && ma.matches("(?i)DT[0-9]{1,9}")) {
                    lonNhat = Math.max(lonNhat, Integer.parseInt(ma.substring(2)));
                }
            }
        }
        return String.format(Locale.ROOT, "DT%03d", lonNhat + 1);
    }

    private static void kiemTraSerialThuocHoaDonDaBan(
            SanPhamSerial_DAO serialDAO,
            Connection con,
            String soSerial,
            String maHoaDon,
            String maSanPham)
            throws SQLException {
        SanPhamSerial srDB = serialDAO.timTheoSerial(con, soSerial);
        if (srDB == null || !"Đã bán".equals(srDB.getTrangThai())) {
            throw new SQLException(
                    "Serial " + soSerial + " hiện không ở trạng thái Đã bán để đổi trả!");
        }
        if (srDB.getSanPham() == null
                || !maSanPham.equalsIgnoreCase(srDB.getSanPham().getMaSanPham())) {
            throw new SQLException(
                    "Serial " + soSerial + " không khớp sản phẩm " + maSanPham + "!");
        }
        if (srDB.getMaHoaDonHienTai() == null
                || !maHoaDon.equalsIgnoreCase(srDB.getMaHoaDonHienTai().trim())) {
            throw new SQLException(
                    "Serial "
                            + soSerial
                            + " không còn gắn với hóa đơn gốc "
                            + maHoaDon
                            + " (đã chuyển sang giao dịch khác)!");
        }
    }

    private static String tenDangNhapAnToan(TaiKhoan tk) {
        if (tk.getTenDangNhap() != null && !tk.getTenDangNhap().trim().isEmpty()) {
            return tk.getTenDangNhap().trim();
        }
        return tk.getNhanVien() == null ? "SYSTEM" : tk.getNhanVien().getMaNhanVien();
    }

    public List<PhieuDoiTra> getAllPhieuDoiTra() throws SQLException {
        return getDanhSach(layKetNoi(), null);
    }

    private static List<PhieuDoiTra> getDanhSach(Connection con, String maHoaDon)
            throws SQLException {
        List<PhieuDoiTra> ds = new ArrayList<>();
        String sql =
                "SELECT * FROM dbo.PhieuDoiTra"
                        + (maHoaDon == null ? "" : " WHERE MaHoaDonGoc=?")
                        + " ORDER BY NgayLap DESC,MaPhieuDoiTra DESC";
        try (PreparedStatement s = con.prepareStatement(sql)) {
            if (maHoaDon != null) s.setString(1, maHoaDon);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    PhieuDoiTra p = new PhieuDoiTra(r.getString("MaPhieuDoiTra"));
                    p.setHoaDonGoc(new HoaDon(r.getString("MaHoaDonGoc")));
                    p.setNhanVienLap(new NhanVien(r.getString("MaNhanVienLap")));
                    String q = r.getString("MaQuanLyDuyet"), ca = r.getString("MaPhanCongHoanTien");
                    p.setQuanLyDuyet(q == null ? null : new NhanVien(q));
                    p.setPhanCongHoanTien(ca == null ? null : new PhanCongCa(ca));
                    Timestamp ngayLapTs = r.getTimestamp("NgayLap");
                    p.setNgayLap(ngayLapTs == null ? null : ngayLapTs.toLocalDateTime());
                    p.setLyDo(r.getString("LyDo"));
                    p.setTrangThai(r.getString("TrangThai"));
                    Timestamp ngayDuyetTs = r.getTimestamp("NgayDuyet");
                    p.setNgayDuyet(ngayDuyetTs == null ? null : ngayDuyetTs.toLocalDateTime());
                    p.setLyDoTuChoi(r.getString("LyDoTuChoi"));
                    ds.add(p);
                }
            }
        }
        return ds;
    }

    /** Mỗi phần tử: {mã phiếu, điểm hoàn lại, điểm thu hồi}; phiếu chưa hoàn tất có điểm bằng 0. */
    public List<Object[]> getDiemTinhLai() throws SQLException {
        Connection con = layKetNoi();
        List<Object[]> ketQua = new ArrayList<>();
        List<String> hoaDonDaDoc = new ArrayList<>();
        for (PhieuDoiTra p : getDanhSach(con, null)) {
            if (!"Hoàn tất".equals(p.getTrangThai())) {
                ketQua.add(new Object[] {p.getMaPhieuDoiTra(), 0, 0});
                continue;
            }
            String hd = p.getHoaDonGoc().getMaHoaDon();
            if (hoaDonDaDoc.contains(hd)) continue;
            hoaDonDaDoc.add(hd);
            for (Object[] dong : getKetQua(con, hd, null)) {
                ketQua.add(new Object[] {dong[0], dong[3], dong[4]});
            }
        }
        return ketQua;
    }

    /** DAO lấy dữ liệu; entity chịu trách nhiệm tính toàn bộ tiền và điểm dẫn xuất. */
    static List<Object[]> getKetQua(Connection con, String hd, String maDuTinh)
            throws SQLException {
        HoaDon h = HoaDon_DAO.tim(con, hd, false);
        if (h == null) throw new SQLException("Không tìm thấy hóa đơn gốc.");
        List<ChiTietHoaDon> goc = new ChiTietHoaDon_DAO().getTheoHoaDon(con, hd);
        List<PhieuDoiTra> phieu = getDanhSach(con, hd);
        List<ChiTietDoiTra> dongTra = new ArrayList<>();
        for (PhieuDoiTra p : phieu) {
            if ("Hoàn tất".equals(p.getTrangThai()) || p.getMaPhieuDoiTra().equals(maDuTinh)) {
                dongTra.addAll(new ChiTietDoiTra_DAO().getTheoPhieu(con, p.getMaPhieuDoiTra()));
            }
        }
        PhieuDoiTra tinh = new PhieuDoiTra();
        tinh.setHoaDonGoc(h);
        try {
            return tinh.tinhKetQua(goc, phieu, dongTra, maDuTinh);
        } catch (IllegalArgumentException e) {
            throw new SQLException(
                    "Không tính được đổi trả của hóa đơn " + hd + ": " + e.getMessage(), e);
        }
    }

    private static void kiemTraLichSu(List<Object[]> truoc, List<Object[]> sau)
            throws SQLException {
        for (Object[] cu : truoc) {
            Object[] moi = null;
            for (Object[] dong : sau) {
                if (cu[0].equals(dong[0])) {
                    moi = dong;
                    break;
                }
            }
            boolean doiChiTiet = false;
            if (moi != null) {
                List<?> dsCu = (List<?>) cu[1];
                List<?> dsMoi = (List<?>) moi[1];
                if (dsCu.size() != dsMoi.size()) {
                    doiChiTiet = true;
                } else {
                    boolean[] daKhop = new boolean[dsMoi.size()];
                    for (int i = 0; i < dsCu.size(); i++) {
                        Object[] chiTietCu = (Object[]) dsCu.get(i);
                        boolean trung = false;
                        for (int j = 0; j < dsMoi.size(); j++) {
                            if (daKhop[j]) continue;
                            Object[] chiTietMoi = (Object[]) dsMoi.get(j);
                            boolean cungKhoaPhu =
                                    chiTietCu.length < 4
                                            || chiTietMoi.length < 4
                                            || (Objects.equals(chiTietCu[2], chiTietMoi[2])
                                                    && Objects.equals(
                                                            chiTietCu[3], chiTietMoi[3]));
                            if (chiTietCu[0].equals(chiTietMoi[0])
                                    && cungKhoaPhu
                                    && HoaDon.soSanhTien(
                                                    ((Number) chiTietCu[1]).doubleValue(),
                                                    ((Number) chiTietMoi[1]).doubleValue())
                                            == 0) {
                                daKhop[j] = true;
                                trung = true;
                                break;
                            }
                        }
                        if (!trung) {
                            doiChiTiet = true;
                            break;
                        }
                    }
                }
            }
            if (doiChiTiet
                    || moi == null
                    || HoaDon.soSanhTien(
                                    ((Number) cu[2]).doubleValue(),
                                    ((Number) moi[2]).doubleValue())
                            != 0
                    || !cu[3].equals(moi[3])
                    || !cu[4].equals(moi[4])) {
                throw new SQLException(
                        "Phiếu này làm thay đổi tiền hoặc điểm của phiếu đã hoàn tất "
                                + cu[0]
                                + ". Cần đối chiếu lịch sử trước khi hoàn tiền.");
            }
        }
    }

    private static String chuanHoaLoaiTinhTrang(ChiTietDoiTra d) throws SQLException {
        String loai = d.getLoaiTinhTrang();
        if (loai == null || loai.trim().isEmpty()) {
            String tt = d.getTinhTrangHang() == null ? "" : d.getTinhTrangHang().trim();
            if ("Lỗi".equals(tt) || "Lỗi đổi trả".equals(tt)) {
                loai = tt;
            } else {
                loai = "Nguyên vẹn";
            }
        } else {
            loai = loai.trim();
        }
        if (!"Nguyên vẹn".equals(loai) && !"Lỗi".equals(loai) && !"Lỗi đổi trả".equals(loai)) {
            throw new SQLException("Chọn loại tình trạng Nguyên vẹn hoặc Lỗi.");
        }
        return loai;
    }

    private static List<String> docSerialDaTraCuaHoaDon(
            Connection con, String maHoaDon, String maPhieuBoQua) throws SQLException {
        List<String> ds = new ArrayList<>();
        String sql =
                "SELECT d.DanhSachSerialTra FROM dbo.ChiTietDoiTra d "
                        + "JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra = d.MaPhieuDoiTra "
                        + "WHERE d.MaHoaDon = ? AND p.TrangThai <> N'Từ chối'"
                        + (maPhieuBoQua == null ? "" : " AND p.MaPhieuDoiTra <> ?");
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maHoaDon);
            if (maPhieuBoQua != null) {
                stmt.setString(2, maPhieuBoQua);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> tach =
                            SanPhamSerial_DAO.tachChuoiSerial(rs.getString("DanhSachSerialTra"));
                    for (int i = 0; i < tach.size(); i++) {
                        ds.add(tach.get(i));
                    }
                }
            }
        }
        return ds;
    }

    public List<String> layDanhSachSerialConDuocTra(
            String maHoaDon, String maSanPham, boolean laQuaTang, String maPhieuBoQua)
            throws SQLException {
        Connection con = layKetNoi();
        List<String> conLai = new ArrayList<>();
        if (maHoaDon == null || maSanPham == null) {
            return conLai;
        }
        List<ChiTietHoaDon> goc = new ChiTietHoaDon_DAO().getTheoHoaDon(con, maHoaDon.trim());
        ChiTietHoaDon dongMua = null;
        for (int i = 0; i < goc.size(); i++) {
            ChiTietHoaDon g = goc.get(i);
            if (maSanPham.trim().equalsIgnoreCase(g.getSanPham().getMaSanPham())
                    && laQuaTang == g.isLaQuaTang()) {
                dongMua = g;
                break;
            }
        }
        if (dongMua == null || !dongMua.getSanPham().isQuanLySerial()) {
            return conLai;
        }
        List<String> daMua = dongMua.tachDanhSachSerial();
        List<String> daTra =
                docSerialDaTraCuaHoaDon(
                        con,
                        maHoaDon.trim(),
                        (maPhieuBoQua == null || maPhieuBoQua.trim().isEmpty())
                                ? null
                                : maPhieuBoQua.trim());
        for (int i = 0; i < daMua.size(); i++) {
            String sr = daMua.get(i);
            boolean daNamTrongPhieuKhac = false;
            for (int j = 0; j < daTra.size(); j++) {
                if (sr.equalsIgnoreCase(daTra.get(j))) {
                    daNamTrongPhieuKhac = true;
                    break;
                }
            }
            if (!daNamTrongPhieuKhac) {
                conLai.add(sr);
            }
        }
        return conLai;
    }

    /**
     * Kiểm tra ràng buộc thu hồi quà tặng MUA_TANG:
     * cheDo = 0 (lúc lập/sửa phiếu: tính tất cả phiếu chưa Từ chối, gồm cả maPhieuHienTai),
     * cheDo = 1 (lúc duyệt phiếu: tính Hoàn tất + Đã duyệt + maPhieuHienTai),
     * cheDo = 2 (lúc hoàn tất phiếu: chỉ tính Hoàn tất + maPhieuHienTai).
     */
    private static void kiemTraRangBuocMuaTang(
            Connection con, HoaDon hdGoc, List<ChiTietHoaDon> dongGoc, String maPhieuHienTai, int cheDo)
            throws SQLException {
        if (hdGoc == null || hdGoc.getKhuyenMai() == null) {
            return;
        }
        ChuongTrinhKhuyenMai km = hdGoc.getKhuyenMai();
        if (!ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            return;
        }
        if (km.getDsMaSanPham() == null || km.getDsMaSanPham().isEmpty()) {
            ChuongTrinhKhuyenMai kmDayDu = ChuongTrinhKhuyenMai_DAO.tim(con, km.getMaKhuyenMai());
            if (kmDayDu != null) {
                km = kmDayDu;
                hdGoc.setKhuyenMai(kmDayDu);
            }
        }

        // Kiểm tra hóa đơn gốc có dòng quà tặng hay không
        boolean coDongQuaTrenHD = false;
        for (int i = 0; i < dongGoc.size(); i++) {
            if (dongGoc.get(i).isLaQuaTang()) {
                coDongQuaTrenHD = true;
                break;
            }
        }
        if (!coDongQuaTrenHD) {
            return;
        }

        String dieuKienTrangThai;
        if (cheDo == 2) {
            dieuKienTrangThai = "(p.TrangThai = N'Hoàn tất' OR p.MaPhieuDoiTra = ?)";
        } else if (cheDo == 1) {
            dieuKienTrangThai =
                    "(p.TrangThai IN (N'Hoàn tất', N'Đã duyệt') OR p.MaPhieuDoiTra = ?)";
        } else {
            dieuKienTrangThai = "(p.TrangThai <> N'Từ chối' OR p.MaPhieuDoiTra = ?)";
        }

        List<Object[]> tongDaTra = new ArrayList<>();
        String sql =
                "SELECT d.MaSanPham, d.LaQuaTang, COALESCE(SUM(d.SoLuongTra), 0) AS TongTra "
                        + "FROM dbo.ChiTietDoiTra d "
                        + "JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra = d.MaPhieuDoiTra "
                        + "WHERE d.MaHoaDon = ? AND "
                        + dieuKienTrangThai
                        + " GROUP BY d.MaSanPham, d.LaQuaTang";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, hdGoc.getMaHoaDon());
            stmt.setString(2, maPhieuHienTai == null ? "" : maPhieuHienTai);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tongDaTra.add(
                            new Object[] {
                                rs.getString("MaSanPham"),
                                Boolean.valueOf(rs.getBoolean("LaQuaTang")),
                                Integer.valueOf(rs.getInt("TongTra"))
                            });
                }
            }
        }

        double tongTienHangGiuLai = 0.0;
        boolean conSanPhamHopLe = false;
        for (int i = 0; i < dongGoc.size(); i++) {
            ChiTietHoaDon g = dongGoc.get(i);
            if (g.isLaQuaTang()) {
                continue;
            }
            int daTra = timSoLuongDaTra(tongDaTra, g.getSanPham().getMaSanPham(), false);
            int conGiu = Math.max(0, g.getSoLuong() - daTra);
            if (conGiu > 0) {
                double tienGiu = HoaDon.lamTronTien(g.getDonGia() * conGiu);
                tongTienHangGiuLai = HoaDon.lamTronTien(tongTienHangGiuLai + tienGiu);
                if (km.apDungChoSanPham(g.getSanPham().getMaSanPham())) {
                    conSanPhamHopLe = true;
                }
            }
        }

        boolean matDieuKienKM =
                HoaDon.soSanhTien(tongTienHangGiuLai, km.getDonToiThieu()) < 0
                        || !conSanPhamHopLe;
        if (!matDieuKienKM) {
            return;
        }

        for (int i = 0; i < dongGoc.size(); i++) {
            ChiTietHoaDon g = dongGoc.get(i);
            if (g.isLaQuaTang()) {
                int daTraQua = timSoLuongDaTra(tongDaTra, g.getSanPham().getMaSanPham(), true);
                if (daTraQua < g.getSoLuong()) {
                    throw new SQLException(LOI_THU_HOI_QUA_TANG);
                }
            }
        }
    }

    private static int timSoLuongDaTra(
            List<Object[]> tongDaTra, String maSanPham, boolean laQuaTang) {
        for (int i = 0; i < tongDaTra.size(); i++) {
            Object[] r = tongDaTra.get(i);
            if (maSanPham.equalsIgnoreCase(String.valueOf(r[0]))
                    && Boolean.valueOf(laQuaTang).equals(r[1])) {
                return ((Number) r[2]).intValue();
            }
        }
        return 0;
    }

    public String luu(String id, String hd, String lyDo, List<ChiTietDoiTra> ds, TaiKhoan tk)
            throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            if ("ADMIN".equals(tk.getQuyen())) {
                throw new SQLException("Chỉ nhân viên bán hàng mới lập hoặc sửa phiếu đổi trả.");
            }
            HoaDon h = HoaDon_DAO.tim(con, hd, true);
            if (h == null || !("Đã thanh toán".equals(h.getTrangThaiThanhToan()))) {
                throw new SQLException("Chỉ trả hàng từ hóa đơn đã thanh toán.");
            }
            int ngay = docSoThietLap("returns.days", HAN_DOI_TRA_MAC_DINH);
            if (ngay <= 0
                    || h.getNgayLap().toLocalDate().isBefore(LocalDate.now().minusDays(ngay))) {
                throw new SQLException(
                        "Hóa đơn đã quá hạn trả " + ngay + " ngày tính từ ngày lập.");
            }
            if (ds == null || ds.isEmpty() || lyDo == null || lyDo.trim().isEmpty()) {
                throw new SQLException("Cần lý do và ít nhất một dòng trả.");
            }
            boolean taoMoi = (id == null || id.trim().isEmpty());
            if (taoMoi) {
                id = taoMaTiepTheo(con);
                String sqlInsertPhieu =
                        "INSERT INTO dbo.PhieuDoiTra(MaPhieuDoiTra,MaHoaDonGoc,MaNhanVienLap,LyDo)"
                                + " VALUES(?,?,?,?)";
                try (PreparedStatement stmtInsertPhieu = con.prepareStatement(sqlInsertPhieu)) {
                    stmtInsertPhieu.setString(1, id);
                    stmtInsertPhieu.setString(2, hd);
                    stmtInsertPhieu.setString(3, tk.getNhanVien().getMaNhanVien());
                    stmtInsertPhieu.setString(4, lyDo.trim());
                    stmtInsertPhieu.executeUpdate();
                }
            } else {
                id = id.trim();
                String sqlUpdatePhieu =
                        "UPDATE dbo.PhieuDoiTra SET LyDo=? WHERE MaPhieuDoiTra=? AND MaHoaDonGoc=?"
                                + " AND MaNhanVienLap=? AND TrangThai=N'Chờ duyệt'";
                int soDongCapNhat;
                try (PreparedStatement stmtUpdatePhieu = con.prepareStatement(sqlUpdatePhieu)) {
                    stmtUpdatePhieu.setString(1, lyDo.trim());
                    stmtUpdatePhieu.setString(2, id);
                    stmtUpdatePhieu.setString(3, hd);
                    stmtUpdatePhieu.setString(4, tk.getNhanVien().getMaNhanVien());
                    soDongCapNhat = stmtUpdatePhieu.executeUpdate();
                }
                if (soDongCapNhat != 1) {
                    throw new SQLException("Chỉ sửa phiếu chờ duyệt của mình, cùng hóa đơn gốc.");
                }
                String sqlXoaChiTietCu = "DELETE FROM dbo.ChiTietDoiTra WHERE MaPhieuDoiTra=?";
                try (PreparedStatement stmtXoaChiTietCu = con.prepareStatement(sqlXoaChiTietCu)) {
                    stmtXoaChiTietCu.setString(1, id);
                    stmtXoaChiTietCu.executeUpdate();
                }
            }

            List<ChiTietHoaDon> goc = new ChiTietHoaDon_DAO().getTheoHoaDon(con, hd);
            List<String> serialDaTraPhieuKhac = docSerialDaTraCuaHoaDon(con, hd, id);
            List<String> khoaDongTrongPhieu = new ArrayList<>();
            List<Object[]> tongSoLuongTheoDongGoc = new ArrayList<>();
            List<String> serialTrongPhieuNay = new ArrayList<>();
            SanPhamSerial_DAO serialDAO = new SanPhamSerial_DAO();

            String sqlDemDaTra =
                    "SELECT COALESCE(SUM(d.SoLuongTra),0) FROM dbo.ChiTietDoiTra d "
                            + "JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra=d.MaPhieuDoiTra "
                            + "WHERE d.MaHoaDon=? AND d.MaSanPham=? AND d.LaQuaTang=? "
                            + "AND p.TrangThai<>N'Từ chối' AND p.MaPhieuDoiTra<>?";
            String sqlInsertChiTiet =
                    "INSERT INTO dbo.ChiTietDoiTra("
                            + "MaPhieuDoiTra,MaHoaDon,MaSanPham,SoLuongTra,TinhTrangHang,"
                            + "LaQuaTang,LoaiTinhTrang,DanhSachSerialTra) "
                            + "VALUES(?,?,?,?,?,?,?,?)";

            try (PreparedStatement stmtDemDaTra = con.prepareStatement(sqlDemDaTra);
                    PreparedStatement stmtInsertChiTiet = con.prepareStatement(sqlInsertChiTiet)) {
                for (int idx = 0; idx < ds.size(); idx++) {
                    ChiTietDoiTra d = ds.get(idx);
                    if (d == null
                            || d.getChiTietHoaDon() == null
                            || d.getChiTietHoaDon().getSanPham() == null
                            || d.getChiTietHoaDon().getSanPham().getMaSanPham() == null) {
                        throw new SQLException("Dòng đổi trả thiếu thông tin sản phẩm.");
                    }
                    String sp = d.getChiTietHoaDon().getSanPham().getMaSanPham().trim();
                    boolean quaTang = d.isLaQuaTang();
                    ChiTietHoaDon g = null;
                    for (int k = 0; k < goc.size(); k++) {
                        ChiTietHoaDon a = goc.get(k);
                        if (a.getSanPham().getMaSanPham().equalsIgnoreCase(sp)
                                && a.isLaQuaTang() == quaTang) {
                            g = a;
                            break;
                        }
                    }
                    if (g == null || d.getSoLuongTra() <= 0) {
                        throw new SQLException(
                                "Sản phẩm ngoài hóa đơn gốc hoặc số lượng trả không hợp lệ: " + sp);
                    }

                    String loaiTT = chuanHoaLoaiTinhTrang(d);
                    String moTaTT =
                            (d.getTinhTrangHang() == null || d.getTinhTrangHang().trim().isEmpty())
                                    ? loaiTT
                                    : d.getTinhTrangHang().trim();
                    boolean nguyenVen = "Nguyên vẹn".equals(loaiTT);
                    String khoaPK =
                            g.getSanPham().getMaSanPham()
                                    + "|"
                                    + (quaTang ? "1" : "0")
                                    + "|"
                                    + (nguyenVen ? "NV" : "LOI");
                    if (khoaDongTrongPhieu.contains(khoaPK)) {
                        throw new SQLException(
                                "Dòng sản phẩm cùng tình trạng bị trùng trong phiếu: " + sp);
                    }
                    khoaDongTrongPhieu.add(khoaPK);

                    // Cộng dồn số lượng trả theo (MaSanPham, LaQuaTang) trong phiếu này để kiểm tra số còn lại
                    String khoaDongGoc =
                            g.getSanPham().getMaSanPham() + "|" + (quaTang ? "1" : "0");
                    int tongTrongPhieu = d.getSoLuongTra();
                    boolean daCoNhom = false;
                    for (int k = 0; k < tongSoLuongTheoDongGoc.size(); k++) {
                        Object[] nhom = tongSoLuongTheoDongGoc.get(k);
                        if (khoaDongGoc.equals(nhom[0])) {
                            tongTrongPhieu = ((Number) nhom[1]).intValue() + d.getSoLuongTra();
                            nhom[1] = Integer.valueOf(tongTrongPhieu);
                            daCoNhom = true;
                            break;
                        }
                    }
                    if (!daCoNhom) {
                        tongSoLuongTheoDongGoc.add(
                                new Object[] {khoaDongGoc, Integer.valueOf(tongTrongPhieu)});
                    }

                    int daTraPhieuKhac = 0;
                    stmtDemDaTra.setString(1, hd);
                    stmtDemDaTra.setString(2, g.getSanPham().getMaSanPham());
                    stmtDemDaTra.setBoolean(3, quaTang);
                    stmtDemDaTra.setString(4, id);
                    try (ResultSet rs = stmtDemDaTra.executeQuery()) {
                        if (rs.next()) {
                            daTraPhieuKhac = rs.getInt(1);
                        }
                    }
                    if (daTraPhieuKhac + tongTrongPhieu > g.getSoLuong()) {
                        throw new SQLException(
                                "Số trả vượt số còn lại (đã tính phiếu chờ / đã duyệt): "
                                        + g.getSanPham().getMaSanPham());
                    }

                    // Kiểm tra chặt chẽ Serial trả nếu dòng gốc có QuanLySerial = 1
                    String chuoiSerialLuu = null;
                    if (g.getSanPham().isQuanLySerial()) {
                        List<String> dsSerialMua = g.tachDanhSachSerial();
                        List<String> dsSerialTra = d.tachDanhSachSerialTra();
                        if (dsSerialTra.size() != d.getSoLuongTra()) {
                            throw new SQLException(
                                    "Sản phẩm "
                                            + g.getSanPham().getMaSanPham()
                                            + " quản lý theo Serial: cần chọn đúng "
                                            + d.getSoLuongTra()
                                            + " mã Serial khách trả (hiện có "
                                            + dsSerialTra.size()
                                            + ").");
                        }
                        List<String> dsSerialChuan = new ArrayList<>();
                        for (int sIdx = 0; sIdx < dsSerialTra.size(); sIdx++) {
                            String srNhap = dsSerialTra.get(sIdx).trim();
                            String srKhopHD = null;
                            for (int mIdx = 0; mIdx < dsSerialMua.size(); mIdx++) {
                                if (dsSerialMua.get(mIdx).equalsIgnoreCase(srNhap)) {
                                    srKhopHD = dsSerialMua.get(mIdx);
                                    break;
                                }
                            }
                            if (srKhopHD == null) {
                                throw new SQLException(
                                        "Serial "
                                                + srNhap
                                                + " không thuộc dòng hóa đơn gốc "
                                                + hd
                                                + " của sản phẩm "
                                                + g.getSanPham().getMaSanPham()
                                                + "!");
                            }
                            for (int tIdx = 0; tIdx < serialTrongPhieuNay.size(); tIdx++) {
                                if (serialTrongPhieuNay.get(tIdx).equalsIgnoreCase(srKhopHD)) {
                                    throw new SQLException(
                                            "Trùng mã Serial trong cùng phiếu đổi trả: "
                                                    + srKhopHD);
                                }
                            }
                            for (int oIdx = 0; oIdx < serialDaTraPhieuKhac.size(); oIdx++) {
                                if (serialDaTraPhieuKhac.get(oIdx).equalsIgnoreCase(srKhopHD)) {
                                    throw new SQLException(
                                            "Serial "
                                                    + srKhopHD
                                                    + " đã nằm trong phiếu đổi trả khác của hóa đơn này!");
                                }
                            }
                            kiemTraSerialThuocHoaDonDaBan(
                                    serialDAO, con, srKhopHD, hd, g.getSanPham().getMaSanPham());
                            serialTrongPhieuNay.add(srKhopHD);
                            dsSerialChuan.add(srKhopHD);
                        }
                        chuoiSerialLuu = SanPhamSerial_DAO.gopChuoiSerial(dsSerialChuan);
                    }

                    d.setChiTietHoaDon(g);
                    d.setLaQuaTang(quaTang);
                    d.setLoaiTinhTrang(loaiTT);
                    d.setTinhTrangHang(moTaTT);
                    d.setDanhSachSerialTra(chuoiSerialLuu);

                    stmtInsertChiTiet.setString(1, id);
                    stmtInsertChiTiet.setString(2, hd);
                    stmtInsertChiTiet.setString(3, g.getSanPham().getMaSanPham());
                    stmtInsertChiTiet.setInt(4, d.getSoLuongTra());
                    stmtInsertChiTiet.setString(5, moTaTT);
                    stmtInsertChiTiet.setBoolean(6, quaTang);
                    stmtInsertChiTiet.setString(7, loaiTT);
                    if (chuoiSerialLuu == null) {
                        stmtInsertChiTiet.setNull(8, Types.NVARCHAR);
                    } else {
                        stmtInsertChiTiet.setString(8, chuoiSerialLuu);
                    }
                    stmtInsertChiTiet.executeUpdate();
                }
            }

            // Kiểm tra ràng buộc thu hồi quà tặng khuyến mãi MUA_TANG
            kiemTraRangBuocMuaTang(con, h, goc, id, 0);

            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            tenDangNhapAnToan(tk),
                            null,
                            taoMoi ? "Lập phiếu đổi trả" : "Cập nhật phiếu đổi trả",
                            id + " · HĐ " + hd + " · " + ds.size() + " dòng");

            con.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
    }

    public void xoa(String id, TaiKhoan tk) throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String sqlTim =
                    "SELECT MaPhieuDoiTra, MaHoaDonGoc FROM dbo.PhieuDoiTra WITH (UPDLOCK,HOLDLOCK)"
                            + " WHERE MaPhieuDoiTra=? AND MaNhanVienLap=? AND TrangThai=N'Chờ duyệt'";
            String maTimThay = null;
            String maHoaDonGoc = null;
            try (PreparedStatement stmtTim = con.prepareStatement(sqlTim)) {
                stmtTim.setString(1, id);
                stmtTim.setString(2, tk.getNhanVien().getMaNhanVien());
                try (ResultSet rs = stmtTim.executeQuery()) {
                    if (rs.next()) {
                        maTimThay = rs.getString(1);
                        maHoaDonGoc = rs.getString(2);
                    }
                }
            }
            if (maTimThay == null) {
                throw new SQLException("Chỉ xóa phiếu chờ của mình.");
            }
            String sqlXoaChiTiet = "DELETE FROM dbo.ChiTietDoiTra WHERE MaPhieuDoiTra=?";
            try (PreparedStatement stmtXoaChiTiet = con.prepareStatement(sqlXoaChiTiet)) {
                stmtXoaChiTiet.setString(1, id);
                stmtXoaChiTiet.executeUpdate();
            }
            String sqlXoaPhieu = "DELETE FROM dbo.PhieuDoiTra WHERE MaPhieuDoiTra=?";
            try (PreparedStatement stmtXoaPhieu = con.prepareStatement(sqlXoaPhieu)) {
                stmtXoaPhieu.setString(1, id);
                stmtXoaPhieu.executeUpdate();
            }
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            tenDangNhapAnToan(tk),
                            null,
                            "Xóa phiếu đổi trả",
                            id + (maHoaDonGoc == null ? "" : " · HĐ " + maHoaDonGoc));
            con.commit();
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
    }

    public void duyet(String id, boolean chapNhan, String lyDo, TaiKhoan tk) throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            if (!chapNhan && (lyDo == null || lyDo.trim().isEmpty())) {
                throw new SQLException("Từ chối cần lý do.");
            }
            // Đọc MaHoaDonGoc không khóa trước để khóa HoaDon trước PhieuDoiTra (đồng bộ thứ tự khóa chống Deadlock).
            String hdGoc = null;
            String sqlDocHD = "SELECT MaHoaDonGoc FROM dbo.PhieuDoiTra WHERE MaPhieuDoiTra=?";
            try (PreparedStatement stmtDocHD = con.prepareStatement(sqlDocHD)) {
                stmtDocHD.setString(1, id);
                try (ResultSet rs = stmtDocHD.executeQuery()) {
                    if (rs.next()) {
                        hdGoc = rs.getString(1);
                    }
                }
            }
            if (hdGoc == null) {
                throw new SQLException("Không tìm thấy phiếu đổi trả.");
            }

            HoaDon h = HoaDon_DAO.tim(con, hdGoc, true);
            String sqlKhoaPhieu =
                    "SELECT TrangThai FROM dbo.PhieuDoiTra WITH (UPDLOCK,HOLDLOCK)"
                            + " WHERE MaPhieuDoiTra=?";
            String trangThaiHienTai = null;
            try (PreparedStatement stmtKhoaPhieu = con.prepareStatement(sqlKhoaPhieu)) {
                stmtKhoaPhieu.setString(1, id);
                try (ResultSet rs = stmtKhoaPhieu.executeQuery()) {
                    if (rs.next()) {
                        trangThaiHienTai = rs.getString(1);
                    }
                }
            }
            if (!"Chờ duyệt".equals(trangThaiHienTai)) {
                throw new SQLException("Phiếu không còn chờ duyệt.");
            }

            if (chapNhan) {
                List<ChiTietHoaDon> goc = new ChiTietHoaDon_DAO().getTheoHoaDon(con, hdGoc);
                kiemTraRangBuocMuaTang(con, h, goc, id, 1);
            }

            String sqlCapNhat =
                    "UPDATE dbo.PhieuDoiTra SET"
                            + " TrangThai=?,MaQuanLyDuyet=?,NgayDuyet=SYSDATETIME(),LyDoTuChoi=? WHERE"
                            + " MaPhieuDoiTra=? AND TrangThai=N'Chờ duyệt'";
            int soDongCapNhat;
            try (PreparedStatement stmtCapNhat = con.prepareStatement(sqlCapNhat)) {
                stmtCapNhat.setString(1, chapNhan ? "Đã duyệt" : "Từ chối");
                stmtCapNhat.setString(2, tk.getNhanVien().getMaNhanVien());
                stmtCapNhat.setString(3, chapNhan ? null : lyDo.trim());
                stmtCapNhat.setString(4, id);
                soDongCapNhat = stmtCapNhat.executeUpdate();
            }
            if (soDongCapNhat != 1) {
                throw new SQLException("Phiếu không còn chờ duyệt.");
            }
            new NhatKyHeThong_DAO()
                    .ghiLog(
                            con,
                            tenDangNhapAnToan(tk),
                            null,
                            chapNhan ? "Duyệt đổi trả" : "Từ chối đổi trả",
                            id
                                    + " · HĐ "
                                    + hdGoc
                                    + (chapNhan ? "" : " · Lý do: " + lyDo.trim()));
            con.commit();
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
    }

    public int soConTra(String hd, String sp) throws SQLException {
        return soConTra(hd, sp, false, null);
    }

    public int soConTra(String hd, String sp, boolean laQuaTang, String maPhieuBoQua)
            throws SQLException {
        Connection con = layKetNoi();
        ChiTietHoaDon goc = new ChiTietHoaDon();
        goc.setHoaDon(new HoaDon(hd));
        goc.setSanPham(new SanPham(sp));
        goc.setLaQuaTang(laQuaTang);
        String sql =
                "SELECT SoLuong FROM dbo.ChiTietHoaDon WHERE MaHoaDon=? AND MaSanPham=? AND LaQuaTang=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, hd);
            stmt.setString(2, sp);
            stmt.setBoolean(3, laQuaTang);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) goc.setSoLuong(rs.getInt(1));
            }
        }
        List<ChiTietDoiTra> daTra = new ArrayList<>();
        String query =
                "SELECT d.SoLuongTra, d.LaQuaTang, p.TrangThai "
                        + "FROM dbo.ChiTietDoiTra d "
                        + "JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra=d.MaPhieuDoiTra "
                        + "WHERE d.MaHoaDon=? AND d.MaSanPham=? AND d.LaQuaTang=?"
                        + (maPhieuBoQua == null ? "" : " AND p.MaPhieuDoiTra<>?");
        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, hd);
            stmt.setString(2, sp);
            stmt.setBoolean(3, laQuaTang);
            if (maPhieuBoQua != null) {
                stmt.setString(4, maPhieuBoQua);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuDoiTra p = new PhieuDoiTra();
                    p.setTrangThai(rs.getString("TrangThai"));
                    ChiTietDoiTra d = new ChiTietDoiTra();
                    d.setPhieuDoiTra(p);
                    d.setChiTietHoaDon(goc);
                    d.setLaQuaTang(rs.getBoolean("LaQuaTang"));
                    d.setSoLuongTra(rs.getInt("SoLuongTra"));
                    daTra.add(d);
                }
            }
        }
        return goc.getSoLuongConDuocTra(daTra);
    }

    public double duTinh(String id, TaiKhoan tk) throws SQLException {
        return hoanTat(id, tk, false, 0.0);
    }

    public double hoanTat(String id, double daXacNhan, TaiKhoan tk) throws SQLException {
        return hoanTat(id, tk, true, daXacNhan);
    }

    private double hoanTat(String id, TaiKhoan tk, boolean ghi, double daXacNhan)
            throws SQLException {
        Connection con = layKetNoi();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            if ("ADMIN".equals(tk.getQuyen())) {
                throw new SQLException(
                        "Chỉ nhân viên bán hàng đang mở ca mới xác nhận hoàn tất trả hàng.");
            }
            String sqlDocHD = "SELECT MaHoaDonGoc FROM dbo.PhieuDoiTra WHERE MaPhieuDoiTra=?";
            String hd = null;
            try (PreparedStatement stmtDocHD = con.prepareStatement(sqlDocHD)) {
                stmtDocHD.setString(1, id);
                try (ResultSet rs = stmtDocHD.executeQuery()) {
                    if (rs.next()) {
                        hd = rs.getString(1);
                    }
                }
            }
            HoaDon h = HoaDon_DAO.tim(con, hd, true);
            if (h == null || !("Đã thanh toán".equals(h.getTrangThaiThanhToan()))) {
                throw new SQLException("Hóa đơn gốc không hợp lệ.");
            }
            String sqlKhoaPhieu =
                    "SELECT TrangThai FROM dbo.PhieuDoiTra WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaPhieuDoiTra=?";
            String trangThai = null;
            try (PreparedStatement stmtKhoaPhieu = con.prepareStatement(sqlKhoaPhieu)) {
                stmtKhoaPhieu.setString(1, id);
                try (ResultSet rs = stmtKhoaPhieu.executeQuery()) {
                    if (rs.next()) {
                        trangThai = rs.getString(1);
                    }
                }
            }
            if (!("Đã duyệt".equals(trangThai))) {
                throw new SQLException("Chỉ hoàn tất phiếu đã duyệt, chưa hoàn tất.");
            }
            String ca = new PhanCongCa_DAO().layMaCaDangMo(con, tk);
            List<ChiTietHoaDon> goc = new ChiTietHoaDon_DAO().getTheoHoaDon(con, hd);
            double total = h.getTongThanhToan(goc);
            if (total <= 0) {
                throw new SQLException("Hóa đơn không có giá trị để hoàn.");
            }

            // Kiểm tra thu hồi quà tặng MUA_TANG đối với các phiếu thực sự hoàn tất + phiếu này
            kiemTraRangBuocMuaTang(con, h, goc, id, 2);

            List<Object[]> lichSu = getKetQua(con, hd, null);
            List<Object[]> coPhieuNay = getKetQua(con, hd, id);
            kiemTraLichSu(lichSu, coPhieuNay);
            Object[] ketQua = null;
            for (Object[] dong : coPhieuNay) {
                if (id.equals(dong[0])) {
                    ketQua = dong;
                    break;
                }
            }
            if (ketQua == null) throw new SQLException("Phiếu chưa có dữ liệu để hoàn.");
            double hoan = ((Number) ketQua[2]).doubleValue();
            int diemHoan = ((Number) ketQua[3]).intValue();
            int diemThu = ((Number) ketQua[4]).intValue();
            if (ghi
                    && (!Double.isFinite(daXacNhan)
                            || HoaDon.soSanhTien(hoan, daXacNhan) != 0)) {
                throw new SQLException("Số tiền hoàn đã thay đổi. Kiểm tra và xác nhận lại.");
            }
            if (ghi) {
                // Chặn chi hoàn tiền mặt vượt quá quỹ tiền mặt hiện có trong két ca.
                if ("Tiền mặt".equals(h.getHinhThucThanhToan())
                        && HoaDon.soSanhTien(hoan, 0.0) > 0) {
                    double quyCaHienTai = PhanCongCa_DAO.tienLyThuyet(con, ca);
                    if (HoaDon.soSanhTien(quyCaHienTai, hoan) < 0) {
                        throw new SQLException(
                                "Quỹ tiền mặt hiện tại của ca không đủ để chi hoàn ("
                                        + String.format(Locale.ROOT, "%,.0f", quyCaHienTai)
                                        + " VND < "
                                        + String.format(Locale.ROOT, "%,.0f", hoan)
                                        + " VND).");
                    }
                }
                List<ChiTietDoiTra> ds = new ChiTietDoiTra_DAO().getTheoPhieu(con, id);
                SanPhamSerial_DAO serialDAO = new SanPhamSerial_DAO();
                for (int i = 0; i < ds.size(); i++) {
                    ChiTietDoiTra d = ds.get(i);
                    String maSP = d.getChiTietHoaDon().getSanPham().getMaSanPham();
                    SanPham spDB = SanPham_DAO.tim(con, maSP);
                    boolean nguyenVen = d.isNguyenVen();
                    if (nguyenVen) {
                        SanPham_DAO.doiTon(con, maSP, d.getSoLuongTra());
                    }
                    if (spDB != null && spDB.isQuanLySerial()) {
                        List<String> dsSerial = d.tachDanhSachSerialTra();
                        if (dsSerial.size() != d.getSoLuongTra()) {
                            throw new SQLException(
                                    "Dòng đổi trả sản phẩm "
                                            + maSP
                                            + " chưa đủ mã Serial ("
                                            + dsSerial.size()
                                            + "/"
                                            + d.getSoLuongTra()
                                            + ").");
                        }
                        for (int sIdx = 0; sIdx < dsSerial.size(); sIdx++) {
                            kiemTraSerialThuocHoaDonDaBan(
                                    serialDAO, con, dsSerial.get(sIdx), hd, maSP);
                        }
                        serialDAO.capNhatKhiHoanTatDoiTra(con, dsSerial, nguyenVen);
                    }
                }
                if (h.getKhachHang() != null) {
                    KhachHang_DAO.doiDiem(
                            con, h.getKhachHang().getMaKhachHang(), diemHoan - diemThu);
                }
                String sqlHoanTat =
                        "UPDATE dbo.PhieuDoiTra SET TrangThai=N'Hoàn tất',MaPhanCongHoanTien=?"
                                + " WHERE MaPhieuDoiTra=? AND TrangThai=N'Đã duyệt'";
                try (PreparedStatement stmtHoanTat = con.prepareStatement(sqlHoanTat)) {
                    stmtHoanTat.setString(1, ca);
                    stmtHoanTat.setString(2, id);
                    if (stmtHoanTat.executeUpdate() != 1) {
                        throw new SQLException("Phiếu không còn ở trạng thái đã duyệt.");
                    }
                }
                new NhatKyHeThong_DAO()
                        .ghiLog(
                                con,
                                tenDangNhapAnToan(tk),
                                ca,
                                "Hoàn tất đổi trả",
                                id
                                        + " · HĐ "
                                        + hd
                                        + " · Hoàn "
                                        + String.format(Locale.ROOT, "%,.0f", hoan)
                                        + " đ");
            }
            if (ghi) {
                con.commit();
            } else {
                con.rollback();
            }
            return hoan;
        } catch (SQLException | RuntimeException e) {
            rollbackAnToan(con, e);
            throw e;
        } finally {
            khoiPhucKetNoi(con, tuDongCommitCu, mucCoLapCu);
        }
    }

    private static String docThietLap(String key, String macDinh) {
        java.util.Properties p = new java.util.Properties();
        java.nio.file.Path file = java.nio.file.Paths.get("config.properties");
        if (!java.nio.file.Files.exists(file))
            file = java.nio.file.Paths.get("config.example.properties");
        if (!java.nio.file.Files.exists(file)) return macDinh;
        try (java.io.Reader r = java.nio.file.Files.newBufferedReader(file)) {
            p.load(r);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return macDinh;
        }
        String v = p.getProperty(key, macDinh);
        return v == null || v.trim().isEmpty() ? macDinh : v.trim();
    }

    private static int docSoThietLap(String key, int macDinh) {
        try {
            return Integer.parseInt(docThietLap(key, ""));
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }
}
