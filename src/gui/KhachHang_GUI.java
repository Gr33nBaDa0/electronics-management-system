package gui;

import bus.KhachHang_BUS;

import entity.KhachHang;
import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class KhachHang_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private final TaiKhoan tk;
    private final KhachHang_BUS bus = new KhachHang_BUS();
    private List<KhachHang> danhSach = new ArrayList<>(), hienThi = new ArrayList<>();
    private String maCu;
    private boolean dangDatLaiBoLoc;
    private final JTextField maKhachHang = new JTextField(14);
    private final JTextField hoTen = new JTextField(14);
    private final JTextField soDienThoai = new JTextField(14);
    private final JTextField diaChi = new JTextField(14);
    private final JTextField email = new JTextField(14);
    private final JTextField txtTim = new JTextField(20);
    private final JLabel lblSoLuong = new JLabel();
    private final JButton btnMoi = taoNut("Tạo mới"),
            btnLuu = taoNut("Lưu"),
            btnXoa = taoNut("Xóa"),
            btnTim = taoNut("Tìm"),
            btnTai = taoNut("Tải lại / bỏ lọc");
    private final JButton btnLichSu = taoNut("Lịch sử mua");
    private final JTextField diemTu = new JTextField(6), diemDen = new JTextField(6);
    private final DefaultTableModel model =
            taoModel(
                    "Mã KH (KH001)", "Họ tên", "Số điện thoại", "Địa chỉ", "Email", "Điểm hiện có");
    private final JTable table = taoBang(model);

    public KhachHang_GUI(TaiKhoan tk) {
        this.tk = tk;
        maKhachHang.setEditable(false);
        maKhachHang.setToolTipText("Mã tự sinh khi tạo mới");
        txtTim.setToolTipText("Gõ mã KH, họ tên, SĐT, địa chỉ hoặc email để lọc tự động");
        diemTu.setToolTipText("Điểm tích lũy tối thiểu (số nguyên không âm)");
        diemDen.setToolTipText("Điểm tích lũy tối đa (số nguyên không âm)");
        GiaoDien.boCuc(this);

        JPanel form =
                GiaoDien.form(
                        2,
                        "Mã khách hàng",
                        maKhachHang,
                        "Họ tên",
                        hoTen,
                        "Số điện thoại",
                        soDienThoai,
                        "Địa chỉ",
                        diaChi,
                        "Email",
                        email);
        JPanel trai =
                GiaoDien.the(
                        "Thông tin khách hàng",
                        GiaoDien.cuonForm(form),
                        taoDong(btnMoi, btnLuu, btnXoa, btnTai));
        JPanel loc =
                GiaoDien.form(3, "Mã / tên / SĐT", txtTim, "Điểm từ", diemTu, "Điểm đến", diemDen);
        JPanel danhSachPanel = new JPanel(new BorderLayout(0, 12));
        danhSachPanel.setOpaque(false);
        danhSachPanel.add(GiaoDien.doc(loc, taoDong(btnTim, lblSoLuong)), BorderLayout.NORTH);
        danhSachPanel.add(GiaoDien.cuon(table), BorderLayout.CENTER);
        JPanel phai = GiaoDien.the("Danh sách khách hàng", danhSachPanel, taoDong(btnLichSu));
        trai.setMinimumSize(new Dimension(340, 180));
        phai.setMinimumSize(new Dimension(400, 180));
        add(
                GiaoDien.tach(javax.swing.JSplitPane.HORIZONTAL_SPLIT, trai, phai, .40),
                BorderLayout.CENTER);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        GiaoDien.trangTri(this);

        btnLichSu.addActionListener(this);
        btnMoi.addActionListener(this);
        btnLuu.addActionListener(this);
        btnXoa.addActionListener(this);
        btnTim.addActionListener(this);
        btnTai.addActionListener(this);
        txtTim.addActionListener(this);
        diemTu.addActionListener(this);
        diemDen.addActionListener(this);

        DocumentListener autoLoc =
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        if (!dangDatLaiBoLoc) locBangTaiCho(false);
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        if (!dangDatLaiBoLoc) locBangTaiCho(false);
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        if (!dangDatLaiBoLoc) locBangTaiCho(false);
                    }
                };
        txtTim.getDocument().addDocumentListener(autoLoc);
        diemTu.getDocument().addDocumentListener(autoLoc);
        diemDen.getDocument().addDocumentListener(autoLoc);

        table.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) chonDong();
                        });
        ganPhimTat();
        loadDataToTable();
    }

    public void loadDataToTable() {
        try {
            danhSach = bus.getAllKhachHang();
            locBangTaiCho(true);
            if (maCu == null) hienMaTiepTheo();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu SQL:\n" + e.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void locBangTaiCho(boolean baoLoiNhap) {
        Integer minDiem = null;
        Integer maxDiem = null;
        try {
            String tuTxt = diemTu.getText().trim();
            String denTxt = diemDen.getText().trim();
            if (!tuTxt.isEmpty()) {
                minDiem = Integer.valueOf(Integer.parseInt(tuTxt));
                if (minDiem.intValue() < 0) {
                    throw new IllegalArgumentException("Điểm từ không được âm.");
                }
            }
            if (!denTxt.isEmpty()) {
                maxDiem = Integer.valueOf(Integer.parseInt(denTxt));
                if (maxDiem.intValue() < 0) {
                    throw new IllegalArgumentException("Điểm đến không được âm.");
                }
            }
            if (minDiem != null && maxDiem != null && minDiem.intValue() > maxDiem.intValue()) {
                throw new IllegalArgumentException("Điểm từ không được lớn hơn điểm đến.");
            }
        } catch (NumberFormatException ex) {
            if (baoLoiNhap) {
                JOptionPane.showMessageDialog(
                        this,
                        "Khoảng điểm lọc phải là số nguyên (ví dụ: 0, 50, 200).",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
            }
            return;
        } catch (IllegalArgumentException ex) {
            if (baoLoiNhap) {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        model.setRowCount(0);
        hienThi.clear();
        String tim = txtTim.getText().trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < danhSach.size(); i++) {
            KhachHang kh = danhSach.get(i);
            String diaChiTxt = kh.getDiaChi() == null ? "" : kh.getDiaChi();
            String emailTxt = kh.getEmail() == null ? "" : kh.getEmail();
            String noiDung =
                    (kh.getMaKhachHang()
                                    + " "
                                    + kh.getHoTen()
                                    + " "
                                    + kh.getSoDienThoai()
                                    + " "
                                    + diaChiTxt
                                    + " "
                                    + emailTxt)
                            .toLowerCase(Locale.ROOT);
            if (!noiDung.contains(tim)) continue;
            if (minDiem != null && kh.getDiemTichLuy() < minDiem.intValue()) continue;
            if (maxDiem != null && kh.getDiemTichLuy() > maxDiem.intValue()) continue;
            hienThi.add(kh);
            model.addRow(
                    new Object[] {
                        kh.getMaKhachHang(),
                        kh.getHoTen(),
                        kh.getSoDienThoai(),
                        diaChiTxt,
                        emailTxt,
                        kh.getDiemTichLuy()
                    });
        }
        lblSoLuong.setText("Tổng: " + hienThi.size() + " bản ghi");
    }

    private KhachHang khachDangChon() {
        int i = table.getSelectedRow();
        if (i < 0) return null;
        int modelRow = table.convertRowIndexToModel(i);
        return (modelRow >= 0 && modelRow < hienThi.size()) ? hienThi.get(modelRow) : null;
    }

    private void chonDong() {
        KhachHang kh = khachDangChon();
        if (kh == null) return;
        maCu = kh.getMaKhachHang();
        maKhachHang.setEditable(false);
        maKhachHang.setText(kh.getMaKhachHang() == null ? "" : kh.getMaKhachHang());
        hoTen.setText(kh.getHoTen() == null ? "" : kh.getHoTen());
        soDienThoai.setText(kh.getSoDienThoai() == null ? "" : kh.getSoDienThoai());
        diaChi.setText(kh.getDiaChi() == null ? "" : kh.getDiaChi());
        email.setText(kh.getEmail() == null ? "" : kh.getEmail());
    }

    private void hienMaTiepTheo() {
        maKhachHang.setEditable(false);
        try {
            maKhachHang.setText(bus.layMaTiepTheo());
            maKhachHang.setToolTipText("Mã tự sinh khi tạo mới");
        } catch (SQLException e) {
            maKhachHang.setText("");
            maKhachHang.setToolTipText("Chưa lấy được mã: " + e.getMessage());
        }
    }

    private void taoMoi() {
        maCu = null;
        table.clearSelection();
        maKhachHang.setText("");
        hoTen.setText("");
        soDienThoai.setText("");
        diaChi.setText("");
        email.setText("");
        hienMaTiepTheo();
        hoTen.requestFocusInWindow();
    }

    private void luu() throws Exception {
        KhachHang kh = new KhachHang();
        kh.setMaKhachHang(maCu);
        String tenTrim = hoTen.getText().trim();
        String sdtTrim = soDienThoai.getText().trim();
        kiemTraRong(tenTrim, "Họ tên");
        kiemTraRong(sdtTrim, "Số điện thoại");
        kiemTraSDT(sdtTrim);
        kh.setHoTen(tenTrim);
        kh.setSoDienThoai(sdtTrim);
        kh.setDiaChi(diaChi.getText().trim());
        kh.setEmail(email.getText().trim());
        if (maCu == null) {
            bus.insertKhachHang(kh, tk);
            JOptionPane.showMessageDialog(this, "Đã thêm khách hàng " + kh.getMaKhachHang() + ".");
        } else {
            bus.updateKhachHang(kh, tk);
            JOptionPane.showMessageDialog(
                    this, "Đã cập nhật thông tin khách hàng " + kh.getMaKhachHang() + ".");
        }
        taoMoi();
        loadDataToTable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnMoi)) {
                taoMoi();
            } else if (o.equals(btnLuu)) {
                luu();
            } else if (o.equals(btnTim) || o.equals(txtTim) || o.equals(diemTu) || o.equals(diemDen)) {
                locBangTaiCho(true);
            } else if (o.equals(btnTai)) {
                dangDatLaiBoLoc = true;
                try {
                    txtTim.setText("");
                    diemTu.setText("");
                    diemDen.setText("");
                } finally {
                    dangDatLaiBoLoc = false;
                }
                loadDataToTable();
            } else if (o.equals(btnXoa)) {
                if (maCu == null) throw new IllegalArgumentException("Chọn dòng cần xóa.");
                if (xacNhan(this, "Xóa khách hàng " + maCu + " (chỉ xóa được khi chưa có hóa đơn)?")) {
                    bus.deleteKhachHang(maCu, tk);
                    taoMoi();
                    loadDataToTable();
                }
            } else if (o.equals(btnLichSu)) {
                KhachHang khChon = khachDangChon();
                if (khChon == null) {
                    throw new IllegalArgumentException("Chọn khách hàng trong bảng để xem lịch sử.");
                }
                Window chuSoHuu = SwingUtilities.getWindowAncestor(this);
                JDialog d =
                        new JDialog(
                                chuSoHuu,
                                "Lịch sử mua hàng — "
                                        + khChon.getMaKhachHang()
                                        + " · "
                                        + khChon.getHoTen(),
                                Dialog.ModalityType.APPLICATION_MODAL);
                d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                d.add(new HoaDon_GUI(tk, null, khChon.getSoDienThoai()));
                d.setSize(1050, 650);
                d.setLocationRelativeTo(this);
                d.setVisible(true);
            }
        } catch (SQLException ex) {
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
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + ten + ".");
        }
    }

    private void kiemTraSDT(String s) {
        if (s == null || !s.trim().matches("^0\\d{9}$")) {
            throw new IllegalArgumentException("SĐT phải gồm 10 chữ số, bắt đầu bằng 0.");
        }
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTatChuan(this, btnMoi, btnLuu, btnXoa, btnTai, txtTim);
        GiaoDien.phimTat(this, "ctrl H", btnLichSu);
    }
}
