package dao;

import connectDB.ConnectDB;

import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.SanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ChiTietHoaDon_DAO {

    public List<ChiTietHoaDon> getTheoHoaDon(String ma) throws SQLException {
        Connection con = ConnectDB.getConnection();
        return getTheoHoaDon(con, ma);
    }

    public List<ChiTietHoaDon> getTheoHoaDon(Connection con, String ma) throws SQLException {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        HoaDon hoaDon = HoaDon_DAO.tim(con, ma, false);
        if (hoaDon == null) {
            return ds;
        }
        String sql =
                "SELECT d.MaHoaDon, d.SoLuong, d.DonGia, d.GiaVonLucBan, d.LaQuaTang, d.DanhSachSerial, s.* "
                        + "FROM dbo.ChiTietHoaDon d "
                        + "JOIN dbo.SanPham s ON s.MaSanPham = d.MaSanPham "
                        + "WHERE d.MaHoaDon = ? "
                        + "ORDER BY d.LaQuaTang ASC, d.MaSanPham ASC";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ma);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setHoaDon(hoaDon);
                    SanPham sanPham = SanPham_DAO.docSanPham(rs);
                    d.setSanPham(sanPham);
                    d.setGiaVonLucBan(rs.getDouble("GiaVonLucBan"));
                    d.setSoLuong(rs.getInt("SoLuong"));
                    boolean quaTang = rs.getBoolean("LaQuaTang");
                    d.setLaQuaTang(quaTang);
                    d.setDonGia(quaTang ? 0.0 : rs.getDouble("DonGia"));
                    d.setDanhSachSerial(rs.getString("DanhSachSerial"));
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    public void ghi(Connection con, HoaDon hd, List<ChiTietHoaDon> ds) throws SQLException {
        String sql =
                "INSERT INTO dbo.ChiTietHoaDon "
                        + "(MaHoaDon, MaSanPham, SoLuong, DonGia, LaQuaTang, DanhSachSerial) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            for (int i = 0; i < ds.size(); i++) {
                ChiTietHoaDon d = ds.get(i);
                String chuoiSerial = SanPhamSerial_DAO.gopChuoiSerial(d.tachDanhSachSerial());
                d.setDanhSachSerial(chuoiSerial);
                stmt.setString(1, hd.getMaHoaDon());
                stmt.setString(2, d.getSanPham().getMaSanPham());
                stmt.setInt(3, d.getSoLuong());
                stmt.setDouble(4, d.isLaQuaTang() ? 0.0 : d.getDonGia());
                stmt.setBoolean(5, d.isLaQuaTang());
                if (chuoiSerial == null) {
                    stmt.setNull(6, Types.NVARCHAR);
                } else {
                    stmt.setString(6, chuoiSerial);
                }
                stmt.executeUpdate();
            }
        }
    }
}
