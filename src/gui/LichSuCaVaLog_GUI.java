package gui;

import connectDB.ConnectDB;

import bus.NhatKyHeThong_BUS;
import bus.PhanCongCa_BUS;

import entity.CaLamViec;
import entity.NhatKyHeThong;
import entity.PhanCongCa;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class LichSuCaVaLog_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DINH_DANG_THOI_GIAN =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DINH_DANG_GIO_CA =
            DateTimeFormatter.ofPattern("HH:mm");

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private final JTabbedPane tabs = new JTabbedPane();

    // Tab 1: Lịch sử các ca làm việc
    private final JTextField txtCaTuNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now().minusMonths(3)), 10);
    private final JTextField txtCaDenNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now().plusDays(7)), 10);
    private final JTextField txtTimCa = new JTextField(16);
    private final JComboBox<String> cboTrangThai =
            new JComboBox<>(new String[] {"Tất cả", "Đã đóng", "Đang mở", "Chưa mở"});
    private final JButton btnLocCa = GiaoDien.nutChinh("Lọc / Tải lại");
    private final JButton btnBoLocCa = GiaoDien.nut("Bỏ lọc");
    private final JButton btnXemBienBan =
            GiaoDien.nutChinh("Xem biên bản mệnh giá đầu/cuối ca");
    private final JButton btnDongCuongChe =
            GiaoDien.nutVang("Đóng ca cưỡng chế (Quản lý)");
    private final JLabel lblTongCa = GiaoDien.nhan("Tổng: 0 ca làm việc", 13, true, GiaoDien.TEXT);

    private final DefaultTableModel modelCa =
            GiaoDien.model(
                    "Mã phân công",
                    "Ngày",
                    "Mã NV",
                    "Họ tên",
                    "Ca làm việc",
                    "Quầy",
                    "Trạng thái",
                    "Quỹ đầu ca",
                    "Thực đếm cuối ca",
                    "Giờ mở ca",
                    "Giờ đóng ca",
                    "Ghi chú");
    private final JTable tblCa = GiaoDien.bang(modelCa);
    private final List<PhanCongCa> dsCaHienThi = new ArrayList<>();

    // Tab 2: Nhật ký Đăng nhập & Ra/Vào
    private final JTextField txtLogTuNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now().minusMonths(3)), 10);
    private final JTextField txtLogDenNgay =
            new JTextField(GiaoDien.ngayVN(LocalDate.now()), 10);
    private final JTextField txtTimLog = new JTextField(18);
    private final JButton btnTimLog = GiaoDien.nutChinh("Tìm / Tải lại");
    private final JButton btnBoLocLog = GiaoDien.nut("Bỏ lọc");
    private final JLabel lblTongLog =
            GiaoDien.nhan("Tổng: 0 dòng nhật ký", 13, true, GiaoDien.TEXT);

    private final DefaultTableModel modelLog =
            GiaoDien.model(
                    "Mã log",
                    "Thời gian",
                    "Tài khoản",
                    "Mã phân công",
                    "Hành động",
                    "Chi tiết");
    private final JTable tblLog = GiaoDien.bang(modelLog);

    public LichSuCaVaLog_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());
        GiaoDien.boCuc(this);

        tabs.addTab("Lịch sử các ca làm việc", taoTabLichSuCa());
        tabs.addTab("Nhật ký Đăng nhập & Ra/Vào", taoTabNhatKy());
        add(tabs, BorderLayout.CENTER);

        GiaoDien.trangTri(this);
        GiaoDien.phimTat(
                this,
                "F5",
                () -> {
                    if (tabs.getSelectedIndex() == 0) {
                        taiLichSuCa();
                    } else {
                        taiNhatKy();
                    }
                });

        taiDuLieu();
    }

    private JPanel taoTabLichSuCa() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(new EmptyBorder(10, 6, 6, 6));

        txtCaTuNgay.setToolTipText("Định dạng dd/MM/yyyy (để trống = không giới hạn)");
        txtCaDenNgay.setToolTipText("Định dạng dd/MM/yyyy (để trống = không giới hạn)");
        txtTimCa.setToolTipText("Tìm theo mã phân công, mã/tên nhân viên hoặc mã quầy");

        JPanel formLoc =
                GiaoDien.form(
                        4,
                        "Từ ngày (dd/MM/yyyy)",
                        txtCaTuNgay,
                        "Đến ngày (dd/MM/yyyy)",
                        txtCaDenNgay,
                        "Mã NV / Quầy",
                        txtTimCa,
                        "Trạng thái",
                        cboTrangThai);
        JPanel theLoc =
                GiaoDien.the(
                        null,
                        formLoc,
                        GiaoDien.dong(btnLocCa, btnBoLocCa));
        root.add(theLoc, BorderLayout.NORTH);

        tblCa.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JPanel dongThaoTac;
        if (laAdmin) {
            dongThaoTac = GiaoDien.dong(btnXemBienBan, btnDongCuongChe, lblTongCa);
            btnDongCuongChe.setEnabled(false);
        } else {
            dongThaoTac = GiaoDien.dong(btnXemBienBan, lblTongCa);
        }

        JPanel theBang =
                GiaoDien.the(
                        null,
                        GiaoDien.cuon(tblCa),
                        dongThaoTac);
        root.add(theBang, BorderLayout.CENTER);

        btnLocCa.addActionListener(this);
        btnBoLocCa.addActionListener(this);
        btnXemBienBan.addActionListener(this);
        if (laAdmin) {
            btnDongCuongChe.addActionListener(this);
        }
        txtTimCa.addActionListener(this);

        tblCa.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting() && laAdmin) {
                                int viewRow = tblCa.getSelectedRow();
                                int idx =
                                        viewRow < 0
                                                ? -1
                                                : tblCa.convertRowIndexToModel(viewRow);
                                boolean caDangMo =
                                        idx >= 0
                                                && idx < dsCaHienThi.size()
                                                && "Đang mở"
                                                        .equals(
                                                                dsCaHienThi
                                                                        .get(idx)
                                                                        .getTrangThai());
                                btnDongCuongChe.setEnabled(caDangMo);
                            }
                        });
        tblCa.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && tblCa.getSelectedRow() >= 0) {
                            moHopThoaiBienBanMenhGia();
                        }
                    }
                });
        return root;
    }

    private JPanel taoTabNhatKy() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(new EmptyBorder(10, 6, 6, 6));

        txtLogTuNgay.setToolTipText("Định dạng dd/MM/yyyy (để trống = không giới hạn)");
        txtLogDenNgay.setToolTipText("Định dạng dd/MM/yyyy (để trống = không giới hạn)");
        txtTimLog.setToolTipText("Tìm theo tài khoản, mã phân công, hành động hoặc chi tiết");

        JPanel formLoc =
                GiaoDien.form(
                        3,
                        "Từ ngày (dd/MM/yyyy)",
                        txtLogTuNgay,
                        "Đến ngày (dd/MM/yyyy)",
                        txtLogDenNgay,
                        "Từ khóa tìm kiếm",
                        txtTimLog);
        JPanel theLoc =
                GiaoDien.the(
                        null,
                        formLoc,
                        GiaoDien.dong(btnTimLog, btnBoLocLog));
        root.add(theLoc, BorderLayout.NORTH);

        tblLog.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JPanel theBang =
                GiaoDien.the(
                        null,
                        GiaoDien.cuon(tblLog),
                        GiaoDien.dong(lblTongLog));
        root.add(theBang, BorderLayout.CENTER);

        btnTimLog.addActionListener(this);
        btnBoLocLog.addActionListener(this);
        txtTimLog.addActionListener(this);
        return root;
    }

    public void taiDuLieu() {
        taiLichSuCa();
        taiNhatKy();
    }

    private void taiLichSuCa() {
        modelCa.setRowCount(0);
        dsCaHienThi.clear();
        if (laAdmin) {
            btnDongCuongChe.setEnabled(false);
        }
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            LocalDate tuNgay = docNgayLoc(txtCaTuNgay.getText(), "Từ ngày");
            LocalDate denNgay = docNgayLoc(txtCaDenNgay.getText(), "Đến ngày");
            if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
                throw new IllegalArgumentException("Đến ngày không được nhỏ hơn Từ ngày.");
            }
            String tuKhoa = txtTimCa.getText().trim().toLowerCase(Locale.ROOT);
            String ttChon = String.valueOf(cboTrangThai.getSelectedItem());

            List<PhanCongCa> tatCa = new PhanCongCa_BUS().getAllPhanCongCa(tk);
            for (PhanCongCa pc : tatCa) {
                if (tuNgay != null && pc.getNgay() != null && pc.getNgay().isBefore(tuNgay)) {
                    continue;
                }
                if (denNgay != null && pc.getNgay() != null && pc.getNgay().isAfter(denNgay)) {
                    continue;
                }
                if (!"Tất cả".equals(ttChon) && !ttChon.equals(pc.getTrangThai())) {
                    continue;
                }
                String maNV =
                        pc.getNhanVien() == null
                                ? ""
                                : String.valueOf(pc.getNhanVien().getMaNhanVien());
                String hoTen =
                        (pc.getNhanVien() == null || pc.getNhanVien().getHoTen() == null)
                                ? ""
                                : pc.getNhanVien().getHoTen();
                String quay = tenQuayHienThi(pc.getMaQuay());
                if (!tuKhoa.isEmpty()) {
                    String gop =
                            (pc.getMaPhanCong() + " " + maNV + " " + hoTen + " " + quay)
                                    .toLowerCase(Locale.ROOT);
                    if (!gop.contains(tuKhoa)) {
                        continue;
                    }
                }

                dsCaHienThi.add(pc);
                CaLamViec ca = pc.getCaLamViec();
                String tenCa =
                        ca == null
                                ? ""
                                : (ca.getTenCa() == null || ca.getTenCa().isBlank()
                                        ? ca.getMaCa()
                                        : (ca.getMaCa() + " - " + ca.getTenCa()));
                boolean daDong = "Đã đóng".equals(pc.getTrangThai()) || pc.getGioDongCa() != null;
                modelCa.addRow(
                        new Object[] {
                            pc.getMaPhanCong(),
                            GiaoDien.ngayVN(pc.getNgay()),
                            maNV,
                            hoTen,
                            tenCa,
                            quay,
                            pc.getTrangThai(),
                            dinhDangTienViet(pc.getTienQuyDauCa()) + " đ",
                            daDong ? (dinhDangTienViet(pc.getTienMatThucDem()) + " đ") : "—",
                            pc.getGioMoCa() == null
                                    ? "—"
                                    : pc.getGioMoCa().format(DINH_DANG_THOI_GIAN),
                            pc.getGioDongCa() == null
                                    ? "—"
                                    : pc.getGioDongCa().format(DINH_DANG_THOI_GIAN),
                            pc.getGhiChu() == null ? "" : pc.getGhiChu()
                        });
            }
            lblTongCa.setText("Tổng: " + dsCaHienThi.size() + " ca làm việc");
            GiaoDien.chinhCot(tblCa);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Bộ lọc chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            lblTongCa.setText("Chưa tải được lịch sử ca.");
        }
    }

    private void taiNhatKy() {
        modelLog.setRowCount(0);
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            LocalDate tuNgay = docNgayLoc(txtLogTuNgay.getText(), "Từ ngày");
            LocalDate denNgay = docNgayLoc(txtLogDenNgay.getText(), "Đến ngày");
            if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
                throw new IllegalArgumentException("Đến ngày không được nhỏ hơn Từ ngày.");
            }
            List<NhatKyHeThong> dsLog =
                    new NhatKyHeThong_BUS()
                            .timLog(tuNgay, denNgay, txtTimLog.getText().trim(), tk);
            for (NhatKyHeThong log : dsLog) {
                modelLog.addRow(
                        new Object[] {
                            Long.valueOf(log.getMaLog()),
                            log.getThoiGian() == null
                                    ? ""
                                    : log.getThoiGian().format(DINH_DANG_THOI_GIAN),
                            log.getTenDangNhap() == null ? "" : log.getTenDangNhap(),
                            log.getMaPhanCong() == null ? "—" : log.getMaPhanCong(),
                            log.getHanhDong() == null ? "" : log.getHanhDong(),
                            log.getChiTiet() == null ? "" : log.getChiTiet()
                        });
            }
            lblTongLog.setText("Tổng: " + dsLog.size() + " dòng nhật ký");
            GiaoDien.chinhCot(tblLog);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Bộ lọc chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            lblTongLog.setText("Chưa tải được nhật ký hệ thống.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnLocCa || src == txtTimCa) {
            taiLichSuCa();
        } else if (src == btnBoLocCa) {
            txtCaTuNgay.setText("");
            txtCaDenNgay.setText("");
            txtTimCa.setText("");
            cboTrangThai.setSelectedIndex(0);
            taiLichSuCa();
        } else if (src == btnXemBienBan) {
            moHopThoaiBienBanMenhGia();
        } else if (src == btnDongCuongChe) {
            xuLyDongCaCuongChe();
        } else if (src == btnTimLog || src == txtTimLog) {
            taiNhatKy();
        } else if (src == btnBoLocLog) {
            txtLogTuNgay.setText("");
            txtLogDenNgay.setText("");
            txtTimLog.setText("");
            taiNhatKy();
        }
    }

    private void moHopThoaiBienBanMenhGia() {
        int viewRow = tblCa.getSelectedRow();
        int row = viewRow < 0 ? -1 : tblCa.convertRowIndexToModel(viewRow);
        if (row < 0 || row >= dsCaHienThi.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một ca làm việc trong bảng để xem biên bản mệnh giá.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        PhanCongCa pc = dsCaHienThi.get(row);
        double tienLyThuyet = pc.getTienQuyDauCa();
        try {
            tienLyThuyet = new PhanCongCa_BUS().tienLyThuyet(pc.getMaPhanCong(), tk);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        owner,
                        "Biên bản đối chiếu 9 mệnh giá đầu/cuối ca — " + pc.getMaPhanCong(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(GiaoDien.BACKGROUND);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        CaLamViec ca = pc.getCaLamViec();
        String tenCa =
                ca == null
                        ? ""
                        : (ca.getTenCa() == null || ca.getTenCa().isBlank()
                                ? ca.getMaCa()
                                : (ca.getMaCa() + " - " + ca.getTenCa()));
        String khungGio =
                (ca != null && ca.getGioBatDau() != null && ca.getGioKetThuc() != null)
                        ? (ca.getGioBatDau().format(DINH_DANG_GIO_CA)
                                + " – "
                                + ca.getGioKetThuc().format(DINH_DANG_GIO_CA))
                        : "";
        String maNV =
                pc.getNhanVien() == null ? "" : String.valueOf(pc.getNhanVien().getMaNhanVien());
        String hoTen =
                (pc.getNhanVien() == null || pc.getNhanVien().getHoTen() == null)
                        ? ""
                        : (" - " + pc.getNhanVien().getHoTen());

        String moTaCa =
                "Mã phân công: "
                        + pc.getMaPhanCong()
                        + "   |   Ngày: "
                        + GiaoDien.ngayVN(pc.getNgay())
                        + "   |   Trạng thái: "
                        + pc.getTrangThai()
                        + "\nNhân viên: "
                        + maNV
                        + hoTen
                        + "   |   Ca: "
                        + tenCa
                        + (khungGio.isEmpty() ? "" : (" (" + khungGio + ")"))
                        + "   |   Quầy: "
                        + tenQuayHienThi(pc.getMaQuay())
                        + "\nMở lúc: "
                        + (pc.getGioMoCa() == null
                                ? "Chưa mở"
                                : pc.getGioMoCa().format(DINH_DANG_THOI_GIAN))
                        + "   |   Đóng lúc: "
                        + (pc.getGioDongCa() == null
                                ? "Chưa đóng"
                                : pc.getGioDongCa().format(DINH_DANG_THOI_GIAN));

        JTextArea txtThongTin = new JTextArea(moTaCa);
        txtThongTin.setEditable(false);
        txtThongTin.setFocusable(false);
        txtThongTin.setBackground(GiaoDien.PRIMARY_SOFT);
        txtThongTin.setForeground(GiaoDien.TEXT);
        txtThongTin.setFont(GiaoDien.phong(Font.BOLD, 13));
        txtThongTin.setBorder(new EmptyBorder(10, 12, 10, 12));
        root.add(
                GiaoDien.the("Thông tin biên bản ca làm việc", txtThongTin, null),
                BorderLayout.NORTH);

        int[] soToDau = PhanCongCa.tachChuoiMenhGia(pc.getMenhGiaDauCa());
        int[] soToCuoi = PhanCongCa.tachChuoiMenhGia(pc.getMenhGiaCuoiCa());
        boolean daCoCuoiCa =
                "Đã đóng".equals(pc.getTrangThai())
                        || (pc.getMenhGiaCuoiCa() != null && !pc.getMenhGiaCuoiCa().isBlank());

        DefaultTableModel mBienBan =
                GiaoDien.model(
                        "STT",
                        "Mệnh giá",
                        "Số tờ đầu ca",
                        "Thành tiền đầu ca",
                        "Số tờ cuối ca",
                        "Thành tiền cuối ca",
                        "Biến động số tờ");
        for (int i = 0; i < PhanCongCa.MENH_GIA.length; i++) {
            int mg = PhanCongCa.MENH_GIA[i];
            int slDau = soToDau[i];
            int slCuoi = soToCuoi[i];
            double tienDau = (double) mg * slDau;
            double tienCuoi = (double) mg * slCuoi;
            int lechTo = slCuoi - slDau;
            String chuoiLechTo =
                    daCoCuoiCa ? ((lechTo > 0 ? "+" : "") + lechTo + " tờ") : "—";
            mBienBan.addRow(
                    new Object[] {
                        String.valueOf(i + 1),
                        dinhDangTienViet(mg) + " đ",
                        slDau + " tờ",
                        dinhDangTienViet(tienDau) + " đ",
                        daCoCuoiCa ? (slCuoi + " tờ") : "Chưa đếm",
                        daCoCuoiCa ? (dinhDangTienViet(tienCuoi) + " đ") : "—",
                        chuoiLechTo
                    });
        }
        JTable tblBienBan = GiaoDien.bang(mBienBan);
        root.add(
                GiaoDien.the("Đối chiếu 9 mệnh giá đầu ca vs cuối ca", GiaoDien.cuon(tblBienBan), null),
                BorderLayout.CENTER);

        JPanel pnlTongKet = new JPanel(new GridLayout(0, 2, 12, 6));
        pnlTongKet.setBackground(GiaoDien.SURFACE);
        pnlTongKet.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GiaoDien.BORDER),
                        new EmptyBorder(12, 14, 12, 14)));

        themDongTongKet(
                pnlTongKet,
                "Quỹ tiền mặt đầu ca:",
                dinhDangTienViet(pc.getTienQuyDauCa()) + " đ",
                GiaoDien.PRIMARY);
        themDongTongKet(
                pnlTongKet,
                "Tiền mặt lý thuyết cuối ca:",
                dinhDangTienViet(tienLyThuyet) + " đ",
                GiaoDien.TEXT);

        boolean daDong = "Đã đóng".equals(pc.getTrangThai()) || pc.getGioDongCa() != null;
        if (daDong) {
            double thucDem = pc.getTienMatThucDem();
            double lech = PhanCongCa.tinhChenhLechTienMat(thucDem, tienLyThuyet);
            int cmp = InHoaDon.soSanhTien(thucDem, tienLyThuyet);
            String nhanLech =
                    cmp == 0
                            ? "0 đ (Khớp quỹ)"
                            : ((lech > 0 ? "+" : "")
                                    + dinhDangTienViet(lech)
                                    + " đ"
                                    + (lech > 0 ? " (Thừa tiền)" : " (Thiếu tiền)"));
            Color mauLech = cmp == 0 ? GiaoDien.SUCCESS : GiaoDien.ERROR;
            themDongTongKet(
                    pnlTongKet,
                    "Tiền mặt thực đếm cuối ca:",
                    dinhDangTienViet(thucDem) + " đ",
                    GiaoDien.PRIMARY_DARK);
            themDongTongKet(pnlTongKet, "Chênh lệch đối soát:", nhanLech, mauLech);
        } else {
            themDongTongKet(
                    pnlTongKet, "Tiền mặt thực đếm cuối ca:", "Chưa kết ca", GiaoDien.MUTED);
            themDongTongKet(pnlTongKet, "Chênh lệch đối soát:", "Chưa đối soát", GiaoDien.MUTED);
        }

        String ghiChu =
                (pc.getGhiChu() == null || pc.getGhiChu().trim().isEmpty())
                        ? "(Không có ghi chú / giải trình)"
                        : pc.getGhiChu().trim();
        JTextArea txtGhiChu = GiaoDien.ghiChu("Ghi chú & Giải trình: " + ghiChu);
        txtGhiChu.setForeground(GiaoDien.TEXT);
        txtGhiChu.setFont(GiaoDien.phong(Font.PLAIN, 13));

        JButton btnDong = GiaoDien.nutChinh("Đóng biên bản");
        btnDong.addActionListener(ev -> dlg.dispose());
        JPanel chanNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        chanNut.setOpaque(false);
        chanNut.add(btnDong);

        JPanel khoiNam = GiaoDien.doc(pnlTongKet, txtGhiChu, chanNut);
        root.add(khoiNam, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnDong);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(new Dimension(760, 680));
        dlg.setMinimumSize(new Dimension(680, 600));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void themDongTongKet(JPanel pnl, String nhan, String giaTri, Color mauGiaTri) {
        pnl.add(GiaoDien.nhan(nhan, 14, true, GiaoDien.TEXT));
        JLabel lblVal = GiaoDien.nhan(giaTri, 15, true, mauGiaTri);
        lblVal.setHorizontalAlignment(SwingConstants.RIGHT);
        pnl.add(lblVal);
    }

    private void xuLyDongCaCuongChe() {
        if (!laAdmin) {
            return;
        }
        int viewRow = tblCa.getSelectedRow();
        int row = viewRow < 0 ? -1 : tblCa.convertRowIndexToModel(viewRow);
        if (row < 0 || row >= dsCaHienThi.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn dòng ca đang mở cần đóng cưỡng chế.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        PhanCongCa pc = dsCaHienThi.get(row);
        if (!"Đang mở".equals(pc.getTrangThai())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ thực hiện Đóng ca cưỡng chế đối với ca đang ở trạng thái 'Đang mở'!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            PhanCongCa_BUS pcBus = new PhanCongCa_BUS();
            double tienLyThuyet = pcBus.tienLyThuyet(pc.getMaPhanCong(), tk);
            String maNV =
                    pc.getNhanVien() == null
                            ? ""
                            : String.valueOf(pc.getNhanVien().getMaNhanVien());
            String hoTen =
                    (pc.getNhanVien() == null || pc.getNhanVien().getHoTen() == null)
                            ? ""
                            : (" - " + pc.getNhanVien().getHoTen());
            String thongTin =
                    "ĐÓNG CA CƯỠNG CHẾ BỞI QUẢN LÝ\n"
                            + "Mã phân công: "
                            + pc.getMaPhanCong()
                            + "   |   Ngày ca: "
                            + GiaoDien.ngayVN(pc.getNgay())
                            + "\nNhân viên ca: "
                            + maNV
                            + hoTen
                            + "   |   Quầy: "
                            + tenQuayHienThi(pc.getMaQuay());

            StringBuilder giaiTrinh = new StringBuilder("Quản lý đóng ca cưỡng chế");
            int[] soToCuoi = !pc.coGiuKet() ? new int[PhanCongCa.MENH_GIA.length] :
                    DangNhap_GUI.hienHopThoaiKiemDemMenhGia(
                            this,
                            "Đóng ca cưỡng chế (Quản lý) — " + pc.getMaPhanCong(),
                            thongTin,
                            Double.valueOf(tienLyThuyet),
                            giaiTrinh);
            if (soToCuoi == null) {
                return;
            }
            pcBus.dongCaVoiMenhGia(pc.getMaPhanCong(), soToCuoi, giaiTrinh.toString(), tk);
            JOptionPane.showMessageDialog(
                    this,
                    "Đã đóng ca cưỡng chế (" + pc.getMaPhanCong() + ") thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            taiDuLieu();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể đóng ca cưỡng chế:\n" + ex.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static LocalDate docNgayLoc(String chuoi, String tenTruong) {
        return GiaoDien.docNgayLocVN(chuoi, tenTruong);
    }

    private static String tenQuayHienThi(String maQuay) {
        return (maQuay == null || maQuay.trim().isEmpty()) ? "Không giữ két" : maQuay.trim();
    }

    private static String dinhDangTienViet(double soTien) {
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.US);
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.##", sym).format(InHoaDon.tron(soTien));
    }
}
