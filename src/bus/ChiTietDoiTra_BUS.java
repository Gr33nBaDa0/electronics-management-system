package bus;

import dao.ChiTietDoiTra_DAO;
import entity.ChiTietDoiTra;
import entity.HoaDon;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietDoiTra_BUS {
    private final ChiTietDoiTra_DAO dao = new ChiTietDoiTra_DAO();

    public List<String[]> serialDaTra(String maHD) throws SQLException {
        if (maHD == null || maHD.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.serialDaTra(maHD.trim());
    }

    public List<ChiTietDoiTra> getTheoPhieu(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.getTheoPhieu(ma.trim());
    }

    public List<Object[]> getTienHoanTinhLai(String ma) throws SQLException {
        if (ma == null || ma.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.getTienHoanTinhLai(ma.trim());
    }

    /** Cộng tổng tiền hoàn dự kiến / đã chốt của các dòng chi tiết trong phiếu đổi trả. */
    public double tinhTongTienHoan(List<Object[]> dsTienHoan) {
        if (dsTienHoan == null || dsTienHoan.isEmpty()) {
            return 0.0;
        }
        double tong = 0.0;
        for (int i = 0; i < dsTienHoan.size(); i++) {
            Object[] dong = dsTienHoan.get(i);
            if (dong != null && dong.length > 1 && dong[1] instanceof Number) {
                tong = HoaDon.lamTronTien(tong + ((Number) dong[1]).doubleValue());
            }
        }
        return tong;
    }
}
