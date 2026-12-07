package gui;

import bus.ChiTietHoaDon_BUS;
import bus.ChuongTrinhKhuyenMai_BUS;
import bus.HoaDon_BUS;
import bus.KhachHang_BUS;
import bus.SanPhamSerial_BUS;
import bus.SanPham_BUS;

import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.KhachHang;
import entity.SanPham;
import entity.SanPhamSerial;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class BanHang_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER,
            SURFACE = GiaoDien.SURFACE,
            ERROR = GiaoDien.ERROR,
            SUCCESS = GiaoDien.SUCCESS;

    private static final double VAT = 0.10;
    private static final DateTimeFormatter DINH_DANG_NGAY_NHAP =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TaiKhoan tk;
    private final List<ChiTietHoaDon> gio = new ArrayList<>();
    private List<SanPham> sanPham = new ArrayList<>();
    private final List<ChuongTrinhKhuyenMai> khuyenMai = new ArrayList<>();
    private List<Object[]> dsDeXuat = new ArrayList<>();

    private String maHoaDon;
    private double thueSuat = VAT;
    private boolean dangNap;
    private boolean dangCapNhatKM;
    private boolean nguoiDungChonKhongKM;

    // 1. Thanh Quét Mã Vạch / Nhập Mã SP
    private final JTextField txtQuetMa =
            new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty() && !hasFocus()) {
                        g.setColor(MUTED);
                        g.setFont(GiaoDien.phong(Font.PLAIN, 14));
                        g.drawString(
                                "Quét mã vạch sản phẩm hoặc nhập mã rồi nhấn Enter…",
                                12,
                                (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
                    }
                }
            };
    private final JButton btnThemMa = GiaoDien.nutChinh("Thêm"),
            btnTraCuu = GiaoDien.nut("Tra cứu tư vấn"),
            btnTai = GiaoDien.nut("Tải lại");
    private final JLabel lblThongBaoQuet = nhan(" ", 13, false, MUTED);

    // 2. Bảng Giỏ Hàng rộng rãi ở giữa cột trái
    private final DefaultTableModel modelGio =
            GiaoDien.model(
                    "Mã vạch",
                    "Tên sản phẩm",
                    "Serial / Bảo hành",
                    "Đơn giá",
                    "Số lượng",
                    "Thành tiền");
    private final JTable tblGio = GiaoDien.bang(modelGio);
    private final JButton btnTangSL = GiaoDien.nut("Tăng số lượng"),
            btnGiamSL = GiaoDien.nut("Giảm số lượng"),
            btnXemSerial = GiaoDien.nut("Đổi Serial"),
            btnXoaDong = GiaoDien.nut("Xóa dòng");

    // 3. Khu vực Đề xuất tự động: Sản phẩm bán chạy / Thường mua (lưới 2 x 4 gọn nhẹ)
    private final JPanel pnlDeXuat = new JPanel(new GridLayout(2, 4, 8, 8));

    // 4. Cột phải: Khách hàng + 1 Khuyến mãi cấp đơn + Tổng tiền & Thanh toán
    private KhachHang khachChon;
    private final JTextField txtKhach = new JTextField("Khách vãng lai");
    private final JButton btnKhach = GiaoDien.nut("Tìm số điện thoại");
    private final JButton btnBoKhach = GiaoDien.nut("Bỏ");
    private final JTextField txtDiem = new JTextField("0", 6);
    private final JComboBox<ChuongTrinhKhuyenMai> cboKhuyenMai = new JComboBox<>();
    private final JLabel lblChiTietKM = nhan(" ", 12, false, MUTED);

    private final JButton btnMoi = GiaoDien.nut("Đơn mới"),
            btnLuu = GiaoDien.nut("Lưu đơn nháp"),
            btnThanhToan = GiaoDien.nutChinh("Thanh toán");

    private final JLabel lblDon = nhan("Đơn mới", 13, true, PRIMARY_DARK),
            lblSoDong = nhan("0 sản phẩm · 0 dòng", 13, true, PRIMARY),
            lblDiemCo = nhan("Khách vãng lai · Không dùng điểm", 12, false, MUTED),
            lblHang = nhan("0 đ", 14, false, TEXT),
            lblGiam = nhan("0 đ", 14, true, PRIMARY),
            lblQuyDoi = nhan("0 đ", 14, false, PRIMARY),
            lblVAT = nhan("0 đ", 14, false, TEXT),
            lblLamTron = nhan("0 đ", 14, false, TEXT),
            lblTenVAT = nhan("VAT (10%)", 13, false, MUTED),
            lblTong = nhan("0 đ", 24, true, PRIMARY),
            lblLoi = nhan(" ", 12, false, ERROR);

    public BanHang_GUI(TaiKhoan tk) {
        this.tk = tk;
        GiaoDien.boCuc(this);

        // --- CỘT TRÁI (62%): Quét mã + Bảng giỏ hàng + Đề xuất bán chạy ---
        JPanel oQuet = new JPanel(new BorderLayout(8, 0));
        oQuet.setOpaque(false);
        oQuet.add(txtQuetMa, BorderLayout.CENTER);
        oQuet.add(GiaoDien.dong(btnThemMa, btnTraCuu, btnTai), BorderLayout.EAST);

        txtQuetMa.setToolTipText("Quét mã vạch / Serial (Zebex Z-3100) rồi nhấn Enter (F2)");
        btnTai.setToolTipText("Tải lại dữ liệu sản phẩm và khuyến mãi (F5)");
        btnLuu.setToolTipText("Lưu giỏ hàng hiện tại thành hóa đơn nháp (F8)");
        btnThanhToan.setToolTipText("Mở màn hình thanh toán & in hóa đơn (F9)");
        cboKhuyenMai.setToolTipText("Mỗi hóa đơn chỉ áp dụng tối đa 1 chương trình khuyến mãi");

        JPanel theQuet =
                GiaoDien.the(
                        "Quét mã vạch sản phẩm",
                        oQuet,
                        lblThongBaoQuet);

        tblGio.setRowHeight(36);
        JPanel dauGio = hang(lblDon, lblSoDong);
        JPanel noiDungGio = new JPanel(new BorderLayout(0, 6));
        noiDungGio.setOpaque(false);
        noiDungGio.add(dauGio, BorderLayout.NORTH);
        noiDungGio.add(GiaoDien.cuon(tblGio), BorderLayout.CENTER);

        btnXemSerial.setVisible(false);
        JPanel thanhNutGio = GiaoDien.dong(btnTangSL, btnGiamSL, btnXemSerial, btnXoaDong);
        JPanel theGio = GiaoDien.the("Giỏ hàng hiện tại", noiDungGio, thanhNutGio);

        pnlDeXuat.setOpaque(false);
        JPanel theDeXuat =
                GiaoDien.the(
                        "Bán chạy toàn cửa hàng · 30 ngày gần nhất",
                        pnlDeXuat,
                        null);

        JPanel cotTrai = new JPanel(new BorderLayout(0, 10));
        cotTrai.setOpaque(false);
        cotTrai.add(theQuet, BorderLayout.NORTH);
        cotTrai.add(theGio, BorderLayout.CENTER);
        cotTrai.add(theDeXuat, BorderLayout.SOUTH);

        // --- CỘT PHẢI (38%): Khách hàng + Khuyến mãi cấp đơn + Thanh toán ---
        txtKhach.setEditable(false);
        txtKhach.setFocusable(false);
        txtKhach.setToolTipText("Nhấn 'Tìm số điện thoại' để tra cứu và chọn khách hàng thành viên");
        btnBoKhach.setToolTipText("Bỏ chọn khách hàng thành viên, quay lại Khách vãng lai");
        btnBoKhach.setVisible(false);

        JPanel dongKhach = new JPanel(new BorderLayout(6, 0));
        dongKhach.setOpaque(false);
        dongKhach.add(txtKhach, BorderLayout.CENTER);
        dongKhach.add(GiaoDien.dong(btnKhach, btnBoKhach), BorderLayout.EAST);

        txtDiem.setHorizontalAlignment(JTextField.RIGHT);
        JPanel dongDiem = hang(nhan("Điểm tích lũy sử dụng", 13, false, TEXT), txtDiem);
        JPanel theKhach =
                GiaoDien.the(
                        "Khách hàng",
                        cot(8, dongKhach, lblDiemCo, dongDiem),
                        null);

        cboKhuyenMai.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> l, Object v, int i, boolean s, boolean f) {
                        ChuongTrinhKhuyenMai km = (ChuongTrinhKhuyenMai) v;
                        String chu =
                                km == null
                                        ? "-- Không áp dụng khuyến mãi --"
                                        : km.getTenChuongTrinh() + " (" + km.getTomTatUuDai() + ")";
                        return super.getListCellRendererComponent(l, chu, i, s, f);
                    }
                });
        JPanel theKM =
                GiaoDien.the(
                        "Khuyến mãi hóa đơn",
                        cot(6, cboKhuyenMai, lblChiTietKM),
                        null);
        theKM.setToolTipText("Mỗi hóa đơn chỉ áp dụng tối đa 1 chương trình khuyến mãi; thêm sản phẩm để hệ thống tự gợi ý ưu đãi tốt nhất.");

        JPanel chiTietTien =
                cot(
                        6,
                        hang(nhan("Tổng tiền hàng", 13, false, MUTED), lblHang),
                        hang(nhan("Giảm khuyến mãi", 13, false, MUTED), lblGiam),
                        hang(nhan("Quy đổi điểm", 13, false, MUTED), lblQuyDoi),
                        hang(lblTenVAT, lblVAT),
                         hang(nhan("Làm tròn", 13, false, MUTED), lblLamTron));

        JPanel khungTong = hang(nhan("TỔNG THANH TOÁN", 13, true, PRIMARY), lblTong);
        khungTong.setOpaque(true);
        khungTong.setBackground(GiaoDien.PRIMARY_SOFT);
        khungTong.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));

        JPanel nutChinhTT = new JPanel(new GridLayout(1, 1));
        nutChinhTT.setOpaque(false);
        nutChinhTT.add(btnThanhToan);

        lblLoi.setVisible(false);
        JPanel theThanhToan =
                GiaoDien.the(
                        "Tổng kết & Thanh toán",
                        cot(
                                8,
                                chiTietTien,
                                lblLoi,
                                khungTong,
                                nutChinhTT,
                                GiaoDien.dong(btnLuu, btnMoi)),
                        null);

        JPanel noiDungPhai = cot(10, theKhach, theKM, theThanhToan);
        JPanel cotPhai = new JPanel(new BorderLayout());
        cotPhai.setOpaque(false);
        cotPhai.add(GiaoDien.cuonForm(noiDungPhai), BorderLayout.CENTER);

        cotTrai.setMinimumSize(new Dimension(520, 320));
        cotPhai.setMinimumSize(new Dimension(350, 320));
        JSplitPane chia = GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, cotTrai, cotPhai, 0.62);
        add(chia, BorderLayout.CENTER);

        GiaoDien.trangTri(this);

        // Chữ to 16pt cho ô quét mã vạch / Serial theo đúng yêu cầu
        txtQuetMa.setFont(GiaoDien.phong(Font.BOLD, 16));
        txtQuetMa.setPreferredSize(new Dimension(260, 42));
        txtQuetMa.setMinimumSize(new Dimension(180, 42));
        txtDiem.setPreferredSize(new Dimension(84, 32));
        btnThanhToan.setPreferredSize(new Dimension(200, 48));
        btnThanhToan.setFont(GiaoDien.phong(Font.BOLD, 16));

        JButton[] tatCaNut = {
            btnThemMa,
            btnTraCuu,
            btnTai,
            btnTangSL,
            btnGiamSL,
            btnXemSerial,
            btnXoaDong,
            btnKhach,
            btnBoKhach,
            btnMoi,
            btnLuu,
            btnThanhToan
        };
        for (int i = 0; i < tatCaNut.length; i++) {
            tatCaNut[i].addActionListener(this);
        }
        GiaoDien.ganBoQuet1D(txtQuetMa, true, this::xuLyQuetMa);
        cboKhuyenMai.addActionListener(this);

        tblGio.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) {
                                capNhatNutSerialTheoDongChon();
                            }
                        });
        tblGio.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && tblGio.getSelectedRow() >= 0) {
                            xemHoacDoiSerialDongChon();
                        }
                    }
                });

        txtDiem.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                tinh();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                tinh();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                tinh();
                            }
                        });

        GiaoDien.phimTat(this, "F2", () -> GiaoDien.tieuDiem(txtQuetMa));
        GiaoDien.phimTat(this, "F5", btnTai);
        GiaoDien.phimTat(this, "F8", btnLuu);
        GiaoDien.phimTat(this, "F9", btnThanhToan);
        GiaoDien.phimTat(this, "ctrl N", btnMoi);
        GiaoDien.phimTat(this, "ctrl ENTER", btnThanhToan);

        loadDanhMuc();
        capNhatGio();
        SwingUtilities.invokeLater(() -> txtQuetMa.requestFocusInWindow());
    }

    public List<ChiTietHoaDon> getGio() {
        return gio;
    }

    public ChuongTrinhKhuyenMai getKhuyenMaiDangChon() {
        return (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();
    }

    public void loadDanhMuc() {
        dangNap = true;
        try {
            sanPham = new SanPham_BUS().getAllSanPham();
            if (khachChon != null && khachChon.getMaKhachHang() != null) {
                KhachHang moiNhat = new KhachHang_BUS().timTheoMa(khachChon.getMaKhachHang());
                capNhatHienThiKhach(moiNhat);
            }
            khuyenMai.clear();
            khuyenMai.addAll(new ChuongTrinhKhuyenMai_BUS().getAllChuongTrinhKhuyenMai());
            dsDeXuat = new HoaDon_BUS().topSanPhamBanChay(8);
            veDeXuatBanChay();
        } catch (Exception e) {
            if (isShowing()) {
                baoLoi(e);
            }
        } finally {
            dangNap = false;
            dongBoKhuyenMaiTheoGio(null);
            tinh();
        }
    }

    private void capNhatHienThiKhach(KhachHang k) {
        this.khachChon = k;
        txtKhach.setText(
                k == null
                        ? "Khách vãng lai"
                        : k.getHoTen() + " · " + k.getSoDienThoai());
        btnBoKhach.setVisible(k != null);
        if (btnBoKhach.getParent() != null) {
            btnBoKhach.getParent().revalidate();
            btnBoKhach.getParent().repaint();
        }
    }

    private void chonKhachHang(KhachHang k) {
        capNhatHienThiKhach(k);
        if (!dangNap && k == null) {
            txtDiem.setText("0");
        }
        tinh();
    }

    private void veDeXuatBanChay() {
        pnlDeXuat.removeAll();
        if (dsDeXuat == null || dsDeXuat.isEmpty()) {
            pnlDeXuat.setLayout(new GridLayout(1, 1));
            pnlDeXuat.add(nhan("Chưa có sản phẩm còn hàng đã bán trong 30 ngày qua.", 13, false, MUTED));
        } else {
            pnlDeXuat.setLayout(new GridLayout(2, 4, 8, 8));
            int gioiHan = Math.min(8, dsDeXuat.size());
            for (int i = 0; i < gioiHan; i++) {
                Object[] muc = dsDeXuat.get(i);
                SanPham sp = (SanPham) muc[0];
                int daBan = ((Number) muc[1]).intValue();
                pnlDeXuat.add(taoNutDeXuat(sp, daBan));
            }
            for (int i = gioiHan; i < 8; i++) {
                JPanel oTrong = new JPanel();
                oTrong.setOpaque(false);
                pnlDeXuat.add(oTrong);
            }
        }
        pnlDeXuat.revalidate();
        pnlDeXuat.repaint();
    }

    private JPanel taoNutDeXuat(SanPham sp, int daBan) {
        JPanel the = new JPanel(new BorderLayout(0, 3));
        the.setBackground(GiaoDien.FORM_BACKGROUND);
        the.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(6, 8, 6, 8)));
        the.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        the.setToolTipText(
                sp.getTenSanPham()
                        + " — Giá: "
                        + formatGia(sp.getDonGiaBan())
                        + " đ — Bấm để thêm vào giỏ");

        String tenNgan = catNganChuoi(sp.getTenSanPham(), 30);
        JLabel lblTen = nhan(tenNgan, 12, true, TEXT);
        JLabel lblGia = nhan(formatGia(sp.getDonGiaBan()) + " đ", 13, true, PRIMARY);
        String thongKe = "Còn " + sp.getSoLuongTon() + " sản phẩm";
        JLabel lblPhu =
                nhan(thongKe, 11, false, sp.getSoLuongTon() <= 5 ? ERROR : MUTED);

        the.add(lblTen, BorderLayout.NORTH);
        the.add(lblGia, BorderLayout.CENTER);
        the.add(lblPhu, BorderLayout.SOUTH);

        MouseAdapter xuLyBam =
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        try {
                            String serialDaGan = themNhanhTuDeXuat(sp);
                            if (serialDaGan != null) {
                                hienThongBaoQuet(
                                        "Đã thêm vào giỏ: "
                                                + sp.getTenSanPham()
                                                + " · Serial "
                                                + serialDaGan,
                                        false);
                            } else {
                                hienThongBaoQuet(
                                        "Đã thêm vào giỏ: " + sp.getTenSanPham(), false);
                            }
                            txtQuetMa.requestFocusInWindow();
                        } catch (Exception ex) {
                            hienThongBaoQuet(ex.getMessage(), true);
                            baoLoi(ex);
                        }
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        the.setBackground(GiaoDien.SELECT);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        the.setBackground(GiaoDien.FORM_BACKGROUND);
                    }
                };
        the.addMouseListener(xuLyBam);
        lblTen.addMouseListener(xuLyBam);
        lblGia.addMouseListener(xuLyBam);
        lblPhu.addMouseListener(xuLyBam);
        return the;
    }

    public boolean daCoSerialTrongGio(String soSerial) {
        if (soSerial == null || soSerial.trim().isEmpty()) {
            return false;
        }
        String canTim = soSerial.trim();
        for (int i = 0; i < gio.size(); i++) {
            List<String> dsSr = gio.get(i).tachDanhSachSerial();
            for (int j = 0; j < dsSr.size(); j++) {
                if (dsSr.get(j).equalsIgnoreCase(canTim)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int tongSoLuongTrongGioCuaSP(String maSP) {
        int tong = 0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (d.getSanPham() != null && maSP.equalsIgnoreCase(d.getSanPham().getMaSanPham())) {
                tong += d.getSoLuong();
            }
        }
        return tong;
    }

    private SanPham timSanPhamMoiNhat(SanPham spGoc) {
        if (spGoc == null || spGoc.getMaSanPham() == null) {
            return spGoc;
        }
        for (int i = 0; i < sanPham.size(); i++) {
            SanPham s = sanPham.get(i);
            if (spGoc.getMaSanPham().equalsIgnoreCase(s.getMaSanPham())) {
                return s;
            }
        }
        return spGoc;
    }

    public void themSanPhamKemSerial(SanPham spInput, SanPhamSerial serial) {
        if (serial == null || serial.getSoSerial() == null || serial.getSoSerial().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã Serial không hợp lệ.");
        }
        String soSerial = serial.getSoSerial().trim();
        // Review Focus #1: Chặn ngay nếu Serial đã nằm trong giỏ hàng
        if (daCoSerialTrongGio(soSerial)) {
            throw new IllegalArgumentException("Serial " + soSerial + " đã có trong giỏ hàng!");
        }
        boolean hopLeTrangThai =
                "Trong kho".equals(serial.getTrangThai())
                        || ("Giữ đơn nháp".equals(serial.getTrangThai())
                                && maHoaDon != null
                                && maHoaDon.equals(serial.getMaHoaDonHienTai()));
        if (!hopLeTrangThai) {
            throw new IllegalArgumentException(
                    "Serial " + soSerial + " không khả dụng (" + serial.getTrangThai() + ")!");
        }

        SanPham sp = timSanPhamMoiNhat(spInput != null ? spInput : serial.getSanPham());
        if (sp != null && (serial.getSanPham() == null
                || !sp.getMaSanPham().equalsIgnoreCase(serial.getSanPham().getMaSanPham()))) {
            throw new IllegalArgumentException("Serial không thuộc sản phẩm này.");
        }
        if (sp == null || !"Đang bán".equals(sp.getTrangThai())) {
            throw new IllegalArgumentException("Sản phẩm của Serial này không còn đang bán.");
        }
        if (tongSoLuongTrongGioCuaSP(sp.getMaSanPham()) + 1 > sp.getSoLuongTon()) {
            throw new IllegalArgumentException(
                    "Không đủ tồn kho cho sản phẩm: " + sp.getTenSanPham());
        }

        ChiTietHoaDon dongMua = timDongMuaThuong(sp.getMaSanPham());
        if (dongMua != null) {
            List<String> dsSr = dongMua.tachDanhSachSerial();
            dsSr.add(soSerial);
            dongMua.setSoLuong(dongMua.getSoLuong() + 1);
            dongMua.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSr));
        } else {
            ChiTietHoaDon moi = new ChiTietHoaDon();
            moi.setSanPham(sp);
            moi.setSoLuong(1);
            moi.setLaQuaTang(false);
            moi.setDonGia(sp.getDonGiaBan());
            moi.setDanhSachSerial(soSerial);
            gio.add(moi);
        }
        capNhatGio();
    }

    private ChiTietHoaDon timDongMuaThuong(String maSP) {
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (!d.isLaQuaTang()
                    && d.getSanPham() != null
                    && maSP.equalsIgnoreCase(d.getSanPham().getMaSanPham())) {
                return d;
            }
        }
        return null;
    }

    private void xuLyQuetMa() {
        String maNhap = GiaoDien.chuanHoaMaQuet(txtQuetMa.getText());
        if (maNhap.isEmpty()) {
            txtQuetMa.requestFocusInWindow();
            return;
        }
        // Kiểm tra trùng Serial ngay trong giỏ kể cả trước khi truy vấn DB
        if (daCoSerialTrongGio(maNhap)) {
            String msg = "Serial " + maNhap + " đã có trong giỏ hàng!";
            hienThongBaoQuet(msg, true);
            JOptionPane.showMessageDialog(this, msg, "Trùng Serial trong giỏ", JOptionPane.WARNING_MESSAGE);
            txtQuetMa.selectAll();
            txtQuetMa.requestFocusInWindow();
            return;
        }
        try {
            // Bước A: Thử tìm theo Serial/IMEI
            SanPhamSerial serial = new SanPhamSerial_BUS().timTheoSerial(maNhap);
            if (serial != null) {
                themSanPhamKemSerial(serial.getSanPham(), serial);
                txtQuetMa.setText("");
                hienThongBaoQuet(
                        "Đã quét Serial "
                                + serial.getSoSerial()
                                + " — "
                                + serial.getSanPham().getTenSanPham(),
                        false);
                txtQuetMa.requestFocusInWindow();
                return;
            }

            // Bước B: Nếu không phải Serial, tìm theo Mã SP hoặc Mã vạch (Barcode)
            SanPham sp = new SanPham_BUS().timTheoMaHoacMaVach(maNhap);
            if (sp == null) {
                hienThongBaoQuet(
                        "Không tìm thấy mã vạch / mã sản phẩm / Serial: "
                                + maNhap
                                + "  (Bấm 'Tra cứu tư vấn' để tìm theo tên hoặc thông số)",
                        true);
                txtQuetMa.selectAll();
                txtQuetMa.requestFocusInWindow();
                return;
            }

            if (!themSanPhamTuDeXuatHoacMa(sp)) return;
            txtQuetMa.setText("");
            hienThongBaoQuet("Đã thêm: " + sp.getTenSanPham(), false);
            txtQuetMa.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            hienThongBaoQuet(ex.getMessage(), true);
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Không thể thêm vào giỏ", JOptionPane.WARNING_MESSAGE);
            txtQuetMa.selectAll();
            txtQuetMa.requestFocusInWindow();
        } catch (Exception ex) {
            hienThongBaoQuet(ex.getMessage(), true);
            baoLoi(ex);
            txtQuetMa.requestFocusInWindow();
        }
    }

    private String themNhanhTuDeXuat(SanPham spGoc) throws SQLException {
        SanPham sp = timSanPhamMoiNhat(spGoc);
        if (sp == null || !"Đang bán".equals(sp.getTrangThai())) {
            throw new IllegalArgumentException("Sản phẩm không còn đang bán.");
        }
        if (sp.getSoLuongTon() <= 0
                || tongSoLuongTrongGioCuaSP(sp.getMaSanPham()) + 1 > sp.getSoLuongTon()) {
            throw new IllegalArgumentException(
                    "Sản phẩm "
                            + sp.getTenSanPham()
                            + " không đủ tồn kho (Tồn: "
                            + sp.getSoLuongTon()
                            + ").");
        }
        if (!sp.isQuanLySerial()) {
            themSanPhamTuDeXuatHoacMa(sp);
            return null;
        }
        List<SanPhamSerial> khaDung = layDanhSachSerialKhaDungChoSP(sp.getMaSanPham());
        if (khaDung.isEmpty()) {
            throw new IllegalArgumentException(
                    "Không còn mã Serial khả dụng trong kho cho: " + sp.getTenSanPham());
        }
        SanPhamSerial srDau = khaDung.get(0);
        themSanPhamKemSerial(sp, srDau);
        return srDau.getSoSerial();
    }

    private boolean themSanPhamTuDeXuatHoacMa(SanPham spGoc) throws SQLException {
        SanPham sp = timSanPhamMoiNhat(spGoc);
        if (sp == null || !"Đang bán".equals(sp.getTrangThai())) {
            throw new IllegalArgumentException("Sản phẩm không còn đang bán.");
        }
        if (sp.getSoLuongTon() <= 0
                || tongSoLuongTrongGioCuaSP(sp.getMaSanPham()) + 1 > sp.getSoLuongTon()) {
            throw new IllegalArgumentException(
                    "Sản phẩm " + sp.getTenSanPham() + " không đủ tồn kho (Tồn: " + sp.getSoLuongTon() + ").");
        }

        if (!sp.isQuanLySerial()) {
            ChiTietHoaDon d = timDongMuaThuong(sp.getMaSanPham());
            if (d != null) {
                d.setSoLuong(d.getSoLuong() + 1);
            } else {
                ChiTietHoaDon moi = new ChiTietHoaDon();
                moi.setSanPham(sp);
                moi.setSoLuong(1);
                moi.setLaQuaTang(false);
                moi.setDonGia(sp.getDonGiaBan());
                gio.add(moi);
            }
            capNhatGio();
        } else {
            SanPhamSerial chon = chonMotSerialTrongKho(sp, "Chọn Serial/IMEI cho sản phẩm");
            if (chon == null) {
                hienThongBaoQuet("Đã hủy nhập Serial. Giỏ hàng giữ nguyên.", false);
                txtQuetMa.requestFocusInWindow();
                return false;
            }
            themSanPhamKemSerial(sp, chon);
        }
        return true;
    }

    /** Giao tiếp với màn Tra cứu tư vấn của Tuyên. */
    public void themTuTraCuu(SanPham sp, String soSerial) {
        if (sp == null) {
            throw new IllegalArgumentException("Chưa chọn sản phẩm để thêm vào POS.");
        }
        try {
            if (soSerial != null && !soSerial.trim().isEmpty()) {
                String srNhap = soSerial.trim();
                if (daCoSerialTrongGio(srNhap)) {
                    throw new IllegalArgumentException("Serial " + srNhap + " đã có trong giỏ hàng!");
                }
                SanPhamSerial sr = null;
                if (bus.SaoLuu_BUS.daKetNoiCSDL()) {
                    sr = new SanPhamSerial_BUS().timTheoSerial(srNhap);
                }
                if (sr == null) {
                    throw new IllegalArgumentException("Không tìm thấy Serial trong kho.");
                }
                themSanPhamKemSerial(sp, sr);
                hienThongBaoQuet(
                        "Đã nhận từ màn Tra cứu: " + sp.getTenSanPham() + " · " + srNhap, false);
            } else {
                if (!themSanPhamTuDeXuatHoacMa(sp)) return;
                hienThongBaoQuet("Đã nhận từ màn Tra cứu: " + sp.getTenSanPham(), false);
            }
            txtQuetMa.requestFocusInWindow();
        } catch (SQLException ex) {
            throw new IllegalArgumentException("Lỗi kiểm tra Serial/Tồn kho: " + ex.getMessage());
        }
    }

    private List<SanPhamSerial> layDanhSachSerialKhaDungChoSP(String maSP) throws SQLException {
        SanPhamSerial_BUS bus = new SanPhamSerial_BUS();
        List<SanPhamSerial> tatCa = bus.getTheoSanPham(maSP, null);
        List<SanPhamSerial> khaDung = new ArrayList<>();
        for (int i = 0; i < tatCa.size(); i++) {
            SanPhamSerial sr = tatCa.get(i);
            if (daCoSerialTrongGio(sr.getSoSerial())) {
                continue;
            }
            boolean hopLe =
                    "Trong kho".equals(sr.getTrangThai())
                            || ("Giữ đơn nháp".equals(sr.getTrangThai())
                                    && maHoaDon != null
                                    && maHoaDon.equals(sr.getMaHoaDonHienTai()));
            if (hopLe) {
                khaDung.add(sr);
            }
        }
        return khaDung;
    }

    private SanPhamSerial chonMotSerialTrongKho(SanPham sp, String tieuDeHopThoai)
            throws SQLException {
        return chonMotSerialTrongKho(sp, tieuDeHopThoai, null);
    }

    private SanPhamSerial chonMotSerialTrongKho(
            SanPham sp, String tieuDeHopThoai, List<String> daChonTam) throws SQLException {
        List<SanPhamSerial> tatCaKhaDung = layDanhSachSerialKhaDungChoSP(sp.getMaSanPham());
        List<SanPhamSerial> khaDung = new ArrayList<>();
        for (int i = 0; i < tatCaKhaDung.size(); i++) {
            SanPhamSerial sr = tatCaKhaDung.get(i);
            boolean trungTam = false;
            if (daChonTam != null) {
                for (int j = 0; j < daChonTam.size(); j++) {
                    if (sr.getSoSerial().equalsIgnoreCase(daChonTam.get(j))) {
                        trungTam = true;
                        break;
                    }
                }
            }
            if (!trungTam) {
                khaDung.add(sr);
            }
        }
        if (khaDung.isEmpty()) {
            throw new IllegalArgumentException(
                    "Không còn mã Serial khả dụng trong kho cho: " + sp.getTenSanPham());
        }

        Window chu = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        chu,
                        tieuDeHopThoai + " — " + sp.getTenSanPham(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JTextField txtLocSerial = new JTextField();
        txtLocSerial.enableInputMethods(false);
        txtLocSerial.setToolTipText("Quét hoặc gõ nhanh Serial cần chọn rồi nhấn Enter");
        DefaultTableModel mdl = GiaoDien.model("Số Serial / IMEI", "Ngày nhập kho", "Phiếu nhập", "Trạng thái");
        JTable bangSr = GiaoDien.bang(mdl);
        bangSr.setRowHeight(32);

        Runnable napBangSr =
                new Runnable() {
                    @Override
                    public void run() {
                        String tu = txtLocSerial.getText().trim().toLowerCase(Locale.ROOT);
                        mdl.setRowCount(0);
                        for (int i = 0; i < khaDung.size(); i++) {
                            SanPhamSerial sr = khaDung.get(i);
                            if (tu.isEmpty()
                                    || sr.getSoSerial().toLowerCase(Locale.ROOT).contains(tu)) {
                                mdl.addRow(
                                        new Object[] {
                                            sr.getSoSerial(),
                                            sr.getNgayNhap() == null
                                                    ? "—"
                                                    : sr.getNgayNhap()
                                                            .toLocalDate()
                                                            .format(DINH_DANG_NGAY_NHAP),
                                            sr.getMaPhieuNhap() == null ? "—" : sr.getMaPhieuNhap(),
                                            sr.getTrangThai()
                                        });
                            }
                        }
                    }
                };
        napBangSr.run();

        final SanPhamSerial[] ketQua = {null};
        JButton btnChon = GiaoDien.nutChinh("Gắn Serial vào giỏ");
        JButton btnHuy = GiaoDien.nut("Hủy");

        ActionListener xacNhanChon =
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent ev) {
                        String nhapThang = txtLocSerial.getText().trim();
                        if (!nhapThang.isEmpty()) {
                            for (int i = 0; i < khaDung.size(); i++) {
                                if (khaDung.get(i).getSoSerial().equalsIgnoreCase(nhapThang)) {
                                    ketQua[0] = khaDung.get(i);
                                    dlg.dispose();
                                    return;
                                }
                            }
                        }
                        int dongChon = bangSr.getSelectedRow();
                        if (dongChon >= 0) {
                            int modelRow = bangSr.convertRowIndexToModel(dongChon);
                            String srChon = String.valueOf(mdl.getValueAt(modelRow, 0));
                            for (int i = 0; i < khaDung.size(); i++) {
                                if (khaDung.get(i).getSoSerial().equalsIgnoreCase(srChon)) {
                                    ketQua[0] = khaDung.get(i);
                                    dlg.dispose();
                                    return;
                                }
                            }
                        }
                        JOptionPane.showMessageDialog(
                                dlg, "Hãy chọn 1 dòng Serial trong bảng hoặc nhập đầy đủ Serial/IMEI.");
                        txtLocSerial.selectAll();
                        txtLocSerial.requestFocusInWindow();
                    }
                };

        bangSr.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        int dong = bangSr.getSelectedRow();
                        if (dong >= 0) {
                            int modelRow = bangSr.convertRowIndexToModel(dong);
                            String srChon = String.valueOf(mdl.getValueAt(modelRow, 0));
                            if (e.getClickCount() == 2) {
                                for (int i = 0; i < khaDung.size(); i++) {
                                    if (khaDung.get(i).getSoSerial().equalsIgnoreCase(srChon)) {
                                        ketQua[0] = khaDung.get(i);
                                        dlg.dispose();
                                        return;
                                    }
                                }
                            }
                        }
                    }
                });

        txtLocSerial.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                napBangSr.run();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                napBangSr.run();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                napBangSr.run();
                            }
                        });
        txtLocSerial.addActionListener(xacNhanChon);
        btnChon.addActionListener(xacNhanChon);
        btnHuy.addActionListener(ev -> dlg.dispose());
        JPanel dau =
                GiaoDien.form(
                        1,
                        "Quét hoặc nhập đầy đủ Serial/IMEI (" + khaDung.size() + " máy trong kho)",
                        txtLocSerial);
        root.add(dau, BorderLayout.NORTH);
        root.add(GiaoDien.cuon(bangSr), BorderLayout.CENTER);
        root.add(GiaoDien.dong(btnChon, btnHuy), BorderLayout.SOUTH);

        GiaoDien.trangTri(root);
        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(580, 420);
        dlg.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(() -> txtLocSerial.requestFocusInWindow());
        dlg.setVisible(true);
        return ketQua[0];
    }

    private List<ChiTietHoaDon> layDongMuaThuong() {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (!d.isLaQuaTang()) {
                ds.add(d);
            }
        }
        return ds;
    }

    private SanPham timSanPhamTheoMa(String maSP) {
        if (maSP == null) return null;
        for (int i = 0; i < sanPham.size(); i++) {
            if (maSP.equalsIgnoreCase(sanPham.get(i).getMaSanPham())) {
                return sanPham.get(i);
            }
        }
        try {
            if (bus.SaoLuu_BUS.daKetNoiCSDL()) {
                return new SanPham_BUS().timTheoMaHoacMaVach(maSP);
            }
        } catch (Exception ignore) {
        }
        return null;
    }

    private boolean duTonChoQuaTang(ChuongTrinhKhuyenMai km) {
        if (km == null || !ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            return true;
        }
        SanPham spTang = timSanPhamTheoMa(km.getMaSanPhamTang());
        if (spTang == null || !"Đang bán".equals(spTang.getTrangThai())) {
            return false;
        }
        int daMuaThuong = 0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            if (!d.isLaQuaTang()
                    && d.getSanPham() != null
                    && spTang.getMaSanPham().equalsIgnoreCase(d.getSanPham().getMaSanPham())) {
                daMuaThuong += d.getSoLuong();
            }
        }
        return km.duTonQuaTang(spTang, daMuaThuong);
    }

    private double uocTinhLoiIchKhuyenMai(
            ChuongTrinhKhuyenMai km, List<ChiTietHoaDon> dongMua) {
        if (km == null) return 0.0;
        if (ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            SanPham spTang = timSanPhamTheoMa(km.getMaSanPhamTang());
            if (spTang == null || spTang.isQuanLySerial()) {
                return 0.0;
            }
            return HoaDon.lamTronTien(spTang.getDonGiaBan() * km.getSoLuongTang());
        }
        return km.tinhSoTienGiam(dongMua);
    }

    private void dongBoKhuyenMaiTheoGio(String maKMUuTien) {
        List<ChiTietHoaDon> dongMua = layDongMuaThuong();
        if (dongMua.isEmpty()) {
            nguoiDungChonKhongKM = false;
        }
        ChuongTrinhKhuyenMai dangChonCu = (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();
        String maGiu =
                maKMUuTien != null
                        ? maKMUuTien
                        : (dangChonCu == null ? null : dangChonCu.getMaKhuyenMai());

        List<ChuongTrinhKhuyenMai> duDieuKien = new ArrayList<>();
        LocalDate homNay = LocalDate.now();
        for (int i = 0; i < khuyenMai.size(); i++) {
            ChuongTrinhKhuyenMai km = khuyenMai.get(i);
            if (km.duDieuKienApDung(dongMua, homNay) && duTonChoQuaTang(km)) {
                duDieuKien.add(km);
            }
        }

        dangCapNhatKM = true;
        try {
            cboKhuyenMai.removeAllItems();
            cboKhuyenMai.addItem(null);
            for (int i = 0; i < duDieuKien.size(); i++) {
                cboKhuyenMai.addItem(duDieuKien.get(i));
            }

            ChuongTrinhKhuyenMai seChon = null;
            if (maGiu != null) {
                for (int i = 0; i < duDieuKien.size(); i++) {
                    if (maGiu.equalsIgnoreCase(duDieuKien.get(i).getMaKhuyenMai())) {
                        seChon = duDieuKien.get(i);
                        break;
                    }
                }
            }
            if (seChon == null && !nguoiDungChonKhongKM && !duDieuKien.isEmpty()) {
                double loiIchTotNhat = -1.0;
                for (int i = 0; i < duDieuKien.size(); i++) {
                    ChuongTrinhKhuyenMai ungVien = duDieuKien.get(i);
                    double loiIch = uocTinhLoiIchKhuyenMai(ungVien, dongMua);
                    if (loiIch > loiIchTotNhat) {
                        loiIchTotNhat = loiIch;
                        seChon = ungVien;
                    }
                }
            }
            cboKhuyenMai.setSelectedItem(seChon);
        } finally {
            dangCapNhatKM = false;
        }
        dongBoDongQuaTangTrongGio(false);
    }

    private void dongBoDongQuaTangTrongGio(boolean choPhepHoiSerial) {
        ChuongTrinhKhuyenMai km = (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();
        boolean canQuaTang =
                km != null
                        && ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())
                        && !layDongMuaThuong().isEmpty();

        if (!canQuaTang) {
            for (int i = gio.size() - 1; i >= 0; i--) {
                if (gio.get(i).isLaQuaTang()) {
                    gio.remove(i);
                }
            }
            return;
        }

        String maTang = km.getMaSanPhamTang();
        int slTang = km.getSoLuongTang();
        ChiTietHoaDon dongQuaHienCo = null;
        for (int i = gio.size() - 1; i >= 0; i--) {
            ChiTietHoaDon d = gio.get(i);
            if (d.isLaQuaTang()) {
                if (dongQuaHienCo == null
                        && d.getSanPham() != null
                        && maTang.equalsIgnoreCase(d.getSanPham().getMaSanPham())
                        && d.getSoLuong() == slTang) {
                    dongQuaHienCo = d;
                } else {
                    gio.remove(i);
                }
            }
        }

        if (dongQuaHienCo == null) {
            SanPham spTang = timSanPhamTheoMa(maTang);
            if (spTang == null) {
                return;
            }
            ChiTietHoaDon qt = new ChiTietHoaDon();
            qt.setSanPham(spTang);
            qt.setSoLuong(slTang);
            qt.setLaQuaTang(true);
            qt.setDonGia(0.0);
            if (spTang.isQuanLySerial() && choPhepHoiSerial) {
                try {
                    List<String> dsSrTang = new ArrayList<>();
                    for (int c = 0; c < slTang; c++) {
                        SanPhamSerial sr =
                                chonMotSerialTrongKho(
                                        spTang,
                                        "Chọn Serial quà tặng (" + (c + 1) + "/" + slTang + ")",
                                        dsSrTang);
                        if (sr == null) break;
                        dsSrTang.add(sr.getSoSerial());
                    }
                    if (dsSrTang.size() == slTang) {
                        qt.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSrTang));
                    }
                } catch (Exception ex) {
                    baoLoi(ex);
                }
            }
            gio.add(qt);
        }
    }

    private void capNhatGio() {
        capNhatGio(null);
    }

    private void capNhatGio(String maKMUuTien) {
        if (!dangNap) {
            dongBoKhuyenMaiTheoGio(maKMUuTien);
        }
        int dongChonCu = tblGio.getSelectedRow();
        modelGio.setRowCount(0);
        int tongSL = 0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            SanPham sp = d.getSanPham();
            tongSL += d.getSoLuong();
            String maHienThi =
                    (sp.getMaVach() == null || sp.getMaVach().trim().isEmpty())
                            ? sp.getMaSanPham()
                            : sp.getMaVach().trim();
            String tenHienThi =
                    (d.isLaQuaTang() ? "[Quà tặng khuyến mãi] " : "") + sp.getTenSanPham();
            String serialHienThi;
            if (!sp.isQuanLySerial()) {
                serialHienThi =
                        sp.getThoiHanBaoHanh() > 0
                                ? ("Bảo hành " + sp.getThoiHanBaoHanh() + " tháng")
                                : "—";
            } else if (d.getDanhSachSerial() == null || d.getDanhSachSerial().trim().isEmpty()) {
                serialHienThi = "(Chưa chọn Serial)";
            } else {
                serialHienThi = d.getDanhSachSerial();
            }
            String donGiaHienThi = d.isLaQuaTang() ? "0 đ" : formatGia(d.getDonGia()) + " đ";
            String thanhTienHienThi = d.isLaQuaTang() ? "0 đ" : formatGia(d.getTienHang()) + " đ";

            modelGio.addRow(
                    new Object[] {
                        maHienThi,
                        tenHienThi,
                        serialHienThi,
                        donGiaHienThi,
                        d.getSoLuong(),
                        thanhTienHienThi
                    });
        }
        if (dongChonCu >= 0 && dongChonCu < modelGio.getRowCount()) {
            tblGio.setRowSelectionInterval(dongChonCu, dongChonCu);
        } else if (modelGio.getRowCount() > 0) {
            tblGio.setRowSelectionInterval(0, 0);
        }
        lblSoDong.setText(tongSL + " sản phẩm · " + gio.size() + " dòng");
        capNhatNutSerialTheoDongChon();
        tinh();
    }

    private void capNhatNutSerialTheoDongChon() {
        int r = tblGio.getSelectedRow();
        boolean hienNutSerial = false;
        if (r >= 0) {
            int mr = tblGio.convertRowIndexToModel(r);
            if (mr >= 0 && mr < gio.size()) {
                SanPham sp = gio.get(mr).getSanPham();
                hienNutSerial = sp != null && sp.isQuanLySerial();
            }
        }
        btnXemSerial.setVisible(hienNutSerial);
        btnXemSerial.setEnabled(hienNutSerial);
        if (btnXemSerial.getParent() != null) {
            btnXemSerial.getParent().revalidate();
            btnXemSerial.getParent().repaint();
        }
    }

    private ChiTietHoaDon layDongDangChon() {
        int r = tblGio.getSelectedRow();
        if (r < 0) {
            throw new IllegalArgumentException("Vui lòng chọn 1 dòng sản phẩm trong bảng giỏ hàng.");
        }
        return gio.get(tblGio.convertRowIndexToModel(r));
    }

    private void tangSoLuongDongChon() throws SQLException {
        ChiTietHoaDon d = layDongDangChon();
        if (d.isLaQuaTang()) {
            throw new IllegalArgumentException(
                    "Số lượng quà tặng được cố định theo chương trình khuyến mãi.");
        }
        SanPham sp = timSanPhamMoiNhat(d.getSanPham());
        if (tongSoLuongTrongGioCuaSP(sp.getMaSanPham()) + 1 > sp.getSoLuongTon()) {
            throw new IllegalArgumentException(
                    "Không thể vượt quá tồn kho hiện có (" + sp.getSoLuongTon() + ").");
        }
        if (!sp.isQuanLySerial()) {
            d.setSoLuong(d.getSoLuong() + 1);
            capNhatGio();
        } else {
            SanPhamSerial chon = chonMotSerialTrongKho(sp, "Chọn thêm Serial/IMEI");
            if (chon != null) {
                themSanPhamKemSerial(sp, chon);
            }
        }
    }

    private void giamSoLuongDongChon() {
        ChiTietHoaDon d = layDongDangChon();
        if (d.isLaQuaTang()) {
            throw new IllegalArgumentException(
                    "Dòng quà tặng đi kèm khuyến mãi. Đổi khuyến mãi ở cột phải nếu muốn gỡ quà tặng.");
        }
        if (d.getSoLuong() <= 1) {
            gio.remove(d);
            capNhatGio();
            return;
        }
        if (!d.getSanPham().isQuanLySerial()) {
            d.setSoLuong(d.getSoLuong() - 1);
            capNhatGio();
            return;
        }
        List<String> dsSr = d.tachDanhSachSerial();
        if (dsSr.isEmpty()) {
            d.setSoLuong(d.getSoLuong() - 1);
            capNhatGio();
            return;
        }
        Object boSr =
                JOptionPane.showInputDialog(
                        this,
                        "Chọn mã Serial muốn bớt khỏi dòng hàng:",
                        "Giảm số lượng & bớt Serial",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        dsSr.toArray(),
                        dsSr.get(dsSr.size() - 1));
        if (boSr != null) {
            dsSr.remove(boSr.toString());
            d.setSoLuong(d.getSoLuong() - 1);
            d.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSr));
            capNhatGio();
        }
    }

    private void xemHoacDoiSerialDongChon() {
        try {
            ChiTietHoaDon d = layDongDangChon();
            SanPham sp = timSanPhamMoiNhat(d.getSanPham());
            if (!sp.isQuanLySerial()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Sản phẩm '"
                                + sp.getTenSanPham()
                                + "' thuộc nhóm gia dụng không quản lý theo từng Serial/IMEI.",
                        "Thông tin Serial",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<String> dsSrHienTai = d.tachDanhSachSerial();
            if (dsSrHienTai.isEmpty()) {
                SanPhamSerial chon = chonMotSerialTrongKho(sp, "Chọn Serial cho dòng hàng");
                if (chon != null) {
                    dsSrHienTai.add(chon.getSoSerial());
                    d.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSrHienTai));
                    capNhatGio();
                }
                return;
            }
            Object chonCu =
                    JOptionPane.showInputDialog(
                            this,
                            "Danh sách Serial hiện tại của "
                                    + sp.getTenSanPham()
                                    + " ("
                                    + dsSrHienTai.size()
                                    + " máy).\nChọn 1 Serial nếu muốn đổi sang máy khác trong kho:",
                            "Xem / Đổi Serial",
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            dsSrHienTai.toArray(),
                            dsSrHienTai.get(0));
            if (chonCu != null) {
                SanPhamSerial thayThe =
                        chonMotSerialTrongKho(sp, "Chọn Serial mới thay cho " + chonCu);
                if (thayThe != null) {
                    int idx = dsSrHienTai.indexOf(chonCu.toString());
                    if (idx >= 0) {
                        dsSrHienTai.set(idx, thayThe.getSoSerial());
                        d.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSrHienTai));
                        capNhatGio();
                    }
                }
            }
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private int diemHopLe(HoaDon hdTam) {
        int diem;
        try {
            diem = Integer.parseInt(txtDiem.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nhập điểm nguyên không âm.");
        }
        KhachHang k = khachChon;
        int max = hdTam.getDiemSuDungToiDa(gio, k == null ? 0 : k.getDiemTichLuy());
        if (diem < 0 || diem > max) {
            throw new IllegalArgumentException("Điểm có thể dùng: 0 đến " + max + ".");
        }
        return diem;
    }

    private void tinh() {
        if (dangNap) return;
        KhachHang k = khachChon;
        ChuongTrinhKhuyenMai kmChon = (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();

        HoaDon hTam = new HoaDon();
        hTam.setKhuyenMai(kmChon);
        hTam.setThueSuatVAT(thueSuat);

        int maxDiem = hTam.getDiemSuDungToiDa(gio, k == null ? 0 : k.getDiemTichLuy());
        lblDiemCo.setText(
                k == null
                        ? "Khách vãng lai · Không dùng điểm"
                        : "Điểm tích lũy: "
                                + k.getDiemTichLuy()
                                + " · Tối đa dùng đơn này: "
                                + maxDiem);

        if (layDongMuaThuong().isEmpty()) {
            lblChiTietKM.setForeground(MUTED);
            lblChiTietKM.setText("Thêm sản phẩm để hệ thống gợi ý khuyến mãi tốt nhất.");
        } else if (kmChon == null) {
            int soKMDuDK = cboKhuyenMai.getItemCount() - 1;
            lblChiTietKM.setForeground(MUTED);
            lblChiTietKM.setText(
                    soKMDuDK > 0
                            ? "Đang không áp dụng khuyến mãi (có " + soKMDuDK + " chương trình đủ điều kiện)."
                            : "Chưa có chương trình khuyến mãi nào đủ điều kiện cho giỏ này.");
        } else {
            lblChiTietKM.setForeground(PRIMARY_DARK);
            lblChiTietKM.setText("Đang áp dụng: " + kmChon.getTomTatUuDai());
        }

        try {
            int diem = diemHopLe(hTam);
            hTam.setDiemSuDung(diem);

            double tienHang = hTam.getTongTienHang(gio);
            double giamKM = hTam.getTongGiamKhuyenMai(gio);
            double giamDiem = hTam.getTienGiamTuDiem();
            double tienVAT = hTam.getTienVAT(gio);
            double tongTT = hTam.getTongThanhToan(gio);

            lblHang.setText(formatGia(tienHang) + " đ");
            lblGiam.setText((giamKM > 0 ? "− " : "") + formatGia(giamKM) + " đ");
            lblQuyDoi.setText((giamDiem > 0 ? "− " : "") + formatGia(giamDiem) + " đ");
            lblVAT.setText(formatGia(tienVAT) + " đ");
            double dieuChinh = hTam.getDieuChinhLamTron(gio);
            lblLamTron.setText((dieuChinh > 0 ? "+" : "") + formatGia(dieuChinh) + " đ");
            lblTong.setText(formatGia(tongTT) + " đ");
            lblTenVAT.setText("VAT (" + formatGia(thueSuat * 100.0) + "%)");

            lblLoi.setText(" ");
            lblLoi.setVisible(false);
            boolean coHangMua = !layDongMuaThuong().isEmpty();
            btnLuu.setEnabled(coHangMua);
            btnThanhToan.setEnabled(coHangMua);
        } catch (IllegalArgumentException e) {
            lblLoi.setText(e.getMessage());
            lblLoi.setVisible(true);
            lblTong.setText("—");
            btnLuu.setEnabled(false);
            btnThanhToan.setEnabled(false);
        }
    }

    private void donMoi() {
        gio.clear();
        maHoaDon = null;
        thueSuat = VAT;
        nguoiDungChonKhongKM = false;
        txtDiem.setText("0");
        txtQuetMa.setText("");
        capNhatHienThiKhach(null);
        lblDon.setText("Đơn mới");
        hienThongBaoQuet("Đã tạo đơn mới. Sẵn sàng quét mã vạch hoặc Serial/IMEI.", false);
        loadDanhMuc();
        capNhatGio();
        txtQuetMa.requestFocusInWindow();
    }

    public void moHoaDon(String ma) throws Exception {
        HoaDon h = new HoaDon_BUS().tim(ma);
        if (h == null || !"Chưa thanh toán".equals(h.getTrangThaiThanhToan())) {
            throw new IllegalArgumentException("Chỉ mở đơn chưa thanh toán.");
        }
        if (!tk.getNhanVien().getMaNhanVien().equals(h.getNhanVien().getMaNhanVien())) {
            throw new IllegalArgumentException("Chỉ mở đơn do mình lập.");
        }
        if (!gio.isEmpty()
                && !ma.equals(maHoaDon)
                && JOptionPane.showConfirmDialog(
                                this,
                                "Thay giỏ hiện tại bằng đơn nháp " + ma + "?",
                                "Mở hóa đơn nháp",
                                JOptionPane.YES_NO_OPTION)
                        != JOptionPane.YES_OPTION) {
            return;
        }
        loadDanhMuc();
        String maKMDonNhap = null;
        dangNap = true;
        try {
            gio.clear();
            gio.addAll(new ChiTietHoaDon_BUS().getTheoHoaDon(ma));
            KhachHang khDon = null;
            if (h.getKhachHang() != null && h.getKhachHang().getMaKhachHang() != null) {
                khDon = new KhachHang_BUS().timTheoMa(h.getKhachHang().getMaKhachHang());
                if (khDon == null) {
                    khDon = h.getKhachHang();
                }
            }
            capNhatHienThiKhach(khDon);
            maHoaDon = ma;
            thueSuat = h.getThueSuatVAT();
            txtDiem.setText(String.valueOf(h.getDiemSuDung()));
            lblDon.setText("Đơn nháp: " + ma);
            if (h.getKhuyenMai() != null) {
                maKMDonNhap = h.getKhuyenMai().getMaKhuyenMai();
                nguoiDungChonKhongKM = false;
            } else {
                nguoiDungChonKhongKM = true;
            }
        } finally {
            dangNap = false;
            capNhatGio(maKMDonNhap);
        }
    }

    private void moManTraCuuNangCao() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof MainFrame) {
            ((MainFrame) w).moMan("Tra cứu tư vấn");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o == txtQuetMa || o == btnThemMa) {
                xuLyQuetMa();
            } else if (o == btnTraCuu) {
                moManTraCuuNangCao();
            } else if (o == btnTai) {
                loadDanhMuc();
                capNhatGio();
                txtQuetMa.requestFocusInWindow();
            } else if (o == btnTangSL) {
                tangSoLuongDongChon();
                txtQuetMa.requestFocusInWindow();
            } else if (o == btnGiamSL) {
                giamSoLuongDongChon();
                txtQuetMa.requestFocusInWindow();
            } else if (o == btnXemSerial) {
                xemHoacDoiSerialDongChon();
                txtQuetMa.requestFocusInWindow();
            } else if (o == btnXoaDong) {
                ChiTietHoaDon d = layDongDangChon();
                if (d.isLaQuaTang()) {
                    throw new IllegalArgumentException(
                            "Dòng quà tặng đi kèm chương trình khuyến mãi. Hãy đổi lựa chọn ở ô Khuyến mãi nếu muốn bỏ quà tặng.");
                }
                gio.remove(d);
                capNhatGio();
                txtQuetMa.requestFocusInWindow();
            } else if (o == btnBoKhach) {
                chonKhachHang(null);
                txtQuetMa.requestFocusInWindow();
            } else if (o == cboKhuyenMai) {
                if (!dangNap && !dangCapNhatKM) {
                    ChuongTrinhKhuyenMai chon =
                            (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();
                    nguoiDungChonKhongKM = (chon == null && cboKhuyenMai.getItemCount() > 1);
                    dongBoDongQuaTangTrongGio(true);
                    // Điều chỉnh lại điểm nếu vượt mức tối đa mới sau khi đổi khuyến mãi
                    HoaDon hTam = new HoaDon();
                    hTam.setKhuyenMai(chon);
                    hTam.setThueSuatVAT(thueSuat);
                    KhachHang k = khachChon;
                    int maxMoi =
                            hTam.getDiemSuDungToiDa(gio, k == null ? 0 : k.getDiemTichLuy());
                    try {
                        int diemHienTai = Integer.parseInt(txtDiem.getText().trim());
                        if (diemHienTai > maxMoi) {
                            txtDiem.setText(String.valueOf(maxMoi));
                        }
                    } catch (NumberFormatException ignore) {
                    }
                    dangCapNhatKM = true;
                    try {
                        capNhatBangGioKhongResetKM();
                    } finally {
                        dangCapNhatKM = false;
                    }
                    tinh();
                }
            } else if (o == btnKhach) {
                timKhachHang();
            } else if (o == btnMoi) {
                if (gio.isEmpty()
                        || JOptionPane.showConfirmDialog(
                                        this,
                                        "Tạo đơn mới? Giỏ hàng chưa lưu sẽ bị bỏ.",
                                        "Đơn mới",
                                        JOptionPane.YES_NO_OPTION)
                                == JOptionPane.YES_OPTION) {
                    donMoi();
                }
            } else if (o == btnLuu || o == btnThanhToan) {
                if (layDongMuaThuong().isEmpty()) {
                    throw new IllegalArgumentException("Giỏ hàng đang trống.");
                }
                // Nếu thanh toán và có dòng quản lý Serial chưa chọn đủ mã (ví dụ quà tặng có Serial)
                if (o == btnThanhToan) {
                    for (int i = 0; i < gio.size(); i++) {
                        ChiTietHoaDon d = gio.get(i);
                        if (d.getSanPham().isQuanLySerial()
                                && d.tachDanhSachSerial().size() < d.getSoLuong()) {
                            List<String> dsSr = d.tachDanhSachSerial();
                            while (dsSr.size() < d.getSoLuong()) {
                                SanPhamSerial sr =
                                        chonMotSerialTrongKho(
                                                d.getSanPham(),
                                                "Chọn Serial còn thiếu cho "
                                                        + d.getSanPham().getTenSanPham(),
                                                dsSr);
                                if (sr == null) {
                                    throw new IllegalArgumentException(
                                            "Cần chọn đủ Serial/IMEI cho "
                                                    + d.getSanPham().getTenSanPham()
                                                    + " trước khi thanh toán.");
                                }
                                dsSr.add(sr.getSoSerial());
                            }
                            d.setDanhSachSerial(SanPhamSerial_BUS.gopChuoiSerial(dsSr));
                            capNhatBangGioKhongResetKM();
                        }
                    }
                }
                ChuongTrinhKhuyenMai kmApDung =
                        (ChuongTrinhKhuyenMai) cboKhuyenMai.getSelectedItem();
                HoaDon h = new HoaDon(maHoaDon);
                h.setKhachHang(khachChon);
                h.setKhuyenMai(kmApDung);
                h.setThueSuatVAT(thueSuat);
                h.setDiemSuDung(diemHopLe(h));

                maHoaDon = new HoaDon_BUS().luuNhap(h, gio, tk);
                lblDon.setText("Đơn nháp: " + maHoaDon);
                if (o == btnLuu) {
                    JOptionPane.showMessageDialog(
                            this, "Đã lưu đơn nháp: " + maHoaDon);
                } else {
                    ThanhToan_GUI p =
                            new ThanhToan_GUI(
                                    (Frame) SwingUtilities.getWindowAncestor(this), maHoaDon, tk);
                    p.setVisible(true);
                    if (p.daThanhToan()) {
                        donMoi();
                    }
                }
            }
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private void capNhatBangGioKhongResetKM() {
        int dongChonCu = tblGio.getSelectedRow();
        modelGio.setRowCount(0);
        int tongSL = 0;
        for (int i = 0; i < gio.size(); i++) {
            ChiTietHoaDon d = gio.get(i);
            SanPham sp = d.getSanPham();
            tongSL += d.getSoLuong();
            String maHienThi =
                    sp.getMaSanPham()
                            + (sp.getMaVach() == null || sp.getMaVach().trim().isEmpty()
                                    ? ""
                                    : " · " + sp.getMaVach().trim());
            String tenHienThi = (d.isLaQuaTang() ? "[Quà tặng khuyến mãi] " : "") + sp.getTenSanPham();
            String serialHienThi =
                    !sp.isQuanLySerial()
                            ? "—"
                            : (d.getDanhSachSerial() == null || d.getDanhSachSerial().trim().isEmpty()
                                    ? "(Chưa chọn đủ Serial)"
                                    : d.getDanhSachSerial());
            modelGio.addRow(
                    new Object[] {
                        maHienThi,
                        tenHienThi,
                        serialHienThi,
                        d.isLaQuaTang() ? "0 đ" : formatGia(d.getDonGia()) + " đ",
                        d.getSoLuong(),
                        d.isLaQuaTang() ? "0 đ" : formatGia(d.getTienHang()) + " đ"
                    });
        }
        if (dongChonCu >= 0 && dongChonCu < modelGio.getRowCount()) {
            tblGio.setRowSelectionInterval(dongChonCu, dongChonCu);
        }
        lblSoDong.setText(tongSL + " sản phẩm · " + gio.size() + " dòng");
        capNhatNutSerialTheoDongChon();
    }

    private void timKhachHang() {
        Window chu = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(chu, "Tìm khách hàng theo số điện thoại", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JTextField txtTim = new JTextField();
        txtTim.setToolTipText("Gõ một phần số điện thoại, họ tên hoặc mã khách hàng để hiện gợi ý gần đúng");
        JLabel lblTrangThai =
                nhan("Nhập số điện thoại, họ tên hoặc mã khách hàng để tìm...", 12, false, MUTED);

        DefaultTableModel mdl =
                GiaoDien.model("Số điện thoại", "Họ tên", "Mã khách hàng", "Điểm tích lũy");
        JTable bangKH = GiaoDien.bang(mdl);
        bangKH.setRowHeight(32);

        List<KhachHang> ketQua = new ArrayList<>();
        JButton btnChon = GiaoDien.nutChinh("Chọn khách hàng");
        JButton btnTaoMoi = GiaoDien.nut("Tạo khách mới");
        JButton btnDong = GiaoDien.nut("Đóng");
        btnChon.setEnabled(false);

        Runnable thucHienTim =
                new Runnable() {
                    @Override
                    public void run() {
                        String tu = txtTim.getText() == null ? "" : txtTim.getText().trim();
                        ketQua.clear();
                        mdl.setRowCount(0);
                        if (tu.isEmpty()) {
                            lblTrangThai.setForeground(MUTED);
                            lblTrangThai.setText(
                                    "Nhập số điện thoại, họ tên hoặc mã khách hàng để tìm...");
                            btnChon.setEnabled(false);
                            return;
                        }
                        try {
                            List<KhachHang> ds = new KhachHang_BUS().timNhanh(tu, 25);
                            ketQua.addAll(ds);
                            for (int i = 0; i < ds.size(); i++) {
                                KhachHang k = ds.get(i);
                                mdl.addRow(
                                        new Object[] {
                                            k.getSoDienThoai(),
                                            k.getHoTen(),
                                            k.getMaKhachHang(),
                                            k.getDiemTichLuy()
                                        });
                            }
                            if (ds.isEmpty()) {
                                lblTrangThai.setForeground(ERROR);
                                lblTrangThai.setText(
                                        "Không tìm thấy khách hàng phù hợp. Bấm 'Tạo khách mới' để đăng ký nhanh.");
                                btnChon.setEnabled(false);
                            } else {
                                bangKH.setRowSelectionInterval(0, 0);
                                lblTrangThai.setForeground(PRIMARY_DARK);
                                lblTrangThai.setText(
                                        "Tìm thấy "
                                                + ds.size()
                                                + " khách hàng gần đúng (nhấn Enter hoặc bấm đúp để chọn).");
                                btnChon.setEnabled(true);
                            }
                        } catch (Exception ex) {
                            lblTrangThai.setForeground(ERROR);
                            lblTrangThai.setText("Lỗi tra cứu: " + ex.getMessage());
                            btnChon.setEnabled(false);
                        }
                    }
                };

        javax.swing.Timer henGioTim =
                new javax.swing.Timer(120, ev -> thucHienTim.run());
        henGioTim.setRepeats(false);

        Runnable xacNhanChon =
                new Runnable() {
                    @Override
                    public void run() {
                        int dong = bangKH.getSelectedRow();
                        if (dong < 0 && !ketQua.isEmpty()) {
                            dong = 0;
                        }
                        if (dong >= 0) {
                            int modelRow = bangKH.convertRowIndexToModel(dong);
                            if (modelRow >= 0 && modelRow < ketQua.size()) {
                                chonKhachHang(ketQua.get(modelRow));
                                dlg.dispose();
                            }
                        }
                    }
                };

        txtTim.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                henGioTim.restart();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                henGioTim.restart();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                henGioTim.restart();
                            }
                        });
        txtTim.addActionListener(
                ev -> {
                    if (henGioTim.isRunning()) {
                        henGioTim.stop();
                        thucHienTim.run();
                    }
                    if (!ketQua.isEmpty()) {
                        xacNhanChon.run();
                    } else if (!txtTim.getText().trim().isEmpty()) {
                        String goiY = txtTim.getText().trim();
                        dlg.dispose();
                        taoNhanhKhachHang(goiY);
                    }
                });
        bangKH.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && bangKH.getSelectedRow() >= 0) {
                            xacNhanChon.run();
                        }
                    }
                });
        btnChon.addActionListener(ev -> xacNhanChon.run());
        btnTaoMoi.addActionListener(
                ev -> {
                    String goiY = txtTim.getText() == null ? "" : txtTim.getText().trim();
                    dlg.dispose();
                    taoNhanhKhachHang(goiY);
                });
        btnDong.addActionListener(ev -> dlg.dispose());

        JPanel dau =
                cot(
                        6,
                        GiaoDien.form(1, "Số điện thoại / Họ tên / Mã khách hàng", txtTim),
                        lblTrangThai);
        root.add(dau, BorderLayout.NORTH);
        root.add(GiaoDien.cuon(bangKH), BorderLayout.CENTER);
        root.add(GiaoDien.dong(btnChon, btnTaoMoi, btnDong), BorderLayout.SOUTH);

        GiaoDien.trangTri(root);
        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(580, 400);
        dlg.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(() -> txtTim.requestFocusInWindow());
        dlg.setVisible(true);
    }

    private void taoNhanhKhachHang(String goiY) {
        JTextField txtHoTen = new JTextField(22);
        JTextField txtSDT = new JTextField(22);
        if (goiY != null && !goiY.isEmpty()) {
            if (goiY.matches("\\d+")) {
                txtSDT.setText(goiY);
            } else {
                txtHoTen.setText(goiY);
            }
        }
        JPanel form =
                GiaoDien.form(1, "Họ tên khách hàng *", txtHoTen, "Số điện thoại (10 số) *", txtSDT);
        GiaoDien.trangTri(form);

        while (true) {
            int ok =
                    JOptionPane.showConfirmDialog(
                            this,
                            form,
                            "Tạo nhanh khách hàng tại quầy",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) {
                return;
            }
            String hoTen = txtHoTen.getText().trim();
            String sdt = txtSDT.getText().trim();
            try {
                KhachHang_BUS bus = new KhachHang_BUS();
                KhachHang kh = new KhachHang();
                kh.setHoTen(hoTen);
                kh.setSoDienThoai(sdt);
                kh.setDiemTichLuy(0);
                bus.insertKhachHang(kh, tk);

                KhachHang khMoi = bus.timTheoSoDienThoai(sdt);
                chonKhachHang(khMoi != null ? khMoi : kh);
                hienThongBaoQuet(
                        "Đã tạo và gắn khách hàng: "
                                + (khMoi != null ? khMoi.getHoTen() : hoTen)
                                + " · "
                                + sdt,
                        false);
                return;
            } catch (Exception ex) {
                baoLoi(ex);
            }
        }
    }

    private void hienThongBaoQuet(String noiDung, boolean laLoi) {
        lblThongBaoQuet.setForeground(laLoi ? ERROR : SUCCESS);
        lblThongBaoQuet.setFont(GiaoDien.phong(laLoi ? Font.BOLD : Font.PLAIN, 13));
        lblThongBaoQuet.setText(noiDung);
    }

    private static String catNganChuoi(String s, int doDai) {
        if (s == null) return "";
        String chuan = s.trim();
        if (chuan.length() <= doDai) return chuan;
        return chuan.substring(0, doDai - 1) + "…";
    }

    private void baoLoi(Exception e) {
        if (e instanceof SQLException) e.printStackTrace();
        JOptionPane.showMessageDialog(
                this, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private String formatGia(double n) {
        return InHoaDon.tien(n);
    }

    private JLabel nhan(String s, int co, boolean dam, Color mau) {
        JLabel l = new JLabel(s);
        l.setFont(GiaoDien.phong(dam ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        return l;
    }

    private JPanel hang(Component a, Component b) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(a, BorderLayout.CENTER);
        p.add(b, BorderLayout.EAST);
        return p;
    }

    private JPanel cot(int gap, Component... cs) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < cs.length; i++) {
            Component c = cs[i];
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(c);
            if (i < cs.length - 1) p.add(Box.createVerticalStrut(gap));
        }
        return p;
    }
}
