package bus;

import dao.PhieuDoiTra_DAO;
import entity.ChiTietDoiTra;
import entity.PhieuDoiTra;
import entity.TaiKhoan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PhieuDoiTra_BUS {
    private final PhieuDoiTra_DAO dao = new PhieuDoiTra_DAO();

    public List<PhieuDoiTra> getAllPhieuDoiTra() throws SQLException {
        return dao.getAllPhieuDoiTra();
    }

    public List<String> timTheoKhachHoacSerialTra(String tuKhoa, LocalDate tu, LocalDate den)
            throws SQLException {
        if (tuKhoa == null || tuKhoa.trim().isEmpty() || tu == null || den == null) {
            return new ArrayList<>();
        }
        return dao.timTheoKhachHoacSerialTra(tuKhoa.trim(), tu, den);
    }

    public List<Object[]> getDiemTinhLai() throws SQLException {
        return dao.getDiemTinhLai();
    }

    public List<String> layDanhSachSerialConDuocTra(
            String maHoaDon, String maSanPham, boolean laQuaTang, String maPhieuBoQua)
            throws SQLException {
        if (maHoaDon == null
                || maHoaDon.trim().isEmpty()
                || maSanPham == null
                || maSanPham.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String boQua =
                (maPhieuBoQua == null || maPhieuBoQua.trim().isEmpty())
                        ? null
                        : maPhieuBoQua.trim();
        return dao.layDanhSachSerialConDuocTra(
                maHoaDon.trim(), maSanPham.trim(), laQuaTang, boQua);
    }

    public void kiemTraPhieuHopLe(String hd, String lyDo, List<ChiTietDoiTra> ds)
            throws SQLException {
        if (hd == null || hd.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn hóa đơn gốc cần lập phiếu đổi trả.");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do đổi trả.");
        }
        if (lyDo.trim().length() > 255) {
            throw new IllegalArgumentException("Lý do đổi trả không được vượt quá 255 ký tự.");
        }
        if (ds == null || ds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu đổi trả phải có ít nhất một dòng sản phẩm trả.");
        }
        List<String> khoaDong = new ArrayList<>();
        List<String> dsSerialDaGap = new ArrayList<>();
        for (int i = 0; i < ds.size(); i++) {
            ChiTietDoiTra d = ds.get(i);
            if (d == null
                    || d.getChiTietHoaDon() == null
                    || d.getChiTietHoaDon().getSanPham() == null
                    || d.getChiTietHoaDon().getSanPham().getMaSanPham() == null
                    || d.getChiTietHoaDon().getSanPham().getMaSanPham().trim().isEmpty()
                    || d.getSoLuongTra() <= 0) {
                throw new IllegalArgumentException("Số lượng trả trên từng dòng phải lớn hơn 0.");
            }
            String maSP = d.getChiTietHoaDon().getSanPham().getMaSanPham().trim();
            String tenSP = d.getChiTietHoaDon().getSanPham().getTenSanPham();
            if (tenSP == null || tenSP.trim().isEmpty()) {
                tenSP = maSP;
            }
            if (d.getTinhTrangHang() == null || d.getTinhTrangHang().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Vui lòng ghi rõ tình trạng tiếp nhận cho '" + tenSP + "'.");
            }
            String khoa =
                    maSP.toUpperCase(Locale.ROOT)
                            + "|"
                            + (d.isLaQuaTang() ? "1" : "0")
                            + "|"
                            + (d.isNguyenVen() ? "NV" : "LOI");
            if (khoaDong.contains(khoa)) {
                throw new IllegalArgumentException(
                        "Dòng sản phẩm '"
                                + tenSP
                                + "' cùng tình trạng bị trùng trong phiếu đổi trả.");
            }
            khoaDong.add(khoa);
            if (d.getChiTietHoaDon().getSanPham().isQuanLySerial()) {
                List<String> serialTra = d.tachDanhSachSerialTra();
                if (serialTra.size() != d.getSoLuongTra()) {
                    throw new IllegalArgumentException(
                            "Sản phẩm '"
                                    + tenSP
                                    + "' cần chọn đủ "
                                    + d.getSoLuongTra()
                                    + " mã Serial/IMEI hoàn trả.");
                }
                for (int j = 0; j < serialTra.size(); j++) {
                    String srChuan = serialTra.get(j).trim().toUpperCase(Locale.ROOT);
                    if (dsSerialDaGap.contains(srChuan)) {
                        throw new IllegalArgumentException(
                                "Trùng mã Serial '"
                                        + serialTra.get(j)
                                        + "' giữa các dòng trong cùng phiếu đổi trả.");
                    }
                    dsSerialDaGap.add(srChuan);
                }
            }
        }
    }

    public String luu(String id, String hd, String lyDo, List<ChiTietDoiTra> ds, TaiKhoan tk)
            throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        kiemTraPhieuHopLe(hd, lyDo, ds);
        String maPhieu = (id == null || id.trim().isEmpty()) ? null : id.trim();
        return dao.luu(maPhieu, hd.trim(), lyDo.trim(), ds, tk);
    }

    public void xoa(String id, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn phiếu đổi trả cần xóa.");
        }
        dao.xoa(id.trim(), tk);
    }

    public void duyet(String id, boolean chapNhan, String lyDo, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn phiếu đổi trả cần duyệt.");
        }
        if (!chapNhan && (lyDo == null || lyDo.trim().isEmpty())) {
            throw new IllegalArgumentException(
                    "Khi từ chối phiếu đổi trả phải nhập lý do từ chối.");
        }
        dao.duyet(id.trim(), chapNhan, lyDo, tk);
    }

    public int soConTra(String hd, String sp) throws SQLException {
        if (hd == null || hd.trim().isEmpty() || sp == null || sp.trim().isEmpty()) {
            return 0;
        }
        return dao.soConTra(hd.trim(), sp.trim());
    }

    public int soConTra(String hd, String sp, boolean laQuaTang, String maPhieuBoQua)
            throws SQLException {
        if (hd == null || hd.trim().isEmpty() || sp == null || sp.trim().isEmpty()) {
            return 0;
        }
        String boQua =
                (maPhieuBoQua == null || maPhieuBoQua.trim().isEmpty())
                        ? null
                        : maPhieuBoQua.trim();
        return dao.soConTra(hd.trim(), sp.trim(), laQuaTang, boQua);
    }

    public void xacNhanDaChi(String id, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn phiếu đổi trả cần đối soát khoản chi.");
        }
        dao.xacNhanDaChi(id.trim(), tk);
    }

    public double duTinh(String id, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn phiếu đổi trả cần dự tính.");
        }
        return dao.duTinh(id.trim(), tk);
    }

    public double hoanTat(String id, double daXacNhan, TaiKhoan tk) throws SQLException {
        if (tk == null) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản thao tác.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn phiếu đổi trả cần hoàn tất.");
        }
        return dao.hoanTat(id.trim(), daXacNhan, tk);
    }

    public List<PhieuDoiTra> timTheoPhanCongHoanTien(String maPhanCong) throws SQLException {
        return dao.timTheoPhanCongHoanTien(maPhanCong);
    }
}
