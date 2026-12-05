package gui;

import bus.ChiTietHoaDon_BUS;
import bus.HoaDon_BUS;

import entity.ChiTietHoaDon;
import entity.HoaDon;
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
                    new String[] {"Khổ bill 80mm (K80 - Bách Hóa Xanh)", "Khổ bill 58mm (K57)"});
    private final JComboBox<String> cboMayIn = new JComboBox<>();
    private final JButton btnTaiMayIn = taoNut("Làm mới máy in");
    private final JButton btnDungSoTien = GiaoDien.nutVang("Đúng số tiền"),
            btnQR = GiaoDien.nutVang("Hiện mã VietQR"),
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
        List<ChiTietHoaDon> dsChiTiet = new ChiTietHoaDon_BUS().getTheoHoaDon(ma);
        total = h.getTongThanhToan(dsChiTiet);

        JPanel p = new JPanel();
        GiaoDien.boCuc(p);
        JLabel soTien = new JLabel(formatGia(total) + " VND");
        soTien.setFont(GiaoDien.phong(Font.BOLD, 30));
        soTien.setForeground(PRIMARY);

        String tenKM =
                h.getKhuyenMai() == null
                        ? "Không áp dụng KM"
                        : h.getKhuyenMai().getTenChuongTrinh();
        JLabel lblTomTat =
                GiaoDien.nhan(
                        "Tiền hàng: "
                                + formatGia(h.getTongTienHang(dsChiTiet))
                                + " đ  ·  KM ("
                                + tenKM
                                + "): -"
                                + formatGia(h.getTongGiamKhuyenMai(dsChiTiet))
                                + " đ  ·  Điểm: -"
                                + formatGia(h.getTienGiamTuDiem())
                                + " đ  ·  VAT: "
                                + formatGia(h.getTienVAT(dsChiTiet))
                                + " đ",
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
                        "Tiền khách đưa (VND)",
                        tienNhan,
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
        p.add(GiaoDien.the("Thông tin thanh toán & Máy in hóa đơn", noiDung, null), BorderLayout.CENTER);
        p.add(taoDong(btnTra, btnDong), BorderLayout.SOUTH);
        setContentPane(p);
        GiaoDien.trangTri(p);
        btnTra.setFont(GiaoDien.phong(Font.BOLD, 15));
        btnTra.setPreferredSize(new java.awt.Dimension(260, 44));
        napDanhSachMayIn();
        tienNhan.setToolTipText("Ví dụ: 1000000 hoặc 1,000,000");
        btnDungSoTien.addActionListener(this);
        btnQR.addActionListener(this);
        btnTaiMayIn.addActionListener(this);
        chkInBill.addActionListener(this);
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
        setSize(760, 725);
        setResizable(false);
        setLocationRelativeTo(chu);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(btnTra);
        GiaoDien.phimTat(getRootPane(), "ESCAPE", btnDong);
        GiaoDien.phimTat(getRootPane(), "F2", btnQR);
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
            cboMayIn.addItem("(Chưa cắm máy in — chỉ lưu & mở bản xem trước Bill 80mm)");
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
                double nhan = "Tiền mặt".equals(ht) ? InHoaDon.soTien(tienNhan.getText()) : 0.0;
                btnTra.setEnabled(false);
                double thua = new HoaDon_BUS().thanhToan(ma, ht, nhan, daNhan.isSelected(), tk);
                daThanhToan = true;
                String thongBao =
                        "Thanh toán thành công. Tiền thừa: " + formatGia(thua) + " VND";
                java.io.File pdf = null;
                try {
                    pdf = InHoaDon.xuatFilePDF(ma);
                } catch (Exception | LinkageError ignorePdf) {
                }

                if (chkInBill.isSelected()) {
                    try {
                        boolean kho80 = cboKhoGiay.getSelectedIndex() == 0;
                        String tenMay =
                                cboMayIn.getSelectedItem() == null
                                        ? null
                                        : cboMayIn.getSelectedItem().toString();
                        Object[] kqIn =
                                InHoaDon.xuatVaInBillNhiet(ma, kho80, tenMay, nhan, thua, true);
                        java.io.File billPdf = (java.io.File) kqIn[0];
                        boolean daInVatLy = Boolean.TRUE.equals(kqIn[1]);
                        thongBao += "\n" + kqIn[2];
                        if (!daInVatLy && billPdf != null) {
                            InHoaDon.moFilePDF(billPdf);
                        }
                    } catch (Exception | LinkageError loiBill) {
                        thongBao += "\nLỗi gửi lệnh máy in bill: " + loiBill.getMessage();
                        if (pdf != null) {
                            try {
                                InHoaDon.moFilePDF(pdf);
                            } catch (Exception ignore) {
                            }
                        }
                    }
                } else if (pdf != null) {
                    try {
                        if (!InHoaDon.moFilePDF(pdf)) {
                            thongBao += "\nPDF đã lưu: " + pdf.getAbsolutePath();
                        }
                    } catch (Exception ignore) {
                        thongBao += "\nPDF đã lưu: " + pdf.getAbsolutePath();
                    }
                }
                JOptionPane.showMessageDialog(this, thongBao);
                dispose();
            }
        } catch (Exception ex) {
            btnTra.setEnabled(true);
            thongBaoLoi(this, ex);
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
                new JLabel("Mời khách quét mã - " + formatGia(total) + " VND", JLabel.CENTER);
        JButton xacNhan = GiaoDien.nutChinh("XÁC NHẬN: TÔI ĐÃ NHẬN TIỀN");
        JButton dong = taoNut("Đóng / để sau");
        xacNhan.addActionListener(
                a -> {
                    daNhanTien[0] = true;
                    qrDialog.dispose();
                });
        dong.addActionListener(a -> qrDialog.dispose());
        p.add(GiaoDien.doc(tieuDe, new JLabel("Hóa đơn: " + ma)), BorderLayout.NORTH);
        p.add(anh, BorderLayout.CENTER);
        p.add(
                GiaoDien.doc(
                        GiaoDien.ghiChu(
                                "Kiểm tra giao dịch vào tài khoản cửa hàng trước khi xác nhận."),
                        taoDong(xacNhan, dong)),
                BorderLayout.SOUTH);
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
            double thua = HoaDon.tinhTienThua(InHoaDon.soTien(tienNhan.getText()), total);
            lblTienThua.setForeground(thua < 0 ? ERROR : PRIMARY);
            lblTienThua.setText(
                    (thua < 0 ? "Còn thiếu: " : "Tiền trả lại: ")
                            + formatGia(Math.abs(thua))
                            + " VND");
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
