package gui;

import bus.BaoCao_BUS;
import bus.PhieuNhapHang_BUS;
import bus.SanPham_BUS;

import connectDB.ConnectDB;

import entity.HoaDon;
import entity.SanPham;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình Báo cáo doanh số cá nhân dành riêng cho Nhân viên bán hàng (BAN_HANG).
 * Chỉ hiển thị hóa đơn và khoản hoàn thuộc ca của chính nhân viên đang đăng nhập;
 * tuyệt đối không hiển thị giá vốn, lợi nhuận gộp hay doanh số nhân viên khác.
 */
public class BaoCaoNhanVien_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER,
            DANGER = GiaoDien.ERROR;

    private final TaiKhoan tk;
    private final BaoCao_BUS baoCaoBUS = new BaoCao_BUS();
    private final SanPham_BUS sanPhamBUS = new SanPham_BUS();

    private final JComboBox<String> cboKyNhanh =
            new JComboBox<>(
                    new String[] {
                        "Hôm nay",
                        "7 ngày qua",
                        "30 ngày qua",
                        "Tháng này",
                        "Toàn bộ dữ liệu",
                        "Tùy chọn"
                    });
    private final JTextField tu =
            new JTextField(GiaoDien.ngayVN(LocalDate.now().withDayOfMonth(1)), 10);
    private final JTextField den = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 10);
    private final JComboBox<String> cboLoaiHang = new JComboBox<>(new String[] {"Tất cả"});
    private final JComboBox<String> cboThuongHieu = new JComboBox<>(new String[] {"Tất cả"});

    private final JButton btnTai = GiaoDien.nutChinh("Lập báo cáo"),
            btnXuatPDF = GiaoDien.nutVang("Xuất PDF (JasperReports)"),
            btnXuatCSV = GiaoDien.nut("Xuất CSV");

    private final JLabel lblKpiThu = GiaoDien.nhan("0 đ", 20, true, PRIMARY),
            lblPhuThu = GiaoDien.nhan("0 đơn · TB 0 đ/đơn", 12, false, MUTED),
            lblKpiHoan = GiaoDien.nhan("0 đ", 20, true, DANGER),
            lblPhuHoan = GiaoDien.nhan("Tỷ lệ hoàn: 0%", 12, false, MUTED),
            lblKpiThuan = GiaoDien.nhan("0 đ", 20, true, new Color(0x1D4ED8)),
            lblPhuThuan = GiaoDien.nhan("Thu sau hoàn (gồm VAT)", 12, false, MUTED);

    private List<Object[]> duLieuTheoNgay = new ArrayList<>();
    private boolean dangNapComboLoc;

    private final BieuDoCaNhanPanel pnlBieuDoNgay = new BieuDoCaNhanPanel();

    private final DefaultTableModel model =
                    taoModel(
                            "Ngày ca",
                            "Hình thức",
                            "Số đơn thu",
                            "Tiền thu",
                            "Tiền hoàn",
                            "Thu sau hoàn"),
            modelSP =
                    taoModel(
                            "Mã SP",
                            "Sản phẩm",
                            "Ngành hàng",
                            "SL bán",
                            "SL tặng",
                            "SL trả",
                            "Tiền hoàn gồm VAT",
                            "Doanh thu hàng");

    private final JTable table = GiaoDien.bang(model), tableSP = GiaoDien.bang(modelSP);
    private final JTabbedPane tabs = new JTabbedPane();

    public BaoCaoNhanVien_GUI(TaiKhoan tk) {
        this.tk = tk;
        GiaoDien.boCuc(this);

        cboKyNhanh.setPreferredSize(new Dimension(152, 36));
        cboLoaiHang.setPreferredSize(new Dimension(136, 36));
        cboThuongHieu.setPreferredSize(new Dimension(126, 36));
        cboKyNhanh.setSelectedIndex(3);

        JPanel thanhLocTrai =
                GiaoDien.dong(
                        GiaoDien.nhan("Kỳ nhanh:", 13, true, TEXT),
                        cboKyNhanh,
                        GiaoDien.nhan("Từ:", 13, false, MUTED),
                        tu,
                        GiaoDien.nhan("Đến:", 13, false, MUTED),
                        den,
                        GiaoDien.nhan("Ngành:", 13, false, MUTED),
                        cboLoaiHang,
                        GiaoDien.nhan("Hãng:", 13, false, MUTED),
                        cboThuongHieu);
        JPanel thanhNutPhai = GiaoDien.dong(btnTai, btnXuatPDF, btnXuatCSV);

        JPanel boLoc = new JPanel(new BorderLayout(8, 6));
        boLoc.setOpaque(false);
        boLoc.add(thanhLocTrai, BorderLayout.CENTER);
        boLoc.add(thanhNutPhai, BorderLayout.EAST);

        JPanel luoiKpi = new JPanel(new GridLayout(1, 3, 10, 0));
        luoiKpi.setOpaque(false);
        luoiKpi.add(taoTheKpi("TIỀN THU CỦA BẠN", lblKpiThu, lblPhuThu, new Color(0xECFDF5)));
        luoiKpi.add(
                taoTheKpi("HOÀN TRẢ (CA CỦA BẠN)", lblKpiHoan, lblPhuHoan, new Color(0xFEF2F2)));
        luoiKpi.add(
                taoTheKpi(
                        "DOANH THU THUẦN CÁ NHÂN", lblKpiThuan, lblPhuThuan, new Color(0xEFF6FF)));

        JPanel phanDau = new JPanel(new BorderLayout(0, 10));
        phanDau.setOpaque(false);
        phanDau.add(
                GiaoDien.the("Bộ lọc & Xuất báo cáo doanh số cá nhân", boLoc, null),
                BorderLayout.NORTH);
        phanDau.add(luoiKpi, BorderLayout.CENTER);
        add(phanDau, BorderLayout.NORTH);

        tabs.addTab(
                "Biểu đồ doanh số cá nhân",
                GiaoDien.the(
                        "Biểu đồ cột: Tiền thu & Hoàn trả theo ngày của bạn",
                        pnlBieuDoNgay,
                        null));
        tabs.addTab("Tiền thu & Hoàn trả của bạn", GiaoDien.cuon(table));
        tabs.addTab("Sản phẩm bạn đã bán", GiaoDien.cuon(tableSP));

        add(
                GiaoDien.the(
                        "Chi tiết doanh số bán hàng cá nhân",
                        tabs,
                        GiaoDien.ghiChu(
                                "Chỉ hiển thị hóa đơn và khoản hoàn thuộc ca làm việc của bạn."
                                        + " Giá vốn, lợi nhuận gộp và báo cáo toàn siêu thị chỉ dành cho Quản lý.")),
                BorderLayout.CENTER);

        GiaoDien.trangTri(this);

        cboKyNhanh.addActionListener(e -> apDungKyNhanh());
        cboLoaiHang.addActionListener(
                e -> {
                    if (!dangNapComboLoc) loadDataToTable();
                });
        cboThuongHieu.addActionListener(
                e -> {
                    if (!dangNapComboLoc) loadDataToTable();
                });
        btnTai.addActionListener(this);
        btnXuatPDF.addActionListener(this);
        btnXuatCSV.addActionListener(this);

        GiaoDien.phimTat(this, "F5", btnTai);
        GiaoDien.phimTat(this, "ctrl P", btnXuatPDF);
        napDanhMucLoc();
        loadDataToTable();
    }

    private JPanel taoTheKpi(String tieuDe, JLabel lblChinh, JLabel lblPhu, Color mauNen) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(mauNen);
        p.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1, true),
                        new EmptyBorder(10, 12, 10, 12)));
        p.add(GiaoDien.nhan(tieuDe, 11, true, MUTED), BorderLayout.NORTH);
        p.add(lblChinh, BorderLayout.CENTER);
        p.add(lblPhu, BorderLayout.SOUTH);
        return p;
    }

    private void napDanhMucLoc() {
        dangNapComboLoc = true;
        try {
            cboLoaiHang.removeAllItems();
            cboThuongHieu.removeAllItems();
            cboLoaiHang.addItem("Tất cả");
            cboThuongHieu.addItem("Tất cả");
            List<SanPham> dsSP = sanPhamBUS.getAllSanPham();
            List<String> dsLoai = new ArrayList<>();
            List<String> dsHang = new ArrayList<>();
            for (int i = 0; i < dsSP.size(); i++) {
                SanPham sp = dsSP.get(i);
                if (sp.getLoaiHang() != null && !dsLoai.contains(sp.getLoaiHang())) {
                    dsLoai.add(sp.getLoaiHang());
                    cboLoaiHang.addItem(sp.getLoaiHang());
                }
                if (sp.getThuongHieu() != null && !dsHang.contains(sp.getThuongHieu())) {
                    dsHang.add(sp.getThuongHieu());
                    cboThuongHieu.addItem(sp.getThuongHieu());
                }
            }
        } catch (Exception ignore) {
        } finally {
            dangNapComboLoc = false;
        }
    }

    private void apDungKyNhanh() {
        int idx = cboKyNhanh.getSelectedIndex();
        if (idx == 5) return;
        LocalDate homNay = LocalDate.now();
        LocalDate a = homNay;
        LocalDate b = homNay;
        if (idx == 1) {
            a = homNay.minusDays(6);
        } else if (idx == 2) {
            a = homNay.minusDays(29);
        } else if (idx == 3) {
            a = homNay.withDayOfMonth(1);
        } else if (idx == 4) {
            a = LocalDate.of(2026, 1, 1);
            b = homNay.plusDays(1);
        }
        tu.setText(GiaoDien.ngayVN(a));
        den.setText(GiaoDien.ngayVN(b));
        loadDataToTable();
    }

    public void loadDataToTable() {
        model.setRowCount(0);
        modelSP.setRowCount(0);
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            LocalDate a = GiaoDien.docNgayVN(tu.getText(), "Từ ngày");
            LocalDate b = GiaoDien.docNgayVN(den.getText(), "Đến ngày");
            String loaiLoc = String.valueOf(cboLoaiHang.getSelectedItem());
            String hangLoc = String.valueOf(cboThuongHieu.getSelectedItem());

            List<Object[]> listDoanhThu = baoCaoBUS.doanhThuCaNhan(a, b, tk);
            double thu = 0.0;
            double hoan = 0.0;
            int tongDon = 0;
            for (int i = 0; i < listDoanhThu.size(); i++) {
                Object[] r = listDoanhThu.get(i);
                tongDon += ((Number) r[2]).intValue();
                thu = InHoaDon.tron(thu + ((Number) r[3]).doubleValue());
                hoan = InHoaDon.tron(hoan + ((Number) r[4]).doubleValue());
                model.addRow(
                        new Object[] {
                            GiaoDien.ngayVN(r[0]),
                            r[1],
                            r[2],
                            InHoaDon.tien(((Number) r[3]).doubleValue()),
                            InHoaDon.tien(((Number) r[4]).doubleValue()),
                            InHoaDon.tien(((Number) r[5]).doubleValue())
                        });
            }

            List<Object[]> dsSP = baoCaoBUS.sanPhamCaNhan(a, b, loaiLoc, hangLoc, tk);
            for (int i = 0; i < dsSP.size(); i++) {
                Object[] r = dsSP.get(i);
                modelSP.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[2],
                            r[3],
                            r[4],
                            r[5],
                            InHoaDon.tien(((Number) r[6]).doubleValue()),
                            InHoaDon.tien(((Number) r[7]).doubleValue())
                        });
            }

            double thuThuan = InHoaDon.tron(thu - hoan);
            double tyLeHoan = thu > 0 ? Math.round((hoan * 1000.0) / thu) / 10.0 : 0.0;
            double aov = tongDon > 0 ? HoaDon.lamTronTien(thu / tongDon) : 0.0;

            lblKpiThu.setText(InHoaDon.tien(thu) + " đ");
            lblPhuThu.setText(tongDon + " đơn · TB " + InHoaDon.tien(aov) + " đ/đơn");
            lblKpiHoan.setText(InHoaDon.tien(hoan) + " đ");
            lblPhuHoan.setText("Tỷ lệ hoàn trả: " + tyLeHoan + "%");
            lblKpiThuan.setText(InHoaDon.tien(thuThuan) + " đ");
            lblPhuThuan.setText("Thu sau hoàn (gồm VAT)");

            duLieuTheoNgay = baoCaoBUS.chuoiDoanhThuTheoNgay(listDoanhThu);
            pnlBieuDoNgay.repaint();
        } catch (SQLException e) {
            e.printStackTrace();
            if (isShowing()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Lỗi tải dữ liệu báo cáo cá nhân:\n" + e.getMessage(),
                        "Lỗi dữ liệu",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            if (isShowing()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập ngày đúng định dạng dd/MM/yyyy.\nChi tiết: " + e.getMessage(),
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void xuatPDFCaNhan() {
        try {
            String tuStr = tu.getText().trim().replace('/', '-').replaceAll("[^0-9-]", "");
            String denStr = den.getText().trim().replace('/', '-').replaceAll("[^0-9-]", "");
            String maNV = tk == null ? "NV" : tk.getNhanVien().getMaNhanVien();
            Path fileDich =
                    PhieuNhapHang_BUS.layDuongDanXuatMacDinh(
                            "BaoCaoCaNhan_" + maNV + "_" + tuStr + "_den_" + denStr + ".pdf");

            String tieuDePhu = "Kỳ báo cáo: " + tu.getText().trim() + " đến " + den.getText().trim();
            String nguoiLap =
                    "Nhân viên: "
                            + (tk == null
                                    ? "Nhân viên"
                                    : tk.getNhanVien().getHoTen() + " (" + maNV + ")")
                            + " · Ngành lọc: "
                            + cboLoaiHang.getSelectedItem();

            int tabIdx = tabs.getSelectedIndex();
            boolean laTabSP = (tabIdx == 2);
            DefaultTableModel nguon = laTabSP ? modelSP : model;
            String tenBang =
                    laTabSP
                            ? "BẢNG SẢN PHẨM BẠN ĐÃ BÁN TRONG KỲ"
                            : "BẢNG TIỀN THU & HOÀN TRẢ CÁ NHÂN THEO NGÀY CA";

            String[] flds = {
                "tieuDePhu",
                "nguoiLap",
                "kpiThu",
                "kpiHoan",
                "kpiThuan",
                "kpiLoiNhuan",
                "goiYDieuHanh",
                "tenBang",
                "h1",
                "h2",
                "h3",
                "h4",
                "h5",
                "h6",
                "c1",
                "c2",
                "c3",
                "c4",
                "c5",
                "c6"
            };

            String h1 = nguon.getColumnName(0);
            String h2 = nguon.getColumnName(1);
            String h3 = laTabSP ? "Bán / Tặng / Trả" : nguon.getColumnName(2);
            String h4 = laTabSP ? "Tiền hoàn (VAT)" : nguon.getColumnName(3);
            String h5 = laTabSP ? "Doanh thu hàng" : nguon.getColumnName(4);
            String h6 = laTabSP ? "Ngành hàng" : nguon.getColumnName(5);
            String ghiChuCaNhan =
                    "• Báo cáo doanh số cá nhân — chỉ tính hóa đơn & khoản hoàn thuộc ca của bạn.";

            List<Object[]> cacDong = new ArrayList<>();
            if (nguon.getRowCount() == 0) {
                cacDong.add(
                        new Object[] {
                            tieuDePhu,
                            nguoiLap,
                            lblKpiThu.getText(),
                            lblKpiHoan.getText(),
                            lblKpiThuan.getText(),
                            "—",
                            ghiChuCaNhan,
                            tenBang,
                            h1,
                            h2,
                            h3,
                            h4,
                            h5,
                            h6,
                            "—",
                            "Chưa có phát sinh trong kỳ",
                            "0",
                            "0",
                            "0",
                            "—"
                        });
            } else {
                for (int r = 0; r < nguon.getRowCount(); r++) {
                    String c1 = String.valueOf(nguon.getValueAt(r, 0));
                    String c2 = String.valueOf(nguon.getValueAt(r, 1));
                    String c3 =
                            laTabSP
                                    ? nguon.getValueAt(r, 3)
                                            + " / "
                                            + nguon.getValueAt(r, 4)
                                            + " / "
                                            + nguon.getValueAt(r, 5)
                                    : String.valueOf(nguon.getValueAt(r, 2));
                    String c4 =
                            laTabSP
                                    ? String.valueOf(nguon.getValueAt(r, 6))
                                    : String.valueOf(nguon.getValueAt(r, 3));
                    String c5 =
                            laTabSP
                                    ? String.valueOf(nguon.getValueAt(r, 7))
                                    : String.valueOf(nguon.getValueAt(r, 4));
                    String c6 =
                            laTabSP
                                    ? String.valueOf(nguon.getValueAt(r, 2))
                                    : String.valueOf(nguon.getValueAt(r, 5));
                    cacDong.add(
                            new Object[] {
                                tieuDePhu,
                                nguoiLap,
                                lblKpiThu.getText(),
                                lblKpiHoan.getText(),
                                lblKpiThuan.getText(),
                                "—",
                                ghiChuCaNhan,
                                tenBang,
                                h1,
                                h2,
                                h3,
                                h4,
                                h5,
                                h6,
                                c1,
                                c2,
                                c3,
                                c4,
                                c5,
                                c6
                            });
                }
            }

            File fOut =
                    InHoaDon.xuatJasperRaPDF(
                            "resource/report/BaoCaoQuanTri.jrxml", flds, cacDong, fileDich.toFile());
            try {
                InHoaDon.moFilePDF(fOut);
            } catch (Exception ignore) {
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Đã xuất Báo cáo cá nhân PDF thành công!\nĐường dẫn: " + fOut.getAbsolutePath(),
                    "Xuất báo cáo cá nhân",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            thongBaoLoi(this, ex);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(btnTai)) {
            cboKyNhanh.setSelectedIndex(5);
            loadDataToTable();
            return;
        }
        if (e.getSource().equals(btnXuatPDF)) {
            xuatPDFCaNhan();
            return;
        }
        try {
            JFileChooser f = new JFileChooser();
            f.setSelectedFile(new File("BaoCaoCaNhan.csv"));
            if (f.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            if (f.getSelectedFile().exists()
                    && JOptionPane.showConfirmDialog(
                                    this, "Ghi đè file đã có?", "Xác nhận", JOptionPane.YES_NO_OPTION)
                            != JOptionPane.YES_OPTION) {
                return;
            }
            DefaultTableModel m = tabs.getSelectedIndex() == 2 ? modelSP : model;
            StringBuilder s = new StringBuilder("\ufeff");
            for (int r = -1; r < m.getRowCount(); r++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) s.append(',');
                    String v = String.valueOf(r < 0 ? m.getColumnName(c) : m.getValueAt(r, c));
                    s.append('"').append(v.replace("\"", "\"\"")).append('"');
                }
                s.append('\n');
            }
            Files.writeString(f.getSelectedFile().toPath(), s.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Đã xuất bảng CSV thành công.");
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    private static DefaultTableModel taoModel(String... cot) {
        return new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private static void thongBaoLoi(Component c, Exception e) {
        JOptionPane.showMessageDialog(
                c, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    /** Biểu đồ cột đôi: Tiền thu (xanh lá) & Hoàn trả (đỏ cam) theo ngày ca của nhân viên. */
    private final class BieuDoCaNhanPanel extends JPanel {
        BieuDoCaNhanPanel() {
            setOpaque(true);
            setBackground(SURFACE);
            setPreferredSize(new Dimension(420, 240));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (duLieuTheoNgay == null || duLieuTheoNgay.isEmpty()) {
                g.setColor(MUTED);
                g.setFont(GiaoDien.phong(Font.ITALIC, 13));
                String msg = "Chưa có giao dịch thu/hoàn cá nhân trong khoảng thời gian này.";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(msg, Math.max(12, (w - fm.stringWidth(msg)) / 2), h / 2);
                g.dispose();
                return;
            }

            int padL = 76;
            int padR = 20;
            int padT = 28;
            int padB = 34;
            int cw = Math.max(80, w - padL - padR);
            int ch = Math.max(80, h - padT - padB);

            double maxVal = 1.0;
            for (int i = 0; i < duLieuTheoNgay.size(); i++) {
                Object[] r = duLieuTheoNgay.get(i);
                double thu = ((Number) r[1]).doubleValue();
                double hoan = ((Number) r[2]).doubleValue();
                if (thu > maxVal) maxVal = thu;
                if (hoan > maxVal) maxVal = hoan;
            }

            g.setFont(GiaoDien.phong(Font.PLAIN, 11));
            for (int step = 0; step <= 4; step++) {
                int y = padT + ch - (ch * step) / 4;
                g.setColor(new Color(0xE2E8F0));
                g.drawLine(padL, y, padL + cw, y);
                g.setColor(MUTED);
                double val = (maxVal * step) / 4.0;
                String lbl = val >= 1_000_000 ? String.format("%.1fTr", val / 1_000_000.0) : InHoaDon.tien(val);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(lbl, padL - fm.stringWidth(lbl) - 6, y + 4);
            }

            int n = duLieuTheoNgay.size();
            int nhomW = Math.max(24, cw / n);
            int barW = Math.max(8, Math.min(26, (nhomW - 10) / 2));

            for (int i = 0; i < n; i++) {
                Object[] r = duLieuTheoNgay.get(i);
                double thu = ((Number) r[1]).doubleValue();
                double hoan = ((Number) r[2]).doubleValue();
                int gx = padL + i * nhomW + (nhomW - barW * 2 - 4) / 2;

                int hThu = (int) Math.round((thu / maxVal) * ch);
                int hHoan = (int) Math.round((hoan / maxVal) * ch);

                g.setColor(PRIMARY);
                g.fillRoundRect(gx, padT + ch - hThu, barW, hThu, 4, 4);
                g.setColor(DANGER);
                g.fillRoundRect(gx + barW + 4, padT + ch - hHoan, barW, hHoan, 4, 4);

                String ngay = GiaoDien.ngayVN(r[0]);
                if (ngay.length() >= 5) ngay = ngay.substring(0, 5);
                g.setColor(TEXT);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(ngay, gx + barW - fm.stringWidth(ngay) / 2, padT + ch + 18);
            }

            g.setColor(PRIMARY);
            g.fillRect(padL, 8, 10, 10);
            g.setColor(TEXT);
            g.drawString("Tiền thu của bạn", padL + 14, 17);
            g.setColor(DANGER);
            g.fillRect(padL + 135, 8, 10, 10);
            g.setColor(TEXT);
            g.drawString("Tiền hoàn (ca của bạn)", padL + 149, 17);
            g.dispose();
        }
    }
}
