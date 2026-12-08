package bus;

import dao.BaoCao_DAO;
import entity.HoaDon;
import entity.TaiKhoan;
import until.InHoaDon;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BaoCao_BUS {
    private final BaoCao_DAO dao = new BaoCao_DAO();

    public List<Object[]> doanhThu(LocalDate tu, LocalDate den, TaiKhoan tk) throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian báo cáo doanh thu không hợp lệ.");
        }
        return dao.doanhThu(tu, den, tk);
    }

    public List<Object[]> doanhThuCaNhan(LocalDate tu, LocalDate den, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian báo cáo doanh thu cá nhân không hợp lệ.");
        }
        return dao.doanhThuCaNhan(tu, den, tk);
    }

    public List<Object[]> sanPhamCaNhan(
            LocalDate tu, LocalDate den, String loaiLoc, String hangLoc, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian báo cáo sản phẩm cá nhân không hợp lệ.");
        }
        return dao.sanPhamCaNhan(tu, den, loaiLoc, hangLoc, tk);
    }

    public List<Object[]> sanPham(LocalDate tu, LocalDate den, TaiKhoan tk) throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian báo cáo sản phẩm không hợp lệ.");
        }
        return dao.sanPham(tu, den, tk);
    }

    public List<Object[]> chiTietSanPhamVaLoiNhuan(
            LocalDate tu, LocalDate den, String loaiLoc, String hangLoc, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian phân tích sản phẩm không hợp lệ.");
        }
        return dao.chiTietSanPhamVaLoiNhuan(tu, den, loaiLoc, hangLoc, tk);
    }

    public List<Object[]> hieuSuatNhanVien(LocalDate tu, LocalDate den, TaiKhoan tk)
            throws SQLException {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new SQLException("Khoảng thời gian báo cáo nhân viên không hợp lệ.");
        }
        return dao.hieuSuatNhanVien(tu, den, tk);
    }

    /**
     * Tổng hợp theo từng Ngành hàng từ danh sách chi tiết sản phẩm.
     * Mỗi phần tử Object[6]: [0: loaiHang, 1: soSP, 2: tongTon, 3: slBan, 4: doanhThu, 5: loiNhuanGop].
     */
    public List<Object[]> tongHopTheoNganhHang(List<Object[]> chiTietSP) {
        List<Object[]> dsNganh = new ArrayList<>();
        if (chiTietSP == null) return dsNganh;

        for (int i = 0; i < chiTietSP.size(); i++) {
            Object[] r = chiTietSP.get(i);
            String loai = r[2] == null ? "Khác" : String.valueOf(r[2]);
            Object[] nhom = null;
            for (int j = 0; j < dsNganh.size(); j++) {
                if (loai.equalsIgnoreCase(String.valueOf(dsNganh.get(j)[0]))) {
                    nhom = dsNganh.get(j);
                    break;
                }
            }
            if (nhom == null) {
                nhom =
                        new Object[] {
                            loai,
                            Integer.valueOf(0),
                            Integer.valueOf(0),
                            Integer.valueOf(0),
                            Double.valueOf(0.0),
                            Double.valueOf(0.0)
                        };
                dsNganh.add(nhom);
            }
            nhom[1] = Integer.valueOf(((Number) nhom[1]).intValue() + 1);
            nhom[2] = Integer.valueOf(((Number) nhom[2]).intValue() + ((Number) r[4]).intValue());
            nhom[3] = Integer.valueOf(((Number) nhom[3]).intValue() + ((Number) r[5]).intValue());
            nhom[4] =
                    Double.valueOf(
                            HoaDon.lamTronTien(
                                    ((Number) nhom[4]).doubleValue()
                                            + ((Number) r[7]).doubleValue()));
            nhom[5] =
                    Double.valueOf(
                            HoaDon.lamTronTien(
                                    ((Number) nhom[5]).doubleValue()
                                            + ((Number) r[9]).doubleValue()));
        }

        dsNganh.sort(
                new Comparator<Object[]>() {
                    @Override
                    public int compare(Object[] a, Object[] b) {
                        int cmp =
                                Double.compare(
                                        ((Number) b[4]).doubleValue(),
                                        ((Number) a[4]).doubleValue());
                        if (cmp != 0) return cmp;
                        return Integer.compare(
                                ((Number) b[2]).intValue(), ((Number) a[2]).intValue());
                    }
                });
        return dsNganh;
    }

    /**
     * Gộp chuỗi thời gian theo từng ngày (yyyy-MM-dd) từ bảng doanhThu để vẽ biểu đồ cột.
     * Mỗi phần tử Object[3]: [0: ngayStr, 1: tongThuNgay, 2: tongHoanNgay].
     */
    public List<Object[]> chuoiDoanhThuTheoNgay(List<Object[]> dsDoanhThu) {
        List<Object[]> theoNgay = new ArrayList<>();
        if (dsDoanhThu == null) return theoNgay;

        for (int i = 0; i < dsDoanhThu.size(); i++) {
            Object[] r = dsDoanhThu.get(i);
            String ngay = String.valueOf(r[0]);
            Object[] muc = null;
            for (int j = 0; j < theoNgay.size(); j++) {
                if (ngay.equals(theoNgay.get(j)[0])) {
                    muc = theoNgay.get(j);
                    break;
                }
            }
            if (muc == null) {
                muc = new Object[] {ngay, Double.valueOf(0.0), Double.valueOf(0.0)};
                theoNgay.add(muc);
            }
            muc[1] =
                    Double.valueOf(
                            HoaDon.lamTronTien(
                                    ((Number) muc[1]).doubleValue()
                                            + ((Number) r[3]).doubleValue()));
            muc[2] =
                    Double.valueOf(
                            HoaDon.lamTronTien(
                                    ((Number) muc[2]).doubleValue()
                                            + ((Number) r[4]).doubleValue()));
        }
        return theoNgay;
    }

    /**
     * Sinh danh sách Gợi ý điều hành thông minh (Actionable Insights) dựa trên số liệu thực tế kỳ báo cáo.
     */
    public List<String> taoGoiYDieuHanh(
            List<Object[]> dsDoanhThu,
            List<Object[]> chiTietSP,
            List<Object[]> dsNganh,
            List<Object[]> dsNhanVien) {
        List<String> goiY = new ArrayList<>();

        double tongThu = 0.0;
        double tongHoan = 0.0;
        double thuTienMat = 0.0;
        double thuQR = 0.0;
        int tongDon = 0;
        if (dsDoanhThu != null) {
            for (int i = 0; i < dsDoanhThu.size(); i++) {
                Object[] r = dsDoanhThu.get(i);
                int soDon = ((Number) r[2]).intValue();
                double thu = ((Number) r[3]).doubleValue();
                double hoan = ((Number) r[4]).doubleValue();
                String ht = r[1] == null ? "" : String.valueOf(r[1]);
                tongDon += soDon;
                tongThu += thu;
                tongHoan += hoan;
                if (ht.contains("QR")) {
                    thuQR += thu;
                } else {
                    thuTienMat += thu;
                }
            }
        }

        // 1. Ngành hàng chủ lực
        if (dsNganh != null && !dsNganh.isEmpty() && ((Number) dsNganh.get(0)[4]).doubleValue() > 0) {
            Object[] topNganh = dsNganh.get(0);
            goiY.add(
                    "Ngành hàng chủ lực: Nhóm '"
                            + topNganh[0]
                            + "' dẫn đầu với doanh thu hàng "
                            + InHoaDon.tien(((Number) topNganh[4]).doubleValue())
                            + " đ ("
                            + topNganh[3]
                            + " sản phẩm bán ra, lợi nhuận gộp ước tính "
                            + InHoaDon.tien(((Number) topNganh[5]).doubleValue())
                            + " đ).");
        } else {
            goiY.add(
                    "Doanh thu ngành hàng: Chưa phát sinh hóa đơn hoàn tất trong khoảng ngày đang chọn"
                            + " — có thể mở rộng kỳ sang '30 ngày' hoặc 'Năm nay' để xem xu hướng.");
        }

        // 2. Cảnh báo tồn đọng cần xả khuyến mãi
        int soSPTonLau = 0;
        int soSPSapHet = 0;
        String tenTonLauDau = null;
        String tenSapHetDau = null;
        if (chiTietSP != null) {
            for (int i = 0; i < chiTietSP.size(); i++) {
                Object[] r = chiTietSP.get(i);
                String dg = String.valueOf(r[12]);
                if ("Tồn đọng chậm luân chuyển".equals(dg)) {
                    soSPTonLau++;
                    if (tenTonLauDau == null) {
                        tenTonLauDau = r[0] + " (" + r[1] + ", tồn " + r[10] + " ngày)";
                    }
                } else if ("Sắp hết hàng".equals(dg) || "Hết hàng".equals(dg)) {
                    soSPSapHet++;
                    if (tenSapHetDau == null) {
                        tenSapHetDau = r[0] + " (" + r[1] + ", còn " + r[4] + ")";
                    }
                }
            }
        }
        if (soSPTonLau > 0) {
            goiY.add(
                    "Giải phóng vốn đọng: Có "
                            + soSPTonLau
                            + " mặt hàng tồn kho ≥ 30 ngày chậm luân chuyển (tiêu biểu: "
                            + tenTonLauDau
                            + ") → Đề xuất gắn vào Chương trình Khuyến mãi giảm giá / Mua tặng.");
        } else {
            goiY.add("Tồn kho luân chuyển tốt: Không có mặt hàng nào bị ứ đọng quá ngưỡng cảnh báo.");
        }

        // 3. Cảnh báo nhập hàng bổ sung
        if (soSPSapHet > 0) {
            goiY.add(
                    "Bổ sung nguồn hàng: Phát hiện "
                            + soSPSapHet
                            + " mặt hàng chạm ngưỡng tồn thấp ≤ 5 (tiêu biểu: "
                            + tenSapHetDau
                            + ") → Cần lập Phiếu nhập hàng sớm để không đứt hàng tại quầy POS.");
        }

        // 4. Hiệu suất nhân viên
        if (dsNhanVien != null
                && !dsNhanVien.isEmpty()
                && ((Number) dsNhanVien.get(0)[5]).doubleValue() > 0) {
            Object[] topNV = dsNhanVien.get(0);
            goiY.add(
                    "Nhân sự dẫn đầu kỳ: "
                            + topNV[1]
                            + " ("
                            + topNV[0]
                            + ") đạt doanh thu thuần "
                            + InHoaDon.tien(((Number) topNV[5]).doubleValue())
                            + " đ trên "
                            + topNV[2]
                            + " hóa đơn.");
        }

        // 5. Dòng tiền & Tỷ lệ hoàn trả
        if (tongThu > 0) {
            double tyLeHoan = Math.round((tongHoan * 1000.0) / tongThu) / 10.0;
            double tyLeQR = Math.round((thuQR * 1000.0) / tongThu) / 10.0;
            String nhanXetHoan =
                    tyLeHoan >= 8.0
                            ? " (Tỷ lệ hoàn khá cao, cần rà soát kỹ lý do đổi trả & khâu tư vấn)."
                            : " (Tỷ lệ hoàn nằm trong ngưỡng kiểm soát tốt).";
            goiY.add(
                    "Cơ cấu thanh toán & Đổi trả: Chuyển khoản QR chiếm "
                            + tyLeQR
                            + "% tổng thu ("
                            + InHoaDon.tien(thuQR)
                            + " đ vào thẳng NH), Tiền mặt thu tại két "
                            + InHoaDon.tien(thuTienMat)
                            + " đ · Tỷ lệ hoàn trả: "
                            + tyLeHoan
                            + "%"
                            + nhanXetHoan);
        }

        return goiY;
    }
}
