package bus;

import dao.ChiTietHoaDon_DAO;
import entity.ChiTietHoaDon;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietHoaDon_BUS {
    private final ChiTietHoaDon_DAO dao = new ChiTietHoaDon_DAO();

    public List<ChiTietHoaDon> getTheoHoaDon(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.getTheoHoaDon(ma.trim());
    }

    public double tinhTongTienHangMua(List<ChiTietHoaDon> ds) {
        if (ds == null) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon ct = ds.get(i);
            if (ct != null && !ct.isLaQuaTang()) {
                tong += ct.getDonGia() * ct.getSoLuong();
            }
        }
        return Math.rint(tong);
    }
}
