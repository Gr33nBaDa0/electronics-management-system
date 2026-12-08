package gui;

import bus.BaoCao_BUS;
import bus.Dashboard_BUS;
import bus.PhieuNhapHang_BUS;

import connectDB.ConnectDB;

import entity.HoaDon;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BasicStroke;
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
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class BaoCao_GUI extends JPanel implements ActionListener {
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER,
            SUCCESS = GiaoDien.SUCCESS,
            DANGER = GiaoDien.DANGER,
            ACCENT = GiaoDien.ACCENT;

    private final TaiKhoan tk;
    private final MainFrame mainFrame;
    private final BaoCao_BUS baoCaoBUS = new BaoCao_BUS();
    private final Dashboard_BUS dashboardBUS = new Dashboard_BUS();

    private final JComboBox<String> cboKyNhanh =
            new JComboBox<>(
                    new String[] {
                        "30 ngày gần đây",
                        "Hôm nay",
                        "7 ngày gần đây",
                        "Tháng này",
                        "Năm nay",
                        "Tùy chọn ngày"
                    });
    private final JTextField tu = new JTextField(GiaoDien.ngayVN(LocalDate.now().minusDays(29)), 9),
            den = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 9);
    private final JComboBox<String> cboLoaiHang = new JComboBox<>(new String[] {"Tất cả"}),
            cboThuongHieu = new JComboBox<>(new String[] {"Tất cả"});

    private final JButton btnTai = GiaoDien.nutChinh("Lập báo cáo"),
            btnXuatPDF = GiaoDien.nutChinh("Xuất PDF (Jasper)"),
            btnXuat = GiaoDien.nut("Xuất bảng CSV"),
            btnMoKM = GiaoDien.nut("Mở Khuyến mãi xả tồn"),
            btnMoNhap = GiaoDien.nut("Lập Phiếu nhập kho"),
            btnVeDashboard = GiaoDien.nut("Xem Dashboard");

    // 5 thẻ KPI đầu trang
    private final JLabel lblKpiThu = GiaoDien.nhan("0 đ", 20, true, PRIMARY_DARK),
            lblPhuThu = GiaoDien.nhan("0 hóa đơn thanh toán", 12, false, MUTED),
            lblKpiHoan = GiaoDien.nhan("0 đ", 20, true, DANGER),
            lblPhuHoan = GiaoDien.nhan("Tỷ lệ hoàn: 0%", 12, false, MUTED),
            lblKpiThuan = GiaoDien.nhan("0 đ", 20, true, new Color(0x1D4ED8)),
            lblPhuThuan = GiaoDien.nhan("Thu sau hoàn (gồm VAT)", 12, false, MUTED),
            lblKpiLoiNhuan = GiaoDien.nhan("0 đ", 20, true, new Color(0xB45309)),
            lblPhuLoiNhuan = GiaoDien.nhan("Biên gộp ước tính: 0%", 12, false, MUTED),
            lblKpiTon = GiaoDien.nhan("0 SP", 20, true, PRIMARY),
            lblPhuTon = GiaoDien.nhan("0 tồn lâu · 0 sắp hết", 12, false, MUTED);

    // Dữ liệu đệm cho biểu đồ & xuất PDF JasperReports
    private List<Object[]> duLieuTheoNgay = new ArrayList<>();
    private List<Object[]> duLieuNganh = new ArrayList<>();
    private List<String> danhSachGoiY = new ArrayList<>();
    private boolean dangNapComboLoc;

    private final BieuDoXuHuongPanel pnlBieuDoNgay = new BieuDoXuHuongPanel();
    private final BieuDoNganhHangPanel pnlBieuDoNganh = new BieuDoNganhHangPanel();
    private final JPanel pnlDanhSachGoiY = new JPanel();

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
                            "Tồn hiện tại",
                            "SL bán",
                            "SL tặng",
                            "SL trả",
                            "Tiền hoàn gồm VAT",
                            "Doanh thu hàng",
                            "Lợi nhuận gộp",
                            "Tuổi tồn / DOI",
                            "Đánh giá tồn"),
            modelNganh =
                    taoModel(
                            "Ngành hàng",
                            "Số mã SP",
                            "Tổng tồn kho",
                            "SL bán trong kỳ",
                            "Doanh thu hàng",
                            "Lợi nhuận gộp"),
            modelNV =
                    taoModel(
                            "Mã NV",
                            "Họ tên nhân viên",
                            "Số đơn đã thu",
                            "Tổng tiền thu",
                            "Tiền hoàn trả",
                            "Doanh thu thuần");

    private final JTable table = GiaoDien.bang(model),
            tableSP = GiaoDien.bang(modelSP),
            tableNganh = GiaoDien.bang(modelNganh),
            tableNV = GiaoDien.bang(modelNV);
    private final JTabbedPane tabs = new JTabbedPane();

    public BaoCao_GUI(TaiKhoan tk) {
        this(tk, null);
    }

    public BaoCao_GUI(TaiKhoan tk, MainFrame mainFrame) {
        this.tk = tk;
        this.mainFrame = mainFrame;
        GiaoDien.boCuc(this);

        // 1. Khối bộ lọc kỳ báo cáo + nút xuất PDF JasperReports / CSV
        cboKyNhanh.setPreferredSize(new Dimension(152, 36));
        cboLoaiHang.setPreferredSize(new Dimension(136, 36));
        cboThuongHieu.setPreferredSize(new Dimension(126, 36));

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
        JPanel thanhNutPhai = GiaoDien.dong(btnTai, btnXuatPDF, btnXuat);

        JPanel boLoc = new JPanel(new BorderLayout(8, 6));
        boLoc.setOpaque(false);
        boLoc.add(thanhLocTrai, BorderLayout.CENTER);
        boLoc.add(thanhNutPhai, BorderLayout.EAST);

        // 2. Dải 5 thẻ KPI quản trị
        JPanel luoiKpi = new JPanel(new GridLayout(1, 5, 10, 0));
        luoiKpi.setOpaque(false);
        luoiKpi.add(taoTheKpi("TỔNG TIỀN THU", lblKpiThu, lblPhuThu, new Color(0xECFDF5)));
        luoiKpi.add(taoTheKpi("HOÀN TRẢ KHÁCH", lblKpiHoan, lblPhuHoan, new Color(0xFEF2F2)));
        luoiKpi.add(taoTheKpi("DOANH THU THUẦN", lblKpiThuan, lblPhuThuan, new Color(0xEFF6FF)));
        luoiKpi.add(
                taoTheKpi(
                        "LỢI NHUẬN GỘP (ƯỚC TÍNH)",
                        lblKpiLoiNhuan,
                        lblPhuLoiNhuan,
                        new Color(0xFFFBEB)));
        luoiKpi.add(taoTheKpi("CẢNH BÁO TỒN KHO", lblKpiTon, lblPhuTon, new Color(0xF0FDF4)));

        JPanel phanDau = new JPanel(new BorderLayout(0, 10));
        phanDau.setOpaque(false);
        phanDau.add(GiaoDien.the("Bộ lọc & Xuất báo cáo quản trị", boLoc, null), BorderLayout.NORTH);
        phanDau.add(luoiKpi, BorderLayout.CENTER);
        add(phanDau, BorderLayout.NORTH);

        // 3. Tab 1: Biểu đồ trực quan & Gợi ý điều hành thông minh
        JPanel cotBieuDo = new JPanel(new GridLayout(2, 1, 0, 10));
        cotBieuDo.setOpaque(false);
        cotBieuDo.add(
                GiaoDien.the(
                        "Biểu đồ cột: Xu hướng Tiền thu & Hoàn trả theo ngày",
                        pnlBieuDoNgay,
                        null));
        cotBieuDo.add(
                GiaoDien.the(
                        "Biểu đồ thanh ngang: Cơ cấu Doanh thu hàng theo Ngành hàng",
                        pnlBieuDoNganh,
                        null));

        pnlDanhSachGoiY.setLayout(new BoxLayout(pnlDanhSachGoiY, BoxLayout.Y_AXIS));
        pnlDanhSachGoiY.setOpaque(false);
        JScrollPane cuonGoiY = GiaoDien.cuon(pnlDanhSachGoiY);
        cuonGoiY.setBorder(null);
        JPanel nutHanhDongGoiY = GiaoDien.dong(btnMoKM, btnMoNhap, btnVeDashboard);
        JPanel theGoiY =
                GiaoDien.the(
                        "Gợi ý điều hành thông minh (Phân tích tự động)",
                        cuonGoiY,
                        nutHanhDongGoiY);

        JSplitPane chiaTab1 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cotBieuDo, theGoiY);
        chiaTab1.setResizeWeight(0.62);
        chiaTab1.setBorder(null);
        chiaTab1.setOpaque(false);

        tabs.addTab("Biểu đồ & Gợi ý điều hành", chiaTab1);
        tabs.addTab("Tiền thu & Hoàn trả", GiaoDien.cuon(table));
        tabs.addTab("Sản phẩm, Lợi nhuận & Tồn kho", GiaoDien.cuon(tableSP));
        tabs.addTab("Theo Ngành hàng", GiaoDien.cuon(tableNganh));
        tabs.addTab("Hiệu suất Nhân viên", GiaoDien.cuon(tableNV));

        add(
                GiaoDien.the(
                        "Phân tích chi tiết kỳ báo cáo",
                        tabs,
                        GiaoDien.ghiChu(
                                "Xuất PDF sử dụng thư viện mã nguồn mở miễn phí JasperReports"
                                    + " 6.20.0 (.jrxml). Tiền thu gồm VAT; hoàn tiền tính theo ngày"
                                    + " ca hoàn trả.")),
                BorderLayout.CENTER);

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
        btnXuat.addActionListener(this);
        btnMoKM.addActionListener(e -> chuyenManHinh("Khuyến mãi"));
        btnMoNhap.addActionListener(e -> chuyenManHinh("Phiếu nhập hàng"));
        btnVeDashboard.addActionListener(e -> chuyenManHinh("Chào"));

        ganPhimTat();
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
        JLabel t = GiaoDien.nhan(tieuDe, 11, true, MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(lblChinh, BorderLayout.CENTER);
        p.add(lblPhu, BorderLayout.SOUTH);
        return p;
    }

    private void chuyenManHinh(String tenMan) {
        MainFrame dich = mainFrame;
        if (dich == null) {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof MainFrame) {
                dich = (MainFrame) w;
            }
        }
        if (dich != null) {
            dich.moMan(tenMan);
        }
    }

    private void apDungKyNhanh() {
        LocalDate homNay = LocalDate.now();
        int chon = cboKyNhanh.getSelectedIndex();
        if (chon == 0) {
            tu.setText(GiaoDien.ngayVN(homNay.minusDays(29)));
            den.setText(GiaoDien.ngayVN(homNay));
        } else if (chon == 1) {
            tu.setText(GiaoDien.ngayVN(homNay));
            den.setText(GiaoDien.ngayVN(homNay));
        } else if (chon == 2) {
            tu.setText(GiaoDien.ngayVN(homNay.minusDays(6)));
            den.setText(GiaoDien.ngayVN(homNay));
        } else if (chon == 3) {
            tu.setText(GiaoDien.ngayVN(homNay.withDayOfMonth(1)));
            den.setText(GiaoDien.ngayVN(homNay));
        } else if (chon == 4) {
            tu.setText(GiaoDien.ngayVN(LocalDate.of(homNay.getYear(), 1, 1)));
            den.setText(GiaoDien.ngayVN(homNay));
        } else {
            return;
        }
        loadDataToTable();
    }

    private void napDanhMucLoc() {
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            dangNapComboLoc = true;
            String loaiCu = String.valueOf(cboLoaiHang.getSelectedItem());
            String hangCu = String.valueOf(cboThuongHieu.getSelectedItem());
            cboLoaiHang.removeAllItems();
            cboLoaiHang.addItem("Tất cả");
            List<String> dsLoai = dashboardBUS.danhSachLoaiHang();
            for (int i = 0; i < dsLoai.size(); i++) cboLoaiHang.addItem(dsLoai.get(i));

            cboThuongHieu.removeAllItems();
            cboThuongHieu.addItem("Tất cả");
            List<String> dsHang = dashboardBUS.danhSachThuongHieu();
            for (int i = 0; i < dsHang.size(); i++) cboThuongHieu.addItem(dsHang.get(i));

            chonMucCombo(cboLoaiHang, loaiCu);
            chonMucCombo(cboThuongHieu, hangCu);
        } catch (Exception ignore) {
        } finally {
            dangNapComboLoc = false;
        }
    }

    private void chonMucCombo(JComboBox<String> cbo, String giaTri) {
        if (giaTri == null) return;
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (giaTri.equals(cbo.getItemAt(i))) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
    }

    public void loadDataToTable() {
        model.setRowCount(0);
        modelSP.setRowCount(0);
        modelNganh.setRowCount(0);
        modelNV.setRowCount(0);
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }

            LocalDate a = GiaoDien.docNgayVN(tu.getText(), "Từ ngày");
            LocalDate b = GiaoDien.docNgayVN(den.getText(), "Đến ngày");
            String loaiLoc = String.valueOf(cboLoaiHang.getSelectedItem());
            String hangLoc = String.valueOf(cboThuongHieu.getSelectedItem());

            // 1. Dữ liệu Tiền thu & Hoàn theo ca/ngày
            List<Object[]> listDoanhThu = baoCaoBUS.doanhThu(a, b, tk);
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
                            formatGia(((Number) r[3]).doubleValue()),
                            formatGia(((Number) r[4]).doubleValue()),
                            formatGia(((Number) r[5]).doubleValue())
                        });
            }

            double thuThuan = InHoaDon.tron(thu - hoan);
            double tyLeHoan = thu > 0 ? Math.round((hoan * 1000.0) / thu) / 10.0 : 0.0;
            double aov = tongDon > 0 ? HoaDon.lamTronTien(thu / tongDon) : 0.0;

            lblKpiThu.setText(formatGia(thu) + " đ");
            lblPhuThu.setText(tongDon + " đơn · TB " + formatGia(aov) + " đ/đơn");
            lblKpiHoan.setText(formatGia(hoan) + " đ");
            lblPhuHoan.setText("Tỷ lệ hoàn trả: " + tyLeHoan + "%");
            lblKpiThuan.setText(formatGia(thuThuan) + " đ");
            lblPhuThuan.setText("Thu sau hoàn (gồm VAT)");

            duLieuTheoNgay = baoCaoBUS.chuoiDoanhThuTheoNgay(listDoanhThu);

            // 2. Dữ liệu chi tiết Sản phẩm, Lợi nhuận gộp & Vòng quay tồn (chỉ ADMIN)
            List<Object[]> chiTietSP =
                    baoCaoBUS.chiTietSanPhamVaLoiNhuan(a, b, loaiLoc, hangLoc, tk);
            double tongLoiNhuanGop = 0.0;
            double tongDoanhThuHang = 0.0;
            int soTonLau = 0;
            int soSapHet = 0;
            for (int i = 0; i < chiTietSP.size(); i++) {
                Object[] r = chiTietSP.get(i);
                double dtSP = ((Number) r[7]).doubleValue();
                double lnSP = ((Number) r[9]).doubleValue();
                int soNgayTon = ((Number) r[10]).intValue();
                double doi = ((Number) r[11]).doubleValue();
                String danhGia = String.valueOf(r[12]);

                tongDoanhThuHang = HoaDon.lamTronTien(tongDoanhThuHang + dtSP);
                tongLoiNhuanGop = HoaDon.lamTronTien(tongLoiNhuanGop + lnSP);
                if ("Tồn đọng chậm luân chuyển".equals(danhGia)) soTonLau++;
                if ("Sắp hết hàng".equals(danhGia) || "Hết hàng".equals(danhGia)) soSapHet++;

                String chuoiDoi =
                        ((Number) r[4]).intValue() > 0 && ((Number) r[5]).intValue() == 0
                                ? (soNgayTon + " ngày · Chưa bán")
                                : (soNgayTon + " ngày · DOI " + doi + "d");

                modelSP.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[2],
                            r[4],
                            r[5],
                            r[13],
                            r[6],
                            formatGia(((Number) r[14]).doubleValue()),
                            formatGia(dtSP),
                            formatGia(lnSP),
                            chuoiDoi,
                            danhGia
                        });
            }

            // 3. Ngành hàng & Nhân viên (chỉ ADMIN)
            duLieuNganh = baoCaoBUS.tongHopTheoNganhHang(chiTietSP);
            for (int i = 0; i < duLieuNganh.size(); i++) {
                Object[] r = duLieuNganh.get(i);
                modelNganh.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[2],
                            r[3],
                            formatGia(((Number) r[4]).doubleValue()),
                            formatGia(((Number) r[5]).doubleValue())
                        });
            }

            List<Object[]> dsNV = baoCaoBUS.hieuSuatNhanVien(a, b, tk);
            for (int i = 0; i < dsNV.size(); i++) {
                Object[] r = dsNV.get(i);
                modelNV.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[2],
                            formatGia(((Number) r[3]).doubleValue()),
                            formatGia(((Number) r[4]).doubleValue()),
                            formatGia(((Number) r[5]).doubleValue())
                        });
            }

            double bienGop =
                    tongDoanhThuHang > 0
                            ? Math.round((tongLoiNhuanGop * 1000.0) / tongDoanhThuHang) / 10.0
                            : 0.0;
            lblKpiLoiNhuan.setText(formatGia(tongLoiNhuanGop) + " đ");
            lblPhuLoiNhuan.setText("Biên lợi nhuận gộp hàng hóa: " + bienGop + "%");
            lblKpiTon.setText((soTonLau + soSapHet) + " mặt hàng");
            lblPhuTon.setText(soTonLau + " tồn lâu ≥30d · " + soSapHet + " tồn thấp ≤5");

            // 5. Cập nhật Biểu đồ & Gợi ý điều hành
            pnlBieuDoNgay.repaint();
            pnlBieuDoNganh.repaint();

            danhSachGoiY =
                    baoCaoBUS.taoGoiYDieuHanh(listDoanhThu, chiTietSP, duLieuNganh, dsNV);
            capNhatKhungGoiY(danhSachGoiY);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu báo cáo:\n" + e.getMessage(),
                    "Lỗi dữ liệu",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập ngày đúng định dạng dd/MM/yyyy (VD: 01/12/2026).\nChi tiết: "
                            + e.getMessage(),
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void capNhatKhungGoiY(List<String> dsGoiY) {
        pnlDanhSachGoiY.removeAll();
        Color[] mauVien = {
            PRIMARY, new Color(0xD97706), DANGER, new Color(0x1D4ED8), new Color(0x0F766E)
        };
        for (int i = 0; i < dsGoiY.size(); i++) {
            Color c = mauVien[i % mauVien.length];
            JPanel the = new JPanel(new BorderLayout(8, 0));
            the.setBackground(new Color(0xF8FAFC));
            the.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, c),
                            new EmptyBorder(10, 12, 10, 12)));
            JLabel lbl =
                    new JLabel(
                            "<html><body style='width:265px;line-height:1.38;'>"
                                    + dsGoiY.get(i)
                                    + "</body></html>");
            lbl.setFont(GiaoDien.phong(Font.PLAIN, 13));
            lbl.setForeground(TEXT);
            the.add(lbl, BorderLayout.CENTER);
            the.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlDanhSachGoiY.add(the);
            pnlDanhSachGoiY.add(Box.createVerticalStrut(8));
        }
        pnlDanhSachGoiY.revalidate();
        pnlDanhSachGoiY.repaint();
    }

    private void xuatBaoCaoPDFJasper() {
        try {
            String tuStr = tu.getText().trim().replace('/', '-').replaceAll("[^0-9-]", "");
            String denStr = den.getText().trim().replace('/', '-').replaceAll("[^0-9-]", "");
            Path fileDich =
                    PhieuNhapHang_BUS.layDuongDanXuatMacDinh(
                            "BaoCaoQuanTri_" + tuStr + "_den_" + denStr + ".pdf");

            String tieuDePhu = "Kỳ báo cáo: " + tu.getText().trim() + " đến " + den.getText().trim();
            String nguoiLap =
                    "Người lập: "
                            + (tk == null ? "Quản lý" : tk.getTenDangNhap())
                            + " · Ngành lọc: "
                            + cboLoaiHang.getSelectedItem();

            StringBuilder sbGoiY = new StringBuilder();
            for (int i = 0; i < danhSachGoiY.size(); i++) {
                if (i > 0) sbGoiY.append("\n");
                sbGoiY.append("• ").append(danhSachGoiY.get(i));
            }

            // Xuất bảng tương ứng với tab đang mở
            int tabIdx = tabs.getSelectedIndex();
            DefaultTableModel nguon;
            String tenBang;
            if (tabIdx == 1) {
                nguon = model;
                tenBang = "BẢNG CHI TIẾT TIỀN THU & HOÀN TRẢ THEO NGÀY CA";
            } else if (tabIdx == 2) {
                nguon = modelSP;
                tenBang = "BẢNG PHÂN TÍCH SẢN PHẨM, DOANH THU & LỢI NHUẬN GỘP";
            } else if (tabIdx == 4) {
                nguon = modelNV;
                tenBang = "BẢNG XẾP HẠNG HIỆU SUẤT NHÂN VIÊN THEO CA TRỰC";
            } else {
                nguon = modelNganh;
                tenBang = "BẢNG TỔNG HỢP DOANH THU & LỢI NHUẬN THEO NGÀNH HÀNG";
            }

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
            String h3 = nguon == modelSP ? "Bán / Tặng / Trả" : nguon.getColumnName(2);
            String h4 = nguon == modelSP ? "Doanh thu" : nguon.getColumnName(3);
            String h5 = nguon == modelSP ? "Lợi nhuận" : nguon.getColumnName(4);
            String h6 = nguon == modelSP ? "Đánh giá tồn" : nguon.getColumnName(5);

            List<Object[]> cacDong = new ArrayList<>();
            if (nguon.getRowCount() == 0) {
                cacDong.add(
                        new Object[] {
                            tieuDePhu,
                            nguoiLap,
                            lblKpiThu.getText(),
                            lblKpiHoan.getText(),
                            lblKpiThuan.getText(),
                            lblKpiLoiNhuan.getText(),
                            sbGoiY.toString(),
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
                    String c3;
                    String c4;
                    String c5;
                    String c6;
                    if (nguon == modelSP) {
                        c3 = nguon.getValueAt(r, 4) + " / " + nguon.getValueAt(r, 5) + " / " + nguon.getValueAt(r, 6);
                        c4 = String.valueOf(nguon.getValueAt(r, 8));
                        c5 = String.valueOf(nguon.getValueAt(r, 9));
                        c6 = String.valueOf(nguon.getValueAt(r, 11));
                    } else {
                        c3 = String.valueOf(nguon.getValueAt(r, 2));
                        c4 = String.valueOf(nguon.getValueAt(r, 3));
                        c5 = String.valueOf(nguon.getValueAt(r, 4));
                        c6 = String.valueOf(nguon.getValueAt(r, 5));
                    }
                    cacDong.add(
                            new Object[] {
                                tieuDePhu,
                                nguoiLap,
                                lblKpiThu.getText(),
                                lblKpiHoan.getText(),
                                lblKpiThuan.getText(),
                                lblKpiLoiNhuan.getText(),
                                sbGoiY.toString(),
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
                    "Đã xuất thẳng Báo cáo PDF bằng JasperReports thành công!\nĐường dẫn: "
                            + fOut.getAbsolutePath(),
                    "Xuất báo cáo JasperReports",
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
            xuatBaoCaoPDFJasper();
            return;
        }
        try {
            JFileChooser f = new JFileChooser();
            f.setSelectedFile(new File("BaoCaoGreenSmart.csv"));
            if (f.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            if (f.getSelectedFile().exists() && !xacNhan(this, "Ghi đè file đã có?")) return;
            int idx = tabs.getSelectedIndex();
            DefaultTableModel m =
                    idx == 1
                            ? model
                            : idx == 2
                                    ? modelSP
                                    : idx == 3 ? modelNganh : idx == 4 ? modelNV : modelSP;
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

    /** Biểu đồ cột đôi: Tiền thu (xanh lá) & Hoàn trả (đỏ cam) theo ngày ca. */
    private final class BieuDoXuHuongPanel extends JPanel {
        BieuDoXuHuongPanel() {
            setOpaque(true);
            setBackground(SURFACE);
            setPreferredSize(new Dimension(420, 210));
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
                String msg = "Chưa có giao dịch thu/hoàn trong khoảng thời gian này.";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(msg, Math.max(12, (w - fm.stringWidth(msg)) / 2), h / 2);
                g.dispose();
                return;
            }

            int padLeft = 58;
            int padRight = 18;
            int padTop = 26;
            int padBottom = 34;
            int chartW = Math.max(80, w - padLeft - padRight);
            int chartH = Math.max(60, h - padTop - padBottom);

            double maxVal = 1.0;
            int batDau = Math.max(0, duLieuTheoNgay.size() - 10);
            int soCot = duLieuTheoNgay.size() - batDau;
            for (int i = batDau; i < duLieuTheoNgay.size(); i++) {
                Object[] r = duLieuTheoNgay.get(i);
                maxVal = Math.max(maxVal, ((Number) r[1]).doubleValue());
                maxVal = Math.max(maxVal, ((Number) r[2]).doubleValue());
            }

            // Vẽ lưới ngang & chú giải
            g.setFont(GiaoDien.phong(Font.PLAIN, 11));
            for (int k = 0; k <= 4; k++) {
                int y = padTop + chartH - (chartH * k / 4);
                g.setColor(new Color(0xE2E8F0));
                g.drawLine(padLeft, y, padLeft + chartW, y);
                g.setColor(MUTED);
                String muc = rutGonTien((maxVal * k) / 4.0);
                g.drawString(muc, 6, y + 4);
            }

            // Chú thích góc phải trên
            g.setColor(PRIMARY);
            g.fillRoundRect(w - 190, 6, 12, 12, 4, 4);
            g.setColor(TEXT);
            g.drawString("Tiền thu", w - 174, 16);
            g.setColor(DANGER);
            g.fillRoundRect(w - 105, 6, 12, 12, 4, 4);
            g.setColor(TEXT);
            g.drawString("Hoàn trả", w - 89, 16);

            int slotW = Math.max(28, chartW / Math.max(1, soCot));
            int barW = Math.max(10, Math.min(26, (slotW - 14) / 2));

            for (int idx = 0; idx < soCot; idx++) {
                Object[] r = duLieuTheoNgay.get(batDau + idx);
                String ngay = String.valueOf(r[0]);
                if (ngay.length() >= 10) ngay = ngay.substring(8, 10) + "/" + ngay.substring(5, 7);
                double vThu = ((Number) r[1]).doubleValue();
                double vHoan = ((Number) r[2]).doubleValue();

                int cx = padLeft + idx * slotW + slotW / 2;
                int hThu = (int) Math.round((vThu / maxVal) * (chartH - 12));
                int hHoan = (int) Math.round((vHoan / maxVal) * (chartH - 12));

                g.setColor(PRIMARY);
                g.fillRoundRect(cx - barW - 2, padTop + chartH - hThu, barW, hThu, 6, 6);
                if (vHoan > 0) {
                    g.setColor(DANGER);
                    g.fillRoundRect(cx + 2, padTop + chartH - hHoan, barW, hHoan, 6, 6);
                }

                g.setColor(PRIMARY_DARK);
                g.setFont(GiaoDien.phong(Font.BOLD, 10));
                String nhanSo = rutGonTien(vThu);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(
                        nhanSo,
                        cx - fm.stringWidth(nhanSo) / 2,
                        Math.max(14, padTop + chartH - hThu - 4));

                g.setColor(TEXT);
                g.setFont(GiaoDien.phong(Font.PLAIN, 11));
                FontMetrics fmN = g.getFontMetrics();
                g.drawString(ngay, cx - fmN.stringWidth(ngay) / 2, padTop + chartH + 18);
            }
            g.dispose();
        }
    }

    /** Biểu đồ thanh ngang: Top Ngành hàng đóng góp doanh thu (hoặc tồn kho nếu kỳ chưa bán). */
    private final class BieuDoNganhHangPanel extends JPanel {
        BieuDoNganhHangPanel() {
            setOpaque(true);
            setBackground(SURFACE);
            setPreferredSize(new Dimension(420, 210));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (duLieuNganh == null || duLieuNganh.isEmpty()) {
                g.dispose();
                return;
            }

            int gioiHan = Math.min(7, duLieuNganh.size());
            double maxDt = 0.0;
            int maxTon = 1;
            for (int i = 0; i < gioiHan; i++) {
                maxDt = Math.max(maxDt, ((Number) duLieuNganh.get(i)[4]).doubleValue());
                maxTon = Math.max(maxTon, ((Number) duLieuNganh.get(i)[2]).intValue());
            }
            boolean veTheoTon = maxDt <= 0.0;

            int leftLabelW = 132;
            int rightValW = 110;
            int barMaxW = Math.max(60, w - leftLabelW - rightValW - 24);
            int rowH = Math.max(22, (h - 18) / Math.max(1, gioiHan));

            Color[] bangMau = {
                new Color(0x1B5E20),
                new Color(0x2563EB),
                new Color(0x0D9488),
                new Color(0x7C3AED),
                new Color(0xD97706),
                new Color(0x0284C7),
                new Color(0x475569)
            };

            for (int i = 0; i < gioiHan; i++) {
                Object[] r = duLieuNganh.get(i);
                String tenNganh = String.valueOf(r[0]);
                double dt = ((Number) r[4]).doubleValue();
                int ton = ((Number) r[2]).intValue();
                double tyLe = veTheoTon ? (ton / (double) maxTon) : (dt / maxDt);
                int bw = Math.max(6, (int) Math.round(tyLe * barMaxW));
                int y = 10 + i * rowH;
                int bh = Math.min(18, rowH - 6);

                g.setColor(TEXT);
                g.setFont(GiaoDien.phong(Font.BOLD, 12));
                g.drawString(tenNganh, 10, y + bh - 3);

                g.setColor(new Color(0xF1F5F9));
                g.fillRoundRect(leftLabelW, y, barMaxW, bh, 8, 8);
                g.setColor(bangMau[i % bangMau.length]);
                g.fillRoundRect(leftLabelW, y, bw, bh, 8, 8);

                g.setColor(PRIMARY_DARK);
                g.setFont(GiaoDien.phong(Font.BOLD, 11));
                String chuoiGiaTri =
                        veTheoTon ? ("Tồn: " + ton + " SP") : (rutGonTien(dt) + " đ");
                g.drawString(chuoiGiaTri, leftLabelW + barMaxW + 10, y + bh - 3);
            }
            g.dispose();
        }
    }

    private String rutGonTien(double v) {
        if (v >= 1_000_000_000.0) {
            return String.format(Locale.US, "%.1f tỷ", v / 1_000_000_000.0);
        }
        if (v >= 1_000_000.0) {
            return String.format(Locale.US, "%.1f tr", v / 1_000_000.0);
        }
        if (v >= 1_000.0) {
            return String.format(Locale.US, "%.0fk", v / 1_000.0);
        }
        return formatGia(v);
    }

    private String formatGia(double gia) {
        DecimalFormat df =
                new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(gia);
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

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTatChuan(this, null, null, null, btnTai, null);
        GiaoDien.phimTat(this, "ctrl P", btnXuatPDF);
        GiaoDien.phimTat(this, "ctrl E", btnXuat);
    }
}
