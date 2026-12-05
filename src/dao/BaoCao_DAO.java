package dao;

import connectDB.ConnectDB;

import entity.ChiTietDoiTra;
import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.PhieuDoiTra;
import entity.SanPham;
import entity.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class BaoCao_DAO {

    /** Ngày báo cáo là ngày của ca thu/hoàn, giữ nguyên quy tắc kế toán theo ca của hệ thống. */
    public List<Object[]> doanhThu(LocalDate tu, LocalDate den, TaiKhoan tk) throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        return docDoanhThu(ConnectDB.getConnection(), tu, den, null);
    }

    // DAO lọc chứng từ; mỗi hóa đơn tự tính tiền bằng entity.
    static List<Object[]> docDoanhThu(Connection con, LocalDate tu, LocalDate den, String nv)
            throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        List<Object[]> hoaDon = new ArrayList<>();
        String sql =
                "SELECT h.MaHoaDon,ca.Ngay,h.HinhThucThanhToan FROM dbo.HoaDon h"
                        + " JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong"
                        + " WHERE h.TrangThaiThanhToan=N'Đã thanh toán' AND ca.Ngay>=? AND ca.Ngay<=?"
                        + (nv == null ? "" : " AND h.MaNhanVien=?");
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(tu));
            stmt.setDate(2, java.sql.Date.valueOf(den));
            if (nv != null) stmt.setString(3, nv);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hoaDon.add(new Object[] {rs.getString(1), rs.getDate(2), rs.getString(3)});
                }
            }
        }
        for (int i = 0; i < hoaDon.size(); i++) {
            Object[] x = hoaDon.get(i);
            String ma = (String) x[0];
            HoaDon h = HoaDon_DAO.tim(con, ma, false);
            double tien = h.getTongThanhToan(new ChiTietHoaDon_DAO().getTheoHoaDon(con, ma));
            Object[] r = dong(ds, x[1], x[2]);
            r[2] = ((Number) r[2]).intValue() + 1;
            r[3] = HoaDon.lamTronTien(((Number) r[3]).doubleValue() + tien);
        }
        List<Object[]> phieuHoan = new ArrayList<>();
        sql =
                "SELECT p.MaPhieuDoiTra,ca.Ngay,h.HinhThucThanhToan FROM dbo.PhieuDoiTra p"
                        + " JOIN dbo.HoaDon h ON h.MaHoaDon=p.MaHoaDonGoc"
                        + " JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                        + " WHERE p.TrangThai=N'Hoàn tất' AND ca.Ngay>=? AND ca.Ngay<=?"
                        + (nv == null ? "" : " AND ca.MaNhanVien=?");
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(tu));
            stmt.setDate(2, java.sql.Date.valueOf(den));
            if (nv != null) stmt.setString(3, nv);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    phieuHoan.add(new Object[] {rs.getString(1), rs.getDate(2), rs.getString(3)});
                }
            }
        }
        for (int i = 0; i < phieuHoan.size(); i++) {
            Object[] p = phieuHoan.get(i);
            Object[] r = dong(ds, p[1], p[2]);
            double tien = new ChiTietDoiTra_DAO().getTongTienHoan(con, (String) p[0]);
            r[4] = HoaDon.lamTronTien(((Number) r[4]).doubleValue() + tien);
        }
        for (int i = 0; i < ds.size(); i++) {
            Object[] r = ds.get(i);
            r[5] =
                    HoaDon.lamTronTien(
                            ((Number) r[3]).doubleValue() - ((Number) r[4]).doubleValue());
        }
        ds.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        String ka = String.valueOf(a[0]) + "|" + String.valueOf(a[1]);
                        String kb = String.valueOf(b[0]) + "|" + String.valueOf(b[1]);
                        return ka.compareTo(kb);
                    }
                });
        return ds;
    }

    private static Object[] dong(List<Object[]> ds, Object ngay, Object hinhThuc) {
        for (int i = 0; i < ds.size(); i++) {
            Object[] r = ds.get(i);
            if (Objects.equals(r[0], ngay) && Objects.equals(r[1], hinhThuc)) return r;
        }
        Object[] r = {ngay, hinhThuc, 0, 0.0, 0.0, 0.0};
        ds.add(r);
        return r;
    }

    public List<Object[]> sanPham(LocalDate tu, LocalDate den, TaiKhoan tk) throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        Connection con = ConnectDB.getConnection();
        List<ChiTietHoaDon> ban = new ArrayList<>();
        String sql =
                "SELECT d.MaHoaDon,d.MaSanPham,d.SoLuong FROM dbo.ChiTietHoaDon d"
                        + " JOIN dbo.HoaDon h ON h.MaHoaDon=d.MaHoaDon"
                        + " JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong"
                        + " WHERE h.TrangThaiThanhToan=N'Đã thanh toán' AND ca.Ngay>=? AND ca.Ngay<=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(tu));
            stmt.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    HoaDon h = new HoaDon(rs.getString(1));
                    h.setTrangThaiThanhToan("Đã thanh toán");
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setHoaDon(h);
                    d.setSanPham(new SanPham(rs.getString(2)));
                    d.setSoLuong(rs.getInt(3));
                    ban.add(d);
                }
            }
        }
        List<ChiTietDoiTra> tra = new ArrayList<>();
        sql =
                "SELECT d.MaPhieuDoiTra,d.MaHoaDon,d.MaSanPham,d.SoLuongTra FROM dbo.ChiTietDoiTra d"
                        + " JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra=d.MaPhieuDoiTra"
                        + " JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                        + " WHERE p.TrangThai=N'Hoàn tất' AND ca.Ngay>=? AND ca.Ngay<=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(tu));
            stmt.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PhieuDoiTra p = new PhieuDoiTra(rs.getString(1));
                    p.setTrangThai("Hoàn tất");
                    ChiTietHoaDon g = new ChiTietHoaDon(new HoaDon(rs.getString(2)));
                    g.setSanPham(new SanPham(rs.getString(3)));
                    ChiTietDoiTra d = new ChiTietDoiTra(p);
                    d.setChiTietHoaDon(g);
                    d.setSoLuongTra(rs.getInt(4));
                    tra.add(d);
                }
            }
        }
        List<Object[]> ds = new ArrayList<>();
        List<SanPham> tatCaSP = new SanPham_DAO().getAllSanPham();
        for (int i = 0; i < tatCaSP.size(); i++) {
            SanPham s = tatCaSP.get(i);
            ds.add(
                    new Object[] {
                        s.getMaSanPham(),
                        s.getTenSanPham(),
                        s.getSoLuongTon(),
                        s.getSoLuongDaBan(ban),
                        s.getSoLuongDaTra(tra),
                        s.getCanhBaoTonKho()
                    });
        }
        ds.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        int slB = ((Number) b[3]).intValue();
                        int slA = ((Number) a[3]).intValue();
                        if (slB != slA) return Integer.compare(slB, slA);
                        return String.valueOf(a[0]).compareTo(String.valueOf(b[0]));
                    }
                });
        return ds;
    }

    /**
     * Phân tích chi tiết Sản phẩm, Doanh thu hàng, Lợi nhuận gộp ước tính và Vòng quay tồn (DOI).
     * Mỗi phần tử Object[13]:
     * [0: maSP, 1: tenSP, 2: loaiHang, 3: thuongHieu, 4: soLuongTon,
     *  5: slBanMua, 6: slTra, 7: doanhThuThuanSP, 8: giaVonSP, 9: loiNhuanGop,
     *  10: soNgayTon, 11: doiNgay, 12: danhGiaTon].
     */
    public List<Object[]> chiTietSanPhamVaLoiNhuan(
            LocalDate tu, LocalDate den, String loaiLoc, String hangLoc, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        Connection con = ConnectDB.getConnection();
        long soNgayKy = Dashboard_DAO.tinhSoNgayTrongKy(tu, den);
        LocalDate homNay = LocalDate.now();

        boolean tatCaLoai =
                loaiLoc == null
                        || loaiLoc.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(loaiLoc.trim());
        boolean tatCaHang =
                hangLoc == null
                        || hangLoc.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(hangLoc.trim());

        List<SanPham> tatCaSP = new SanPham_DAO().getAllSanPham();

        // Đọc chi tiết bán trong kỳ: [maSP, soLuong, donGia, laQuaTang]
        List<Object[]> dongBan = new ArrayList<>();
        String sqlBan =
                "SELECT d.MaSanPham, d.SoLuong, d.DonGia, d.LaQuaTang "
                        + "FROM dbo.ChiTietHoaDon d "
                        + "JOIN dbo.HoaDon h ON h.MaHoaDon = d.MaHoaDon "
                        + "JOIN dbo.PhanCongCa ca ON ca.MaPhanCong = h.MaPhanCong "
                        + "WHERE h.TrangThaiThanhToan = N'Đã thanh toán' "
                        + "AND ca.Ngay >= ? AND ca.Ngay <= ?";
        try (PreparedStatement st = con.prepareStatement(sqlBan)) {
            st.setDate(1, java.sql.Date.valueOf(tu));
            st.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    dongBan.add(
                            new Object[] {
                                rs.getString(1),
                                Integer.valueOf(rs.getInt(2)),
                                Double.valueOf(rs.getDouble(3)),
                                Boolean.valueOf(rs.getBoolean(4))
                            });
                }
            }
        }

        // Đọc chi tiết hoàn trả trong kỳ: [maSP, soLuongTra, donGiaGoc, laQuaTang, loaiTinhTrang]
        List<Object[]> dongTra = new ArrayList<>();
        String sqlTra =
                "SELECT d.MaSanPham, d.SoLuongTra, ct.DonGia, d.LaQuaTang, d.LoaiTinhTrang "
                        + "FROM dbo.ChiTietDoiTra d "
                        + "JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra = d.MaPhieuDoiTra "
                        + "JOIN dbo.PhanCongCa ca ON ca.MaPhanCong = p.MaPhanCongHoanTien "
                        + "JOIN dbo.ChiTietHoaDon ct ON ct.MaHoaDon = d.MaHoaDon "
                        + "  AND ct.MaSanPham = d.MaSanPham AND ct.LaQuaTang = d.LaQuaTang "
                        + "WHERE p.TrangThai = N'Hoàn tất' AND ca.Ngay >= ? AND ca.Ngay <= ?";
        try (PreparedStatement st = con.prepareStatement(sqlTra)) {
            st.setDate(1, java.sql.Date.valueOf(tu));
            st.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    dongTra.add(
                            new Object[] {
                                rs.getString(1),
                                Integer.valueOf(rs.getInt(2)),
                                Double.valueOf(rs.getDouble(3)),
                                Boolean.valueOf(rs.getBoolean(4)),
                                rs.getString(5)
                            });
                }
            }
        }

        List<Object[]> kq = new ArrayList<>();
        for (int i = 0; i < tatCaSP.size(); i++) {
            SanPham sp = tatCaSP.get(i);
            if (!tatCaLoai && !loaiLoc.trim().equalsIgnoreCase(sp.getLoaiHang())) continue;
            if (!tatCaHang && !hangLoc.trim().equalsIgnoreCase(sp.getThuongHieu())) continue;

            int slBan = 0;
            int slTang = 0;
            double doanhThuSP = 0.0;
            for (int j = 0; j < dongBan.size(); j++) {
                Object[] b = dongBan.get(j);
                if (sp.getMaSanPham().equalsIgnoreCase((String) b[0])) {
                    int sl = ((Number) b[1]).intValue();
                    double dg = ((Number) b[2]).doubleValue();
                    boolean qt = ((Boolean) b[3]).booleanValue();
                    if (qt) {
                        slTang += sl;
                    } else {
                        slBan += sl;
                        doanhThuSP += sl * dg;
                    }
                }
            }

            int slTra = 0;
            int slTraNguyenVen = 0;
            double tienTruTra = 0.0;
            for (int j = 0; j < dongTra.size(); j++) {
                Object[] t = dongTra.get(j);
                if (sp.getMaSanPham().equalsIgnoreCase((String) t[0])) {
                    int sl = ((Number) t[1]).intValue();
                    double dg = ((Number) t[2]).doubleValue();
                    boolean qt = ((Boolean) t[3]).booleanValue();
                    String loaiTT = (String) t[4];
                    slTra += sl;
                    if ("Nguyên vẹn".equalsIgnoreCase(loaiTT == null ? "" : loaiTT.trim())) {
                        slTraNguyenVen += sl;
                    }
                    if (!qt) {
                        tienTruTra += sl * dg;
                    }
                }
            }

            double doanhThuThuan = HoaDon.lamTronTien(Math.max(0.0, doanhThuSP - tienTruTra));
            int slXuatKhoRong = Math.max(0, (slBan + slTang) - slTraNguyenVen);
            double giaVon = HoaDon.lamTronTien(slXuatKhoRong * sp.getGiaNhap());
            double loiNhuanGop = HoaDon.lamTronTien(doanhThuThuan - giaVon);

            int soNgayTon =
                    sp.getSoLuongTon() <= 0
                            ? 0
                            : Dashboard_DAO.tinhSoNgayTon(null, sp.getNgayNhapGanNhat(), homNay);
            int tongBanKy = slBan + slTang;
            double doi =
                    Dashboard_DAO.tinhDoiNgayDuKien(sp.getSoLuongTon(), tongBanKy, soNgayKy);
            String danhGia =
                    Dashboard_DAO.danhGiaTonKho(sp.getSoLuongTon(), tongBanKy, soNgayTon, doi);

            kq.add(
                    new Object[] {
                        sp.getMaSanPham(),
                        sp.getTenSanPham(),
                        sp.getLoaiHang(),
                        sp.getThuongHieu(),
                        Integer.valueOf(sp.getSoLuongTon()),
                        Integer.valueOf(tongBanKy),
                        Integer.valueOf(slTra),
                        Double.valueOf(doanhThuThuan),
                        Double.valueOf(giaVon),
                        Double.valueOf(loiNhuanGop),
                        Integer.valueOf(soNgayTon),
                        Double.valueOf(doi),
                        danhGia
                    });
        }

        kq.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        int cmpDt =
                                Double.compare(
                                        ((Number) b[7]).doubleValue(),
                                        ((Number) a[7]).doubleValue());
                        if (cmpDt != 0) return cmpDt;
                        return Integer.compare(
                                ((Number) b[10]).intValue(), ((Number) a[10]).intValue());
                    }
                });
        return kq;
    }

    /**
     * Hiệu suất bán hàng theo từng nhân viên trong kỳ [tu, den].
     * Mỗi phần tử Object[6]: [0: maNV, 1: hoTen, 2: soDonThu, 3: tienThu, 4: tienHoan, 5: thuThuan].
     */
    public List<Object[]> hieuSuatNhanVien(LocalDate tu, LocalDate den, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        Connection con = ConnectDB.getConnection();
        List<entity.NhanVien> dsNV = new NhanVien_DAO().getAllNhanVien();
        List<Object[]> kq = new ArrayList<>();

        for (int i = 0; i < dsNV.size(); i++) {
            entity.NhanVien nv = dsNV.get(i);
            List<Object[]> dongNV = docDoanhThu(con, tu, den, nv.getMaNhanVien());
            int soDon = 0;
            double thu = 0.0;
            double hoan = 0.0;
            for (int j = 0; j < dongNV.size(); j++) {
                Object[] r = dongNV.get(j);
                soDon += ((Number) r[2]).intValue();
                thu += ((Number) r[3]).doubleValue();
                hoan += ((Number) r[4]).doubleValue();
            }
            thu = HoaDon.lamTronTien(thu);
            hoan = HoaDon.lamTronTien(hoan);
            double thuan = HoaDon.lamTronTien(thu - hoan);
            if (soDon > 0 || hoan > 0 || !"Quản lý".equalsIgnoreCase(nv.getVaiTro())) {
                kq.add(
                        new Object[] {
                            nv.getMaNhanVien(),
                            nv.getHoTen(),
                            Integer.valueOf(soDon),
                            Double.valueOf(thu),
                            Double.valueOf(hoan),
                            Double.valueOf(thuan)
                        });
            }
        }
        kq.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        return Double.compare(
                                ((Number) b[5]).doubleValue(), ((Number) a[5]).doubleValue());
                    }
                });
        return kq;
    }
}
