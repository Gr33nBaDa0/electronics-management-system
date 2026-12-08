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
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimplePrintServiceExporterConfiguration;
import net.sf.jasperreports.swing.JRViewer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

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
                    (d.isLaQuaTang() ? "[Quà tặng khuyến mãi] " : "")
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
                .append(" đ\nLàm tròn: ")
                .append(tienLamTron(h, ds))
                .append("\nTỔNG THANH TOÁN: ")
                .append(tien(h.getTongThanhToan(ds)))
                .append(" đ\n\nCảm ơn Quý khách đã mua sắm tại GreenSmart!");
        return s.toString();
    }

    private static String tienLamTron(HoaDon h, List<ChiTietHoaDon> ds) {
        double dieuChinh = h.getDieuChinhLamTron(ds);
        return (dieuChinh > 0 ? "+" : "") + tien(dieuChinh) + " đ";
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

    public static double tron(double n) {
        return HoaDon.lamTronTien(n);
    }

    public static int soSanhTien(double a, double b) {
        return HoaDon.soSanhTien(a, b);
    }

    // Bảng 107 mẫu vạch chuẩn ISO/IEC 15417 Code 128 (Set B) phục vụ in tem sản phẩm và chân bill
    private static final String[] MAU_CODE128 = {
        "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312",
        "132212", "221213", "221312", "231212", "112232", "122132", "122231", "113222",
        "123122", "123221", "223211", "221132", "221231", "213212", "223112", "312131",
        "311222", "321122", "321221", "312212", "322112", "322211", "212123", "212321",
        "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
        "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121",
        "313121", "211331", "231131", "213113", "213311", "213131", "311123", "311321",
        "331121", "312113", "312311", "332111", "314111", "221411", "431111", "111224",
        "111422", "121124", "121421", "141122", "141221", "112214", "112412", "122114",
        "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
        "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112",
        "421211", "212141", "214121", "412121", "111143", "111341", "131141", "114113",
        "114311", "411113", "411311", "113141", "114131", "311141", "411131", "211412",
        "211214", "211232", "2331112"
    };

    /**
     * Mã hóa chuỗi ký tự ASCII chuẩn (32..126) sang dãy mô-đun đen ('1') / trắng ('0') theo chuẩn
     * ISO/IEC 15417 Code 128 Set B.
     */
    public static String maHoaCode128B(String noiDung) {
        if (noiDung == null || noiDung.isEmpty()) {
            throw new IllegalArgumentException("Chuỗi mã vạch Code128B không được rỗng.");
        }
        List<Integer> maKyHieu = new ArrayList<>();
        maKyHieu.add(104); // Start Code B
        int tongKiemTra = 104;
        for (int i = 0; i < noiDung.length(); i++) {
            char c = noiDung.charAt(i);
            if (c < 32 || c > 126) {
                throw new IllegalArgumentException(
                        "Code128B chỉ hỗ trợ ký tự ASCII in được (32..126): '" + c + "'");
            }
            int giaTri = c - 32;
            maKyHieu.add(giaTri);
            tongKiemTra += giaTri * (i + 1);
        }
        maKyHieu.add(tongKiemTra % 103);
        maKyHieu.add(106); // Stop pattern

        StringBuilder dayBit = new StringBuilder();
        for (int idxKyHieu : maKyHieu) {
            String mau = MAU_CODE128[idxKyHieu];
            boolean laVachDen = true;
            for (int j = 0; j < mau.length(); j++) {
                int doRong = mau.charAt(j) - '0';
                for (int k = 0; k < doRong; k++) {
                    dayBit.append(laVachDen ? '1' : '0');
                }
                laVachDen = !laVachDen;
            }
        }
        return dayBit.toString();
    }

    /** Vẽ ảnh mã vạch Code128B sắc nét (quiet zone rộng 14 mô-đun) tối ưu cho máy quét 1D Zebex Z-3100. */
    public static BufferedImage taoAnhCode128B(String maCanVe) {
        String dayBit = maHoaCode128B(maCanVe);
        int quietZone = 14;
        int rongMoDun = 4;
        int chieuCao = 130;
        int tongRong = (dayBit.length() + quietZone * 2) * rongMoDun;

        BufferedImage img = new BufferedImage(tongRong, chieuCao, BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, tongRong, chieuCao);
        g.setColor(Color.BLACK);

        int i = 0;
        while (i < dayBit.length()) {
            if (dayBit.charAt(i) == '1') {
                int batDau = i;
                while (i < dayBit.length() && dayBit.charAt(i) == '1') {
                    i++;
                }
                int soMoDunDen = i - batDau;
                int x = (quietZone + batDau) * rongMoDun;
                int w = soMoDunDen * rongMoDun;
                g.fillRect(x, 6, w, chieuCao - 12);
            } else {
                i++;
            }
        }
        g.dispose();
        return img;
    }

    public static String tien(double n) {
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.US);
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", sym).format(Math.round(tron(n)));
    }

    public static double soTien(String s) {
        if (s == null) {
            throw new NumberFormatException("Số tiền không hợp lệ.");
        }
        String sach =
                s.trim()
                        .toLowerCase(Locale.ROOT)
                        .replace("vnd", "")
                        .replace("vnđ", "")
                        .replace("đ", "")
                        .replace(" ", "")
                        .replace(".", "")
                        .replace(",", "");
        if (sach.isEmpty() || !sach.matches("^-?\\d+$")) {
            throw new NumberFormatException("Số tiền không hợp lệ.");
        }
        double giaTri = Double.parseDouble(sach);
        if (!Double.isFinite(giaTri) || !Double.isFinite(giaTri * 100.0)) {
            throw new NumberFormatException("Số tiền không hợp lệ.");
        }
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

    private static final Map<String, JasperReport> KHO_MAU_JASPER = new HashMap<>();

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
        if (KHO_MAU_JASPER.containsKey(duongDanJrxml)) {
            return KHO_MAU_JASPER.get(duongDanJrxml);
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
        KHO_MAU_JASPER.put(duongDanJrxml, mau);
        return mau;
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

    private static String formatMocThoiGian(HoaDon hd, String dinhDang) {
        if (hd == null) return "";
        java.time.LocalDateTime mocThoiGian =
                hd.getNgayThanhToan() != null ? hd.getNgayThanhToan() : hd.getNgayLap();
        return mocThoiGian == null ? "" : mocThoiGian.format(DateTimeFormatter.ofPattern(dinhDang));
    }

    private static HoaDon napHoaDonDayDu(String maHoaDon, boolean batBuocDaThanhToan)
            throws Exception {
        HoaDon hd = new bus.HoaDon_BUS().tim(maHoaDon);
        if (hd == null) {
            throw new IllegalArgumentException("Không tìm thấy hóa đơn: " + maHoaDon);
        }
        if (batBuocDaThanhToan && !"Đã thanh toán".equals(hd.getTrangThaiThanhToan())) {
            throw new IllegalArgumentException("Chỉ in phiếu cho hóa đơn đã thanh toán.");
        }
        if (hd.getNhanVien() != null && hd.getNhanVien().getMaNhanVien() != null) {
            for (entity.NhanVien nv : new bus.NhanVien_BUS().getAllNhanVien()) {
                if (nv.getMaNhanVien().equals(hd.getNhanVien().getMaNhanVien())) {
                    hd.setNhanVien(nv);
                    break;
                }
            }
        }
        if (hd.getKhachHang() != null && hd.getKhachHang().getMaKhachHang() != null) {
            entity.KhachHang kh =
                    new bus.KhachHang_BUS().timTheoMa(hd.getKhachHang().getMaKhachHang());
            if (kh != null) {
                hd.setKhachHang(kh);
            }
        }
        return hd;
    }

    /** Tạo đối tượng JasperPrint cho Bill nhiệt K80 (80mm) hoặc K58 (58mm) kèm mã vạch Code128B ở chân bill. */
    public static JasperPrint taoBanInBillNhiet(
            HoaDon hd,
            List<ChiTietHoaDon> gioHang,
            boolean kho80mm,
            double tienKhachDua,
            double tienThua)
            throws Exception {
        String tenKH = hd.getKhachHang() == null ? "Khách lẻ" : hd.getKhachHang().getHoTen();
        if (tenKH == null || tenKH.isBlank()) tenKH = "Khách thành viên";
        String sdtKH = hd.getKhachHang() == null ? "" : hd.getKhachHang().getSoDienThoai();
        String khachHienThi = tenKH + (sdtKH == null || sdtKH.isBlank() ? "" : " - " + sdtKH);
        String tenNV = hd.getNhanVien() == null ? "Thu ngân" : hd.getNhanVien().getHoTen();
        if (tenNV == null || tenNV.isBlank()) {
            tenNV = "Thu ngân tại quầy";
        }
        String pttt = hd.getHinhThucThanhToan() == null ? "Tiền mặt" : hd.getHinhThucThanhToan();
        String ngayStr = formatMocThoiGian(hd, "dd/MM/yyyy HH:mm");
        String tenKM = tenKhuyenMaiHienThi(hd);

        double tienHang = hd.getTongTienHang(gioHang);
        double giamGia = hd.getTongGiamKhuyenMai(gioHang);
        double tienDiem = hd.getTienGiamTuDiem();
        double tienVAT = hd.getTienVAT(gioHang);
        double thanhToan = hd.getTongThanhToan(gioHang);
        String thueSuat = tien(hd.getThueSuatVAT() * 100.0);
        String nhanVAT = kho80mm ? ("Thuế VAT (" + thueSuat + "%):") : ("VAT (" + thueSuat + "%):");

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

        BufferedImage anhMaVachHD = null;
        if (hd.getMaHoaDon() != null && !hd.getMaHoaDon().trim().isEmpty()) {
            try {
                anhMaVachHD = taoAnhCode128B(hd.getMaHoaDon().trim());
            } catch (Exception ignore) {
                anhMaVachHD = null;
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
            "khuyenMai",
            "tenSanPham",
            "dongSLDonGia",
            "thanhTien",
            "tongTienHang",
            "giamKhuyenMai",
            "diemSuDung",
            "vat",
            "nhanVAT",
            "dieuChinhLamTron",
            "tongThanhToan",
            "dongTienKhach",
            "anhMaVachHD"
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
                moTaSP += "\n   IMEI/Serial: " + ct.getDanhSachSerial().trim().replace(";", "; ");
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
                        DIA_CHI_CUA_HANG
                                + "\nĐiện thoại: "
                                + SDT_CUA_HANG
                                + " · Mã số thuế: "
                                + MST_CUA_HANG,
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
                        nhanVAT,
                        tienLamTron(hd, gioHang),
                        tien(thanhToan) + " đ",
                        dongTienKhach,
                        anhMaVachHD
                    });
        }

        String mauJrxml =
                kho80mm
                        ? "resource/report/HoaDonBillNhiet80.jrxml"
                        : "resource/report/HoaDonBillNhiet58.jrxml";
        JasperReport mau = napMauJasper(mauJrxml);
        return JasperFillManager.fillReport(mau, null, new NguonDuLieuBang(tenTruong, cacDong));
    }

    /** Gửi lệnh in trực tiếp đối tượng JasperPrint ra máy in vật lý theo số bản chỉ định. */
    public static String inBanInRaMay(JasperPrint banIn, String tenMayIn, int soBan)
            throws Exception {
        PrintService dichVu = timDichVuMayIn(tenMayIn);
        if (dichVu == null) {
            throw new IllegalStateException("Chưa phát hiện máy in nào trên Windows.");
        }
        if (laMayInAoLuuFile(dichVu.getName())) {
            throw new IllegalStateException(
                    "Máy đang chọn là máy in ảo ("
                            + dichVu.getName()
                            + "). Hãy dùng nút Lưu PDF hoặc chọn máy in vật lý.");
        }
        int copies = Math.max(1, Math.min(5, soBan));
        PrintRequestAttributeSet thuocTinh = new HashPrintRequestAttributeSet();
        thuocTinh.add(new Copies(copies));

        JRPrintServiceExporter exporter = new JRPrintServiceExporter();
        exporter.setExporterInput(new SimpleExporterInput(banIn));
        SimplePrintServiceExporterConfiguration cfg = new SimplePrintServiceExporterConfiguration();
        cfg.setPrintService(dichVu);
        cfg.setPrintRequestAttributeSet(thuocTinh);
        cfg.setDisplayPageDialog(Boolean.FALSE);
        cfg.setDisplayPrintDialog(Boolean.FALSE);
        exporter.setConfiguration(cfg);
        exporter.exportReport();
        return "Đã gửi lệnh in (" + copies + " bản) tới máy in: " + dichVu.getName();
    }

    /** Mở hộp thoại xem trước trực tiếp (JRViewer) cho hóa đơn đã thanh toán theo mã. */
    public static void hienHopThoaiXemTruocVaInHoaDon(
            Component parent, String maHoaDon, double tienKhachDua, double tienThua)
            throws Exception {
        HoaDon hd = napHoaDonDayDu(maHoaDon, false);
        List<ChiTietHoaDon> gioHang = new bus.ChiTietHoaDon_BUS().getTheoHoaDon(maHoaDon);
        boolean daThanhToan = "Đã thanh toán".equals(hd.getTrangThaiThanhToan());
        hienHopThoaiXemTruocVaInHoaDon(parent, hd, gioHang, tienKhachDua, tienThua, daThanhToan);
    }

    /**
     * Hộp thoại xem trước bản in trực tiếp bằng JasperReports JRViewer: hỗ trợ đổi mượt giữa Bill
     * nhiệt 80mm / Bill nhiệt 58mm / Hóa đơn A4, chọn máy in Windows, số bản (1-5), in ngay hoặc
     * lưu PDF.
     */
    public static void hienHopThoaiXemTruocVaInHoaDon(
            Component parent,
            HoaDon hd,
            List<ChiTietHoaDon> gioHang,
            double tienKhachDua,
            double tienThua,
            boolean choPhepInVaLuu)
            throws Exception {
        if (hd == null || gioHang == null || gioHang.isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn chưa có dòng sản phẩm để xem trước.");
        }
        Window chu = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (chu == null && parent instanceof Window) {
            chu = (Window) parent;
        }
        JDialog dlg =
                new JDialog(
                        chu,
                        "Xem trước & In phiếu thanh toán — " + hd.getMaHoaDon(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JComboBox<String> cboMau =
                new JComboBox<>(new String[] {"Bill nhiệt 80mm (K80)", "Bill nhiệt 58mm (K58)"});
        int khoMacDinh = ThietLap.docInt("print.paper", 80, 58, 80);
        cboMau.setSelectedIndex(khoMacDinh == 58 ? 1 : 0);

        JComboBox<String> cboMayIn = new JComboBox<>();
        List<String> dsMay = danhSachTenMayIn();
        if (dsMay.isEmpty()) {
            cboMayIn.addItem("(Chưa cắm máy in)");
        } else {
            for (int i = 0; i < dsMay.size(); i++) {
                cboMayIn.addItem(dsMay.get(i));
            }
        }
        cboMayIn.setPreferredSize(new Dimension(210, 32));

        JSpinner spnSoBan = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        spnSoBan.setPreferredSize(new Dimension(56, 32));

        JButton btnInNgay = GiaoDien.nutChinh("In ngay");
        JButton btnDong = GiaoDien.nut("Đóng");
        btnInNgay.setEnabled(choPhepInVaLuu && !dsMay.isEmpty());
        if (!choPhepInVaLuu) {
            btnInNgay.setToolTipText("Xác nhận thanh toán xong để in chính thức.");
        }

        JPanel thanhCongCu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        thanhCongCu.setBackground(GiaoDien.SURFACE);
        thanhCongCu.setBorder(BorderFactory.createLineBorder(GiaoDien.BORDER));
        thanhCongCu.add(new JLabel("Khổ giấy:"));
        thanhCongCu.add(cboMau);
        if (choPhepInVaLuu) {
            thanhCongCu.add(new JLabel("Máy in:"));
            thanhCongCu.add(cboMayIn);
            thanhCongCu.add(new JLabel("Số bản:"));
            thanhCongCu.add(spnSoBan);
            thanhCongCu.add(btnInNgay);
        }
        thanhCongCu.add(btnDong);

        JPanel khungXem = new JPanel(new BorderLayout());
        khungXem.setBackground(GiaoDien.SURFACE);
        khungXem.setBorder(BorderFactory.createLineBorder(GiaoDien.BORDER));

        final JasperPrint[] banInHienTai = {null};
        Runnable napBanXem =
                () -> {
                    try {
                        boolean kho80 = cboMau.getSelectedIndex() == 0;
                        try {
                            ThietLap.luu("print.paper", kho80 ? "80" : "58");
                        } catch (Exception ignore) {
                        }
                        banInHienTai[0] =
                                taoBanInBillNhiet(hd, gioHang, kho80, tienKhachDua, tienThua);
                        khungXem.removeAll();
                        JRViewer viewer = new JRViewer(banInHienTai[0]);
                        viewer.setZoomRatio(1.15f);
                        khungXem.add(viewer, BorderLayout.CENTER);
                        khungXem.revalidate();
                        khungXem.repaint();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Không tạo được bản xem trước:\n" + ex.getMessage(),
                                "Lỗi xem trước",
                                JOptionPane.ERROR_MESSAGE);
                    }
                };

        cboMau.addActionListener(ev -> napBanXem.run());
        btnInNgay.addActionListener(
                ev -> {
                    if (banInHienTai[0] == null) return;
                    try {
                        String may =
                                cboMayIn.getSelectedItem() == null
                                        ? null
                                        : cboMayIn.getSelectedItem().toString();
                        int soBan = ((Number) spnSoBan.getValue()).intValue();
                        String kq = inBanInRaMay(banInHienTai[0], may, soBan);
                        JOptionPane.showMessageDialog(
                                dlg, kq, "In thành công", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                dlg, ex.getMessage(), "Không in được", JOptionPane.WARNING_MESSAGE);
                    }
                });
        btnDong.addActionListener(ev -> dlg.dispose());

        napBanXem.run();

        root.add(thanhCongCu, BorderLayout.NORTH);
        root.add(khungXem, BorderLayout.CENTER);
        GiaoDien.trangTri(thanhCongCu);
        dlg.setContentPane(root);
        GiaoDien.phimTat(dlg.getRootPane(), "ESCAPE", btnDong);
        dlg.setSize(860, 680);
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
    }

    /**
     * In trực tiếp phiếu thanh toán cuộn nhiệt (80mm/58mm) ra máy in vật lý (không xuất file PDF
     * lên ổ đĩa). Trả về Object[3]: [0: JasperPrint banIn, 1: Boolean daInRaMayVatLy, 2: String thongDiep].
     */
    public static Object[] xuatVaInBillNhiet(
            String maHoaDon,
            boolean kho80mm,
            String tenMayIn,
            double tienKhachDua,
            double tienThua,
            boolean guiLenhMayIn)
            throws Exception {
        HoaDon hd = napHoaDonDayDu(maHoaDon, true);
        List<ChiTietHoaDon> gioHang = new bus.ChiTietHoaDon_BUS().getTheoHoaDon(maHoaDon);
        JasperPrint banIn = taoBanInBillNhiet(hd, gioHang, kho80mm, tienKhachDua, tienThua);

        if (!guiLenhMayIn) {
            return new Object[] {banIn, Boolean.FALSE, "Đã tạo bản xem trước bill nhiệt."};
        }

        PrintService dichVu = timDichVuMayIn(tenMayIn);
        if (dichVu == null) {
            return new Object[] {
                banIn,
                Boolean.FALSE,
                "Chưa phát hiện máy in vật lý — mở bản xem trước phiếu thanh toán trên màn hình."
            };
        }
        if (laMayInAoLuuFile(dichVu.getName())) {
            return new Object[] {
                banIn,
                Boolean.FALSE,
                "Máy đang trỏ tới máy in ảo ("
                        + dichVu.getName()
                        + ") — mở bản xem trước phiếu thanh toán trên màn hình."
            };
        }

        String kqIn = inBanInRaMay(banIn, dichVu.getName(), 1);
        return new Object[] {banIn, Boolean.TRUE, kqIn};
    }

    private static String docThietLap(String key, String macDinh) {
        return ThietLap.doc(key, macDinh);
    }

    private InHoaDon() {}
}
