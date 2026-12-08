package dao;

import connectDB.ConnectDB;

import entity.ChiTietPhieuNhapHang;
import entity.PhieuNhapHang;
import entity.SanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuNhapHang_DAO {

    public List<ChiTietPhieuNhapHang> getTheoPhieu(String ma) throws SQLException {
        return getTheoPhieu(ConnectDB.getConnection(), ma);
    }

    public List<ChiTietPhieuNhapHang> getTheoPhieu(Connection con, String ma) throws SQLException {
        List<ChiTietPhieuNhapHang> ds = new ArrayList<>();
        String sql =
                "SELECT d.MaPhieuNhap, d.SoLuong, d.DonGiaNhap, d.DanhSachSerialTam, sp.*"
                        + " FROM dbo.ChiTietPhieuNhapHang d"
                        + " JOIN dbo.SanPham sp ON sp.MaSanPham = d.MaSanPham"
                        + " WHERE d.MaPhieuNhap = ? ORDER BY d.MaSanPham";
        try (PreparedStatement s = con.prepareStatement(sql)) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ChiTietPhieuNhapHang d = new ChiTietPhieuNhapHang();
                    d.setPhieuNhapHang(new PhieuNhapHang(ma));
                    SanPham sanPham = SanPham_DAO.docSanPham(r);
                    d.setSanPham(sanPham);
                    d.setSoLuong(r.getInt("SoLuong"));
                    d.setDonGiaNhap(r.getDouble("DonGiaNhap"));
                    d.setDanhSachSerialTam(r.getString("DanhSachSerialTam"));
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    public void ghi(Connection con, String ma, List<ChiTietPhieuNhapHang> ds) throws SQLException {
        List<String> daGapMaSP = new ArrayList<>();
        List<String> daGapSerialTrongPhieu = new ArrayList<>();
        SanPhamSerial_DAO serialDAO = new SanPhamSerial_DAO();

        String sql =
                "INSERT INTO dbo.ChiTietPhieuNhapHang"
                        + " (MaPhieuNhap, MaSanPham, SoLuong, DonGiaNhap, DanhSachSerialTam)"
                        + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            for (ChiTietPhieuNhapHang d : ds) {
                if (d == null
                        || d.getSanPham() == null
                        || d.getSanPham().getMaSanPham() == null
                        || d.getSanPham().getMaSanPham().trim().isEmpty()) {
                    throw new SQLException("Dòng nhập thiếu thông tin sản phẩm.");
                }
                String maSP = d.getSanPham().getMaSanPham().trim();
                for (String spDaCo : daGapMaSP) {
                    if (spDaCo.equalsIgnoreCase(maSP)) {
                        throw new SQLException("Trùng sản phẩm trong phiếu nhập: " + maSP);
                    }
                }
                daGapMaSP.add(maSP);

                if (d.getSoLuong() <= 0
                        || !Double.isFinite(d.getDonGiaNhap())
                        || d.getDonGiaNhap() <= 0) {
                    throw new SQLException(
                            "Số lượng và đơn giá nhập phải lớn hơn 0 (sản phẩm " + maSP + ").");
                }

                SanPham spDb = SanPham_DAO.tim(con, maSP);
                if (spDb == null) {
                    throw new SQLException("Không tìm thấy sản phẩm trong CSDL: " + maSP);
                }

                List<String> serials = d.tachDanhSachSerial();
                String chuoiSerialLuu = null;
                if (spDb.isQuanLySerial()) {
                    if (serials.size() != d.getSoLuong()) {
                        throw new SQLException(
                                "Sản phẩm "
                                        + maSP
                                        + " quản lý theo Serial phải nhập đủ đúng "
                                        + d.getSoLuong()
                                        + " mã Serial (hiện có "
                                        + serials.size()
                                        + ").");
                    }
                    for (String sr : serials) {
                        if (sr == null || sr.trim().isEmpty()) {
                            throw new SQLException("Mã Serial không được để trống (" + maSP + ").");
                        }
                        String srChuan = sr.trim();
                        if (srChuan.length() > 40) {
                            throw new SQLException("Mã Serial tối đa 40 ký tự: " + srChuan);
                        }
                        for (String daCo : daGapSerialTrongPhieu) {
                            if (daCo.equalsIgnoreCase(srChuan)) {
                                throw new SQLException(
                                        "Trùng mã Serial ngay trong phiếu nhập: " + srChuan);
                            }
                        }
                        if (serialDAO.tonTaiSerial(con, srChuan)) {
                            throw new SQLException(
                                    "Mã Serial đã tồn tại trong kho/hệ thống: " + srChuan);
                        }
                        daGapSerialTrongPhieu.add(srChuan);
                    }
                    chuoiSerialLuu = SanPhamSerial_DAO.gopChuoiSerial(serials);
                } else if (!serials.isEmpty()) {
                    throw new SQLException(
                            "Sản phẩm "
                                    + maSP
                                    + " không quản lý theo Serial, không được nhập danh sách Serial.");
                }

                d.setDanhSachSerialTam(chuoiSerialLuu);
                stmt.setString(1, ma);
                stmt.setString(2, spDb.getMaSanPham());
                stmt.setInt(3, d.getSoLuong());
                stmt.setDouble(4, d.getDonGiaNhap());
                if (chuoiSerialLuu == null) {
                    stmt.setNull(5, Types.NVARCHAR);
                } else {
                    stmt.setString(5, chuoiSerialLuu);
                }
                stmt.executeUpdate();
            }
        }
    }
}
