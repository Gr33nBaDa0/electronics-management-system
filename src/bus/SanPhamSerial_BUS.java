package bus;

import dao.SanPhamSerial_DAO;
import entity.SanPhamSerial;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SanPhamSerial_BUS {
    private final SanPhamSerial_DAO dao = new SanPhamSerial_DAO();

    public static List<String> tachChuoiSerial(String chuoiSerial) {
        return SanPhamSerial_DAO.tachChuoiSerial(chuoiSerial);
    }

    public static String gopChuoiSerial(List<String> dsSerial) {
        return SanPhamSerial_DAO.gopChuoiSerial(dsSerial);
    }

    public List<SanPhamSerial> getTheoSanPham(String maSP, String trangThai) throws SQLException {
        if (maSP == null || maSP.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return dao.getTheoSanPham(maSP.trim(), trangThai);
    }

    public SanPhamSerial timTheoSerial(String soSerial) throws SQLException {
        if (soSerial == null || soSerial.trim().isEmpty()) {
            return null;
        }
        return dao.timTheoSerial(soSerial.trim());
    }

    public boolean tonTaiSerial(String soSerial) throws SQLException {
        if (soSerial == null || soSerial.trim().isEmpty()) {
            return false;
        }
        return dao.tonTaiSerial(soSerial.trim());
    }
}
