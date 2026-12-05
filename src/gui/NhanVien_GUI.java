package gui;

import connectDB.ConnectDB;

import bus.NhanVien_BUS;
import bus.TaiKhoan_BUS;

import entity.NhanVien;
import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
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
    private List<NhanVien> ds = new ArrayList<>(), hienThi = new ArrayList<>();
    private String maCu;
    private byte[] anh;
    private final JTextField ma = new JTextField(12),
            ten = new JTextField(15),
            sdt = new JTextField(12),
            email = new JTextField(15),
            diaChi = new JTextField(15),
            cccd = new JTextField(15),
            sinh = new JTextField("01/01/2000", 12),
            vaoLam = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 12),
            user = new JTextField(12),
            txtTim = new JTextField(18);
    private final JPasswordField pass = new JPasswordField(12);
    private final JComboBox<String> vaiTro = new JComboBox<>(new String[] {"Bán hàng", "Quản lý"}),
            gioiTinh = new JComboBox<>(new String[] {"Nam", "Nữ", "Khác"}),
            locVaiTro = new JComboBox<>(new String[] {"Tất cả", "Bán hàng", "Quản lý"});
    private final JButton btnMoi = taoNut("Tạo mới"),
            btnLuu = taoNut("Lưu hồ sơ + tài khoản"),
            btnXoa = taoNut("Xóa"),
            btnTim = taoNut("Tìm"),
            btnAnh = taoNut("Chọn ảnh thẻ"),
            btnCapLaiMK = taoNut("Cấp lại mật khẩu tạm"),
            btnTai = taoNut("Tải lại / bỏ lọc");
    private final JLabel lblAnh = new JLabel("Chưa chọn ảnh"), lblTong = new JLabel();
    private final DefaultTableModel model =
            taoModel(
                    "Mã NV",
                    "Họ tên",
                    "Vai trò",
                    "SĐT",
                    "Email",
                    "CCCD",
                    "Giới tính",
                    "Ngày sinh",
                    "Ngày vào làm");
    private final JTable table = taoBang(model);

    public NhanVien_GUI(TaiKhoan tk) {
        this.tk = tk;
        GiaoDien.boCuc(this);

        btnLuu.setText("Lưu");
        btnAnh.setText("Chọn ảnh");
        sinh.setToolTipText("Ngày sinh: dd/MM/yyyy");
        vaoLam.setToolTipText("Ngày vào làm: dd/MM/yyyy");
        JPanel form =
                GiaoDien.form(
                        2,
                        "Mã nhân viên",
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
                        "Số CCCD",
                        cccd,
                        "Giới tính",
                        gioiTinh,
                        "Ngày sinh",
                        sinh,
                        "Ngày vào làm",
                        vaoLam,
                        "Tên đăng nhập mới",
                        user,
                        "Mật khẩu mới",
                        pass);
        boolean admin = tk != null && "ADMIN".equals(tk.getQuyen());
        JPanel thaoTacTrai =
                admin
                        ? GiaoDien.doc(
                                taoDong(btnAnh, lblAnh),
                                taoDong(btnMoi, btnLuu, btnXoa),
                                taoDong(btnCapLaiMK))
                        : GiaoDien.doc(taoDong(btnAnh, lblAnh));
        JPanel trai =
                GiaoDien.the(
                        "Hồ sơ nhân viên",
                        GiaoDien.cuonForm(form),
                        thaoTacTrai);
        JPanel danhSach = new JPanel(new BorderLayout(0, 12));
        danhSach.setOpaque(false);
        danhSach.add(
                GiaoDien.doc(
                        GiaoDien.form(2, "Mã / họ tên", txtTim, "Vai trò", locVaiTro),
                        taoDong(btnTim, btnTai)),
                BorderLayout.NORTH);
        danhSach.add(GiaoDien.cuon(table), BorderLayout.CENTER);
        JPanel phai = GiaoDien.the("Danh sách nhân viên", danhSach, taoDong(lblTong));
        trai.setMinimumSize(new Dimension(360, 180));
        phai.setMinimumSize(new Dimension(400, 180));
        if (admin) {
            add(
                    GiaoDien.tach(javax.swing.JSplitPane.HORIZONTAL_SPLIT, trai, phai, .44),
                    BorderLayout.CENTER);
        } else {
            add(phai, BorderLayout.CENTER);
        }
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        GiaoDien.trangTri(this);
        for (JButton b :
                new JButton[] {btnMoi, btnLuu, btnXoa, btnAnh, btnCapLaiMK, btnTim, btnTai})
            b.addActionListener(this);
        table.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) chon();
                        });
        ganPhimTat();
        loadDataToTable();
    }

    private void loadDataToTable() {
        model.setRowCount(0);
        hienThi.clear();
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }

            List<NhanVien> list = new NhanVien_BUS().getAllNhanVien();
            ds = list;

            String tim = txtTim.getText().toLowerCase(java.util.Locale.ROOT);
            for (NhanVien n : list) {
                if (!(n.getMaNhanVien() + " " + n.getHoTen())
                        .toLowerCase(java.util.Locale.ROOT)
                        .contains(tim)) continue;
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

    private void chon() {
        int i = table.getSelectedRow();
        if (i < 0 || i >= hienThi.size()) return;
        NhanVien n = hienThi.get(i);
        maCu = n.getMaNhanVien();
        ma.setText(maCu);
        ma.setEditable(false);
        ten.setText(n.getHoTen());
        vaiTro.setSelectedItem(n.getVaiTro());
        sdt.setText(n.getSdt());
        email.setText(n.getEmail());
        diaChi.setText(n.getDiaChi());
        cccd.setText(n.getSoCCCD());
        gioiTinh.setSelectedItem(n.getGioiTinh());
        sinh.setText(GiaoDien.ngayVN(n.getNgaySinh()));
        vaoLam.setText(GiaoDien.ngayVN(n.getNgayBatDauLV()));
        anh = n.getHinhTheNV();
        lblAnh.setText(anh == null ? "Chưa có ảnh" : "Có ảnh thẻ");
        user.setText("");
        user.setEditable(false);
        pass.setText("");
        pass.setEnabled(false);
    }

    private void moi() {
        maCu = null;
        anh = null;
        table.clearSelection();
        for (JTextField f : new JTextField[] {ma, ten, sdt, email, diaChi, cccd, user, pass})
            f.setText("");
        ma.setEditable(true);
        user.setEditable(true);
        pass.setEnabled(true);
        lblAnh.setText("Chưa chọn ảnh");
    }

    private void luu() throws Exception {
        if (!ma.getText().matches("(NV|QL)\\d{3}"))
            throw new IllegalArgumentException("Mã ví dụ NV001 hoặc QL001.");
        kiemTraRong(ten.getText(), "họ tên");
        kiemTraSDT(sdt.getText());
        if (!cccd.getText().matches("\\d{12}"))
            throw new IllegalArgumentException("CCCD gồm 12 chữ số.");
        NhanVien n = new NhanVien(ma.getText());
        n.setHoTen(ten.getText().trim());
        n.setVaiTro((String) vaiTro.getSelectedItem());
        n.setSdt(sdt.getText());
        n.setEmail(email.getText().trim());
        n.setDiaChi(diaChi.getText().trim());
        n.setSoCCCD(cccd.getText());
        n.setHinhTheNV(anh);
        n.setGioiTinh((String) gioiTinh.getSelectedItem());
        n.setNgaySinh(GiaoDien.docNgayVN(sinh.getText(), "Ngày sinh"));
        n.setNgayBatDauLV(GiaoDien.docNgayVN(vaoLam.getText(), "Ngày vào làm"));
        TaiKhoan tkMoi = null;
        if (maCu == null) {
            String mk = new String(pass.getPassword());
            kiemTraDoDai(user.getText(), 5, "tên đăng nhập");
            kiemTraDoDai(mk, 128, "mật khẩu");
            tkMoi =
                    new TaiKhoan(
                            user.getText().trim(),
                            "Quản lý".equals(n.getVaiTro()) ? "ADMIN" : "BAN_HANG",
                            mk,
                            n);
            tkMoi.setLanDauDangNhap(true);
        }
        if (maCu == null) {
            new NhanVien_BUS().insertNhanVien(n, tkMoi, tk);
        } else {
            new NhanVien_BUS().updateNhanVien(n, tk);
        }
        moi();
        loadDataToTable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnMoi)) moi();
            else if (o.equals(btnLuu)) luu();
            else if (o.equals(btnTim)) loadDataToTable();
            else if (o.equals(btnTai)) {
                txtTim.setText("");
                locVaiTro.setSelectedIndex(0);
                loadDataToTable();
            } else if (o.equals(btnAnh)) {
                JFileChooser f = new JFileChooser();
                if (f.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    if (f.getSelectedFile().length() > 2 * 1024 * 1024)
                        throw new IllegalArgumentException("Ảnh tối đa 2 MB.");
                    anh = Files.readAllBytes(f.getSelectedFile().toPath());
                    if (javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(anh)) == null)
                        throw new IllegalArgumentException("File không phải ảnh.");
                    lblAnh.setText(f.getSelectedFile().getName());
                }
            } else if (o.equals(btnXoa)) {
                if (maCu == null) throw new IllegalArgumentException("Chọn nhân viên.");
                if (xacNhan(this, "Xóa hồ sơ và tài khoản chưa có lịch sử?")) {
                    new NhanVien_BUS().deleteNhanVien(maCu, tk);
                    moi();
                    loadDataToTable();
                }
            } else if (o.equals(btnCapLaiMK)) {
                if (tk == null || !"ADMIN".equals(tk.getQuyen())) {
                    throw new IllegalArgumentException(
                            "Chỉ Quản lý mới được cấp lại mật khẩu tạm.");
                }
                if (maCu == null) {
                    throw new IllegalArgumentException(
                            "Vui lòng chọn nhân viên cần cấp lại mật khẩu tạm.");
                }
                String username = null;
                for (TaiKhoan a : new TaiKhoan_BUS().getAllTaiKhoan(tk)) {
                    if (maCu.equals(a.getNhanVien().getMaNhanVien())) {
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
                    kiemTraDoDai(mkTam, 128, "mật khẩu tạm");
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
            throw new IllegalArgumentException("SĐT phải gồm 10 chữ số, bắt đầu bằng 0.");
    }

    private JLabel taoTieuDe(String t) {
        return GiaoDien.tieuDe(t);
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        boolean admin = tk != null && "ADMIN".equals(tk.getQuyen());
        GiaoDien.phimTatChuan(
                this,
                admin ? btnMoi : null,
                admin ? btnLuu : null,
                admin ? btnXoa : null,
                btnTai,
                txtTim);
        if (admin) {
            GiaoDien.phimTat(this, "ctrl R", btnCapLaiMK);
        }
    }
}
