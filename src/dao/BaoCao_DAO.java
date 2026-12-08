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

    private static List<String> maTrongKy(Connection con, String sql, LocalDate tu, LocalDate den) throws SQLException {
        List<String> ds = new ArrayList<>();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(tu));
            stmt.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) ds.add(rs.getString(1));
            }
        }
        return ds;
    }

    /** Ngày báo cáo là ngày của ca thu/hoàn, giữ nguyên quy tắc kế toán theo ca của hệ thống. */
    public List<Object[]> doanhThu(LocalDate tu, LocalDate den, TaiKhoan tk) throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, true);
        return docDoanhThu(ConnectDB.getConnection(), tu, den, null);
    }

    /** Báo cáo tiền thu & hoàn trả cá nhân của chính nhân viên đang đăng nhập. */
    public List<Object[]> doanhThuCaNhan(LocalDate tu, LocalDate den, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        String maNV = tk.getNhanVien().getMaNhanVien();
        return docDoanhThu(ConnectDB.getConnection(), tu, den, maNV);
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
                        + " WHERE p.TrangThai=N'Hoàn tất' AND p.ChoDoiSoatChi=0 AND ca.Ngay>=? AND ca.Ngay<=?"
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
                        + " JOIN dbo.HoaDon h ON h.MaHoaDon=d.MaHoaDon AND d.LaQuaTang=0"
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

    private static int timViTriSanPham(List<SanPham> ds, String maSP) {
        if (maSP == null) {
            return -1;
        }
        for (int i = 0; i < ds.size(); i++) {
            if (maSP.equalsIgnoreCase(ds.get(i).getMaSanPham())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Phân tích chi tiết Sản phẩm, Doanh thu hàng, Lợi nhuận gộp ước tính và Vòng quay tồn (DOI).
     * Mỗi phần tử Object[15]:
     * [0: maSP, 1: tenSP, 2: loaiHang, 3: thuongHieu, 4: soLuongTon,
     *  5: slBanMua, 6: slTra, 7: doanhThuThuanSP, 8: giaVonSP, 9: loiNhuanGop,
     *  10: soNgayTon, 11: doiNgay, 12: danhGiaTon, 13: slTang, 14: hoanThucTe].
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
        int tongSP = tatCaSP.size();

        // Doanh thu hàng và giá vốn chưa VAT. Đối chiếu tiền hoàn gồm VAT theo từng phiếu.
        double[] thuHang = new double[tongSP];
        double[] traHang = new double[tongSP];
        double[] hoanThucTe = new double[tongSP];
        double[] giaVonTheoSP = new double[tongSP];
        int[][] soLuong = new int[tongSP][3];

        String sqlBan = "SELECT h.MaHoaDon FROM dbo.HoaDon h JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong"
                + " WHERE h.TrangThaiThanhToan=N'Đã thanh toán' AND ca.Ngay BETWEEN ? AND ?";
        List<String> dsMaHD = maTrongKy(con, sqlBan, tu, den);
        for (int i = 0; i < dsMaHD.size(); i++) {
            String maHD = dsMaHD.get(i);
            List<ChiTietHoaDon> ds = new ChiTietHoaDon_DAO().getTheoHoaDon(con, maHD);
            if (ds.isEmpty()) continue;
            HoaDon hd = ds.get(0).getHoaDon();
            for (int j = 0; j < ds.size(); j++) {
                ChiTietHoaDon d = ds.get(j);
                int idx = timViTriSanPham(tatCaSP, d.getSanPham().getMaSanPham());
                if (idx < 0) continue;
                giaVonTheoSP[idx] += d.getGiaVonLucBan() * d.getSoLuong();
                soLuong[idx][d.isLaQuaTang() ? 1 : 0] += d.getSoLuong();
            }
            List<Object[]> phanBo = hd.phanBoTienThucTra(ds);
            for (int j = 0; j < phanBo.size(); j++) {
                Object[] dong = phanBo.get(j);
                int idx = timViTriSanPham(tatCaSP, (String) dong[0]);
                if (idx < 0) continue;
                double giaTri = ((Number) dong[1]).doubleValue() / (1 + hd.getThueSuatVAT());
                thuHang[idx] += giaTri;
            }
        }

        String sqlTra = "SELECT p.MaPhieuDoiTra FROM dbo.PhieuDoiTra p JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                + " WHERE p.TrangThai=N'Hoàn tất' AND ca.Ngay BETWEEN ? AND ?";
        ChiTietDoiTra_DAO traDAO = new ChiTietDoiTra_DAO();
        List<String> dsMaPhieu = maTrongKy(con, sqlTra, tu, den);
        for (int i = 0; i < dsMaPhieu.size(); i++) {
            String maPhieu = dsMaPhieu.get(i);
            List<ChiTietDoiTra> ds = traDAO.getTheoPhieu(con, maPhieu);
            if (ds.isEmpty()) continue;
            HoaDon hd = HoaDon_DAO.tim(con, ds.get(0).getChiTietHoaDon().getHoaDon().getMaHoaDon(), false);
            for (int j = 0; j < ds.size(); j++) {
                ChiTietDoiTra d = ds.get(j);
                int idx = timViTriSanPham(tatCaSP, d.getChiTietHoaDon().getSanPham().getMaSanPham());
                if (idx < 0) continue;
                soLuong[idx][2] += d.getSoLuongTra();
                if (d.isNguyenVen()) {
                    giaVonTheoSP[idx] -= d.getChiTietHoaDon().getGiaVonLucBan() * d.getSoLuongTra();
                }
            }
            List<Object[]> dsHoan = traDAO.getTienHoanTinhLai(con, maPhieu);
            for (int j = 0; j < dsHoan.size(); j++) {
                Object[] dong = dsHoan.get(j);
                int idx = timViTriSanPham(tatCaSP, (String) dong[0]);
                if (idx < 0) continue;
                double tien = ((Number) dong[1]).doubleValue();
                hoanThucTe[idx] += tien;
                traHang[idx] += tien / (1 + hd.getThueSuatVAT());
            }
        }

        List<Object[]> kq = new ArrayList<>();
        for (int i = 0; i < tatCaSP.size(); i++) {
            SanPham sp = tatCaSP.get(i);
            if (!tatCaLoai && !loaiLoc.trim().equalsIgnoreCase(sp.getLoaiHang())) continue;
            if (!tatCaHang && !hangLoc.trim().equalsIgnoreCase(sp.getThuongHieu())) continue;

            int slBan = soLuong[i][0];
            int slTang = soLuong[i][1];
            int slTra = soLuong[i][2];
            double doanhThuThuan = HoaDon.lamTronTien(thuHang[i] - traHang[i]);
            double giaVon = HoaDon.lamTronTien(giaVonTheoSP[i]);
            double loiNhuanGop = HoaDon.lamTronTien(doanhThuThuan - giaVon);

            int soNgayTon =
                    sp.getSoLuongTon() <= 0
                            ? 0
                            : Dashboard_DAO.tinhSoNgayTon(null, sp.getNgayNhapGanNhat(), homNay);
            int tongBanKy = slBan;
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
                        danhGia,
                        Integer.valueOf(slTang),
                        Double.valueOf(HoaDon.lamTronTien(hoanThucTe[i]))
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
     * Sản phẩm do chính nhân viên đang đăng nhập đã bán / xử lý trả trong kỳ [tu, den].
     * Tuyệt đối KHÔNG trả về giá vốn hay lợi nhuận gộp.
     * Mỗi phần tử Object[8]:
     * [0: maSP, 1: tenSP, 2: loaiHang, 3: slBan, 4: slTang, 5: slTra, 6: hoanThucTe, 7: doanhThuHang].
     */
    public List<Object[]> sanPhamCaNhan(
            LocalDate tu, LocalDate den, String loaiLoc, String hangLoc, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng ngày không hợp lệ.");
        }
        new TaiKhoan_DAO().kiemTraQuyen(tk, false);
        String maNV = tk.getNhanVien().getMaNhanVien();
        Connection con = ConnectDB.getConnection();

        boolean tatCaLoai =
                loaiLoc == null
                        || loaiLoc.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(loaiLoc.trim());
        boolean tatCaHang =
                hangLoc == null
                        || hangLoc.trim().isEmpty()
                        || "Tất cả".equalsIgnoreCase(hangLoc.trim());

        List<SanPham> tatCaSP = new SanPham_DAO().getAllSanPham();
        int tongSP = tatCaSP.size();
        double[] thuHang = new double[tongSP];
        double[] traHang = new double[tongSP];
        double[] hoanThucTe = new double[tongSP];
        int[][] soLuong = new int[tongSP][3];

        String sqlBan =
                "SELECT h.MaHoaDon FROM dbo.HoaDon h JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=h.MaPhanCong"
                        + " WHERE h.TrangThaiThanhToan=N'Đã thanh toán' AND h.MaNhanVien=?"
                        + " AND ca.Ngay BETWEEN ? AND ?";
        List<String> dsMaHD = new ArrayList<>();
        try (PreparedStatement stmt = con.prepareStatement(sqlBan)) {
            stmt.setString(1, maNV);
            stmt.setDate(2, java.sql.Date.valueOf(tu));
            stmt.setDate(3, java.sql.Date.valueOf(den));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) dsMaHD.add(rs.getString(1));
            }
        }
        for (int i = 0; i < dsMaHD.size(); i++) {
            List<ChiTietHoaDon> ds = new ChiTietHoaDon_DAO().getTheoHoaDon(con, dsMaHD.get(i));
            if (ds.isEmpty()) continue;
            HoaDon hd = ds.get(0).getHoaDon();
            for (int j = 0; j < ds.size(); j++) {
                ChiTietHoaDon d = ds.get(j);
                int idx = timViTriSanPham(tatCaSP, d.getSanPham().getMaSanPham());
                if (idx < 0) continue;
                soLuong[idx][d.isLaQuaTang() ? 1 : 0] += d.getSoLuong();
            }
            List<Object[]> phanBo = hd.phanBoTienThucTra(ds);
            for (int j = 0; j < phanBo.size(); j++) {
                Object[] dong = phanBo.get(j);
                int idx = timViTriSanPham(tatCaSP, (String) dong[0]);
                if (idx < 0) continue;
                thuHang[idx] += ((Number) dong[1]).doubleValue() / (1 + hd.getThueSuatVAT());
            }
        }

        String sqlTra =
                "SELECT p.MaPhieuDoiTra FROM dbo.PhieuDoiTra p JOIN dbo.PhanCongCa ca ON ca.MaPhanCong=p.MaPhanCongHoanTien"
                        + " WHERE p.TrangThai=N'Hoàn tất' AND p.ChoDoiSoatChi=0 AND ca.MaNhanVien=?"
                        + " AND ca.Ngay BETWEEN ? AND ?";
        List<String> dsMaPhieu = new ArrayList<>();
        try (PreparedStatement stmt = con.prepareStatement(sqlTra)) {
            stmt.setString(1, maNV);
            stmt.setDate(2, java.sql.Date.valueOf(tu));
            stmt.setDate(3, java.sql.Date.valueOf(den));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) dsMaPhieu.add(rs.getString(1));
            }
        }
        ChiTietDoiTra_DAO traDAO = new ChiTietDoiTra_DAO();
        for (int i = 0; i < dsMaPhieu.size(); i++) {
            String maPhieu = dsMaPhieu.get(i);
            List<ChiTietDoiTra> ds = traDAO.getTheoPhieu(con, maPhieu);
            if (ds.isEmpty()) continue;
            HoaDon hd = HoaDon_DAO.tim(con, ds.get(0).getChiTietHoaDon().getHoaDon().getMaHoaDon(), false);
            for (int j = 0; j < ds.size(); j++) {
                ChiTietDoiTra d = ds.get(j);
                int idx = timViTriSanPham(tatCaSP, d.getChiTietHoaDon().getSanPham().getMaSanPham());
                if (idx < 0) continue;
                soLuong[idx][2] += d.getSoLuongTra();
            }
            List<Object[]> dsHoan = traDAO.getTienHoanTinhLai(con, maPhieu);
            for (int j = 0; j < dsHoan.size(); j++) {
                Object[] dong = dsHoan.get(j);
                int idx = timViTriSanPham(tatCaSP, (String) dong[0]);
                if (idx < 0) continue;
                double tien = ((Number) dong[1]).doubleValue();
                hoanThucTe[idx] += tien;
                traHang[idx] += tien / (1 + hd.getThueSuatVAT());
            }
        }

        List<Object[]> kq = new ArrayList<>();
        for (int i = 0; i < tatCaSP.size(); i++) {
            SanPham sp = tatCaSP.get(i);
            if (!tatCaLoai && !loaiLoc.trim().equalsIgnoreCase(sp.getLoaiHang())) continue;
            if (!tatCaHang && !hangLoc.trim().equalsIgnoreCase(sp.getThuongHieu())) continue;
            int slBan = soLuong[i][0];
            int slTang = soLuong[i][1];
            int slTra = soLuong[i][2];
            if (slBan == 0 && slTang == 0 && slTra == 0) continue;
            double doanhThuThuan = HoaDon.lamTronTien(thuHang[i] - traHang[i]);
            kq.add(
                    new Object[] {
                        sp.getMaSanPham(),
                        sp.getTenSanPham(),
                        sp.getLoaiHang(),
                        Integer.valueOf(slBan),
                        Integer.valueOf(slTang),
                        Integer.valueOf(slTra),
                        Double.valueOf(HoaDon.lamTronTien(hoanThucTe[i])),
                        Double.valueOf(doanhThuThuan)
                    });
        }
        kq.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        return Double.compare(
                                ((Number) b[7]).doubleValue(), ((Number) a[7]).doubleValue());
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
