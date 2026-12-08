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
        String vaiTro = x.getVaiTro() == null ? "" : x.getVaiTro().trim();
        if (!"Quản lý".equals(vaiTro) && !"Bán hàng".equals(vaiTro)) {
            throw new SQLException("Vai trò nhân viên chỉ được là 'Quản lý' hoặc 'Bán hàng'.");
        }
        if (x.getSdt() == null || !x.getSdt().trim().matches("^0\\d{9}$")) {
            throw new SQLException("Số điện thoại nhân viên phải gồm 10 chữ số và bắt đầu bằng 0.");
        }
        String email = x.getEmail() == null ? "" : x.getEmail().trim();
        if (!email.isEmpty()
                && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new SQLException("Email nhân viên không đúng định dạng.");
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
        if (taiKhoan == null
                || taiKhoan.getTenDangNhap() == null
                || taiKhoan.getTenDangNhap().trim().isEmpty()
                || taiKhoan.getMatKhau() == null
                || taiKhoan.getMatKhau().length() < 8
                || taiKhoan.getMatKhau().length() > 20) {
            throw new SQLException("Tài khoản mới cần tên đăng nhập và mật khẩu từ 8 đến 20 ký tự.");
        }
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
