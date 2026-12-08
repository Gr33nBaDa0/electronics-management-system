package gui;

import connectDB.ConnectDB;

import bus.BaoCao_BUS;
import bus.Dashboard_BUS;
import bus.TaiKhoan_BUS;

import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class DashboardQuanLy_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY;
    private static final Color PRIMARY_DARK = GiaoDien.PRIMARY_DARK;
    private static final Color MUTED = GiaoDien.MUTED;
    private static final Color ERROR = GiaoDien.ERROR;
    private static final Color CANH_BAO_TON = new Color(0xB45309);
    private static final Color NEN_KET = new Color(0xECFDF3);
    private static final Color VIEN_KET = new Color(0x15803D);

    private static final DateTimeFormatter DINH_DANG_NGAY_VN =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DINH_DANG_GIO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TaiKhoan tk;
    private final MainFrame main;

    // 1. Bộ chọn thời gian ở đầu Dashboard
    private final JComboBox<String> cboKy =
            new JComboBox<>(
                    new String[] {
                        "Hôm nay",
                        "7 ngày gần nhất",
                        "30 ngày gần nhất",
                        "Tháng này",
                        "Tùy chọn khoảng ngày"
                    });
    private final JTextField txtTuNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now()), 9);
    private final JTextField txtDenNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now()), 9);
    private final JButton btnApDung = GiaoDien.nutChinh("Áp dụng");
    private final JButton btnTai = GiaoDien.nut("Tải lại · F5");
    private final JLabel lblCapNhat = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JLabel lblLoi = GiaoDien.nhan("", 12, false, ERROR);

    // 2. Hàng 5 thẻ KPI (nổi bật thẻ Tiền mặt trong két)
    private final JLabel lblTienKet = new JLabel("—");
    private final JLabel lblMoTaKet =
            GiaoDien.nhan("Từ 0 quầy đang mở · Bấm xem từng quầy", 11, true, PRIMARY_DARK);
    private final JButton btnChiTietKet = GiaoDien.nut("Xem quầy");

    private final JLabel lblThuRong = new JLabel("—");
    private final JLabel lblMoTaThuRong =
            GiaoDien.nhan("Thu − Hoàn trong kỳ đã chọn", 11, false, MUTED);

    private final JLabel lblHoaDon = new JLabel("—");
    private final JLabel lblMoTaHoaDon =
            GiaoDien.nhan("Hóa đơn đã thanh toán trong kỳ", 11, false, MUTED);

    private final JLabel lblChoDuyet = new JLabel("—");
    private final JLabel lblMoTaChoDuyet =
            GiaoDien.nhan("Nhập hàng + Đổi trả đang chờ", 11, false, MUTED);

    private final JLabel lblTonLau = new JLabel("—");
    private final JLabel lblMoTaTonLau =
            GiaoDien.nhan("Tồn ≥ 30 ngày chậm luân chuyển", 11, false, MUTED);

    // 3. Thanh Quy trình vận hành 5 bước trực quan
    private final JButton btnBuoc1CaKet = GiaoDien.nut("1. Két đang mở (0)");
    private final JButton btnBuoc2NhapHang = GiaoDien.nut("2. Duyệt nhập (0)");
    private final JButton btnBuoc3DoiTra = GiaoDien.nut("3. Duyệt đổi trả (0)");
    private final JButton btnBuoc4XaTonKM = GiaoDien.nutVang("4. Xả tồn KM");
    private final JButton btnBuoc5BaoCao = GiaoDien.nutChinh("5. Báo cáo");

    // 4. Bảng Phân tích Tồn kho & Bán chạy + Phiếu cần duyệt + Biểu đồ & Mục tiêu
    private final JComboBox<String> cboCheDoSP =
            new JComboBox<>(
                    new String[] {
                        "Hàng tồn lâu cần đẩy",
                        "Top bán chạy",
                        "Tồn thấp sắp hết",
                        "Tất cả"
                    });
    private final JComboBox<String> cboLoaiHang = new JComboBox<>(new String[] {"Tất cả"});
    private final JComboBox<String> cboThuongHieu = new JComboBox<>(new String[] {"Tất cả"});
    private final JCheckBox chkDauNhom =
            new JCheckBox("Ưu tiên SP đầu mỗi ngành", true);
    private final JButton btnTaoKMXaTon = GiaoDien.nutVang("Tạo KM xả tồn");
    private final JButton btnSP = GiaoDien.nut("Xem SP");

    private final DefaultTableModel modelSP =
            GiaoDien.model(
                    "Mã SP",
                    "Sản phẩm",
                    "Loại hàng",
                    "Thương hiệu",
                    "Tồn",
                    "SL bán kỳ",
                    "Tuổi tồn (ngày)",
                    "DOI dự kiến",
                    "Đánh giá");
    private final JTable tableSP = taoBangPhanTichSP(modelSP);
    private final JLabel lblTon = GiaoDien.nhan(" ", 12, false, MUTED);

    private final DefaultTableModel model =
            GiaoDien.model("Loại", "Mã phiếu", "NV lập", "Ngày", "Giá trị dự kiến");
    private final JTable table = GiaoDien.bang(model);
    private final JLabel lblViec = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JButton btnXem = GiaoDien.nutChinh("Xử lý phiếu đã chọn");

    private final JLabel lblTieuDeBieuDo =
            GiaoDien.nhan("Thu sau hoàn · 7 ngày gần nhất", 15, true, PRIMARY);
    private final BieuDoThu bieuDo = new BieuDoThu();
    private final JLabel lblKeHoach =
            GiaoDien.nhan("Chưa đặt mục tiêu hôm nay", 13, true, PRIMARY);
    private final JProgressBar tienDo = new JProgressBar(0, 100);
    private final JButton btnMucTieu = GiaoDien.nut("Đặt mục tiêu");

    private List<Object[]> phieu = new ArrayList<>();
    private List<Object[]> danhSachKetCache = new ArrayList<>();
    private double[] ketHienTaiCache = new double[5];
    private LocalDate tuNgayDangXem = LocalDate.now();
    private LocalDate denNgayDangXem = LocalDate.now();
    private double thucTeHomNay = 0.0;
    private double mucTieu = 0.0;
    private boolean dangCapNhatBoLoc = false;

    public DashboardQuanLy_GUI(TaiKhoan tk, MainFrame main) {
        this.tk = tk;
        this.main = main;
        GiaoDien.boCuc(this);

        JPanel dau =
                GiaoDien.doc(
                        taoThanhThoiGian(),
                        taoHangChiSoKPI(),
                        taoThanhQuyTrinh());
        add(dau, BorderLayout.NORTH);

        JPanel khuTonVaBanChay = taoKhuPhanTichTonKho();
        JPanel khuChoDuyet =
                GiaoDien.the(
                        "Phiếu cần duyệt",
                        GiaoDien.cuon(table),
                        GiaoDien.doc(lblViec, GiaoDien.dong(btnXem)));
        JPanel khuXuHuong = taoKhuBieuDoVaMucTieu();

        khuTonVaBanChay.setMinimumSize(new Dimension(520, 280));
        khuChoDuyet.setMinimumSize(new Dimension(340, 180));
        khuXuHuong.setMinimumSize(new Dimension(340, 195));

        JSplitPane phai = GiaoDien.tach(JSplitPane.VERTICAL_SPLIT, khuChoDuyet, khuXuHuong, 0.52);
        add(
                GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, khuTonVaBanChay, phai, 0.60),
                BorderLayout.CENTER);

        dangKySuKien();
        GiaoDien.phimTat(this, "F5", btnTai);
        GiaoDien.trangTri(this);
        dinhDangLaiTheTienKet();
        taiDuLieu();
    }

    private JPanel luongQuyTrinh;

    private JPanel taoThanhThoiGian() {
        JPanel khung = new JPanel(new BorderLayout(8, 2));
        khung.setBackground(GiaoDien.SURFACE);
        khung.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(6, 10, 6, 10)));

        txtTuNgay.setToolTipText("Từ ngày theo định dạng dd/MM/yyyy");
        txtDenNgay.setToolTipText("Đến ngày theo định dạng dd/MM/yyyy");
        cboKy.setPreferredSize(new Dimension(168, GiaoDien.CAO_O_NHAP));

        JPanel dieuKhien =
                GiaoDien.dong(
                        GiaoDien.nhan("Kỳ phân tích:", 13, true, PRIMARY_DARK),
                        cboKy,
                        GiaoDien.nhan("Từ ngày:", 13, false, GiaoDien.TEXT),
                        txtTuNgay,
                        GiaoDien.nhan("Đến ngày:", 13, false, GiaoDien.TEXT),
                        txtDenNgay,
                        btnApDung,
                        btnTai);

        JPanel dongTrangThai = new JPanel(new BorderLayout(10, 0));
        dongTrangThai.setOpaque(false);
        dongTrangThai.setBorder(new EmptyBorder(0, 8, 0, 8));
        lblLoi.setVisible(false);
        dongTrangThai.add(lblCapNhat, BorderLayout.CENTER);
        dongTrangThai.add(lblLoi, BorderLayout.EAST);

        khung.add(dieuKhien, BorderLayout.CENTER);
        khung.add(dongTrangThai, BorderLayout.SOUTH);
        return khung;
    }

    private JPanel taoHangChiSoKPI() {
        JPanel chiSo = new JPanel(new GridLayout(1, 5, 10, 0));
        chiSo.setOpaque(false);

        chiSo.add(taoTheTienKetNoiBat());
        chiSo.add(taoTheKPI("Thu ròng kỳ đang xem", lblThuRong, lblMoTaThuRong));
        chiSo.add(taoTheKPI("Hóa đơn thanh toán", lblHoaDon, lblMoTaHoaDon));
        chiSo.add(taoTheKPI("Phiếu chờ hiện tại", lblChoDuyet, lblMoTaChoDuyet));
        JPanel theTon = taoTheKPI("SP tồn đọng lâu", lblTonLau, lblMoTaTonLau);
        MouseAdapter locTon = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                cboLoaiHang.setSelectedIndex(0);
                cboThuongHieu.setSelectedIndex(0);
                cboCheDoSP.setSelectedIndex(0);
                taiBangPhanTichSP();
                tableSP.requestFocusInWindow();
            }
        };
        theTon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        theTon.addMouseListener(locTon);
        for (java.awt.Component c : theTon.getComponents()) c.addMouseListener(locTon);
        chiSo.add(theTon);
        return chiSo;
    }

    private JPanel taoTheKPI(String tieuDe, JLabel lblGiaTri, JLabel lblPhuDe) {
        lblGiaTri.setFont(GiaoDien.phong(Font.BOLD, 21));
        lblGiaTri.setForeground(PRIMARY);
        JPanel the = new JPanel(new BorderLayout(0, 4));
        the.setBackground(GiaoDien.SURFACE);
        the.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(8, 12, 8, 12)));
        the.add(GiaoDien.nhan(tieuDe, 13, true, PRIMARY), BorderLayout.NORTH);
        the.add(lblGiaTri, BorderLayout.CENTER);
        the.add(lblPhuDe, BorderLayout.SOUTH);
        the.setPreferredSize(new Dimension(160, 98));
        the.setMinimumSize(new Dimension(130, 94));
        return the;
    }

    private JPanel taoTheTienKetNoiBat() {
        JPanel theKet = new JPanel(new BorderLayout(0, 4));
        theKet.setBackground(NEN_KET);
        theKet.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(VIEN_KET, 2),
                        new EmptyBorder(8, 10, 8, 10)));
        theKet.setPreferredSize(new Dimension(175, 98));
        theKet.setMinimumSize(new Dimension(145, 94));
        theKet.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        theKet.setToolTipText(
                "Bấm để xem chi tiết Quỹ đầu ca + Thu tiền mặt − Hoàn tiền mặt của từng quầy đang mở");

        JPanel dauKet = new JPanel(new BorderLayout(4, 0));
        dauKet.setOpaque(false);
        JLabel lblTieuDe = GiaoDien.nhan("TIỀN MẶT TRONG KÉT", 12, true, VIEN_KET);
        lblTieuDe.setMinimumSize(new Dimension(40, 20));
        lblTieuDe.setToolTipText("TIỀN MẶT TRONG KÉT");
        btnChiTietKet.setFont(GiaoDien.phong(Font.BOLD, 11));
        btnChiTietKet.setPreferredSize(new Dimension(98, 26));
        dauKet.add(lblTieuDe, BorderLayout.CENTER);
        dauKet.add(btnChiTietKet, BorderLayout.EAST);

        lblTienKet.setFont(GiaoDien.phong(Font.BOLD, 21));
        lblTienKet.setForeground(PRIMARY_DARK);

        theKet.add(dauKet, BorderLayout.NORTH);
        theKet.add(lblTienKet, BorderLayout.CENTER);
        theKet.add(lblMoTaKet, BorderLayout.SOUTH);

        MouseAdapter moChiTiet =
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        hienChiTietKetDangMo();
                    }
                };
        theKet.addMouseListener(moChiTiet);
        lblTieuDe.addMouseListener(moChiTiet);
        lblTienKet.addMouseListener(moChiTiet);
        lblMoTaKet.addMouseListener(moChiTiet);
        return theKet;
    }

    private void dinhDangLaiTheTienKet() {
        lblTienKet.setFont(GiaoDien.phong(Font.BOLD, 21));
        lblTienKet.setForeground(PRIMARY_DARK);
        lblMoTaKet.setFont(GiaoDien.phong(Font.BOLD, 11));
        lblMoTaKet.setForeground(VIEN_KET);
        btnChiTietKet.setFont(GiaoDien.phong(Font.BOLD, 11));
        btnChiTietKet.setPreferredSize(new Dimension(98, 26));
    }

    private JPanel taoThanhQuyTrinh() {
        JPanel khung = new JPanel(new BorderLayout(0, 0));
        khung.setBackground(GiaoDien.SURFACE);
        khung.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(4, 8, 4, 8)));

        JLabel nhanQuyTrinh = GiaoDien.nhan("QUY TRÌNH VẬN HÀNH:", 12, true, PRIMARY_DARK);
        nhanQuyTrinh.setBorder(new EmptyBorder(0, 2, 0, 4));

        JButton[] cacBuoc = {
            btnBuoc1CaKet, btnBuoc2NhapHang, btnBuoc3DoiTra, btnBuoc4XaTonKM, btnBuoc5BaoCao
        };
        List<Component> thanhPhan = new ArrayList<>();
        thanhPhan.add(nhanQuyTrinh);
        for (int i = 0; i < cacBuoc.length; i++) {
            JButton b = cacBuoc[i];
            b.setFont(GiaoDien.phong(Font.BOLD, 12));
            capNhatKichThuocNutQuyTrinh(b);
            thanhPhan.add(b);
            if (i < cacBuoc.length - 1) {
                JLabel muiTen = GiaoDien.nhan("→", 15, true, PRIMARY);
                muiTen.setBorder(new EmptyBorder(0, 1, 0, 1));
                thanhPhan.add(muiTen);
            }
        }
        luongQuyTrinh = GiaoDien.dong(thanhPhan.toArray(new Component[0]));
        khung.add(luongQuyTrinh, BorderLayout.CENTER);
        return khung;
    }

    private void capNhatKichThuocNutQuyTrinh(JButton b) {
        b.setPreferredSize(null);
        Dimension auto = b.getPreferredSize();
        b.setPreferredSize(new Dimension(auto.width, 34));
    }

    private JPanel taoKhuPhanTichTonKho() {
        cboCheDoSP.setPreferredSize(new Dimension(176, 34));
        cboLoaiHang.setPreferredSize(new Dimension(126, 34));
        cboThuongHieu.setPreferredSize(new Dimension(132, 34));
        chkDauNhom.setToolTipText(
                "Đưa mặt hàng đứng số 1 của mỗi Loại hàng và Thương hiệu lên nhóm đầu danh sách");
        btnTaoKMXaTon.setToolTipText("Mở màn hình Khuyến mãi để lập chương trình xả hàng tồn kho");

        JPanel dongLoc1 =
                GiaoDien.dong(
                        GiaoDien.nhan("Chế độ:", 13, true, GiaoDien.TEXT),
                        cboCheDoSP,
                        GiaoDien.nhan("Loại hàng:", 13, false, GiaoDien.TEXT),
                        cboLoaiHang,
                        GiaoDien.nhan("Thương hiệu:", 13, false, GiaoDien.TEXT),
                        cboThuongHieu);
        JPanel dongLoc2 = GiaoDien.dong(chkDauNhom, btnSP, btnTaoKMXaTon);

        JPanel boLoc = GiaoDien.doc(dongLoc1, dongLoc2);

        JPanel noiDung = new JPanel(new BorderLayout(0, 8));
        noiDung.setOpaque(false);
        noiDung.add(boLoc, BorderLayout.NORTH);
        noiDung.add(GiaoDien.cuon(tableSP), BorderLayout.CENTER);

        return GiaoDien.the("Phân tích Tồn kho & Bán chạy (Tuổi tồn & DOI)", noiDung, lblTon);
    }

    private JPanel taoKhuBieuDoVaMucTieu() {
        tienDo.setStringPainted(true);
        tienDo.setForeground(PRIMARY);
        tienDo.setBackground(GiaoDien.PRIMARY_SOFT);
        tienDo.setPreferredSize(new Dimension(160, 18));

        JPanel chanMucTieu = new JPanel(new BorderLayout(10, 4));
        chanMucTieu.setOpaque(false);
        chanMucTieu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, GiaoDien.BORDER),
                        new EmptyBorder(8, 0, 0, 0)));
        JPanel tienDoBox = new JPanel(new GridLayout(2, 1, 0, 3));
        tienDoBox.setOpaque(false);
        tienDoBox.add(lblKeHoach);
        tienDoBox.add(tienDo);
        chanMucTieu.add(tienDoBox, BorderLayout.CENTER);
        chanMucTieu.add(btnMucTieu, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(GiaoDien.SURFACE);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(12, 12, 12, 12)));
        p.add(lblTieuDeBieuDo, BorderLayout.NORTH);
        p.add(bieuDo, BorderLayout.CENTER);
        p.add(chanMucTieu, BorderLayout.SOUTH);
        return p;
    }

    private JTable taoBangPhanTichSP(DefaultTableModel m) {
        JTable tb =
                new JTable(m) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                        Component c = super.prepareRenderer(r, row, col);
                        boolean chon = isRowSelected(row);
                        c.setBackground(chon ? GiaoDien.SELECT : row % 2 == 0 ? GiaoDien.SURFACE : GiaoDien.ROW_ALT);
                        c.setForeground(GiaoDien.TEXT);
                        c.setFont(GiaoDien.phong(Font.PLAIN, 13));
                        if (c instanceof JLabel) {
                            JLabel l = (JLabel) c;
                            Object v = getValueAt(row, col);
                            boolean so = col >= 4 && col <= 7;
                            l.setHorizontalAlignment(
                                    so ? SwingConstants.RIGHT : SwingConstants.LEFT);
                            l.setBorder(new EmptyBorder(0, 8, 0, 8));
                            if (col == 8 && v != null) {
                                String dg = v.toString();
                                if ("Tồn đọng chậm luân chuyển".equals(dg)) {
                                    l.setForeground(CANH_BAO_TON);
                                    l.setFont(GiaoDien.phong(Font.BOLD, 13));
                                } else if ("Hết hàng".equals(dg) || "Sắp hết hàng".equals(dg)) {
                                    l.setForeground(GiaoDien.ERROR);
                                    l.setFont(GiaoDien.phong(Font.BOLD, 13));
                                } else if ("Bán chạy".equals(dg)) {
                                    l.setForeground(GiaoDien.SUCCESS);
                                    l.setFont(GiaoDien.phong(Font.BOLD, 13));
                                }
                            } else if (col == 7 && v != null && "Chưa bán trong kỳ".equals(v.toString())) {
                                l.setToolTipText(
                                        "Chưa phát sinh bán trong kỳ (SL bán = 0) → quy ước DOI = 9,999.0 ngày");
                            } else {
                                l.setToolTipText(v == null ? null : v.toString());
                            }
                        }
                        return c;
                    }
                };
        tb.setRowHeight(36);
        tb.setShowGrid(false);
        tb.setIntercellSpacing(new Dimension(0, 0));
        tb.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tb.setFillsViewportHeight(true);
        tb.setBackground(GiaoDien.SURFACE);
        tb.setSelectionBackground(GiaoDien.SELECT);
        tb.setSelectionForeground(GiaoDien.TEXT);
        tb.getTableHeader().setReorderingAllowed(false);
        tb.getTableHeader().setPreferredSize(new Dimension(100, 38));
        tb.getTableHeader()
                .setDefaultRenderer(
                        new javax.swing.table.DefaultTableCellRenderer() {
                            private static final long serialVersionUID = 1L;

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable tbl, Object v, boolean s, boolean f, int r, int c) {
                                JLabel l = new JLabel(v == null ? "" : v.toString());
                                l.setOpaque(true);
                                l.setBackground(GiaoDien.PRIMARY_SOFT);
                                l.setForeground(PRIMARY);
                                l.setFont(GiaoDien.phong(Font.BOLD, 12));
                                l.setBorder(
                                        BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(
                                                        0, 0, 1, 0, GiaoDien.BORDER),
                                                new EmptyBorder(0, 8, 0, 8)));
                                return l;
                            }
                        });
        m.addTableModelListener(e -> GiaoDien.chinhCot(tb));
        return tb;
    }

    private void dangKySuKien() {
        JButton[] cacNut = {
            btnApDung,
            btnTai,
            btnChiTietKet,
            btnBuoc1CaKet,
            btnBuoc2NhapHang,
            btnBuoc3DoiTra,
            btnBuoc4XaTonKM,
            btnBuoc5BaoCao,
            btnTaoKMXaTon,
            btnSP,
            btnXem,
            btnMucTieu
        };
        for (JButton b : cacNut) {
            b.addActionListener(this);
        }

        cboKy.addActionListener(
                e -> {
                    if (dangCapNhatBoLoc) return;
                    apDungKyChonNhanh();
                });
        txtTuNgay.addActionListener(e -> apDungKhoangNgayTuO());
        txtDenNgay.addActionListener(e -> apDungKhoangNgayTuO());

        ActionListener locSPListener =
                e -> {
                    if (dangCapNhatBoLoc) return;
                    taiBangPhanTichSP();
                };
        cboCheDoSP.addActionListener(locSPListener);
        cboLoaiHang.addActionListener(locSPListener);
        cboThuongHieu.addActionListener(locSPListener);
        chkDauNhom.addActionListener(locSPListener);

        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                            btnXem.doClick();
                        }
                    }
                });
        tableSP.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && tableSP.getSelectedRow() >= 0) {
                            btnSP.doClick();
                        }
                    }
                });
    }

    private void apDungKyChonNhanh() {
        LocalDate homNay = LocalDate.now();
        int idx = cboKy.getSelectedIndex();
        dangCapNhatBoLoc = true;
        try {
            if (idx == 0) {
                tuNgayDangXem = homNay;
                denNgayDangXem = homNay;
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            } else if (idx == 1) {
                tuNgayDangXem = homNay.minusDays(6);
                denNgayDangXem = homNay;
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            } else if (idx == 2 || idx == 3) {
                tuNgayDangXem = idx == 3 ? homNay.withDayOfMonth(1) : homNay.minusDays(29);
                denNgayDangXem = homNay;
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            } else {
                txtTuNgay.requestFocusInWindow();
                txtTuNgay.selectAll();
                return;
            }
        } finally {
            dangCapNhatBoLoc = false;
        }
        taiDuLieu();
    }

    private void apDungKhoangNgayTuO() {
        try {
            LocalDate tu = GiaoDien.docNgayVN(txtTuNgay.getText(), "Từ ngày");
            LocalDate den = GiaoDien.docNgayVN(txtDenNgay.getText(), "Đến ngày");
            if (den.isBefore(tu)) {
                throw new IllegalArgumentException("Ngày kết thúc không được nhỏ hơn Từ ngày.");
            }
            tuNgayDangXem = tu;
            denNgayDangXem = den;
            txtTuNgay.setText(GiaoDien.ngayVN(tu));
            txtDenNgay.setText(GiaoDien.ngayVN(den));
            dongBoComboKyTheoNgay(tu, den);
            taiDuLieu();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Khoảng ngày chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void dongBoComboKyTheoNgay(LocalDate tu, LocalDate den) {
        LocalDate homNay = LocalDate.now();
        dangCapNhatBoLoc = true;
        try {
            if (tu.equals(homNay) && den.equals(homNay)) {
                cboKy.setSelectedIndex(0);
            } else if (tu.equals(homNay.minusDays(6)) && den.equals(homNay)) {
                cboKy.setSelectedIndex(1);
            } else if (tu.equals(homNay.minusDays(29)) && den.equals(homNay)) {
                cboKy.setSelectedIndex(2);
            } else {
                cboKy.setSelectedIndex(tu.equals(homNay.withDayOfMonth(1)) && den.equals(homNay) ? 3 : 4);
            }
        } finally {
            dangCapNhatBoLoc = false;
        }
    }

    public void taiDuLieu() {
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            if (cboKy.getSelectedIndex() == 0) {
                tuNgayDangXem = LocalDate.now();
                denNgayDangXem = LocalDate.now();
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            } else if (cboKy.getSelectedIndex() == 1) {
                tuNgayDangXem = LocalDate.now().minusDays(6);
                denNgayDangXem = LocalDate.now();
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            } else if (cboKy.getSelectedIndex() == 2) {
                tuNgayDangXem = LocalDate.now().minusDays(29);
                denNgayDangXem = LocalDate.now();
                txtTuNgay.setText(GiaoDien.ngayVN(tuNgayDangXem));
                txtDenNgay.setText(GiaoDien.ngayVN(denNgayDangXem));
            }

            Dashboard_BUS bus = new Dashboard_BUS();
            napDanhMucLocSanPham(bus);

            // 1. Tiền mặt trong két (thời gian thực từ các ca đang mở)
            double[] ket = bus.tinhTienKetHienTai(null);
            ketHienTaiCache = ket;
            danhSachKetCache = bus.danhSachKetDangMo();
            int soQuayMo = (int) Math.round(ket[4]);
            lblTienKet.setText(InHoaDon.tien(ket[3]) + " đ");
            lblMoTaKet.setText("Từ " + soQuayMo + " quầy đang mở · Bấm xem từng quầy");

            // 2. Tổng hợp theo kỳ đã chọn
            Object[] ky = bus.tongHopTheoKy(tk, tuNgayDangXem, denNgayDangXem, false);
            double tongThuKy = ((Number) ky[0]).doubleValue();
            double tongHoanKy = ((Number) ky[1]).doubleValue();
            double thuRongKy = InHoaDon.tron(tongThuKy - tongHoanKy);
            int soHDDaTT = ((Number) ky[2]).intValue();
            int donChuaTT = ((Number) ky[3]).intValue();
            int nhapCho = ((Number) ky[4]).intValue();
            int traCho = ((Number) ky[5]).intValue();
            int traDaDuyetChoHoan = ((Number) ky[6]).intValue();
            int spTonThap = ((Number) ky[7]).intValue();
            int spTonLau = ((Number) ky[8]).intValue();

            lblThuRong.setText(InHoaDon.tien(thuRongKy) + " đ");
            lblThuRong.setForeground(thuRongKy < 0 ? ERROR : PRIMARY);
            lblMoTaThuRong.setText(
                    "Thu " + InHoaDon.tien(tongThuKy) + " − Hoàn " + InHoaDon.tien(tongHoanKy));

            lblHoaDon.setText(String.valueOf(soHDDaTT));
            lblMoTaHoaDon.setText(
                    "Trong kỳ đã chọn · " + donChuaTT + " đơn nháp chưa TT");

            lblChoDuyet.setText(String.valueOf(nhapCho + traCho));
            lblChoDuyet.setForeground((nhapCho + traCho) > 0 ? CANH_BAO_TON : PRIMARY);
            lblMoTaChoDuyet.setText(
                    nhapCho + " phiếu nhập · " + traCho + " phiếu đổi trả");

            lblTonLau.setText(String.valueOf(spTonLau));
            lblTonLau.setForeground(spTonLau > 0 ? ERROR : PRIMARY);
            lblMoTaTonLau.setText(
                    "Toàn cửa hàng · Bấm để lọc");

            // 3. Cập nhật nhãn số lượng trên thanh Quy trình vận hành 5 bước
            btnBuoc1CaKet.setText("1. Két đang mở (" + soQuayMo + ")");
            btnBuoc2NhapHang.setText("2. Duyệt nhập (" + nhapCho + ")");
            btnBuoc3DoiTra.setText("3. Duyệt đổi trả (" + traCho + ")");
            btnBuoc4XaTonKM.setText(
                    spTonLau > 0 ? "4. Xả tồn KM (" + spTonLau + ")" : "4. Xả tồn KM");
            btnBuoc5BaoCao.setText("5. Báo cáo");
            for (JButton b :
                    new JButton[] {
                        btnBuoc1CaKet,
                        btnBuoc2NhapHang,
                        btnBuoc3DoiTra,
                        btnBuoc4XaTonKM,
                        btnBuoc5BaoCao
                    }) {
                capNhatKichThuocNutQuyTrinh(b);
            }
            if (luongQuyTrinh != null) {
                luongQuyTrinh.revalidate();
            }

            // 4. Bảng Phiếu cần duyệt
            List<Object[]> dsPhieu = bus.phieuChoDuyet(tk);
            phieu = dsPhieu;
            model.setRowCount(0);
            for (Object[] r : dsPhieu) {
                model.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[2],
                            GiaoDien.ngayGioVN((LocalDateTime) r[3]),
                            InHoaDon.tien(((Number) r[4]).doubleValue()) + " đ"
                        });
            }
            table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            GiaoDien.chinhCot(table);
            lblViec.setText(
                    dsPhieu.isEmpty()
                            ? "Không có phiếu đang chờ duyệt."
                            : dsPhieu.size()
                                    + " phiếu đang chờ · "
                                    + traDaDuyetChoHoan
                                    + " phiếu trả đã duyệt chờ hoàn tiền.");

            // 5. Bảng Phân tích Tồn kho & Bán chạy
            napBangPhanTichSP(bus);

            // 6. Biểu đồ xu hướng & Mục tiêu ngày hôm nay
            capNhatBieuDo();
            if (tuNgayDangXem.equals(LocalDate.now()) && denNgayDangXem.equals(LocalDate.now())) {
                thucTeHomNay = thuRongKy;
            } else {
                Object[] homNay = bus.tongHopNgay(tk, LocalDate.now(), false);
                thucTeHomNay =
                        InHoaDon.tron(
                                ((Number) homNay[0]).doubleValue()
                                        - ((Number) homNay[1]).doubleValue());
            }
            mucTieu = docMucTieu();
            hienKeHoach();

            long soNgayKy = Dashboard_BUS.tinhSoNgayTrongKy(tuNgayDangXem, denNgayDangXem);
            String moTaKy =
                    tuNgayDangXem.equals(denNgayDangXem)
                            ? ("Ngày " + tuNgayDangXem.format(DINH_DANG_NGAY_VN) + " (1 ngày)")
                            : (tuNgayDangXem.format(DINH_DANG_NGAY_VN)
                                    + " – "
                                    + denNgayDangXem.format(DINH_DANG_NGAY_VN)
                                    + " ("
                                    + soNgayKy
                                    + " ngày)");
            lblCapNhat.setText(
                    "Kỳ đang xem: "
                            + moTaKy
                            + " · Cập nhật "
                            + LocalTime.now().format(DINH_DANG_GIO));
            lblLoi.setText("");
            lblLoi.setVisible(false);
            lblLoi.setToolTipText(null);
        } catch (Exception e) {
            e.printStackTrace();
            lblLoi.setText("Chưa tải được dữ liệu. Nhấn Tải lại để thử tiếp.");
            lblLoi.setVisible(true);
            lblLoi.setToolTipText(e.getMessage());
        }
    }

    private void napDanhMucLocSanPham(Dashboard_BUS bus) throws SQLException {
        String loaiDangChon =
                cboLoaiHang.getSelectedItem() == null
                        ? "Tất cả"
                        : cboLoaiHang.getSelectedItem().toString();
        String hangDangChon =
                cboThuongHieu.getSelectedItem() == null
                        ? "Tất cả"
                        : cboThuongHieu.getSelectedItem().toString();

        List<String> dsLoai = bus.danhSachLoaiHang();
        List<String> dsHang = bus.danhSachThuongHieu();

        dangCapNhatBoLoc = true;
        try {
            cboLoaiHang.removeAllItems();
            cboLoaiHang.addItem("Tất cả");
            for (String s : dsLoai) {
                cboLoaiHang.addItem(s);
            }
            chonMucCombo(cboLoaiHang, loaiDangChon);

            cboThuongHieu.removeAllItems();
            cboThuongHieu.addItem("Tất cả");
            for (String s : dsHang) {
                cboThuongHieu.addItem(s);
            }
            chonMucCombo(cboThuongHieu, hangDangChon);
        } finally {
            dangCapNhatBoLoc = false;
        }
    }

    private void chonMucCombo(JComboBox<String> combo, String giaTri) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equalsIgnoreCase(giaTri)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(0);
    }

    private String maCheDoDangChon() {
        int idx = cboCheDoSP.getSelectedIndex();
        if (idx == 0) return "TON_LAU";
        if (idx == 1) return "BAN_CHAY";
        if (idx == 2) return "SAP_HET";
        return "TAT_CA";
    }

    private void taiBangPhanTichSP() {
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            napBangPhanTichSP(new Dashboard_BUS());
            lblLoi.setText("");
            lblLoi.setVisible(false);
        } catch (Exception e) {
            e.printStackTrace();
            lblLoi.setText("Không lọc được bảng tồn kho: " + e.getMessage());
            lblLoi.setVisible(true);
        }
    }

    private void napBangPhanTichSP(Dashboard_BUS bus) throws SQLException {
        String loai =
                cboLoaiHang.getSelectedItem() == null
                        ? "Tất cả"
                        : cboLoaiHang.getSelectedItem().toString();
        String hang =
                cboThuongHieu.getSelectedItem() == null
                        ? "Tất cả"
                        : cboThuongHieu.getSelectedItem().toString();
        String cheDo = maCheDoDangChon();
        boolean duaDauNhom = chkDauNhom.isSelected();

        List<Object[]> dsSP =
                bus.phanTichTonVaBanChay(
                        tuNgayDangXem, denNgayDangXem, loai, hang, cheDo, duaDauNhom);

        modelSP.setRowCount(0);
        int demTonDong = 0;
        for (Object[] r : dsSP) {
            double doi = ((Number) r[7]).doubleValue();
            String doiText =
                    ((Number) r[4]).intValue() > 0 && ((Number) r[5]).intValue() == 0
                            ? "Chưa bán trong kỳ"
                            : String.format(Locale.US, "%.1f", doi);
            if ("Tồn đọng chậm luân chuyển".equals(r[8])) {
                demTonDong++;
            }
            modelSP.addRow(
                    new Object[] {
                        r[0], r[1], r[2], r[3], r[4], r[5], r[6], doiText, r[8]
                    });
        }
        tableSP.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        GiaoDien.chinhCot(tableSP);
        if (tableSP.getColumnCount() >= 2) {
            tableSP.getColumnModel().getColumn(1).setPreferredWidth(215);
            tableSP.getColumnModel().getColumn(1).setMaxWidth(260);
        }

        long soNgayKy = Dashboard_BUS.tinhSoNgayTrongKy(tuNgayDangXem, denNgayDangXem);
        lblTon.setText(
                "Hiển thị "
                        + dsSP.size()
                        + " SP ("
                        + demTonDong
                        + " SP tồn đọng chậm luân chuyển) · Kỳ "
                        + soNgayKy
                        + " ngày · Công thức DOI = Tồn ÷ (SL bán kỳ / Số ngày kỳ), SL bán = 0 → Chưa bán trong kỳ.");
    }

    private void capNhatBieuDo() throws SQLException {
        LocalDate tuBieuDo;
        LocalDate denBieuDo = denNgayDangXem;
        long soNgay = ChronoUnit.DAYS.between(tuNgayDangXem, denNgayDangXem) + 1L;
        if (soNgay <= 1L) {
            tuBieuDo = denBieuDo.minusDays(6);
            lblTieuDeBieuDo.setText("Thu sau hoàn · 7 ngày đến " + denBieuDo.format(DINH_DANG_NGAY_VN));
        } else if (soNgay <= 14L) {
            tuBieuDo = tuNgayDangXem;
            lblTieuDeBieuDo.setText(
                    "Thu sau hoàn · "
                            + tuBieuDo.format(DateTimeFormatter.ofPattern("dd/MM"))
                            + " – "
                            + denBieuDo.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        } else {
            tuBieuDo = denBieuDo.minusDays(13);
            lblTieuDeBieuDo.setText(
                    "Thu sau hoàn · 14 ngày cuối kỳ đến " + denBieuDo.format(DINH_DANG_NGAY_VN));
        }

        List<Object[]> ngay = new ArrayList<>();
        LocalDate d = tuBieuDo;
        while (!d.isAfter(denBieuDo)) {
            ngay.add(new Object[] {d, 0.0});
            d = d.plusDays(1);
        }
        for (Object[] r : new BaoCao_BUS().doanhThu(tuBieuDo, denBieuDo, tk)) {
            LocalDate n = ((java.sql.Date) r[0]).toLocalDate();
            for (Object[] dong : ngay) {
                if (n.equals(dong[0])) {
                    dong[1] =
                            InHoaDon.tron(
                                    ((Number) dong[1]).doubleValue()
                                            + ((Number) r[5]).doubleValue());
                    break;
                }
            }
        }
        bieuDo.duLieu = ngay;
        bieuDo.repaint();
    }

    private void hienChiTietKetDangMo() {
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            Dashboard_BUS bus = new Dashboard_BUS();
            ketHienTaiCache = bus.tinhTienKetHienTai(null);
            danhSachKetCache = bus.danhSachKetDangMo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được chi tiết két đang mở:\n" + ex.getMessage(),
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Window win = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        win,
                        "Chi tiết Tiền mặt trong két theo từng quầy đang mở",
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel tomTat = new JPanel(new GridLayout(1, 4, 10, 0));
        tomTat.setOpaque(false);
        tomTat.add(
                GiaoDien.soLieu(
                        "Tổng quỹ đầu ca",
                        new JLabel(InHoaDon.tien(ketHienTaiCache[0]) + " đ"),
                        "Tiền lẻ nạp đầu ca đang mở"));
        tomTat.add(
                GiaoDien.soLieu(
                        "Thu tiền mặt",
                        new JLabel(InHoaDon.tien(ketHienTaiCache[1]) + " đ"),
                        "Chỉ tính HĐ Tiền mặt đã TT"));
        tomTat.add(
                GiaoDien.soLieu(
                        "Hoàn tiền mặt",
                        new JLabel(InHoaDon.tien(ketHienTaiCache[2]) + " đ"),
                        "Phiếu trả hoàn từ HĐ Tiền mặt"));
        tomTat.add(
                GiaoDien.soLieu(
                        "Thực có trong két",
                        new JLabel(InHoaDon.tien(ketHienTaiCache[3]) + " đ"),
                        "Quỹ đầu + Thu TM − Hoàn TM"));
        root.add(tomTat, BorderLayout.NORTH);

        DefaultTableModel mKet =
                GiaoDien.model(
                        "Mã phân công",
                        "Quầy",
                        "Ca",
                        "Mã NV",
                        "Thu ngân",
                        "Quỹ đầu ca",
                        "Thu tiền mặt",
                        "Hoàn tiền mặt",
                        "Tiền mặt trong két");
        for (Object[] r : danhSachKetCache) {
            mKet.addRow(
                    new Object[] {
                        r[0],
                        r[3],
                        r[4],
                        r[1],
                        r[2],
                        InHoaDon.tien(((Number) r[5]).doubleValue()) + " đ",
                        InHoaDon.tien(((Number) r[6]).doubleValue()) + " đ",
                        InHoaDon.tien(((Number) r[7]).doubleValue()) + " đ",
                        InHoaDon.tien(((Number) r[8]).doubleValue()) + " đ"
                    });
        }
        JTable bangKet = GiaoDien.bang(mKet);
        GiaoDien.chinhCot(bangKet);

        String chuThich =
                danhSachKetCache.isEmpty()
                        ? "Hiện không có quầy thu ngân nào đang mở ca giữ két."
                        : "Lưu ý nghiệp vụ: Tiền Chuyển khoản QR vào thẳng tài khoản ngân hàng của cửa"
                                + " hàng, tuyệt đối không cộng vào tiền mặt trong két thu ngân.";
        root.add(
                GiaoDien.the(
                        "Danh sách quầy / ca đang mở (" + danhSachKetCache.size() + " quầy)",
                        GiaoDien.cuon(bangKet),
                        GiaoDien.ghiChu(chuThich)),
                BorderLayout.CENTER);

        JButton btnMoPhanCong = GiaoDien.nutChinh("Mở màn Phân công ca");
        JButton btnDong = GiaoDien.nut("Đóng");
        btnMoPhanCong.addActionListener(
                ev -> {
                    int row = bangKet.getSelectedRow();
                    String maPC =
                            row >= 0
                                    ? danhSachKetCache
                                            .get(bangKet.convertRowIndexToModel(row))[0]
                                            .toString()
                                    : "";
                    dlg.dispose();
                    try {
                        if (!maPC.isEmpty()) {
                            main.moCongViec("Ca làm việc", maPC);
                        } else {
                            main.moMan("Phân công ca");
                        }
                    } catch (Exception ex) {
                        main.moMan("Phân công ca");
                    }
                });
        btnDong.addActionListener(ev -> dlg.dispose());

        JPanel chan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        chan.setOpaque(false);
        chan.add(btnMoPhanCong);
        chan.add(btnDong);
        root.add(chan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(new Dimension(920, 480));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void hienKeHoach() {
        if (mucTieu <= 0) {
            lblKeHoach.setText("Chưa đặt mục tiêu thu sau hoàn hôm nay");
            tienDo.setValue(0);
            tienDo.setString("Chưa đặt mục tiêu");
            return;
        }
        double pt = Math.round(thucTeHomNay * 1000.0 / mucTieu) / 10.0;
        lblKeHoach.setText(
                "Hôm nay: "
                        + InHoaDon.tien(thucTeHomNay)
                        + " / "
                        + InHoaDon.tien(mucTieu)
                        + " đ · "
                        + (InHoaDon.soSanhTien(thucTeHomNay, mucTieu) >= 0
                                ? "Đã đạt mục tiêu"
                                : "Còn "
                                        + InHoaDon.tien(InHoaDon.tron(mucTieu - thucTeHomNay))
                                        + " đ"));
        tienDo.setValue((int) Math.max(0.0, Math.min(100.0, pt)));
        tienDo.setString(String.format(Locale.US, "%.1f", pt) + "% mục tiêu");
    }

    private Properties docThietLap() throws IOException {
        return until.ThietLap.doc();
    }

    private double docMucTieu() throws IOException {
        String s = docThietLap().getProperty("dashboard.target." + LocalDate.now(), "");
        try {
            return s.isBlank() ? 0.0 : Math.max(0.0, InHoaDon.soTien(s));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void nhapMucTieu() throws Exception {
        new TaiKhoan_BUS().kiemTraQuyen(tk, true);
        String s =
                JOptionPane.showInputDialog(
                        this,
                        "Mục tiêu thu sau hoàn hôm nay (VND):",
                        mucTieu > 0 ? InHoaDon.tien(mucTieu).replace(",", "") : "");
        if (s == null) return;
        double tien = InHoaDon.soTien(s);
        if (tien <= 0 || !Double.isFinite(tien) || tien >= 1.0E18) {
            throw new IllegalArgumentException("Nhập mục tiêu dương, tối đa 18 chữ số.");
        }
        Properties p = docThietLap();
        p.setProperty(
                "dashboard.target." + LocalDate.now(), InHoaDon.tien(tien).replace(",", ""));
        try (Writer w = Files.newBufferedWriter(until.ThietLap.duongDan())) {
            p.store(w, "GreenSmart settings");
        }
        mucTieu = tien;
        hienKeHoach();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o == btnTai) {
                taiDuLieu();
            } else if (o == btnApDung) {
                apDungKhoangNgayTuO();
            } else if (o == btnChiTietKet) {
                hienChiTietKetDangMo();
            } else if (o == btnBuoc1CaKet) {
                main.moMan("Phân công ca");
            } else if (o == btnBuoc2NhapHang) {
                main.moMan("Phiếu nhập hàng");
            } else if (o == btnBuoc3DoiTra) {
                main.moMan("Đổi trả");
            } else if (o == btnBuoc4XaTonKM || o == btnTaoKMXaTon) {
                main.moMan("Khuyến mãi");
            } else if (o == btnBuoc5BaoCao) {
                main.moMan("Báo cáo");
            } else if (o == btnMucTieu) {
                nhapMucTieu();
            } else if (o == btnXem) {
                int i = table.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn phiếu cần xử lý.");
                Object[] r = phieu.get(table.convertRowIndexToModel(i));
                main.moCongViec(r[0].toString(), r[1].toString());
            } else if (o == btnSP) {
                int i = tableSP.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn sản phẩm cần xem.");
                main.moCongViec(
                        "Sản phẩm",
                        modelSP.getValueAt(tableSP.convertRowIndexToModel(i), 0).toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static final class BieuDoThu extends JPanel {
        private static final long serialVersionUID = 1L;
        List<Object[]> duLieu = new ArrayList<>();

        BieuDoThu() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 150));
            setToolTipText("Thu sau hoàn theo ngày ca; nhãn biểu đồ tính bằng triệu đồng.");
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (duLieu.isEmpty()) {
                g.setColor(MUTED);
                g.drawString("Chưa có dữ liệu", 12, 30);
                g.dispose();
                return;
            }
            double max = 0;
            double min = 0;
            for (Object[] dong : duLieu) {
                double v = ((Number) dong[1]).doubleValue();
                max = Math.max(max, v);
                min = Math.min(min, v);
            }
            if (max == min) {
                g.setColor(MUTED);
                g.setFont(GiaoDien.phong(Font.PLAIN, 12));
                g.drawString(
                        "Thu sau hoàn bằng 0 trong khoảng ngày biểu đồ.",
                        10,
                        Math.max(24, getHeight() / 2));
                g.dispose();
                return;
            }
            int h = Math.max(10, getHeight() - 56);
            int w = Math.max(100, getWidth() - 20);
            int top = 24;
            int base = top + (int) (h * max / (max - min));
            g.setColor(GiaoDien.BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(10, base, getWidth() - 10, base);
            int i = 0;
            int n = duLieu.size();
            int bar = Math.max(8, Math.min(34, w / n - 8));
            for (Object[] dong : duLieu) {
                double giaTri = ((Number) dong[1]).doubleValue();
                int x = 10 + i * w / n + (w / n - bar) / 2;
                int y = top + (int) (h * (max - giaTri) / (max - min));
                g.setColor(giaTri < 0 ? GiaoDien.ERROR : PRIMARY);
                if (giaTri != 0) {
                    g.fillRoundRect(
                            x, Math.min(base, y), bar, Math.max(2, Math.abs(base - y)), 4, 4);
                }
                if (giaTri != 0 || n <= 8) {
                    String s =
                            InHoaDon.tien(
                                    Math.copySign(
                                            Math.floor(Math.abs(giaTri) / 100000.0 + 0.5) / 10.0,
                                            giaTri));
                    g.setFont(GiaoDien.phong(Font.PLAIN, 10));
                    g.setColor(MUTED);
                    g.drawString(
                            s,
                            x + (bar - g.getFontMetrics().stringWidth(s)) / 2,
                            giaTri < 0 ? y + 12 : Math.max(12, y - 4));
                }
                if (n <= 10 || i % 2 == 0 || i == n - 1) {
                    String ngay =
                            ((LocalDate) dong[0]).format(DateTimeFormatter.ofPattern("dd/MM"));
                    g.setFont(GiaoDien.phong(Font.PLAIN, 10));
                    g.setColor(MUTED);
                    g.drawString(
                            ngay,
                            x + (bar - g.getFontMetrics().stringWidth(ngay)) / 2,
                            getHeight() - 6);
                }
                i++;
            }
            g.setFont(GiaoDien.phong(Font.PLAIN, 10));
            g.setColor(MUTED);
            g.drawString("Đơn vị: Triệu đồng", 10, 11);
            g.dispose();
        }
    }
}
