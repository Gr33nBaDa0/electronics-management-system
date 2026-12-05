package gui;

import connectDB.ConnectDB;

import bus.ChiTietHoaDon_BUS;
import bus.HoaDon_BUS;

import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.SanPham;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HoaDon_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            SURFACE = GiaoDien.SURFACE,
            MUTED = GiaoDien.MUTED;
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TaiKhoan tk;
    private final BanHang_GUI pos;
    private List<HoaDon> ds = new ArrayList<>();
    private final JTextField txtTim = new JTextField(18),
            tu = new JTextField(GiaoDien.ngayVN(LocalDate.now().minusMonths(2)), 10),
            den = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 10);
    private final JComboBox<String>
            tt = new JComboBox<>(new String[] {"", "Chưa thanh toán", "Đã thanh toán", "Đã hủy"}),
            ht = new JComboBox<>(new String[] {"", "Tiền mặt", "Chuyển khoản QR"});
    private final JButton btnTim = taoNut("Tìm / lọc"),
            btnXem = taoNut("Xem chi tiết"),
            btnIn = taoNut("Xuất PDF A4"),
            btnInBill = taoNut("In bill nhiệt 80mm"),
            btnMo = taoNut("Mở đơn tại POS"),
            btnHuy = taoNut("Hủy đơn"),
            btnBo = taoNut("Bỏ lọc"),
            btnBH = GiaoDien.nutChinh("Tra bảo hành · Serial");
    private final DefaultTableModel model =
            taoModel(
                    "Mã hóa đơn",
                    "Ngày lập",
                    "Nhân viên",
                    "Khách hàng",
                    "Khuyến mãi",
                    "Trạng thái",
                    "Hình thức",
                    "Điểm dùng");
    private final JTable table = taoBang(model);

    public HoaDon_GUI(TaiKhoan tk, BanHang_GUI pos) {
        this(tk, pos, "");
    }

    public HoaDon_GUI(TaiKhoan tk, BanHang_GUI pos, String sdt) {
        this.tk = tk;
        this.pos = pos;
        txtTim.setText(sdt);
        txtTim.setToolTipText("Nhập Mã hóa đơn, SĐT khách hàng hoặc Số Serial/IMEI của máy");
        GiaoDien.boCuc(this);
        JPanel loc =
                GiaoDien.form(
                        3,
                        "Mã HĐ / SĐT / Số Serial",
                        txtTim,
                        "Từ ngày (dd/MM/yyyy)",
                        tu,
                        "Đến ngày (dd/MM/yyyy)",
                        den,
                        "Trạng thái",
                        tt,
                        "Hình thức thanh toán",
                        ht);
        tt.setRenderer(
                new javax.swing.DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
                        return super.getListCellRendererComponent(
                                l,
                                v == null || v.toString().isEmpty() ? "Tất cả trạng thái" : v,
                                i,
                                s,
                                f);
                    }
                });
        ht.setRenderer(
                new javax.swing.DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
                        return super.getListCellRendererComponent(
                                l,
                                v == null || v.toString().isEmpty() ? "Tất cả hình thức" : v,
                                i,
                                s,
                                f);
                    }
                });
        add(
                GiaoDien.doc(GiaoDien.the("Bộ lọc hóa đơn & Tra cứu Serial", loc, taoDong(btnTim, btnBo))),
                BorderLayout.NORTH);
        add(
                GiaoDien.the(
                        "Danh sách hóa đơn",
                        GiaoDien.cuon(table),
                        taoDong(btnXem, btnIn, btnInBill, btnMo, btnHuy, btnBH)),
                BorderLayout.CENTER);
        GiaoDien.trangTri(this);
        JButton[] nut = {btnTim, btnBo, btnXem, btnIn, btnInBill, btnMo, btnHuy, btnBH};
        for (int i = 0; i < nut.length; i++) {
            nut[i].addActionListener(this);
        }
        txtTim.addActionListener(this);
        btnMo.setEnabled(pos != null);
        ganPhimTat();
        loadDataToTable();
    }

    private String moTaKhuyenMai(HoaDon h) {
        ChuongTrinhKhuyenMai km = h.getKhuyenMai();
        if (km == null) {
            return h.getSoTienGiamKM() > 0
                    ? "Giảm " + InHoaDon.tien(h.getSoTienGiamKM()) + " đ"
                    : "Không";
        }
        String ten =
                (km.getTenChuongTrinh() == null || km.getTenChuongTrinh().trim().isEmpty())
                        ? km.getMaKhuyenMai()
                        : km.getTenChuongTrinh().trim();
        if (h.getSoTienGiamKM() > 0) {
            return ten + " (-" + InHoaDon.tien(h.getSoTienGiamKM()) + " đ)";
        }
        if (ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())) {
            return ten + " (Quà tặng)";
        }
        return ten;
    }

    private String moTaKhachHang(HoaDon h) {
        if (h.getKhachHang() == null) {
            return "Vãng lai";
        }
        String ma = h.getKhachHang().getMaKhachHang();
        String ten = h.getKhachHang().getHoTen();
        if (ten != null && !ten.trim().isEmpty()) {
            return ma + " · " + ten.trim();
        }
        return ma;
    }

    public void loadDataToTable() {
        model.setRowCount(0);
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }

            ds =
                    new HoaDon_BUS()
                            .timKiem(
                                    txtTim.getText().trim(),
                                    GiaoDien.docNgayVN(tu.getText(), "Từ ngày"),
                                    GiaoDien.docNgayVN(den.getText(), "Đến ngày"),
                                    (String) tt.getSelectedItem(),
                                    (String) ht.getSelectedItem());
            for (int i = 0; i < ds.size(); i++) {
                HoaDon h = ds.get(i);
                model.addRow(
                        new Object[] {
                            h.getMaHoaDon(),
                            h.getNgayLap() == null ? "" : h.getNgayLap().format(DINH_DANG_NGAY_GIO),
                            h.getNhanVien().getMaNhanVien(),
                            moTaKhachHang(h),
                            moTaKhuyenMai(h),
                            h.getTrangThaiThanhToan(),
                            h.getHinhThucThanhToan() == null ? "—" : h.getHinhThucThanhToan(),
                            h.getDiemSuDung()
                        });
            }
            if (model.getRowCount() > 0) {
                table.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu SQL:\n" + e.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hienThiHopThoaiTraBaoHanh(HoaDon h) throws SQLException {
        if (!"Đã thanh toán".equals(h.getTrangThaiThanhToan())) {
            throw new IllegalArgumentException("Chỉ tra bảo hành cho hóa đơn đã thanh toán.");
        }
        List<ChiTietHoaDon> dsChiTiet = new ChiTietHoaDon_BUS().getTheoHoaDon(h.getMaHoaDon());
        DefaultTableModel mdlBH =
                taoModel(
                        "Mã SP",
                        "Sản phẩm",
                        "Số Serial / IMEI",
                        "Ngày mua",
                        "Thời hạn BH",
                        "Hạn bảo hành",
                        "Tình trạng bảo hành");
        JTable bangBH = taoBang(mdlBH);
        bangBH.setRowHeight(34);

        LocalDate homNay = LocalDate.now();
        String ngayMua =
                h.getNgayLap() == null ? "—" : h.getNgayLap().toLocalDate().format(DINH_DANG_NGAY);
        String tuKhoaTim = txtTim.getText().trim().toLowerCase();
        int dongKhopSerial = -1;

        for (int i = 0; i < dsChiTiet.size(); i++) {
            ChiTietHoaDon d = dsChiTiet.get(i);
            SanPham sp = d.getSanPham();
            String tenSP =
                    (d.isLaQuaTang() ? "[Quà tặng KM] " : "") + sp.getTenSanPham();
            int soThang = sp.getThoiHanBaoHanh();
            LocalDate hanBH = d.getHanBaoHanhThamKhao();
            String hanTxt = hanBH == null ? "Không áp dụng" : hanBH.format(DINH_DANG_NGAY);
            String tinhTrangTxt;
            if (soThang <= 0 || hanBH == null) {
                tinhTrangTxt = "Không áp dụng bảo hành";
            } else if (!homNay.isAfter(hanBH)) {
                long conNgay = ChronoUnit.DAYS.between(homNay, hanBH);
                tinhTrangTxt = "Còn hạn BH (còn " + conNgay + " ngày)";
            } else {
                tinhTrangTxt = "Đã hết hạn bảo hành";
            }

            List<String> dsSerial = d.tachDanhSachSerial();
            if (dsSerial.isEmpty()) {
                mdlBH.addRow(
                        new Object[] {
                            sp.getMaSanPham(),
                            tenSP + " (×" + d.getSoLuong() + ")",
                            sp.isQuanLySerial() ? "(Chưa ghi nhận Serial)" : "Hàng gia dụng (theo HĐ)",
                            ngayMua,
                            soThang + " tháng",
                            hanTxt,
                            tinhTrangTxt
                        });
            } else {
                for (int sIdx = 0; sIdx < dsSerial.size(); sIdx++) {
                    String soSr = dsSerial.get(sIdx);
                    int viTriDong = mdlBH.getRowCount();
                    mdlBH.addRow(
                            new Object[] {
                                sp.getMaSanPham(),
                                tenSP,
                                soSr,
                                ngayMua,
                                soThang + " tháng",
                                hanTxt,
                                tinhTrangTxt
                            });
                    if (!tuKhoaTim.isEmpty() && soSr.toLowerCase().contains(tuKhoaTim)) {
                        dongKhopSerial = viTriDong;
                    }
                }
            }
        }
        if (dongKhopSerial >= 0) {
            bangBH.setRowSelectionInterval(dongKhopSerial, dongKhopSerial);
        } else if (mdlBH.getRowCount() > 0) {
            bangBH.setRowSelectionInterval(0, 0);
        }

        Window chu = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        chu,
                        "Tra cứu bảo hành & Serial/IMEI — " + h.getMaHoaDon(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblThongTinHD =
                GiaoDien.nhan(
                        "Hóa đơn: "
                                + h.getMaHoaDon()
                                + "  ·  Ngày mua: "
                                + ngayMua
                                + "  ·  Khách hàng: "
                                + (h.getKhachHang() == null
                                        ? "Vãng lai"
                                        : h.getKhachHang().getMaKhachHang()),
                        14,
                        true,
                        PRIMARY);
        JLabel lblGhiChu =
                GiaoDien.nhan(
                        "Danh sách từng máy theo Serial/IMEI và hạn bảo hành tham chiếu từ ngày lập hóa đơn:",
                        12,
                        false,
                        MUTED);
        JButton btnDong = GiaoDien.nutChinh("Đóng");
        btnDong.addActionListener(ev -> dlg.dispose());

        root.add(GiaoDien.doc(lblThongTinHD, lblGhiChu), BorderLayout.NORTH);
        root.add(GiaoDien.cuon(bangBH), BorderLayout.CENTER);
        root.add(taoDong(btnDong), BorderLayout.SOUTH);

        GiaoDien.trangTri(root);
        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(860, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnTim) || o.equals(txtTim)) {
                loadDataToTable();
                return;
            }
            if (o.equals(btnBo)) {
                txtTim.setText("");
                tt.setSelectedIndex(0);
                ht.setSelectedIndex(0);
                tu.setText(GiaoDien.ngayVN(LocalDate.now().minusMonths(2)));
                den.setText(GiaoDien.ngayVN(LocalDate.now()));
                loadDataToTable();
                return;
            }
            int i = table.getSelectedRow();
            if (i < 0) throw new IllegalArgumentException("Chọn hóa đơn.");
            i = table.convertRowIndexToModel(i);
            HoaDon h = new HoaDon_BUS().tim(ds.get(i).getMaHoaDon());
            if (o.equals(btnIn)) {
                java.io.File file = InHoaDon.xuatFilePDF(h.getMaHoaDon());
                try {
                    if (!InHoaDon.moFilePDF(file)) {
                        JOptionPane.showMessageDialog(
                                this, "Đã xuất hóa đơn: " + file.getAbsolutePath());
                    }
                } catch (Exception | LinkageError loiMo) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Đã xuất hóa đơn: "
                                    + file.getAbsolutePath()
                                    + "\nChưa mở được PDF tự động. Bạn có thể mở file đã lưu tại D:\\HoaDonGreenSmart.");
                }
            } else if (o.equals(btnInBill)) {
                List<String> dsMay = InHoaDon.danhSachTenMayIn();
                String mayChon = dsMay.isEmpty() ? null : dsMay.get(0);
                Object[] kqIn = InHoaDon.xuatVaInBillNhiet(h.getMaHoaDon(), true, mayChon, 0.0, 0.0, true);
                java.io.File billPdf = (java.io.File) kqIn[0];
                boolean daInVatLy = Boolean.TRUE.equals(kqIn[1]);
                if (!daInVatLy && billPdf != null) {
                    try {
                        InHoaDon.moFilePDF(billPdf);
                    } catch (Exception ignore) {
                    }
                }
                JOptionPane.showMessageDialog(this, String.valueOf(kqIn[2]));
            } else if (o.equals(btnBH)) {
                hienThiHopThoaiTraBaoHanh(h);
            } else if (o.equals(btnHuy)) {
                if (xacNhan(this, "Hủy hóa đơn chưa thanh toán (các Serial giữ nháp sẽ trả về kho)?")) {
                    new HoaDon_BUS().huy(h.getMaHoaDon(), tk);
                    loadDataToTable();
                }
            } else if (o.equals(btnMo)) {
                pos.moHoaDon(h.getMaHoaDon());
                Window w = SwingUtilities.getWindowAncestor(this);
                if (w instanceof MainFrame) {
                    ((MainFrame) w).moMan("Bán hàng POS");
                } else {
                    JOptionPane.showMessageDialog(
                            this, "Đã nạp đơn. Chọn menu Bán hàng để tiếp tục.");
                }
            } else if (o.equals(btnXem)) {
                List<ChiTietHoaDon> dong = new ChiTietHoaDon_BUS().getTheoHoaDon(h.getMaHoaDon());
                JTextArea text = new JTextArea(InHoaDon.noiDung(h, dong), 25, 65);
                text.setEditable(false);
                JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(text),
                        "Chi tiết hóa đơn",
                        JOptionPane.PLAIN_MESSAGE);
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

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTatChuan(this, null, null, btnHuy, btnTim, txtTim);
        GiaoDien.phimTat(this, "ctrl P", btnIn);
        GiaoDien.phimTat(this, "ctrl O", btnMo);
    }
}
