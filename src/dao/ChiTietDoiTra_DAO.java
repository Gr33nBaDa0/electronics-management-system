package dao;

import connectDB.ConnectDB;

import entity.ChiTietDoiTra;
import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.PhieuDoiTra;
import entity.SanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietDoiTra_DAO {

    private static Connection layKetNoi() throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean hopLe = false;
        if (con != null) {
            try {
                hopLe = !con.isClosed() && con.isValid(2);
            } catch (SQLException | AbstractMethodError ignore) {
                hopLe = false;
            }
        }
        if (!hopLe) {
            ConnectDB.dongKetNoi();
            con = ConnectDB.getConnection();
        }
        if (con == null || con.isClosed()) {
            throw new SQLException(
                    "Chưa kết nối được SQL Server. Vui lòng kiểm tra dịch vụ cơ sở dữ liệu.");
        }
        return con;
    }

    public List<ChiTietDoiTra> getTheoPhieu(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return getTheoPhieu(layKetNoi(), ma.trim());
    }

    List<ChiTietDoiTra> getTheoPhieu(Connection con, String ma) throws SQLException {
        List<ChiTietDoiTra> ds = new ArrayList<>();
        String sql =
                "SELECT d.*, g.GiaVonLucBan, s.TenSanPham, s.MaVach, s.QuanLySerial "
                        + "FROM dbo.ChiTietDoiTra d "
                        + "JOIN dbo.ChiTietHoaDon g ON g.MaHoaDon=d.MaHoaDon AND g.MaSanPham=d.MaSanPham AND g.LaQuaTang=d.LaQuaTang "
                        + "LEFT JOIN dbo.SanPham s ON s.MaSanPham = d.MaSanPham "
                        + "WHERE d.MaPhieuDoiTra=? "
                        + "ORDER BY d.LaQuaTang ASC, d.MaSanPham ASC, d.LoaiTinhTrang ASC";
        try (PreparedStatement s = con.prepareStatement(sql)) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ChiTietDoiTra d = new ChiTietDoiTra();
                    d.setPhieuDoiTra(new PhieuDoiTra(ma));
                    SanPham sp = new SanPham(r.getString("MaSanPham"));
                    sp.setTenSanPham(r.getString("TenSanPham"));
                    sp.setMaVach(r.getString("MaVach"));
                    sp.setQuanLySerial(r.getBoolean("QuanLySerial"));
                    boolean quaTang = r.getBoolean("LaQuaTang");
                    ChiTietHoaDon g = new ChiTietHoaDon();
                    g.setHoaDon(new HoaDon(r.getString("MaHoaDon")));
                    g.setSanPham(sp);
                    g.setLaQuaTang(quaTang);
                    g.setGiaVonLucBan(r.getDouble("GiaVonLucBan"));
                    d.setChiTietHoaDon(g);
                    d.setLaQuaTang(quaTang);
                    d.setSoLuongTra(r.getInt("SoLuongTra"));
                    d.setTinhTrangHang(r.getString("TinhTrangHang"));
                    d.setLoaiTinhTrang(r.getString("LoaiTinhTrang"));
                    d.setDanhSachSerialTra(r.getString("DanhSachSerialTra"));
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    /** Mỗi phần tử {soSerial, maPhieuDoiTra}. */
    public List<String[]> serialDaTra(String maHD) throws SQLException {
        List<String[]> danhSach = new ArrayList<>();
        if (maHD == null || maHD.trim().isEmpty()) {
            return danhSach;
        }
        String sql = "SELECT d.MaPhieuDoiTra,d.DanhSachSerialTra FROM dbo.ChiTietDoiTra d"
                + " JOIN dbo.PhieuDoiTra p ON p.MaPhieuDoiTra=d.MaPhieuDoiTra"
                + " WHERE p.MaHoaDonGoc=? AND p.TrangThai=N'Hoàn tất'";
        try (PreparedStatement stmt = layKetNoi().prepareStatement(sql)) {
            stmt.setString(1, maHD.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String maPhieu = rs.getString(1);
                    ChiTietDoiTra dong = new ChiTietDoiTra();
                    dong.setDanhSachSerialTra(rs.getString(2));
                    List<String> dsSerial = dong.tachDanhSachSerialTra();
                    for (int i = 0; i < dsSerial.size(); i++) {
                        String serial = dsSerial.get(i);
                        boolean daCo = false;
                        for (int j = 0; j < danhSach.size(); j++) {
                            if (serial.equalsIgnoreCase(danhSach.get(j)[0])) {
                                danhSach.get(j)[1] = maPhieu;
                                daCo = true;
                                break;
                            }
                        }
                        if (!daCo) {
                            danhSach.add(new String[] {serial, maPhieu});
                        }
                    }
                }
            }
        }
        return danhSach;
    }

    /** Mỗi phần tử: {mã sản phẩm, tiền hoàn tính lại, laQuaTang, loaiTinhTrang}. */
    public List<Object[]> getTienHoanTinhLai(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return getTienHoanTinhLai(layKetNoi(), ma.trim());
    }

    List<Object[]> getTienHoanTinhLai(Connection con, String ma) throws SQLException {
        String hd = null, trangThai = null;
        String sql = "SELECT MaHoaDonGoc,TrangThai FROM dbo.PhieuDoiTra WHERE MaPhieuDoiTra=?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ma);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    hd = rs.getString(1);
                    trangThai = rs.getString(2);
                }
            }
        }
        List<Object[]> ds = new ArrayList<>();
        if (hd == null || "Từ chối".equals(trangThai)) return ds;
        List<Object[]> ketQua =
                PhieuDoiTra_DAO.getKetQua(con, hd, "Hoàn tất".equals(trangThai) ? null : ma);
        for (Object[] dong : ketQua) {
            if (ma.equals(dong[0])) {
                for (Object chiTiet : (List<?>) dong[1]) {
                    ds.add((Object[]) chiTiet);
                }
                break;
            }
        }
        return ds;
    }

    double getTongTienHoan(Connection con, String ma) throws SQLException {
        List<Double> tien = new ArrayList<>();
        for (Object[] dong : getTienHoanTinhLai(con, ma)) {
            tien.add(((Number) dong[1]).doubleValue());
        }
        return new PhieuDoiTra(ma).getTongTienHoan(tien);
    }
}
