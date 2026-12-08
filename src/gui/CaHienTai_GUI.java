package gui;

import bus.ChiTietDoiTra_BUS;
import bus.ChiTietHoaDon_BUS;
import bus.HoaDon_BUS;
import bus.PhanCongCa_BUS;
import bus.PhieuDoiTra_BUS;

import entity.CaLamViec;
import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.PhanCongCa;
import entity.PhieuDoiTra;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CaHienTai_GUI extends JPanel implements ActionListener{
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY;
    private static final Color PRIMARY_DARK = GiaoDien.PRIMARY_DARK;
    private static final Color PRIMARY_SOFT = GiaoDien.PRIMARY_SOFT;
    private static final Color SURFACE = GiaoDien.SURFACE;
    private static final Color TEXT = GiaoDien.TEXT;
    private static final Color MUTED = GiaoDien.MUTED;
    private static final Color BORDER = GiaoDien.BORDER;
    private static final Color ERROR = GiaoDien.ERROR;
    private static final Color SUCCESS = GiaoDien.SUCCESS;

    private static final DateTimeFormatter DINH_DANG_GIO_MO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DINH_DANG_GIO_GD =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DINH_DANG_GIO_CA =
            DateTimeFormatter.ofPattern("HH:mm");

    private final TaiKhoan tk;
    private final MainFrame main;
    private PhanCongCa caDangMo;

    // Thẻ Thông tin Ca trực hiện tại
    private final JLabel lblMaPhanCong = GiaoDien.nhan("—", 16, true, PRIMARY_DARK);
    private final JLabel lblNgayVaNV = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JLabel lblTenCa = GiaoDien.nhan("—", 16, true, PRIMARY_DARK);
    private final JLabel lblKhungGio = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JLabel lblQuay = GiaoDien.nhan("—", 16, true, PRIMARY_DARK);
    private final JLabel lblTrangThaiQuay = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JLabel lblGioMoCa = GiaoDien.nhan("—", 16, true, PRIMARY_DARK);
    private final JLabel lblCapNhatLuc = GiaoDien.nhan(" ", 12, false, MUTED);

    // 4 thẻ KPI Tiền Két Realtime
    private final JLabel lblQuyDauCa = new JLabel("0 đ");
    private final JLabel lblMoTaQuyDauCa =
            GiaoDien.nhan("Tiền mặt kiểm đếm lúc mở ca", 11, false, MUTED);
    private final JLabel lblThuTienMat = new JLabel("0 đ");
    private final JLabel lblMoTaThuTM =
            GiaoDien.nhan("Chỉ cộng hóa đơn tiền mặt (QR không vào két)", 11, false, MUTED);
    private final JLabel lblHoanTienMat = new JLabel("0 đ");
    private final JLabel lblMoTaHoanTM =
            GiaoDien.nhan("Phiếu đổi trả hoàn tất của hóa đơn tiền mặt", 11, false, MUTED);
    private final JLabel lblTienLyThuyet = new JLabel("0 đ");
    private final JLabel lblMoTaLyThuyet =
            GiaoDien.nhan("= Quỹ đầu + Thu tiền mặt − Hoàn tiền mặt", 12, true, PRIMARY_DARK);

    private final JLabel lblCanhBao = GiaoDien.nhan(" ", 12, false, ERROR);
    private final JLabel lblTongMenhGia = GiaoDien.nhan("Tổng số tờ đầu ca: 0 tờ", 13, true, TEXT);
    private final JLabel lblTongGiaoDich =
            GiaoDien.nhan("Tổng giao dịch trong ca: 0 chứng từ", 13, true, TEXT);

    private final JButton btnTaiLai = GiaoDien.nut("Tải lại");
    private final JButton btnKetCa = GiaoDien.nutChinh("Kết ca");

    private final DefaultTableModel modelMenhGia =
            GiaoDien.model("STT", "Mệnh giá", "Số tờ đầu ca", "Thành tiền");
    private final DefaultTableModel modelGiaoDich =
            GiaoDien.model(
                    "Thời gian",
                    "Loại GD",
                    "Mã chứng từ",
                    "Hình thức",
                    "Trạng thái",
                    "Số tiền",
                    "Ảnh hưởng két tiền mặt");
    private final JTable tblMenhGia = GiaoDien.bang(modelMenhGia);
    private final JTable tblGiaoDich = GiaoDien.bang(modelGiaoDich);

    private double cacheQuyDau = 0;
    private double cacheThuTM = 0;
    private double cacheHoanTM = 0;
    private double cacheLyThuyet = 0;

    public CaHienTai_GUI(TaiKhoan tk, MainFrame main) {
        this.tk = tk;
        this.main = main;
        GiaoDien.boCuc(this);

        // Gộp gọn nút thao tác vào đầu khối Thông tin Ca trực (bỏ tiêu đề lặp lại phía trên)
        JPanel dauThongTinCa = new JPanel(new BorderLayout(12, 0));
        dauThongTinCa.setOpaque(false);
        dauThongTinCa.add(
                GiaoDien.nhan("Thông tin Ca trực hiện tại", 15, true, PRIMARY),
                BorderLayout.WEST);
        JPanel cumNutDau = GiaoDien.dong(btnTaiLai, btnKetCa);
        btnKetCa.setFont(GiaoDien.phong(Font.BOLD, 14));
        dauThongTinCa.add(cumNutDau, BorderLayout.EAST);

        JPanel luoiThongTinCa = new JPanel(new GridLayout(1, 4, 14, 0));
        luoiThongTinCa.setOpaque(false);
        luoiThongTinCa.add(taoOThongTin("Mã phân công", lblMaPhanCong, lblNgayVaNV));
        luoiThongTinCa.add(taoOThongTin("Ca làm việc", lblTenCa, lblKhungGio));
        luoiThongTinCa.add(taoOThongTin("Quầy thu ngân", lblQuay, lblTrangThaiQuay));
        luoiThongTinCa.add(taoOThongTin("Giờ mở ca", lblGioMoCa, lblCapNhatLuc));

        JPanel theThongTinCa = new JPanel(new BorderLayout(0, 8));
        theThongTinCa.setBackground(SURFACE);
        theThongTinCa.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        theThongTinCa.add(dauThongTinCa, BorderLayout.NORTH);
        theThongTinCa.add(luoiThongTinCa, BorderLayout.CENTER);

        // Dãy 4 thẻ KPI Tiền Két Realtime
        JPanel luoiKPI = new JPanel(new GridLayout(1, 4, 12, 0));
        luoiKPI.setOpaque(false);
        luoiKPI.add(taoTheKPI("Quỹ tiền mặt đầu ca", lblQuyDauCa, lblMoTaQuyDauCa, PRIMARY, false));
        luoiKPI.add(
                taoTheKPI("Thu tiền mặt trong ca", lblThuTienMat, lblMoTaThuTM, SUCCESS, false));
        luoiKPI.add(
                taoTheKPI("Chi hoàn tiền mặt trong ca", lblHoanTienMat, lblMoTaHoanTM, ERROR, false));
        luoiKPI.add(
                taoTheKPI(
                        "TIỀN MẶT HIỆN CÓ TRONG KÉT",
                        lblTienLyThuyet,
                        lblMoTaLyThuyet,
                        PRIMARY_DARK,
                        true));

        JPanel khoiTren = GiaoDien.doc(theThongTinCa, luoiKPI, lblCanhBao);
        add(khoiTren, BorderLayout.NORTH);

        // Hai bảng đặt cạnh nhau: Bảng 9 mệnh giá đầu ca & Bảng giao dịch trong ca
        JPanel theMenhGia =
                GiaoDien.the(
                        "Chi tiết tiền mặt đầu ca đã kiểm đếm",
                        GiaoDien.cuon(tblMenhGia),
                        GiaoDien.dong(lblTongMenhGia));
        JPanel theGiaoDich =
                GiaoDien.the(
                        "Các giao dịch trong ca hiện tại",
                        GiaoDien.cuon(tblGiaoDich),
                        GiaoDien.dong(lblTongGiaoDich));
        theMenhGia.setMinimumSize(new Dimension(340, 220));
        theGiaoDich.setMinimumSize(new Dimension(480, 220));
        tblGiaoDich.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JSplitPane chiaGiua =
                GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, theMenhGia, theGiaoDich, 0.37);
        add(chiaGiua, BorderLayout.CENTER);

        btnTaiLai.setToolTipText("Cập nhật số liệu tiền mặt trong két (F5)");
        btnKetCa.setToolTipText("Kết ca & kiểm tiền cuối ca");
        btnTaiLai.addActionListener(this);
        btnKetCa.addActionListener(this);
        GiaoDien.phimTat(this, "F5", btnTaiLai);
        GiaoDien.trangTri(this);

        khoiTaoBangMenhGiaRong();
        taiDuLieu();
    }

    private JPanel taoOThongTin(String tieuDeNho, JLabel giaTriChinh, JLabel dongPhu) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(GiaoDien.FORM_BACKGROUND);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        JLabel nhanTieuDe = GiaoDien.nhan(tieuDeNho, 12, true, MUTED);
        p.add(nhanTieuDe, BorderLayout.NORTH);
        p.add(giaTriChinh, BorderLayout.CENTER);
        p.add(dongPhu, BorderLayout.SOUTH);
        return p;
    }

    private JPanel taoTheKPI(
            String ten, JLabel lblGiaTri, JLabel lblMoTa, Color mauChu, boolean noiBatNhat) {
        lblGiaTri.setFont(GiaoDien.phong(Font.BOLD, noiBatNhat ? 25 : 22));
        lblGiaTri.setForeground(mauChu);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(noiBatNhat ? PRIMARY_SOFT : SURFACE);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                noiBatNhat ? PRIMARY : BORDER, noiBatNhat ? 2 : 1),
                        new EmptyBorder(12, 14, 12, 14)));
        JLabel lblTen =
                GiaoDien.nhan(ten, noiBatNhat ? 14 : 13, true, noiBatNhat ? PRIMARY_DARK : PRIMARY);
        p.add(lblTen, BorderLayout.NORTH);
        p.add(lblGiaTri, BorderLayout.CENTER);
        p.add(lblMoTa, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(210, 108));
        return p;
    }

    private void khoiTaoBangMenhGiaRong() {
        modelMenhGia.setRowCount(0);
        for (int i = 0; i < PhanCongCa.MENH_GIA.length; i++) {
            modelMenhGia.addRow(
                    new Object[] {
                        String.valueOf(i + 1),
                        dinhDangTienViet(PhanCongCa.MENH_GIA[i]) + " đ",
                        "0 tờ",
                        "0 đ"
                    });
        }
    }

    public void taiDuLieu() {
        try {
            String maNV =
                    (tk == null || tk.getNhanVien() == null)
                            ? ""
                            : tk.getNhanVien().getMaNhanVien();
            PhanCongCa_BUS pcBus = new PhanCongCa_BUS();
            caDangMo = pcBus.timCaDangMoCuaNhanVien(maNV);

            if (caDangMo == null) {
                datTrangThaiKhongCoCa();
                if (main != null) {
                    main.capNhatNhanCaHienTai();
                }
                return;
            }

            String maPC = caDangMo.getMaPhanCong();
            CaLamViec caLV = caDangMo.getCaLamViec();
            String tenCa = caLV == null ? "—" : caLV.getMaCa();
            if (caLV != null && caLV.getTenCa() != null && !caLV.getTenCa().isBlank()) {
                tenCa = caLV.getMaCa() + " · " + caLV.getTenCa();
            }
            String khungGio =
                    (caLV != null && caLV.getGioBatDau() != null && caLV.getGioKetThuc() != null)
                            ? (caLV.getGioBatDau().format(DINH_DANG_GIO_CA)
                                    + " – "
                                    + caLV.getGioKetThuc().format(DINH_DANG_GIO_CA))
                            : "Theo danh mục ca";
            boolean khongGiuKet =
                    caDangMo.getMaQuay() == null || caDangMo.getMaQuay().trim().isEmpty();
            String tenQuay = khongGiuKet ? "Không giữ két" : caDangMo.getMaQuay().trim();

            lblMaPhanCong.setText(maPC);
            lblNgayVaNV.setText(
                    "Ngày ca: "
                            + GiaoDien.ngayVN(caDangMo.getNgay())
                            + " · Nhân viên: "
                            + maNV
                            + " - "
                            + tk.getNhanVien().getHoTen());
            lblTenCa.setText(tenCa);
            lblKhungGio.setText("Khung giờ: " + khungGio);
            lblQuay.setText(tenQuay);
            lblTrangThaiQuay.setText(
                    khongGiuKet ? "Nhân viên hỗ trợ (không giữ két)" : "Đang trực giữ két tiền mặt");
            lblGioMoCa.setText(
                    caDangMo.getGioMoCa() == null
                            ? "—"
                            : caDangMo.getGioMoCa().format(DINH_DANG_GIO_MO));
            lblCapNhatLuc.setText(
                    "Cập nhật lúc "
                            + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            // Nạp bảng 9 mệnh giá đầu ca từ MenhGiaDauCa
            int[] soToDauCa = PhanCongCa.tachChuoiMenhGia(caDangMo.getMenhGiaDauCa());
            modelMenhGia.setRowCount(0);
            int tongSoTo = 0;
            for (int i = 0; i < PhanCongCa.MENH_GIA.length; i++) {
                int sl = soToDauCa[i];
                tongSoTo += sl;
                double thanhTien = (double) PhanCongCa.MENH_GIA[i] * sl;
                modelMenhGia.addRow(
                        new Object[] {
                            String.valueOf(i + 1),
                            dinhDangTienViet(PhanCongCa.MENH_GIA[i]) + " đ",
                            sl + " tờ",
                            dinhDangTienViet(thanhTien) + " đ"
                        });
            }
            lblTongMenhGia.setText(
                    "Tổng kiểm đếm đầu ca: "
                            + tongSoTo
                            + " tờ  ·  Quỹ đầu ca: "
                            + dinhDangTienViet(caDangMo.getTienQuyDauCa())
                            + " đ");

            // Tính toán giao dịch trong ca & 4 thẻ KPI đúng công thức PhanCongCa_BUS
            HoaDon_BUS hdBus = new HoaDon_BUS();
            ChiTietHoaDon_BUS ctHdBus = new ChiTietHoaDon_BUS();
            PhieuDoiTra_BUS dtBus = new PhieuDoiTra_BUS();
            ChiTietDoiTra_BUS ctDtBus = new ChiTietDoiTra_BUS();

            List<HoaDon> hoaDonTrongCa = hdBus.timTheoPhanCong(maPC, null);
            List<Double> dsThuTM = new ArrayList<>();
            double tongThuQR = 0;
            int soDonTM = 0;
            int soDonQR = 0;

            // Mảng tạm cho bảng giao dịch: {LocalDateTime thoiGian, Object[] dongBang}
            List<Object[]> danhSachDongGD = new ArrayList<>();

            for (HoaDon h : hoaDonTrongCa) {
                List<ChiTietHoaDon> ct = ctHdBus.getTheoHoaDon(h.getMaHoaDon());
                double tongHD = h.getTongThanhToan(ct);
                String tt = h.getTrangThaiThanhToan();
                String ht =
                        h.getHinhThucThanhToan() == null || h.getHinhThucThanhToan().isBlank()
                                ? "—"
                                : h.getHinhThucThanhToan();
                String anhHuongKet = "0 đ";
                if ("Đã thanh toán".equals(tt)) {
                    if ("Tiền mặt".equals(ht)) {
                        dsThuTM.add(Double.valueOf(tongHD));
                        soDonTM++;
                        anhHuongKet = "+" + dinhDangTienViet(tongHD) + " đ";
                    } else {
                        tongThuQR = InHoaDon.tron(tongThuQR + tongHD);
                        soDonQR++;
                        anhHuongKet = "0 đ (QR không vào két)";
                    }
                }
                LocalDateTime tg = h.getNgayLap();
                Object[] dong =
                        new Object[] {
                            tg == null ? "" : tg.format(DINH_DANG_GIO_GD),
                            "Bán hàng",
                            h.getMaHoaDon(),
                            ht,
                            tt,
                            dinhDangTienViet(tongHD) + " đ",
                            anhHuongKet
                        };
                danhSachDongGD.add(new Object[] {tg, dong});
            }

            List<Double> dsHoanTM = new ArrayList<>();
            int soPhieuHoanTM = 0;
            for (PhieuDoiTra p : dtBus.timTheoPhanCongHoanTien(maPC)) {
                if (!"Hoàn tất".equals(p.getTrangThai())) {
                    continue;
                }
                HoaDon hdGoc = hdBus.tim(p.getHoaDonGoc().getMaHoaDon());
                String htGoc =
                        (hdGoc == null || hdGoc.getHinhThucThanhToan() == null)
                                ? ""
                                : hdGoc.getHinhThucThanhToan();
                List<Double> tienDongHoan = new ArrayList<>();
                for (Object[] cap : ctDtBus.getTienHoanTinhLai(p.getMaPhieuDoiTra())) {
                    tienDongHoan.add(Double.valueOf(((Number) cap[1]).doubleValue()));
                }
                double tienHoan = p.getTongTienHoan(tienDongHoan);
                String anhHuongKet;
                if (p.isChoDoiSoatChi()) {
                    anhHuongKet = "0 đ (chờ xác nhận chi)";
                } else if ("Tiền mặt".equals(htGoc)) {
                    dsHoanTM.add(Double.valueOf(tienHoan));
                    soPhieuHoanTM++;
                    anhHuongKet = "-" + dinhDangTienViet(tienHoan) + " đ";
                } else {
                    anhHuongKet = "0 đ (Đơn gốc QR)";
                }
                LocalDateTime tg = p.getNgayDuyet() != null ? p.getNgayDuyet() : p.getNgayLap();
                Object[] dong =
                        new Object[] {
                            tg == null ? "" : tg.format(DINH_DANG_GIO_GD),
                            "Hoàn đổi trả",
                            p.getMaPhieuDoiTra(),
                            htGoc.isEmpty() ? "—" : ("Theo hóa đơn " + htGoc),
                            p.isChoDoiSoatChi() ? "Chờ đối soát chi" : p.getTrangThai(),
                            dinhDangTienViet(tienHoan) + " đ",
                            anhHuongKet
                        };
                danhSachDongGD.add(new Object[] {tg, dong});
            }

            danhSachDongGD.sort(
                    Comparator.comparing(
                            (Object[] x) ->
                                    x[0] == null ? LocalDateTime.MIN : (LocalDateTime) x[0],
                            Comparator.reverseOrder()));

            modelGiaoDich.setRowCount(0);
            for (Object[] muc : danhSachDongGD) {
                modelGiaoDich.addRow((Object[]) muc[1]);
            }
            GiaoDien.chinhCot(tblGiaoDich);

            double quyDau = caDangMo.getTienQuyDauCa();
            double thuTM = caDangMo.getTongThuTienMat(dsThuTM);
            double hoanTM = caDangMo.getTongHoanTienMat(dsHoanTM);
            double lyThuyet = caDangMo.getTienMatLyThuyet(thuTM, hoanTM);

            cacheQuyDau = quyDau;
            cacheThuTM = thuTM;
            cacheHoanTM = hoanTM;
            cacheLyThuyet = lyThuyet;

            lblQuyDauCa.setText(dinhDangTienViet(quyDau) + " đ");
            lblMoTaQuyDauCa.setText(
                    khongGiuKet
                            ? "Ca không giữ két tiền mặt"
                            : ("Kiểm đếm " + tongSoTo + " tờ lúc mở ca"));

            lblThuTienMat.setText(dinhDangTienViet(thuTM) + " đ");
            lblMoTaThuTM.setText(
                    soDonTM
                            + " hóa đơn tiền mặt"
                            + (soDonQR > 0
                                    ? (" · QR ngoài két: " + dinhDangTienViet(tongThuQR) + " đ")
                                    : " (QR không vào két)"));

            lblHoanTienMat.setText(dinhDangTienViet(hoanTM) + " đ");
            lblHoanTienMat.setForeground(hoanTM > 0 ? ERROR : TEXT);
            lblMoTaHoanTM.setText(soPhieuHoanTM + " phiếu đã chi tiền mặt");

            lblTienLyThuyet.setText(dinhDangTienViet(lyThuyet) + " đ");
            lblTienLyThuyet.setForeground(lyThuyet < 0 ? ERROR : PRIMARY_DARK);

            lblTongGiaoDich.setText(
                    "Tổng giao dịch trong ca: "
                            + danhSachDongGD.size()
                            + " chứng từ ("
                            + soDonTM
                            + " hóa đơn tiền mặt, "
                            + soDonQR
                            + " hóa đơn QR, "
                            + soPhieuHoanTM
                            + " hoàn tiền mặt)");
            lblCanhBao.setText(" ");
            btnKetCa.setEnabled(true);

            if (main != null) {
                main.capNhatNhanCaHienTai();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            lblCanhBao.setText("Chưa tải được dữ liệu ca trực: " + ex.getMessage());
            btnKetCa.setEnabled(caDangMo != null);
        }
    }

    private void datTrangThaiKhongCoCa() {
        lblMaPhanCong.setText("Chưa có ca mở");
        lblNgayVaNV.setText("Nhân viên hiện không có ca ở trạng thái Đang mở");
        lblTenCa.setText("—");
        lblKhungGio.setText(" ");
        lblQuay.setText("—");
        lblTrangThaiQuay.setText(" ");
        lblGioMoCa.setText("—");
        lblCapNhatLuc.setText(" ");

        lblQuyDauCa.setText("0 đ");
        lblThuTienMat.setText("0 đ");
        lblHoanTienMat.setText("0 đ");
        lblTienLyThuyet.setText("0 đ");
        khoiTaoBangMenhGiaRong();
        modelGiaoDich.setRowCount(0);
        lblTongMenhGia.setText("Tổng số tờ đầu ca: 0 tờ");
        lblTongGiaoDich.setText("Không có giao dịch ca đang mở.");
        lblCanhBao.setText("Bạn hiện không có ca làm việc đang mở.");
        btnKetCa.setEnabled(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnTaiLai) {
            taiDuLieu();
        } else if (src == btnKetCa) {
            xuLyKetCa();
        }
    }

    private void xuLyKetCa() {
        try {
            taiDuLieu();
            if (caDangMo == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Hiện không còn ca đang mở để kết ca!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            PhanCongCa_BUS pcBus = new PhanCongCa_BUS();
            int soDonNhap = pcBus.demDonNhapTrongCa(caDangMo.getMaPhanCong());
            if (soDonNhap > 0) {
                Object[] luaChon = {
                    "Hủy " + soDonNhap + " đơn nháp & tiếp tục kết ca", "Quay lại xử lý"
                };
                int chon =
                        JOptionPane.showOptionDialog(
                                this,
                                "Ca hiện tại còn "
                                        + soDonNhap
                                        + " hóa đơn nháp (Chưa thanh toán).\n"
                                        + "Cần thanh toán hoặc hủy hết đơn nháp trước khi kết ca để tránh giữ khóa Serial.",
                                "Còn đơn nháp chưa xử lý",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE,
                                null,
                                luaChon,
                                luaChon[1]);
                if (chon != 0) {
                    return;
                }
                new HoaDon_BUS().huyTatCaDonNhapTrongCa(caDangMo.getMaPhanCong(), tk);
                taiDuLieu();
                if (caDangMo == null) {
                    return;
                }
            }
            double tienLyThuyet = pcBus.tienLyThuyet(caDangMo.getMaPhanCong(), tk);

            CaLamViec caLV = caDangMo.getCaLamViec();
            String tenCa =
                    (caLV != null && caLV.getTenCa() != null && !caLV.getTenCa().isBlank())
                            ? (caLV.getMaCa() + " - " + caLV.getTenCa())
                            : (caLV == null ? "" : caLV.getMaCa());
            String khungGio =
                    (caLV != null && caLV.getGioBatDau() != null && caLV.getGioKetThuc() != null)
                            ? (caLV.getGioBatDau().format(DINH_DANG_GIO_CA)
                                    + " – "
                                    + caLV.getGioKetThuc().format(DINH_DANG_GIO_CA))
                            : "Theo danh mục ca";
            String tenQuay =
                    (caDangMo.getMaQuay() == null || caDangMo.getMaQuay().isBlank())
                            ? "Không giữ két"
                            : caDangMo.getMaQuay().trim();

            String thongTin =
                    "Mã phân công: "
                            + caDangMo.getMaPhanCong()
                            + "   |   Ca: "
                            + tenCa
                            + " ("
                            + khungGio
                            + ")   |   Quầy: "
                            + tenQuay
                            + "\nQuỹ đầu ca: "
                            + dinhDangTienViet(cacheQuyDau)
                            + " đ   |   Thu tiền mặt: +"
                            + dinhDangTienViet(cacheThuTM)
                            + " đ   |   Hoàn tiền mặt: -"
                            + dinhDangTienViet(cacheHoanTM)
                            + " đ";

            StringBuilder giaiTrinh = new StringBuilder();
            int[] soToCuoiCa = !caDangMo.coGiuKet() ? new int[PhanCongCa.MENH_GIA.length] :
                    DangNhap_GUI.hienHopThoaiKiemDemMenhGia(
                            this,
                            "Kết ca & Kiểm tiền cuối ca",
                            thongTin,
                            Double.valueOf(tienLyThuyet),
                            giaiTrinh);
            if (soToCuoiCa == null) {
                return;
            }

            String maCaVuaDong = caDangMo.getMaPhanCong();
            pcBus.dongCaVoiMenhGia(
                    maCaVuaDong, soToCuoiCa, giaiTrinh.toString(), tk);

            JOptionPane.showMessageDialog(
                    this,
                    "Đã đối soát và đóng ca ("
                            + maCaVuaDong
                            + ") thành công!\nHệ thống sẽ đăng xuất về màn hình Đăng nhập.",
                    "Kết ca thành công",
                    JOptionPane.INFORMATION_MESSAGE);

            if (main != null) {
                main.dangXuatSauKetCa(maCaVuaDong);
            } else {
                java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
                if (win != null) {
                    win.dispose();
                }
                new DangNhap_GUI().setVisible(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết ca:\n" + ex.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Không thực hiện được",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String dinhDangTienViet(double soTien) {
        return InHoaDon.tien(soTien);
    }
}
