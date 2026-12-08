package gui;

import bus.ChiTietHoaDon_BUS;
import bus.HoaDon_BUS;
import bus.KhachHang_BUS;

import entity.ChiTietHoaDon;
import entity.HoaDon;
import entity.KhachHang;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ThanhToan_GUI extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            MUTED = GiaoDien.MUTED,
            ERROR = GiaoDien.ERROR;

    private final String ma;
    private final TaiKhoan tk;
    private final HoaDon hoaDon;
    private final List<ChiTietHoaDon> dsChiTiet;
    private final double total;
    private boolean daThanhToan;
    private final JComboBox<String> hinhThuc =
            new JComboBox<>(new String[] {"Tiền mặt", "Chuyển khoản QR"});
    private final JTextField tienNhan = new JTextField(16);
    private final JLabel lblTienThua = new JLabel("Nhập số tiền khách đưa.");
    private final JCheckBox daNhan =
            new JCheckBox("Đã kiểm tra tiền chuyển khoản vào tài khoản cửa hàng");
    private final JCheckBox chkInBill =
            new JCheckBox("Tự động in ra máy in bill ngay sau khi thanh toán", true);
    private final JComboBox<String> cboKhoGiay =
            new JComboBox<>(
                    new String[] {"Khổ bill 80mm (K80)", "Khổ bill 58mm (K58)"});
    private final JComboBox<String> cboMayIn = new JComboBox<>();
    private final JButton btnTaiMayIn = taoNut("Làm mới máy in");
    private final JButton btnDungSoTien = GiaoDien.nutVang("Đúng số tiền"),
            btnQR = GiaoDien.nutVang("Hiện mã VietQR"),
            btnXemTruoc = taoNut("Xem trước hóa đơn"),
            btnTra = GiaoDien.nutChinh("THANH TOÁN & IN HÓA ĐƠN"),
            btnDong = taoNut("Để sau");

    public ThanhToan_GUI(Frame chu, String ma, TaiKhoan tk) throws Exception {
        super(chu, "Xác nhận thanh toán", true);
        this.ma = ma;
        this.tk = tk;
        HoaDon h = new HoaDon_BUS().tim(ma);
        if (h == null || !"Chưa thanh toán".equals(h.getTrangThaiThanhToan()))
            throw new IllegalArgumentException(
                    "Hóa đơn không tồn tại hoặc không còn chờ thanh toán.");
        if (tk != null && tk.getNhanVien() != null) {
            h.setNhanVien(tk.getNhanVien());
        }
        if (h.getKhachHang() != null && h.getKhachHang().getMaKhachHang() != null) {
            KhachHang kh = new KhachHang_BUS().timTheoMa(h.getKhachHang().getMaKhachHang());
            if (kh != null) {
                h.setKhachHang(kh);
            }
        }
        this.hoaDon = h;
        this.dsChiTiet = new ChiTietHoaDon_BUS().getTheoHoaDon(ma);
        total = h.getTongThanhToan(dsChiTiet);

        JPanel p = new JPanel();
        GiaoDien.boCuc(p);
        JLabel soTien = new JLabel(formatGia(total) + " đ");
        soTien.setFont(GiaoDien.phong(Font.BOLD, 30));
        soTien.setForeground(PRIMARY);

        String tenKM =
                h.getKhuyenMai() == null
                        ? "Không áp dụng khuyến mãi"
                        : h.getKhuyenMai().getTenChuongTrinh();
        double lamTron = h.getDieuChinhLamTron(dsChiTiet);
        String mucLamTron =
                Math.abs(lamTron) >= 0.005
                        ? ("  ·  Làm tròn: "
                                + (lamTron > 0 ? "+" : "")
                                + formatGia(lamTron)
                                + " đ")
                        : "";
        JLabel lblTomTat =
                GiaoDien.nhan(
                        "Tiền hàng: "
                                + formatGia(h.getTongTienHang(dsChiTiet))
                                + " đ  ·  Khuyến mãi ("
                                + tenKM
                                + "): -"
                                + formatGia(h.getTongGiamKhuyenMai(dsChiTiet))
                                + " đ  ·  Điểm: -"
                                + formatGia(h.getTienGiamTuDiem())
                                + " đ  ·  VAT: "
                                + formatGia(h.getTienVAT(dsChiTiet))
                                + " đ"
                                + mucLamTron,
                        12,
                        false,
                        MUTED);

        JPanel tongTien = GiaoDien.the("TỔNG CẦN THANH TOÁN", soTien, lblTomTat);
        tongTien.setBackground(GiaoDien.PRIMARY_SOFT);
        JPanel form =
                GiaoDien.form(
                        1,
                        "Hình thức thanh toán",
                        hinhThuc,
                        "Tiền khách đưa (đ)",
                        GiaoDien.bocONhapTien(tienNhan),
                        "Khổ giấy máy in bill",
                        cboKhoGiay);
        JPanel dongMayIn = new JPanel(new BorderLayout(8, 0));
        dongMayIn.setOpaque(false);
        dongMayIn.add(cboMayIn, BorderLayout.CENTER);
        dongMayIn.add(btnTaiMayIn, BorderLayout.EAST);

        lblTienThua.setForeground(MUTED);
        chkInBill.setOpaque(false);
        JPanel noiDung =
                GiaoDien.doc(
                        form,
                        lblTienThua,
                        taoDong(btnDungSoTien, btnQR),
                        daNhan,
                        chkInBill,
                        dongMayIn);
        p.add(tongTien, BorderLayout.NORTH);
        javax.swing.JScrollPane cuon = new javax.swing.JScrollPane(
                GiaoDien.the("Thông tin thanh toán & Máy in hóa đơn", noiDung, null));
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(16);
        p.add(cuon, BorderLayout.CENTER);
        p.add(taoDong(btnTra, btnXemTruoc, btnDong), BorderLayout.SOUTH);
        setContentPane(p);
        GiaoDien.trangTri(p);
        btnTra.setFont(GiaoDien.phong(Font.BOLD, 15));
        btnTra.setPreferredSize(new java.awt.Dimension(260, 44));
        int khoMacDinh = until.ThietLap.docInt("print.paper", 80, 58, 80);
        cboKhoGiay.setSelectedIndex(khoMacDinh == 58 ? 1 : 0);
        cboKhoGiay.addActionListener(
                ev -> {
                    try {
                        until.ThietLap.luu(
                                "print.paper", cboKhoGiay.getSelectedIndex() == 1 ? "58" : "80");
                    } catch (Exception ignore) {
                    }
                });
        napDanhSachMayIn();
        tienNhan.setToolTipText("Nhập bội số của 1.000 đồng. Ví dụ 1.000.000.");
        btnDungSoTien.addActionListener(this);
        btnQR.addActionListener(this);
        btnTaiMayIn.addActionListener(this);
        chkInBill.addActionListener(this);
        btnXemTruoc.addActionListener(this);
        btnTra.addActionListener(this);
        btnDong.addActionListener(this);
        hinhThuc.addActionListener(this);
        tienNhan.getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {
                            @Override
                            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                                hienTienThua();
                            }

                            @Override
                            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                                hienTienThua();
                            }

                            @Override
                            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                                hienTienThua();
                            }
                        });
        capNhatHinhThuc();
        java.awt.GraphicsConfiguration manHinh = getGraphicsConfiguration();
        java.awt.Rectangle vung = manHinh.getBounds();
        java.awt.Insets le = getToolkit().getScreenInsets(manHinh);
        setSize(Math.min(760, vung.width - le.left - le.right),
                Math.min(725, vung.height - le.top - le.bottom));
        setLocationRelativeTo(chu);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(btnTra);
        GiaoDien.phimTat(getRootPane(), "ESCAPE", btnDong);
        GiaoDien.phimTat(getRootPane(), "F2", btnQR);
        GiaoDien.phimTat(getRootPane(), "F4", btnXemTruoc);
    }

    public boolean daThanhToan() {
        return daThanhToan;
    }

    public void chonHinhThuc(String ten) {
        hinhThuc.setSelectedItem(ten);
    }

    private void napDanhSachMayIn() {
        cboMayIn.removeAllItems();
        List<String> dsMay = InHoaDon.danhSachTenMayIn();
        if (dsMay.isEmpty()) {
            cboMayIn.addItem("(Chưa cắm máy in — xem trước bill trên màn hình)");
        } else {
            for (int i = 0; i < dsMay.size(); i++) {
                cboMayIn.addItem(dsMay.get(i));
            }
        }
        boolean batIn = chkInBill.isSelected();
        cboMayIn.setEnabled(batIn);
        cboKhoGiay.setEnabled(batIn);
        btnTaiMayIn.setEnabled(batIn);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnDong)) {
                dispose();
            } else if (o.equals(btnXemTruoc)) {
                hienThiXemTruocHoaDon();
            } else if (o.equals(btnTaiMayIn) || o.equals(chkInBill)) {
                napDanhSachMayIn();
            } else if (o.equals(hinhThuc)) {
                capNhatHinhThuc();
            } else if (o.equals(btnDungSoTien)) {
                tienNhan.setText(formatGia(total));
                tienNhan.requestFocusInWindow();
            } else if (o.equals(btnQR)) {
                if (hienThiDialogQR()) {
                    daNhan.setSelected(true);
                    btnTra.doClick();
                }
            } else if (o.equals(btnTra)) {
                String ht = (String) hinhThuc.getSelectedItem();
                double nhan = 0.0;
                if ("Tiền mặt".equals(ht)) {
                    String raw = tienNhan.getText() == null ? "" : tienNhan.getText().trim();
                    if (raw.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Vui lòng nhập số tiền khách đưa trước khi thanh toán.");
                    }
                    try {
                        nhan = InHoaDon.soTien(raw);
                    } catch (NumberFormatException nfe) {
                        throw new IllegalArgumentException(
                                "Số tiền khách đưa không hợp lệ. Vui lòng chỉ nhập chữ số (bội số của 1.000 đ).");
                    }
                }
                btnTra.setEnabled(false);
                double thua = new HoaDon_BUS().thanhToan(ma, ht, nhan, daNhan.isSelected(), total, tk);
                daThanhToan = true;
                String thongBao =
                        "Thanh toán thành công. Tiền thừa: " + formatGia(thua) + " đ";
                boolean moXemTruocSauKhiThanhToan = false;
                if (chkInBill.isSelected()) {
                    try {
                        boolean kho80 = cboKhoGiay.getSelectedIndex() == 0;
                        String tenMay =
                                cboMayIn.getSelectedItem() == null
                                        ? null
                                        : cboMayIn.getSelectedItem().toString();
                        Object[] kqIn =
                                InHoaDon.xuatVaInBillNhiet(ma, kho80, tenMay, nhan, thua, true);
                        boolean daInVatLy = Boolean.TRUE.equals(kqIn[1]);
                        thongBao += "\n" + kqIn[2];
                        if (!daInVatLy) {
                            moXemTruocSauKhiThanhToan = true;
                        }
                    } catch (Exception | LinkageError loiBill) {
                        thongBao += "\nLỗi gửi lệnh máy in bill: " + loiBill.getMessage();
                    }
                }
                JOptionPane.showMessageDialog(this, thongBao);
                if (moXemTruocSauKhiThanhToan) {
                    try {
                        InHoaDon.hienHopThoaiXemTruocVaInHoaDon(this, ma, nhan, thua);
                    } catch (Exception ignore) {
                    }
                }
                dispose();
            }
        } catch (Exception ex) {
            btnTra.setEnabled(true);
            thongBaoLoi(this, ex);
        }
    }

    private void hienThiXemTruocHoaDon() {
        String htCu = hoaDon.getHinhThucThanhToan();
        String htChon = (String) hinhThuc.getSelectedItem();
        hoaDon.setHinhThucThanhToan(htChon);
        double nhan = 0.0;
        double thua = 0.0;
        if ("Tiền mặt".equals(htChon)) {
            String raw = tienNhan.getText() == null ? "" : tienNhan.getText().trim();
            if (!raw.isEmpty()) {
                try {
                    double giaTri = InHoaDon.soTien(raw);
                    if (InHoaDon.soSanhTien(giaTri, total) >= 0) {
                        nhan = giaTri;
                        thua = InHoaDon.tron(giaTri - total);
                    }
                } catch (NumberFormatException ignore) {
                }
            }
        }
        try {
            InHoaDon.hienHopThoaiXemTruocVaInHoaDon(this, hoaDon, dsChiTiet, nhan, thua, false);
        } catch (Exception | LinkageError ex) {
            String noiDung = InHoaDon.noiDung(hoaDon, dsChiTiet);
            if ("Tiền mặt".equals(htChon) && nhan > 0) {
                noiDung +=
                        "\n\nKhách đưa: "
                                + formatGia(nhan)
                                + " đ  |  Tiền thừa: "
                                + formatGia(thua)
                                + " đ";
            }
            javax.swing.JTextArea text = new javax.swing.JTextArea(noiDung, 25, 65);
            text.setEditable(false);
            text.setFont(GiaoDien.phong(Font.PLAIN, 13));
            text.setCaretPosition(0);
            JOptionPane.showMessageDialog(
                    this,
                    new javax.swing.JScrollPane(text),
                    "Xem trước hóa đơn — " + ma,
                    JOptionPane.PLAIN_MESSAGE);
        } finally {
            hoaDon.setHinhThucThanhToan(htCu);
        }
    }

    private boolean hienThiDialogQR() throws Exception {
        java.awt.image.BufferedImage img = InHoaDon.taoQR(ma, total);
        final boolean[] daNhanTien = {false};
        JDialog qrDialog = new JDialog(this, "Quét mã chuyển khoản", true);
        JPanel p = new JPanel();
        GiaoDien.boCuc(p);
        double tyLe = Math.min(360.0 / img.getWidth(), 420.0 / img.getHeight());
        JLabel anh =
                new JLabel(
                        new ImageIcon(
                                img.getScaledInstance(
                                        Math.max(1, (int) (img.getWidth() * tyLe)),
                                        Math.max(1, (int) (img.getHeight() * tyLe)),
                                        Image.SCALE_SMOOTH)));
        JLabel tieuDe =
                new JLabel("Mời khách quét mã - " + formatGia(total) + " đ", JLabel.CENTER);
        JButton xacNhan = GiaoDien.nutChinh("XÁC NHẬN: TÔI ĐÃ NHẬN TIỀN");
        JButton dong = taoNut("Đóng / để sau");
        xacNhan.addActionListener(
                a -> {
                    daNhanTien[0] = true;
                    qrDialog.dispose();
                });
        dong.addActionListener(a -> qrDialog.dispose());
        xacNhan.setToolTipText("Kiểm tra giao dịch vào tài khoản cửa hàng trước khi xác nhận.");
        p.add(GiaoDien.doc(tieuDe, new JLabel("Hóa đơn: " + ma)), BorderLayout.NORTH);
        p.add(anh, BorderLayout.CENTER);
        p.add(taoDong(xacNhan, dong), BorderLayout.SOUTH);
        GiaoDien.trangTri(p);
        qrDialog.setContentPane(p);
        qrDialog.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        qrDialog.setSize(540, 660);
        qrDialog.setLocationRelativeTo(this);
        GiaoDien.phimTat(qrDialog.getRootPane(), "ESCAPE", dong);
        qrDialog.setVisible(true);
        return daNhanTien[0];
    }

    private void capNhatHinhThuc() {
        boolean tienMat = hinhThuc.getSelectedIndex() == 0;
        tienNhan.setEnabled(tienMat);
        btnDungSoTien.setEnabled(tienMat);
        btnQR.setEnabled(!tienMat);
        daNhan.setEnabled(!tienMat);
        daNhan.setSelected(false);
        if (tienMat) {
            hienTienThua();
            tienNhan.requestFocusInWindow();
        } else {
            lblTienThua.setForeground(MUTED);
            lblTienThua.setText("Xác nhận sau khi đã nhận tiền vào tài khoản cửa hàng.");
        }
    }

    private void hienTienThua() {
        if (hinhThuc.getSelectedIndex() != 0) return;
        try {
            double nhan = InHoaDon.soTien(tienNhan.getText());
            if (!HoaDon.laBoiCuaNghin(nhan)) {
                lblTienThua.setForeground(ERROR);
                lblTienThua.setText("Tiền khách đưa phải là bội số của 1.000 đồng.");
                return;
            }
            double thua = HoaDon.tinhTienThua(nhan, total);
            lblTienThua.setForeground(thua < 0 ? ERROR : PRIMARY);
            lblTienThua.setText(
                    (thua < 0 ? "Còn thiếu: " : "Tiền trả lại: ")
                            + formatGia(Math.abs(thua))
                            + " đ");
        } catch (NumberFormatException e) {
            lblTienThua.setForeground(MUTED);
            lblTienThua.setText("Nhập số tiền khách đưa.");
        }
    }

    private String formatGia(double gia) {
        return InHoaDon.tien(gia);
    }

    private JPanel taoDong(Component... cs) {
        return GiaoDien.dong(cs);
    }

    private void thongBaoLoi(Component c, Exception e) {
        JOptionPane.showMessageDialog(
                c, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private JButton taoNut(String t) {
        return GiaoDien.nut(t);
    }
}
