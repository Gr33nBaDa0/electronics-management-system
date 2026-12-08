package gui;

import bus.HoaDon_BUS;
import bus.NhatKyHeThong_BUS;
import bus.PhanCongCa_BUS;
import bus.PhieuDoiTra_BUS;
import bus.SaoLuu_BUS;
import bus.TaiKhoan_BUS;

import entity.CaLamViec;
import entity.PhanCongCa;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class DangNhap_GUI extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color MAU_CHINH = GiaoDien.PRIMARY;
    private static final Color MAU_NUT_HOVER = GiaoDien.PRIMARY_DARK;
    private static final Color MAU_NEN_TRAI = GiaoDien.PRIMARY_SOFT;
    private static final Color MAU_NEN_PHAI = GiaoDien.SURFACE;
    private static final Color MAU_O_NHAP = Color.WHITE;
    private static final Color MAU_CHU = GiaoDien.TEXT;
    private static final Color MAU_CHU_PHU = GiaoDien.MUTED;
    private static final Color MAU_CHU_TREN_NUT = Color.WHITE;
    private static final Color MAU_VIEN = GiaoDien.BORDER;
    private static final Color MAU_BOI_DEN = GiaoDien.SELECT;
    private static final Color MAU_LOI = GiaoDien.ERROR;

    private static final Font FONT_THUONG_HIEU = GiaoDien.phong(Font.BOLD, 36);
    private static final Font FONT_TIEU_DE = GiaoDien.phong(Font.BOLD, 28);
    private static final Font FONT_NOI_DUNG = GiaoDien.phong(Font.PLAIN, 15);
    private static final Font FONT_NHAN = GiaoDien.phong(Font.BOLD, 14);
    private static final Font FONT_O_NHAP = GiaoDien.phong(Font.PLAIN, 16);
    private static final Font FONT_NUT = GiaoDien.phong(Font.BOLD, 16);
    private static final Font FONT_CHU_NHO = GiaoDien.phong(Font.PLAIN, 12);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPass;
    private JButton btnLogin;
    private JLabel lblStatus;
    private char kyTuAnMatKhau;

    public DangNhap_GUI() {
        GiaoDien.apDung();
        setTitle("GreenSmart - Đăng nhập");
        java.awt.Image iconApp = GiaoDien.logoImage(64);
        if (iconApp != null) {
            setIconImage(iconApp);
        }
        setSize(1100, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 0, 0));

        // Cột trái: hero thương hiệu trên nền xanh rừng chuyển sắc.
        JPanel leftPanel =
                new JPanel(new GridBagLayout()) {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        GradientPaint gp =
                                new GradientPaint(
                                        0,
                                        0,
                                        new Color(0x103815),
                                        getWidth(),
                                        getHeight(),
                                        new Color(0x2E7D32));
                        g.setPaint(gp);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(new Color(255, 255, 255, 14));
                        g.fillOval(-70, -60, 260, 260);
                        g.fillOval(getWidth() - 180, getHeight() - 180, 280, 280);
                        g.dispose();
                    }
                };
        leftPanel.setOpaque(false);
        leftPanel.setBorder(new EmptyBorder(36, 34, 36, 34));
        GridBagConstraints trai = new GridBagConstraints();
        trai.gridx = 0;
        trai.gridy = 0;
        trai.anchor = GridBagConstraints.CENTER;

        JPanel khungLogo =
                new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(new Color(0, 0, 0, 36));
                        g.fillRoundRect(4, 6, getWidth() - 8, getHeight() - 8, 28, 28);
                        g.setColor(Color.WHITE);
                        g.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 26, 26);
                        g.dispose();
                    }
                };
        khungLogo.setOpaque(false);
        khungLogo.setPreferredSize(new Dimension(212, 212));
        khungLogo.setBorder(new EmptyBorder(14, 14, 18, 18));
        JLabel lblLogo = new JLabel(GiaoDien.logo(168), SwingConstants.CENTER);
        khungLogo.add(lblLogo, BorderLayout.CENTER);
        leftPanel.add(khungLogo, trai);

        JLabel lblThuongHieu = new JLabel("GREENSMART", SwingConstants.CENTER);
        lblThuongHieu.setFont(FONT_THUONG_HIEU);
        lblThuongHieu.setForeground(Color.WHITE);
        trai.gridy = 1;
        trai.insets = new Insets(18, 0, 8, 0);
        leftPanel.add(lblThuongHieu, trai);

        JPanel vachVang =
                new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(GiaoDien.ACCENT);
                        g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                        g.dispose();
                    }
                };
        vachVang.setOpaque(false);
        vachVang.setPreferredSize(new Dimension(64, 4));
        trai.gridy = 2;
        trai.insets = new Insets(0, 0, 10, 0);
        leftPanel.add(vachVang, trai);

        JLabel lblMoTa =
                new JLabel("HỆ THỐNG QUẢN LÝ SIÊU THỊ ĐIỆN MÁY", SwingConstants.CENTER);
        lblMoTa.setFont(GiaoDien.phong(Font.BOLD, 12));
        lblMoTa.setForeground(new Color(0xD1FAE5));
        trai.gridy = 3;
        trai.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(lblMoTa, trai);

        // Cột phải: form đăng nhập sạch thoáng. GridBagLayout giữ các ô cùng chiều rộng.
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(MAU_NEN_PHAI);
        rightPanel.setBorder(new EmptyBorder(40, 56, 40, 56));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.LINE_START;

        JLabel lblTitle = new JLabel("Chào mừng trở lại!");
        lblTitle.setFont(FONT_TIEU_DE);
        lblTitle.setForeground(GiaoDien.PRIMARY_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(lblTitle, gbc);

        JLabel lblSubtitle = new JLabel("Đăng nhập bằng tài khoản được cấp để bắt đầu ca làm việc");
        lblSubtitle.setFont(FONT_NOI_DUNG);
        lblSubtitle.setForeground(MAU_CHU_PHU);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 28, 0);
        rightPanel.add(lblSubtitle, gbc);

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(FONT_NHAN);
        lblUser.setForeground(MAU_CHU);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 7, 0);
        rightPanel.add(lblUser, gbc);

        txtUsername = new JTextField();
        txtUsername.setFont(FONT_O_NHAP);
        txtUsername.setBackground(MAU_O_NHAP);
        txtUsername.setForeground(MAU_CHU);
        txtUsername.setCaretColor(MAU_CHINH);
        txtUsername.setSelectionColor(MAU_BOI_DEN);
        txtUsername.setSelectedTextColor(MAU_CHU);
        txtUsername.setBorder(taoVienNhap(MAU_VIEN));
        txtUsername.setPreferredSize(new Dimension(0, 50));
        lblUser.setLabelFor(txtUsername);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(FONT_NHAN);
        lblPass.setForeground(MAU_CHU);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 7, 0);
        rightPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField();
        txtPassword.setFont(FONT_O_NHAP);
        txtPassword.setBackground(MAU_O_NHAP);
        txtPassword.setForeground(MAU_CHU);
        txtPassword.setCaretColor(MAU_CHINH);
        txtPassword.setSelectionColor(MAU_BOI_DEN);
        txtPassword.setSelectedTextColor(MAU_CHU);
        txtPassword.setBorder(taoVienNhap(MAU_VIEN));
        txtPassword.setPreferredSize(new Dimension(0, 50));
        kyTuAnMatKhau = txtPassword.getEchoChar();
        lblPass.setLabelFor(txtPassword);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        rightPanel.add(txtPassword, gbc);

        chkShowPass = new JCheckBox("Hiện mật khẩu");
        chkShowPass.setOpaque(false);
        chkShowPass.setForeground(MAU_CHU_PHU);
        chkShowPass.setFont(FONT_NOI_DUNG);
        chkShowPass.setFocusPainted(false);
        chkShowPass.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 22, 0);
        rightPanel.add(chkShowPass, gbc);

        btnLogin =
                new JButton("ĐĂNG NHẬP") {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setRenderingHint(
                                RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        Color nen =
                                !isEnabled()
                                        ? GiaoDien.DISABLED
                                        : getModel().isPressed()
                                                ? new Color(0x103815)
                                                : getModel().isRollover()
                                                        ? MAU_NUT_HOVER
                                                        : MAU_CHINH;
                        g.setColor(nen);
                        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                        g.setFont(getFont());
                        g.setColor(isEnabled() ? MAU_CHU_TREN_NUT : MAU_CHU_PHU);
                        java.awt.FontMetrics fm = g.getFontMetrics();
                        g.drawString(
                                getText(),
                                (getWidth() - fm.stringWidth(getText())) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g.dispose();
                    }
                };
        btnLogin.setFont(FONT_NUT);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setOpaque(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 52));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 12, 0);
        rightPanel.add(btnLogin, gbc);

        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(FONT_CHU_NHO);
        lblStatus.setForeground(MAU_CHU_PHU);
        lblStatus.setPreferredSize(new Dimension(0, 24));
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(lblStatus, gbc);

        JLabel lblMeo =
                new JLabel(
                        "Mẹo: Nhấn phím Enter để chuyển nhanh ô và đăng nhập",
                        SwingConstants.CENTER);
        lblMeo.setFont(FONT_CHU_NHO);
        lblMeo.setForeground(MAU_CHU_PHU);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(lblMeo, gbc);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        setContentPane(mainPanel);

        chkShowPass.addActionListener(this);
        btnLogin.addActionListener(this);
        txtUsername.addActionListener(this);
        txtPassword.addActionListener(this);
        getRootPane().setDefaultButton(btnLogin);

        FocusAdapter doiVien =
                new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        JTextField o = (JTextField) e.getSource();
                        o.setBackground(GiaoDien.FOCUS_BG);
                        o.setBorder(taoVienNhap(MAU_CHINH, true));
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        JTextField o = (JTextField) e.getSource();
                        o.setBackground(MAU_O_NHAP);
                        o.setBorder(taoVienNhap(MAU_VIEN, false));
                    }
                };
        txtUsername.addFocusListener(doiVien);
        txtPassword.addFocusListener(doiVien);
        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowOpened(WindowEvent e) {
                        txtUsername.requestFocusInWindow();
                    }
                });

        try {
            SaoLuu_BUS.ketNoiCSDL();
            lblStatus.setForeground(MAU_CHINH);
            lblStatus.setText("Kết nối dữ liệu thành công.");
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setForeground(MAU_LOI);
            lblStatus.setText("Chưa kết nối dữ liệu. Bấm Đăng nhập để thử lại.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o.equals(chkShowPass)) {
            txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : kyTuAnMatKhau);
        } else if (o.equals(btnLogin) || o.equals(txtPassword)) {
            xulyDangNhap();
        } else if (o.equals(txtUsername)) {
            txtPassword.requestFocusInWindow();
        }
    }

    private void xulyDangNhap() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập tài khoản và mật khẩu!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            if (user.isEmpty()) txtUsername.requestFocusInWindow();
            else txtPassword.requestFocusInWindow();
            return;
        }

        btnLogin.setEnabled(false);
        try {
            if (!SaoLuu_BUS.daKetNoiCSDL()) {
                SaoLuu_BUS.ketNoiCSDL();
            }
            TaiKhoan_BUS tkBus = new TaiKhoan_BUS();
            TaiKhoan tk = tkBus.kiemTraDangNhap(user, pass);
            if (tk == null) {
                lblStatus.setForeground(MAU_LOI);
                lblStatus.setText("Tài khoản hoặc mật khẩu không chính xác.");
                JOptionPane.showMessageDialog(
                        this,
                        "Tài khoản hoặc mật khẩu không chính xác!",
                        "Lỗi đăng nhập",
                        JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }

            // 1. Đổi mật khẩu bắt buộc khi đăng nhập lần đầu (hoặc sau khi Admin cấp lại)
            if (tk.isLanDauDangNhap()) {
                boolean daDoi = hienHopThoaiDoiMatKhauLanDau(tk, pass, tkBus);
                if (!daDoi) {
                    lblStatus.setForeground(MAU_LOI);
                    lblStatus.setText("Cần đổi mật khẩu lần đầu trước khi sử dụng hệ thống.");
                    return;
                }
            }

            NhatKyHeThong_BUS logBus = new NhatKyHeThong_BUS();

            // 2. Tài khoản ADMIN: ghi log và vào thẳng MainFrame
            if ("ADMIN".equals(tk.getQuyen())) {
                logBus.ghiLog(
                        tk.getTenDangNhap(),
                        null,
                        "Đăng nhập",
                        "Quản lý " + tk.getNhanVien().getHoTen() + " đăng nhập hệ thống");
                new MainFrame(tk).setVisible(true);
                dispose();
                return;
            }

            // 3. Tài khoản BAN_HANG: bắt buộc kiểm tra ca làm việc và quầy thu ngân
            if ("BAN_HANG".equals(tk.getQuyen())) {
                String maNV = tk.getNhanVien().getMaNhanVien();
                PhanCongCa_BUS pcBus = new PhanCongCa_BUS();
                LocalDate homNay = LocalDate.now();

                // Kiểm tra các ca đang mở (xử lý dứt điểm ca cũ quên đóng từ ngày trước nếu có)
                PhanCongCa caDangMo = pcBus.timCaDangMoCuaNhanVien(maNV);
                while (caDangMo != null
                        && caDangMo.getNgay() != null
                        && caDangMo.getNgay().isBefore(homNay)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Bạn còn ca làm việc từ ngày "
                                    + GiaoDien.ngayVN(caDangMo.getNgay())
                                    + " ("
                                    + caDangMo.getMaPhanCong()
                                    + ") chưa kết ca!\n"
                                    + "Vui lòng kiểm đếm tiền mặt cuối ca để đóng ca cũ"
                                    + " trước khi làm việc hôm nay.",
                            "Cảnh báo ca cũ chưa đóng",
                            JOptionPane.WARNING_MESSAGE);
                    // Xử lý vướng đơn nháp hoặc phiếu hoàn tiền chờ đối soát chi trong ca cũ (tránh kẹt đăng nhập)
                    int soDonNhapCu = pcBus.demDonNhapTrongCa(caDangMo.getMaPhanCong());
                    if (soDonNhapCu > 0) {
                        int chonHuy =
                                JOptionPane.showConfirmDialog(
                                        this,
                                        "Ca cũ ("
                                                + caDangMo.getMaPhanCong()
                                                + ") còn "
                                                + soDonNhapCu
                                                + " hóa đơn nháp chưa thanh toán.\n"
                                                + "Hủy toàn bộ đơn nháp của ca cũ để tiếp tục đóng ca?",
                                        "Xử lý đơn nháp ca cũ",
                                        JOptionPane.YES_NO_OPTION,
                                        JOptionPane.WARNING_MESSAGE);
                        if (chonHuy != JOptionPane.YES_OPTION) {
                            lblStatus.setForeground(MAU_LOI);
                            lblStatus.setText("Ca cũ còn đơn nháp chưa hủy nên chưa thể đóng ca.");
                            return;
                        }
                        new HoaDon_BUS().huyTatCaDonNhapTrongCa(caDangMo.getMaPhanCong(), tk);
                    }
                    java.util.List<String> dsChoChi =
                            pcBus.layPhieuChoDoiSoatChiTrongCa(caDangMo.getMaPhanCong());
                    if (!dsChoChi.isEmpty()) {
                        int chonDoiSoat =
                                JOptionPane.showConfirmDialog(
                                        this,
                                        "Ca cũ ("
                                                + caDangMo.getMaPhanCong()
                                                + ") còn "
                                                + dsChoChi.size()
                                                + " phiếu đổi trả chờ xác nhận đã chi tiền: "
                                                + String.join(", ", dsChoChi)
                                                + ".\nBạn xác nhận khách đã nhận tiền hoàn cho các phiếu này để tiếp tục đóng ca?",
                                        "Đối soát khoản chi ca cũ",
                                        JOptionPane.YES_NO_OPTION,
                                        JOptionPane.WARNING_MESSAGE);
                        if (chonDoiSoat != JOptionPane.YES_OPTION) {
                            lblStatus.setForeground(MAU_LOI);
                            lblStatus.setText(
                                    "Ca cũ còn phiếu chờ đối soát chi nên chưa thể đóng ca.");
                            return;
                        }
                        PhieuDoiTra_BUS dtBus = new PhieuDoiTra_BUS();
                        for (int idx = 0; idx < dsChoChi.size(); idx++) {
                            dtBus.xacNhanDaChi(dsChoChi.get(idx), tk);
                        }
                    }
                    double tienLyThuyetCu = pcBus.tienLyThuyet(caDangMo.getMaPhanCong(), tk);
                    StringBuilder giaiTrinhCu = new StringBuilder();
                    int[] soToCuoiCaCu = !caDangMo.coGiuKet() ? new int[PhanCongCa.MENH_GIA.length] :
                            hienHopThoaiKiemDemMenhGia(
                                    this,
                                    "Kiểm đếm tiền mặt – Đóng ca cũ ngày "
                                            + GiaoDien.ngayVN(caDangMo.getNgay()),
                                    taoThongTinCa(caDangMo, tk),
                                    Double.valueOf(tienLyThuyetCu),
                                    giaiTrinhCu);
                    if (soToCuoiCaCu == null) {
                        lblStatus.setForeground(MAU_LOI);
                        lblStatus.setText(
                                "Bắt buộc đóng ca cũ ngày "
                                        + GiaoDien.ngayVN(caDangMo.getNgay())
                                        + " trước khi vào làm việc!");
                        return;
                    }
                    pcBus.dongCaVoiMenhGia(
                            caDangMo.getMaPhanCong(),
                            soToCuoiCaCu,
                            giaiTrinhCu.toString(),
                            tk);
                    JOptionPane.showMessageDialog(
                            this,
                            "Đã đối soát và đóng ca cũ ("
                                    + caDangMo.getMaPhanCong()
                                    + ") thành công!",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE);
                    caDangMo = pcBus.timCaDangMoCuaNhanVien(maNV);
                }

                // Nếu đã có ca Đang mở của hôm nay -> ghi log và vào thẳng MainFrame
                if (caDangMo != null) {
                    logBus.ghiLog(
                            tk.getTenDangNhap(),
                            caDangMo.getMaPhanCong(),
                            "Đăng nhập vào ca",
                            "Đăng nhập vào ca đang mở tại " + tenQuayHienThi(caDangMo.getMaQuay()));
                    new MainFrame(tk).setVisible(true);
                    dispose();
                    return;
                }

                // Chưa có ca mở -> tìm ca được phân công hôm nay
                PhanCongCa caHomNay = pcBus.timCaHomNayDeDangNhap(maNV, homNay);
                if (caHomNay == null) {
                    lblStatus.setForeground(MAU_LOI);
                    lblStatus.setText("Hôm nay bạn không có ca làm việc.");
                    JOptionPane.showMessageDialog(
                            this,
                            "Hôm nay bạn không có ca làm việc nào được phân công (hoặc các ca hôm nay đã đóng)."
                                    + " Chỉ Quản lý mới được đăng nhập khi không có ca!",
                            "Chặn đăng nhập ngoài ca",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if ("Đang mở".equals(caHomNay.getTrangThai())) {
                    logBus.ghiLog(
                            tk.getTenDangNhap(),
                            caHomNay.getMaPhanCong(),
                            "Đăng nhập vào ca",
                            "Đăng nhập vào ca đang mở tại " + tenQuayHienThi(caHomNay.getMaQuay()));
                    new MainFrame(tk).setVisible(true);
                    dispose();
                    return;
                }

                // Ca hôm nay ở trạng thái Chưa mở -> kiểm tra xung đột quầy trước khi kiểm đếm
                PhanCongCa xungDot = pcBus.kiemTraXungDotQuay(caHomNay.getMaQuay(), maNV);
                if (xungDot != null) {
                    String nvGiuKet = xungDot.getNhanVien().getMaNhanVien();
                    String tenNVGiuKet = xungDot.getNhanVien().getHoTen();
                    String moTaNV =
                            (tenNVGiuKet == null || tenNVGiuKet.isBlank())
                                    ? nvGiuKet
                                    : (nvGiuKet + " - " + tenNVGiuKet);
                    lblStatus.setForeground(MAU_LOI);
                    lblStatus.setText(
                            "Xung đột quầy "
                                    + caHomNay.getMaQuay()
                                    + ": nhân viên "
                                    + nvGiuKet
                                    + " chưa kết ca!");
                    JOptionPane.showMessageDialog(
                            this,
                            "Không thể nhận quầy "
                                    + caHomNay.getMaQuay()
                                    + "!\n"
                                    + "Quầy "
                                    + caHomNay.getMaQuay()
                                    + " đang có ca mở của nhân viên "
                                    + moTaNV
                                    + " (mã phân công: "
                                    + xungDot.getMaPhanCong()
                                    + ") chưa kết ca.\n"
                                    + "Vui lòng yêu cầu nhân viên giữ két kết ca hoặc liên hệ Quản"
                                    + " lý xử lý.",
                            "Xung đột quầy thu ngân",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Bật hộp thoại kiểm đếm 9 mệnh giá tiền đầu ca
                int[] soToDauCa = !caHomNay.coGiuKet() ? new int[PhanCongCa.MENH_GIA.length] :
                        hienHopThoaiKiemDemMenhGia(
                                this,
                                "Bắt đầu ca – Kiểm đếm tiền mặt đầu ca",
                                taoThongTinCa(caHomNay, tk),
                                null,
                                null);
                if (soToDauCa == null) {
                    lblStatus.setForeground(MAU_CHU_PHU);
                    lblStatus.setText("Đã hủy mở ca. Bấm Đăng nhập để thực hiện lại.");
                    return;
                }

                pcBus.moCaVoiMenhGia(caHomNay.getMaPhanCong(), soToDauCa, tk);
                new MainFrame(tk).setVisible(true);
                dispose();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setForeground(MAU_LOI);
            lblStatus.setText(e.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể hoàn tất đăng nhập:\n" + e.getMessage(),
                    "Thông báo lỗi",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            btnLogin.setEnabled(true);
        }
    }

    private boolean hienHopThoaiDoiMatKhauLanDau(
            TaiKhoan tk, String matKhauCu, TaiKhoan_BUS tkBus) {
        JDialog dlg =
                new JDialog(
                        this,
                        "Đổi mật khẩu lần đầu bắt buộc",
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(GiaoDien.SURFACE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel dau = new JPanel(new BorderLayout(0, 6));
        dau.setOpaque(false);
        JLabel lblTieuDe =
                GiaoDien.nhan("Thiết lập mật khẩu mới cho tài khoản", 18, true, MAU_CHINH);
        JTextArea lblGhiChu =
                GiaoDien.ghiChu(
                        "Tài khoản "
                                + tk.getTenDangNhap()
                                + " ("
                                + tk.getNhanVien().getHoTen()
                                + ") đăng nhập lần đầu hoặc vừa được cấp lại mật khẩu. "
                                + "Vui lòng đặt mật khẩu mới từ 8 đến 20 ký tự và khác mật khẩu"
                                + " tạm.");
        lblGhiChu.setPreferredSize(new Dimension(420, 44));
        dau.add(lblTieuDe, BorderLayout.NORTH);
        dau.add(lblGhiChu, BorderLayout.CENTER);
        root.add(dau, BorderLayout.NORTH);

        JPasswordField txtMoi = new JPasswordField(20);
        JPasswordField txtXacNhan = new JPasswordField(20);
        char echoMacDinh = txtMoi.getEchoChar();
        JCheckBox chkHien = new JCheckBox("Hiện mật khẩu mới");
        chkHien.addActionListener(
                ev -> {
                    char c = chkHien.isSelected() ? (char) 0 : echoMacDinh;
                    txtMoi.setEchoChar(c);
                    txtXacNhan.setEchoChar(c);
                });

        JPanel form =
                GiaoDien.doc(
                        GiaoDien.form(
                                1,
                                "Mật khẩu mới (từ 8 đến 20 ký tự)",
                                txtMoi,
                                "Xác nhận mật khẩu mới",
                                txtXacNhan),
                        chkHien);
        GiaoDien.trangTri(form);
        root.add(form, BorderLayout.CENTER);

        boolean[] ketQua = {false};
        JButton btnXacNhan = GiaoDien.nutChinh("Xác nhận đổi mật khẩu");
        JButton btnHuy = GiaoDien.nut("Hủy");

        ActionListener xuLyLuu =
                ev -> {
                    String moi = new String(txtMoi.getPassword());
                    String xn = new String(txtXacNhan.getPassword());
                    if (moi.length() < 8 || moi.length() > 20) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Mật khẩu mới phải từ 8 đến 20 ký tự!",
                                "Chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                        txtMoi.requestFocusInWindow();
                        return;
                    }
                    if (moi.equals(matKhauCu)) {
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
                        tkBus.doiMatKhauLanDauHoacTuDoi(tk, matKhauCu, moi);
                        txtPassword.setText("");
                        ketQua[0] = true;
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Đổi mật khẩu thành công!",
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

        btnXacNhan.addActionListener(xuLyLuu);
        txtXacNhan.addActionListener(xuLyLuu);
        txtMoi.addActionListener(ev -> txtXacNhan.requestFocusInWindow());
        btnHuy.addActionListener(ev -> dlg.dispose());

        JPanel chan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        chan.setOpaque(false);
        chan.add(btnHuy);
        chan.add(btnXacNhan);
        root.add(chan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnXacNhan);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(480, dlg.getWidth()), Math.max(330, dlg.getHeight())));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
        return ketQua[0];
    }

    /**
     * Hộp thoại dùng chung kiểm đếm số tờ 9 mệnh giá VNĐ (Mở ca đầu ngày & Đối soát đóng ca).
     *
     * @param parent thành phần cha để căn giữa hộp thoại
     * @param tieuDe tiêu đề hộp thoại
     * @param thongTinPhu thông tin ca làm việc, khung giờ, mã quầy
     * @param tienLyThuyetDoiSoat {@code null} khi mở ca; truyền số tiền lý thuyết khi đóng ca đối
     *     soát
     * @param outGiaiTrinh nhận nội dung giải trình khi đóng ca có chênh lệch
     * @return mảng {@code int[]} số tờ ứng với {@link PhanCongCa#MENH_GIA}, hoặc {@code null} nếu
     *     bấm Hủy
     */
    public static int[] hienHopThoaiKiemDemMenhGia(
            Component parent,
            String tieuDe,
            String thongTinPhu,
            Double tienLyThuyetDoiSoat,
            StringBuilder outGiaiTrinh) {
        GiaoDien.apDung();
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null && parent instanceof Window) {
            owner = (Window) parent;
        }
        JDialog dlg =
                new JDialog(
                        owner,
                        tieuDe == null ? "Kiểm đếm tiền mặt" : tieuDe,
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Phần đầu: Tiêu đề + Thông tin ca/khung giờ/mã quầy
        JPanel pnlDau = new JPanel(new BorderLayout(0, 8));
        pnlDau.setBackground(GiaoDien.SURFACE);
        pnlDau.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(12, 14, 12, 14)));
        JLabel lblHeader =
                GiaoDien.nhan(
                        tieuDe == null ? "Kiểm đếm tiền mặt" : tieuDe,
                        17,
                        true,
                        GiaoDien.PRIMARY_DARK);
        pnlDau.add(lblHeader, BorderLayout.NORTH);
        if (thongTinPhu != null && !thongTinPhu.trim().isEmpty()) {
            JTextArea txtInfo = new JTextArea(thongTinPhu.trim());
            txtInfo.setEditable(false);
            txtInfo.setFocusable(false);
            txtInfo.setOpaque(true);
            txtInfo.setBackground(GiaoDien.PRIMARY_SOFT);
            txtInfo.setForeground(GiaoDien.TEXT);
            txtInfo.setFont(GiaoDien.phong(Font.BOLD, 13));
            txtInfo.setLineWrap(true);
            txtInfo.setWrapStyleWord(true);
            txtInfo.setBorder(new EmptyBorder(8, 10, 8, 10));
            pnlDau.add(txtInfo, BorderLayout.CENTER);
        }
        root.add(pnlDau, BorderLayout.NORTH);

        // Bảng kiểm đếm theo mệnh giá
        int soMenhGia = PhanCongCa.MENH_GIA.length;
        JSpinner[] spinners = new JSpinner[soMenhGia];
        JLabel[] lblThanhTien = new JLabel[soMenhGia];

        JPanel pnlBang = new JPanel(new GridLayout(soMenhGia + 1, 1, 0, 0));
        pnlBang.setBackground(GiaoDien.SURFACE);
        pnlBang.setBorder(BorderFactory.createLineBorder(GiaoDien.BORDER));

        // Dòng tiêu đề cột
        JPanel dongTieuDe = taoDongMenhGia(GiaoDien.PRIMARY_SOFT, true);
        dongTieuDe.add(
                taoNhanCot("STT", SwingConstants.CENTER, true, GiaoDien.PRIMARY),
                taoRanhGioiCot(0, 0.10));
        dongTieuDe.add(
                taoNhanCot("Mệnh giá (VNĐ)", SwingConstants.RIGHT, true, GiaoDien.PRIMARY),
                taoRanhGioiCot(1, 0.28));
        dongTieuDe.add(
                taoNhanCot("Số tờ kiểm đếm", SwingConstants.CENTER, true, GiaoDien.PRIMARY),
                taoRanhGioiCot(2, 0.28));
        dongTieuDe.add(
                taoNhanCot("Thành tiền", SwingConstants.RIGHT, true, GiaoDien.PRIMARY),
                taoRanhGioiCot(3, 0.34));
        pnlBang.add(dongTieuDe);

        for (int i = 0; i < soMenhGia; i++) {
            Color nenDong = (i % 2 == 0) ? GiaoDien.SURFACE : GiaoDien.ROW_ALT;
            JPanel dong = taoDongMenhGia(nenDong, false);

            JLabel lblStt =
                    taoNhanCot(String.valueOf(i + 1), SwingConstants.CENTER, false, GiaoDien.MUTED);
            JLabel lblMenhGia =
                    taoNhanCot(
                            dinhDangTienViet(PhanCongCa.MENH_GIA[i]) + " đ",
                            SwingConstants.RIGHT,
                            true,
                            GiaoDien.TEXT);

            JSpinner sp = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
            sp.setFont(GiaoDien.phong(Font.BOLD, 14));
            sp.setPreferredSize(new Dimension(115, 32));
            JSpinner.NumberEditor editor = new JSpinner.NumberEditor(sp, "#0");
            sp.setEditor(editor);
            JFormattedTextField txtSp = editor.getTextField();
            txtSp.setHorizontalAlignment(SwingConstants.RIGHT);
            txtSp.setFont(GiaoDien.phong(Font.BOLD, 14));
            txtSp.addFocusListener(
                    new FocusAdapter() {
                        @Override
                        public void focusGained(FocusEvent e) {
                            SwingUtilities.invokeLater(() -> txtSp.selectAll());
                        }
                    });
            spinners[i] = sp;

            JPanel bocSpinner = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
            bocSpinner.setOpaque(false);
            bocSpinner.add(sp);

            JLabel lblTienDong =
                    taoNhanCot("0 đ", SwingConstants.RIGHT, true, GiaoDien.PRIMARY_DARK);
            lblThanhTien[i] = lblTienDong;

            dong.add(lblStt, taoRanhGioiCot(0, 0.10));
            dong.add(lblMenhGia, taoRanhGioiCot(1, 0.28));
            dong.add(bocSpinner, taoRanhGioiCot(2, 0.28));
            dong.add(lblTienDong, taoRanhGioiCot(3, 0.34));
            pnlBang.add(dong);
        }
        root.add(new javax.swing.JScrollPane(pnlBang), BorderLayout.CENTER);

        // Khối tổng kết & đối soát
        boolean cheDoDoiSoat = (tienLyThuyetDoiSoat != null);
        JPanel pnlChan = new JPanel(new BorderLayout(0, 10));
        pnlChan.setOpaque(false);

        JPanel pnlTongKet = new JPanel(new GridLayout(0, 2, 10, 6));
        pnlTongKet.setBackground(GiaoDien.SURFACE);
        pnlTongKet.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(10, 14, 10, 14)));

        JLabel lblTenTong =
                GiaoDien.nhan(
                        cheDoDoiSoat ? "Tổng tiền mặt thực đếm:" : "Tổng tiền đầu ca:",
                        15,
                        true,
                        GiaoDien.TEXT);
        JLabel lblGiaTriTong = GiaoDien.nhan("0 đ", 19, true, GiaoDien.PRIMARY);
        lblGiaTriTong.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlTongKet.add(lblTenTong);
        pnlTongKet.add(lblGiaTriTong);

        JLabel lblGiaTriLyThuyet = new JLabel();
        JLabel lblGiaTriChenhLech = new JLabel();
        JPanel pnlGiaiTrinh = new JPanel(new BorderLayout(8, 4));
        pnlGiaiTrinh.setBackground(GiaoDien.SURFACE);
        pnlGiaiTrinh.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.ERROR),
                        new EmptyBorder(8, 12, 8, 12)));
        JLabel lblNhanGiaiTrinh =
                GiaoDien.nhan(
                        "Giải trình chênh lệch (bắt buộc nhập khi lệch quỹ):",
                        13,
                        true,
                        GiaoDien.ERROR);
        JTextField txtGiaiTrinh = new JTextField();
        GiaoDien.trangTri(txtGiaiTrinh);
        if (outGiaiTrinh != null && outGiaiTrinh.length() > 0) {
            txtGiaiTrinh.setText(outGiaiTrinh.toString());
        }
        pnlGiaiTrinh.add(lblNhanGiaiTrinh, BorderLayout.NORTH);
        pnlGiaiTrinh.add(txtGiaiTrinh, BorderLayout.CENTER);
        pnlGiaiTrinh.setVisible(false);

        if (cheDoDoiSoat) {
            JLabel lblTenLT =
                    GiaoDien.nhan("Tiền mặt trong két:", 14, true, GiaoDien.MUTED);
            lblGiaTriLyThuyet =
                    GiaoDien.nhan(
                            dinhDangTienViet(tienLyThuyetDoiSoat.doubleValue()) + " đ",
                            15,
                            true,
                            GiaoDien.TEXT);
            lblGiaTriLyThuyet.setHorizontalAlignment(SwingConstants.RIGHT);

            JLabel lblTenCL = GiaoDien.nhan("Chênh lệch:", 14, true, GiaoDien.TEXT);
            lblGiaTriChenhLech = GiaoDien.nhan("0 đ", 15, true, GiaoDien.SUCCESS);
            lblGiaTriChenhLech.setHorizontalAlignment(SwingConstants.RIGHT);

            pnlTongKet.add(lblTenLT);
            pnlTongKet.add(lblGiaTriLyThuyet);
            pnlTongKet.add(lblTenCL);
            pnlTongKet.add(lblGiaTriChenhLech);
        }

        JLabel refChenhLech = lblGiaTriChenhLech;
        Runnable capNhatTongTucThoi =
                () -> {
                    double tong = 0;
                    for (int i = 0; i < soMenhGia; i++) {
                        int sl = docSoToTuSpinner(spinners[i], false);
                        double thanhTien = (double) PhanCongCa.MENH_GIA[i] * sl;
                        lblThanhTien[i].setText(dinhDangTienViet(thanhTien) + " đ");
                        lblThanhTien[i].setForeground(
                                sl > 0 ? GiaoDien.PRIMARY_DARK : GiaoDien.MUTED);
                        tong += thanhTien;
                    }
                    tong = InHoaDon.tron(tong);
                    lblGiaTriTong.setText(dinhDangTienViet(tong) + " đ");
                    if (cheDoDoiSoat) {
                        double lt = tienLyThuyetDoiSoat.doubleValue();
                        double lech = PhanCongCa.tinhChenhLechTienMat(tong, lt);
                        int cmp = InHoaDon.soSanhTien(tong, lt);
                        if (cmp == 0) {
                            refChenhLech.setText("0 đ (Khớp quỹ)");
                            refChenhLech.setForeground(GiaoDien.SUCCESS);
                            if (pnlGiaiTrinh.isVisible()) {
                                pnlGiaiTrinh.setVisible(false);
                                root.revalidate();
                                root.repaint();
                            }
                        } else {
                            String dau = lech > 0 ? "+" : "";
                            String trangThaiLech = lech > 0 ? " (Thừa tiền)" : " (Thiếu tiền)";
                            refChenhLech.setText(
                                    dau + dinhDangTienViet(lech) + " đ" + trangThaiLech);
                            refChenhLech.setForeground(GiaoDien.ERROR);
                            if (!pnlGiaiTrinh.isVisible()) {
                                pnlGiaiTrinh.setVisible(true);
                                root.revalidate();
                                root.repaint();
                            }
                        }
                    }
                };

        for (int i = 0; i < soMenhGia; i++) {
            JSpinner sp = spinners[i];
            sp.addChangeListener(ev -> capNhatTongTucThoi.run());
            JFormattedTextField tf = ((JSpinner.DefaultEditor) sp.getEditor()).getTextField();
            tf.getDocument()
                    .addDocumentListener(
                            new DocumentListener() {
                                @Override
                                public void insertUpdate(DocumentEvent e) {
                                    capNhatTongTucThoi.run();
                                }

                                @Override
                                public void removeUpdate(DocumentEvent e) {
                                    capNhatTongTucThoi.run();
                                }

                                @Override
                                public void changedUpdate(DocumentEvent e) {
                                    capNhatTongTucThoi.run();
                                }
                            });
        }
        capNhatTongTucThoi.run();

        JButton btnDatLai = GiaoDien.nut("Đặt về 0");
        btnDatLai.addActionListener(
                ev -> {
                    for (JSpinner sp : spinners) {
                        sp.setValue(Integer.valueOf(0));
                    }
                    capNhatTongTucThoi.run();
                });

        String nhanXacNhan =
                cheDoDoiSoat ? "Xác nhận Đóng ca" : "Xác nhận Mở ca & Vào làm việc";
        JButton btnXacNhan = GiaoDien.nutChinh(nhanXacNhan);
        JButton btnHuy = GiaoDien.nut("Hủy");

        int[][] ketQua = {null};
        btnXacNhan.addActionListener(
                ev -> {
                    int[] soTo = new int[soMenhGia];
                    for (int i = 0; i < soMenhGia; i++) {
                        int sl = docSoToTuSpinner(spinners[i], true);
                        if (sl < 0) {
                            JOptionPane.showMessageDialog(
                                    dlg,
                                    "Số tờ mệnh giá "
                                            + dinhDangTienViet(PhanCongCa.MENH_GIA[i])
                                            + " đ không hợp lệ (phải là số nguyên >= 0)!",
                                    "Dữ liệu không hợp lệ",
                                    JOptionPane.WARNING_MESSAGE);
                            ((JSpinner.DefaultEditor) spinners[i].getEditor())
                                    .getTextField()
                                    .requestFocusInWindow();
                            return;
                        }
                        soTo[i] = sl;
                    }
                    String chuoi = PhanCongCa.taoChuoiMenhGia(soTo);
                    double tong = PhanCongCa.tinhTongTuChuoiMenhGia(chuoi);
                    if (cheDoDoiSoat) {
                        double lt = tienLyThuyetDoiSoat.doubleValue();
                        if (InHoaDon.soSanhTien(tong, lt) != 0) {
                            String lyDo = txtGiaiTrinh.getText().trim();
                            if (lyDo.isEmpty()) {
                                pnlGiaiTrinh.setVisible(true);
                                root.revalidate();
                                JOptionPane.showMessageDialog(
                                        dlg,
                                        "Tiền thực đếm đang chênh lệch so với tiền trong két.\n"
                                                + "Vui lòng nhập lý do giải trình trước khi xác"
                                                + " nhận!",
                                        "Bắt buộc giải trình",
                                        JOptionPane.WARNING_MESSAGE);
                                txtGiaiTrinh.requestFocusInWindow();
                                return;
                            }
                            if (outGiaiTrinh != null) {
                                outGiaiTrinh.setLength(0);
                                outGiaiTrinh.append(lyDo);
                            }
                        } else if (outGiaiTrinh != null) {
                            outGiaiTrinh.setLength(0);
                            outGiaiTrinh.append(txtGiaiTrinh.getText().trim());
                        }
                    }
                    ketQua[0] = soTo;
                    dlg.dispose();
                });

        btnHuy.addActionListener(ev -> dlg.dispose());

        JPanel pnlNut = new JPanel(new BorderLayout());
        pnlNut.setOpaque(false);
        JPanel traiNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        traiNut.setOpaque(false);
        traiNut.add(btnDatLai);
        JPanel phaiNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        phaiNut.setOpaque(false);
        phaiNut.add(btnHuy);
        phaiNut.add(btnXacNhan);
        pnlNut.add(traiNut, BorderLayout.WEST);
        pnlNut.add(phaiNut, BorderLayout.EAST);

        JPanel khoiDuoi = new JPanel(new BorderLayout(0, 8));
        khoiDuoi.setOpaque(false);
        khoiDuoi.add(pnlTongKet, BorderLayout.NORTH);
        khoiDuoi.add(pnlGiaiTrinh, BorderLayout.CENTER);
        pnlChan.add(khoiDuoi, BorderLayout.NORTH);
        pnlChan.add(pnlNut, BorderLayout.SOUTH);

        root.add(pnlChan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnXacNhan);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.pack();
        int caoToiThieu = cheDoDoiSoat ? 720 : 620;
        java.awt.Rectangle manHinh = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dlg.setSize(Math.min(manHinh.width, Math.max(620, dlg.getWidth())),
                Math.min(manHinh.height, Math.max(caoToiThieu, dlg.getHeight())));
        dlg.setMinimumSize(new Dimension(Math.min(580, manHinh.width), Math.min(540, manHinh.height)));
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
        return ketQua[0];
    }

    private static int docSoToTuSpinner(JSpinner sp, boolean baoLoiAmHoacSaiChu) {
        JFormattedTextField tf = ((JSpinner.DefaultEditor) sp.getEditor()).getTextField();
        String raw = tf.getText() == null ? "" : tf.getText().trim().replace(",", "");
        if (raw.isEmpty()) {
            return 0;
        }
        try {
            int v = Integer.parseInt(raw);
            if (v < 0) {
                return baoLoiAmHoacSaiChu ? -1 : 0;
            }
            return v;
        } catch (NumberFormatException ex) {
            return baoLoiAmHoacSaiChu ? -1 : 0;
        }
    }

    private static JPanel taoDongMenhGia(Color nen, boolean laTieuDe) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(nen);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GiaoDien.BORDER),
                        new EmptyBorder(laTieuDe ? 8 : 3, 12, laTieuDe ? 8 : 3, 12)));
        return p;
    }

    private static GridBagConstraints taoRanhGioiCot(int gridx, double weightx) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = gridx;
        c.gridy = 0;
        c.weightx = weightx;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 4, 0, 4);
        return c;
    }

    private static JLabel taoNhanCot(String text, int canLe, boolean dam, Color mau) {
        JLabel l = new JLabel(text, canLe);
        l.setFont(GiaoDien.phong(dam ? Font.BOLD : Font.PLAIN, 14));
        l.setForeground(mau);
        return l;
    }

    private static String dinhDangTienViet(double soTien) {
        return InHoaDon.tien(soTien);
    }

    private static String tenQuayHienThi(String maQuay) {
        return (maQuay == null || maQuay.isBlank()) ? "Không giữ két" : maQuay.trim();
    }

    private static String taoThongTinCa(PhanCongCa pc, TaiKhoan tk) {
        CaLamViec ca = pc.getCaLamViec();
        String tenCa = ca == null ? "" : ca.getMaCa();
        if (ca != null && ca.getTenCa() != null && !ca.getTenCa().isBlank()) {
            tenCa = ca.getMaCa() + " - " + ca.getTenCa();
        }
        String khungGio =
                (ca != null && ca.getGioBatDau() != null && ca.getGioKetThuc() != null)
                        ? (ca.getGioBatDau() + " – " + ca.getGioKetThuc())
                        : "Theo danh mục ca";
        return "Nhân viên: "
                + tk.getNhanVien().getMaNhanVien()
                + " - "
                + tk.getNhanVien().getHoTen()
                + "   |   Ngày ca: "
                + GiaoDien.ngayVN(pc.getNgay())
                + "\nCa làm việc: "
                + tenCa
                + " ("
                + khungGio
                + ")   |   Mã quầy: "
                + tenQuayHienThi(pc.getMaQuay());
    }

    private Border taoVienNhap(Color mauVien) {
        return taoVienNhap(mauVien, false);
    }

    private Border taoVienNhap(Color mauVien, boolean dam) {
        int day = dam ? 2 : 1;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mauVien, day),
                new EmptyBorder(10 - (day - 1), 14 - (day - 1), 10 - (day - 1), 14 - (day - 1)));
    }

    /** Màn hình chào khởi động nhẹ (~1 giây) kiểm tra kết nối SQL Server trước khi mở Đăng nhập. */
    public static void hienSplashVaMoDangNhap() {
        GiaoDien.apDung();
        javax.swing.JWindow splash = new javax.swing.JWindow();
        JPanel root =
                new JPanel(new BorderLayout(0, 12)) {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        GradientPaint gp =
                                new GradientPaint(
                                        0,
                                        0,
                                        new Color(0x123E17),
                                        getWidth(),
                                        getHeight(),
                                        new Color(0x2E7D32));
                        g.setPaint(gp);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.dispose();
                    }
                };
        root.setOpaque(false);
        root.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.ACCENT, 2),
                        new EmptyBorder(24, 28, 22, 28)));

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel khungLogo =
                new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(Color.WHITE);
                        g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                        g.dispose();
                    }
                };
        khungLogo.setOpaque(false);
        khungLogo.setPreferredSize(new Dimension(112, 112));
        khungLogo.setBorder(new EmptyBorder(8, 8, 8, 8));
        khungLogo.add(new JLabel(GiaoDien.logo(94), SwingConstants.CENTER), BorderLayout.CENTER);
        center.add(khungLogo, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(12, 0, 4, 0);
        JLabel lblTen = new JLabel("GREENSMART", SwingConstants.CENTER);
        lblTen.setFont(GiaoDien.phong(Font.BOLD, 28));
        lblTen.setForeground(Color.WHITE);
        center.add(lblTen, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel lblPhu =
                new JLabel("Hệ thống Quản lý Siêu thị Điện máy · Nhóm 12", SwingConstants.CENTER);
        lblPhu.setFont(GiaoDien.phong(Font.PLAIN, 13));
        lblPhu.setForeground(new Color(0xD1FAE5));
        center.add(lblPhu, gbc);
        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JLabel lblTienDo =
                new JLabel("Đang khởi tạo giao diện & kiểm tra SQL Server...", SwingConstants.CENTER);
        lblTienDo.setFont(GiaoDien.phong(Font.PLAIN, 12));
        lblTienDo.setForeground(new Color(0xECFDF5));
        javax.swing.JProgressBar bar = new javax.swing.JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(380, 6));
        bar.setForeground(GiaoDien.ACCENT);
        bar.setBackground(new Color(0x144618));
        bar.setBorderPainted(false);
        bottom.add(lblTienDo, BorderLayout.NORTH);
        bottom.add(bar, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        splash.setContentPane(root);
        splash.setSize(470, 315);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        final long batDau = System.currentTimeMillis();
        new javax.swing.SwingWorker<Boolean, String>() {
            @Override
            protected Boolean doInBackground() {
                publish("Đang kết nối cơ sở dữ liệu SQL Server...");
                boolean ketNoiOK = false;
                try {
                    SaoLuu_BUS.ketNoiCSDL();
                    ketNoiOK = SaoLuu_BUS.daKetNoiCSDL();
                } catch (Exception ignore) {
                    ketNoiOK = false;
                }
                publish(ketNoiOK ? "Kết nối SQL Server thành công!" : "Chuyển sang màn hình đăng nhập...");
                long daChay = System.currentTimeMillis() - batDau;
                if (daChay < 950L) {
                    try {
                        Thread.sleep(950L - daChay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
                return Boolean.valueOf(ketNoiOK);
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                if (!chunks.isEmpty()) {
                    lblTienDo.setText(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                splash.dispose();
                new DangNhap_GUI().setVisible(true);
            }
        }.execute();
    }
}
