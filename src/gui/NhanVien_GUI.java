package gui;

import bus.NhanVien_BUS;
import bus.TaiKhoan_BUS;

import entity.NhanVien;
import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class NhanVien_GUI extends JPanel implements ActionListener {
    // Màu dùng chung được khai báo ở đầu lớp.
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            DARK = GiaoDien.DARK,
            BACKGROUND = GiaoDien.BACKGROUND,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            BORDER = GiaoDien.BORDER,
            ERROR = GiaoDien.ERROR;

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private List<NhanVien> ds = new ArrayList<>(), hienThi = new ArrayList<>();
    private final JTextField txtTim = new JTextField(22);
    private final JComboBox<String> locVaiTro =
            new JComboBox<>(new String[] {"Tất cả", "Bán hàng", "Quản lý"});
    private final JButton btnMoi = GiaoDien.nutChinh("Thêm nhân viên mới"),
            btnSua = taoNut("Sửa hồ sơ"),
            btnXoa = taoNut("Xóa"),
            btnTim = taoNut("Tìm"),
            btnCapLaiMK = taoNut("Cấp lại mật khẩu tạm"),
            btnTai = taoNut("Làm mới");
    private final JLabel lblTong = new JLabel();
    private final DefaultTableModel model =
            taoModel(
                    "Mã nhân viên",
                    "Họ tên",
                    "Vai trò",
                    "Số điện thoại",
                    "Email",
                    "CCCD",
                    "Giới tính",
                    "Ngày sinh",
                    "Ngày vào làm");
    private final JTable table = taoBang(model);

    public NhanVien_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());
        GiaoDien.boCuc(this);

        JPanel thanhLoc =
                GiaoDien.doc(
                        GiaoDien.form(2, "Mã / họ tên", txtTim, "Vai trò", locVaiTro),
                        taoDong(btnTai, lblTong));

        JPanel vungTrungTam = new JPanel(new BorderLayout(0, 12));
        vungTrungTam.setOpaque(false);
        vungTrungTam.add(thanhLoc, BorderLayout.NORTH);
        vungTrungTam.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        Component thanhThaoTac =
                laAdmin
                        ? taoDong(btnMoi, btnSua, btnXoa, btnCapLaiMK)
                        : GiaoDien.ghiChu("Chỉ Quản lý được thêm, sửa hồ sơ hoặc cấp lại mật khẩu.");
        add(GiaoDien.the("Danh sách nhân viên", vungTrungTam, thanhThaoTac), BorderLayout.CENTER);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        GiaoDien.trangTri(this);
        for (JButton b :
                new JButton[] {btnMoi, btnSua, btnXoa, btnCapLaiMK, btnTim, btnTai}) {
            b.addActionListener(this);
        }
        txtTim.setToolTipText("Gõ mã nhân viên, họ tên hoặc số điện thoại để lọc tự động");
        txtTim.addActionListener(this);
        txtTim.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                locBangTaiCho();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                locBangTaiCho();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                locBangTaiCho();
                            }
                        });
        locVaiTro.addActionListener(this);
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && laAdmin && layNhanVienDangChon() != null) {
                            moHopThoaiNhanVien(layNhanVienDangChon());
                        }
                    }
                });
        ganPhimTat();
        loadDataToTable();
    }

    private NhanVien layNhanVienDangChon() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= hienThi.size()) return null;
        return hienThi.get(modelRow);
    }

    public void loadDataToTable() {
        try {
            ds = new NhanVien_BUS().getAllNhanVien();
            locBangTaiCho();
        } catch (SQLException e) {
            e.printStackTrace();
            if (isShowing()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Lỗi tải dữ liệu SQL:\n" + e.getMessage(),
                        "Lỗi SQL",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void locBangTaiCho() {
        model.setRowCount(0);
        hienThi.clear();
        String tim = txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        for (int i = 0; i < ds.size(); i++) {
            NhanVien n = ds.get(i);
            String gop =
                    (n.getMaNhanVien()
                                    + " "
                                    + n.getHoTen()
                                    + " "
                                    + (n.getSdt() == null ? "" : n.getSdt()))
                            .toLowerCase(java.util.Locale.ROOT);
            if (!gop.contains(tim)) continue;
            if (locVaiTro.getSelectedIndex() > 0
                    && !n.getVaiTro().equals(locVaiTro.getSelectedItem())) continue;
            hienThi.add(n);
            model.addRow(
                    new Object[] {
                        n.getMaNhanVien(),
                        n.getHoTen(),
                        n.getVaiTro(),
                        n.getSdt(),
                        n.getEmail(),
                        n.getSoCCCD(),
                        n.getGioiTinh(),
                        GiaoDien.ngayVN(n.getNgaySinh()),
                        GiaoDien.ngayVN(n.getNgayBatDauLV())
                    });
        }
        lblTong.setText("Tổng: " + hienThi.size() + " nhân viên");
        GiaoDien.chinhCot(table);
    }

    private void moHopThoaiNhanVien(NhanVien dangSua) {
        if (!laAdmin) {
            thongBaoLoi(this, new IllegalArgumentException("Chỉ Quản lý được chỉnh sửa hồ sơ nhân viên."));
            return;
        }
        boolean themMoi = (dangSua == null);
        Window chu = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        chu,
                        themMoi
                                ? "Thêm nhân viên & cấp tài khoản mới"
                                : "Cập nhật hồ sơ nhân viên — " + dangSua.getMaNhanVien(),
                        Dialog.ModalityType.APPLICATION_MODAL);

        JTextField ma = new JTextField(themMoi ? "" : dangSua.getMaNhanVien(), 14);
        ma.setEditable(themMoi);
        JTextField ten = new JTextField(themMoi ? "" : dangSua.getHoTen(), 18);
        JComboBox<String> vaiTro = new JComboBox<>(new String[] {"Bán hàng", "Quản lý"});
        if (!themMoi && dangSua.getVaiTro() != null) vaiTro.setSelectedItem(dangSua.getVaiTro());
        JTextField sdt = new JTextField(themMoi ? "" : dangSua.getSdt(), 14);
        JTextField email = new JTextField(themMoi || dangSua.getEmail() == null ? "" : dangSua.getEmail(), 18);
        JTextField diaChi = new JTextField(themMoi || dangSua.getDiaChi() == null ? "" : dangSua.getDiaChi(), 18);
        JTextField cccd = new JTextField(themMoi ? "" : dangSua.getSoCCCD(), 14);
        JComboBox<String> gioiTinh = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"});
        if (!themMoi && dangSua.getGioiTinh() != null) gioiTinh.setSelectedItem(dangSua.getGioiTinh());
        JTextField sinh =
                new JTextField(
                        themMoi ? "01/01/2000" : GiaoDien.ngayVN(dangSua.getNgaySinh()), 14);
        JTextField vaoLam =
                new JTextField(
                        themMoi
                                ? GiaoDien.ngayVN(LocalDate.now())
                                : GiaoDien.ngayVN(dangSua.getNgayBatDauLV()),
                        14);
        sinh.setToolTipText("Ngày sinh: dd/MM/yyyy");
        vaoLam.setToolTipText("Ngày vào làm: dd/MM/yyyy");

        final byte[][] anhChon = new byte[][] {themMoi ? null : dangSua.getHinhTheNV()};
        JLabel lblAnh = new JLabel(anhChon[0] == null ? "Chưa chọn ảnh" : "Đã có ảnh thẻ");
        JButton btnAnh = taoNut("Chọn ảnh thẻ");
        btnAnh.addActionListener(
                ev -> {
                    try {
                        JFileChooser f = new JFileChooser();
                        if (f.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                            if (f.getSelectedFile().length() > 2 * 1024 * 1024) {
                                throw new IllegalArgumentException("Ảnh tối đa 2 MB.");
                            }
                            byte[] duLieu = Files.readAllBytes(f.getSelectedFile().toPath());
                            if (javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(duLieu))
                                    == null) {
                                throw new IllegalArgumentException("File không phải ảnh.");
                            }
                            anhChon[0] = duLieu;
                            lblAnh.setText(f.getSelectedFile().getName());
                        }
                    } catch (Exception ex) {
                        thongBaoLoi(dlg, ex);
                    }
                });

        JTextField user = new JTextField(14);
        JPasswordField pass = new JPasswordField(14);

        JPanel formHoSo =
                GiaoDien.form(
                        2,
                        "Mã nhân viên (VD: NV004)",
                        ma,
                        "Họ tên",
                        ten,
                        "Vai trò",
                        vaiTro,
                        "Số điện thoại",
                        sdt,
                        "Email",
                        email,
                        "Địa chỉ",
                        diaChi,
                        "Số CCCD (12 số)",
                        cccd,
                        "Giới tính",
                        gioiTinh,
                        "Ngày sinh",
                        GiaoDien.oNgay(sinh),
                        "Ngày vào làm",
                        GiaoDien.oNgay(vaoLam));

        JPanel noiDung;
        if (themMoi) {
            JPanel formTaiKhoan =
                    GiaoDien.form(
                            2,
                            "Tên đăng nhập mới (tối đa 5 ký tự)",
                            user,
                            "Mật khẩu tạm ban đầu",
                            pass);
            noiDung =
                    GiaoDien.doc(
                            GiaoDien.the("Thông tin hồ sơ nhân viên", formHoSo, taoDong(btnAnh, lblAnh)),
                            GiaoDien.the(
                                    "Tài khoản đăng nhập mới (buộc đổi mật khẩu lần đầu)",
                                    formTaiKhoan,
                                    null));
        } else {
            noiDung = GiaoDien.the("Thông tin hồ sơ nhân viên", formHoSo, taoDong(btnAnh, lblAnh));
        }

        JButton btnLuu = GiaoDien.nutChinh(themMoi ? "Lưu nhân viên & tạo tài khoản" : "Lưu cập nhật");
        JButton btnDong = taoNut("Đóng");
        btnDong.addActionListener(ev -> dlg.dispose());
        btnLuu.addActionListener(
                ev -> {
                    try {
                        String maNhap = ma.getText().trim();
                        if (!maNhap.matches("(NV|QL)\\d{3}")) {
                            throw new IllegalArgumentException("Mã ví dụ NV001 hoặc QL001.");
                        }
                        kiemTraRong(ten.getText(), "họ tên");
                        kiemTraSDT(sdt.getText().trim());
                        String cccdNhap = cccd.getText().trim();
                        if (!cccdNhap.matches("\\d{12}")) {
                            throw new IllegalArgumentException("CCCD gồm 12 chữ số.");
                        }
                        NhanVien n = new NhanVien(maNhap);
                        n.setHoTen(ten.getText().trim());
                        n.setVaiTro((String) vaiTro.getSelectedItem());
                        n.setSdt(sdt.getText().trim());
                        n.setEmail(email.getText().trim());
                        n.setDiaChi(diaChi.getText().trim());
                        n.setSoCCCD(cccdNhap);
                        n.setHinhTheNV(anhChon[0]);
                        n.setGioiTinh((String) gioiTinh.getSelectedItem());
                        n.setNgaySinh(GiaoDien.docNgayVN(sinh.getText(), "Ngày sinh"));
                        n.setNgayBatDauLV(GiaoDien.docNgayVN(vaoLam.getText(), "Ngày vào làm"));

                        if (themMoi) {
                            String mk = new String(pass.getPassword());
                            kiemTraDoDai(user.getText().trim(), 5, "tên đăng nhập");
                            if (mk.length() < 8 || mk.length() > 20) {
                                throw new IllegalArgumentException(
                                        "Mật khẩu tài khoản mới phải từ 8 đến 20 ký tự.");
                            }
                            TaiKhoan tkMoi =
                                    new TaiKhoan(
                                            user.getText().trim(),
                                            "Quản lý".equals(n.getVaiTro()) ? "ADMIN" : "BAN_HANG",
                                            mk,
                                            n);
                            tkMoi.setLanDauDangNhap(true);
                            new NhanVien_BUS().insertNhanVien(n, tkMoi, tk);
                        } else {
                            new NhanVien_BUS().updateNhanVien(n, tk);
                        }
                        dlg.dispose();
                        loadDataToTable();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Lỗi SQL:\n" + ex.getMessage(),
                                "Lỗi SQL",
                                JOptionPane.ERROR_MESSAGE);
                    } catch (Exception ex) {
                        thongBaoLoi(dlg, ex);
                    }
                });

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        root.add(GiaoDien.cuonForm(noiDung), BorderLayout.CENTER);
        root.add(taoDong(btnLuu, btnDong), BorderLayout.SOUTH);

        GiaoDien.trangTri(root);
        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnLuu);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(760, themMoi ? 600 : 470);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnMoi)) {
                moHopThoaiNhanVien(null);
            } else if (o.equals(btnSua)) {
                NhanVien chon = layNhanVienDangChon();
                if (chon == null) {
                    throw new IllegalArgumentException("Vui lòng chọn nhân viên cần sửa hồ sơ.");
                }
                moHopThoaiNhanVien(chon);
            } else if (o.equals(btnTim) || o.equals(txtTim) || o.equals(locVaiTro)) {
                loadDataToTable();
            } else if (o.equals(btnTai)) {
                txtTim.setText("");
                locVaiTro.setSelectedIndex(0);
                loadDataToTable();
            } else if (o.equals(btnXoa)) {
                NhanVien chon = layNhanVienDangChon();
                if (chon == null) throw new IllegalArgumentException("Chọn nhân viên cần xóa.");
                if (xacNhan(this, "Xóa hồ sơ và tài khoản chưa có lịch sử của " + chon.getMaNhanVien() + "?")) {
                    new NhanVien_BUS().deleteNhanVien(chon.getMaNhanVien(), tk);
                    loadDataToTable();
                }
            } else if (o.equals(btnCapLaiMK)) {
                if (!laAdmin) {
                    throw new IllegalArgumentException(
                            "Chỉ Quản lý mới được cấp lại mật khẩu tạm.");
                }
                NhanVien chon = layNhanVienDangChon();
                if (chon == null) {
                    throw new IllegalArgumentException(
                            "Vui lòng chọn nhân viên cần cấp lại mật khẩu tạm.");
                }
                String maChon = chon.getMaNhanVien();
                String username = null;
                for (TaiKhoan a : new TaiKhoan_BUS().getAllTaiKhoan(tk)) {
                    if (maChon.equals(a.getNhanVien().getMaNhanVien())) {
                        username = a.getTenDangNhap();
                        break;
                    }
                }
                if (username == null) {
                    throw new IllegalArgumentException("Nhân viên này chưa có tài khoản.");
                }
                String mkTam =
                        JOptionPane.showInputDialog(
                                this,
                                "Nhập mật khẩu tạm cấp lại cho tài khoản "
                                        + username
                                        + "\n(Nhân viên sẽ buộc đổi mật khẩu ở lần đăng nhập kế"
                                        + " tiếp):",
                                "Green@123");
                if (mkTam != null) {
                    if (mkTam.length() < 8 || mkTam.length() > 20) {
                        throw new IllegalArgumentException(
                                "Mật khẩu tạm phải từ 8 đến 20 ký tự.");
                    }
                    new TaiKhoan_BUS().capLaiMatKhauMacDinh(username, mkTam, tk);
                    JOptionPane.showMessageDialog(
                            this,
                            "Đã cấp lại mật khẩu tạm cho tài khoản "
                                    + username
                                    + ".\nNhân viên sẽ bắt buộc đổi mật khẩu khi đăng nhập lần"
                                    + " tới.",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (java.sql.SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Lỗi SQL:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    private JTable taoBang(DefaultTableModel m) {
        return GiaoDien.bang(m);
    }

    private JPanel taoDong(Component... cs) {
        return GiaoDien.dong(cs);
    }

    private void thongBaoLoi(Component c, Exception e) {
        JOptionPane.showMessageDialog(
                c, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private void kiemTraDoDai(String s, int n, String ten) {
        kiemTraRong(s, ten);
        if (s.length() > n) throw new IllegalArgumentException(ten + " tối đa " + n + " ký tự.");
    }

    private DefaultTableModel taoModel(String... cot) {
        return new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JButton taoNut(String t) {
        return GiaoDien.nut(t);
    }

    private void kiemTraRong(String s, String ten) {
        if (s == null || s.trim().isEmpty())
            throw new IllegalArgumentException("Vui lòng nhập " + ten);
    }

    private void kiemTraSDT(String s) {
        if (s == null || !s.matches("0\\d{9}"))
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0.");
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTatChuan(
                this,
                laAdmin ? btnMoi : null,
                null,
                laAdmin ? btnXoa : null,
                btnTai,
                txtTim);
        if (laAdmin) {
            GiaoDien.phimTat(this, "ctrl R", btnCapLaiMK);
        }
    }
}
