package bus;

import dao.NhanVien_DAO;
import entity.NhanVien;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.util.List;

public class NhanVien_BUS {
    private final NhanVien_DAO dao = new NhanVien_DAO();

    public List<NhanVien> getAllNhanVien() throws SQLException {
        return dao.getAllNhanVien();
    }

    public void kiemTraHopLe(NhanVien x) throws SQLException {
        if (x == null) {
            throw new SQLException("Thông tin nhân viên không hợp lệ.");
        }
        if (x.getMaNhanVien() == null || !x.getMaNhanVien().trim().matches("^(QL|NV)\\d{3}$")) {
            throw new SQLException("Mã nhân viên phải theo định dạng QLxxx hoặc NVxxx.");
        }
        if (x.getHoTen() == null || x.getHoTen().trim().isEmpty()) {
            throw new SQLException("Họ tên nhân viên không được để trống.");
        }
        if (x.getSdt() == null || !x.getSdt().trim().matches("^0\\d{9}$")) {
            throw new SQLException("Số điện thoại nhân viên phải gồm 10 chữ số và bắt đầu bằng 0.");
        }
        if (x.getSoCCCD() == null || !x.getSoCCCD().trim().matches("^\\d{12}$")) {
            throw new SQLException("Số CCCD phải gồm đúng 12 chữ số.");
        }
        if (x.getNgaySinh() == null || x.getNgayBatDauLV() == null) {
            throw new SQLException("Ngày sinh và ngày bắt đầu làm việc không được để trống.");
        }
        if (x.getNgayBatDauLV().isBefore(x.getNgaySinh().plusYears(18))) {
            throw new SQLException("Nhân viên phải đủ 18 tuổi tại thời điểm bắt đầu làm việc.");
        }
    }

    public boolean insertNhanVien(NhanVien x, TaiKhoan taiKhoan, TaiKhoan nguoiDung)
            throws SQLException {
        kiemTraHopLe(x);
        return dao.insertNhanVien(x, taiKhoan, nguoiDung);
    }

    public boolean updateNhanVien(NhanVien x, TaiKhoan nguoiDung) throws SQLException {
        kiemTraHopLe(x);
        return dao.updateNhanVien(x, nguoiDung);
    }

    public boolean deleteNhanVien(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new SQLException("Chưa chọn nhân viên cần xóa.");
        }
        return dao.deleteNhanVien(ma.trim(), tk);
    }
}
