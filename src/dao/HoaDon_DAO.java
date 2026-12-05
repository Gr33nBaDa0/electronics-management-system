package dao;

import connectDB.ConnectDB;

import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.KhachHang;
import entity.NhanVien;
import entity.PhanCongCa;
import entity.SanPham;
import entity.SanPhamSerial;
import entity.TaiKhoan;

import until.InHoaDon;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HoaDon_DAO {

    private final ChiTietHoaDon_DAO ct = new ChiTietHoaDon_DAO();
    private final SanPhamSerial_DAO serialDao = new SanPhamSerial_DAO();

    public HoaDon tim(String ma) throws SQLException {
        Connection con = ConnectDB.getConnection();
        return tim(con, ma, false);
    }

    static HoaDon tim(Connection con, String ma, boolean lock) throws SQLException {
        String sql =
                "SELECT * FROM dbo.HoaDon "
                        + (lock ? "WITH (UPDLOCK,HOLDLOCK) " : "")
                        + "WHERE MaHoaDon=?";
        HoaDon hoaDon = null;
        String maKM = null;
        try (PreparedStatement s = con.prepareStatement(sql)) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) {
                    hoaDon = new HoaDon(r.getString("MaHoaDon"));
                    String maKH = r.getString("MaKhachHang");
                    hoaDon.setKhachHang(maKH == null ? null : new KhachHang(maKH));
                    hoaDon.setNhanVien(new NhanVien(r.getString("MaNhanVien")));
                    Timestamp thoiGian = r.getTimestamp("NgayLap");
                    hoaDon.setNgayLap(thoiGian == null ? null : thoiGian.toLocalDateTime());
                    hoaDon.setHinhThucThanhToan(r.getString("HinhThucThanhToan"));
                    hoaDon.setTrangThaiThanhToan(r.getString("TrangThaiThanhToan"));
                    hoaDon.setThueSuatVAT(r.getDouble("ThueSuatVAT"));
                    hoaDon.setPhanCongCa(new PhanCongCa(r.getString("MaPhanCong")));
                    hoaDon.setDiemSuDung(r.getInt("DiemSuDung"));
                    hoaDon.setSoTienGiamKM(r.getDouble("SoTienGiamKM"));
                    maKM = r.getString("MaKhuyenMai");
                }
            }
        }
        if (hoaDon != null && maKM != null && !maKM.trim().isEmpty()) {
            ChuongTrinhKhuyenMai km = ChuongTrinhKhuyenMai_DAO.tim(con, maKM);
            if (km == null) {
                km = new ChuongTrinhKhuyenMai(maKM.trim());
            }
            hoaDon.setKhuyenMai(km);
        }
        return hoaDon;
    }

    public List<HoaDon> timKiem(
            String tuKhoa, LocalDate tu, LocalDate den, String trangThai, String hinhThuc)
            throws SQLException {
        if (den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        String khoa = tuKhoa == null ? "" : tuKhoa.trim();
        String tt = trangThai == null ? "" : trangThai;
        String ht = hinhThuc == null ? "" : hinhThuc;
        List<HoaDon> ds = new ArrayList<>();
        String sql =
                "SELECT h.*, k.HoTen AS TenKhachHang, k.SoDienThoai AS SDTKhachHang, "
                        + "km.TenChuongTrinh AS TenKM, km.LoaiKhuyenMai AS LoaiKM, "
                        + "km.GiaTriGiam AS GiaTriKM, km.NgayBatDau AS KMBatDau, "
                        + "km.NgayKetThuc AS KMKetThuc, km.TrangThai AS TrangThaiKM, "
                        + "km.DonToiThieu AS KMDonToiThieu, km.GiamToiDa AS KMGiamToiDa, "
                        + "km.MaSanPhamTang AS KMMaSPTang, km.SoLuongTang AS KMSoLuongTang "
                        + "FROM dbo.HoaDon h "
                        + "LEFT JOIN dbo.KhachHang k ON k.MaKhachHang = h.MaKhachHang "
                        + "LEFT JOIN dbo.ChuongTrinhKhuyenMai km ON km.MaKhuyenMai = h.MaKhuyenMai "
                        + "WHERE (? = '' OR h.MaHoaDon LIKE ? OR k.SoDienThoai LIKE ? OR k.HoTen LIKE ? "
                        + "OR EXISTS (SELECT 1 FROM dbo.ChiTietHoaDon ct "
                        + "WHERE ct.MaHoaDon = h.MaHoaDon AND ct.DanhSachSerial LIKE ?)) "
                        + "AND h.NgayLap >= ? AND h.NgayLap < ? "
                        + "AND (? = '' OR h.TrangThaiThanhToan = ?) "
                        + "AND (? = '' OR h.HinhThucThanhToan = ?) "
                        + "ORDER BY h.NgayLap DESC, h.MaHoaDon DESC";
        Connection con = ConnectDB.getConnection();
        try (PreparedStatement s = con.prepareStatement(sql)) {
            String mauLike = "%" + khoa + "%";
            s.setString(1, khoa);
            s.setString(2, mauLike);
            s.setString(3, mauLike);
            s.setString(4, mauLike);
            s.setString(5, mauLike);
            s.setDate(6, Date.valueOf(tu));
            s.setDate(7, Date.valueOf(den.plusDays(1)));
            s.setString(8, tt);
            s.setString(9, tt);
            s.setString(10, ht);
            s.setString(11, ht);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    HoaDon hoaDon = new HoaDon(r.getString("MaHoaDon"));
                    String maKH = r.getString("MaKhachHang");
                    if (maKH != null) {
                        KhachHang kh = new KhachHang(maKH);
                        kh.setHoTen(r.getString("TenKhachHang"));
                        kh.setSoDienThoai(r.getString("SDTKhachHang"));
                        hoaDon.setKhachHang(kh);
                    }
                    hoaDon.setNhanVien(new NhanVien(r.getString("MaNhanVien")));
                    Timestamp thoiGian = r.getTimestamp("NgayLap");
                    hoaDon.setNgayLap(thoiGian == null ? null : thoiGian.toLocalDateTime());
                    hoaDon.setHinhThucThanhToan(r.getString("HinhThucThanhToan"));
                    hoaDon.setTrangThaiThanhToan(r.getString("TrangThaiThanhToan"));
                    hoaDon.setThueSuatVAT(r.getDouble("ThueSuatVAT"));
                    hoaDon.setPhanCongCa(new PhanCongCa(r.getString("MaPhanCong")));
                    hoaDon.setDiemSuDung(r.getInt("DiemSuDung"));
                    hoaDon.setSoTienGiamKM(r.getDouble("SoTienGiamKM"));
                    String maKM = r.getString("MaKhuyenMai");
                    if (maKM != null && !maKM.trim().isEmpty()) {
                        ChuongTrinhKhuyenMai km = new ChuongTrinhKhuyenMai(maKM.trim());
                        km.setTenChuongTrinh(r.getString("TenKM"));
                        km.setLoaiKhuyenMai(r.getString("LoaiKM"));
                        km.setGiaTriGiam(r.getDouble("GiaTriKM"));
                        Date bd = r.getDate("KMBatDau");
                        Date kt = r.getDate("KMKetThuc");
                        if (bd != null) km.setNgayBatDau(bd.toLocalDate());
                        if (kt != null) km.setNgayKetThuc(kt.toLocalDate());
                        km.setTrangThai(r.getString("TrangThaiKM"));
                        km.setDonToiThieu(r.getDouble("KMDonToiThieu"));
                        double giamToiDa = r.getDouble("KMGiamToiDa");
                        km.setGiamToiDa(r.wasNull() ? null : Double.valueOf(giamToiDa));
                        km.setMaSanPhamTang(r.getString("KMMaSPTang"));
                        km.setSoLuongTang(r.getInt("KMSoLuongTang"));
                        hoaDon.setKhuyenMai(km);
                    }
                    ds.add(hoaDon);
                }
            }
        }
        return ds;
    }

    public List<Object[]> topSanPhamBanChay(int gioiHan) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        if (gioiHan <= 0) {
            return ds;
        }
        Connection con = ConnectDB.getConnection();
        String sql =
                "SELECT TOP (?) s.*, "
                        + "COALESCE((SELECT SUM(ct.SoLuong) "
                        + "FROM dbo.ChiTietHoaDon ct "
                        + "JOIN dbo.HoaDon h ON h.MaHoaDon = ct.MaHoaDon "
                        + "WHERE ct.MaSanPham = s.MaSanPham "
                        + "AND ct.LaQuaTang = 0 "
                        + "AND h.TrangThaiThanhToan = N'Đã thanh toán'), 0) AS TongDaBan "
                        + "FROM dbo.SanPham s "
                        + "WHERE s.TrangThai = N'Đang bán' AND s.SoLuongTon > 0 "
                        + "ORDER BY TongDaBan DESC, s.SoLuongTon DESC, s.MaSanPham ASC";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, gioiHan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SanPham sp = SanPham_DAO.docSanPham(rs);
                    int tongDaBan = rs.getInt("TongDaBan");
                    ds.add(new Object[] {sp, Integer.valueOf(tongDaBan)});
                }
            }
        }
        return ds;
    }

    private void kiemTraKhach(Connection con, HoaDon h, List<ChiTietHoaDon> ds)
            throws SQLException {
        if (h.getDiemSuDung() < 0) {
            throw new SQLException("Điểm sử dụng không được âm.");
        }
        int soDu = 0;
        if (h.getKhachHang() != null) {
            String sql =
                    "SELECT DiemTichLuy FROM dbo.KhachHang WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaKhachHang=?";
            String ketQua3 = null;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, h.getKhachHang().getMaKhachHang());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ketQua3 = rs.getString(1);
                    }
                }
            }
            if (ketQua3 == null) {
                throw new SQLException("Khách hàng không tồn tại.");
            }
            soDu = Integer.parseInt(ketQua3);
        }
        if (h.getDiemSuDung() > h.getDiemSuDungToiDa(ds, soDu)) {
            throw new SQLException("Điểm vượt số dư hoặc mức giảm 50% trước VAT.");
        }
        if (!Double.isFinite(h.getThueSuatVAT())
                || h.getThueSuatVAT() < 0
                || h.getThueSuatVAT() >= 1) {
            throw new SQLException("Thuế suất VAT không hợp lệ.");
        }
    }

    private void kiemTraKhuyenMaiCapDon(
            Connection con, HoaDon h, List<ChiTietHoaDon> ds, boolean luu) throws SQLException {
        List<ChiTietHoaDon> dongMua = new ArrayList<>();
        List<ChiTietHoaDon> dongQuaTang = new ArrayList<>();
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            if (d.isLaQuaTang()) {
                dongQuaTang.add(d);
            } else {
                dongMua.add(d);
            }
        }
        if (dongMua.isEmpty()) {
            throw new SQLException("Hóa đơn phải có ít nhất 1 sản phẩm mua thường.");
        }

        ChuongTrinhKhuyenMai kmChon = h.getKhuyenMai();
        if (kmChon == null
                || kmChon.getMaKhuyenMai() == null
                || kmChon.getMaKhuyenMai().trim().isEmpty()) {
            if (!dongQuaTang.isEmpty()) {
                throw new SQLException(
                        "Không được có dòng quà tặng khi hóa đơn không áp dụng khuyến mãi Mua tặng.");
            }
            if (!luu && InHoaDon.soSanhTien(h.getSoTienGiamKM(), 0.0) != 0) {
                throw new SQLException(
                        "Thông tin khuyến mãi hóa đơn không khớp. Mở lại và lưu đơn trước khi thanh toán.");
            }
            h.setKhuyenMai(null);
            h.setSoTienGiamKM(0.0);
            return;
        }

        ChuongTrinhKhuyenMai kmDB =
                ChuongTrinhKhuyenMai_DAO.tim(con, kmChon.getMaKhuyenMai().trim());
        if (kmDB == null || !kmDB.duDieuKienApDung(dongMua, LocalDate.now())) {
            throw new SQLException(
                    "Chương trình khuyến mãi hết hiệu lực hoặc giỏ hàng chưa đủ điều kiện áp dụng.");
        }

        if (ChuongTrinhKhuyenMai.MUA_TANG.equals(kmDB.getLoaiKhuyenMai())) {
            String maSPTang = kmDB.getMaSanPhamTang();
            int slTang = kmDB.getSoLuongTang();
            if (dongQuaTang.size() != 1) {
                throw new SQLException(
                        "Khuyến mãi Mua tặng yêu cầu đúng 1 dòng sản phẩm quà tặng kèm ("
                                + maSPTang
                                + ").");
            }
            ChiTietHoaDon qt = dongQuaTang.get(0);
            if (qt.getSanPham() == null
                    || !maSPTang.equalsIgnoreCase(qt.getSanPham().getMaSanPham())
                    || qt.getSoLuong() != slTang) {
                throw new SQLException(
                        "Dòng quà tặng không khớp chương trình khuyến mãi ("
                                + slTang
                                + " × "
                                + maSPTang
                                + ").");
            }
            qt.setDonGia(0.0);
            if (!luu && InHoaDon.soSanhTien(h.getSoTienGiamKM(), 0.0) != 0) {
                throw new SQLException(
                        "Mức giảm khuyến mãi đã thay đổi. Mở lại và lưu đơn trước khi thanh toán.");
            }
            h.setKhuyenMai(kmDB);
            h.setSoTienGiamKM(0.0);
        } else {
            if (!dongQuaTang.isEmpty()) {
                throw new SQLException(
                        "Chương trình giảm giá không được kèm dòng sản phẩm quà tặng 0 đ.");
            }
            double giamTinhLai = kmDB.tinhSoTienGiam(dongMua);
            if (luu) {
                h.setKhuyenMai(kmDB);
                h.setSoTienGiamKM(giamTinhLai);
            } else {
                if (InHoaDon.soSanhTien(h.getSoTienGiamKM(), giamTinhLai) != 0) {
                    throw new SQLException(
                            "Mức giảm khuyến mãi đã đổi. Lưu lại đơn trước khi thanh toán.");
                }
                h.setKhuyenMai(kmDB);
            }
        }
    }

    private void kiemTraDong(
            Connection con, List<ChiTietHoaDon> ds, boolean luu, String maHoaDonHienTai)
            throws SQLException {
        if (ds == null || ds.isEmpty()) {
            throw new SQLException("Hóa đơn phải có sản phẩm.");
        }
        // Sắp xếp dòng mua thường trước dòng quà tặng, sau đó theo mã SP.
        for (int i = 0; i < ds.size() - 1; i++) {
            for (int j = i + 1; j < ds.size(); j++) {
                ChiTietHoaDon a = ds.get(i);
                ChiTietHoaDon b = ds.get(j);
                int cmpQT = Boolean.compare(a.isLaQuaTang(), b.isLaQuaTang());
                String maA = a.getSanPham().getMaSanPham();
                String maB = b.getSanPham().getMaSanPham();
                if (cmpQT > 0 || (cmpQT == 0 && maA.compareTo(maB) > 0)) {
                    ds.set(i, b);
                    ds.set(j, a);
                }
            }
        }

        List<String> khoaDong = new ArrayList<>();
        List<Object[]> tongSoLuongTheoSP = new ArrayList<>();
        List<String> tatCaSerial = new ArrayList<>();

        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            if (d.getSanPham() == null || d.getSanPham().getMaSanPham() == null) {
                throw new SQLException("Dòng hàng thiếu mã sản phẩm.");
            }
            String ma = d.getSanPham().getMaSanPham().trim();
            String khoa = ma + "|" + (d.isLaQuaTang() ? "1" : "0");
            if (khoaDong.contains(khoa) || d.getSoLuong() <= 0) {
                throw new SQLException("Mỗi loại dòng sản phẩm một dòng, số lượng phải > 0.");
            }
            khoaDong.add(khoa);

            String sqlKhoaSP =
                    "SELECT MaSanPham FROM dbo.SanPham WITH (UPDLOCK,HOLDLOCK) WHERE MaSanPham=?";
            try (PreparedStatement stmt = con.prepareStatement(sqlKhoaSP)) {
                stmt.setString(1, ma);
                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                }
            }
            SanPham sp = SanPham_DAO.tim(con, ma);
            if (sp == null || !"Đang bán".equals(sp.getTrangThai())) {
                throw new SQLException("Sản phẩm không còn bán: " + ma);
            }
            d.setSanPham(sp);

            // Cộng dồn số lượng cùng 1 MaSanPham (gồm cả mua thường + quà tặng) để kiểm tra tồn kho.
            int tongCungSP = d.getSoLuong();
            boolean daCoSP = false;
            for (int k = 0; k < tongSoLuongTheoSP.size(); k++) {
                Object[] muc = tongSoLuongTheoSP.get(k);
                if (ma.equals(muc[0])) {
                    tongCungSP = ((Number) muc[1]).intValue() + d.getSoLuong();
                    muc[1] = Integer.valueOf(tongCungSP);
                    daCoSP = true;
                    break;
                }
            }
            if (!daCoSP) {
                tongSoLuongTheoSP.add(new Object[] {ma, Integer.valueOf(tongCungSP)});
            }
            if (tongCungSP > sp.getSoLuongTon()) {
                throw new SQLException(
                        "Không đủ tồn kho cho sản phẩm "
                                + sp.getTenSanPham()
                                + " (cần "
                                + tongCungSP
                                + ", tồn "
                                + sp.getSoLuongTon()
                                + ").");
            }

            if (d.isLaQuaTang()) {
                if (luu) {
                    d.setDonGia(0.0);
                } else if (InHoaDon.soSanhTien(d.getDonGia(), 0.0) != 0) {
                    throw new SQLException("Đơn giá dòng quà tặng phải bằng 0.");
                }
            } else {
                if (luu) {
                    d.setDonGia(sp.getDonGiaBan());
                } else if (InHoaDon.soSanhTien(d.getDonGia(), sp.getDonGiaBan()) != 0) {
                    throw new SQLException(
                            "Giá sản phẩm đã thay đổi. Mở lại đơn, lưu lại trước khi thanh toán.");
                }
            }

            // Kiểm tra Serial/IMEI
            if (!sp.isQuanLySerial()) {
                d.setDanhSachSerial(null);
            } else {
                List<String> dsSerialDong = d.tachDanhSachSerial();
                if (!luu) {
                    // Khi Thanh toán bắt buộc đủ soLuong mã Serial
                    if (dsSerialDong.size() != d.getSoLuong()) {
                        throw new SQLException(
                                "Sản phẩm "
                                        + sp.getTenSanPham()
                                        + " yêu cầu đủ "
                                        + d.getSoLuong()
                                        + " mã Serial/IMEI trước khi thanh toán.");
                    }
                } else if (!dsSerialDong.isEmpty() && dsSerialDong.size() != d.getSoLuong()) {
                    throw new SQLException(
                            "Số lượng Serial của "
                                    + sp.getTenSanPham()
                                    + " ("
                                    + dsSerialDong.size()
                                    + ") phải khớp số lượng dòng ("
                                    + d.getSoLuong()
                                    + ").");
                }
                for (int sIdx = 0; sIdx < dsSerialDong.size(); sIdx++) {
                    String soSr = dsSerialDong.get(sIdx);
                    for (int tIdx = 0; tIdx < tatCaSerial.size(); tIdx++) {
                        if (tatCaSerial.get(tIdx).equalsIgnoreCase(soSr)) {
                            throw new SQLException("Trùng mã Serial trong hóa đơn: " + soSr);
                        }
                    }
                    tatCaSerial.add(soSr);
                    SanPhamSerial srDB = serialDao.timTheoSerial(con, soSr);
                    if (srDB == null) {
                        throw new SQLException("Không tìm thấy mã Serial trong kho: " + soSr);
                    }
                    if (!ma.equalsIgnoreCase(srDB.getSanPham().getMaSanPham())) {
                        throw new SQLException(
                                "Serial "
                                        + soSr
                                        + " không thuộc sản phẩm "
                                        + sp.getTenSanPham()
                                        + ".");
                    }
                    boolean hopLeTrangThai =
                            "Trong kho".equals(srDB.getTrangThai())
                                    || ("Giữ đơn nháp".equals(srDB.getTrangThai())
                                            && maHoaDonHienTai != null
                                            && maHoaDonHienTai.equals(srDB.getMaHoaDonHienTai()));
                    if (!hopLeTrangThai) {
                        throw new SQLException(
                                "Serial "
                                        + soSr
                                        + " không khả dụng ("
                                        + srDB.getTrangThai()
                                        + ").");
                    }
                }
                d.setDanhSachSerial(SanPhamSerial_DAO.gopChuoiSerial(dsSerialDong));
            }
        }
    }

    private void traSerialDonNhapVeKho(Connection con, String maHoaDon) throws SQLException {
        if (maHoaDon == null || maHoaDon.trim().isEmpty()) {
            return;
        }
        List<String> dsSerialGiu = new ArrayList<>();
        String sql =
                "SELECT SoSerial FROM dbo.SanPhamSerial WITH (UPDLOCK, HOLDLOCK) "
                        + "WHERE MaHoaDonHienTai = ? AND TrangThai = N'Giữ đơn nháp'";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maHoaDon.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    dsSerialGiu.add(rs.getString("SoSerial"));
                }
            }
        }
        if (!dsSerialGiu.isEmpty()) {
            serialDao.capNhatTrangThaiBan(con, dsSerialGiu, maHoaDon.trim(), "Trong kho");
        }
    }

    public String luuNhap(HoaDon h, List<ChiTietHoaDon> ds, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String pc = new PhanCongCa_DAO().layMaCaDangMo(con, tk);
            boolean laDonMoi = (h.getMaHoaDon() == null || h.getMaHoaDon().trim().isEmpty());

            if (!laDonMoi) {
                HoaDon cu = tim(con, h.getMaHoaDon(), true);
                if (cu == null || !"Chưa thanh toán".equals(cu.getTrangThaiThanhToan())) {
                    throw new SQLException("Chỉ sửa đơn chưa thanh toán.");
                }
                if (!cu.getNhanVien().getMaNhanVien().equals(tk.getNhanVien().getMaNhanVien())) {
                    throw new SQLException("Chỉ sửa đơn do mình lập.");
                }
                // Trả các Serial đang giữ của đơn nháp cũ về Trong kho trước khi kiểm tra và giữ lại
                traSerialDonNhapVeKho(con, h.getMaHoaDon());
            }

            kiemTraDong(con, ds, true, laDonMoi ? null : h.getMaHoaDon());
            kiemTraKhuyenMaiCapDon(con, h, ds, true);
            kiemTraKhach(con, h, ds);

            String maKM = h.getKhuyenMai() == null ? null : h.getKhuyenMai().getMaKhuyenMai();
            double soTienGiamKM = h.getSoTienGiamKM();

            if (laDonMoi) {
                String sqlCa = "SELECT MaCa FROM dbo.PhanCongCa WHERE MaPhanCong=?";
                String maCa = null;
                try (PreparedStatement stmt = con.prepareStatement(sqlCa)) {
                    stmt.setString(1, pc);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            maCa = rs.getString(1);
                        }
                    }
                }
                String prefix =
                        "HD" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + maCa;
                String sqlMax =
                        "SELECT MAX(MaHoaDon) FROM dbo.HoaDon WITH (UPDLOCK,HOLDLOCK) WHERE"
                                + " MaHoaDon LIKE ?";
                String max = null;
                try (PreparedStatement stmtMax = con.prepareStatement(sqlMax)) {
                    stmtMax.setString(1, prefix + "%");
                    try (ResultSet rsMax = stmtMax.executeQuery()) {
                        if (rsMax.next()) {
                            max = rsMax.getString(1);
                        }
                    }
                }
                int stt = max == null ? 1 : Integer.parseInt(max.substring(14)) + 1;
                if (stt > 999) {
                    throw new SQLException("Ca đã đủ 999 hóa đơn trong ngày.");
                }
                String id = prefix + String.format("%03d", stt);
                String sqlInsert =
                        "INSERT INTO dbo.HoaDon("
                                + "MaHoaDon,MaKhachHang,MaNhanVien,NgayLap,ThueSuatVAT,"
                                + "MaPhanCong,DiemSuDung,MaKhuyenMai,SoTienGiamKM"
                                + ") VALUES(?,?,?,SYSDATETIME(),?,?,?,?,?)";
                try (PreparedStatement stmtIns = con.prepareStatement(sqlInsert)) {
                    stmtIns.setString(1, id);
                    if (h.getKhachHang() == null) {
                        stmtIns.setNull(2, Types.VARCHAR);
                    } else {
                        stmtIns.setString(2, h.getKhachHang().getMaKhachHang());
                    }
                    stmtIns.setString(3, tk.getNhanVien().getMaNhanVien());
                    stmtIns.setDouble(4, h.getThueSuatVAT());
                    stmtIns.setString(5, pc);
                    stmtIns.setInt(6, h.getDiemSuDung());
                    if (maKM == null) {
                        stmtIns.setNull(7, Types.VARCHAR);
                    } else {
                        stmtIns.setString(7, maKM);
                    }
                    stmtIns.setDouble(8, soTienGiamKM);
                    stmtIns.executeUpdate();
                }
                h.setMaHoaDon(id);
            } else {
                String sqlUpdate =
                        "UPDATE dbo.HoaDon SET "
                                + "MaKhachHang=?,ThueSuatVAT=?,MaPhanCong=?,DiemSuDung=?,"
                                + "MaKhuyenMai=?,SoTienGiamKM=? "
                                + "WHERE MaHoaDon=?";
                try (PreparedStatement stmtUpd = con.prepareStatement(sqlUpdate)) {
                    if (h.getKhachHang() == null) {
                        stmtUpd.setNull(1, Types.VARCHAR);
                    } else {
                        stmtUpd.setString(1, h.getKhachHang().getMaKhachHang());
                    }
                    stmtUpd.setDouble(2, h.getThueSuatVAT());
                    stmtUpd.setString(3, pc);
                    stmtUpd.setInt(4, h.getDiemSuDung());
                    if (maKM == null) {
                        stmtUpd.setNull(5, Types.VARCHAR);
                    } else {
                        stmtUpd.setString(5, maKM);
                    }
                    stmtUpd.setDouble(6, soTienGiamKM);
                    stmtUpd.setString(7, h.getMaHoaDon());
                    stmtUpd.executeUpdate();
                }
                String sqlDelCT = "DELETE FROM dbo.ChiTietHoaDon WHERE MaHoaDon=?";
                try (PreparedStatement stmtDel = con.prepareStatement(sqlDelCT)) {
                    stmtDel.setString(1, h.getMaHoaDon());
                    stmtDel.executeUpdate();
                }
            }

            ct.ghi(con, h, ds);

            // Giữ các Serial đã chọn cho đơn nháp này
            for (int i = 0; i < ds.size(); i++) {
                ChiTietHoaDon d = ds.get(i);
                if (d.getSanPham().isQuanLySerial()) {
                    List<String> dsSr = d.tachDanhSachSerial();
                    if (!dsSr.isEmpty()) {
                        serialDao.capNhatTrangThaiBan(
                                con, dsSr, h.getMaHoaDon(), "Giữ đơn nháp");
                    }
                }
            }

            con.commit();
            return h.getMaHoaDon();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public double thanhToan(
            String ma, String hinhThuc, double tienNhan, boolean xacNhanQR, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            HoaDon h = tim(con, ma, true);
            if (h == null || !"Chưa thanh toán".equals(h.getTrangThaiThanhToan())) {
                throw new SQLException("Hóa đơn đã thanh toán, đã hủy hoặc không tồn tại.");
            }
            if (!h.getNhanVien().getMaNhanVien().equals(tk.getNhanVien().getMaNhanVien())) {
                throw new SQLException("Chỉ thanh toán đơn của mình.");
            }
            String pc = new PhanCongCa_DAO().layMaCaDangMo(con, tk);
            if (!pc.equals(h.getPhanCongCa().getMaPhanCong())) {
                throw new SQLException(
                        "Đơn không thuộc ca hiện tại. Mở lại và lưu đơn vào ca này.");
            }
            List<ChiTietHoaDon> ds = ct.getTheoHoaDon(con, ma);
            kiemTraDong(con, ds, false, ma);
            kiemTraKhuyenMaiCapDon(con, h, ds, false);
            kiemTraKhach(con, h, ds);

            double total = h.getTongThanhToan(ds);
            if (!"Tiền mặt".equals(hinhThuc) && !"Chuyển khoản QR".equals(hinhThuc)) {
                throw new SQLException("Hình thức không hợp lệ.");
            }
            if ("Tiền mặt".equals(hinhThuc)) {
                if (!Double.isFinite(tienNhan) || InHoaDon.soSanhTien(tienNhan, total) < 0) {
                    throw new SQLException("Tiền khách đưa chưa đủ.");
                }
            } else {
                if (!xacNhanQR) {
                    throw new SQLException("Chưa xác nhận tiền chuyển khoản đã vào.");
                }
                InHoaDon.kiemTraCauHinhQR();
                if (!Double.isFinite(total)
                        || total <= 0
                        || total != Math.rint(total)
                        || total > 9999999999999.0) {
                    throw new SQLException("QR cần số tiền nguyên VND dương, tối đa 13 chữ số.");
                }
            }

            // Chốt trạng thái Đã bán cho Serial và trừ tồn kho cho cả dòng mua lẫn dòng quà tặng
            for (int i = 0; i < ds.size(); i++) {
                ChiTietHoaDon d = ds.get(i);
                if (d.getSanPham().isQuanLySerial()) {
                    serialDao.capNhatTrangThaiBan(con, d.tachDanhSachSerial(), ma, "Đã bán");
                }
                SanPham_DAO.doiTon(con, d.getSanPham().getMaSanPham(), -d.getSoLuong());
            }

            if (h.getKhachHang() != null) {
                KhachHang_DAO.doiDiem(
                        con,
                        h.getKhachHang().getMaKhachHang(),
                        h.getDiemDuocCong(ds) - h.getDiemSuDung());
            }

            String sql =
                    "UPDATE dbo.HoaDon SET TrangThaiThanhToan=N'Đã thanh toán',HinhThucThanhToan=?"
                            + " WHERE MaHoaDon=? AND TrangThaiThanhToan=N'Chưa thanh toán'";
            int ketQua3;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, hinhThuc);
                stmt.setString(2, ma);
                ketQua3 = stmt.executeUpdate();
            }
            if (ketQua3 != 1) {
                throw new SQLException("Trạng thái đơn đã thay đổi.");
            }
            con.commit();
            return "Tiền mặt".equals(hinhThuc) ? h.getTienThua(ds, tienNhan) : 0.0;
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(tuDongCommitCu);
            con.setTransactionIsolation(mucCoLapCu);
        }
    }

    public void huy(String ma, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            HoaDon h = tim(con, ma, true);
            if (h == null || !"Chưa thanh toán".equals(h.getTrangThaiThanhToan())) {
                throw new SQLException("Chỉ hủy hóa đơn chưa thanh toán.");
            }
            if (!"ADMIN".equals(tk.getQuyen())
                    && !h.getNhanVien()
                            .getMaNhanVien()
                            .equals(tk.getNhanVien().getMaNhanVien())) {
                throw new SQLException("Không được hủy đơn của người khác.");
            }
            // Trả toàn bộ Serial đang Giữ đơn nháp của hóa đơn về Trong kho
            traSerialDonNhapVeKho(con, ma);

            String sql = "UPDATE dbo.HoaDon SET TrangThaiThanhToan=N'Đã hủy' WHERE MaHoaDon=?";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, ma);
                stmt.executeUpdate();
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
}
