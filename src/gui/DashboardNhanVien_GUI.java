package gui;

import bus.Dashboard_BUS;
import bus.HoaDon_BUS;
import bus.PhanCongCa_BUS;

import entity.HoaDon;
import entity.PhanCongCa;
import entity.SanPham;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardNhanVien_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            MUTED = GiaoDien.MUTED,
            ERROR = GiaoDien.ERROR,
            NEN_KET = new Color(0xECFDF3),
            VIEN_KET = new Color(0x15803D);

    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            GIO = DateTimeFormatter.ofPattern("HH:mm");

    private final TaiKhoan tk;
    private final MainFrame main;

    // 1. Bộ chọn thời gian (Ca hiện tại, Hôm nay, 7 ngày qua)
    private final JComboBox<String> cboKy =
            new JComboBox<>(new String[] {"Ca hiện tại", "Hôm nay", "7 ngày qua"});
    private final JButton btnTai = GiaoDien.nut("Tải lại");
    private final JLabel lblCapNhat = GiaoDien.nhan(" ", 12, false, MUTED),
            lblLoi = GiaoDien.nhan(" ", 12, false, ERROR);

    // 2. Hàng 5 thẻ KPI (Nổi bật thẻ Tiền mặt trong két ca của nhân viên)
    private final JLabel lblTienKet = new JLabel("—"),
            lblMoTaKet = GiaoDien.nhan("Quỹ đầu ca + Thu tiền mặt − Hoàn tiền mặt", 11, true, PRIMARY_DARK),
            thu = new JLabel("—"),
            lblMoTaThu = GiaoDien.nhan("Thu − Hoàn của bạn (Tiền mặt + QR)", 11, false, MUTED),
            don = new JLabel("—"),
            cho = new JLabel("—"),
            tra = new JLabel("—");

    // 3. Thanh quy trình 4 bước của nhân viên + trạng thái ca trực
    private final JLabel lblViec = GiaoDien.nhan("Đang tải ca làm việc…", 15, true, PRIMARY),
            lblGoiY = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JButton btnBuoc1 = GiaoDien.nut("1. Mở/Kiểm két ca"),
            btnBuoc2 = GiaoDien.nut("2. Bán hàng POS"),
            btnBuoc3 = GiaoDien.nut("3. Đơn nháp chờ thu"),
            btnBuoc4 = GiaoDien.nut("4. Hoàn tiền đổi trả & Kết ca");

    // 4. Bảng công việc chờ + Tab Top SP bán chạy / SP tồn thấp / Lịch cá nhân
    private final JLabel lblTrong = GiaoDien.nhan(" ", 12, false, MUTED);
    private final JButton btnXuLy = GiaoDien.nutChinh("Tiếp tục xử lý"),
            btnDaySangPOS = GiaoDien.nutChinh("Đẩy sang POS"),
            btnXemBanChay = GiaoDien.nut("Tra cứu chi tiết"),
            btnSP = GiaoDien.nut("Xem sản phẩm"),
            btnXemCa = GiaoDien.nut("Xem ca đã chọn");

    private final DefaultTableModel model =
                    GiaoDien.model("Loại việc", "Mã", "Trạng thái", "Giá trị dự kiến"),
            modelBanChay =
                    GiaoDien.model("Mã sản phẩm", "Sản phẩm", "Đơn giá", "Đã bán", "Tồn"),
            modelSP = GiaoDien.model("Mã sản phẩm", "Sản phẩm", "Tồn", "Chú ý"),
            modelCa = GiaoDien.model("Ngày", "Ca", "Giờ", "Trạng thái");

    private final JTable table = GiaoDien.bang(model),
            tableBanChay = GiaoDien.bang(modelBanChay),
            tableSP = GiaoDien.bang(modelSP),
            tableCa = GiaoDien.bang(modelCa);

    private List<Object[]> congViec = new ArrayList<>(),
            lich = new ArrayList<>(),
            topBanChay = new ArrayList<>();
    private int soTraChoHoan;

    public DashboardNhanVien_GUI(TaiKhoan tk, MainFrame main) {
        this.tk = tk;
        this.main = main;
        GiaoDien.boCuc(this);

        // Thanh đầu: Bộ chọn thời gian + Cập nhật + Tải lại
        JPanel traiDau = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        traiDau.setOpaque(false);
        traiDau.add(GiaoDien.nhan("Kỳ theo dõi:", 13, true, GiaoDien.TEXT));
        traiDau.add(cboKy);
        traiDau.add(lblCapNhat);

        JPanel thanhDau = new JPanel(new BorderLayout(8, 0));
        thanhDau.setOpaque(false);
        thanhDau.add(traiDau, BorderLayout.CENTER);
        thanhDau.add(btnTai, BorderLayout.EAST);

        // Thẻ nổi bật Tiền mặt trong két ca + 4 thẻ chỉ số
        lblTienKet.setFont(GiaoDien.phong(Font.BOLD, 21));
        lblTienKet.setForeground(VIEN_KET);
        JPanel theKet = new JPanel(new BorderLayout(0, 4));
        theKet.setBackground(NEN_KET);
        theKet.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(VIEN_KET, 2),
                        new EmptyBorder(8, 12, 8, 12)));
        theKet.add(
                GiaoDien.nhan("TIỀN MẶT TRONG KÉT CA CỦA BẠN", 12, true, VIEN_KET),
                BorderLayout.NORTH);
        theKet.add(lblTienKet, BorderLayout.CENTER);
        theKet.add(lblMoTaKet, BorderLayout.SOUTH);
        theKet.setPreferredSize(new Dimension(180, 98));
        theKet.setMinimumSize(new Dimension(145, 94));

        JPanel theThu = new JPanel(new BorderLayout(0, 4));
        theThu.setBackground(GiaoDien.SURFACE);
        theThu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(8, 12, 8, 12)));
        thu.setFont(GiaoDien.phong(Font.BOLD, 20));
        thu.setForeground(PRIMARY);
        theThu.add(GiaoDien.nhan("Doanh thu kỳ chọn", 13, true, PRIMARY_DARK), BorderLayout.NORTH);
        theThu.add(thu, BorderLayout.CENTER);
        theThu.add(lblMoTaThu, BorderLayout.SOUTH);
        theThu.setPreferredSize(new Dimension(160, 98));
        theThu.setMinimumSize(new Dimension(135, 94));

        JPanel chiSo = new JPanel(new GridLayout(1, 5, 10, 0));
        chiSo.setOpaque(false);
        chiSo.add(theKet);
        chiSo.add(theThu);
        chiSo.add(GiaoDien.soLieu("Hóa đơn đã thu", don, "Đơn đã thanh toán theo kỳ"));
        chiSo.add(GiaoDien.soLieu("Đơn nháp chờ thu", cho, "Đơn chưa thanh toán do bạn lập"));
        chiSo.add(GiaoDien.soLieu("Đổi trả chờ hoàn", tra, "Phiếu đã duyệt hoặc chờ bạn đối soát chi"));

        // Thanh quy trình 4 bước của nhân viên
        JPanel dongCaVaViec = new JPanel(new BorderLayout(10, 0));
        dongCaVaViec.setOpaque(false);
        dongCaVaViec.add(GiaoDien.doc(lblViec, lblGoiY), BorderLayout.CENTER);

        JPanel thanhQuyTrinh =
                GiaoDien.dong(
                        GiaoDien.nhan("Quy trình trực ca:", 12, true, PRIMARY_DARK),
                        btnBuoc1,
                        GiaoDien.nhan("→", 13, true, MUTED),
                        btnBuoc2,
                        GiaoDien.nhan("→", 13, true, MUTED),
                        btnBuoc3,
                        GiaoDien.nhan("→", 13, true, MUTED),
                        btnBuoc4);

        JPanel theQuyTrinh = GiaoDien.the(null, dongCaVaViec, thanhQuyTrinh);
        theQuyTrinh.setBackground(GiaoDien.PRIMARY_SOFT);

        JPanel dau = GiaoDien.doc(thanhDau, chiSo, theQuyTrinh);
        add(dau, BorderLayout.NORTH);

        // Vùng trung tâm: Công việc đang chờ + Tabs (Top SP bán chạy, Tồn thấp, Lịch 7 ngày)
        JPanel danhSachViec =
                GiaoDien.the(
                        "Công việc đang chờ của bạn",
                        GiaoDien.cuon(table),
                        GiaoDien.dong(lblTrong, btnXuLy, lblLoi));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(
                "Bán chạy của tôi trong kỳ",
                GiaoDien.the(
                        null,
                        GiaoDien.cuon(tableBanChay),
                        GiaoDien.dong(btnDaySangPOS, btnXemBanChay)));
        tabs.addTab(
                "Sản phẩm tồn thấp",
                GiaoDien.the(null, GiaoDien.cuon(tableSP), GiaoDien.dong(btnSP)));
        tabs.addTab(
                "Lịch cá nhân · 7 ngày",
                GiaoDien.the(null, GiaoDien.cuon(tableCa), GiaoDien.dong(btnXemCa)));

        danhSachViec.setMinimumSize(new Dimension(380, 180));
        tabs.setMinimumSize(new Dimension(380, 180));
        add(
                GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, danhSachViec, tabs, 0.50),
                BorderLayout.CENTER);

        JButton[] tatCaNut = {
            btnTai,
            btnBuoc1,
            btnBuoc2,
            btnBuoc3,
            btnBuoc4,
            btnXuLy,
            btnDaySangPOS,
            btnXemBanChay,
            btnSP,
            btnXemCa
        };
        for (int i = 0; i < tatCaNut.length; i++) {
            tatCaNut[i].addActionListener(this);
        }
        cboKy.addActionListener(this);
        GiaoDien.phimTat(this, "F5", btnTai);
        GiaoDien.trangTri(this);
        cboKy.setSelectedIndex(1); // Mặc định Hôm nay, người dùng đổi Ca hiện tại / 7 ngày qua tức thì
        taiDuLieu();
    }

    private double[] tinhDoanhThuCaDangMo(String maPhanCong) throws Exception {
        if (maPhanCong == null || maPhanCong.trim().isEmpty()) {
            return new double[] {0.0, 0.0};
        }
        HoaDon_BUS hdBus = new HoaDon_BUS();
        ChiTietHoaDon_BUS ctBus = new ChiTietHoaDon_BUS();
        List<HoaDon> dsHD =
                hdBus.timKiem(
                        "",
                        LocalDate.now().minusDays(7),
                        LocalDate.now().plusDays(1),
                        "Đã thanh toán",
                        "");
        double tongThuCa = 0.0;
        int soDonCa = 0;
        for (int i = 0; i < dsHD.size(); i++) {
            HoaDon h = dsHD.get(i);
            if (h.getPhanCongCa() != null
                    && maPhanCong.equals(h.getPhanCongCa().getMaPhanCong())) {
                List<ChiTietHoaDon> ct = ctBus.getTheoHoaDon(h.getMaHoaDon());
                tongThuCa = HoaDon.lamTronTien(tongThuCa + h.getTongThanhToan(ct));
                soDonCa++;
            }
        }
        return new double[] {tongThuCa, (double) soDonCa};
    }

    public void taiDuLieu() {
        try {
            String maNV = tk.getNhanVien().getMaNhanVien();
            Dashboard_BUS bus = new Dashboard_BUS();
            PhanCongCa phanCongDangMo = new PhanCongCa_BUS().timCaDangMoCuaNhanVien(maNV);

            // 1. Tính tiền mặt thực trong két ca của nhân viên (không cộng QR)
            double[] ket = bus.tinhTienKetHienTai(maNV);
            if (ket[4] <= 0) {
                lblTienKet.setText("Chưa mở ca");
                lblMoTaKet.setText("Mở ca trực và kiểm đếm quỹ đầu ca để bắt đầu thu tiền mặt");
            } else {
                lblTienKet.setText(InHoaDon.tien(ket[3]) + " đ");
                lblMoTaKet.setText(
                        "Đầu ca "
                                + InHoaDon.tien(ket[0])
                                + " + Thu tiền mặt "
                                + InHoaDon.tien(ket[1])
                                + " − Hoàn "
                                + InHoaDon.tien(ket[2]));
            }

            // 2. Chỉ số theo Bộ chọn thời gian (Ca hiện tại / Hôm nay / 7 ngày qua)
            int luaChonKy = cboKy.getSelectedIndex();
            LocalDate homNay = LocalDate.now();
            Object[] tongHop;
            double tongThuKy;
            double tongHoanKy;
            double doanhThuRongKy;
            if (luaChonKy == 2) {
                tongHop = bus.tongHopTheoKy(tk, homNay.minusDays(6), homNay, true);
                tongThuKy = ((Number) tongHop[0]).doubleValue();
                tongHoanKy = ((Number) tongHop[1]).doubleValue();
                doanhThuRongKy = HoaDon.lamTronTien(tongThuKy - tongHoanKy);
                don.setText(tongHop[2].toString());
            } else if (luaChonKy == 0) {
                tongHop = bus.tongHopNgay(tk, homNay, true);
                double[] thuCa =
                        bus.tinhDoanhThuCa(
                                phanCongDangMo == null ? null : phanCongDangMo.getMaPhanCong());
                tongThuKy = thuCa[0];
                tongHoanKy = thuCa[1];
                doanhThuRongKy = thuCa[2];
                don.setText(String.valueOf((int) thuCa[3]));
            } else {
                tongHop = bus.tongHopNgay(tk, homNay, true);
                tongThuKy = ((Number) tongHop[0]).doubleValue();
                tongHoanKy = ((Number) tongHop[1]).doubleValue();
                doanhThuRongKy = HoaDon.lamTronTien(tongThuKy - tongHoanKy);
                don.setText(tongHop[2].toString());
            }
            thu.setText(InHoaDon.tien(doanhThuRongKy) + " đ");
            lblMoTaThu.setText(
                    HoaDon.soSanhTien(tongHoanKy, 0.0) > 0
                            ? "Thu "
                                    + InHoaDon.tien(tongThuKy)
                                    + " − Hoàn "
                                    + InHoaDon.tien(tongHoanKy)
                            : "Thu − Hoàn của bạn (Tiền mặt + Chuyển khoản QR)");

            int soDonNhap = ((Number) tongHop[3]).intValue();
            soTraChoHoan = ((Number) tongHop[6]).intValue();
            cho.setText(String.valueOf(soDonNhap));
            tra.setText(String.valueOf(soTraChoHoan));

            btnBuoc3.setText("3. Đơn nháp chờ thu (" + soDonNhap + ")");
            btnBuoc4.setText("4. Hoàn đổi trả (" + soTraChoHoan + ") & Kết ca");

            // 3. Bảng công việc + Top SP bán chạy + Tồn thấp + Lịch 7 ngày
            List<Object[]> viec = bus.congViecCuaToi(tk);
            List<Object[]> ca = bus.lichCuaToi(tk);
            List<Object[]> sp = bus.sanPhamCanXem(tk);
            topBanChay = luaChonKy == 0 && phanCongDangMo == null ? java.util.Collections.emptyList()
                    : new HoaDon_BUS().topSanPhamBanChay(10, luaChonKy == 2 ? homNay.minusDays(6) : homNay,
                            homNay, tk.getNhanVien().getMaNhanVien(),
                            luaChonKy == 0 ? phanCongDangMo.getMaPhanCong() : null);

            congViec = viec;
            lich = ca;
            model.setRowCount(0);
            modelBanChay.setRowCount(0);
            modelSP.setRowCount(0);
            modelCa.setRowCount(0);

            for (int i = 0; i < viec.size(); i++) {
                Object[] r = viec.get(i);
                model.addRow(
                        new Object[] {
                            r[0],
                            r[1],
                            r[3],
                            InHoaDon.tien(((Number) r[4]).doubleValue()) + " đ"
                        });
            }
            for (int i = 0; i < topBanChay.size(); i++) {
                Object[] r = topBanChay.get(i);
                SanPham s = (SanPham) r[0];
                int slDaBan = ((Number) r[1]).intValue();
                modelBanChay.addRow(
                        new Object[] {
                            s.getMaSanPham(),
                            s.getTenSanPham(),
                            InHoaDon.tien(s.getDonGiaBan()) + " đ",
                            slDaBan,
                            s.getSoLuongTon()
                        });
            }
            for (int i = 0; i < sp.size(); i++) {
                modelSP.addRow(sp.get(i));
            }
            for (int i = 0; i < ca.size(); i++) {
                Object[] r = ca.get(i);
                modelCa.addRow(
                        new Object[] {
                            ((LocalDate) r[1]).format(NGAY),
                            r[2],
                            ((LocalTime) r[3]).format(GIO) + "–" + ((LocalTime) r[4]).format(GIO),
                            r[5]
                        });
            }

            lblTrong.setText(
                    viec.isEmpty()
                            ? "Không có đơn nháp hoặc phiếu chờ hoàn."
                            : viec.size() + " việc cần xử lý.");

            Object[] mo = null;
            Object[] choMo = null;
            boolean coCa = false;
            for (int i = 0; i < ca.size(); i++) {
                Object[] r = ca.get(i);
                if (LocalDate.now().equals(r[1])) {
                    coCa = true;
                    if ("Đang mở".equals(r[5])) mo = r;
                    if (choMo == null && "Chưa mở".equals(r[5])) choMo = r;
                }
            }
            if (mo != null) {
                lblViec.setText(
                        "Đang trực: "
                                + mo[2]
                                + " · "
                                + ((LocalTime) mo[3]).format(GIO)
                                + "–"
                                + ((LocalTime) mo[4]).format(GIO));
                lblGoiY.setText(
                        "Quỹ đầu ca: "
                                + InHoaDon.tien(((Number) mo[6]).doubleValue())
                                + " đ · Sẵn sàng bán hàng tại quầy POS.");
            } else if (phanCongDangMo != null) {
                lblViec.setText("Đang trực ca: " + phanCongDangMo.getMaPhanCong());
                lblGoiY.setText(
                        "Quỹ đầu ca: "
                                + InHoaDon.tien(phanCongDangMo.getTienQuyDauCa())
                                + " đ · Sẵn sàng bán hàng tại quầy POS.");
            } else if (choMo != null) {
                lblViec.setText("Mở " + choMo[2] + " để bắt đầu làm việc");
                lblGoiY.setText(
                        "Đã phân công hôm nay · "
                                + ((LocalTime) choMo[3]).format(GIO)
                                + "–"
                                + ((LocalTime) choMo[4]).format(GIO));
            } else {
                lblViec.setText(
                        coCa
                                ? "Các ca hôm nay của bạn đã kết thúc"
                                : "Bạn chưa được phân công ca hôm nay");
                lblGoiY.setText(
                        coCa
                                ? "Kiểm tra lịch sắp tới và các công việc còn chờ."
                                : "Liên hệ quản lý để được phân công trước khi bán hàng.");
            }

            lblCapNhat.setText(
                    "Cập nhật "
                            + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            + " · "
                            + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            lblLoi.setText(" ");
        } catch (Exception e) {
            e.printStackTrace();
            lblLoi.setText("Chưa tải được dữ liệu. Nhấn Tải lại để thử tiếp.");
            lblLoi.setToolTipText(e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o == btnTai || o == cboKy) {
                taiDuLieu();
            } else if (o == btnBuoc1) {
                main.moMan("Ca hiện tại");
            } else if (o == btnBuoc2) {
                main.moMan("Bán hàng POS");
            } else if (o == btnBuoc3) {
                main.moMan("Hóa đơn");
            } else if (o == btnBuoc4) {
                if (soTraChoHoan > 0) {
                    main.moMan("Đổi trả");
                } else {
                    main.moMan("Ca hiện tại");
                }
            } else if (o == btnXuLy) {
                int i = table.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn một công việc trong bảng.");
                Object[] r = congViec.get(table.convertRowIndexToModel(i));
                main.moCongViec(r[0].toString(), r[1].toString());
            } else if (o == btnDaySangPOS) {
                int i = tableBanChay.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn sản phẩm bán chạy cần đẩy sang POS.");
                Object[] r = topBanChay.get(tableBanChay.convertRowIndexToModel(i));
                SanPham sp = (SanPham) r[0];
                main.daySanPhamSangPOS(sp, null);
            } else if (o == btnXemBanChay) {
                int i = tableBanChay.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn sản phẩm bán chạy cần tra cứu.");
                Object[] r = topBanChay.get(tableBanChay.convertRowIndexToModel(i));
                SanPham sp = (SanPham) r[0];
                main.moCongViec("Sản phẩm", sp.getMaSanPham());
            } else if (o == btnSP) {
                int i = tableSP.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn sản phẩm tồn thấp cần xem.");
                main.moCongViec(
                        "Sản phẩm",
                        modelSP.getValueAt(tableSP.convertRowIndexToModel(i), 0).toString());
            } else if (o == btnXemCa) {
                int i = tableCa.getSelectedRow();
                if (i < 0) throw new IllegalArgumentException("Chọn ca trong lịch.");
                main.moCongViec(
                        "Ca làm việc", lich.get(tableCa.convertRowIndexToModel(i))[0].toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }
}
