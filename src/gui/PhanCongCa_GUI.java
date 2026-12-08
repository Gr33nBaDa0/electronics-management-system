package gui;

import bus.CaLamViec_BUS;
import bus.NhanVien_BUS;
import bus.PhanCongCa_BUS;

import entity.CaLamViec;
import entity.NhanVien;
import entity.PhanCongCa;
import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class PhanCongCa_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color DARK = GiaoDien.DARK;
    private static final Color SURFACE = GiaoDien.SURFACE;

    private final TaiKhoan tk;
    private List<PhanCongCa> ds = new ArrayList<>();
    private final List<PhanCongCa> ketQuaLoc = new ArrayList<>();
    private final List<PhanCongCa> hienThi = new ArrayList<>();
    private final GiaoDien.ThanhPhanTrang phanTrang =
            new GiaoDien.ThanhPhanTrang(this::hienThiTrangHienTai);

    private final JComboBox<NhanVien> nv = new JComboBox<>();
    private final JTextField ngay = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 10);
    private final JComboBox<CaLamViec> ca = new JComboBox<>();
    private final JComboBox<String> cboQuay =
            new JComboBox<>(new String[] {"QUAY_01", "QUAY_02", "Không giữ két"});
    private final JTextField ghiChu = new JTextField(24);
    private final JTextField txtTim = new JTextField(18);
    private final JComboBox<String> loc =
            new JComboBox<>(new String[] {"Tất cả", "Chưa mở", "Đang mở", "Đã đóng"});

    private final JButton btnPhan = GiaoDien.nutChinh("Phân công");
    private final JButton btnXoa = taoNut("Xóa phân công");
    private final JButton btnTai = taoNut("Làm mới");
    private final JButton btnNgay = taoNut("Chọn ngày");

    private final DefaultTableModel model =
            taoModel(
                    "Mã phân công",
                    "Nhân viên",
                    "Họ tên",
                    "Ngày",
                    "Ca",
                    "Quầy",
                    "Trạng thái",
                    "Quỹ đầu",
                    "Thực đếm",
                    "Mở lúc",
                    "Đóng lúc",
                    "Ghi chú");
    private final JTable table = taoBang(model);

    public PhanCongCa_GUI(TaiKhoan tk) {
        this.tk = tk;
        GiaoDien.boCuc(this);
        boolean admin = "ADMIN".equals(tk.getQuyen());

        nv.setEditable(false);
        nv.setMaximumRowCount(10);
        nv.setToolTipText("Chọn mã và họ tên nhân viên bán hàng");
        nv.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focus) {
                        super.getListCellRendererComponent(list, value, index, selected, focus);
                        if (value instanceof NhanVien) {
                            NhanVien n = (NhanVien) value;
                            setText(n.getMaNhanVien() + " - " + n.getHoTen());
                        }
                        return this;
                    }
                });

        ca.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focus) {
                        super.getListCellRendererComponent(list, value, index, selected, focus);
                        if (value instanceof CaLamViec) {
                            CaLamViec c = (CaLamViec) value;
                            String ten = c.getTenCa() == null ? "" : (" - " + c.getTenCa());
                            String gio =
                                    (c.getGioBatDau() != null && c.getGioKetThuc() != null)
                                            ? (" (" + c.getGioBatDau() + "–" + c.getGioKetThuc() + ")")
                                            : "";
                            setText(c.getMaCa() + ten + gio);
                        }
                        return this;
                    }
                });

        ngay.setEditable(false);
        ngay.setToolTipText("Bấm Chọn ngày để mở lịch");
        JPanel oNgay = new JPanel(new BorderLayout(6, 0));
        oNgay.setOpaque(false);
        oNgay.add(ngay, BorderLayout.CENTER);
        oNgay.add(btnNgay, BorderLayout.EAST);

        if (admin) {
            JPanel dau =
                    GiaoDien.doc(
                            GiaoDien.the(
                                    "Phân công nhân viên theo ca & quầy thu ngân",
                                    GiaoDien.form(
                                            3,
                                            "Nhân viên",
                                            nv,
                                            "Ngày làm việc (dd/MM/yyyy)",
                                            oNgay,
                                            "Ca làm việc",
                                            ca,
                                            "Quầy thu ngân",
                                            cboQuay,
                                            "Ghi chú phân công",
                                            ghiChu),
                                    taoDong(btnPhan, btnXoa)));
            add(dau, BorderLayout.NORTH);
        }

        JPanel danhSach = new JPanel(new BorderLayout(0, 12));
        danhSach.setOpaque(false);
        danhSach.add(
                taoDong(new JLabel("Mã nhân viên / quầy / ngày:"), txtTim, loc, btnTai),
                BorderLayout.NORTH);
        danhSach.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        JPanel theDanhSach = GiaoDien.the("Lịch phân công ca làm việc", danhSach, phanTrang);
        theDanhSach.setToolTipText(
                "Màn hình dành riêng cho Quản lý xếp lịch ca và phân quầy thu ngân. Nhân viên tự kiểm đếm mở ca khi đăng nhập và kết ca tại mục Ca hiện tại.");
        add(theDanhSach, BorderLayout.CENTER);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        GiaoDien.trangTri(this);

        for (JButton b : new JButton[] {btnPhan, btnXoa, btnTai, btnNgay}) {
            b.addActionListener(this);
        }
        GiaoDien.ganLocTuDong(txtTim, 200, this::taiDuLieu);
        loc.addActionListener(ev -> taiDuLieu());
        ganPhimTat(admin);
        loadDataToTable();
    }

    public void taiDuLieu() {
        loadDataToTable();
    }

    private void loadDataToTable() {
        model.setRowCount(0);
        try {
            NhanVien nvCu = (NhanVien) nv.getSelectedItem();
            CaLamViec caCu = (CaLamViec) ca.getSelectedItem();
            nv.removeAllItems();
            if ("ADMIN".equals(tk.getQuyen())) {
                List<NhanVien> nhanVien = new NhanVien_BUS().getAllNhanVien();
                for (NhanVien n : nhanVien) {
                    if ("Quản lý".equals(n.getVaiTro())) {
                        continue;
                    }
                    nv.addItem(n);
                    if (nvCu != null && nvCu.getMaNhanVien().equals(n.getMaNhanVien())) {
                        nv.setSelectedItem(n);
                    }
                }
                if (nv.getItemCount() == 0) {
                    for (NhanVien n : nhanVien) {
                        nv.addItem(n);
                    }
                }
            } else if (tk.getNhanVien() != null) {
                nv.addItem(tk.getNhanVien());
            }

            ca.removeAllItems();
            for (CaLamViec c : new CaLamViec_BUS().getAllCaLamViec()) {
                ca.addItem(c);
                if (caCu != null && caCu.getMaCa().equals(c.getMaCa())) {
                    ca.setSelectedItem(c);
                }
            }

            btnPhan.setEnabled(
                    "ADMIN".equals(tk.getQuyen())
                            && nv.getItemCount() > 0
                            && ca.getItemCount() > 0);

            List<PhanCongCa> list = new PhanCongCa_BUS().getAllPhanCongCa(tk);
            ds = list;
            ketQuaLoc.clear();
            String tuKhoa = txtTim.getText().trim().toLowerCase(Locale.ROOT);
            for (PhanCongCa a : list) {
                String tenQuay = tenQuayHienThi(a.getMaQuay());
                String hoTenNV =
                        a.getNhanVien() == null || a.getNhanVien().getHoTen() == null
                                ? ""
                                : a.getNhanVien().getHoTen();
                String maNV =
                        a.getNhanVien() == null ? "" : String.valueOf(a.getNhanVien().getMaNhanVien());
                String ngayVN = GiaoDien.ngayVN(a.getNgay());
                String gopTim =
                        (a.getMaPhanCong() + " " + maNV + " " + hoTenNV + " " + ngayVN + " " + a.getNgay() + " " + tenQuay)
                                .toLowerCase(Locale.ROOT);
                if (!tuKhoa.isEmpty() && !gopTim.contains(tuKhoa)) {
                    continue;
                }
                if (loc.getSelectedIndex() > 0 && !a.getTrangThai().equals(loc.getSelectedItem())) {
                    continue;
                }
                ketQuaLoc.add(a);
            }
            phanTrang.veTrangDau();
            hienThiTrangHienTai();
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

    private void hienThiTrangHienTai() {
        model.setRowCount(0);
        hienThi.clear();
        List<PhanCongCa> trang = phanTrang.layTrangHienTai(ketQuaLoc);
        for (PhanCongCa a : trang) {
            hienThi.add(a);
            String tenQuay = tenQuayHienThi(a.getMaQuay());
            String hoTenNV =
                    a.getNhanVien() == null || a.getNhanVien().getHoTen() == null
                            ? ""
                            : a.getNhanVien().getHoTen();
            String maNV =
                    a.getNhanVien() == null ? "" : String.valueOf(a.getNhanVien().getMaNhanVien());
            String ngayVN = GiaoDien.ngayVN(a.getNgay());
            String tenCa =
                    a.getCaLamViec() == null
                            ? ""
                            : (a.getCaLamViec().getTenCa() == null
                                            || a.getCaLamViec().getTenCa().isBlank()
                                    ? a.getCaLamViec().getMaCa()
                                    : (a.getCaLamViec().getMaCa()
                                            + " - "
                                            + a.getCaLamViec().getTenCa()));
            model.addRow(
                    new Object[] {
                        a.getMaPhanCong(),
                        maNV,
                        hoTenNV,
                        ngayVN,
                        tenCa,
                        tenQuay,
                        a.getTrangThai(),
                        formatGia(a.getTienQuyDauCa()),
                        a.getGioDongCa() == null ? "" : formatGia(a.getTienMatThucDem()),
                        GiaoDien.ngayGioVN(a.getGioMoCa()),
                        GiaoDien.ngayGioVN(a.getGioDongCa()),
                        a.getGhiChu() == null ? "" : a.getGhiChu()
                    });
        }
        GiaoDien.chinhCot(table);
    }

    private static String tenQuayHienThi(String maQuay) {
        return (maQuay == null || maQuay.trim().isEmpty()) ? "Không giữ két" : maQuay.trim();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnNgay)) {
                chonNgay();
                return;
            }
            PhanCongCa_BUS bus = new PhanCongCa_BUS();
            if (o.equals(btnTai)) {
                loadDataToTable();
                return;
            }
            if (o.equals(btnPhan)) {
                if (nv.getSelectedItem() == null) {
                    throw new IllegalArgumentException("Chưa có nhân viên để phân công.");
                }
                if (ca.getSelectedItem() == null) {
                    throw new IllegalArgumentException("Chưa có ca làm việc trong SQL.");
                }
                String chonQuay = (String) cboQuay.getSelectedItem();
                String maQuay = "Không giữ két".equals(chonQuay) ? null : chonQuay;
                bus.phanCong(
                        ((NhanVien) nv.getSelectedItem()).getMaNhanVien(),
                        ((CaLamViec) ca.getSelectedItem()).getMaCa(),
                        GiaoDien.docNgayVN(ngay.getText(), "Ngày làm việc"),
                        maQuay,
                        ghiChu.getText().trim(),
                        tk);
                ghiChu.setText("");
                loadDataToTable();
                JOptionPane.showMessageDialog(
                        this,
                        "Đã xếp lịch phân công ca thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (o.equals(btnXoa)) {
                int viewRow = table.getSelectedRow();
                int i = viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
                if (i < 0 || i >= hienThi.size()) {
                    throw new IllegalArgumentException("Vui lòng chọn dòng phân công cần xóa.");
                }
                PhanCongCa a = hienThi.get(i);
                if (xacNhan(this, "Xóa phân công chưa mở (" + a.getMaPhanCong() + ")?")) {
                    bus.xoa(a.getMaPhanCong(), tk);
                    loadDataToTable();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Lỗi SQL:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    /** Lịch chọn ngày bằng Swing sẵn có, không cần thêm thư viện. */
    private void chonNgay() {
        LocalDate dangChon = GiaoDien.docNgayVN(ngay.getText(), "Ngày làm việc");
        YearMonth[] thang = {
            YearMonth.from(dangChon.isBefore(LocalDate.now()) ? LocalDate.now() : dangChon)
        };
        JDialog lich =
                new JDialog(
                        SwingUtilities.getWindowAncestor(this),
                        "Chọn ngày phân công",
                        Dialog.ModalityType.APPLICATION_MODAL);
        lich.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel noiDung = new JPanel(new BorderLayout(0, 12));
        noiDung.setBackground(SURFACE);
        noiDung.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JButton truoc = taoNut("<"),
                sau = taoNut(">"),
                homNay = taoNut("Hôm nay"),
                huy = taoNut("Hủy");
        truoc.setToolTipText("Tháng trước");
        sau.setToolTipText("Tháng sau");
        JLabel tieuDe = new JLabel("", SwingConstants.CENTER);
        JPanel dau = new JPanel(new BorderLayout(8, 0));
        dau.setOpaque(false);
        dau.add(truoc, BorderLayout.WEST);
        dau.add(tieuDe, BorderLayout.CENTER);
        dau.add(sau, BorderLayout.EAST);
        JPanel luoi = new JPanel(new GridLayout(7, 7, 4, 4));
        luoi.setOpaque(false);
        noiDung.add(dau, BorderLayout.NORTH);
        noiDung.add(luoi, BorderLayout.CENTER);
        noiDung.add(taoDong(homNay, huy), BorderLayout.SOUTH);
        Runnable veLai =
                () -> {
                    tieuDe.setText(
                            "Tháng " + thang[0].getMonthValue() + " / " + thang[0].getYear());
                    truoc.setEnabled(thang[0].isAfter(YearMonth.now()));
                    sau.setEnabled(thang[0].isBefore(YearMonth.of(9999, 12)));
                    veLich(luoi, thang[0], dangChon, lich);
                };
        truoc.addActionListener(
                e -> {
                    thang[0] = thang[0].minusMonths(1);
                    veLai.run();
                });
        sau.addActionListener(
                e -> {
                    thang[0] = thang[0].plusMonths(1);
                    veLai.run();
                });
        homNay.addActionListener(
                e -> {
                    ngay.setText(GiaoDien.ngayVN(LocalDate.now()));
                    lich.dispose();
                });
        huy.addActionListener(e -> lich.dispose());
        GiaoDien.trangTri(noiDung);
        veLai.run();
        lich.setContentPane(noiDung);
        lich.setSize(new Dimension(420, 440));
        lich.setResizable(false);
        lich.setLocationRelativeTo(this);
        lich.getRootPane()
                .registerKeyboardAction(
                        e -> lich.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        lich.setVisible(true);
    }

    private void veLich(JPanel luoi, YearMonth thang, LocalDate dangChon, JDialog lich) {
        luoi.removeAll();
        for (String thu : new String[] {"T2", "T3", "T4", "T5", "T6", "T7", "CN"}) {
            JLabel nhan = new JLabel(thu, SwingConstants.CENTER);
            nhan.setForeground(DARK);
            luoi.add(nhan);
        }
        int batDau = thang.atDay(1).getDayOfWeek().getValue() - 1;
        for (int o = 0; o < 42; o++) {
            int soNgay = o - batDau + 1;
            if (soNgay < 1 || soNgay > thang.lengthOfMonth()) {
                luoi.add(new JLabel());
                continue;
            }
            LocalDate giaTri = thang.atDay(soNgay);
            JButton nut =
                    giaTri.equals(dangChon)
                            ? GiaoDien.nutChinh(String.valueOf(soNgay))
                            : taoNut(String.valueOf(soNgay));
            nut.setToolTipText(GiaoDien.ngayVN(giaTri));
            nut.setEnabled(!giaTri.isBefore(LocalDate.now()));
            nut.addActionListener(
                    e -> {
                        ngay.setText(GiaoDien.ngayVN(giaTri));
                        lich.dispose();
                    });
            luoi.add(nut);
        }
        luoi.revalidate();
        luoi.repaint();
    }

    public void chonPhanCong(String maCanChon) {
        txtTim.setText("");
        loc.setSelectedIndex(0);
        loadDataToTable();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (maCanChon.equals(model.getValueAt(i, 0))) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private String formatGia(double gia) {
        return until.InHoaDon.tien(gia);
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

    private void ganPhimTat(boolean admin) {
        GiaoDien.phimTatChuan(
                this, null, admin ? btnPhan : null, admin ? btnXoa : null, btnTai, txtTim);
    }
}
