package bus;

import dao.KhachHang_DAO;
import entity.KhachHang;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.util.List;

public class KhachHang_BUS {
    private static final String REGEX_SDT = "^0\\d{9}$";
    private static final String REGEX_EMAIL =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";
    private final KhachHang_DAO dao = new KhachHang_DAO();

    public String layMaTiepTheo() throws SQLException {
        return dao.layMaTiepTheo();
    }

    public List<KhachHang> getAllKhachHang() throws SQLException {
        return dao.getAllKhachHang();
    }

    public KhachHang timTheoSoDienThoai(String sdt) throws SQLException {
        if (sdt == null || sdt.trim().isEmpty()) {
            return null;
        }
        return dao.timTheoSoDienThoai(sdt.trim());
    }

    public KhachHang timTheoMa(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return null;
        }
        return dao.timTheoMa(ma.trim());
    }

    public List<KhachHang> timNhanh(String tuKhoa, int gioiHan) throws SQLException {
        return dao.timNhanh(tuKhoa, gioiHan);
    }

    public void kiemTraHopLe(KhachHang x) throws SQLException {
        if (x == null) {
            throw new IllegalArgumentException("Thông tin khách hàng không hợp lệ.");
        }
        String hoTen = x.getHoTen() == null ? "" : x.getHoTen().trim();
        if (hoTen.isEmpty()) {
            throw new IllegalArgumentException("Họ tên khách hàng không được để trống.");
        }
        if (hoTen.length() > 100) {
            throw new IllegalArgumentException("Họ tên khách hàng không được vượt quá 100 ký tự.");
        }
        String sdt = x.getSoDienThoai() == null ? "" : x.getSoDienThoai().trim();
        if (!sdt.matches(REGEX_SDT)) {
            throw new IllegalArgumentException(
                    "Số điện thoại khách hàng phải gồm 10 chữ số và bắt đầu bằng 0.");
        }
        String diaChi = x.getDiaChi() == null ? "" : x.getDiaChi().trim();
        if (diaChi.length() > 255) {
            throw new IllegalArgumentException("Địa chỉ khách hàng không được vượt quá 255 ký tự.");
        }
        String email = x.getEmail() == null ? "" : x.getEmail().trim();
        if (!email.isEmpty()) {
            if (email.length() > 255 || !email.matches(REGEX_EMAIL)) {
                throw new IllegalArgumentException(
                        "Email không đúng định dạng (ví dụ: ten@mien.com) hoặc để trống.");
            }
        }
        if (x.getDiemTichLuy() < 0) {
            throw new IllegalArgumentException("Điểm tích lũy khách hàng không được âm.");
        }
    }

    public boolean insertKhachHang(KhachHang x, TaiKhoan tk) throws SQLException {
        kiemTraHopLe(x);
        return dao.insertKhachHang(x, tk);
    }

    public boolean updateKhachHang(KhachHang x, TaiKhoan tk) throws SQLException {
        if (x == null || x.getMaKhachHang() == null || x.getMaKhachHang().trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn khách hàng cần cập nhật.");
        }
        kiemTraHopLe(x);
        return dao.updateKhachHang(x, tk);
    }

    public boolean deleteKhachHang(String ma, TaiKhoan tk) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn khách hàng cần xóa.");
        }
        return dao.deleteKhachHang(ma.trim(), tk);
    }
}
