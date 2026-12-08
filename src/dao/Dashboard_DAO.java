package dao;

import connectDB.ConnectDB;

import entity.HoaDon;
import entity.SanPham;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dashboard chỉ đọc dữ liệu. Không thêm bảng hoặc thay đổi chứng từ. */
public class Dashboard_DAO {
    public static final int NGUONG_TON_THAP = 5;

    /**
     * [thu, hoàn, số HĐ đã thanh toán, đơn chưa TT, nhập chờ, trả chờ, trả đã duyệt, SP tồn thấp].
     */
    public Object[] tongHopNgay(TaiKhoan tk, LocalDate ngay, boolean caNhan) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        boolean tatCa = "ADMIN".equals(tk.getQuyen()) && !caNhan;
        String nv = tk.getNhanVien().getMaNhanVien();
        Object[] kq = {0.0, 0.0, 0, 0, 0, 0, 0, 0};
        for (Object[] r : BaoCao_DAO.docDoanhThu(con, ngay, ngay, tatCa ? null : nv)) {
            kq[0] =
                    HoaDon.lamTronTien(
                            ((Number) kq[0]).doubleValue() + ((Number) r[3]).doubleValue());
            kq[1] =
                    HoaDon.lamTronTien(
                            ((Number) kq[1]).doubleValue() + ((Number) r[4]).doubleValue());
            kq[2] = ((Number) kq[2]).intValue() + ((Number) r[2]).intValue();
        }
        kq[3] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.HoaDon WHERE TrangThaiThanhToan=N'Chưa thanh"
                                + " toán' AND (?=1 OR MaNhanVien=?)",
                        tatCa,
                        nv);
        kq[4] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuNhapHang WHERE TrangThai=N'Chờ duyệt' AND"
                                + " (?=1 OR MaNhanVienLap=?)",
                        tatCa,
                        nv);
        kq[5] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuDoiTra WHERE TrangThai=N'Chờ duyệt' AND (?=1"
                                + " OR MaNhanVienLap=?)",
                        tatCa,
                        nv);
        kq[6] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuDoiTra p LEFT JOIN dbo.PhanCongCa ca"
                                + " ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                                + " WHERE (p.TrangThai=N'Đã duyệt' OR p.ChoDoiSoatChi=1)"
                                + " AND (?=1 OR CASE WHEN p.ChoDoiSoatChi=1 THEN ca.MaNhanVien ELSE p.MaNhanVienLap END=?)",
                        tatCa,
                        nv);
        String ton =
                "SELECT COUNT(*) FROM dbo.SanPham WHERE TrangThai=N'Đang bán' AND SoLuongTon<=?";
        try (PreparedStatement stmt = con.prepareStatement(ton)) {
            stmt.setInt(1, NGUONG_TON_THAP);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) kq[7] = rs.getInt(1);
            }
        }
        return kq;
    }

    /**
     * Hàm 1: Tính tiền mặt hiện có trong két của ca đang mở.
     * Trả về double[5]: [quyDauCa, thuTienMat, hoanTienMat, tienMatThucTrongKet, soCaDangMo].
     * Tuyệt đối KHÔNG cộng tiền Chuyển khoản QR vào tiền két.
     */
    public double[] tinhTienKetHienTai(String maNhanVienHoacNull) throws SQLException {
        Connection con = ConnectDB.getConnection();
        List<Object[]> dsKet = docDanhSachKetDangMo(con, maNhanVienHoacNull);
        double quyDauCa = 0.0;
        double thuTienMat = 0.0;
        double hoanTienMat = 0.0;
        for (Object[] r : dsKet) {
            quyDauCa = HoaDon.lamTronTien(quyDauCa + ((Number) r[5]).doubleValue());
            thuTienMat = HoaDon.lamTronTien(thuTienMat + ((Number) r[6]).doubleValue());
            hoanTienMat = HoaDon.lamTronTien(hoanTienMat + ((Number) r[7]).doubleValue());
        }
        double tienMatThucTrongKet = HoaDon.lamTronTien(quyDauCa + thuTienMat - hoanTienMat);
        return new double[] {
            quyDauCa, thuTienMat, hoanTienMat, tienMatThucTrongKet, (double) dsKet.size()
        };
    }

    /**
     * Hàm 2: Chi tiết từng quầy/ca đang mở giữ két trên toàn cửa hàng.
     * Mỗi phần tử: [maPhanCong, maNhanVien, hoTen, maQuay, tenCa, quyDau, thuTM, hoanTM, tienKetHienTai].
     */
    public List<Object[]> danhSachKetDangMo() throws SQLException {
        Connection con = ConnectDB.getConnection();
        return docDanhSachKetDangMo(con, null);
    }

    private List<Object[]> docDanhSachKetDangMo(Connection con, String maNhanVienHoacNull)
            throws SQLException {
        boolean locTatCa = maNhanVienHoacNull == null || maNhanVienHoacNull.trim().isEmpty();
        String maNVLoc = locTatCa ? "" : maNhanVienHoacNull.trim();

        List<Object[]> caMo = new ArrayList<>();
        List<String> daDocMaPC = new ArrayList<>();
        String sqlCa =
                "SELECT p.MaPhanCong, p.MaNhanVien, n.HoTen, p.MaQuay, c.TenCa, p.TienQuyDauCa "
                        + "FROM dbo.PhanCongCa p "
                        + "JOIN dbo.NhanVien n ON n.MaNhanVien = p.MaNhanVien "
                        + "JOIN dbo.CaLamViec c ON c.MaCa = p.MaCa "
                        + "WHERE p.TrangThai = N'Đang mở' AND (? = 1 OR p.MaNhanVien = ?) "
                        + "AND NULLIF(LTRIM(RTRIM(p.MaQuay)), '') IS NOT NULL "
                        + "ORDER BY p.MaQuay, p.Ngay, c.GioBatDau, p.MaPhanCong";
        try (PreparedStatement stmt = con.prepareStatement(sqlCa)) {
            stmt.setInt(1, locTatCa ? 1 : 0);
            stmt.setString(2, maNVLoc);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String maPC = rs.getString("MaPhanCong");
                    if (maPC == null || daDocMaPC.contains(maPC)) {
                        continue;
                    }
                    daDocMaPC.add(maPC);
                    caMo.add(
                            new Object[] {
                                maPC,
                                rs.getString("MaNhanVien"),
                                rs.getString("HoTen"),
                                rs.getString("MaQuay"),
                                rs.getString("TenCa"),
                                HoaDon.lamTronTien(rs.getDouble("TienQuyDauCa"))
                            });
                }
            }
        }

        List<Object[]> ketQua = new ArrayList<>();
        ChiTietHoaDon_DAO ctHoaDonDAO = new ChiTietHoaDon_DAO();
        ChiTietDoiTra_DAO ctDoiTraDAO = new ChiTietDoiTra_DAO();

        String sqlHDTienMat =
                "SELECT MaHoaDon FROM dbo.HoaDon "
                        + "WHERE MaPhanCong = ? "
                        + "AND TrangThaiThanhToan = N'Đã thanh toán' "
                        + "AND HinhThucThanhToan = N'Tiền mặt'";
        String sqlHoanTienMat =
                "SELECT p.MaPhieuDoiTra FROM dbo.PhieuDoiTra p "
                        + "JOIN dbo.HoaDon h ON h.MaHoaDon = p.MaHoaDonGoc "
                        + "WHERE p.MaPhanCongHoanTien = ? "
                        + "AND p.TrangThai = N'Hoàn tất' AND p.ChoDoiSoatChi=0 "
                        + "AND h.HinhThucThanhToan = N'Tiền mặt'";

        for (Object[] ca : caMo) {
            String maPC = (String) ca[0];
            String maNV = (String) ca[1];
            String hoTen = (String) ca[2];
            String maQuayRaw = (String) ca[3];
            String tenCa = (String) ca[4];
            double quyDau = ((Number) ca[5]).doubleValue();

            List<String> dsMaHD = new ArrayList<>();
            try (PreparedStatement stmt = con.prepareStatement(sqlHDTienMat)) {
                stmt.setString(1, maPC);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        dsMaHD.add(rs.getString(1));
                    }
                }
            }
            double thuTM = 0.0;
            for (String maHD : dsMaHD) {
                HoaDon h = HoaDon_DAO.tim(con, maHD, false);
                if (h != null) {
                    double tienHD = h.getTongThanhToan(ctHoaDonDAO.getTheoHoaDon(con, maHD));
                    thuTM = HoaDon.lamTronTien(thuTM + tienHD);
                }
            }

            List<String> dsMaHoan = new ArrayList<>();
            try (PreparedStatement stmt = con.prepareStatement(sqlHoanTienMat)) {
                stmt.setString(1, maPC);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        dsMaHoan.add(rs.getString(1));
                    }
                }
            }
            double hoanTM = 0.0;
            for (String maPDT : dsMaHoan) {
                double tienHoan = ctDoiTraDAO.getTongTienHoan(con, maPDT);
                hoanTM = HoaDon.lamTronTien(hoanTM + tienHoan);
            }

            boolean coQuay = maQuayRaw != null && !maQuayRaw.trim().isEmpty();
            if (locTatCa
                    && !coQuay
                    && HoaDon.soSanhTien(quyDau, 0.0) == 0
                    && HoaDon.soSanhTien(thuTM, 0.0) == 0
                    && HoaDon.soSanhTien(hoanTM, 0.0) == 0) {
                continue;
            }

            double tienKetHienTai = HoaDon.lamTronTien(quyDau + thuTM - hoanTM);
            String maQuayHienThi = coQuay ? maQuayRaw.trim() : "Không giữ két";
            ketQua.add(
                    new Object[] {
                        maPC, maNV, hoTen, maQuayHienThi, tenCa, quyDau, thuTM, hoanTM, tienKetHienTai
                    });
        }
        return ketQua;
    }

    /**
     * Hàm 3: Tổng hợp chỉ số vận hành theo khoảng ngày [tuNgay, denNgay].
     * Trả về Object[9]:
     * [tongThu, tongHoan, soHoaDonDaTT, donChuaTT, nhapChoDuyet, traChoDuyet,
     *  traDaDuyetChoHoan, spTonThap, spTonLauNgay].
     */
    public Object[] tongHopTheoKy(
            TaiKhoan tk, LocalDate tuNgay, LocalDate denNgay, boolean caNhan) throws SQLException {
        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        boolean tatCa = "ADMIN".equals(tk.getQuyen()) && !caNhan;
        String nv = tk.getNhanVien().getMaNhanVien();
        Object[] kq = {0.0, 0.0, 0, 0, 0, 0, 0, 0, 0};

        for (Object[] r : BaoCao_DAO.docDoanhThu(con, tuNgay, denNgay, tatCa ? null : nv)) {
            kq[0] =
                    HoaDon.lamTronTien(
                            ((Number) kq[0]).doubleValue() + ((Number) r[3]).doubleValue());
            kq[1] =
                    HoaDon.lamTronTien(
                            ((Number) kq[1]).doubleValue() + ((Number) r[4]).doubleValue());
            kq[2] = ((Number) kq[2]).intValue() + ((Number) r[2]).intValue();
        }

        kq[3] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.HoaDon WHERE TrangThaiThanhToan=N'Chưa thanh"
                                + " toán' AND (?=1 OR MaNhanVien=?)",
                        tatCa,
                        nv);
        kq[4] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuNhapHang WHERE TrangThai=N'Chờ duyệt' AND"
                                + " (?=1 OR MaNhanVienLap=?)",
                        tatCa,
                        nv);
        kq[5] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuDoiTra WHERE TrangThai=N'Chờ duyệt' AND (?=1"
                                + " OR MaNhanVienLap=?)",
                        tatCa,
                        nv);
        kq[6] =
                dem(
                        con,
                        "SELECT COUNT(*) FROM dbo.PhieuDoiTra p LEFT JOIN dbo.PhanCongCa ca"
                                + " ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                                + " WHERE (p.TrangThai=N'Đã duyệt' OR p.ChoDoiSoatChi=1)"
                                + " AND (?=1 OR CASE WHEN p.ChoDoiSoatChi=1 THEN ca.MaNhanVien ELSE p.MaNhanVienLap END=?)",
                        tatCa,
                        nv);

        String ton =
                "SELECT COUNT(*) FROM dbo.SanPham WHERE TrangThai=N'Đang bán' AND SoLuongTon<=?";
        try (PreparedStatement stmt = con.prepareStatement(ton)) {
            stmt.setInt(1, NGUONG_TON_THAP);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    kq[7] = rs.getInt(1);
                }
            }
        }

        int demTonLau = 0;
        List<Object[]> dsPhanTich =
                docPhanTichTonVaBanChay(con, tuNgay, denNgay, null, null, "TAT_CA", false);
        for (Object[] r : dsPhanTich) {
            if ("Tồn đọng chậm luân chuyển".equals(r[8])) {
                demTonLau++;
            }
        }
        kq[8] = demTonLau;
        return kq;
    }

    /**
     * Hàm 4: Phân tích Hàng tồn kho & Bán chạy theo khoảng thời gian và công thức tuổi tồn / DOI.
     * Mỗi phần tử Object[9]:
     * [0: maSP, 1: tenSP, 2: loaiHang, 3: thuongHieu, 4: soLuongTon,
     *  5: slBanTrongKy, 6: soNgayTon, 7: doiNgayDuKien, 8: danhGiaTon].
     */
    public List<Object[]> phanTichTonVaBanChay(
            LocalDate tuNgay,
            LocalDate denNgay,
            String loaiHang,
            String thuongHieu,
            String cheDoLoc,
            boolean duaDauMoiNhomLenDau)
            throws SQLException {
        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new SQLException("Khoảng ngày phân tích không hợp lệ.");
        }
        Connection con = ConnectDB.getConnection();
        return docPhanTichTonVaBanChay(
                con, tuNgay, denNgay, loaiHang, thuongHieu, cheDoLoc, duaDauMoiNhomLenDau);
    }

    private List<Object[]> docPhanTichTonVaBanChay(
            Connection con,
            LocalDate tuNgay,
            LocalDate denNgay,
            String loaiHang,
            String thuongHieu,
            String cheDoLoc,
            boolean duaDauMoiNhomLenDau)
            throws SQLException {
        boolean tatCaLoai =
                loaiHang == null || loaiHang.trim().isEmpty() || "Tất cả".equalsIgnoreCase(loaiHang.trim());
        boolean tatCaHang =
                thuongHieu == null
                        || thuongHieu.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(thuongHieu.trim());
        String loaiChuan = tatCaLoai ? "" : loaiHang.trim();
        String hangChuan = tatCaHang ? "" : thuongHieu.trim();

        String sql =
                "SELECT s.MaSanPham, s.TenSanPham, s.LoaiHang, s.ThuongHieu, "
                        + "s.SoLuongTon, s.NgayNhapGanNhat, "
                        + "(SELECT MIN(CAST(sr.NgayNhap AS DATE)) "
                        + " FROM dbo.SanPhamSerial sr "
                        + " WHERE sr.MaSanPham = s.MaSanPham AND sr.TrangThai = N'Trong kho') AS NgaySerialCuNhat, "
                        + "COALESCE((SELECT SUM(d.SoLuong) "
                        + "          FROM dbo.ChiTietHoaDon d "
                        + "          JOIN dbo.HoaDon h ON h.MaHoaDon = d.MaHoaDon "
                        + "          JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong "
                        + "          WHERE d.MaSanPham = s.MaSanPham "
                        + "            AND d.LaQuaTang = 0 "
                        + "            AND h.TrangThaiThanhToan = N'Đã thanh toán' "
                        + "            AND ca.Ngay >= ? "
                        + "            AND ca.Ngay <= ?), 0) AS SLBanTrongKy "
                        + "FROM dbo.SanPham s "
                        + "WHERE s.TrangThai = N'Đang bán' "
                        + "  AND (? = 1 OR s.LoaiHang = ?) "
                        + "  AND (? = 1 OR s.ThuongHieu = ?) "
                        + "ORDER BY s.MaSanPham";

        long soNgayTrongKy = tinhSoNgayTrongKy(tuNgay, denNgay);
        LocalDate homNay = LocalDate.now();
        List<Object[]> danhSachTho = new ArrayList<>();

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tuNgay));
            stmt.setDate(2, Date.valueOf(denNgay));
            stmt.setInt(3, tatCaLoai ? 1 : 0);
            stmt.setString(4, loaiChuan);
            stmt.setInt(5, tatCaHang ? 1 : 0);
            stmt.setString(6, hangChuan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String maSP = rs.getString("MaSanPham");
                    String tenSP = rs.getString("TenSanPham");
                    String loai = rs.getString("LoaiHang");
                    String hang = rs.getString("ThuongHieu");
                    int soLuongTon = rs.getInt("SoLuongTon");
                    Date ngayNhapSP = rs.getDate("NgayNhapGanNhat");
                    Date ngaySerial = rs.getDate("NgaySerialCuNhat");
                    int slBanTrongKy = rs.getInt("SLBanTrongKy");

                    int soNgayTon =
                            soLuongTon <= 0
                                    ? 0
                                    : tinhSoNgayTon(
                                            ngaySerial == null ? null : ngaySerial.toLocalDate(),
                                            ngayNhapSP == null ? null : ngayNhapSP.toLocalDate(),
                                            homNay);
                    danhSachTho.add(
                            taoDongPhanTich(
                                    maSP,
                                    tenSP,
                                    loai,
                                    hang,
                                    soLuongTon,
                                    slBanTrongKy,
                                    soNgayTon,
                                    soNgayTrongKy));
                }
            }
        }

        return locVaSapXepPhanTich(
                danhSachTho, loaiHang, thuongHieu, cheDoLoc, duaDauMoiNhomLenDau);
    }

    /** Danh sách Loại hàng của các sản phẩm đang bán để nạp bộ lọc Dashboard. */
    public List<String> danhSachLoaiHang() throws SQLException {
        Connection con = ConnectDB.getConnection();
        List<String> ds = new ArrayList<>();
        String sql =
                "SELECT DISTINCT LoaiHang FROM dbo.SanPham "
                        + "WHERE TrangThai = N'Đang bán' AND LoaiHang IS NOT NULL "
                        + "ORDER BY LoaiHang";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String s = rs.getString(1);
                if (s != null && !s.trim().isEmpty()) {
                    ds.add(s.trim());
                }
            }
        }
        return ds;
    }

    /** Danh sách Thương hiệu của các sản phẩm đang bán để nạp bộ lọc Dashboard. */
    public List<String> danhSachThuongHieu() throws SQLException {
        Connection con = ConnectDB.getConnection();
        List<String> ds = new ArrayList<>();
        String sql =
                "SELECT DISTINCT ThuongHieu FROM dbo.SanPham "
                        + "WHERE TrangThai = N'Đang bán' AND ThuongHieu IS NOT NULL "
                        + "ORDER BY ThuongHieu";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String s = rs.getString(1);
                if (s != null && !s.trim().isEmpty()) {
                    ds.add(s.trim());
                }
            }
        }
        return ds;
    }

    public static long tinhSoNgayTrongKy(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            return 1L;
        }
        return Math.max(1L, ChronoUnit.DAYS.between(tuNgay, denNgay) + 1L);
    }

    public static int tinhSoNgayTon(
            LocalDate ngaySerialTrongKhoCuNhat, LocalDate ngayNhapGanNhat, LocalDate homNay) {
        LocalDate moc =
                ngaySerialTrongKhoCuNhat != null ? ngaySerialTrongKhoCuNhat : ngayNhapGanNhat;
        if (moc == null || homNay == null) {
            return 0;
        }
        return Math.max(0, (int) ChronoUnit.DAYS.between(moc, homNay));
    }

    /**
     * Tính DOI (Days of Inventory) dự kiến, xử lý chặt chẽ trường hợp slBanTrongKy <= 0 để không
     * bao giờ chia cho 0 (không sinh Infinity hay NaN).
     */
    public static double tinhDoiNgayDuKien(int soLuongTon, int slBanTrongKy, long soNgayTrongKy) {
        if (slBanTrongKy <= 0) {
            return soLuongTon > 0 ? 9999.0 : 0.0;
        }
        if (soLuongTon <= 0) {
            return 0.0;
        }
        long ky = Math.max(1L, soNgayTrongKy);
        double tocDoNgay = slBanTrongKy / (double) ky;
        double doi = Math.round((soLuongTon / tocDoNgay) * 10.0) / 10.0;
        return Double.isFinite(doi) ? doi : 9999.0;
    }

    /** Phân loại trạng thái tồn kho theo ngưỡng tồn thấp, tuổi tồn, tốc độ bán và DOI. */
    public static String danhGiaTonKho(
            int soLuongTon, int slBanTrongKy, int soNgayTon, double doiNgayDuKien) {
        if (soLuongTon <= 0) {
            return "Hết hàng";
        }
        if (soLuongTon <= NGUONG_TON_THAP) {
            return "Sắp hết hàng";
        }
        if (soNgayTon >= 30 && (slBanTrongKy <= 0 || doiNgayDuKien >= 60.0)) {
            return "Tồn đọng chậm luân chuyển";
        }
        if (slBanTrongKy >= 5) {
            return "Bán chạy";
        }
        return "Bình thường";
    }

    public static Object[] taoDongPhanTich(
            String maSP,
            String tenSP,
            String loaiHang,
            String thuongHieu,
            int soLuongTon,
            int slBanTrongKy,
            int soNgayTon,
            long soNgayTrongKy) {
        double doiNgayDuKien = tinhDoiNgayDuKien(soLuongTon, slBanTrongKy, soNgayTrongKy);
        String danhGia = danhGiaTonKho(soLuongTon, slBanTrongKy, soNgayTon, doiNgayDuKien);
        return new Object[] {
            maSP,
            tenSP,
            loaiHang,
            thuongHieu,
            Integer.valueOf(soLuongTon),
            Integer.valueOf(slBanTrongKy),
            Integer.valueOf(soNgayTon),
            Double.valueOf(doiNgayDuKien),
            danhGia
        };
    }

    /**
     * Lọc theo Loại hàng, Thương hiệu, Chế độ ("TAT_CA", "TON_LAU", "BAN_CHAY", "SAP_HET") và
     * tùy chọn đưa mặt hàng đứng số 1 của mỗi Loại hàng / Thương hiệu lên nhóm đầu danh sách.
     * Chỉ sử dụng List/ArrayList, mảng tĩnh và vòng lặp.
     */
    public static List<Object[]> locVaSapXepPhanTich(
            List<Object[]> danhSachGoc,
            String loaiHang,
            String thuongHieu,
            String cheDoLoc,
            boolean duaDauMoiNhomLenDau) {
        boolean tatCaLoai =
                loaiHang == null
                        || loaiHang.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(loaiHang.trim());
        boolean tatCaHang =
                thuongHieu == null
                        || thuongHieu.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(thuongHieu.trim());
        String loaiLoc = tatCaLoai ? "" : loaiHang.trim();
        String hangLoc = tatCaHang ? "" : thuongHieu.trim();
        String cheDo = cheDoLoc == null ? "TAT_CA" : cheDoLoc.trim().toUpperCase(java.util.Locale.ROOT);

        List<Object[]> ds = new ArrayList<>();
        if (danhSachGoc != null) {
            for (Object[] r : danhSachGoc) {
                if (r == null || r.length < 9) {
                    continue;
                }
                String loai = r[2] == null ? "" : r[2].toString().trim();
                String hang = r[3] == null ? "" : r[3].toString().trim();
                int soLuongTon = ((Number) r[4]).intValue();

                if (!tatCaLoai && !loaiLoc.equalsIgnoreCase(loai)) {
                    continue;
                }
                if (!tatCaHang && !hangLoc.equalsIgnoreCase(hang)) {
                    continue;
                }
                if ("TON_LAU".equals(cheDo) && !"Tồn đọng chậm luân chuyển".equals(r[8])) {
                    continue;
                }
                if ("SAP_HET".equals(cheDo) && soLuongTon > NGUONG_TON_THAP) {
                    continue;
                }
                if ("BAN_CHAY".equals(cheDo) && ((Number) r[5]).intValue() == 0) continue;
                ds.add(r);
            }
        }

        Comparator<Object[]> boSoSanh;
        if ("TON_LAU".equals(cheDo)) {
            boSoSanh =
                    (a, b) -> {
                        int c =
                                Integer.compare(
                                        ((Number) b[6]).intValue(), ((Number) a[6]).intValue());
                        if (c != 0) return c;
                        c =
                                Double.compare(
                                        ((Number) b[7]).doubleValue(),
                                        ((Number) a[7]).doubleValue());
                        if (c != 0) return c;
                        c =
                                Integer.compare(
                                        ((Number) b[4]).intValue(), ((Number) a[4]).intValue());
                        if (c != 0) return c;
                        return soSanhChuoi(a[0], b[0]);
                    };
        } else if ("BAN_CHAY".equals(cheDo)) {
            boSoSanh =
                    (a, b) -> {
                        int c =
                                Integer.compare(
                                        ((Number) b[5]).intValue(), ((Number) a[5]).intValue());
                        if (c != 0) return c;
                        c =
                                Integer.compare(
                                        ((Number) a[4]).intValue(), ((Number) b[4]).intValue());
                        if (c != 0) return c;
                        return soSanhChuoi(a[0], b[0]);
                    };
        } else if ("SAP_HET".equals(cheDo)) {
            boSoSanh =
                    (a, b) -> {
                        int c =
                                Integer.compare(
                                        ((Number) a[4]).intValue(), ((Number) b[4]).intValue());
                        if (c != 0) return c;
                        c =
                                Integer.compare(
                                        ((Number) b[6]).intValue(), ((Number) a[6]).intValue());
                        if (c != 0) return c;
                        return soSanhChuoi(a[0], b[0]);
                    };
        } else {
            boSoSanh =
                    (a, b) -> {
                        int c =
                                Integer.compare(
                                        ((Number) b[6]).intValue(), ((Number) a[6]).intValue());
                        if (c != 0) return c;
                        c =
                                Double.compare(
                                        ((Number) b[7]).doubleValue(),
                                        ((Number) a[7]).doubleValue());
                        if (c != 0) return c;
                        c =
                                Integer.compare(
                                        ((Number) b[5]).intValue(), ((Number) a[5]).intValue());
                        if (c != 0) return c;
                        return soSanhChuoi(a[0], b[0]);
                    };
        }
        ds.sort(boSoSanh);

        if (!duaDauMoiNhomLenDau || ds.size() <= 1) {
            return ds;
        }

        List<Object[]> dauMoiLoai = new ArrayList<>();
        List<Object[]> dauMoiThuongHieu = new ArrayList<>();
        List<Object[]> dauMoiCapLoaiHang = new ArrayList<>();
        List<Object[]> conLai = new ArrayList<>();

        List<String> daCoLoai = new ArrayList<>();
        List<String> daCoHang = new ArrayList<>();
        List<String> daCoCap = new ArrayList<>();
        boolean[] daChon = new boolean[ds.size()];

        // Nhóm 1: Mặt hàng đứng số 1 của mỗi Loại hàng
        for (int i = 0; i < ds.size(); i++) {
            Object[] r = ds.get(i);
            String khoaLoai = chuanKhoaNhom(r[2]);
            if (!daCoLoai.contains(khoaLoai)) {
                daCoLoai.add(khoaLoai);
                String khoaHang = chuanKhoaNhom(r[3]);
                if (!daCoHang.contains(khoaHang)) {
                    daCoHang.add(khoaHang);
                }
                String khoaCap = khoaLoai + "||" + khoaHang;
                if (!daCoCap.contains(khoaCap)) {
                    daCoCap.add(khoaCap);
                }
                dauMoiLoai.add(r);
                daChon[i] = true;
            }
        }

        // Nhóm 2: Mặt hàng đứng số 1 của các Thương hiệu chưa xuất hiện ở Nhóm 1
        for (int i = 0; i < ds.size(); i++) {
            if (daChon[i]) {
                continue;
            }
            Object[] r = ds.get(i);
            String khoaHang = chuanKhoaNhom(r[3]);
            if (!daCoHang.contains(khoaHang)) {
                daCoHang.add(khoaHang);
                String khoaCap = chuanKhoaNhom(r[2]) + "||" + khoaHang;
                if (!daCoCap.contains(khoaCap)) {
                    daCoCap.add(khoaCap);
                }
                dauMoiThuongHieu.add(r);
                daChon[i] = true;
            }
        }

        // Nhóm 3: Mặt hàng đứng số 1 của cặp (Loại hàng, Thương hiệu) còn lại trước các SP thứ 2, 3
        for (int i = 0; i < ds.size(); i++) {
            if (daChon[i]) {
                continue;
            }
            Object[] r = ds.get(i);
            String khoaCap = chuanKhoaNhom(r[2]) + "||" + chuanKhoaNhom(r[3]);
            if (!daCoCap.contains(khoaCap)) {
                daCoCap.add(khoaCap);
                dauMoiCapLoaiHang.add(r);
                daChon[i] = true;
            }
        }

        // Nhóm 4: Các mặt hàng thứ 2, thứ 3... giữ nguyên thứ tự ưu tiên theo chế độ lọc
        for (int i = 0; i < ds.size(); i++) {
            if (!daChon[i]) {
                conLai.add(ds.get(i));
            }
        }

        List<Object[]> ketQua = new ArrayList<>(ds.size());
        ketQua.addAll(dauMoiLoai);
        ketQua.addAll(dauMoiThuongHieu);
        ketQua.addAll(dauMoiCapLoaiHang);
        ketQua.addAll(conLai);
        return ketQua;
    }

    private static String chuanKhoaNhom(Object v) {
        return v == null ? "" : v.toString().trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static int soSanhChuoi(Object a, Object b) {
        String sa = a == null ? "" : a.toString();
        String sb = b == null ? "" : b.toString();
        return sa.compareTo(sb);
    }

    private int dem(Connection con, String sql, boolean tatCa, String nv) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, tatCa ? 1 : 0);
            stmt.setString(2, nv);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** [loại, mã, NV lập, ngày lập, giá trị dự kiến]. */
    public List<Object[]> phieuChoDuyet(TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        List<Object[]> ds = new ArrayList<>();
        String sql =
                "SELECT N'Nhập hàng',MaPhieuNhap,MaNhanVienLap,NgayLap FROM dbo.PhieuNhapHang"
                        + " WHERE TrangThai=N'Chờ duyệt' UNION ALL"
                        + " SELECT N'Đổi trả',MaPhieuDoiTra,MaNhanVienLap,NgayLap FROM dbo.PhieuDoiTra"
                        + " WHERE TrangThai=N'Chờ duyệt' ORDER BY 4";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next())
                ds.add(
                        new Object[] {
                            rs.getString(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getTimestamp(4).toLocalDateTime(),
                            0.0
                        });
        }
        for (Object[] r : ds) {
            String ma = (String) r[1];
            if ("Nhập hàng".equals(r[0]))
                r[4] =
                        new entity.PhieuNhapHang(ma)
                                .getTongTienNhap(new ChiTietPhieuNhapHang_DAO().getTheoPhieu(ma));
            else r[4] = new ChiTietDoiTra_DAO().getTongTienHoan(con, ma);
        }
        return ds;
    }

    /** Chỉ đơn nháp và phiếu trả đã duyệt do chính nhân viên lập. */
    public List<Object[]> congViecCuaToi(TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        List<Object[]> ds = new ArrayList<>();
        String sql =
                "SELECT N'Hóa đơn',MaHoaDon,NgayLap,TrangThaiThanhToan FROM dbo.HoaDon"
                        + " WHERE MaNhanVien=? AND TrangThaiThanhToan=N'Chưa thanh toán'"
                        + " UNION ALL SELECT N'Đổi trả',MaPhieuDoiTra,NgayLap,TrangThai FROM dbo.PhieuDoiTra"
                        + " WHERE MaNhanVienLap=? AND TrangThai=N'Đã duyệt'"
                        + " UNION ALL SELECT N'Đổi trả',p.MaPhieuDoiTra,p.NgayLap,N'Chờ đối soát chi'"
                        + " FROM dbo.PhieuDoiTra p JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                        + " WHERE ca.MaNhanVien=? AND p.ChoDoiSoatChi=1 ORDER BY 3";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tk.getNhanVien().getMaNhanVien());
            stmt.setString(2, tk.getNhanVien().getMaNhanVien());
            stmt.setString(3, tk.getNhanVien().getMaNhanVien());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next())
                    ds.add(
                            new Object[] {
                                rs.getString(1),
                                rs.getString(2),
                                rs.getTimestamp(3).toLocalDateTime(),
                                rs.getString(4),
                                0.0
                            });
            }
        }
        for (Object[] r : ds) {
            String ma = (String) r[1];
            if ("Hóa đơn".equals(r[0])) {
                HoaDon h = HoaDon_DAO.tim(con, ma, false);
                r[4] = h.getTongThanhToan(new ChiTietHoaDon_DAO().getTheoHoaDon(con, ma));
            } else r[4] = new ChiTietDoiTra_DAO().getTongTienHoan(con, ma);
        }
        return ds;
    }

    public List<Object[]> sanPhamCanXem(TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        List<Object[]> ds = new ArrayList<>();
        String sql =
                "SELECT MaSanPham,TenSanPham,SoLuongTon FROM dbo.SanPham WHERE TrangThai=N'Đang"
                        + " bán' AND SoLuongTon<=? ORDER BY SoLuongTon,MaSanPham";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, NGUONG_TON_THAP);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SanPham sp = new SanPham(rs.getString(1));
                    sp.setSoLuongTon(rs.getInt(3));
                    ds.add(
                            new Object[] {
                                rs.getString(1),
                                rs.getString(2),
                                rs.getInt(3),
                                sp.getCanhBaoTonKho()
                            });
                }
            }
        }
        return ds;
    }

    /** Lịch 7 ngày của chính tài khoản, không đọc lịch người khác. */
    public List<Object[]> lichCuaToi(TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        List<Object[]> ds = new ArrayList<>();
        String sql =
                "SELECT"
                    + " p.MaPhanCong,p.Ngay,c.TenCa,c.GioBatDau,c.GioKetThuc,p.TrangThai,p.TienQuyDauCa"
                    + " FROM dbo.PhanCongCa p JOIN dbo.CaLamViec c ON c.MaCa=p.MaCa WHERE"
                    + " p.MaNhanVien=? AND p.Ngay>=? AND p.Ngay<=? ORDER BY p.Ngay,c.GioBatDau";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tk.getNhanVien().getMaNhanVien());
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            stmt.setDate(3, Date.valueOf(LocalDate.now().plusDays(6)));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next())
                    ds.add(
                            new Object[] {
                                rs.getString(1),
                                rs.getDate(2).toLocalDate(),
                                rs.getString(3),
                                rs.getTime(4).toLocalTime(),
                                rs.getTime(5).toLocalTime(),
                                rs.getString(6),
                                rs.getDouble(7)
                            });
            }
        }
        return ds;
    }
}
