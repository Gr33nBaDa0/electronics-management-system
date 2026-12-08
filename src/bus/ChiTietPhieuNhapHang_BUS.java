package bus;

import dao.ChiTietPhieuNhapHang_DAO;
import entity.ChiTietPhieuNhapHang;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuNhapHang_BUS {
    private final ChiTietPhieuNhapHang_DAO dao = new ChiTietPhieuNhapHang_DAO();

    public List<ChiTietPhieuNhapHang> getTheoPhieu(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.getTheoPhieu(ma.trim());
    }

    public double tinhTongTienNhap(List<ChiTietPhieuNhapHang> ds) {
        if (ds == null) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < ds.size(); i++) {
            ChiTietPhieuNhapHang ct = ds.get(i);
            if (ct != null) {
                tong += ct.getThanhTien();
            }
        }
        return Math.rint(tong);
    }
}
