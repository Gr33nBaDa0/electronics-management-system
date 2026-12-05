package until;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.parser.resources.ResourcePolicy;
import com.github.weisj.jsvg.view.FloatSize;

import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimplePrintServiceExporterConfiguration;

import java.awt.Color;
import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;

public final class InHoaDon {
    private static final String TEN_CUA_HANG = "SIÊU THỊ ĐIỆN MÁY GREENSMART",
            DIA_CHI_CUA_HANG = "12 Nguyễn Văn Bảo, Gò Vấp, TP.HCM",
            SDT_CUA_HANG = "0343 519 459",
            MST_CUA_HANG = "0303217354";

    public static String noiDung(HoaDon h, List<ChiTietHoaDon> ds) {
        String tenKM = tenKhuyenMaiHienThi(h);
        String tenNV =
                (h.getNhanVien() == null
                                || h.getNhanVien().getHoTen() == null
                                || h.getNhanVien().getHoTen().trim().isEmpty())
                        ? "Thu ngân tại quầy"
                        : h.getNhanVien().getHoTen().trim();
        String tenKH = "Khách lẻ";
        if (h.getKhachHang() != null
                && h.getKhachHang().getHoTen() != null
                && !h.getKhachHang().getHoTen().trim().isEmpty()) {
            tenKH = h.getKhachHang().getHoTen().trim();
            if (h.getKhachHang().getSoDienThoai() != null
                    && !h.getKhachHang().getSoDienThoai().trim().isEmpty()) {
                tenKH += " - " + h.getKhachHang().getSoDienThoai().trim();
            }
        }
        StringBuilder s = new StringBuilder("SIÊU THỊ ĐIỆN MÁY GREENSMART — PHIẾU THANH TOÁN\n\n");
        s.append("Số phiếu: ")
                .append(h.getMaHoaDon())
                .append("\nNgày giờ: ")
                .append(GiaoDien.ngayGioVN(h.getNgayLap()))
                .append("\nThu ngân: ")
                .append(tenNV)
                .append("\nKhách hàng: ")
                .append(tenKH)
                .append("\nTrạng thái: ")
                .append(h.getTrangThaiThanhToan())
                .append("\nThanh toán: ")
                .append(h.getHinhThucThanhToan() == null ? "—" : h.getHinhThucThanhToan())
                .append("\nKhuyến mãi: ")
                .append(tenKM)
                .append("\n\n");
        for (int i = 0; i < ds.size(); i++) {
            ChiTietHoaDon d = ds.get(i);
            String tenSP =
                    (d.isLaQuaTang() ? "[Quà tặng KM] " : "")
                            + d.getSanPham().getTenSanPham();
            s.append(i + 1)
                    .append(". ")
                    .append(tenSP)
                    .append("\n  ")
                    .append(d.getSoLuong())
                    .append(" x ")
                    .append(d.isLaQuaTang() ? "0 đ" : tien(d.getDonGia()) + " đ")
                    .append(" = ")
                    .append(d.isLaQuaTang() ? "0 đ" : tien(d.getTienHang()) + " đ")
                    .append("\n");
            if (d.getDanhSachSerial() != null && !d.getDanhSachSerial().trim().isEmpty()) {
                s.append("  IMEI/Serial: ")
                        .append(d.getDanhSachSerial().trim().replace(";", "; "))
                        .append("\n");
            }
        }
        s.append("\nTổng tiền hàng: ")
                .append(tien(h.getTongTienHang(ds)))
                .append(" đ\nGiảm khuyến mãi (")
                .append(tenKM)
                .append("): ")
                .append(tien(h.getTongGiamKhuyenMai(ds)))
                .append(" đ\nĐiểm quy đổi: ")
                .append(h.getDiemSuDung())
                .append(" điểm (-")
                .append(tien(h.getTienGiamTuDiem()))
                .append(" đ)\nThuế GTGT (VAT): ")
                .append(tien(h.getTienVAT(ds)))
                .append(" đ\nTỔNG THANH TOÁN: ")
                .append(tien(h.getTongThanhToan(ds)))
                .append(" đ\n\nCảm ơn Quý khách đã mua sắm tại GreenSmart!");
        return s.toString();
    }

    private static String tenKhuyenMaiHienThi(HoaDon hd) {
        if (hd == null || hd.getKhuyenMai() == null) {
            if (hd != null && hd.getSoTienGiamKM() > 0) {
                return "Ưu đãi hóa đơn";
            }
            return "Không";
        }
        ChuongTrinhKhuyenMai km = hd.getKhuyenMai();
        if (km.getTenChuongTrinh() != null && !km.getTenChuongTrinh().trim().isEmpty()) {
            return km.getTenChuongTrinh().trim();
        }
        return "Ưu đãi tại quầy";
    }

    private static HoaDon taoHoaDonTamTuDanhSach(List<ChiTietHoaDon> ds, int diem, double thue) {
        HoaDon h = new HoaDon();
        h.setDiemSuDung(diem);
        h.setThueSuatVAT(thue);
        if (ds != null && !ds.isEmpty() && ds.get(0) != null && ds.get(0).getHoaDon() != null) {
            HoaDon goc = ds.get(0).getHoaDon();
            h.setKhuyenMai(goc.getKhuyenMai());
            h.setSoTienGiamKM(goc.getSoTienGiamKM());
        }
        return h;
    }

    public static final double MOT_DIEM = 1000.0;

    public static double tron(double n) {
        return HoaDon.lamTronTien(n);
    }

    public static int soSanhTien(double a, double b) {
        return HoaDon.soSanhTien(a, b);
    }

    public static double tongHang(List<ChiTietHoaDon> ds) {
        return new HoaDon().getTongTienHang(ds);
    }

    public static double sauKhuyenMai(List<ChiTietHoaDon> ds) {
        return taoHoaDonTamTuDanhSach(ds, 0, 0.0).getTongTienSauKhuyenMai(ds);
    }

    public static int diemToiDa(double sauGiam, int soDu) {
        return HoaDon.tinhDiemSuDungToiDa(sauGiam, soDu);
    }

    public static double vat(List<ChiTietHoaDon> ds, int diem, double thue) {
        return taoHoaDonTamTuDanhSach(ds, diem, thue).getTienVAT(ds);
    }

    public static double phaiTra(List<ChiTietHoaDon> ds, int diem, double thue) {
        return taoHoaDonTamTuDanhSach(ds, diem, thue).getTongThanhToan(ds);
    }

    public static int diemCong(double thanhToan) {
        return HoaDon.tinhDiemDuocCong(thanhToan);
    }

    public static double luyKe(double giaTri, int daTra, int tongSoLuong) {
        return entity.ChiTietDoiTra.tienLuyKe(giaTri, daTra, tongSoLuong);
    }

    public static List<Object[]> phanBo(List<ChiTietHoaDon> ds, int diem, double thue) {
        return taoHoaDonTamTuDanhSach(ds, diem, thue).phanBoTienThucTra(ds);
    }

    public static String tien(double n) {
        return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US))
                .format(tron(n));
    }

    public static double soTien(String s) {
        double giaTri = Double.parseDouble(s.trim().replace(",", ""));
        if (!Double.isFinite(giaTri) || !Double.isFinite(giaTri * 100.0))
            throw new NumberFormatException("Số tiền không hợp lệ.");
        return tron(giaTri);
    }

    public static void kiemTraCauHinhQR() throws SQLException {
        if (!docThietLap("payment.bankBin", "").matches("\\d{6}")
                || !docThietLap("payment.account", "").matches("\\d{4,30}")
                || docThietLap("payment.accountName", "").isEmpty())
            throw new SQLException(
                    "Chưa điền đúng BIN ngân hàng, tài khoản và tên chủ tài khoản tại màn Sao lưu /"
                            + " thiết lập.");
    }

    public static String urlQR(String ma, double tien) throws Exception {
        kiemTraCauHinhQR();
        if (!Double.isFinite(tien)
                || tien <= 0
                || tien != Math.rint(tien)
                || tien > 9999999999999.0)
            throw new SQLException(
                    "QR ngân hàng yêu cầu số tiền nguyên VND dương, tối đa 13 chữ số. Chọn tiền mặt"
                            + " nếu hóa đơn có phần lẻ.");
        return "https://img.vietqr.io/image/"
                + docThietLap("payment.bankBin", "")
                + "-"
                + docThietLap("payment.account", "")
                + "-compact2.png?amount="
                + Long.toString((long) tien)
                + "&addInfo="
                + URLEncoder.encode(ma, "UTF-8")
                + "&accountName="
                + URLEncoder.encode(docThietLap("payment.accountName", ""), "UTF-8");
    }

    public static BufferedImage taoQR(String ma, double tien) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlQR(ma, tien)).openConnection();
        c.setConnectTimeout(7000);
        c.setReadTimeout(7000);
        c.setRequestProperty("Accept", "image/png,image/svg+xml;q=0.9");
        c.setRequestProperty("User-Agent", "GreenSmart/1.0");
        try {
            int code = c.getResponseCode();
            if (code == 429 || code >= 500)
                throw new IOException(
                        "Dịch vụ QR tạm thời chưa đáp ứng (HTTP " + code + "). Hãy thử lại sau.");
            if (code != HttpURLConnection.HTTP_OK)
                throw new IOException(
                        "Không tạo được QR (HTTP "
                                + code
                                + "). Kiểm tra BIN ngân hàng và số tài khoản ở Sao lưu / thiết"
                                + " lập.");
            try (InputStream in = c.getInputStream()) {
                byte[] data = in.readNBytes(2_000_001);
                if (data.length > 2_000_000) throw new IOException("Ảnh QR trả về quá lớn.");
                return docAnhQR(data);
            }
        } catch (java.net.SocketTimeoutException e) {
            throw new IOException(
                    "Dịch vụ QR phản hồi quá thời gian. Kiểm tra mạng rồi thử lại.", e);
        } catch (java.net.UnknownHostException e) {
            throw new IOException("Không kết nối được dịch vụ QR. Kiểm tra Internet.", e);
        } finally {
            c.disconnect();
        }
    }

    private static BufferedImage docAnhQR(byte[] data) throws IOException {
        BufferedImage anh = ImageIO.read(new ByteArrayInputStream(data));
        if (anh != null) return anh;
        try {
            LoaderContext context =
                    LoaderContext.builder()
                            .externalResourcePolicy(ResourcePolicy.DENY_EXTERNAL)
                            .build();
            SVGDocument svg = new SVGLoader().load(new ByteArrayInputStream(data), null, context);
            if (svg == null)
                throw new IOException("Dịch vụ QR không trả ảnh PNG hoặc SVG hợp lệ.");
            FloatSize size = svg.size();
            if (!Float.isFinite(size.width)
                    || !Float.isFinite(size.height)
                    || size.width <= 0
                    || size.height <= 0
                    || size.width > 2000
                    || size.height > 2000)
                throw new IOException("Kích thước ảnh QR không hợp lệ.");
            anh =
                    new BufferedImage(
                            (int) Math.ceil(size.width),
                            (int) Math.ceil(size.height),
                            BufferedImage.TYPE_INT_RGB);
            Graphics2D g = anh.createGraphics();
            try {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, anh.getWidth(), anh.getHeight());
                svg.render(null, g);
            } finally {
                g.dispose();
            }
            return anh;
        } catch (IOException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IOException("Không đọc được ảnh QR từ dịch vụ. Hãy thử lại sau.", e);
        }
    }

    public static File xuatFilePDF(String ma) throws Exception {
        HoaDon h = new bus.HoaDon_BUS().tim(ma);
        if (h == null || !"Đã thanh toán".equals(h.getTrangThaiThanhToan()))
            throw new IllegalArgumentException("Chỉ in hóa đơn đã thanh toán.");
        List<ChiTietHoaDon> ds = new bus.ChiTietHoaDon_BUS().getTheoHoaDon(ma);
        for (entity.NhanVien nv : new bus.NhanVien_BUS().getAllNhanVien())
            if (nv.getMaNhanVien().equals(h.getNhanVien().getMaNhanVien())) h.setNhanVien(nv);
        if (h.getKhachHang() != null)
            for (entity.KhachHang kh : new bus.KhachHang_BUS().getAllKhachHang())
                if (kh.getMaKhachHang().equals(h.getKhachHang().getMaKhachHang()))
                    h.setKhachHang(kh);
        return xuatFilePDF(h, ds);
    }

    public static File xuatFilePDF(HoaDon hd, List<ChiTietHoaDon> gioHang) throws Exception {
        return xuatFilePDF(hd, gioHang, new File("D:/HoaDonGreenSmart"));
    }

    private static final List<Object[]> KHO_MAU_JASPER = new ArrayList<>();

    /** Nguồn dữ liệu JRDataSource thuần mảng/List không phụ thuộc cấu trúc khác. */
    private static final class NguonDuLieuBang implements JRDataSource {
        private final String[] tenTruong;
        private final List<Object[]> cacDong;
        private int chiSo = -1;

        NguonDuLieuBang(String[] tenTruong, List<Object[]> cacDong) {
            this.tenTruong = tenTruong;
            this.cacDong = cacDong == null ? new ArrayList<>() : cacDong;
        }

        @Override
        public boolean next() throws JRException {
            chiSo++;
            return chiSo < cacDong.size();
        }

        @Override
        public Object getFieldValue(JRField truong) throws JRException {
            if (chiSo < 0 || chiSo >= cacDong.size() || truong == null) {
                return null;
            }
            String ten = truong.getName();
            Object[] dong = cacDong.get(chiSo);
            for (int i = 0; i < tenTruong.length && i < dong.length; i++) {
                if (tenTruong[i].equals(ten)) {
                    return dong[i];
                }
            }
            return null;
        }
    }

    private static synchronized JasperReport napMauJasper(String duongDanJrxml) throws Exception {
        for (int i = 0; i < KHO_MAU_JASPER.size(); i++) {
            Object[] cap = KHO_MAU_JASPER.get(i);
            if (duongDanJrxml.equals(cap[0])) {
                return (JasperReport) cap[1];
            }
        }
        JasperReport mau;
        File tep = new File(duongDanJrxml);
        if (tep.isFile()) {
            try (InputStream in = new FileInputStream(tep)) {
                mau = JasperCompileManager.compileReport(in);
            }
        } else {
            String cpPath = duongDanJrxml.startsWith("/") ? duongDanJrxml : "/" + duongDanJrxml;
            try (InputStream in = InHoaDon.class.getResourceAsStream(cpPath)) {
                if (in == null) {
                    throw new IOException("Không tìm thấy mẫu JasperReports: " + duongDanJrxml);
                }
                mau = JasperCompileManager.compileReport(in);
            }
        }
        KHO_MAU_JASPER.add(new Object[] {duongDanJrxml, mau});
        return mau;
    }

    /** Biên dịch/nạp mẫu .jrxml và xuất thẳng ra file PDF bằng JasperReports (LGPL miễn phí). */
    public static File xuatJasperRaPDF(
            String duongDanJrxml, String[] tenTruong, List<Object[]> cacDong, File fileDich)
            throws Exception {
        if (fileDich == null) {
            throw new IllegalArgumentException("Đường dẫn lưu PDF không hợp lệ.");
        }
        if (fileDich.getParentFile() != null) {
            Files.createDirectories(fileDich.getParentFile().toPath());
        }
        JasperReport mau = napMauJasper(duongDanJrxml);
        JasperPrint banIn =
                JasperFillManager.fillReport(
                        mau, null, new NguonDuLieuBang(tenTruong, cacDong));
        JasperExportManager.exportReportToPdfFile(banIn, fileDich.getAbsolutePath());
        return fileDich;
    }

    public static boolean laMayInAoLuuFile(String tenMayIn) {
        if (tenMayIn == null || tenMayIn.trim().isEmpty()) return true;
        String t = tenMayIn.trim().toLowerCase(Locale.ROOT);
        return t.contains("print to pdf")
                || t.contains("xps")
                || t.contains("onenote")
                || t.contains("fax")
                || t.contains("adobe pdf")
                || t.contains("foxit");
    }

    private static boolean laMayInBillNhiet(String tenMayIn) {
        if (tenMayIn == null) return false;
        String t = tenMayIn.toLowerCase(Locale.ROOT);
        return t.contains("80")
                || t.contains("58")
                || t.contains("pos")
                || t.contains("xp-")
                || t.contains("xprinter")
                || t.contains("thermal")
                || t.contains("receipt")
                || t.contains("tm-t")
                || t.contains("zywell")
                || t.contains("k80")
                || t.contains("k57");
    }

    /**
     * Trả về danh sách tên máy in trên Windows, ưu tiên đưa máy in bill nhiệt (POS/XP/80/58) và máy
     * in vật lý mặc định lên đầu danh sách để thu ngân không phải chọn lại.
     */
    public static List<String> danhSachTenMayIn() {
        List<String> uuTienBill = new ArrayList<>();
        List<String> mayVatLyKhac = new ArrayList<>();
        List<String> mayAo = new ArrayList<>();
        try {
            PrintService macDinh = PrintServiceLookup.lookupDefaultPrintService();
            String tenMD = macDinh == null ? "" : macDinh.getName();
            PrintService[] tatCa = PrintServiceLookup.lookupPrintServices(null, null);
            if (tatCa != null) {
                for (int i = 0; i < tatCa.length; i++) {
                    String ten = tatCa[i].getName();
                    if (ten == null || ten.trim().isEmpty()) continue;
                    if (laMayInBillNhiet(ten)) {
                        uuTienBill.add(ten);
                    } else if (laMayInAoLuuFile(ten)) {
                        mayAo.add(ten);
                    } else if (ten.equals(tenMD)) {
                        mayVatLyKhac.add(0, ten);
                    } else {
                        mayVatLyKhac.add(ten);
                    }
                }
            }
        } catch (Exception ignore) {
        }
        List<String> ketQua = new ArrayList<>();
        ketQua.addAll(uuTienBill);
        ketQua.addAll(mayVatLyKhac);
        ketQua.addAll(mayAo);
        return ketQua;
    }

    private static PrintService timDichVuMayIn(String tenMayIn) {
        if (tenMayIn == null || tenMayIn.trim().isEmpty()) {
            return PrintServiceLookup.lookupDefaultPrintService();
        }
        PrintService[] tatCa = PrintServiceLookup.lookupPrintServices(null, null);
        if (tatCa != null) {
            for (int i = 0; i < tatCa.length; i++) {
                if (tenMayIn.trim().equalsIgnoreCase(tatCa[i].getName())) {
                    return tatCa[i];
                }
            }
        }
        return PrintServiceLookup.lookupDefaultPrintService();
    }

    /**
     * Vừa lưu bản PDF cuộn nhiệt (BillNhiet_<ma>.pdf), vừa bắn lệnh in trực tiếp xuống máy in nhiệt
     * vật lý qua JRPrintServiceExporter nếu máy in hợp lệ.
     * Trả về Object[3]: [0: File billPdf, 1: Boolean daInRaMayVatLy, 2: String thongDiep].
     */
    public static Object[] xuatVaInBillNhiet(
            String maHoaDon,
            boolean kho80mm,
            String tenMayIn,
            double tienKhachDua,
            double tienThua,
            boolean guiLenhMayIn)
            throws Exception {
        HoaDon hd = new bus.HoaDon_BUS().tim(maHoaDon);
        if (hd == null || !"Đã thanh toán".equals(hd.getTrangThaiThanhToan())) {
            throw new IllegalArgumentException("Chỉ in phiếu cho hóa đơn đã thanh toán.");
        }
        List<ChiTietHoaDon> gioHang = new bus.ChiTietHoaDon_BUS().getTheoHoaDon(maHoaDon);
        for (entity.NhanVien nv : new bus.NhanVien_BUS().getAllNhanVien()) {
            if (nv.getMaNhanVien().equals(hd.getNhanVien().getMaNhanVien())) hd.setNhanVien(nv);
        }
        if (hd.getKhachHang() != null) {
            for (entity.KhachHang kh : new bus.KhachHang_BUS().getAllKhachHang()) {
                if (kh.getMaKhachHang().equals(hd.getKhachHang().getMaKhachHang())) {
                    hd.setKhachHang(kh);
                }
            }
        }

        File folder = new File("D:/HoaDonGreenSmart");
        try {
            Files.createDirectories(folder.toPath());
        } catch (Exception ex) {
            folder = new File("HoaDonGreenSmart");
            Files.createDirectories(folder.toPath());
        }
        String maSach = hd.getMaHoaDon().replaceAll("[^A-Za-z0-9_-]", "_");
        File fileBillPdf =
                new File(folder, "BillNhiet_" + (kho80mm ? "80mm_" : "58mm_") + maSach + ".pdf");

        String tenKH = hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen();
        if (tenKH == null || tenKH.isBlank()) tenKH = "Khách thành viên";
        String sdtKH = hd.getKhachHang() == null ? "" : hd.getKhachHang().getSoDienThoai();
        String khachHienThi = tenKH + (sdtKH == null || sdtKH.isBlank() ? "" : " - " + sdtKH);
        String tenNV = hd.getNhanVien() == null ? "Thu ngân" : hd.getNhanVien().getHoTen();
        if (tenNV == null || tenNV.isBlank()) {
            tenNV = "Thu ngân tại quầy";
        }
        String pttt = hd.getHinhThucThanhToan() == null ? "Tiền mặt" : hd.getHinhThucThanhToan();
        String ngayStr =
                hd.getNgayLap() == null
                        ? ""
                        : hd.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String tenKM = tenKhuyenMaiHienThi(hd);

        double tienHang = hd.getTongTienHang(gioHang);
        double giamGia = hd.getTongGiamKhuyenMai(gioHang);
        double tienDiem = hd.getTienGiamTuDiem();
        double tienVAT = hd.getTienVAT(gioHang);
        double thanhToan = hd.getTongThanhToan(gioHang);

        String dongTienKhach;
        if ("Tiền mặt".equals(pttt) && tienKhachDua > 0) {
            dongTienKhach =
                    "Khách đưa: "
                            + tien(tienKhachDua)
                            + " đ  |  Tiền thừa: "
                            + tien(Math.max(0.0, tienThua))
                            + " đ";
        } else {
            dongTienKhach = "Hình thức: " + pttt + " (Đã thu đủ)";
        }

        String[] tenTruong = {
            "cuaHang",
            "diaChiSDT",
            "maHoaDon",
            "ngayLap",
            "khachHang",
            "nhanVien",
            "thanhToan",
            "khuyenMai",
            "tenSanPham",
            "dongSLDonGia",
            "thanhTien",
            "tongTienHang",
            "giamKhuyenMai",
            "diemSuDung",
            "vat",
            "tongThanhToan",
            "dongTienKhach"
        };

        List<Object[]> cacDong = new ArrayList<>();
        for (int i = 0; i < gioHang.size(); i++) {
            ChiTietHoaDon ct = gioHang.get(i);
            String moTaSP =
                    (i + 1)
                            + ". "
                            + (ct.isLaQuaTang() ? "[Quà tặng] " : "")
                            + ct.getSanPham().getTenSanPham();
            if (ct.getDanhSachSerial() != null && !ct.getDanhSachSerial().trim().isEmpty()) {
                moTaSP += "\n   IMEI/SN: " + ct.getDanhSachSerial().trim().replace(";", "; ");
            }
            String dongSL =
                    "   "
                            + ct.getSoLuong()
                            + " x "
                            + (ct.isLaQuaTang() ? "0" : tien(ct.getDonGia()));
            String thanhTienTxt = ct.isLaQuaTang() ? "0 đ" : tien(ct.getTienHang()) + " đ";

            cacDong.add(
                    new Object[] {
                        TEN_CUA_HANG,
                        DIA_CHI_CUA_HANG + "\nĐT: " + SDT_CUA_HANG + " · MST: " + MST_CUA_HANG,
                        hd.getMaHoaDon(),
                        ngayStr,
                        khachHienThi,
                        tenNV,
                        pttt,
                        tenKM,
                        moTaSP,
                        dongSL,
                        thanhTienTxt,
                        tien(tienHang) + " đ",
                        (giamGia == 0 ? "0 đ" : "-" + tien(giamGia) + " đ"),
                        (tienDiem == 0 ? "0 đ" : "-" + tien(tienDiem) + " đ"),
                        tien(tienVAT) + " đ",
                        tien(thanhToan) + " đ",
                        dongTienKhach
                    });
        }

        String mauJrxml =
                kho80mm
                        ? "resource/report/HoaDonBillNhiet80.jrxml"
                        : "resource/report/HoaDonBillNhiet58.jrxml";
        JasperReport mau = napMauJasper(mauJrxml);
        JasperPrint banIn =
                JasperFillManager.fillReport(mau, null, new NguonDuLieuBang(tenTruong, cacDong));
        JasperExportManager.exportReportToPdfFile(banIn, fileBillPdf.getAbsolutePath());

        if (!guiLenhMayIn) {
            return new Object[] {fileBillPdf, Boolean.FALSE, "Đã xuất file Bill nhiệt PDF."};
        }

        PrintService dichVu = timDichVuMayIn(tenMayIn);
        if (dichVu == null) {
            return new Object[] {
                fileBillPdf,
                Boolean.FALSE,
                "Chưa phát hiện máy in trên Windows — đã lưu sẵn bản Bill 80mm tại: "
                        + fileBillPdf.getAbsolutePath()
            };
        }
        if (laMayInAoLuuFile(dichVu.getName())) {
            return new Object[] {
                fileBillPdf,
                Boolean.FALSE,
                "Máy đang trỏ tới máy in ảo ("
                        + dichVu.getName()
                        + ") — đã xuất sẵn bản Bill nhiệt xem trước tại: "
                        + fileBillPdf.getAbsolutePath()
            };
        }

        JRPrintServiceExporter exporter = new JRPrintServiceExporter();
        exporter.setExporterInput(new SimpleExporterInput(banIn));
        SimplePrintServiceExporterConfiguration cfg = new SimplePrintServiceExporterConfiguration();
        cfg.setPrintService(dichVu);
        cfg.setDisplayPageDialog(Boolean.FALSE);
        cfg.setDisplayPrintDialog(Boolean.FALSE);
        exporter.setConfiguration(cfg);
        exporter.exportReport();

        return new Object[] {
            fileBillPdf,
            Boolean.TRUE,
            "Đã bắn lệnh in bill thẳng ra máy in: " + dichVu.getName()
        };
    }

    public static File xuatFilePDF(HoaDon hd, List<ChiTietHoaDon> gioHang, File thuMucLuu)
            throws Exception {
        if (hd == null || !"Đã thanh toán".equals(hd.getTrangThaiThanhToan()))
            throw new IllegalArgumentException("Chỉ in hóa đơn đã thanh toán.");
        File folder = thuMucLuu == null ? new File("D:/HoaDonGreenSmart") : thuMucLuu;
        Files.createDirectories(folder.toPath());
        String ma = hd.getMaHoaDon().replaceAll("[^A-Za-z0-9_-]", "_");
        File file = new File(folder, "HoaDon_" + ma + ".pdf");

        String tenKH = hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen();
        if (tenKH == null || tenKH.isBlank()) tenKH = "Khách thành viên";
        String sdtKH = hd.getKhachHang() == null ? "" : hd.getKhachHang().getSoDienThoai();
        String khachHienThi =
                tenKH + (sdtKH == null || sdtKH.isBlank() ? "" : "  |  SĐT: " + sdtKH);
        String tenNV = hd.getNhanVien() == null ? "Thu ngân" : hd.getNhanVien().getHoTen();
        if (tenNV == null || tenNV.isBlank()) {
            tenNV = "Thu ngân tại quầy";
        }
        String pttt = hd.getHinhThucThanhToan() == null ? "Tiền mặt" : hd.getHinhThucThanhToan();
        String ngayStr =
                hd.getNgayLap() == null
                        ? ""
                        : hd.getNgayLap()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String tenKM = tenKhuyenMaiHienThi(hd);

        double tienHang = hd.getTongTienHang(gioHang);
        double giamGia = hd.getTongGiamKhuyenMai(gioHang);
        double tienDiem = hd.getTienGiamTuDiem();
        double truocVAT = hd.getTongTruocVAT(gioHang);
        double tienVAT = hd.getTienVAT(gioHang);
        double thanhToan = hd.getTongThanhToan(gioHang);
        String thueSuat = tien(hd.getThueSuatVAT() * 100.0);

        String nhanKM =
                hd.getKhuyenMai() == null ? "Giảm khuyến mãi: " : "Khuyến mãi (" + tenKM + "): ";
        String giamKMStr = (giamGia == 0 ? "" : "-") + tien(giamGia) + " VND";
        String diemStr =
                "Điểm sử dụng ("
                        + hd.getDiemSuDung()
                        + " điểm): "
                        + (tienDiem == 0 ? "" : "-")
                        + tien(tienDiem)
                        + " VND";
        String vatStr = "VAT (" + thueSuat + "%): " + tien(tienVAT) + " VND";

        BufferedImage anhQR = null;
        if (pttt.toLowerCase(Locale.ROOT).contains("qr") && thanhToan > 0) {
            try {
                anhQR = taoQR(hd.getMaHoaDon(), thanhToan);
            } catch (Exception ignore) {
                anhQR = null;
            }
        }

        String[] tenTruong = {
            "cuaHang",
            "diaChiSDT",
            "maHoaDon",
            "ngayLap",
            "khachHang",
            "nhanVien",
            "thanhToan",
            "trangThai",
            "khuyenMai",
            "stt",
            "tenSanPham",
            "soLuong",
            "donGia",
            "thanhTien",
            "tongTienHang",
            "nhanKhuyenMai",
            "giamKhuyenMai",
            "diemSuDung",
            "truocVAT",
            "vat",
            "tongThanhToan",
            "anhQR"
        };

        List<Object[]> cacDong = new ArrayList<>();
        for (int i = 0; i < gioHang.size(); i++) {
            ChiTietHoaDon ct = gioHang.get(i);
            String moTaSP =
                    (ct.isLaQuaTang() ? "[Quà tặng KM] " : "")
                            + ct.getSanPham().getTenSanPham();
            if (ct.getDanhSachSerial() != null && !ct.getDanhSachSerial().trim().isEmpty()) {
                moTaSP += "\nIMEI/Serial: " + ct.getDanhSachSerial().trim().replace(";", "; ");
            }
            if (ct.getSanPham().getThoiHanBaoHanh() > 0) {
                moTaSP += "\nBảo hành chính hãng: " + ct.getSanPham().getThoiHanBaoHanh() + " tháng";
            }
            String donGiaTxt = ct.isLaQuaTang() ? "0 đ" : tien(ct.getDonGia()) + " đ";
            String thanhTienTxt = ct.isLaQuaTang() ? "0 đ" : tien(ct.getTienHang()) + " đ";

            cacDong.add(
                    new Object[] {
                        TEN_CUA_HANG,
                        "Địa chỉ: "
                                + DIA_CHI_CUA_HANG
                                + "  |  ĐT: "
                                + SDT_CUA_HANG
                                + "  |  MST: "
                                + MST_CUA_HANG,
                        hd.getMaHoaDon(),
                        ngayStr,
                        khachHienThi,
                        tenNV,
                        pttt,
                        hd.getTrangThaiThanhToan(),
                        tenKM,
                        String.valueOf(i + 1),
                        moTaSP,
                        String.valueOf(ct.getSoLuong()),
                        donGiaTxt,
                        thanhTienTxt,
                        tien(tienHang) + " VND",
                        nhanKM,
                        giamKMStr,
                        diemStr,
                        tien(truocVAT) + " VND",
                        vatStr,
                        tien(thanhToan) + " VND",
                        anhQR
                    });
        }

        return xuatJasperRaPDF("resource/report/HoaDonBanHang.jrxml", tenTruong, cacDong, file);
    }

    public static boolean moFilePDF(File file) throws IOException {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN))
            return false;
        Desktop.getDesktop().open(file);
        return true;
    }

    private static String docThietLap(String key, String macDinh) {
        java.util.Properties p = new java.util.Properties();
        java.nio.file.Path file = java.nio.file.Paths.get("config.properties");
        if (!java.nio.file.Files.exists(file))
            file = java.nio.file.Paths.get("config.example.properties");
        if (!java.nio.file.Files.exists(file)) return macDinh;
        try (java.io.Reader r = java.nio.file.Files.newBufferedReader(file)) {
            p.load(r);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return macDinh;
        }
        String v = p.getProperty(key, macDinh);
        return v == null || v.trim().isEmpty() ? macDinh : v.trim();
    }

    private InHoaDon() {}
}
