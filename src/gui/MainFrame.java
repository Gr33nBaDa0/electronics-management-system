package gui;

import connectDB.ConnectDB;

import bus.NhatKyHeThong_BUS;
import bus.PhanCongCa_BUS;
import bus.SaoLuu_BUS;
import bus.TaiKhoan_BUS;

import entity.CaLamViec;
import entity.PhanCongCa;
import entity.SanPham;
import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    // Màu và font đặt ở đầu lớp; navi sử dụng chính xác #1B5E20.
    private static final Color MAU_NAVI = GiaoDien.DARK;
    private static final Color MAU_CHU_NAVI = GiaoDien.MENU_TEXT;
    private static final Color MAU_NHAN_NAVI = GiaoDien.MENU_MUTED;
    private static final Font FONT_THUONG_HIEU = GiaoDien.phong(Font.BOLD, 24);

    private final TaiKhoan tk;
    private final JPanel noiDung = new JPanel(new CardLayout());
    private final List<Object[]> panels = new ArrayList<>();
    private final List<Object[]> menu = new ArrayList<>();
    private final JLabel lblTrang = new JLabel("Dashboard");
    private final JLabel lblTrangThaiCa = new JLabel();
    private final JLabel lblGio = new JLabel();
    private final JLabel lblKetNoi = new JLabel();
    private BanHang_GUI pos;
    private javax.swing.Timer backup, dongHo, lamMoi;

    // Menu riêng cho BAN_HANG: {nhãn, gợi ý phím, KeyStroke}
    private static final String[][] NHOM_NV_CA_VA_BAN_HANG = {
        {"Ca hiện tại", "Ctrl+8", "ctrl 8"},
        {"Bán hàng POS", "Ctrl+1", "ctrl 1"},
        {"Tra cứu tư vấn", "Ctrl+F2", "ctrl F2"},
        {"Hóa đơn", "Ctrl+2", "ctrl 2"}
    };
    private static final String[][] NHOM_NV_KHACH_VA_NGHIEP_VU = {
        {"Khách hàng", "Ctrl+4", "ctrl 4"},
        {"Đổi trả", "Ctrl+3", "ctrl 3"},
        {"Phiếu nhập hàng", "Ctrl+6", "ctrl 6"},
        {"Lịch sử ca & Log", "Alt+L", "alt L"}
    };

    // Menu riêng cho ADMIN (Quản lý không đứng bán POS hay giữ ca thu ngân)
    private static final String[][] NHOM_ADMIN_HANG_VA_KHO = {
        {"Sản phẩm", "Ctrl+5", "ctrl 5"},
        {"Phiếu nhập hàng", "Ctrl+6", "ctrl 6"},
        {"Đổi trả", "Ctrl+3", "ctrl 3"},
        {"Khuyến mãi", "Ctrl+7", "ctrl 7"},
        {"Tra cứu tư vấn", "Ctrl+F2", "ctrl F2"}
    };
    private static final String[][] NHOM_ADMIN_VAN_HANH_CA = {
        {"Phân công ca", "Ctrl+8", "ctrl 8"},
        {"Danh mục ca", "Ctrl+9", "ctrl 9"},
        {"Lịch sử ca & Log", "Alt+L", "alt L"}
    };
    private static final String[][] NHOM_ADMIN_QUAN_TRI = {
        {"Nhân viên / tài khoản", "Ctrl+0", "ctrl 0"},
        {"Báo cáo", "Ctrl+B", "ctrl B"},
        {"Sao lưu / thiết lập", "Ctrl+G", "ctrl G"}
    };

    private static final List<String> MAN_CHI_ADMIN =
            Arrays.asList(
                    "Sản phẩm",
                    "Khuyến mãi",
                    "Phân công ca",
                    "Danh mục ca",
                    "Nhân viên / tài khoản",
                    "Báo cáo",
                    "Sao lưu / thiết lập");
    private static final List<String> MAN_CHI_BAN_HANG =
            Arrays.asList("Ca hiện tại", "Bán hàng POS");

    public MainFrame(TaiKhoan tk) {
        this.tk = tk;
        GiaoDien.apDung();
        setTitle("GreenSmart — " + tk.getNhanVien().getHoTen());
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        Insets edges = Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
        int width = screen.width - edges.left - edges.right;
        int height = screen.height - edges.top - edges.bottom;
        // Mở hết vùng làm việc; vẫn giữ thanh tiêu đề và nút đóng của Windows.
        setSize(width, height);
        setMinimumSize(new Dimension(Math.min(1150, width), Math.min(700, height)));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        add(taoThanhMenu(), BorderLayout.WEST);
        JPanel phai = new JPanel(new BorderLayout());
        phai.add(taoThanhTieuDe(), BorderLayout.NORTH);
        noiDung.setBackground(GiaoDien.BACKGROUND);
        phai.add(noiDung, BorderLayout.CENTER);
        phai.add(taoThanhTrangThai(), BorderLayout.SOUTH);
        add(phai, BorderLayout.CENTER);

        JPanel chao = taoTrangChao();
        dangKyTrang("Chào", chao);
        noiDung.add(chao, "Chào");

        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        if (xacNhan(MainFrame.this, "Thoát ứng dụng? Giỏ chưa lưu sẽ mất.")) {
                            ghiLogDangXuatAnToan("Người dùng đóng cửa sổ ứng dụng");
                            dungBackup();
                            if (dongHo != null) dongHo.stop();
                            dispose();
                        }
                    }
                });
        ganPhimTat();
        batDongHo();
        batBackup();
        lamMoi =
                new javax.swing.Timer(
                        60000,
                        e -> {
                            JPanel p = timTrang("Chào");
                            if (p != null && p.isShowing()) lamMoiDashboard();
                        });
        lamMoi.start();
        danhDauMenu(
                "Chào",
                "ADMIN".equals(tk.getQuyen()) ? "Dashboard · Quản lý" : "Dashboard · Nhân viên");
    }

    // ===== Thanh menu bên trái =====
    private JPanel taoThanhMenu() {
        boolean admin = "ADMIN".equals(tk.getQuyen());
        JPanel navi = new JPanel(new BorderLayout());
        navi.setBackground(MAU_NAVI);
        navi.setPreferredSize(new Dimension(262, 680));

        JPanel dau = new JPanel();
        dau.setLayout(new BoxLayout(dau, BoxLayout.Y_AXIS));
        dau.setBackground(MAU_NAVI);
        dau.setBorder(BorderFactory.createEmptyBorder(11, 12, 4, 12));

        JLabel la = new JLabel(GiaoDien.logo(32), SwingConstants.CENTER);
        la.setOpaque(true);
        la.setBackground(GiaoDien.SURFACE);
        la.setPreferredSize(new Dimension(40, 40));

        JLabel logo = new JLabel("GreenSmart");
        logo.setForeground(Color.WHITE);
        logo.setFont(FONT_THUONG_HIEU);

        JLabel khau = new JLabel("QUẢN LÝ ĐIỆN MÁY");
        khau.setFont(GiaoDien.phong(Font.PLAIN, 10));
        khau.setForeground(MAU_NHAN_NAVI);

        JPanel chu = new JPanel(new GridLayout(2, 1));
        chu.setOpaque(false);
        chu.add(logo);
        chu.add(khau);

        JPanel thuongHieu = new JPanel(new BorderLayout(10, 0));
        thuongHieu.setOpaque(false);
        thuongHieu.add(la, BorderLayout.WEST);
        thuongHieu.add(chu, BorderLayout.CENTER);
        thuongHieu.setAlignmentX(Component.LEFT_ALIGNMENT);
        thuongHieu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        dau.add(thuongHieu);
        dau.add(Box.createVerticalStrut(8));

        GiaoDien.NutMenu trangChu = new GiaoDien.NutMenu("Dashboard", "Alt+Home");
        trangChu.setActionCommand("Chào");
        trangChu.addActionListener(this);
        trangChu.datHoatDong(true);
        menu.add(new Object[] {"Chào", trangChu});
        dau.add(trangChu);
        navi.add(dau, BorderLayout.NORTH);

        JPanel m = new JPanel();
        m.setLayout(new BoxLayout(m, BoxLayout.Y_AXIS));
        m.setBackground(MAU_NAVI);
        m.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        if (admin) {
            themNhom(m, "QUẢN LÝ HÀNG & KHO", NHOM_ADMIN_HANG_VA_KHO);
            themNhom(m, "VẬN HÀNH CA", NHOM_ADMIN_VAN_HANH_CA);
            themNhom(m, "QUẢN TRỊ", NHOM_ADMIN_QUAN_TRI);
        } else {
            themNhom(m, "CA & BÁN HÀNG", NHOM_NV_CA_VA_BAN_HANG);
            themNhom(m, "KHÁCH & NGHIỆP VỤ", NHOM_NV_KHACH_VA_NGHIEP_VU);
        }

        JScrollPane sp = new JScrollPane(m);
        sp.setBorder(null);
        sp.setBackground(MAU_NAVI);
        sp.getViewport().setBackground(MAU_NAVI);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        navi.add(sp, BorderLayout.CENTER);

        JPanel cuoi = new JPanel();
        cuoi.setLayout(new BoxLayout(cuoi, BoxLayout.Y_AXIS));
        cuoi.setBackground(MAU_NAVI);
        cuoi.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));
        GiaoDien.NutMenu troGiup = new GiaoDien.NutMenu("Trợ giúp", "F1");
        troGiup.setActionCommand("Trợ giúp");
        troGiup.addActionListener(this);
        menu.add(new Object[] {"Trợ giúp", troGiup});
        cuoi.add(troGiup);
        cuoi.add(Box.createVerticalStrut(5));
        cuoi.add(taoTheNguoiDung());
        cuoi.add(Box.createVerticalStrut(6));

        JPanel hangCuoi = new JPanel(new GridLayout(1, 2, 6, 0));
        hangCuoi.setOpaque(false);
        for (String[] cap :
                new String[][] {
                    {"Đổi mật khẩu", "Đổi MK"}, {"Đăng xuất", "Đăng xuất"}
                }) {
            JButton nut = GiaoDien.nut(cap[1]);
            nut.setActionCommand(cap[0]);
            nut.addActionListener(this);
            nut.setPreferredSize(new Dimension(114, 32));
            nut.setFont(GiaoDien.phong(Font.BOLD, 12));
            nut.setToolTipText(
                    cap[0] + ("Đăng xuất".equals(cap[0]) ? " (Ctrl+L)" : " (Ctrl+Shift+P)"));
            hangCuoi.add(nut);
        }
        hangCuoi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        hangCuoi.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuoi.add(hangCuoi);
        navi.add(cuoi, BorderLayout.SOUTH);
        return navi;
    }

    private void themNhom(JPanel m, String tieuDe, String[][] muc) {
        JLabel l = new JLabel(tieuDe);
        l.setFont(GiaoDien.phong(Font.BOLD, 11));
        l.setForeground(MAU_NHAN_NAVI);
        l.setBorder(BorderFactory.createEmptyBorder(7, 8, 2, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        m.add(l);
        for (String[] a : muc) {
            GiaoDien.NutMenu b = new GiaoDien.NutMenu(a[0], a[1]);
            b.setActionCommand(a[0]);
            b.addActionListener(this);
            menu.add(new Object[] {a[0], b});
            m.add(b);
        }
    }

    /** Thẻ nhỏ cuối menu: chữ cái đầu của tên trong vòng tròn, họ tên và vai trò. */
    private JPanel taoTheNguoiDung() {
        String ten = String.valueOf(tk.getNhanVien().getHoTen());
        String chu =
                ten.trim().isEmpty()
                        ? "?"
                        : ten.trim()
                                .substring(ten.trim().lastIndexOf(' ') + 1)
                                .substring(0, 1)
                                .toUpperCase();
        JPanel avatar =
                new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setRenderingHint(
                                RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        g.setColor(GiaoDien.PRIMARY_SOFT);
                        g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                        g.setColor(GiaoDien.DARK);
                        g.setFont(GiaoDien.phong(Font.BOLD, 16));
                        int w = g.getFontMetrics().stringWidth(chu);
                        g.drawString(
                                chu,
                                (getWidth() - w) / 2,
                                (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
                        g.dispose();
                    }
                };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(38, 38));
        JLabel hoTen = new JLabel(ten);
        hoTen.setForeground(Color.WHITE);
        hoTen.setFont(GiaoDien.phong(Font.BOLD, 13));
        JLabel vaiTro =
                new JLabel(
                        ("ADMIN".equals(tk.getQuyen()) ? "Quản lý" : "Bán hàng")
                                + " · "
                                + tk.getTenDangNhap());
        vaiTro.setForeground(MAU_CHU_NAVI);
        vaiTro.setFont(GiaoDien.phong(Font.PLAIN, 12));
        JPanel chu2 = new JPanel(new GridLayout(2, 1));
        chu2.setOpaque(false);
        chu2.add(hoTen);
        chu2.add(vaiTro);
        JPanel the = new JPanel(new BorderLayout(10, 0));
        the.setBackground(GiaoDien.DARK_HOVER);
        the.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        the.add(avatar, BorderLayout.WEST);
        the.add(chu2, BorderLayout.CENTER);
        the.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        the.setAlignmentX(Component.LEFT_ALIGNMENT);
        return the;
    }

    // ===== Thanh tiêu đề và thanh trạng thái =====
    private JPanel taoThanhTieuDe() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(GiaoDien.SURFACE);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GiaoDien.BORDER),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        lblTrang.setFont(GiaoDien.phong(Font.BOLD, 18));
        lblTrang.setForeground(GiaoDien.PRIMARY_DARK);
        lblGio.setForeground(GiaoDien.MUTED);

        JPanel phaiTieuDe = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        phaiTieuDe.setOpaque(false);
        if ("BAN_HANG".equals(tk.getQuyen())) {
            lblTrangThaiCa.setOpaque(true);
            lblTrangThaiCa.setBackground(GiaoDien.PRIMARY_SOFT);
            lblTrangThaiCa.setForeground(GiaoDien.PRIMARY_DARK);
            lblTrangThaiCa.setFont(GiaoDien.phong(Font.BOLD, 13));
            lblTrangThaiCa.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(GiaoDien.BORDER),
                            new EmptyBorder(4, 12, 4, 12)));
            capNhatNhanCaHienTai();
            phaiTieuDe.add(lblTrangThaiCa);
        }
        phaiTieuDe.add(lblGio);

        p.add(lblTrang, BorderLayout.WEST);
        p.add(phaiTieuDe, BorderLayout.EAST);
        return p;
    }

    public void capNhatNhanCaHienTai() {
        if (!"BAN_HANG".equals(tk.getQuyen())) {
            return;
        }
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                lblTrangThaiCa.setText("Ca trực: Chưa kết nối CSDL");
                return;
            }
            PhanCongCa caMo =
                    new PhanCongCa_BUS()
                            .timCaDangMoCuaNhanVien(tk.getNhanVien().getMaNhanVien());
            if (caMo != null) {
                CaLamViec caLV = caMo.getCaLamViec();
                String tenCa =
                        (caLV != null && caLV.getTenCa() != null && !caLV.getTenCa().isBlank())
                                ? caLV.getTenCa()
                                : (caLV == null ? caMo.getMaPhanCong() : caLV.getMaCa());
                String quay =
                        (caMo.getMaQuay() == null || caMo.getMaQuay().trim().isEmpty())
                                ? "Không giữ két"
                                : caMo.getMaQuay().trim();
                lblTrangThaiCa.setText("Đang trực: " + tenCa + " · " + quay);
                lblTrangThaiCa.setBackground(GiaoDien.PRIMARY_SOFT);
                lblTrangThaiCa.setForeground(GiaoDien.PRIMARY_DARK);
            } else {
                lblTrangThaiCa.setText("Chưa có ca đang mở");
                lblTrangThaiCa.setBackground(GiaoDien.DISABLED);
                lblTrangThaiCa.setForeground(GiaoDien.MUTED);
            }
        } catch (Exception ex) {
            lblTrangThaiCa.setText("Ca trực: —");
        }
    }

    private JPanel taoThanhTrangThai() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(GiaoDien.SURFACE);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, GiaoDien.BORDER),
                        BorderFactory.createEmptyBorder(5, 20, 5, 20)));
        lblKetNoi.setFont(GiaoDien.phong(Font.PLAIN, 12));
        JLabel goiY = new JLabel("F1: Trợ giúp · Shift+F1: phím tắt");
        goiY.setFont(GiaoDien.phong(Font.PLAIN, 12));
        goiY.setForeground(GiaoDien.MUTED);
        p.add(lblKetNoi, BorderLayout.WEST);
        p.add(goiY, BorderLayout.EAST);
        capNhatTrangThai();
        return p;
    }

    private void capNhatTrangThai() {
        boolean noi;
        try {
            noi = ConnectDB.con != null && !ConnectDB.con.isClosed();
        } catch (SQLException e) {
            noi = false;
        }
        lblKetNoi.setText(noi ? "●  Đã kết nối SQL Server" : "●  Chưa kết nối SQL Server");
        lblKetNoi.setForeground(noi ? GiaoDien.SUCCESS : GiaoDien.ERROR);
        lblGio.setText(
                LocalDateTime.now()
                        .format(
                                DateTimeFormatter.ofPattern(
                                        "EEEE, dd/MM/yyyy · HH:mm", new Locale("vi", "VN"))));
        if ("BAN_HANG".equals(tk.getQuyen())) {
            capNhatNhanCaHienTai();
        }
    }

    private void batDongHo() {
        dongHo = new javax.swing.Timer(15000, e -> capNhatTrangThai());
        dongHo.start();
    }

    // ===== Trang chào =====
    private JPanel taoTrangChao() {
        return "ADMIN".equals(tk.getQuyen())
                ? new DashboardQuanLy_GUI(tk, this)
                : new DashboardNhanVien_GUI(tk, this);
    }

    private void lamMoiDashboard() {
        JPanel p = timTrang("Chào");
        if (p instanceof DashboardQuanLy_GUI) ((DashboardQuanLy_GUI) p).taiDuLieu();
        if (p instanceof DashboardNhanVien_GUI) ((DashboardNhanVien_GUI) p).taiDuLieu();
    }

    // ===== Phím tắt =====
    private void ganPhimTat() {
        boolean admin = "ADMIN".equals(tk.getQuyen());
        String[][][] danhSachNhom =
                admin
                        ? new String[][][] {
                            NHOM_ADMIN_HANG_VA_KHO, NHOM_ADMIN_VAN_HANH_CA, NHOM_ADMIN_QUAN_TRI
                        }
                        : new String[][][] {NHOM_NV_CA_VA_BAN_HANG, NHOM_NV_KHACH_VA_NGHIEP_VU};
        for (String[][] nhom : danhSachNhom) {
            for (String[] a : nhom) {
                String ten = a[0];
                GiaoDien.phimTat(getRootPane(), a[2], () -> moMan(ten));
            }
        }
        GiaoDien.phimTat(getRootPane(), "ctrl L", () -> moMan("Đăng xuất"));
        GiaoDien.phimTat(getRootPane(), "ctrl shift P", () -> moMan("Đổi mật khẩu"));
        GiaoDien.phimTat(getRootPane(), "F1", () -> moMan("Trợ giúp"));
        GiaoDien.phimTat(getRootPane(), "shift F1", () -> hienPhimTat());
        GiaoDien.phimTat(getRootPane(), "alt HOME", () -> moMan("Chào"));
    }

    private void hienPhimTat() {
        JTextArea t =
                new JTextArea(
                        GiaoDien.lietKe(
                                "CHUYỂN MÀN HÌNH THEO VAI TRÒ",
                                "  Nhân viên (BAN_HANG):",
                                "    Ctrl+8 Ca hiện tại          Ctrl+1 Bán hàng POS     Ctrl+2"
                                        + " Hóa đơn",
                                "    Ctrl+F2 Tra cứu tư vấn      Ctrl+4 Khách hàng",
                                "    Ctrl+3 Đổi trả              Ctrl+6 Phiếu nhập       Alt+L"
                                        + " Lịch sử ca & Log",
                                "  Quản lý (ADMIN):",
                                "    Ctrl+5 Sản phẩm             Ctrl+6 Phiếu nhập       Ctrl+3"
                                        + " Đổi trả",
                                "    Ctrl+7 Khuyến mãi           Ctrl+F2 Tra cứu tư vấn",
                                "    Ctrl+8 Phân công ca         Ctrl+9 Danh mục ca      Alt+L"
                                        + " Lịch sử ca & Log",
                                "    Ctrl+0 Nhân viên/tài khoản  Ctrl+B Báo cáo          Ctrl+G"
                                        + " Sao lưu/thiết lập",
                                "  Chung:",
                                "    Alt+Home Dashboard          Ctrl+L Đăng xuất"
                                        + "        Ctrl+Shift+P Đổi mật khẩu",
                                "",
                                "TRONG MÀN HÌNH DANH MỤC",
                                "  Ctrl+N Tạo mới   Ctrl+S Lưu   Ctrl+D Xóa   F5 Tải lại   Ctrl+F"
                                        + " Ô tìm kiếm",
                                "",
                                "BÁN HÀNG POS",
                                "  F2 Tìm sản phẩm   F8 Lưu đơn   F9 / Ctrl+Enter Thanh toán",
                                "",
                                "Rê chuột lên nút để xem phím tắt tương ứng."));
        t.setEditable(false);
        t.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        t.setBackground(GiaoDien.SURFACE);
        t.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JOptionPane.showMessageDialog(this, t, "Phím tắt", JOptionPane.PLAIN_MESSAGE);
    }

    // ===== Sao lưu tự động =====
    private void batBackup() {
        int n = docSoThietLap("backup.minutes", 0);
        if (n <= 0 || n > 10080 || !"ADMIN".equals(tk.getQuyen())) return;
        backup =
                new javax.swing.Timer(
                        n * 60000,
                        e -> {
                            try {
                                if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                                    ConnectDB.getInstance().connect();
                                }
                                String file = docThietLap("backup.file", "");
                                if (file.isEmpty()) return;
                                String ten =
                                        file.replaceFirst("\\.bak$", "")
                                                + "_"
                                                + LocalDateTime.now()
                                                        .format(
                                                                DateTimeFormatter.ofPattern(
                                                                        "yyyyMMdd_HHmmss"))
                                                + ".bak";
                                new SaoLuu_BUS().saoLuu(ten, tk);
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                System.err.println("Sao lưu tự động thất bại: " + ex.getMessage());
                            }
                        });
        backup.start();
    }

    private void dungBackup() {
        if (backup != null) backup.stop();
    }

    // ===== Điều hướng & Khởi tạo trang =====
    private BanHang_GUI pos() {
        if (pos == null) {
            pos = new BanHang_GUI(tk);
            dangKyTrang("Bán hàng POS", pos);
            noiDung.add(pos, "Bán hàng POS");
        }
        return pos;
    }

    private JPanel timTrang(String ten) {
        for (Object[] dong : panels) {
            if (ten.equals(dong[0])) return (JPanel) dong[1];
        }
        return null;
    }

    private void dangKyTrang(String ten, JPanel trang) {
        for (Object[] dong : panels) {
            if (ten.equals(dong[0])) {
                dong[1] = trang;
                return;
            }
        }
        panels.add(new Object[] {ten, trang});
    }

    private void danhDauMenu(String hienTai, String tieuDe) {
        for (Object[] dong : menu) {
            GiaoDien.NutMenu nut = (GiaoDien.NutMenu) dong[1];
            nut.datHoatDong(dong[0].equals(hienTai));
        }
        lblTrang.setText(tieuDe);
    }

    private JPanel taoTrang(String ten) {
        switch (ten) {
            case "Trợ giúp":
                return new TroGiup_GUI(tk);
            case "Ca hiện tại":
                return new CaHienTai_GUI(tk, this);
            case "Bán hàng POS":
                return pos();
            case "Tra cứu tư vấn":
                return new TraCuuTuVan_GUI(tk, this);
            case "Hóa đơn":
                return new HoaDon_GUI(tk, "ADMIN".equals(tk.getQuyen()) ? null : pos());
            case "Sản phẩm":
                return new SanPham_GUI(tk);
            case "Khách hàng":
                return new KhachHang_GUI(tk);
            case "Khuyến mãi":
                return new ChuongTrinhKhuyenMai_GUI(tk);
            case "Phiếu nhập hàng":
                return new PhieuNhapHang_GUI(tk);
            case "Đổi trả":
                return new PhieuDoiTra_GUI(tk);
            case "Phân công ca":
            case "Ca làm việc":
                return new PhanCongCa_GUI(tk);
            case "Danh mục ca":
                return new CaLamViec_GUI(tk);
            case "Lịch sử ca & Log":
                return new LichSuCaVaLog_GUI(tk);
            case "Nhân viên / tài khoản":
                return new NhanVien_GUI(tk);
            case "Báo cáo":
                return new BaoCao_GUI(tk, this);
            case "Sao lưu / thiết lập":
                return new SaoLuu_GUI(tk);
            default:
                return null;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        moMan(e.getActionCommand());
    }

    public void moMan(String s) {
        try {
            if ("Đăng xuất".equals(s)) {
                if (xacNhan(this, "Đăng xuất? Giỏ chưa lưu sẽ mất.")) {
                    ghiLogDangXuatAnToan("Người dùng đăng xuất");
                    thucHienThoatVeDangNhap();
                }
                return;
            }
            if ("Đổi mật khẩu".equals(s)) {
                hienHopThoaiDoiMatKhau();
                return;
            }
            if ("Ca làm việc".equals(s)) {
                s = "ADMIN".equals(tk.getQuyen()) ? "Phân công ca" : "Ca hiện tại";
            }
            if (!"ADMIN".equals(tk.getQuyen()) && MAN_CHI_ADMIN.contains(s)) {
                throw new SQLException("Chức năng dành cho quản lý.");
            }
            if ("ADMIN".equals(tk.getQuyen()) && MAN_CHI_BAN_HANG.contains(s)) {
                throw new SQLException(
                        "Chức năng này chỉ dành cho nhân viên bán hàng đang trực ca.");
            }

            boolean daMo = timTrang(s) != null;
            if (!daMo) {
                JPanel p = taoTrang(s);
                if (p == null) return;
                dangKyTrang(s, p);
                noiDung.add(p, s);
            }
            ((CardLayout) noiDung.getLayout()).show(noiDung, s);
            JPanel trangHienTai = timTrang(s);
            if (daMo) {
                if (trangHienTai instanceof BanHang_GUI) {
                    ((BanHang_GUI) trangHienTai).loadDanhMuc();
                } else if (trangHienTai instanceof CaHienTai_GUI) {
                    ((CaHienTai_GUI) trangHienTai).taiDuLieu();
                } else if (trangHienTai instanceof LichSuCaVaLog_GUI) {
                    ((LichSuCaVaLog_GUI) trangHienTai).taiDuLieu();
                } else if (trangHienTai instanceof PhanCongCa_GUI) {
                    ((PhanCongCa_GUI) trangHienTai).taiDuLieu();
                } else if (trangHienTai instanceof TraCuuTuVan_GUI) {
                    ((TraCuuTuVan_GUI) trangHienTai).taiDuLieu();
                } else if (trangHienTai instanceof HoaDon_GUI) {
                    ((HoaDon_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof SanPham_GUI) {
                    ((SanPham_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof ChuongTrinhKhuyenMai_GUI) {
                    ((ChuongTrinhKhuyenMai_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof BaoCao_GUI) {
                    ((BaoCao_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof KhachHang_GUI) {
                    ((KhachHang_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof PhieuNhapHang_GUI) {
                    ((PhieuNhapHang_GUI) trangHienTai).loadDataToTable();
                } else if (trangHienTai instanceof PhieuDoiTra_GUI) {
                    ((PhieuDoiTra_GUI) trangHienTai).loadDataToTable();
                }
            }
            danhDauMenu(
                    s,
                    "Chào".equals(s)
                            ? ("ADMIN".equals(tk.getQuyen())
                                    ? "Dashboard · Quản lý"
                                    : "Dashboard · Nhân viên")
                            : s);
            if ("Chào".equals(s)) lamMoiDashboard();
            if ("BAN_HANG".equals(tk.getQuyen())) capNhatNhanCaHienTai();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Lỗi SQL:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    /** Đăng xuất tự động ngay sau khi nhân viên hoàn tất kết ca. */
    public void dangXuatSauKetCa() {
        ghiLogDangXuatAnToan("Đăng xuất sau khi kết ca");
        thucHienThoatVeDangNhap();
    }

    private void thucHienThoatVeDangNhap() {
        dungBackup();
        if (dongHo != null) dongHo.stop();
        if (lamMoi != null) lamMoi.stop();
        try {
            if (ConnectDB.con != null && !ConnectDB.con.isClosed()) {
                ConnectDB.con.close();
            }
        } catch (SQLException ignore) {
        }
        dispose();
        new DangNhap_GUI().setVisible(true);
    }

    private void ghiLogDangXuatAnToan(String chiTiet) {
        try {
            if (tk == null || tk.getTenDangNhap() == null) return;
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            String maCaDangMoNeuCo = null;
            if ("BAN_HANG".equals(tk.getQuyen()) && tk.getNhanVien() != null) {
                try {
                    PhanCongCa caMo =
                            new PhanCongCa_BUS()
                                    .timCaDangMoCuaNhanVien(tk.getNhanVien().getMaNhanVien());
                    if (caMo != null) {
                        maCaDangMoNeuCo = caMo.getMaPhanCong();
                    }
                } catch (Exception ignore) {
                }
            }
            new NhatKyHeThong_BUS()
                    .ghiLog(
                            tk.getTenDangNhap(),
                            maCaDangMoNeuCo,
                            "Đăng xuất",
                            chiTiet == null ? "Người dùng đăng xuất" : chiTiet);
        } catch (Exception ignore) {
            // Bọc try/catch an toàn để không bao giờ kẹt đăng xuất hoặc thoát ứng dụng.
        }
    }

    private void hienHopThoaiDoiMatKhau() {
        JDialog dlg =
                new JDialog(this, "Đổi mật khẩu tài khoản", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(GiaoDien.SURFACE);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblTieuDe =
                GiaoDien.nhan(
                        "Đổi mật khẩu — " + tk.getTenDangNhap(), 17, true, GiaoDien.PRIMARY_DARK);
        root.add(lblTieuDe, BorderLayout.NORTH);

        JPasswordField txtHienTai = new JPasswordField(20);
        JPasswordField txtMoi = new JPasswordField(20);
        JPasswordField txtXacNhan = new JPasswordField(20);
        char echoCu = txtHienTai.getEchoChar();
        JCheckBox chkHien = new JCheckBox("Hiện mật khẩu");
        chkHien.addActionListener(
                ev -> {
                    char c = chkHien.isSelected() ? (char) 0 : echoCu;
                    txtHienTai.setEchoChar(c);
                    txtMoi.setEchoChar(c);
                    txtXacNhan.setEchoChar(c);
                });

        JPanel form =
                GiaoDien.doc(
                        GiaoDien.form(
                                1,
                                "Mật khẩu hiện tại",
                                txtHienTai,
                                "Mật khẩu mới (từ 6 đến 128 ký tự)",
                                txtMoi,
                                "Xác nhận mật khẩu mới",
                                txtXacNhan),
                        chkHien);
        GiaoDien.trangTri(form);
        root.add(form, BorderLayout.CENTER);

        JButton btnLuu = GiaoDien.nutChinh("Lưu mật khẩu mới");
        JButton btnHuy = GiaoDien.nut("Hủy");

        ActionListener xuLyLuu =
                ev -> {
                    String cu = new String(txtHienTai.getPassword());
                    String moi = new String(txtMoi.getPassword());
                    String xn = new String(txtXacNhan.getPassword());
                    if (cu.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Vui lòng nhập mật khẩu hiện tại!",
                                "Chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                        txtHienTai.requestFocusInWindow();
                        return;
                    }
                    if (moi.length() < 6 || moi.length() > 128) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Mật khẩu mới phải từ 6 đến 128 ký tự!",
                                "Chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                        txtMoi.requestFocusInWindow();
                        return;
                    }
                    if (moi.equals(cu)) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Mật khẩu mới phải khác mật khẩu hiện tại!",
                                "Chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                        txtMoi.requestFocusInWindow();
                        return;
                    }
                    if (!moi.equals(xn)) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Xác nhận mật khẩu mới không khớp!",
                                "Chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                        txtXacNhan.requestFocusInWindow();
                        return;
                    }
                    try {
                        if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                            ConnectDB.getInstance().connect();
                        }
                        new TaiKhoan_BUS()
                                .doiMatKhauLanDauHoacTuDoi(tk.getTenDangNhap(), cu, moi);
                        tk.setMatKhau(moi);
                        tk.setLanDauDangNhap(false);
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Đã đổi mật khẩu thành công!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE);
                        dlg.dispose();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Không thể đổi mật khẩu:\n" + ex.getMessage(),
                                "Lỗi SQL",
                                JOptionPane.ERROR_MESSAGE);
                    }
                };

        btnLuu.addActionListener(xuLyLuu);
        txtXacNhan.addActionListener(xuLyLuu);
        txtHienTai.addActionListener(ev -> txtMoi.requestFocusInWindow());
        txtMoi.addActionListener(ev -> txtXacNhan.requestFocusInWindow());
        btnHuy.addActionListener(ev -> dlg.dispose());

        JPanel chan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        chan.setOpaque(false);
        chan.add(btnHuy);
        chan.add(btnLuu);
        root.add(chan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnLuu);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(440, dlg.getWidth()), Math.max(340, dlg.getHeight())));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    /** Đẩy sản phẩm (kèm serial nếu có) từ màn Tra cứu tư vấn sang giỏ Bán hàng POS. */
    public void daySanPhamSangPOS(SanPham sp, String soSerial) {
        if ("ADMIN".equals(tk.getQuyen())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chức năng Bán hàng POS chỉ dành cho nhân viên bán hàng đang trực ca.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        moMan("Bán hàng POS");
        try {
            pos().themTuTraCuu(sp, soSerial);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Không thể thêm vào giỏ POS",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    /** Mở đúng công việc đang được chọn ở dashboard. Không tự duyệt hay ghi giao dịch. */
    public void moCongViec(String loai, String ma) throws Exception {
        if ("Hóa đơn".equals(loai)) {
            if ("ADMIN".equals(tk.getQuyen())) {
                moMan("Hóa đơn");
            } else {
                pos().moHoaDon(ma);
                moMan("Bán hàng POS");
            }
        } else if ("Nhập hàng".equals(loai)) {
            moMan("Phiếu nhập hàng");
            JPanel p = timTrang("Phiếu nhập hàng");
            if (p instanceof PhieuNhapHang_GUI) ((PhieuNhapHang_GUI) p).chonPhieu(ma);
        } else if ("Đổi trả".equals(loai)) {
            moMan("Đổi trả");
            JPanel p = timTrang("Đổi trả");
            if (p instanceof PhieuDoiTra_GUI) ((PhieuDoiTra_GUI) p).chonPhieu(ma);
        } else if ("Sản phẩm".equals(loai)) {
            if ("ADMIN".equals(tk.getQuyen())) {
                moMan("Sản phẩm");
                JPanel p = timTrang("Sản phẩm");
                if (p instanceof SanPham_GUI) ((SanPham_GUI) p).chonSanPham(ma);
            } else {
                moMan("Tra cứu tư vấn");
                JPanel p = timTrang("Tra cứu tư vấn");
                if (p instanceof TraCuuTuVan_GUI && ma != null) {
                    ((TraCuuTuVan_GUI) p).chonSanPham(ma);
                }
            }
        } else if ("Mở ca".equals(loai) || "Ca làm việc".equals(loai)) {
            if ("ADMIN".equals(tk.getQuyen())) {
                moMan("Phân công ca");
                JPanel p = timTrang("Phân công ca");
                if (p instanceof PhanCongCa_GUI && ma != null && !ma.isEmpty()) {
                    ((PhanCongCa_GUI) p).chonPhanCong(ma);
                }
            } else {
                moMan("Ca hiện tại");
                JPanel p = timTrang("Ca hiện tại");
                if (p instanceof CaHienTai_GUI) {
                    ((CaHienTai_GUI) p).taiDuLieu();
                }
            }
        }
    }

    private void thongBaoLoi(Component c, Exception e) {
        JOptionPane.showMessageDialog(
                c, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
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

    private static int docSoThietLap(String key, int macDinh) {
        try {
            return Integer.parseInt(docThietLap(key, ""));
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }

    @Override
    public void dispose() {
        dungBackup();
        if (dongHo != null) dongHo.stop();
        if (lamMoi != null) lamMoi.stop();
        super.dispose();
    }
}
