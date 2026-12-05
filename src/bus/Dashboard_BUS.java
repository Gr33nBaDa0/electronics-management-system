package bus;

import dao.Dashboard_DAO;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Dashboard_BUS {
    public static final int NGUONG_TON_THAP = Dashboard_DAO.NGUONG_TON_THAP;

    private final Dashboard_DAO dao = new Dashboard_DAO();

    public Object[] tongHopNgay(TaiKhoan tk, LocalDate ngay, boolean caNhan) throws SQLException {
        LocalDate moc = ngay == null ? LocalDate.now() : ngay;
        return dao.tongHopNgay(tk, moc, caNhan);
    }

    public double[] tinhTienKetHienTai(String maNhanVienHoacNull) throws SQLException {
        return dao.tinhTienKetHienTai(maNhanVienHoacNull);
    }

    public List<Object[]> danhSachKetDangMo() throws SQLException {
        return dao.danhSachKetDangMo();
    }

    public Object[] tongHopTheoKy(
            TaiKhoan tk, LocalDate tuNgay, LocalDate denNgay, boolean caNhan) throws SQLException {
        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new SQLException("Khoảng thời gian thống kê trên Dashboard không hợp lệ.");
        }
        return dao.tongHopTheoKy(tk, tuNgay, denNgay, caNhan);
    }

    public List<Object[]> phanTichTonVaBanChay(
            LocalDate tuNgay,
            LocalDate denNgay,
            String loaiHang,
            String thuongHieu,
            String cheDoLoc,
            boolean duaDauMoiNhomLenDau)
            throws SQLException {
        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new SQLException("Khoảng thời gian phân tích tồn kho không hợp lệ.");
        }
        return dao.phanTichTonVaBanChay(
                tuNgay, denNgay, loaiHang, thuongHieu, cheDoLoc, duaDauMoiNhomLenDau);
    }

    public List<String> danhSachLoaiHang() throws SQLException {
        return dao.danhSachLoaiHang();
    }

    public List<String> danhSachThuongHieu() throws SQLException {
        return dao.danhSachThuongHieu();
    }

    public static long tinhSoNgayTrongKy(LocalDate tuNgay, LocalDate denNgay) {
        return Dashboard_DAO.tinhSoNgayTrongKy(tuNgay, denNgay);
    }

    public static int tinhSoNgayTon(
            LocalDate ngaySerialTrongKhoCuNhat, LocalDate ngayNhapGanNhat, LocalDate homNay) {
        return Dashboard_DAO.tinhSoNgayTon(ngaySerialTrongKhoCuNhat, ngayNhapGanNhat, homNay);
    }

    public static double tinhDoiNgayDuKien(int soLuongTon, int slBanTrongKy, long soNgayTrongKy) {
        return Dashboard_DAO.tinhDoiNgayDuKien(soLuongTon, slBanTrongKy, soNgayTrongKy);
    }

    public static String danhGiaTonKho(
            int soLuongTon, int slBanTrongKy, int soNgayTon, double doiNgayDuKien) {
        return Dashboard_DAO.danhGiaTonKho(soLuongTon, slBanTrongKy, soNgayTon, doiNgayDuKien);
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
        return Dashboard_DAO.taoDongPhanTich(
                maSP, tenSP, loaiHang, thuongHieu, soLuongTon, slBanTrongKy, soNgayTon, soNgayTrongKy);
    }

    public static List<Object[]> locVaSapXepPhanTich(
            List<Object[]> danhSachGoc,
            String loaiHang,
            String thuongHieu,
            String cheDoLoc,
            boolean duaDauMoiNhomLenDau) {
        return Dashboard_DAO.locVaSapXepPhanTich(
                danhSachGoc, loaiHang, thuongHieu, cheDoLoc, duaDauMoiNhomLenDau);
    }

    public List<Object[]> phieuChoDuyet(TaiKhoan tk) throws SQLException {
        return dao.phieuChoDuyet(tk);
    }

    public List<Object[]> congViecCuaToi(TaiKhoan tk) throws SQLException {
        return dao.congViecCuaToi(tk);
    }

    public List<Object[]> sanPhamCanXem(TaiKhoan tk) throws SQLException {
        return dao.sanPhamCanXem(tk);
    }

    public List<Object[]> lichCuaToi(TaiKhoan tk) throws SQLException {
        return dao.lichCuaToi(tk);
    }
}
