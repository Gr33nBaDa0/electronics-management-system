package dao;

import connectDB.ConnectDB;

import entity.ChiTietPhieuNhapHang;
import entity.NhanVien;
import entity.PhieuNhapHang;
import entity.SanPham;
import entity.TaiKhoan;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PhieuNhapHang_DAO {

    public static final String HEADER_CSV_MAU =
            "MaSanPham,MaVach,SoLuong,DonGiaNhap,DanhSachSerial";

    private String taoMaTiepTheo(Connection con) throws SQLException {
        if (con == null || con.isClosed()) throw new SQLException("Chưa kết nối SQL.");
        int nam = LocalDate.now().getYear();
        String tienTo = "PN" + nam;
        String sql = "SELECT TOP (1) MaPhieuNhap FROM dbo.PhieuNhapHang WITH (UPDLOCK,HOLDLOCK)"
                + " WHERE MaPhieuNhap LIKE ? ORDER BY MaPhieuNhap DESC";
        int lonNhat = 0;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tienTo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) lonNhat = Integer.parseInt(rs.getString(1).substring(tienTo.length()));
            }
        }
        if (lonNhat >= 99999) throw new SQLException("Đã hết dải mã PN năm " + nam + ".");
        return tienTo + String.format(Locale.ROOT, "%05d", lonNhat + 1);
    }

    public List<PhieuNhapHang> getAllPhieuNhapHang() throws SQLException {
        List<PhieuNhapHang> ds = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        String sql = "SELECT * FROM dbo.PhieuNhapHang ORDER BY NgayLap DESC";
        try (PreparedStatement s = con.prepareStatement(sql);
                ResultSet r = s.executeQuery()) {
            while (r.next()) {
                PhieuNhapHang p = new PhieuNhapHang(r.getString("MaPhieuNhap"));
                Timestamp thoiGian2 = r.getTimestamp("NgayLap");
                p.setNgayLap(thoiGian2 == null ? null : thoiGian2.toLocalDateTime());
                p.setSoChungTu(r.getString("SoChungTu"));
                p.setNhaCungCap(r.getString("NhaCungCap"));
                p.setNguoiGiao(r.getString("NguoiGiao"));
                p.setNhanVienLap(new NhanVien(r.getString("MaNhanVienLap")));
                String q = r.getString("MaQuanLyDuyet");
                p.setQuanLyDuyet(q == null ? null : new NhanVien(q));
                p.setTrangThai(r.getString("TrangThai"));
                Timestamp thoiGian3 = r.getTimestamp("NgayDuyet");
                p.setNgayDuyet(thoiGian3 == null ? null : thoiGian3.toLocalDateTime());
                p.setLyDoTuChoi(r.getString("LyDoTuChoi"));
                ds.add(p);
            }
        }
        return ds;
    }

    public String them(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        if (p != null) {
            p.setMaPhieuNhap(null);
        }
        return luu(p, ds, tk);
    }

    public String capNhat(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        if (p == null || p.getMaPhieuNhap() == null || p.getMaPhieuNhap().trim().isEmpty()) {
            throw new SQLException("Thiếu mã phiếu nhập cần cập nhật.");
        }
        return luu(p, ds, tk);
    }

    public String luu(PhieuNhapHang p, List<ChiTietPhieuNhapHang> ds, TaiKhoan tk)
            throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            if (p == null
                    || ds == null
                    || ds.isEmpty()
                    || p.getNhaCungCap() == null
                    || p.getNhaCungCap().trim().isEmpty()) {
                throw new SQLException("Cần nhà cung cấp và dòng nhập.");
            }
            String id = p.getMaPhieuNhap();
            boolean taoMoi = (id == null || id.trim().isEmpty());
            if (taoMoi) {
                id = taoMaTiepTheo(con);
                String sql =
                        "INSERT INTO dbo.PhieuNhapHang"
                                + " (MaPhieuNhap,SoChungTu,NhaCungCap,NguoiGiao,MaNhanVienLap)"
                                + " VALUES(?,?,?,?,?)";
                try (PreparedStatement stmt = con.prepareStatement(sql)) {
                    stmt.setString(1, id);
                    stmt.setString(2, p.getSoChungTu());
                    stmt.setString(3, p.getNhaCungCap().trim());
                    stmt.setString(4, p.getNguoiGiao());
                    stmt.setString(5, tk.getNhanVien().getMaNhanVien());
                    stmt.executeUpdate();
                }
            } else {
                id = id.trim();
                String sql2 =
                        "UPDATE dbo.PhieuNhapHang SET SoChungTu=?,NhaCungCap=?,NguoiGiao=? WHERE"
                                + " MaPhieuNhap=? AND MaNhanVienLap=? AND TrangThai=N'Chờ duyệt'";
                int ketQua6;
                try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                    stmt3.setString(1, p.getSoChungTu());
                    stmt3.setString(2, p.getNhaCungCap().trim());
                    stmt3.setString(3, p.getNguoiGiao());
                    stmt3.setString(4, id);
                    stmt3.setString(5, tk.getNhanVien().getMaNhanVien());
                    ketQua6 = stmt3.executeUpdate();
                }
                if (ketQua6 != 1) {
                    throw new SQLException("Chỉ sửa phiếu chờ duyệt của mình.");
                }
                String sql3 = "DELETE FROM dbo.ChiTietPhieuNhapHang WHERE MaPhieuNhap=?";
                try (PreparedStatement stmt4 = con.prepareStatement(sql3)) {
                    stmt4.setString(1, id);
                    stmt4.executeUpdate();
                }
            }

            // ChiTietPhieuNhapHang_DAO.ghi kiểm tra đầy đủ Serial tạm theo từng sản phẩm và toàn
            // phiếu
            new ChiTietPhieuNhapHang_DAO().ghi(con, id, ds);

            if (tk.getTenDangNhap() != null && !tk.getTenDangNhap().trim().isEmpty()) {
                new NhatKyHeThong_DAO()
                        .ghiLog(
                                con,
                                tk.getTenDangNhap(),
                                null,
                                taoMoi ? "LAP_PHIEU_NHAP" : "SUA_PHIEU_NHAP",
                                (taoMoi ? "Lập phiếu nhập " : "Cập nhật phiếu nhập ")
                                        + id
                                        + " gồm "
                                        + ds.size()
                                        + " mặt hàng");
            }
            con.commit();
            return id;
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
            new TaiKhoan_DAO().kiemTraQuyen(tk, false);
            String sql =
                    "SELECT MaPhieuNhap FROM dbo.PhieuNhapHang WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaPhieuNhap=? AND MaNhanVienLap=? AND TrangThai=N'Chờ duyệt'";
            String ketQua3 = null;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, id);
                stmt.setString(2, tk.getNhanVien().getMaNhanVien());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ketQua3 = rs.getString(1);
                    }
                }
            }
            if (ketQua3 == null) {
                throw new SQLException("Chỉ xóa phiếu chờ của mình.");
            }
            String sql2 = "DELETE FROM dbo.ChiTietPhieuNhapHang WHERE MaPhieuNhap=?";
            try (PreparedStatement stmt3 = con.prepareStatement(sql2)) {
                stmt3.setString(1, id);
                stmt3.executeUpdate();
            }
            String sql3 = "DELETE FROM dbo.PhieuNhapHang WHERE MaPhieuNhap=?";
            try (PreparedStatement stmt4 = con.prepareStatement(sql3)) {
                stmt4.setString(1, id);
                stmt4.executeUpdate();
            }
            if (tk.getTenDangNhap() != null && !tk.getTenDangNhap().trim().isEmpty()) {
                new NhatKyHeThong_DAO()
                        .ghiLog(
                                con,
                                tk.getTenDangNhap(),
                                null,
                                "XOA_PHIEU_NHAP",
                                "Xóa phiếu nhập chờ duyệt " + id);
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

    public void duyet(String id, boolean dongY, String lyDo, TaiKhoan tk) throws SQLException {
        Connection con = ConnectDB.getConnection();
        boolean tuDongCommitCu = con.getAutoCommit();
        int mucCoLapCu = con.getTransactionIsolation();
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            new TaiKhoan_DAO().kiemTraQuyen(tk, true);
            String sql =
                    "SELECT MaNhanVienLap FROM dbo.PhieuNhapHang WITH (UPDLOCK,HOLDLOCK) WHERE"
                            + " MaPhieuNhap=? AND TrangThai=N'Chờ duyệt'";
            String nguoi = null;
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        nguoi = rs.getString(1);
                    }
                }
            }
            if (nguoi == null) {
                throw new SQLException("Phiếu không còn chờ duyệt.");
            }
            if (nguoi.equals(tk.getNhanVien().getMaNhanVien())) {
                throw new SQLException("Người lập không tự duyệt phiếu nhập.");
            }
            if (!dongY && (lyDo == null || lyDo.trim().isEmpty())) {
                throw new SQLException("Từ chối phải có lý do.");
            }

            List<ChiTietPhieuNhapHang> dsChiTiet =
                    new ChiTietPhieuNhapHang_DAO().getTheoPhieu(con, id);
            if (dongY) {
                if (dsChiTiet.isEmpty()) {
                    throw new SQLException("Phiếu nhập chưa có chi tiết.");
                }
                SanPhamSerial_DAO serialDAO = new SanPhamSerial_DAO();
                List<String> serialDaXuLyTrongPhieu = new ArrayList<>();
                String sqlNgayNhap =
                        "UPDATE dbo.SanPham SET NgayNhapGanNhat = CAST(SYSDATETIME() AS DATE)"
                                + " WHERE MaSanPham = ?";

                for (ChiTietPhieuNhapHang ct : dsChiTiet) {
                    int soLuong = ct.getSoLuong();
                    if (soLuong <= 0) {
                        throw new SQLException("Số lượng nhập không hợp lệ.");
                    }
                    SanPham sp = ct.getSanPham();
                    String maSP = sp.getMaSanPham();

                    // 1. Cộng tồn kho và cập nhật NgayNhapGanNhat
                    SanPham_DAO.doiTon(con, maSP, soLuong);
                    try (PreparedStatement stmtNgay = con.prepareStatement(sqlNgayNhap)) {
                        stmtNgay.setString(1, maSP);
                        stmtNgay.executeUpdate();
                    }

                    // 2. Nếu sản phẩm quản lý Serial: đưa danh sách Serial vào dbo.SanPhamSerial
                    if (sp.isQuanLySerial()) {
                        List<String> dsSerial;
                        String rawSerialTam = ct.getDanhSachSerialTam();
                        if (rawSerialTam == null || rawSerialTam.trim().isEmpty()) {
                            dsSerial = new ArrayList<>();
                            for (int stt = 1; stt <= soLuong; stt++) {
                                dsSerial.add("SN-" + id.trim() + "-" + maSP.trim() + "-" + stt);
                            }
                        } else {
                            dsSerial = ct.tachDanhSachSerial();
                            if (dsSerial.size() != soLuong) {
                                throw new SQLException(
                                        "Số lượng Serial tạm của sản phẩm "
                                                + maSP
                                                + " không khớp số lượng nhập ("
                                                + dsSerial.size()
                                                + "/"
                                                + soLuong
                                                + ").");
                            }
                        }
                        for (String sr : dsSerial) {
                            for (String daCo : serialDaXuLyTrongPhieu) {
                                if (daCo.equalsIgnoreCase(sr)) {
                                    throw new SQLException(
                                            "Trùng số Serial giữa các dòng trong phiếu: " + sr);
                                }
                            }
                            serialDaXuLyTrongPhieu.add(sr);
                        }
                        serialDAO.themDanhSachKhiDuyetNhap(con, id, maSP, dsSerial);
                    }
                }
            }
            // Nếu dongY == false (Từ chối): KHÔNG tăng tồn và KHÔNG thêm vào SanPhamSerial

            String sql3 =
                    "UPDATE dbo.PhieuNhapHang SET"
                            + " TrangThai=?,MaQuanLyDuyet=?,NgayDuyet=SYSDATETIME(),LyDoTuChoi=?"
                            + " WHERE MaPhieuNhap=?";
            try (PreparedStatement stmt3 = con.prepareStatement(sql3)) {
                stmt3.setString(1, dongY ? "Đã nhập" : "Từ chối");
                stmt3.setString(2, tk.getNhanVien().getMaNhanVien());
                stmt3.setString(3, dongY ? null : lyDo.trim());
                stmt3.setString(4, id);
                stmt3.executeUpdate();
            }

            if (tk.getTenDangNhap() != null && !tk.getTenDangNhap().trim().isEmpty()) {
                new NhatKyHeThong_DAO()
                        .ghiLog(
                                con,
                                tk.getTenDangNhap(),
                                null,
                                dongY ? "DUYET_NHAP_HANG" : "TU_CHOI_NHAP_HANG",
                                (dongY
                                        ? "Duyệt phiếu nhập "
                                                + id
                                                + " gồm "
                                                + dsChiTiet.size()
                                                + " mặt hàng"
                                        : "Từ chối phiếu nhập " + id + ": " + lyDo.trim()));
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

    public List<ChiTietPhieuNhapHang> docVaKiemTraFileCSV(Path file) throws Exception {
        Connection con = ConnectDB.getConnection();
        if (con == null || con.isClosed()) {
            ConnectDB.getInstance().connect();
            con = ConnectDB.getConnection();
        }
        List<SanPham> dsSanPham = new SanPham_DAO().getAllSanPham();
        List<String> dsSerialDaCo = layTatCaSerialTrongHeThong(con);
        return docVaKiemTraFileCSV(file, dsSanPham, dsSerialDaCo);
    }

    public List<ChiTietPhieuNhapHang> docVaKiemTraFileCSV(
            Path file, List<SanPham> dsSanPham, List<String> dsSerialDaCo) throws Exception {
        if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Không tìm thấy file CSV cần nhập.");
        }
        List<String> tatCaDong = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (tatCaDong.isEmpty()) {
            throw new IllegalArgumentException("File CSV rỗng.");
        }

        String header = tatCaDong.get(0);
        if (header.startsWith("\uFEFF")) {
            header = header.substring(1);
        }
        if (!HEADER_CSV_MAU.equals(header.trim())) {
            throw new IllegalArgumentException(
                    "Dòng 1: Sai cấu trúc header CSV. Mẫu bắt buộc: " + HEADER_CSV_MAU);
        }

        List<SanPham> danhMucSP = dsSanPham == null ? new ArrayList<>() : dsSanPham;
        List<String> serialHeThong = dsSerialDaCo == null ? new ArrayList<>() : dsSerialDaCo;

        List<String> dsLoi = new ArrayList<>();
        List<String> dsMaSPTrongFile = new ArrayList<>();
        List<String> dsSerialTrongFile = new ArrayList<>();
        List<ChiTietPhieuNhapHang> ketQua = new ArrayList<>();
        int soDongCoDuLieu = 0;

        for (int idx = 1; idx < tatCaDong.size(); idx++) {
            String raw = tatCaDong.get(idx);
            if (raw == null || raw.trim().isEmpty()) {
                continue;
            }
            soDongCoDuLieu++;
            int soDong = idx + 1;

            List<String> cot;
            try {
                cot = tachCotCSV(raw);
            } catch (IllegalArgumentException ex) {
                dsLoi.add("Dòng " + soDong + ": " + ex.getMessage());
                continue;
            }

            if (cot.size() != 5) {
                dsLoi.add(
                        "Dòng "
                                + soDong
                                + ": Không đủ đúng 5 cột (MaSanPham,MaVach,SoLuong,DonGiaNhap,DanhSachSerial)."
                                + " Lưu ý phân tách các mã Serial bằng dấu ';'.");
                continue;
            }

            String maSP = cot.get(0).trim();
            String maVach = cot.get(1).trim();
            String strSoLuong = cot.get(2).trim();
            String strDonGia = cot.get(3).trim();
            String strSerial = cot.get(4).trim();

            boolean dongHopLe = true;

            int soLuong = 0;
            try {
                soLuong = Integer.parseInt(strSoLuong);
                if (soLuong <= 0) {
                    dsLoi.add("Dòng " + soDong + ": SoLuong phải lớn hơn 0.");
                    dongHopLe = false;
                }
            } catch (NumberFormatException ex) {
                dsLoi.add("Dòng " + soDong + ": SoLuong không phải số nguyên hợp lệ.");
                dongHopLe = false;
            }

            double donGiaNhap = 0;
            try {
                donGiaNhap = Double.parseDouble(strDonGia);
                if (!Double.isFinite(donGiaNhap) || donGiaNhap <= 0) {
                    dsLoi.add("Dòng " + soDong + ": DonGiaNhap phải lớn hơn 0.");
                    dongHopLe = false;
                }
            } catch (NumberFormatException ex) {
                dsLoi.add("Dòng " + soDong + ": DonGiaNhap không phải số hợp lệ.");
                dongHopLe = false;
            }

            SanPham spTimThay = null;
            if (maSP.isEmpty()) {
                dsLoi.add("Dòng " + soDong + ": MaSanPham không được để trống.");
                dongHopLe = false;
            } else {
                for (SanPham item : danhMucSP) {
                    if (item.getMaSanPham() != null
                            && item.getMaSanPham().equalsIgnoreCase(maSP)) {
                        spTimThay = item;
                        break;
                    }
                }
                if (spTimThay == null) {
                    dsLoi.add("Dòng " + soDong + ": Không tìm thấy sản phẩm '" + maSP + "'.");
                    dongHopLe = false;
                } else {
                    boolean trungSP = false;
                    for (String spDaCo : dsMaSPTrongFile) {
                        if (spDaCo.equalsIgnoreCase(spTimThay.getMaSanPham())) {
                            trungSP = true;
                            break;
                        }
                    }
                    if (trungSP) {
                        dsLoi.add(
                                "Dòng "
                                        + soDong
                                        + ": Trùng mã sản phẩm '"
                                        + spTimThay.getMaSanPham()
                                        + "' trong cùng file CSV.");
                        dongHopLe = false;
                    } else {
                        dsMaSPTrongFile.add(spTimThay.getMaSanPham());
                    }

                    if (!maVach.isEmpty()) {
                        String maVachDB =
                                spTimThay.getMaVach() == null ? "" : spTimThay.getMaVach().trim();
                        if (!maVach.equalsIgnoreCase(maVachDB)) {
                            dsLoi.add(
                                    "Dòng "
                                            + soDong
                                            + ": Mã vạch '"
                                            + maVach
                                            + "' không khớp với sản phẩm "
                                            + spTimThay.getMaSanPham()
                                            + " ("
                                            + maVachDB
                                            + ").");
                            dongHopLe = false;
                        }
                    }
                }
            }

            List<String> dsSerialDong = new ArrayList<>();
            if (spTimThay != null) {
                if (spTimThay.isQuanLySerial()) {
                    if (!strSerial.isEmpty()) {
                        String[] tach = strSerial.split(";");
                        for (String phan : tach) {
                            String sr = phan.trim();
                            if (!sr.isEmpty()) {
                                dsSerialDong.add(sr);
                            }
                        }
                    }
                    if (soLuong > 0 && dsSerialDong.size() != soLuong) {
                        dsLoi.add(
                                "Dòng "
                                        + soDong
                                        + ": Sản phẩm "
                                        + spTimThay.getMaSanPham()
                                        + " quản lý Serial cần đúng "
                                        + soLuong
                                        + " mã Serial (hiện có "
                                        + dsSerialDong.size()
                                        + ").");
                        dongHopLe = false;
                    }
                    for (String sr : dsSerialDong) {
                        if (sr.length() > 40) {
                            dsLoi.add(
                                    "Dòng "
                                            + soDong
                                            + ": Mã Serial '"
                                            + sr
                                            + "' vượt quá 40 ký tự.");
                            dongHopLe = false;
                        }
                        boolean trungTrongFile = false;
                        for (String daGap : dsSerialTrongFile) {
                            if (daGap.equalsIgnoreCase(sr)) {
                                trungTrongFile = true;
                                break;
                            }
                        }
                        if (trungTrongFile) {
                            dsLoi.add(
                                    "Dòng "
                                            + soDong
                                            + ": Mã Serial '"
                                            + sr
                                            + "' bị trùng lặp ngay trong file CSV.");
                            dongHopLe = false;
                        } else {
                            dsSerialTrongFile.add(sr);
                        }

                        boolean daTonTaiDB = false;
                        for (String daCoDB : serialHeThong) {
                            if (daCoDB != null && daCoDB.trim().equalsIgnoreCase(sr)) {
                                daTonTaiDB = true;
                                break;
                            }
                        }
                        if (daTonTaiDB) {
                            dsLoi.add(
                                    "Dòng "
                                            + soDong
                                            + ": Mã Serial '"
                                            + sr
                                            + "' đã tồn tại trong hệ thống.");
                            dongHopLe = false;
                        }
                    }
                } else {
                    if (!strSerial.isEmpty()) {
                        dsLoi.add(
                                "Dòng "
                                        + soDong
                                        + ": Sản phẩm "
                                        + spTimThay.getMaSanPham()
                                        + " không quản lý Serial, cột DanhSachSerial phải để trống.");
                        dongHopLe = false;
                    }
                }
            }

            if (dongHopLe && spTimThay != null) {
                String serialTam =
                        spTimThay.isQuanLySerial()
                                ? SanPhamSerial_DAO.gopChuoiSerial(dsSerialDong)
                                : null;
                ketQua.add(
                        new ChiTietPhieuNhapHang(null, spTimThay, soLuong, donGiaNhap, serialTam));
            }
        }

        if (soDongCoDuLieu == 0) {
            throw new IllegalArgumentException("File CSV chưa có dòng dữ liệu hàng nhập nào.");
        }
        if (!dsLoi.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", dsLoi));
        }
        return ketQua;
    }

    public Path xuatFileMauCSV() throws IOException {
        return xuatFileMauCSV(layDuongDanXuatMacDinh("MauNhapHang_GreenSmart.csv"));
    }

    public Path xuatFileMauCSV(Path fileDich) throws IOException {
        if (fileDich == null) {
            throw new IllegalArgumentException("Đường dẫn xuất file CSV mẫu không hợp lệ.");
        }
        if (fileDich.getParent() != null) {
            Files.createDirectories(fileDich.getParent());
        }
        String dauThoiGian =
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        String sr1 = "SN-SP0001-" + dauThoiGian + "-01";
        String sr2 = "SN-SP0001-" + dauThoiGian + "-02";

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(HEADER_CSV_MAU).append("\r\n");
        sb.append("SP0001,8938505970001,2,12500000,").append(sr1).append(';').append(sr2).append("\r\n");
        sb.append("SP0005,8938505970005,5,850000,\r\n");

        Files.writeString(fileDich, sb.toString(), StandardCharsets.UTF_8);
        return fileDich;
    }

    public static Path layDuongDanXuatMacDinh(String tenFile) throws IOException {
        Path oDiaD = Paths.get("D:\\");
        if (Files.exists(oDiaD)) {
            try {
                Path thuMucChinh = Paths.get("D:\\HoaDonGreenSmart");
                Files.createDirectories(thuMucChinh);
                Path thuGhi = Files.createTempFile(thuMucChinh, ".gs_check_", ".tmp");
                Files.deleteIfExists(thuGhi);
                return thuMucChinh.resolve(tenFile);
            } catch (IOException | SecurityException ignore) {
                // Dự phòng sang ./HoaDonGreenSmart/ nếu ổ D:\ không ghi được
            }
        }
        Path duPhong = Paths.get("HoaDonGreenSmart");
        Files.createDirectories(duPhong);
        return duPhong.resolve(tenFile);
    }

    private List<String> layTatCaSerialTrongHeThong(Connection con) throws SQLException {
        List<String> ds = new ArrayList<>();
        String sql = "SELECT SoSerial FROM dbo.SanPhamSerial";
        try (PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String s = rs.getString(1);
                if (s != null) {
                    ds.add(s.trim());
                }
            }
        }
        return ds;
    }

    private static List<String> tachCotCSV(String dong) {
        List<String> cot = new ArrayList<>();
        StringBuilder hienTai = new StringBuilder();
        boolean trongNhayKep = false;
        for (int i = 0; i < dong.length(); i++) {
            char c = dong.charAt(i);
            if (trongNhayKep) {
                if (c == '"') {
                    if (i + 1 < dong.length() && dong.charAt(i + 1) == '"') {
                        hienTai.append('"');
                        i++;
                    } else {
                        trongNhayKep = false;
                    }
                } else {
                    hienTai.append(c);
                }
            } else {
                if (c == '"') {
                    if (hienTai.length() == 0) {
                        trongNhayKep = true;
                    } else {
                        hienTai.append(c);
                    }
                } else if (c == ',') {
                    cot.add(hienTai.toString());
                    hienTai.setLength(0);
                } else {
                    hienTai.append(c);
                }
            }
        }
        if (trongNhayKep) {
            throw new IllegalArgumentException("Dấu nháy kép '\"' chưa được đóng đúng quy cách CSV.");
        }
        cot.add(hienTai.toString());
        return cot;
    }
}
