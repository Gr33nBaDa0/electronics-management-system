package gui;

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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Màn Tra cứu & Tư vấn bán hàng nâng cao cho Nhân viên bán hàng.
 * Ẩn tuyệt đối cột Giá nhập; tích hợp lọc sâu thông số, đẩy tồn kho và 3 bộ công cụ tư vấn.
 */
public class TraCuuTuVan_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER,
            SUCCESS = GiaoDien.SUCCESS,
            CANH_BAO = new Color(0xB45309),
            NEN_NOI_BAT = new Color(0xECFDF3),
            VIEN_NOI_BAT = new Color(0x15803D);

    private static final double THUE_VAT = 0.10;
    private static final int NGUONG_NGAY_TON_LAU = 30;

    private final MainFrame main;
    private final boolean laBanHang;

    private List<SanPham> tatCaSanPham = new ArrayList<>();
    private List<ChuongTrinhKhuyenMai> tatCaKhuyenMai = new ArrayList<>();
    private List<KhachHang> tatCaKhachHang = new ArrayList<>();
    private List<Object[]> danhSachBanChay = new ArrayList<>();
    private final List<Object[]> ketQuaLocUngVien = new ArrayList<>();
    private final List<SanPham> hienThi = new ArrayList<>();
    private final GiaoDien.ThanhPhanTrang phanTrang =
            new GiaoDien.ThanhPhanTrang(this::hienThiTrangHienTai);
    private final List<SanPham> dsSoSanh = new ArrayList<>();

    private SanPham spDangChon;
    private KhachHang khachDangTra;
    private double tongThucTraHienTai = 0.0;
    private boolean dangCapNhatBoLoc;
    private boolean dangCapNhatKM;

    // ===== Phần A: Bộ lọc đa tiêu chí kết hợp đồng thời (AND) =====
    private final JTextField txtTuKhoa = new JTextField(16),
            txtGiaTu = new JTextField(7),
            txtGiaDen = new JTextField(7),
            txtThongSo = new JTextField(18);
    private final JComboBox<String> cboLoaiHang = new JComboBox<>(new String[] {"Tất cả"}),
            cboThuongHieu = new JComboBox<>(new String[] {"Tất cả"}),
            cboXuatXu = new JComboBox<>(new String[] {"Tất cả"}),
            cboTinhTrangUuTien =
                    new JComboBox<>(
                            new String[] {
                                "Tất cả",
                                "Còn hàng",
                                "Đang có khuyến mãi",
                                "Hàng tồn lâu"
                            }),
            cboSapXep =
                    new JComboBox<>(
                            new String[] {
                                "Ưu tiên tồn kho lâu",
                                "Bán chạy nhất",
                                "Giá tăng dần",
                                "Giá giảm dần"
                            });
    private final JSpinner spnBaoHanh =
            new JSpinner(new SpinnerNumberModel(0, 0, 120, 6));

    private final JButton btnGiaTatCa = GiaoDien.nut("Tất cả"),
            btnGiaDuoi2M = GiaoDien.nut("< 2 triệu"),
            btnGia2Den7M = GiaoDien.nut("2 – 7 triệu"),
            btnGia7Den15M = GiaoDien.nut("7 – 15 triệu"),
            btnGiaTren15M = GiaoDien.nut("> 15 triệu"),
            btnLoc = GiaoDien.nutChinh("Tìm & Lọc tư vấn"),
            btnDatLai = GiaoDien.nut("Đặt lại");
    private final JLabel lblThongKeLoc = GiaoDien.nhan("0 sản phẩm phù hợp", 13, true, PRIMARY);

    // ===== Phần B: Bảng kết quả (Ẩn 100% Giá nhập) + Xem nhanh Serial & Đưa sang POS =====
    private final DefaultTableModel modelKetQua =
            GiaoDien.model(
                    "Mã sản phẩm",
                    "Mã vạch",
                    "Tên sản phẩm",
                    "Loại",
                    "Hãng",
                    "Giá niêm yết",
                    "Khuyến mãi tốt nhất",
                    "Giá sau khuyến mãi",
                    "Bảo hành",
                    "Tồn kho",
                    "Tuổi tồn (ngày)");
    private final JTable tblKetQua = GiaoDien.bang(modelKetQua);

    private final JLabel lblSerialSan =
            GiaoDien.nhan("Serial sẵn trong kho:", 13, true, PRIMARY_DARK);
    private final JComboBox<String> cboSerialTrongKho = new JComboBox<>();
    private final JButton btnDuaVaoPOS = GiaoDien.nutChinh("Đưa vào giỏ POS"),
            btnGhimSoSanh = GiaoDien.nutVang("Ghim so sánh"),
            btnXoaSoSanh = GiaoDien.nut("Xóa bảng so sánh");

    // ===== Phần C: 3 Bộ công cụ tính toán tư vấn bán hàng =====
    private final JTabbedPane tabsCongCu = new JTabbedPane();

    // Tab 1: Giá thực trả ("Giá lăn bánh")
    private final JSpinner spnSoLuongMua =
            new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final JTextField txtSDTKhach = new JTextField(12);
    private final JButton btnTraDiem = GiaoDien.nut("Tra điểm số điện thoại");
    private final JCheckBox chkDungDiemToiDa =
            new JCheckBox("Áp dụng điểm tích lũy tối đa", true);
    private final JComboBox<ChuongTrinhKhuyenMai> cboKMTuVan = new JComboBox<>();
    private final JLabel lblSPDangTinh =
                    GiaoDien.nhan("Chọn sản phẩm ở bảng trên để tính giá thực trả", 14, true, PRIMARY_DARK),
            lblKhachDiem = GiaoDien.nhan("Khách vãng lai (0 điểm)", 12, false, MUTED),
            lblTienHangGoc = GiaoDien.nhan("0 đ", 16, true, TEXT),
            lblGiamKM = GiaoDien.nhan("0 đ", 16, true, PRIMARY),
            lblQuyDoiDiem = GiaoDien.nhan("0 đ", 16, true, PRIMARY),
            lblTienVAT = GiaoDien.nhan("0 đ", 16, true, TEXT),
            lblTongThucTra = GiaoDien.nhan("0 đ", 19, true, VIEN_NOI_BAT),
            lblTongTietKiem = GiaoDien.nhan("0 đ", 17, true, CANH_BAO),
            lblQuaTangKem = GiaoDien.nhan("Không có quà tặng hiện vật đi kèm.", 13, true, PRIMARY);

    // Tab 2: Bảng tính trả góp tham khảo
    private final JComboBox<String> cboPhanTramTraTruoc =
                    new JComboBox<>(new String[] {"0%", "20%", "30%", "40%", "50%"}),
            cboKyHanThang =
                    new JComboBox<>(new String[] {"3 tháng", "6 tháng", "9 tháng", "12 tháng"}),
            cboGoiLaiSuat =
                    new JComboBox<>(
                            new String[] {
                                "0% - Trả góp 0% lãi suất",
                                "1.29%/tháng",
                                "1.59%/tháng"
                            }),
            cboCoSoGiaTraGop =
                    new JComboBox<>(
                            new String[] {
                                "Theo tổng tiền thực trả",
                                "Theo Giá niêm yết × Số lượng"
                            });
    private final JLabel lblTraTruocHomNay = GiaoDien.nhan("0 đ", 16, true, PRIMARY_DARK),
            lblKhoanVayLai = GiaoDien.nhan("0 đ", 16, true, TEXT),
            lblDongMoiThang = GiaoDien.nhan("0 đ", 19, true, VIEN_NOI_BAT),
            lblTongSauTraGop = GiaoDien.nhan("0 đ", 16, true, TEXT),
            lblChenhLechMuaThang = GiaoDien.nhan("0 đ", 16, true, CANH_BAO);

    // Tab 3: So sánh song song 2–3 sản phẩm
    private final DefaultTableModel modelSoSanh =
            GiaoDien.model("Tiêu chí đối chiếu", "Sản phẩm 1", "Sản phẩm 2", "Sản phẩm 3");
    private final JTable tblSoSanh = GiaoDien.bang(modelSoSanh);
    private final JButton btnBoBotTab3 = GiaoDien.nut("Bỏ máy cuối");
    private final JTextArea txtKetLuanSoSanh = new JTextArea(2, 40);

    public TraCuuTuVan_GUI(TaiKhoan tk, MainFrame main) {
        this.main = main;
        this.laBanHang = tk != null && "BAN_HANG".equals(tk.getQuyen());

        GiaoDien.boCuc(this);

        // ===== Dựng Phần A: Bộ lọc đa tiêu chí =====
        txtTuKhoa.setToolTipText("Nhập Tên sản phẩm, Mã sản phẩm hoặc Mã vạch");
        txtThongSo.setToolTipText(
                "Nhập nhiều từ khóa cách nhau dấu phẩy hoặc khoảng trắng, VD: Inverter 4K");

        JPanel luoiLoc =
                GiaoDien.form(
                        4,
                        "Từ khóa (Tên / Mã vạch)",
                        txtTuKhoa,
                        "Loại hàng",
                        cboLoaiHang,
                        "Thương hiệu",
                        cboThuongHieu,
                        "Xuất xứ",
                        cboXuatXu,
                        "Thông số kỹ thuật",
                        txtThongSo,
                        "Bảo hành tối thiểu (tháng)",
                        spnBaoHanh,
                        "Ưu tiên lọc",
                        cboTinhTrangUuTien,
                        "Sắp xếp theo",
                        cboSapXep);

        JButton btnThuGonLoc = GiaoDien.nut("Thu gọn");
        btnThuGonLoc.addActionListener(
                ev -> {
                    boolean dangHien = luoiLoc.isVisible();
                    luoiLoc.setVisible(!dangHien);
                    btnThuGonLoc.setText(dangHien ? "Mở bộ lọc" : "Thu gọn");
                    revalidate();
                    repaint();
                });

        txtGiaTu.setToolTipText("Giá tối thiểu (VNĐ), ví dụ: 15000000");
        txtGiaDen.setToolTipText("Giá tối đa (VNĐ), ví dụ: 30000000");

        JPanel thanhTamGiaVaNut =
                GiaoDien.dong(
                        GiaoDien.nhan("Giá từ:", 13, true, TEXT),
                        txtGiaTu,
                        GiaoDien.nhan("đến:", 13, false, TEXT),
                        txtGiaDen,
                        btnGiaTatCa,
                        btnGiaDuoi2M,
                        btnGia2Den7M,
                        btnGia7Den15M,
                        btnGiaTren15M,
                        btnDatLai,
                        btnThuGonLoc,
                        lblThongKeLoc);

        JPanel phanA =
                GiaoDien.the(
                        null,
                        GiaoDien.doc(luoiLoc, thanhTamGiaVaNut),
                        null);
        add(phanA, BorderLayout.NORTH);

        // ===== Dựng Phần B: Bảng kết quả + Nút POS (Chỉ hiện Serial khi sản phẩm quản lý Serial) =====
        tblKetQua.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        cboSerialTrongKho.setPreferredSize(new Dimension(210, 36));
        lblSerialSan.setVisible(false);
        cboSerialTrongKho.setVisible(false);
        if (!laBanHang) {
            btnDuaVaoPOS.setEnabled(false);
            btnDuaVaoPOS.setToolTipText("Chỉ mở cho tài khoản nhân viên bán hàng (BAN_HANG).");
        }

        JPanel thanhDuoiBang =
                GiaoDien.dong(
                        btnDuaVaoPOS,
                        btnGhimSoSanh,
                        btnBoBotTab3,
                        btnXoaSoSanh,
                        lblSerialSan,
                        cboSerialTrongKho);

        if (laBanHang) {
            btnDuaVaoPOS.setToolTipText("Chuyển sản phẩm đang chọn sang giỏ bán hàng POS");
        }
        btnGhimSoSanh.setToolTipText("Ghim sản phẩm vào bảng so sánh song song (tối đa 3 máy)");
        btnBoBotTab3.setToolTipText("Bỏ sản phẩm vừa ghim gần nhất khỏi bảng so sánh");
        tblKetQua.setToolTipText("Chọn dòng sản phẩm để tính giá thực trả, trả góp hoặc so sánh");

        JPanel chanBang = new JPanel(new BorderLayout(8, 0));
        chanBang.setOpaque(false);
        chanBang.add(thanhDuoiBang, BorderLayout.WEST);
        chanBang.add(phanTrang, BorderLayout.EAST);

        JPanel phanB =
                GiaoDien.the(
                        "Danh sách sản phẩm phù hợp",
                        GiaoDien.cuon(tblKetQua),
                        chanBang);
        phanB.setMinimumSize(new Dimension(600, 170));

        // ===== Dựng Phần C: 3 Tab Công Cụ Tư Vấn Bán Hàng =====
        tabsCongCu.addTab("1. Tính giá thực trả", taoTabGiaLanBanh());
        tabsCongCu.addTab("2. Bảng Tính Trả Góp Tham Khảo", taoTabTraGop());
        tabsCongCu.addTab("3. So Sánh Song Song 2–3 Sản Phẩm", taoTabSoSanh());
        tabsCongCu.setMinimumSize(new Dimension(600, 235));

        JSplitPane chiaGiua =
                GiaoDien.tach(JSplitPane.VERTICAL_SPLIT, phanB, tabsCongCu, 0.42);
        add(chiaGiua, BorderLayout.CENTER);

        GiaoDien.trangTri(this);
        dinhDangNhanNoiBat();
        dangKySuKien();

        cboPhanTramTraTruoc.setSelectedIndex(1); // Mặc định trả trước 20%
        cboKyHanThang.setSelectedIndex(1); // Mặc định kỳ hạn 6 tháng

        taiDuLieu();
    }

    private JPanel taoTabGiaLanBanh() {
        cboKMTuVan.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean isSelected,
                            boolean cellHasFocus) {
                        ChuongTrinhKhuyenMai km = (ChuongTrinhKhuyenMai) value;
                        String s =
                                km == null
                                        ? "-- Không áp dụng khuyến mãi --"
                                        : km.getTenChuongTrinh() + " (" + km.getTomTatUuDai() + ")";
                        return super.getListCellRendererComponent(
                                list, s, index, isSelected, cellHasFocus);
                    }
                });

        JPanel oSDT = new JPanel(new BorderLayout(6, 0));
        oSDT.setOpaque(false);
        oSDT.add(txtSDTKhach, BorderLayout.CENTER);
        oSDT.add(btnTraDiem, BorderLayout.EAST);

        JPanel formDauVao =
                GiaoDien.form(
                        3,
                        "Số lượng mua",
                        spnSoLuongMua,
                        "Số điện thoại khách hàng (để trống nếu vãng lai)",
                        oSDT,
                        "Chương trình khuyến mãi áp dụng",
                        cboKMTuVan);

        JPanel dongPhuDauVao = GiaoDien.dong(lblSPDangTinh, chkDungDiemToiDa, lblKhachDiem);

        JPanel luoiKetQua = new JPanel(new GridLayout(2, 3, 10, 8));
        luoiKetQua.setOpaque(false);
        luoiKetQua.add(taoHopSoLieu("Tiền hàng gốc", lblTienHangGoc, false));
        luoiKetQua.add(taoHopSoLieu("Giảm khuyến mãi", lblGiamKM, false));
        luoiKetQua.add(taoHopSoLieu("Quy đổi điểm", lblQuyDoiDiem, false));
        luoiKetQua.add(taoHopSoLieu("Thuế VAT (10%)", lblTienVAT, false));
        luoiKetQua.add(taoHopSoLieu("TỔNG THỰC TRẢ", lblTongThucTra, true));
        luoiKetQua.add(taoHopSoLieu("TIẾT KIỆM", lblTongTietKiem, false));

        JPanel noiDung = new JPanel(new BorderLayout(0, 8));
        noiDung.setBackground(SURFACE);
        noiDung.setBorder(new EmptyBorder(8, 12, 10, 12));
        noiDung.add(GiaoDien.doc(dongPhuDauVao, formDauVao), BorderLayout.NORTH);

        JPanel phanDuoi = new JPanel(new BorderLayout(0, 8));
        phanDuoi.setOpaque(false);
        phanDuoi.add(luoiKetQua, BorderLayout.NORTH);
        phanDuoi.add(lblQuaTangKem, BorderLayout.SOUTH);
        noiDung.add(phanDuoi, BorderLayout.CENTER);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SURFACE);
        p.add(GiaoDien.cuonForm(noiDung), BorderLayout.CENTER);
        return p;
    }

    private JPanel taoTabTraGop() {
        JPanel formTraGop =
                GiaoDien.form(
                        4,
                        "Mức giá tính trả góp",
                        cboCoSoGiaTraGop,
                        "% Trả trước hôm nay",
                        cboPhanTramTraTruoc,
                        "Kỳ hạn trả góp",
                        cboKyHanThang,
                        "Gói lãi suất phẳng/tháng",
                        cboGoiLaiSuat);

        JPanel luoiTraGop = new JPanel(new GridLayout(2, 3, 10, 8));
        luoiTraGop.setOpaque(false);
        luoiTraGop.add(taoHopSoLieu("Trả trước hôm nay", lblTraTruocHomNay, false));
        luoiTraGop.add(taoHopSoLieu("Khoản vay lại", lblKhoanVayLai, false));
        luoiTraGop.add(taoHopSoLieu("Đóng mỗi tháng", lblDongMoiThang, true));
        luoiTraGop.add(taoHopSoLieu("Tổng sau trả góp", lblTongSauTraGop, false));
        luoiTraGop.add(taoHopSoLieu("Chênh lệch mua thẳng", lblChenhLechMuaThang, false));
        JPanel oTrong = new JPanel();
        oTrong.setOpaque(false);
        luoiTraGop.add(oTrong);

        JPanel noiDung = new JPanel(new BorderLayout(0, 10));
        noiDung.setBackground(SURFACE);
        noiDung.setBorder(new EmptyBorder(10, 12, 10, 12));
        noiDung.setToolTipText(
                "Bảng tính tham khảo theo lãi suất phẳng trên khoản vay gốc còn lại để nhân viên báo nhanh tại quầy.");
        noiDung.add(formTraGop, BorderLayout.NORTH);

        JPanel bocLuoi = new JPanel(new BorderLayout());
        bocLuoi.setOpaque(false);
        bocLuoi.add(luoiTraGop, BorderLayout.NORTH);
        noiDung.add(bocLuoi, BorderLayout.CENTER);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SURFACE);
        p.add(GiaoDien.cuonForm(noiDung), BorderLayout.CENTER);
        return p;
    }

    private JPanel taoTabSoSanh() {
        tblSoSanh.setRowHeight(40);
        tblSoSanh.setFont(GiaoDien.phong(Font.PLAIN, 14));
        if (tblSoSanh.getTableHeader() != null) {
            tblSoSanh.getTableHeader().setFont(GiaoDien.phong(Font.BOLD, 14));
        }
        txtKetLuanSoSanh.setEditable(false);
        txtKetLuanSoSanh.setLineWrap(true);
        txtKetLuanSoSanh.setWrapStyleWord(true);
        txtKetLuanSoSanh.setFocusable(false);
        txtKetLuanSoSanh.setFont(GiaoDien.phong(Font.BOLD, 14));
        txtKetLuanSoSanh.setForeground(PRIMARY_DARK);
        txtKetLuanSoSanh.setBackground(NEN_NOI_BAT);
        txtKetLuanSoSanh.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(VIEN_NOI_BAT),
                        new EmptyBorder(8, 12, 8, 12)));
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(SURFACE);
        p.setBorder(new EmptyBorder(8, 12, 8, 12));
        p.add(GiaoDien.cuon(tblSoSanh), BorderLayout.CENTER);
        p.add(txtKetLuanSoSanh, BorderLayout.SOUTH);
        capNhatBangSoSanh();
        return p;
    }

    private JPanel taoHopSoLieu(String tieuDe, JLabel lblGiaTri, boolean noiBat) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(noiBat ? NEN_NOI_BAT : GiaoDien.FORM_BACKGROUND);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(noiBat ? VIEN_NOI_BAT : BORDER, noiBat ? 2 : 1),
                        new EmptyBorder(10, 12, 10, 12)));
        p.add(
                GiaoDien.nhan(tieuDe, 12, true, noiBat ? VIEN_NOI_BAT : MUTED),
                BorderLayout.NORTH);
        p.add(lblGiaTri, BorderLayout.CENTER);
        return p;
    }

    private void dinhDangNhanNoiBat() {
        lblTienHangGoc.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblGiamKM.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblQuyDoiDiem.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblTienVAT.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblTongThucTra.setFont(GiaoDien.phong(Font.BOLD, 19));
        lblTongThucTra.setForeground(VIEN_NOI_BAT);
        lblTongTietKiem.setFont(GiaoDien.phong(Font.BOLD, 17));
        lblTongTietKiem.setForeground(CANH_BAO);
        lblDongMoiThang.setFont(GiaoDien.phong(Font.BOLD, 19));
        lblDongMoiThang.setForeground(VIEN_NOI_BAT);
        lblTraTruocHomNay.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblKhoanVayLai.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblTongSauTraGop.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblChenhLechMuaThang.setFont(GiaoDien.phong(Font.BOLD, 16));
        lblChenhLechMuaThang.setForeground(CANH_BAO);
    }

    private void dangKySuKien() {
        JButton[] nut = {
            btnGiaTatCa,
            btnGiaDuoi2M,
            btnGia2Den7M,
            btnGia7Den15M,
            btnGiaTren15M,
            btnDatLai,
            btnDuaVaoPOS,
            btnGhimSoSanh,
            btnBoBotTab3,
            btnXoaSoSanh,
            btnTraDiem
        };
        for (int i = 0; i < nut.length; i++) {
            nut[i].addActionListener(this);
        }

        Runnable locKhiGo =
                () -> {
                    if (!dangCapNhatBoLoc) {
                        locVaSapXepAnToan(false);
                    }
                };
        GiaoDien.ganLocTuDong(txtTuKhoa, 180, locKhiGo);
        GiaoDien.ganLocTuDong(txtThongSo, 180, locKhiGo);
        GiaoDien.ganLocTuDong(txtGiaTu, 220, locKhiGo);
        GiaoDien.ganLocTuDong(txtGiaDen, 220, locKhiGo);
        txtTuKhoa.addActionListener(this);
        txtThongSo.addActionListener(this);
        txtGiaTu.addActionListener(this);
        txtGiaDen.addActionListener(this);
        txtSDTKhach.addActionListener(e -> traKhachTheoSDT());

        ActionListener suKienLoc =
                e -> {
                    if (!dangCapNhatBoLoc) {
                        locVaSapXepAnToan();
                    }
                };
        cboLoaiHang.addActionListener(
                e -> {
                    if (dangCapNhatBoLoc) return;
                    dangCapNhatBoLoc = true;
                    try {
                        GiaoDien.dongBoLienDongLoaiVaHang(
                                taoCapLoaiHangTuVan(), cboLoaiHang, cboThuongHieu, true);
                    } finally {
                        dangCapNhatBoLoc = false;
                    }
                    locVaSapXepAnToan();
                });
        cboThuongHieu.addActionListener(
                e -> {
                    if (dangCapNhatBoLoc) return;
                    dangCapNhatBoLoc = true;
                    try {
                        GiaoDien.dongBoLienDongLoaiVaHang(
                                taoCapLoaiHangTuVan(), cboLoaiHang, cboThuongHieu, false);
                    } finally {
                        dangCapNhatBoLoc = false;
                    }
                    locVaSapXepAnToan();
                });
        cboXuatXu.addActionListener(suKienLoc);
        cboTinhTrangUuTien.addActionListener(suKienLoc);
        cboSapXep.addActionListener(suKienLoc);
        spnBaoHanh.addChangeListener(
                e -> {
                    if (!dangCapNhatBoLoc) locVaSapXepAnToan();
                });

        tblKetQua.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) {
                                chonDongKetQuaHienTai();
                            }
                        });
        tblKetQua.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2
                                && laBanHang
                                && btnDuaVaoPOS.isEnabled()) {
                            btnDuaVaoPOS.doClick();
                        }
                    }
                });

        spnSoLuongMua.addChangeListener(
                e -> {
                    dongBoKMTuVanTheoSoLuong();
                    capNhatGiaLanBanhVaTraGop();
                });
        chkDungDiemToiDa.addActionListener(e -> capNhatGiaLanBanhVaTraGop());
        cboKMTuVan.addActionListener(
                e -> {
                    if (!dangCapNhatKM) {
                        capNhatGiaLanBanhVaTraGop();
                    }
                });
        txtSDTKhach
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                tuDongTraKhachNhe();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                tuDongTraKhachNhe();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                tuDongTraKhachNhe();
                            }
                        });

        ActionListener suKienTraGop = e -> capNhatBangTraGop();
        cboPhanTramTraTruoc.addActionListener(suKienTraGop);
        cboKyHanThang.addActionListener(suKienTraGop);
        cboGoiLaiSuat.addActionListener(suKienTraGop);
        cboCoSoGiaTraGop.addActionListener(suKienTraGop);

        GiaoDien.phimTatChuan(this, null, null, null, btnDatLai, txtTuKhoa);
    }

    public void focusOQuet() {
        javax.swing.SwingUtilities.invokeLater(() -> GiaoDien.tieuDiem(txtTuKhoa));
    }

    public void taiDuLieu() {
        taiDuLieu(false);
    }

    private void taiDuLieu(boolean baoLoiBangHopThoai) {
        String maGiu = spDangChon == null ? null : spDangChon.getMaSanPham();
        tatCaSanPham.clear();
        tatCaKhuyenMai.clear();
        tatCaKhachHang.clear();
        danhSachBanChay.clear();

        String loiTai = null;
        try {
            List<SanPham> dsSP = new SanPham_BUS().getAllSanPham();
            for (int i = 0; i < dsSP.size(); i++) {
                SanPham s = dsSP.get(i);
                if ("Đang bán".equals(s.getTrangThai())) {
                    tatCaSanPham.add(s);
                }
            }
            tatCaKhuyenMai =
                    new ChuongTrinhKhuyenMai_BUS().getDangHieuLuc(LocalDate.now());
            tatCaKhachHang = new KhachHang_BUS().getAllKhachHang();
            danhSachBanChay = new HoaDon_BUS().topSanPhamBanChay(200);
        } catch (Exception ex) {
            loiTai = ex.getMessage();
            if (loiTai == null || loiTai.trim().isEmpty()) {
                loiTai = "Chưa kết nối được SQL Server.";
            }
        }

        // Đồng bộ lại các sản phẩm đã ghim so sánh với dữ liệu tồn/giá mới nhất
        for (int i = dsSoSanh.size() - 1; i >= 0; i--) {
            String maGhim = dsSoSanh.get(i).getMaSanPham();
            SanPham moiNhat = null;
            for (int j = 0; j < tatCaSanPham.size(); j++) {
                if (maGhim.equalsIgnoreCase(tatCaSanPham.get(j).getMaSanPham())) {
                    moiNhat = tatCaSanPham.get(j);
                    break;
                }
            }
            if (moiNhat != null) {
                dsSoSanh.set(i, moiNhat);
            } else if (loiTai == null) {
                dsSoSanh.remove(i);
            }
        }

        napLuaChonBoLoc();
        locVaSapXepAnToan(false);
        if (loiTai != null) {
            lblThongKeLoc.setForeground(GiaoDien.ERROR);
            lblThongKeLoc.setText("Chưa tải được dữ liệu: " + loiTai);
            if (baoLoiBangHopThoai) {
                JOptionPane.showMessageDialog(
                        this,
                        "Chưa tải được dữ liệu sản phẩm từ SQL Server:\n" + loiTai,
                        "Lỗi kết nối dữ liệu",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            lblThongKeLoc.setForeground(PRIMARY);
        }
        if (maGiu != null) {
            chonSanPhamTrongBangHienTai(maGiu);
        }
        tuDongTraKhachNhe();
        capNhatBangSoSanh();
    }

    private void napLuaChonBoLoc() {
        dangCapNhatBoLoc = true;
        try {
            String loaiCu = String.valueOf(cboLoaiHang.getSelectedItem());
            String hangCu = String.valueOf(cboThuongHieu.getSelectedItem());
            String xuatXuCu = String.valueOf(cboXuatXu.getSelectedItem());

            List<String> dsLoai = new ArrayList<>();
            List<String> dsHang = new ArrayList<>();
            List<String> dsXX = new ArrayList<>();
            for (int i = 0; i < tatCaSanPham.size(); i++) {
                SanPham s = tatCaSanPham.get(i);
                themKhongTrungSapXep(dsLoai, s.getLoaiHang());
                themKhongTrungSapXep(dsHang, s.getThuongHieu());
                themKhongTrungSapXep(dsXX, s.getXuatXu());
            }

            cboLoaiHang.removeAllItems();
            cboThuongHieu.removeAllItems();
            cboXuatXu.removeAllItems();
            cboLoaiHang.addItem("Tất cả");
            cboThuongHieu.addItem("Tất cả");
            cboXuatXu.addItem("Tất cả");
            for (int i = 0; i < dsLoai.size(); i++) cboLoaiHang.addItem(dsLoai.get(i));
            for (int i = 0; i < dsHang.size(); i++) cboThuongHieu.addItem(dsHang.get(i));
            for (int i = 0; i < dsXX.size(); i++) cboXuatXu.addItem(dsXX.get(i));

            chonLaiComboNeuCo(cboLoaiHang, loaiCu);
            chonLaiComboNeuCo(cboThuongHieu, hangCu);
            chonLaiComboNeuCo(cboXuatXu, xuatXuCu);
        } finally {
            dangCapNhatBoLoc = false;
        }
    }

    private void chonLaiComboNeuCo(JComboBox<String> cbo, String giaTri) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).equals(giaTri)) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
        if (cbo.getItemCount() > 0) cbo.setSelectedIndex(0);
    }

    private static void themKhongTrungSapXep(List<String> ds, String giaTri) {
        if (giaTri == null || giaTri.trim().isEmpty()) return;
        String chuan = giaTri.trim();
        for (int i = 0; i < ds.size(); i++) {
            int cmp = ds.get(i).compareToIgnoreCase(chuan);
            if (cmp == 0) return;
            if (cmp > 0) {
                ds.add(i, chuan);
                return;
            }
        }
        ds.add(chuan);
    }

    private void locVaSapXepAnToan() {
        locVaSapXepAnToan(true);
    }

    private void locVaSapXepAnToan(boolean hienHopThoai) {
        try {
            locVaSapXep();
            lblThongKeLoc.setForeground(PRIMARY);
        } catch (NumberFormatException ex) {
            String loi = "Giá nhập không hợp lệ. Vui lòng nhập số nguyên dương (VD: 5000000).";
            lblThongKeLoc.setForeground(GiaoDien.ERROR);
            lblThongKeLoc.setText(loi);
            if (hienHopThoai) {
                JOptionPane.showMessageDialog(this, loi, "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            String loi = ex.getMessage() == null ? "Điều kiện lọc chưa hợp lệ." : ex.getMessage();
            lblThongKeLoc.setForeground(GiaoDien.ERROR);
            lblThongKeLoc.setText(loi);
            if (hienHopThoai) {
                JOptionPane.showMessageDialog(this, loi, "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public void locVaSapXep() {
        double giaMin = -1.0;
        double giaMax = -1.0;
        if (!txtGiaTu.getText().trim().isEmpty()) {
            try {
                giaMin = InHoaDon.soTien(txtGiaTu.getText().trim());
            } catch (Exception ex) {
                throw new IllegalArgumentException(
                        "Giá từ không hợp lệ. Vui lòng nhập số nguyên dương (VD: 5000000).");
            }
            if (giaMin < 0) {
                throw new IllegalArgumentException("Giá từ không được âm.");
            }
        }
        if (!txtGiaDen.getText().trim().isEmpty()) {
            try {
                giaMax = InHoaDon.soTien(txtGiaDen.getText().trim());
            } catch (Exception ex) {
                throw new IllegalArgumentException(
                        "Giá đến không hợp lệ. Vui lòng nhập số nguyên dương (VD: 15000000).");
            }
            if (giaMax < 0) {
                throw new IllegalArgumentException("Giá đến không được âm.");
            }
        }
        if (giaMin >= 0 && giaMax >= 0 && giaMin > giaMax) {
            throw new IllegalArgumentException("Giá từ không được lớn hơn Giá đến.");
        }

        String tuKhoa = khongDau(txtTuKhoa.getText().trim());
        String loaiLoc = String.valueOf(cboLoaiHang.getSelectedItem());
        String hangLoc = String.valueOf(cboThuongHieu.getSelectedItem());
        String xuatXuLoc = String.valueOf(cboXuatXu.getSelectedItem());
        int baoHanhMin = ((Number) spnBaoHanh.getValue()).intValue();
        int cheDoUuTien = cboTinhTrangUuTien.getSelectedIndex();
        int cheDoSapXep = cboSapXep.getSelectedIndex();

        List<String> tuKhoaThongSo = tachTuKhoaThongSo(txtThongSo.getText());
        LocalDate homNay = LocalDate.now();

        List<Object[]> ungVien = new ArrayList<>();
        for (int i = 0; i < tatCaSanPham.size(); i++) {
            SanPham sp = tatCaSanPham.get(i);
            if (!tuKhoa.isEmpty()) {
                String gop =
                        khongDau(
                                sp.getMaSanPham()
                                        + " "
                                        + (sp.getMaVach() == null ? "" : sp.getMaVach())
                                        + " "
                                        + sp.getTenSanPham());
                if (!gop.contains(tuKhoa)) continue;
            }
            if (cboLoaiHang.getSelectedIndex() > 0 && !loaiLoc.equals(sp.getLoaiHang())) {
                continue;
            }
            if (cboThuongHieu.getSelectedIndex() > 0 && !hangLoc.equals(sp.getThuongHieu())) {
                continue;
            }
            if (cboXuatXu.getSelectedIndex() > 0 && !xuatXuLoc.equals(sp.getXuatXu())) {
                continue;
            }
            if (giaMin >= 0 && HoaDon.soSanhTien(sp.getDonGiaBan(), giaMin) < 0) {
                continue;
            }
            if (giaMax >= 0 && HoaDon.soSanhTien(sp.getDonGiaBan(), giaMax) > 0) {
                continue;
            }
            if (sp.getThoiHanBaoHanh() < baoHanhMin) {
                continue;
            }
            if (!khopTatCaThongSo(sp.getThongSoKiThuat(), tuKhoaThongSo)) {
                continue;
            }

            List<ChuongTrinhKhuyenMai> kmCuaSP = layKhuyenMaiCuaSanPham(sp.getMaSanPham());
            int tuoiTon = sp.getSoLuongTon() <= 0 ? 0 : sp.getSoNgayTon(homNay);

            if (cheDoUuTien == 1 && sp.getSoLuongTon() <= 0) {
                continue;
            }
            if (cheDoUuTien == 2 && kmCuaSP.isEmpty()) {
                continue;
            }
            if (cheDoUuTien == 3
                    && (sp.getSoLuongTon() <= 0 || tuoiTon < NGUONG_NGAY_TON_LAU)) {
                continue;
            }

            double giaSauKM = tinhGiaUuDaiThapNhat(sp, kmCuaSP);
            String tomTatKMTotNhat = layNhanKhuyenMaiTotNhat(sp, kmCuaSP);
            int daBan = timSoLuongDaBan(sp.getMaSanPham());

            ungVien.add(
                    new Object[] {
                        sp,
                        Double.valueOf(giaSauKM),
                        tomTatKMTotNhat,
                        Integer.valueOf(tuoiTon),
                        Integer.valueOf(daBan)
                    });
        }

        // Sắp xếp bằng vòng lặp truyền thống theo lựa chọn của nhân viên
        for (int i = 0; i < ungVien.size() - 1; i++) {
            for (int j = i + 1; j < ungVien.size(); j++) {
                if (canDoiCho(ungVien.get(i), ungVien.get(j), cheDoSapXep)) {
                    Object[] tam = ungVien.get(i);
                    ungVien.set(i, ungVien.get(j));
                    ungVien.set(j, tam);
                }
            }
        }

        ketQuaLocUngVien.clear();
        ketQuaLocUngVien.addAll(ungVien);
        phanTrang.veTrangDau();
        hienThiTrangHienTai();
    }

    private void hienThiTrangHienTai() {
        hienThi.clear();
        modelKetQua.setRowCount(0);
        List<Object[]> trang = phanTrang.layTrangHienTai(ketQuaLocUngVien);
        for (int i = 0; i < trang.size(); i++) {
            Object[] r = trang.get(i);
            SanPham sp = (SanPham) r[0];
            double giaSauKM = ((Number) r[1]).doubleValue();
            String nhanKM = (String) r[2];
            int tuoiTon = ((Number) r[3]).intValue();

            hienThi.add(sp);
            modelKetQua.addRow(
                    new Object[] {
                        sp.getMaSanPham(),
                        sp.getMaVach() == null ? "" : sp.getMaVach(),
                        sp.getTenSanPham(),
                        sp.getLoaiHang(),
                        sp.getThuongHieu(),
                        InHoaDon.tien(sp.getDonGiaBan()),
                        nhanKM,
                        InHoaDon.tien(giaSauKM),
                        sp.getThoiHanBaoHanh() + " tháng",
                        sp.getSoLuongTon(),
                        tuoiTon
                    });
        }

        lblThongKeLoc.setText(ketQuaLocUngVien.size() + " sản phẩm phù hợp");
        if (!hienThi.isEmpty()) {
            tblKetQua.setRowSelectionInterval(0, 0);
        } else {
            spDangChon = null;
            capNhatSerialVaCongCu();
        }
    }

    private boolean canDoiCho(Object[] a, Object[] b, int cheDoSapXep) {
        SanPham spA = (SanPham) a[0];
        SanPham spB = (SanPham) b[0];
        double giaA = ((Number) a[1]).doubleValue();
        double giaB = ((Number) b[1]).doubleValue();
        int tuoiA = ((Number) a[3]).intValue();
        int tuoiB = ((Number) b[3]).intValue();
        int banA = ((Number) a[4]).intValue();
        int banB = ((Number) b[4]).intValue();

        int cmp;
        if (cheDoSapXep == 0) {
            // Ưu tiên đẩy tồn kho lâu ngày (còn hàng trước -> tuổi tồn giảm dần -> tồn kho giảm dần)
            boolean conA = spA.getSoLuongTon() > 0;
            boolean conB = spB.getSoLuongTon() > 0;
            if (conA != conB) return !conA;
            cmp = Integer.compare(tuoiB, tuoiA);
            if (cmp != 0) return cmp > 0;
            cmp = Integer.compare(spB.getSoLuongTon(), spA.getSoLuongTon());
            if (cmp != 0) return cmp > 0;
        } else if (cheDoSapXep == 1) {
            // Bán chạy nhất
            cmp = Integer.compare(banB, banA);
            if (cmp != 0) return cmp > 0;
            cmp = Integer.compare(spB.getSoLuongTon(), spA.getSoLuongTon());
            if (cmp != 0) return cmp > 0;
        } else if (cheDoSapXep == 2) {
            // Giá tăng dần
            cmp = HoaDon.soSanhTien(giaA, giaB);
            if (cmp != 0) return cmp > 0;
        } else {
            // Giá giảm dần
            cmp = HoaDon.soSanhTien(giaB, giaA);
            if (cmp != 0) return cmp > 0;
        }
        return spA.getMaSanPham().compareTo(spB.getMaSanPham()) > 0;
    }

    public static List<String> tachTuKhoaThongSo(String nhap) {
        List<String> kq = new ArrayList<>();
        if (nhap == null || nhap.trim().isEmpty()) {
            return kq;
        }
        String[] tach = nhap.trim().split("[\\s,;]+");
        for (int i = 0; i < tach.length; i++) {
            String tu = khongDau(tach[i].trim());
            if (!tu.isEmpty() && !kq.contains(tu)) {
                kq.add(tu);
            }
        }
        return kq;
    }

    public static boolean khopTatCaThongSo(String thongSoSP, List<String> dsTuKhoa) {
        if (dsTuKhoa == null || dsTuKhoa.isEmpty()) {
            return true;
        }
        String chuan = khongDau(thongSoSP == null ? "" : thongSoSP);
        for (int i = 0; i < dsTuKhoa.size(); i++) {
            if (!chuan.contains(dsTuKhoa.get(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean duTonQuaTuVan(ChuongTrinhKhuyenMai km, String maMua, int soLuongMua) {
        if (!ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) return true;
        for (int i = 0; i < tatCaSanPham.size(); i++) {
            SanPham qua = tatCaSanPham.get(i);
            if (qua.getMaSanPham().equalsIgnoreCase(km.getMaSanPhamTang())) {
                return km.duTonQuaTang(
                        qua, qua.getMaSanPham().equalsIgnoreCase(maMua) ? soLuongMua : 0);
            }
        }
        return false;
    }

    private List<ChuongTrinhKhuyenMai> layKhuyenMaiCuaSanPham(String maSP) {
        List<ChuongTrinhKhuyenMai> kq = new ArrayList<>();
        for (int i = 0; i < tatCaKhuyenMai.size(); i++) {
            ChuongTrinhKhuyenMai km = tatCaKhuyenMai.get(i);
            if (km.apDungChoSanPham(maSP) && duTonQuaTuVan(km, maSP, 1)) {
                kq.add(km);
            }
        }
        return kq;
    }

    private String layNhanKhuyenMaiTotNhat(SanPham sp, List<ChuongTrinhKhuyenMai> dsKM) {
        if (dsKM == null || dsKM.isEmpty()) {
            return "—";
        }
        ChuongTrinhKhuyenMai totNhat = null;
        double loiIchMax = -1.0;
        for (int i = 0; i < dsKM.size(); i++) {
            ChuongTrinhKhuyenMai km = dsKM.get(i);
            double loiIch;
            if (ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
                loiIch =
                        HoaDon.soSanhTien(sp.getDonGiaBan(), km.getDonToiThieu()) >= 0
                                ? tinhGiaTriQuaTang(km)
                                : 0.0;
            } else {
                loiIch =
                        HoaDon.lamTronTien(
                                sp.getDonGiaBan() - km.tinhGiaSauGiamCho1SanPham(sp, false));
            }
            if (loiIch > loiIchMax) {
                loiIchMax = loiIch;
                totNhat = km;
            }
        }
        if (totNhat == null) {
            totNhat = dsKM.get(0);
        }
        return totNhat.getTomTatUuDai();
    }

    private int timSoLuongDaBan(String maSP) {
        for (int i = 0; i < danhSachBanChay.size(); i++) {
            Object[] r = danhSachBanChay.get(i);
            SanPham s = (SanPham) r[0];
            if (maSP.equals(s.getMaSanPham())) {
                return ((Number) r[1]).intValue();
            }
        }
        return 0;
    }

    private void chonDongKetQuaHienTai() {
        int row = tblKetQua.getSelectedRow();
        if (row < 0) {
            spDangChon = null;
        } else {
            int modelIdx = tblKetQua.convertRowIndexToModel(row);
            spDangChon = (modelIdx >= 0 && modelIdx < hienThi.size()) ? hienThi.get(modelIdx) : null;
        }
        capNhatSerialVaCongCu();
    }

    private void capNhatSerialVaCongCu() {
        cboSerialTrongKho.removeAllItems();
        if (spDangChon == null) {
            lblSerialSan.setVisible(false);
            cboSerialTrongKho.setVisible(false);
            btnDuaVaoPOS.setEnabled(false);
            dongBoKMTuVanTheoSoLuong();
            capNhatGiaLanBanhVaTraGop();
            return;
        }

        int soSerialSan = 0;
        boolean loiTaiSerial = false;
        if (!spDangChon.isQuanLySerial()) {
            lblSerialSan.setVisible(false);
            cboSerialTrongKho.setVisible(false);
            cboSerialTrongKho.setEnabled(false);
        } else {
            List<SanPhamSerial> dsSr = new ArrayList<>();
            try {
                dsSr =
                        new SanPhamSerial_BUS()
                                .getTheoSanPham(spDangChon.getMaSanPham(), "Trong kho");
            } catch (SQLException ex) {
                loiTaiSerial = true;
            }
            soSerialSan = dsSr.size();
            if (loiTaiSerial) {
                lblSerialSan.setText("Lỗi tải Serial (kiểm tra SQL Server)");
                cboSerialTrongKho.addItem("-- Không tải được Serial --");
            } else if (soSerialSan == 0 && spDangChon.getSoLuongTon() > 0) {
                lblSerialSan.setText("Serial sẵn: 0 máy (đang giữ đơn nháp)");
                cboSerialTrongKho.addItem("-- Không có Serial sẵn --");
            } else {
                lblSerialSan.setText("Serial sẵn (" + soSerialSan + " máy):");
                if (soSerialSan == 0) {
                    cboSerialTrongKho.addItem("-- Hết Serial sẵn --");
                } else {
                    for (int i = 0; i < soSerialSan; i++) {
                        cboSerialTrongKho.addItem(dsSr.get(i).getSoSerial());
                    }
                    cboSerialTrongKho.setSelectedIndex(0);
                }
            }
            lblSerialSan.setVisible(true);
            cboSerialTrongKho.setVisible(true);
            cboSerialTrongKho.setEnabled(!loiTaiSerial && soSerialSan > 0);
        }
        if (lblSerialSan.getParent() != null) {
            lblSerialSan.getParent().revalidate();
            lblSerialSan.getParent().repaint();
        }

        boolean sanSangBan =
                laBanHang
                        && !loiTaiSerial
                        && "Đang bán".equals(spDangChon.getTrangThai())
                        && spDangChon.getSoLuongTon() > 0
                        && (!spDangChon.isQuanLySerial() || soSerialSan > 0);
        btnDuaVaoPOS.setEnabled(sanSangBan);

        dongBoKMTuVanTheoSoLuong();
        capNhatGiaLanBanhVaTraGop();
    }

    // ===== Công cụ 1: Tính Giá Thực Trả ("Giá lăn bánh") =====
    /**
     * Trả về double[7]:
     * [0]=tienHangGoc, [1]=giamKM, [2]=diemToiDa, [3]=giamTuDiem,
     * [4]=tienVAT, [5]=tongThucTraCuoiCung, [6]=tongTietKiemChoKhach.
     */
    public static double[] tinhGiaLanBanh(
            SanPham sp,
            int soLuong,
            int soDuDiemKhach,
            ChuongTrinhKhuyenMai km,
            double giaTriQuaTang) {
        if (sp == null || soLuong <= 0) {
            return new double[] {0, 0, 0, 0, 0, 0, 0};
        }
        ChiTietHoaDon dongMua = new ChiTietHoaDon();
        dongMua.setSanPham(sp);
        dongMua.setSoLuong(soLuong);
        dongMua.setLaQuaTang(false);
        dongMua.setDonGia(sp.getDonGiaBan());
        List<ChiTietHoaDon> gioTam = new ArrayList<>();
        gioTam.add(dongMua);

        HoaDon hdTam = new HoaDon();
        hdTam.setKhuyenMai(km);
        hdTam.setThueSuatVAT(THUE_VAT);

        double tienHangGoc = hdTam.getTongTienHang(gioTam);
        double giamKM = hdTam.getTongGiamKhuyenMai(gioTam);
        int diemToiDa = hdTam.getDiemSuDungToiDa(gioTam, Math.max(0, soDuDiemKhach));
        hdTam.setDiemSuDung(diemToiDa);

        double giamTuDiem = hdTam.getTienGiamTuDiem();
        double tienVAT = hdTam.getTienVAT(gioTam);
        double tongThucTra = hdTam.getTongThanhToan(gioTam);

        double tongMuaKhongUuDaiCoVAT = HoaDon.lamTronTien(tienHangGoc * (1.0 + THUE_VAT));
        double tietKiemTienMat = HoaDon.lamTronTien(tongMuaKhongUuDaiCoVAT - tongThucTra);
        double tongTietKiem =
                HoaDon.lamTronTien(Math.max(0.0, tietKiemTienMat) + Math.max(0.0, giaTriQuaTang));

        return new double[] {
            tienHangGoc,
            giamKM,
            (double) diemToiDa,
            giamTuDiem,
            tienVAT,
            tongThucTra,
            tongTietKiem
        };
    }

    private void dongBoKMTuVanTheoSoLuong() {
        dangCapNhatKM = true;
        try {
            cboKMTuVan.removeAllItems();
            cboKMTuVan.addItem(null);
            if (spDangChon == null) {
                return;
            }
            int sl = ((Number) spnSoLuongMua.getValue()).intValue();
            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setSanPham(spDangChon);
            ct.setSoLuong(sl);
            ct.setLaQuaTang(false);
            ct.setDonGia(spDangChon.getDonGiaBan());
            List<ChiTietHoaDon> gioTam = new ArrayList<>();
            gioTam.add(ct);

            LocalDate homNay = LocalDate.now();
            ChuongTrinhKhuyenMai totNhat = null;
            double loiIchMax = -1.0;

            for (int i = 0; i < tatCaKhuyenMai.size(); i++) {
                ChuongTrinhKhuyenMai km = tatCaKhuyenMai.get(i);
                if (km.duDieuKienApDung(gioTam, homNay)
                        && duTonQuaTuVan(km, spDangChon.getMaSanPham(), sl)) {
                    cboKMTuVan.addItem(km);
                    double loiIch =
                            ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())
                                    ? tinhGiaTriQuaTang(km)
                                    : km.tinhSoTienGiam(gioTam);
                    if (loiIch > loiIchMax) {
                        loiIchMax = loiIch;
                        totNhat = km;
                    }
                }
            }
            if (totNhat != null) {
                cboKMTuVan.setSelectedItem(totNhat);
            }
        } finally {
            dangCapNhatKM = false;
        }
    }

    private double tinhGiaTriQuaTang(ChuongTrinhKhuyenMai km) {
        if (km == null || !ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            return 0.0;
        }
        String maTang = km.getMaSanPhamTang();
        if (maTang == null) return 0.0;
        for (int i = 0; i < tatCaSanPham.size(); i++) {
            SanPham s = tatCaSanPham.get(i);
            if (maTang.equalsIgnoreCase(s.getMaSanPham())) {
                return HoaDon.lamTronTien(s.getDonGiaBan() * km.getSoLuongTang());
            }
        }
        return 0.0;
    }

    private String moTaQuaTangCuaKM(ChuongTrinhKhuyenMai km) {
        if (km == null || !ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            return "Không có quà tặng hiện vật đi kèm.";
        }
        String maTang = km.getMaSanPhamTang();
        for (int i = 0; i < tatCaSanPham.size(); i++) {
            SanPham s = tatCaSanPham.get(i);
            if (maTang != null && maTang.equalsIgnoreCase(s.getMaSanPham())) {
                return "Quà tặng kèm theo đơn: "
                        + km.getSoLuongTang()
                        + " × "
                        + s.getTenSanPham()
                        + " (trị giá "
                        + InHoaDon.tien(s.getDonGiaBan() * km.getSoLuongTang())
                        + " đ)";
            }
        }
        return "Quà tặng kèm theo đơn: "
                + km.getSoLuongTang()
                + " × "
                + (maTang == null ? "Sản phẩm quà tặng" : maTang);
    }

    private void tuDongTraKhachNhe() {
        String sdt = txtSDTKhach.getText().trim();
        khachDangTra = null;
        if (!sdt.isEmpty()) {
            for (int i = 0; i < tatCaKhachHang.size(); i++) {
                KhachHang k = tatCaKhachHang.get(i);
                if (sdt.equals(k.getSoDienThoai())
                        || sdt.equalsIgnoreCase(k.getMaKhachHang())) {
                    khachDangTra = k;
                    break;
                }
            }
        }
        if (khachDangTra != null) {
            lblKhachDiem.setForeground(SUCCESS);
            lblKhachDiem.setText(
                    khachDangTra.getHoTen()
                            + " · Dư "
                            + khachDangTra.getDiemTichLuy()
                            + " điểm");
        } else if (sdt.isEmpty()) {
            lblKhachDiem.setForeground(MUTED);
            lblKhachDiem.setText("Khách vãng lai (0 điểm)");
        } else {
            lblKhachDiem.setForeground(CANH_BAO);
            lblKhachDiem.setText("Chưa khớp số điện thoại thành viên (tính 0 điểm)");
        }
        capNhatGiaLanBanhVaTraGop();
    }

    private void traKhachTheoSDT() {
        tuDongTraKhachNhe();
        String sdt = txtSDTKhach.getText().trim();
        if (!sdt.isEmpty() && khachDangTra == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chưa tìm thấy khách hàng thành viên có số điện thoại / mã: "
                            + sdt
                            + ".\nHệ thống tạm tính theo khách vãng lai (0 điểm).",
                    "Tra cứu điểm khách hàng",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void capNhatGiaLanBanhVaTraGop() {
        if (spDangChon == null) {
            lblSPDangTinh.setText("Chọn sản phẩm ở bảng trên để tính giá thực trả");
            lblTienHangGoc.setText("0 đ");
            lblGiamKM.setText("0 đ");
            lblQuyDoiDiem.setText("0 đ");
            lblTienVAT.setText("0 đ");
            lblTongThucTra.setText("0 đ");
            lblTongTietKiem.setText("0 đ");
            lblQuaTangKem.setText("Không có quà tặng hiện vật đi kèm.");
            tongThucTraHienTai = 0.0;
            capNhatBangTraGop();
            return;
        }

        int sl = ((Number) spnSoLuongMua.getValue()).intValue();
        int soDuDiem =
                (chkDungDiemToiDa.isSelected() && khachDangTra != null)
                        ? khachDangTra.getDiemTichLuy()
                        : 0;
        ChuongTrinhKhuyenMai kmChon = (ChuongTrinhKhuyenMai) cboKMTuVan.getSelectedItem();
        double giaTriQua = tinhGiaTriQuaTang(kmChon);

        double[] kq = tinhGiaLanBanh(spDangChon, sl, soDuDiem, kmChon, giaTriQua);
        tongThucTraHienTai = kq[5];

        lblSPDangTinh.setText(
                "Đang tính: " + spDangChon.getTenSanPham() + " × " + sl + " máy");
        lblTienHangGoc.setText(InHoaDon.tien(kq[0]) + " đ");
        lblGiamKM.setText((kq[1] > 0 ? "− " : "") + InHoaDon.tien(kq[1]) + " đ");
        lblQuyDoiDiem.setText(
                (kq[3] > 0 ? "− " : "")
                        + InHoaDon.tien(kq[3])
                        + " đ ("
                        + (int) kq[2]
                        + " điểm)");
        lblTienVAT.setText("+ " + InHoaDon.tien(kq[4]) + " đ");
        lblTongThucTra.setText(InHoaDon.tien(kq[5]) + " đ");
        lblTongTietKiem.setText(InHoaDon.tien(kq[6]) + " đ");
        lblQuaTangKem.setText(moTaQuaTangCuaKM(kmChon));

        capNhatBangTraGop();
    }

    // ===== Công cụ 2: Bảng Tính Trả Góp Tham Khảo =====
    /**
     * Trả về double[5]:
     * [0]=soTienTraTruocHomNay, [1]=khoanVayLai, [2]=soTienDongMoiThang,
     * [3]=tongTienSauTraGop, [4]=chenhLechSoVoiMuaThang.
     */
    public static double[] tinhBangTraGop(
            double giaMuaThang,
            int phanTramTraTruoc,
            int kyHanThang,
            double laiSuatThangPhanTram) {
        if (giaMuaThang <= 0 || kyHanThang <= 0) {
            return new double[] {0, 0, 0, 0, 0};
        }
        double gocMuaThang = HoaDon.lamTronTien(giaMuaThang);
        double traTruoc = HoaDon.lamTronTien(gocMuaThang * phanTramTraTruoc / 100.0);
        double khoanVay = HoaDon.lamTronTien(gocMuaThang - traTruoc);
        double tongTienLai =
                HoaDon.lamTronTien(khoanVay * (laiSuatThangPhanTram / 100.0) * kyHanThang);
        double dongMoiThang = HoaDon.lamTronTien((khoanVay + tongTienLai) / kyHanThang);
        double tongSauTraGop = HoaDon.lamTronTien(gocMuaThang + tongTienLai);
        double chenhLech = HoaDon.lamTronTien(tongSauTraGop - gocMuaThang);
        return new double[] {traTruoc, khoanVay, dongMoiThang, tongSauTraGop, chenhLech};
    }

    private void capNhatBangTraGop() {
        double giaGocTinh = 0.0;
        if (spDangChon != null) {
            int sl = ((Number) spnSoLuongMua.getValue()).intValue();
            if (cboCoSoGiaTraGop.getSelectedIndex() == 0) {
                giaGocTinh = tongThucTraHienTai;
            } else {
                giaGocTinh = HoaDon.lamTronTien(spDangChon.getDonGiaBan() * sl);
            }
        }
        int[] mangTraTruoc = {0, 20, 30, 40, 50};
        int[] mangKyHan = {3, 6, 9, 12};
        double[] mangLaiSuat = {0.0, 1.29, 1.59};

        int ptTraTruoc =
                mangTraTruoc[Math.max(0, cboPhanTramTraTruoc.getSelectedIndex())];
        int kyHan = mangKyHan[Math.max(0, cboKyHanThang.getSelectedIndex())];
        double laiSuat = mangLaiSuat[Math.max(0, cboGoiLaiSuat.getSelectedIndex())];

        double[] tg = tinhBangTraGop(giaGocTinh, ptTraTruoc, kyHan, laiSuat);
        lblTraTruocHomNay.setText(InHoaDon.tien(tg[0]) + " đ");
        lblKhoanVayLai.setText(InHoaDon.tien(tg[1]) + " đ");
        lblDongMoiThang.setText(InHoaDon.tien(tg[2]) + " đ / tháng");
        lblTongSauTraGop.setText(InHoaDon.tien(tg[3]) + " đ");
        lblChenhLechMuaThang.setText(
                (tg[4] > 0 ? "+ " : "") + InHoaDon.tien(tg[4]) + " đ");
    }

    // ===== Công cụ 3: So Sánh Song Song 2–3 Sản Phẩm =====
    public void ghimSanPhamSoSanh(SanPham sp) {
        if (sp == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn 1 sản phẩm trên bảng kết quả để ghim so sánh.");
        }
        for (int i = 0; i < dsSoSanh.size(); i++) {
            if (sp.getMaSanPham().equals(dsSoSanh.get(i).getMaSanPham())) {
                throw new IllegalArgumentException(
                        "Sản phẩm '"
                                + sp.getTenSanPham()
                                + "' đã nằm trong bảng so sánh.");
            }
        }
        if (dsSoSanh.size() >= 3) {
            throw new IllegalArgumentException(
                    "Bảng so sánh hỗ trợ tối đa 3 sản phẩm cùng lúc. Hãy bấm 'Xóa bảng so sánh' hoặc 'Bỏ máy cuối' trước.");
        }
        dsSoSanh.add(sp);
        capNhatBangSoSanh();
    }

    public void xoaBangSoSanh() {
        dsSoSanh.clear();
        capNhatBangSoSanh();
    }

    private void capNhatBangSoSanh() {
        modelSoSanh.setRowCount(0);
        boolean coSoSanh = !dsSoSanh.isEmpty();
        btnBoBotTab3.setEnabled(coSoSanh);
        btnXoaSoSanh.setEnabled(coSoSanh);
        if (!coSoSanh) {
            txtKetLuanSoSanh.setText(
                    "Ghim từ 2 đến 3 sản phẩm khách đang phân vân để đối chiếu trực tiếp và nhận gợi ý kết luận.");
            return;
        }

        double[] mangGiaSau = new double[dsSoSanh.size()];
        String[] mangTen = new String[3];
        String[] mangGiaGoc = new String[3];
        String[] mangKM = new String[3];
        String[] mangGiaSauTxt = new String[3];
        String[] mangTietKiem = new String[3];
        String[] mangHang = new String[3];
        String[] mangXuatXu = new String[3];
        String[] mangBaoHanh = new String[3];
        String[] mangTon = new String[3];
        String[] mangThongSo = new String[3];

        for (int c = 0; c < 3; c++) {
            if (c < dsSoSanh.size()) {
                SanPham s = dsSoSanh.get(c);
                List<ChuongTrinhKhuyenMai> dsKM = layKhuyenMaiCuaSanPham(s.getMaSanPham());
                double giaSau = tinhGiaUuDaiThapNhat(s, dsKM);
                double tietKiem = HoaDon.lamTronTien(s.getDonGiaBan() - giaSau);
                mangGiaSau[c] = giaSau;

                mangTen[c] = s.getMaSanPham() + " · " + s.getTenSanPham();
                mangGiaGoc[c] = InHoaDon.tien(s.getDonGiaBan()) + " đ";
                mangKM[c] = layNhanKhuyenMaiTotNhat(s, dsKM);
                mangGiaSauTxt[c] = InHoaDon.tien(giaSau) + " đ";
                mangTietKiem[c] = InHoaDon.tien(tietKiem) + " đ";
                mangHang[c] = s.getThuongHieu();
                mangXuatXu[c] = s.getXuatXu();
                mangBaoHanh[c] = s.getThoiHanBaoHanh() + " tháng";
                mangTon[c] = s.getSoLuongTon() + " máy";
                mangThongSo[c] = s.getThongSoKiThuat() == null ? "—" : s.getThongSoKiThuat();
            } else {
                mangTen[c] = "—";
                mangGiaGoc[c] = "—";
                mangKM[c] = "—";
                mangGiaSauTxt[c] = "—";
                mangTietKiem[c] = "—";
                mangHang[c] = "—";
                mangXuatXu[c] = "—";
                mangBaoHanh[c] = "—";
                mangTon[c] = "—";
                mangThongSo[c] = "—";
            }
        }

        modelSoSanh.addRow(new Object[] {"Sản phẩm", mangTen[0], mangTen[1], mangTen[2]});
        modelSoSanh.addRow(new Object[] {"Giá gốc", mangGiaGoc[0], mangGiaGoc[1], mangGiaGoc[2]});
        modelSoSanh.addRow(new Object[] {"Khuyến mãi đang có", mangKM[0], mangKM[1], mangKM[2]});
        modelSoSanh.addRow(
                new Object[] {"Giá sau giảm", mangGiaSauTxt[0], mangGiaSauTxt[1], mangGiaSauTxt[2]});
        modelSoSanh.addRow(
                new Object[] {"Tiết kiệm", mangTietKiem[0], mangTietKiem[1], mangTietKiem[2]});
        modelSoSanh.addRow(new Object[] {"Thương hiệu", mangHang[0], mangHang[1], mangHang[2]});
        modelSoSanh.addRow(new Object[] {"Xuất xứ", mangXuatXu[0], mangXuatXu[1], mangXuatXu[2]});
        modelSoSanh.addRow(new Object[] {"Bảo hành", mangBaoHanh[0], mangBaoHanh[1], mangBaoHanh[2]});
        modelSoSanh.addRow(new Object[] {"Tồn sẵn", mangTon[0], mangTon[1], mangTon[2]});
        modelSoSanh.addRow(
                new Object[] {
                    "Thông số kỹ thuật", mangThongSo[0], mangThongSo[1], mangThongSo[2]
                });
        GiaoDien.chinhCot(tblSoSanh);

        if (dsSoSanh.size() == 1) {
            txtKetLuanSoSanh.setText(
                    "Đã ghim 1 máy ("
                            + dsSoSanh.get(0).getTenSanPham()
                            + "). Hãy ghim thêm 1–2 sản phẩm nữa để xem kết luận đối chiếu.");
            return;
        }

        int idxReNhat = 0;
        int idxBaoHanhDaiNhat = 0;
        boolean tatCaCungBaoHanh = true;
        for (int i = 1; i < dsSoSanh.size(); i++) {
            if (HoaDon.soSanhTien(mangGiaSau[i], mangGiaSau[idxReNhat]) < 0) {
                idxReNhat = i;
            }
            if (dsSoSanh.get(i).getThoiHanBaoHanh()
                    != dsSoSanh.get(0).getThoiHanBaoHanh()) {
                tatCaCungBaoHanh = false;
            }
            if (dsSoSanh.get(i).getThoiHanBaoHanh()
                    > dsSoSanh.get(idxBaoHanhDaiNhat).getThoiHanBaoHanh()) {
                idxBaoHanhDaiNhat = i;
            }
        }

        String ketLuanBH =
                tatCaCungBaoHanh
                        ? "Cùng mức bảo hành " + dsSoSanh.get(0).getThoiHanBaoHanh() + " tháng."
                        : "Bảo hành dài nhất: "
                                + dsSoSanh.get(idxBaoHanhDaiNhat).getTenSanPham()
                                + " ("
                                + dsSoSanh.get(idxBaoHanhDaiNhat).getThoiHanBaoHanh()
                                + " tháng).";
        txtKetLuanSoSanh.setText(
                "Kết luận: Rẻ nhất sau khuyến mãi là "
                        + dsSoSanh.get(idxReNhat).getTenSanPham()
                        + " ("
                        + InHoaDon.tien(mangGiaSau[idxReNhat])
                        + " đ) · "
                        + ketLuanBH);
    }

    public void chonSanPham(String maSP) {
        if (maSP == null || maSP.trim().isEmpty()) return;
        if (!chonSanPhamTrongBangHienTai(maSP.trim())) {
            datLaiBoLocVeMacDinh();
            chonSanPhamTrongBangHienTai(maSP.trim());
        }
    }

    private boolean chonSanPhamTrongBangHienTai(String maSP) {
        for (int i = 0; i < ketQuaLocUngVien.size(); i++) {
            SanPham sp = (SanPham) ketQuaLocUngVien.get(i)[0];
            if (maSP.equalsIgnoreCase(sp.getMaSanPham())) {
                phanTrang.chuyenDenTrangChuaChiSo(i);
                hienThiTrangHienTai();
                break;
            }
        }
        for (int i = 0; i < hienThi.size(); i++) {
            if (maSP.equalsIgnoreCase(hienThi.get(i).getMaSanPham())) {
                int viewRow = tblKetQua.convertRowIndexToView(i);
                tblKetQua.setRowSelectionInterval(viewRow, viewRow);
                tblKetQua.scrollRectToVisible(tblKetQua.getCellRect(viewRow, 0, true));
                return true;
            }
        }
        return false;
    }

    private List<String[]> taoCapLoaiHangTuVan() {
        List<String[]> ds = new ArrayList<>();
        for (int i = 0; i < tatCaSanPham.size(); i++) {
            SanPham sp = tatCaSanPham.get(i);
            ds.add(new String[] {sp.getLoaiHang(), sp.getThuongHieu()});
        }
        return ds;
    }

    private void datLaiBoLocKhongLoc() {
        dangCapNhatBoLoc = true;
        try {
            txtTuKhoa.setText("");
            txtGiaTu.setText("");
            txtGiaDen.setText("");
            txtThongSo.setText("");
            spnBaoHanh.setValue(Integer.valueOf(0));
            if (cboLoaiHang.getItemCount() > 0) cboLoaiHang.setSelectedIndex(0);
            if (cboThuongHieu.getItemCount() > 0) cboThuongHieu.setSelectedIndex(0);
            if (cboXuatXu.getItemCount() > 0) cboXuatXu.setSelectedIndex(0);
            cboTinhTrangUuTien.setSelectedIndex(0);
            cboSapXep.setSelectedIndex(0);
        } finally {
            dangCapNhatBoLoc = false;
        }
    }

    private void datLaiBoLocVeMacDinh() {
        datLaiBoLocKhongLoc();
        locVaSapXep();
    }

    private void chonTamGiaNhanh(String tu, String den) {
        dangCapNhatBoLoc = true;
        try {
            txtGiaTu.setText(tu);
            txtGiaDen.setText(den);
        } finally {
            dangCapNhatBoLoc = false;
        }
        locVaSapXep();
    }

    private void dayDangChonSangPOS() {
        if (spDangChon == null) {
            throw new IllegalArgumentException("Vui lòng chọn 1 sản phẩm trên bảng kết quả.");
        }
        if (main == null) {
            return;
        }
        String serialChon = null;
        if (spDangChon.isQuanLySerial()
                && cboSerialTrongKho.isVisible()
                && cboSerialTrongKho.isEnabled()
                && cboSerialTrongKho.getSelectedItem() != null) {
            String chon = cboSerialTrongKho.getSelectedItem().toString().trim();
            if (!chon.isEmpty() && !chon.startsWith("--")) {
                serialChon = chon;
            }
        }
        main.daySanPhamSangPOS(spDangChon, serialChon);
    }

    public List<SanPham> getDanhSachSoSanh() {
        return new ArrayList<>(dsSoSanh);
    }

    public String getKetLuanSoSanhText() {
        return txtKetLuanSoSanh.getText();
    }

    public DefaultTableModel getModelKetQua() {
        return modelKetQua;
    }

    public DefaultTableModel getModelSoSanh() {
        return modelSoSanh;
    }

    public static double tinhGiaUuDaiThapNhat(
            SanPham sp, List<ChuongTrinhKhuyenMai> dsKhuyenMai) {
        if (sp == null) {
            return 0.0;
        }
        double giaThapNhat = HoaDon.lamTronTien(Math.max(0.0, sp.getDonGiaBan()));
        if (dsKhuyenMai == null || dsKhuyenMai.isEmpty()) {
            return giaThapNhat;
        }
        for (int i = 0; i < dsKhuyenMai.size(); i++) {
            ChuongTrinhKhuyenMai km = dsKhuyenMai.get(i);
            if (km == null) continue;
            double giaSau = km.tinhGiaSauGiamCho1SanPham(sp, false);
            if (HoaDon.soSanhTien(giaSau, giaThapNhat) < 0) {
                giaThapNhat = giaSau;
            }
        }
        return giaThapNhat;
    }

    private static String khongDau(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd');
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o == btnGiaTatCa) {
                chonTamGiaNhanh("", "");
            } else if (o == btnGiaDuoi2M) {
                chonTamGiaNhanh("0", "2,000,000");
            } else if (o == btnGia2Den7M) {
                chonTamGiaNhanh("2,000,000", "7,000,000");
            } else if (o == btnGia7Den15M) {
                chonTamGiaNhanh("7,000,000", "15,000,000");
            } else if (o == btnGiaTren15M) {
                chonTamGiaNhanh("15,000,000", "");
            } else if (o == btnLoc
                    || o == txtTuKhoa
                    || o == txtThongSo
                    || o == txtGiaTu
                    || o == txtGiaDen) {
                locVaSapXep();
            } else if (o == btnDatLai) {
                datLaiBoLocKhongLoc();
                taiDuLieu(true);
            } else if (o == btnDuaVaoPOS) {
                dayDangChonSangPOS();
            } else if (o == btnGhimSoSanh) {
                ghimSanPhamSoSanh(spDangChon);
                tabsCongCu.setSelectedIndex(2);
            } else if (o == btnBoBotTab3) {
                if (!dsSoSanh.isEmpty()) {
                    dsSoSanh.remove(dsSoSanh.size() - 1);
                    capNhatBangSoSanh();
                }
            } else if (o == btnXoaSoSanh) {
                xoaBangSoSanh();
            } else if (o == btnTraDiem) {
                traKhachTheoSDT();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }
}
