package gui;

import bus.ChuongTrinhKhuyenMai_BUS;
import bus.Dashboard_BUS;
import bus.SaoLuu_BUS;
import bus.SanPham_BUS;

import entity.ChuongTrinhKhuyenMai;
import entity.SanPham;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;

public class ChuongTrinhKhuyenMai_GUI extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            BACKGROUND = GiaoDien.BACKGROUND,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER,
            ERROR = GiaoDien.ERROR;

    private static final String[] MUC_TIEU_MAU = {
        "Giải phóng hàng tồn lâu ngày (>= 30 ngày)",
        "Xả hàng tồn số lượng lớn",
        "Đẩy doanh số theo Thương hiệu / Nhóm hàng",
        "Kích cầu sự kiện / Lễ Tết"
    };

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private final ChuongTrinhKhuyenMai_BUS bus = new ChuongTrinhKhuyenMai_BUS();
    private final Dashboard_BUS dashboardBUS = new Dashboard_BUS();
    private final SanPham_BUS sanPhamBUS = new SanPham_BUS();

    private List<ChuongTrinhKhuyenMai> danhSach = new ArrayList<>();
    private final List<ChuongTrinhKhuyenMai> hienThi = new ArrayList<>();

    private final JTextField txtTim = new JTextField(22);
    private final JComboBox<String> cboLocLoai =
            new JComboBox<>(
                    new String[] {
                        "Tất cả loại khuyến mãi",
                        "Giảm theo %",
                        "Giảm tiền trực tiếp",
                        "Mua sản phẩm tặng sản phẩm"
                    });
    private final JComboBox<String> cboLocTrangThai =
            new JComboBox<>(
                    new String[] {"Tất cả trạng thái", "Đang áp dụng", "Tạm ngưng", "Hết hạn"});

    private final JButton btnTim = taoNut("Tìm / Lọc"),
            btnBoLoc = taoNut("Bỏ lọc"),
            btnMoi = GiaoDien.nutChinh("Tạo chương trình mới"),
            btnSua = taoNut("Sửa / Xem chi tiết"),
            btnXoa = taoNut("Xóa"),
            btnTai = taoNut("Tải lại");

    private final JLabel lblSoLuong = GiaoDien.nhan(" ", 13, true, PRIMARY_DARK);
    private final JLabel lblChiTietChon =
            GiaoDien.nhan(
                    "Chọn một chương trình để xem tóm tắt hoặc bấm đúp để mở chi tiết.",
                    12,
                    false,
                    MUTED);

    private final DefaultTableModel model =
            GiaoDien.model(
                    "Mã khuyến mãi",
                    "Tên chương trình",
                    "Mục tiêu kinh doanh",
                    "Loại khuyến mãi",
                    "Ưu đãi",
                    "Đơn tối thiểu",
                    "Phạm vi sản phẩm",
                    "Hiệu lực",
                    "Trạng thái");
    private final JTable table = taoBang(model);

    public ChuongTrinhKhuyenMai_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());

        GiaoDien.boCuc(this);

        txtTim.setToolTipText(
                "Tìm theo mã khuyến mãi, tên chương trình, mục tiêu kinh doanh hoặc mã sản phẩm áp dụng");

        JPanel thanhLoc =
                GiaoDien.form(
                        3,
                        "Từ khóa tìm kiếm (Mã khuyến mãi / Tên / Mục tiêu / Mã sản phẩm)",
                        txtTim,
                        "Loại khuyến mãi",
                        cboLocLoai,
                        "Trạng thái",
                        cboLocTrangThai);

        JPanel dongLocPhu = taoDong(btnBoLoc, lblSoLuong);

        JPanel vungTrungTam = new JPanel(new BorderLayout(0, 10));
        vungTrungTam.setOpaque(false);
        vungTrungTam.add(GiaoDien.doc(thanhLoc, dongLocPhu), BorderLayout.NORTH);
        vungTrungTam.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        JPanel thanhThaoTac = taoDong(btnMoi, btnSua, btnXoa, btnTai);
        JPanel chanTrang = GiaoDien.doc(lblChiTietChon, thanhThaoTac);

        JPanel khungChinh =
                GiaoDien.the(
                        "Danh sách chương trình khuyến mãi gắn mục tiêu xả hàng tồn",
                        vungTrungTam,
                        chanTrang);
        add(khungChinh, BorderLayout.CENTER);

        GiaoDien.trangTri(this);

        btnMoi.setEnabled(laAdmin);
        btnXoa.setEnabled(laAdmin);
        if (!laAdmin) {
            btnMoi.setToolTipText("Chỉ Quản lý (ADMIN) được tạo chương trình khuyến mãi");
            btnXoa.setToolTipText("Chỉ Quản lý (ADMIN) được xóa chương trình khuyến mãi");
        }

        GiaoDien.ganLocTuDong(txtTim, 180, this::loadDataToTable);
        btnBoLoc.addActionListener(this);
        btnMoi.addActionListener(this);
        btnSua.addActionListener(this);
        btnXoa.addActionListener(this);
        btnTai.addActionListener(this);
        txtTim.addActionListener(this);
        cboLocLoai.addActionListener(this);
        cboLocTrangThai.addActionListener(this);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) {
                                chonDong();
                            }
                        });
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                            ChuongTrinhKhuyenMai chon = layChuongTrinhDangChon();
                            if (chon != null) {
                                moHopThoaiKhuyenMai(chon);
                            }
                        }
                    }
                });

        ganPhimTat();
        loadDataToTable();
    }

    public void loadDataToTable() {
        model.setRowCount(0);
        hienThi.clear();
        try {
            damBaoKetNoi();
            danhSach = bus.getAllChuongTrinhKhuyenMai();

            String tuKhoa = txtTim.getText().trim().toLowerCase(Locale.ROOT);
            String maLoaiLoc = maLoaiTuComboLoc(cboLocLoai.getSelectedIndex());
            String ttLoc = String.valueOf(cboLocTrangThai.getSelectedItem());
            boolean tatCaTT = cboLocTrangThai.getSelectedIndex() <= 0;

            int dangApDung = 0;
            LocalDate homNay = LocalDate.now();

            for (int i = 0; i < danhSach.size(); i++) {
                ChuongTrinhKhuyenMai km = danhSach.get(i);
                if (maLoaiLoc != null && !maLoaiLoc.equals(km.getLoaiKhuyenMai())) {
                    continue;
                }
                if (!tatCaTT && !ttLoc.equals(km.getTrangThai())) {
                    continue;
                }
                if (!tuKhoa.isEmpty() && !khopTuKhoa(km, tuKhoa)) {
                    continue;
                }

                hienThi.add(km);
                if (km.isDangHieuLuc(homNay)) {
                    dangApDung++;
                }

                String donToiThieuStr =
                        km.getDonToiThieu() > 0
                                ? InHoaDon.tien(km.getDonToiThieu()) + " đ"
                                : "Không giới hạn";
                String phamViStr =
                        km.getDsMaSanPham().isEmpty()
                                ? "Toàn bộ sản phẩm"
                                : km.getDsMaSanPham().size() + " sản phẩm chọn lọc";
                String hieuLucStr =
                        GiaoDien.ngayVN(km.getNgayBatDau())
                                + " → "
                                + GiaoDien.ngayVN(km.getNgayKetThuc());

                model.addRow(
                        new Object[] {
                            km.getMaKhuyenMai(),
                            km.getTenChuongTrinh(),
                            km.getMucTieu(),
                            km.getTenLoaiHienThi(),
                            km.getTomTatUuDai(),
                            donToiThieuStr,
                            phamViStr,
                            hieuLucStr,
                            km.getTrangThai()
                        });
            }

            GiaoDien.chinhCot(table);
            lblSoLuong.setText(
                    "Hiển thị: "
                            + hienThi.size()
                            + " / "
                            + danhSach.size()
                            + " chương trình · Đang hiệu lực hôm nay: "
                            + dangApDung);
            chonDong();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu khuyến mãi:\n" + e.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean khopTuKhoa(ChuongTrinhKhuyenMai km, String tuKhoa) {
        StringBuilder sb = new StringBuilder();
        sb.append(km.getMaKhuyenMai()).append(' ');
        sb.append(km.getTenChuongTrinh()).append(' ');
        sb.append(km.getMucTieu()).append(' ');
        sb.append(km.getTenLoaiHienThi()).append(' ');
        sb.append(km.getTomTatUuDai()).append(' ');
        sb.append(km.getTrangThai()).append(' ');
        if (km.getMaSanPhamTang() != null) {
            sb.append(km.getMaSanPhamTang()).append(' ');
        }
        List<String> dsSP = km.getDsMaSanPham();
        for (int i = 0; i < dsSP.size(); i++) {
            sb.append(dsSP.get(i)).append(' ');
        }
        return sb.toString().toLowerCase(Locale.ROOT).contains(tuKhoa);
    }

    private String maLoaiTuComboLoc(int idx) {
        if (idx == 1) {
            return ChuongTrinhKhuyenMai.GIAM_PHAN_TRAM;
        }
        if (idx == 2) {
            return ChuongTrinhKhuyenMai.GIAM_TIEN;
        }
        if (idx == 3) {
            return ChuongTrinhKhuyenMai.MUA_TANG;
        }
        return null;
    }

    private void chonDong() {
        ChuongTrinhKhuyenMai km = layChuongTrinhDangChon();
        if (km == null) {
            lblChiTietChon.setText(
                    "Chọn một chương trình để xem tóm tắt hoặc bấm đúp để mở hộp thoại Thiết lập 2 bước.");
            return;
        }
        String spApDung;
        if (km.getDsMaSanPham().isEmpty()) {
            spApDung = "Áp dụng toàn bộ sản phẩm cửa hàng";
        } else {
            StringBuilder ds = new StringBuilder();
            int gioiHan = Math.min(8, km.getDsMaSanPham().size());
            for (int i = 0; i < gioiHan; i++) {
                if (i > 0) {
                    ds.append(", ");
                }
                ds.append(km.getDsMaSanPham().get(i));
            }
            if (km.getDsMaSanPham().size() > gioiHan) {
                ds.append(" (+")
                        .append(km.getDsMaSanPham().size() - gioiHan)
                        .append(" sản phẩm khác)");
            }
            spApDung = "Áp dụng cho: " + ds.toString();
        }
        lblChiTietChon.setText(
                km.getMaKhuyenMai()
                        + " · Mục tiêu: "
                        + km.getMucTieu()
                        + " · "
                        + km.getTomTatUuDai()
                        + " · "
                        + spApDung);
    }

    private ChuongTrinhKhuyenMai layChuongTrinhDangChon() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return null;
        }
        int idx = table.convertRowIndexToModel(r);
        if (idx < 0 || idx >= hienThi.size()) {
            return null;
        }
        return hienThi.get(idx);
    }

    private void taoMoi() {
        if (!laAdmin) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ tài khoản Quản lý (ADMIN) mới có quyền tạo chương trình khuyến mãi.",
                    "Phân quyền",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        moHopThoaiKhuyenMai(null);
    }

    private void xoaChuongTrinhDangChon() throws SQLException {
        ChuongTrinhKhuyenMai chon = layChuongTrinhDangChon();
        if (chon == null) {
            throw new IllegalArgumentException("Vui lòng chọn chương trình khuyến mãi cần xóa.");
        }
        if (xacNhan(
                this,
                "Xóa chương trình "
                        + chon.getMaKhuyenMai()
                        + " ("
                        + chon.getTenChuongTrinh()
                        + ")?\nLưu ý: Chương trình đã gắn với hóa đơn sẽ không thể xóa.")) {
            bus.deleteChuongTrinhKhuyenMai(chon.getMaKhuyenMai(), tk);
            loadDataToTable();
            JOptionPane.showMessageDialog(
                    this, "Đã xóa chương trình khuyến mãi " + chon.getMaKhuyenMai() + ".");
        }
    }

    private void moHopThoaiKhuyenMai(ChuongTrinhKhuyenMai kmGoc) {
        final boolean cheDoTaoMoi = kmGoc == null;
        ChuongTrinhKhuyenMai kmSua = kmGoc;
        if (!cheDoTaoMoi) {
            try {
                damBaoKetNoi();
                ChuongTrinhKhuyenMai moiNhat = bus.tim(kmGoc.getMaKhuyenMai());
                if (moiNhat != null) {
                    kmSua = moiNhat;
                }
            } catch (SQLException ignore) {
                // Giữ bản ghi trên bảng nếu tạm thời không đọc lại được
            }
        }
        final ChuongTrinhKhuyenMai duLieuSua = kmSua;

        Window win = SwingUtilities.getWindowAncestor(this);
        String tieuDeHopThoai =
                cheDoTaoMoi
                        ? "Thiết lập Chương trình Khuyến mãi mới (Gắn mục tiêu xả hàng tồn)"
                        : (laAdmin
                                ? "Sửa / Xem chi tiết Chương trình Khuyến mãi — "
                                        + duLieuSua.getMaKhuyenMai()
                                : "Xem chi tiết Chương trình Khuyến mãi — "
                                        + duLieuSua.getMaKhuyenMai());

        JDialog dlg = new JDialog(win, tieuDeHopThoai, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // ===== PHẦN 1: Mục tiêu kinh doanh & Quy tắc ưu đãi =====
        JTextField txtMaKM = new JTextField(14);
        txtMaKM.setEditable(false);
        JTextField txtTenCT = new JTextField(22);

        JComboBox<String> cbMucTieu = new JComboBox<>(MUC_TIEU_MAU);
        cbMucTieu.setEditable(true);

        JComboBox<String> cbLoaiKM =
                new JComboBox<>(
                        new String[] {
                            "Giảm theo %",
                            "Giảm tiền trực tiếp",
                            "Mua sản phẩm tặng sản phẩm"
                        });

        JTextField txtGiaTriGiam = new JTextField(14);
        JTextField txtGiamToiDa = new JTextField(14);
        txtGiamToiDa.setToolTipText("Để trống nếu không giới hạn mức giảm tối đa");

        JComboBox<SanPham> cbSanPhamTang = new JComboBox<>();
        napDanhSachSanPhamTang(
                cbSanPhamTang, duLieuSua == null ? null : duLieuSua.getMaSanPhamTang());
        JTextField txtSoLuongTang = new JTextField(10);

        JTextField txtDonToiThieu = new JTextField(14);
        JTextField txtNgayBatDau = new JTextField(12);
        JTextField txtNgayKetThuc = new JTextField(12);
        txtNgayBatDau.setToolTipText("Định dạng dd/MM/yyyy, ví dụ 01/12/2026");
        txtNgayKetThuc.setToolTipText("Định dạng dd/MM/yyyy, ví dụ 31/12/2026");

        JComboBox<String> cbTrangThai =
                new JComboBox<>(new String[] {"Đang áp dụng", "Tạm ngưng", "Hết hạn"});

        Runnable capNhatOTheoLoai =
                () -> {
                    int loaiIdx = cbLoaiKM.getSelectedIndex();
                    boolean laPhanTram = loaiIdx == 0;
                    boolean laGiamTien = loaiIdx == 1;
                    boolean laMuaTang = loaiIdx == 2;

                    txtGiaTriGiam.setEditable(laAdmin && (laPhanTram || laGiamTien));
                    txtGiamToiDa.setEditable(laAdmin && (laPhanTram || laGiamTien));
                    cbSanPhamTang.setEnabled(laAdmin && laMuaTang);
                    txtSoLuongTang.setEditable(laAdmin && laMuaTang);

                    if (laMuaTang) {
                        txtGiaTriGiam.setText("0");
                        txtGiamToiDa.setText("");
                        if (txtSoLuongTang.getText().trim().isEmpty()
                                || "0".equals(txtSoLuongTang.getText().trim())) {
                            txtSoLuongTang.setText("1");
                        }
                    } else {
                        txtSoLuongTang.setText("0");
                        txtGiaTriGiam.setToolTipText(
                                laPhanTram
                                        ? "Nhập % giảm (từ > 0 đến 100)"
                                        : "Nhập số tiền giảm trực tiếp (VND)");
                    }
                };

        // ===== PHẦN 2: Bộ lọc Hàng tồn kho / Bán chậm & Bảng chọn sản phẩm =====
        final List<String> dsMaSPDaChon = new ArrayList<>();
        if (!cheDoTaoMoi && duLieuSua != null) {
            for (int i = 0; i < duLieuSua.getDsMaSanPham().size(); i++) {
                String ma = duLieuSua.getDsMaSanPham().get(i);
                if (ma != null && !ma.trim().isEmpty() && !dsMaSPDaChon.contains(ma.trim())) {
                    dsMaSPDaChon.add(ma.trim());
                }
            }
        }

        JRadioButton radChonLoc =
                new JRadioButton("Chỉ áp dụng cho các sản phẩm được chọn bên dưới");
        JRadioButton radToanBo = new JRadioButton("Áp dụng toàn bộ sản phẩm cửa hàng");
        ButtonGroup nhomPhamVi = new ButtonGroup();
        nhomPhamVi.add(radChonLoc);
        nhomPhamVi.add(radToanBo);
        radChonLoc.setOpaque(false);
        radToanBo.setOpaque(false);
        radChonLoc.setFont(GiaoDien.phong(Font.BOLD, 13));
        radToanBo.setFont(GiaoDien.phong(Font.BOLD, 13));
        radChonLoc.setForeground(PRIMARY_DARK);
        radToanBo.setForeground(TEXT);

        if (cheDoTaoMoi) {
            radChonLoc.setSelected(true);
        } else if (duLieuSua.getDsMaSanPham().isEmpty()) {
            radToanBo.setSelected(true);
        } else {
            radChonLoc.setSelected(true);
        }
        radChonLoc.setEnabled(laAdmin);
        radToanBo.setEnabled(laAdmin);

        JComboBox<String> cbLocLoaiSP = new JComboBox<>(new String[] {"Tất cả"});
        JComboBox<String> cbLocHangSP = new JComboBox<>(new String[] {"Tất cả"});
        napBoLocLoaiVaHang(cbLocLoaiSP, cbLocHangSP);

        JTextField txtTuoiTonToiThieu = new JTextField(cheDoTaoMoi ? "30" : "0", 7);
        txtTuoiTonToiThieu.setToolTipText("Ví dụ: 30 để lọc hàng đã nhập / tồn >= 30 ngày");
        JTextField txtBan30NgayToiDa = new JTextField(cheDoTaoMoi ? "2" : "", 7);
        txtBan30NgayToiDa.setToolTipText(
                "Ví dụ: 2 để lọc mặt hàng bán <= 2 chiếc trong 30 ngày qua (trống = không giới hạn)");

        JButton btnLocBanCham = GiaoDien.nutVang("Lọc hàng bán chậm / tồn nhiều");
        JButton btnApDungLocSP = taoNut("Lọc theo điều kiện");
        JButton btnHienTatCaSP = taoNut("Hiện tất cả sản phẩm");
        JButton btnChonTatCaLoc = GiaoDien.nutChinh("Chọn tất cả sản phẩm đang lọc");
        JButton btnBoChonTatCa = taoNut("Bỏ chọn tất cả");

        btnChonTatCaLoc.setEnabled(laAdmin);
        btnBoChonTatCa.setEnabled(laAdmin);

        JLabel lblTrangThaiChonSP = GiaoDien.nhan(" ", 13, true, PRIMARY);

        final boolean[] dangCapNhatBangSP = {false};
        DefaultTableModel modelSP =
                new DefaultTableModel(
                        new String[] {
                            "[x] Áp dụng",
                            "Mã sản phẩm",
                            "Tên sản phẩm",
                            "Hãng",
                            "Loại",
                            "Tồn hiện tại",
                            "Tuổi tồn (ngày)",
                            "Đã bán 30 ngày",
                            "Đánh giá tồn"
                        },
                        0) {
                    @Override
                    public Class<?> getColumnClass(int columnIndex) {
                        if (columnIndex == 0) {
                            return Boolean.class;
                        }
                        if (columnIndex == 5 || columnIndex == 6 || columnIndex == 7) {
                            return Integer.class;
                        }
                        return Object.class;
                    }

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return column == 0 && laAdmin && radChonLoc.isSelected();
                    }
                };

        JTable bangSP = taoBang(modelSP);
        bangSP.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        Runnable capNhatNhanPhamVi =
                () -> {
                    if (radToanBo.isSelected()) {
                        lblTrangThaiChonSP.setText(
                                "Phạm vi: Áp dụng toàn bộ sản phẩm cửa hàng (không giới hạn danh sách mã sản phẩm).");
                    } else {
                        lblTrangThaiChonSP.setText(
                                "Đã tích chọn: "
                                        + dsMaSPDaChon.size()
                                        + " sản phẩm áp dụng khuyến mãi (đang hiển thị "
                                        + modelSP.getRowCount()
                                        + " sản phẩm trên bảng lọc).");
                    }
                    boolean choPhepChon = laAdmin && radChonLoc.isSelected();
                    btnChonTatCaLoc.setEnabled(choPhepChon);
                    btnBoChonTatCa.setEnabled(choPhepChon);
                    bangSP.repaint();
                };

        modelSP.addTableModelListener(
                new TableModelListener() {
                    @Override
                    public void tableChanged(TableModelEvent ev) {
                        if (dangCapNhatBangSP[0]
                                || ev.getType() != TableModelEvent.UPDATE
                                || ev.getColumn() != 0) {
                            return;
                        }
                        int r = ev.getFirstRow();
                        if (r < 0 || r >= modelSP.getRowCount()) {
                            return;
                        }
                        Boolean tich = (Boolean) modelSP.getValueAt(r, 0);
                        String maSP = String.valueOf(modelSP.getValueAt(r, 1)).trim();
                        if (Boolean.TRUE.equals(tich)) {
                            if (!dsMaSPDaChon.contains(maSP)) {
                                dsMaSPDaChon.add(maSP);
                            }
                        } else {
                            dsMaSPDaChon.remove(maSP);
                        }
                        capNhatNhanPhamVi.run();
                    }
                });

        Runnable taiBangSanPhamTonKho =
                () -> {
                    dangCapNhatBangSP[0] = true;
                    try {
                        damBaoKetNoi();
                        modelSP.setRowCount(0);

                        String loai = String.valueOf(cbLocLoaiSP.getSelectedItem());
                        String hang = String.valueOf(cbLocHangSP.getSelectedItem());
                        int tuoiTonMin = docSoNguyenKhongAm(txtTuoiTonToiThieu.getText(), 0);
                        Integer banMax = docSoNguyenTuyChon(txtBan30NgayToiDa.getText());

                        LocalDate denNgay = LocalDate.now();
                        LocalDate tuNgay = denNgay.minusDays(29);
                        String cheDo =
                                (tuoiTonMin > 0 || banMax != null) ? "TON_LAU" : "TAT_CA";

                        List<Object[]> dsPhanTich =
                                dashboardBUS.phanTichTonVaBanChay(
                                        tuNgay, denNgay, loai, hang, cheDo, false);

                        for (int i = 0; i < dsPhanTich.size(); i++) {
                            Object[] r = dsPhanTich.get(i);
                            String maSP = String.valueOf(r[0]);
                            String tenSP = String.valueOf(r[1]);
                            String loaiSP = String.valueOf(r[2]);
                            String hangSP = String.valueOf(r[3]);
                            int tonHienTai = ((Number) r[4]).intValue();
                            int daBan30Ngay = ((Number) r[5]).intValue();
                            int tuoiTon = ((Number) r[6]).intValue();
                            String danhGia = String.valueOf(r[8]);

                            if (tuoiTon < tuoiTonMin) {
                                continue;
                            }
                            if (banMax != null && daBan30Ngay > banMax.intValue()) {
                                continue;
                            }

                            modelSP.addRow(
                                    new Object[] {
                                        Boolean.valueOf(dsMaSPDaChon.contains(maSP)),
                                        maSP,
                                        tenSP,
                                        hangSP,
                                        loaiSP,
                                        Integer.valueOf(tonHienTai),
                                        Integer.valueOf(tuoiTon),
                                        Integer.valueOf(daBan30Ngay),
                                        danhGia
                                    });
                        }
                        GiaoDien.chinhCot(bangSP);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Không thể lọc dữ liệu tồn kho:\n" + ex.getMessage(),
                                "Thông báo",
                                JOptionPane.WARNING_MESSAGE);
                    } finally {
                        dangCapNhatBangSP[0] = false;
                        capNhatNhanPhamVi.run();
                    }
                };

        // Điền dữ liệu ban đầu cho Phần 1
        if (cheDoTaoMoi) {
            try {
                damBaoKetNoi();
                txtMaKM.setText(bus.layMaTiepTheo());
            } catch (SQLException ex) {
                txtMaKM.setText("Tự sinh khi lưu");
            }
            cbMucTieu.setSelectedIndex(0);
            cbLoaiKM.setSelectedIndex(0);
            txtGiaTriGiam.setText("10");
            txtGiamToiDa.setText("");
            txtSoLuongTang.setText("0");
            txtDonToiThieu.setText("0");
            txtNgayBatDau.setText(GiaoDien.ngayVN(LocalDate.now()));
            txtNgayKetThuc.setText(GiaoDien.ngayVN(LocalDate.now().plusMonths(1)));
            cbTrangThai.setSelectedIndex(0);
        } else {
            txtMaKM.setText(duLieuSua.getMaKhuyenMai());
            txtTenCT.setText(
                    duLieuSua.getTenChuongTrinh() == null ? "" : duLieuSua.getTenChuongTrinh());
            cbMucTieu.setSelectedItem(duLieuSua.getMucTieu());
            if (ChuongTrinhKhuyenMai.GIAM_TIEN.equals(duLieuSua.getLoaiKhuyenMai())) {
                cbLoaiKM.setSelectedIndex(1);
            } else if (ChuongTrinhKhuyenMai.MUA_TANG.equals(duLieuSua.getLoaiKhuyenMai())) {
                cbLoaiKM.setSelectedIndex(2);
            } else {
                cbLoaiKM.setSelectedIndex(0);
            }
            txtGiaTriGiam.setText(formatGia(duLieuSua.getGiaTriGiam()));
            txtGiamToiDa.setText(
                    duLieuSua.getGiamToiDa() == null
                            ? ""
                            : formatGia(duLieuSua.getGiamToiDa().doubleValue()));
            chonSanPhamTangTrongCombo(cbSanPhamTang, duLieuSua.getMaSanPhamTang());
            txtSoLuongTang.setText(String.valueOf(duLieuSua.getSoLuongTang()));
            txtDonToiThieu.setText(formatGia(duLieuSua.getDonToiThieu()));
            txtNgayBatDau.setText(GiaoDien.ngayVN(duLieuSua.getNgayBatDau()));
            txtNgayKetThuc.setText(GiaoDien.ngayVN(duLieuSua.getNgayKetThuc()));
            cbTrangThai.setSelectedItem(duLieuSua.getTrangThai());
        }

        txtTenCT.setEditable(laAdmin);
        cbMucTieu.setEnabled(laAdmin);
        cbLoaiKM.setEnabled(laAdmin);
        txtDonToiThieu.setEditable(laAdmin);
        txtNgayBatDau.setEditable(laAdmin);
        txtNgayKetThuc.setEditable(laAdmin);
        cbTrangThai.setEnabled(laAdmin);

        cbLoaiKM.addActionListener(
                ev -> {
                    capNhatOTheoLoai.run();
                    Object capNhatDoc = txtGiaTriGiam.getClientProperty("capNhatDocTien");
                    if (capNhatDoc instanceof Runnable) ((Runnable) capNhatDoc).run();
                });
        radChonLoc.addActionListener(ev -> capNhatNhanPhamVi.run());
        radToanBo.addActionListener(ev -> capNhatNhanPhamVi.run());

        final List<String[]> dsCapSP = new ArrayList<>();
        try {
            for (SanPham spItem : new SanPham_BUS().getAllSanPham()) {
                dsCapSP.add(new String[] {spItem.getLoaiHang(), spItem.getThuongHieu()});
            }
        } catch (Exception ignore) {
        }
        final boolean[] dangLienDong = {false};
        cbLocLoaiSP.addActionListener(
                ev -> {
                    if (dangLienDong[0]) return;
                    dangLienDong[0] = true;
                    try {
                        GiaoDien.dongBoLienDongLoaiVaHang(dsCapSP, cbLocLoaiSP, cbLocHangSP, true);
                    } finally {
                        dangLienDong[0] = false;
                    }
                    taiBangSanPhamTonKho.run();
                });
        cbLocHangSP.addActionListener(
                ev -> {
                    if (dangLienDong[0]) return;
                    dangLienDong[0] = true;
                    try {
                        GiaoDien.dongBoLienDongLoaiVaHang(dsCapSP, cbLocLoaiSP, cbLocHangSP, false);
                    } finally {
                        dangLienDong[0] = false;
                    }
                    taiBangSanPhamTonKho.run();
                });
        GiaoDien.ganLocTuDong(txtTuoiTonToiThieu, 220, taiBangSanPhamTonKho);
        GiaoDien.ganLocTuDong(txtBan30NgayToiDa, 220, taiBangSanPhamTonKho);

        btnLocBanCham.addActionListener(
                ev -> {
                    txtTuoiTonToiThieu.setText("30");
                    txtBan30NgayToiDa.setText("2");
                    taiBangSanPhamTonKho.run();
                });
        btnHienTatCaSP.addActionListener(
                ev -> {
                    dangLienDong[0] = true;
                    try {
                        napBoLocLoaiVaHang(cbLocLoaiSP, cbLocHangSP);
                        cbLocLoaiSP.setSelectedIndex(0);
                        cbLocHangSP.setSelectedIndex(0);
                    } finally {
                        dangLienDong[0] = false;
                    }
                    txtTuoiTonToiThieu.setText("0");
                    txtBan30NgayToiDa.setText("");
                    taiBangSanPhamTonKho.run();
                });
        btnChonTatCaLoc.addActionListener(
                ev -> {
                    if (!radChonLoc.isSelected()) {
                        radChonLoc.setSelected(true);
                    }
                    dangCapNhatBangSP[0] = true;
                    try {
                        for (int r = 0; r < modelSP.getRowCount(); r++) {
                            modelSP.setValueAt(Boolean.TRUE, r, 0);
                            String maSP = String.valueOf(modelSP.getValueAt(r, 1)).trim();
                            if (!dsMaSPDaChon.contains(maSP)) {
                                dsMaSPDaChon.add(maSP);
                            }
                        }
                    } finally {
                        dangCapNhatBangSP[0] = false;
                        capNhatNhanPhamVi.run();
                    }
                });
        btnBoChonTatCa.addActionListener(
                ev -> {
                    dangCapNhatBangSP[0] = true;
                    try {
                        dsMaSPDaChon.clear();
                        for (int r = 0; r < modelSP.getRowCount(); r++) {
                            modelSP.setValueAt(Boolean.FALSE, r, 0);
                        }
                    } finally {
                        dangCapNhatBangSP[0] = false;
                        capNhatNhanPhamVi.run();
                    }
                });

        // Dựng giao diện Phần 1
        JPanel formDau =
                GiaoDien.form(
                        1,
                        "Mã chương trình khuyến mãi",
                        txtMaKM,
                        "Tên chương trình khuyến mãi",
                        txtTenCT,
                        "Mục tiêu chương trình (chọn gợi ý hoặc nhập trực tiếp)",
                        cbMucTieu,
                        "Loại khuyến mãi",
                        cbLoaiKM);

        JPanel formUuDai =
                GiaoDien.form(
                        2,
                        "Mức giảm (% hoặc đ)",
                        GiaoDien.bocONhapTien(
                                txtGiaTriGiam,
                                () -> ChuongTrinhKhuyenMai.GIAM_TIEN.equals(cbLoaiKM.getSelectedItem())),
                        "Giảm tối đa (đ)",
                        GiaoDien.bocONhapTien(txtGiamToiDa),
                        "Sản phẩm tặng kèm",
                        cbSanPhamTang,
                        "Số lượng tặng",
                        txtSoLuongTang,
                        "Đơn tối thiểu (đ)",
                        GiaoDien.bocONhapTien(txtDonToiThieu),
                        "Trạng thái",
                        cbTrangThai,
                        "Ngày bắt đầu",
                        GiaoDien.oNgay(txtNgayBatDau),
                        "Ngày kết thúc",
                        GiaoDien.oNgay(txtNgayKetThuc));

        JPanel noiDungPhan1 = GiaoDien.doc(formDau, formUuDai);
        JPanel thePhan1 =
                GiaoDien.the(
                        "Phần 1 — Mục tiêu kinh doanh & Quy tắc ưu đãi",
                        GiaoDien.cuonForm(noiDungPhan1),
                        null);
        thePhan1.setToolTipText(
                "Chọn đúng mục tiêu giải phóng hàng tồn kho trước, sau đó cấu hình mức giảm hoặc quà tặng kèm.");
        thePhan1.setMinimumSize(new Dimension(380, 420));

        // Dựng giao diện Phần 2
        JPanel dongPhamVi = taoDong(radChonLoc, radToanBo);
        JPanel formBoLocTon =
                GiaoDien.form(
                        4,
                        "Loại hàng",
                        cbLocLoaiSP,
                        "Thương hiệu",
                        cbLocHangSP,
                        "Tuổi tồn tối thiểu (ngày)",
                        txtTuoiTonToiThieu,
                        "Số lượng bán 30 ngày tối đa",
                        txtBan30NgayToiDa);
        JPanel dongNutLocSP =
                taoDong(
                        btnLocBanCham,
                        btnHienTatCaSP,
                        btnChonTatCaLoc,
                        btnBoChonTatCa);

        JPanel vungPhan2 = new JPanel(new BorderLayout(0, 8));
        vungPhan2.setOpaque(false);
        vungPhan2.add(GiaoDien.doc(dongPhamVi, formBoLocTon, dongNutLocSP), BorderLayout.NORTH);
        vungPhan2.add(GiaoDien.cuon(bangSP), BorderLayout.CENTER);

        JPanel thePhan2 =
                GiaoDien.the(
                        "Phần 2 — Bộ lọc Hàng tồn kho / Bán chậm để gắn sản phẩm áp dụng",
                        vungPhan2,
                        lblTrangThaiChonSP);
        thePhan2.setMinimumSize(new Dimension(540, 420));

        // Nút lưu / đóng của hộp thoại
        JButton btnLuuDialog =
                GiaoDien.nutChinh(cheDoTaoMoi ? "Lưu chương trình mới" : "Lưu cập nhật");
        JButton btnDongDialog = taoNut("Đóng");
        btnLuuDialog.setEnabled(laAdmin);

        btnDongDialog.addActionListener(ev -> dlg.dispose());
        btnLuuDialog.addActionListener(
                ev -> {
                    try {
                        ChuongTrinhKhuyenMai km = new ChuongTrinhKhuyenMai();
                        km.setMaKhuyenMai(cheDoTaoMoi ? null : duLieuSua.getMaKhuyenMai());

                        String ten = txtTenCT.getText().trim();
                        kiemTraRong(ten, "Tên chương trình khuyến mãi");
                        km.setTenChuongTrinh(ten);

                        Object mucTieuObj = cbMucTieu.getEditor().getItem();
                        String mucTieuStr =
                                mucTieuObj == null
                                        ? String.valueOf(cbMucTieu.getSelectedItem())
                                        : mucTieuObj.toString().trim();
                        kiemTraRong(mucTieuStr, "Mục tiêu chương trình");
                        km.setMucTieu(mucTieuStr);

                        int loaiIdx = cbLoaiKM.getSelectedIndex();
                        if (loaiIdx == 0) {
                            km.setLoaiKhuyenMai(ChuongTrinhKhuyenMai.GIAM_PHAN_TRAM);
                            kiemTraRong(txtGiaTriGiam.getText(), "Mức giảm (%)");
                            double pt = InHoaDon.soTien(txtGiaTriGiam.getText().trim());
                            if (pt <= 0 || pt > 100.0) {
                                throw new IllegalArgumentException(
                                        "Mức giảm theo % phải lớn hơn 0 và tối đa 100%.");
                            }
                            km.setGiaTriGiam(pt);
                            km.setGiamToiDa(docGiamToiDa(txtGiamToiDa.getText()));
                            km.setMaSanPhamTang(null);
                            km.setSoLuongTang(0);
                        } else if (loaiIdx == 1) {
                            km.setLoaiKhuyenMai(ChuongTrinhKhuyenMai.GIAM_TIEN);
                            kiemTraRong(txtGiaTriGiam.getText(), "Số tiền giảm trực tiếp");
                            double tienGiam = InHoaDon.soTien(txtGiaTriGiam.getText().trim());
                            if (tienGiam <= 0) {
                                throw new IllegalArgumentException(
                                        "Số tiền giảm trực tiếp phải lớn hơn 0 VND.");
                            }
                            km.setGiaTriGiam(tienGiam);
                            km.setGiamToiDa(docGiamToiDa(txtGiamToiDa.getText()));
                            km.setMaSanPhamTang(null);
                            km.setSoLuongTang(0);
                        } else {
                            km.setLoaiKhuyenMai(ChuongTrinhKhuyenMai.MUA_TANG);
                            SanPham spTang = (SanPham) cbSanPhamTang.getSelectedItem();
                            if (spTang == null) {
                                throw new IllegalArgumentException(
                                        "Vui lòng chọn sản phẩm tặng kèm.");
                            }
                            kiemTraRong(txtSoLuongTang.getText(), "Số lượng tặng kèm");
                            int slTang = Integer.parseInt(txtSoLuongTang.getText().trim());
                            if (slTang <= 0) {
                                throw new IllegalArgumentException(
                                        "Số lượng tặng kèm phải là số nguyên dương.");
                            }
                            km.setGiaTriGiam(0.0);
                            km.setGiamToiDa(null);
                            km.setMaSanPhamTang(spTang.getMaSanPham());
                            km.setSoLuongTang(slTang);
                        }

                        String donMinTxt = txtDonToiThieu.getText().trim();
                        double donMin = donMinTxt.isEmpty() ? 0.0 : InHoaDon.soTien(donMinTxt);
                        if (donMin < 0) {
                            throw new IllegalArgumentException("Đơn tối thiểu không được âm.");
                        }
                        km.setDonToiThieu(donMin);

                        LocalDate batDau = docNgay(txtNgayBatDau.getText(), "Ngày bắt đầu");
                        LocalDate ketThuc = docNgay(txtNgayKetThuc.getText(), "Ngày kết thúc");
                        if (ketThuc.isBefore(batDau)) {
                            throw new IllegalArgumentException(
                                    "Ngày kết thúc không được trước ngày bắt đầu.");
                        }
                        km.setNgayBatDau(batDau);
                        km.setNgayKetThuc(ketThuc);
                        km.setTrangThai((String) cbTrangThai.getSelectedItem());

                        if (radToanBo.isSelected()) {
                            km.setDsMaSanPham(new ArrayList<>());
                        } else {
                            if (dsMaSPDaChon.isEmpty()) {
                                throw new IllegalArgumentException(
                                        "Vui lòng tích chọn ít nhất 1 sản phẩm ở Phần 2, hoặc chọn 'Áp dụng toàn bộ sản phẩm cửa hàng'.");
                            }
                            km.setDsMaSanPham(new ArrayList<>(dsMaSPDaChon));
                        }

                        if (cheDoTaoMoi) {
                            bus.insertChuongTrinhKhuyenMai(km, tk);
                            JOptionPane.showMessageDialog(
                                    dlg,
                                    "Đã tạo chương trình khuyến mãi "
                                            + km.getMaKhuyenMai()
                                            + " thành công.");
                        } else {
                            bus.updateChuongTrinhKhuyenMai(km, tk);
                            JOptionPane.showMessageDialog(
                                    dlg,
                                    "Đã cập nhật chương trình khuyến mãi "
                                            + km.getMaKhuyenMai()
                                            + " thành công.");
                        }
                        dlg.dispose();
                        loadDataToTable();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Lỗi SQL:\n" + ex.getMessage(),
                                "Lỗi SQL",
                                JOptionPane.ERROR_MESSAGE);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Mức giảm, đơn tối thiểu và số lượng tặng phải là số hợp lệ.",
                                "Dữ liệu chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                    } catch (Exception ex) {
                        thongBaoLoi(dlg, ex);
                    }
                });

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JSplitPane chiaHaiBuoc =
                GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, thePhan1, thePhan2, 0.38);
        root.add(chiaHaiBuoc, BorderLayout.CENTER);

        JPanel chanDialog = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        chanDialog.setOpaque(false);
        chanDialog.add(btnLuuDialog);
        chanDialog.add(btnDongDialog);
        root.add(chanDialog, BorderLayout.SOUTH);

        GiaoDien.trangTri(root);
        radChonLoc.setForeground(PRIMARY_DARK);
        radChonLoc.setFont(GiaoDien.phong(Font.BOLD, 13));
        radToanBo.setForeground(TEXT);
        radToanBo.setFont(GiaoDien.phong(Font.BOLD, 13));
        capNhatOTheoLoai.run();
        taiBangSanPhamTonKho.run();
        // Nếu tạo mới mà bộ lọc mặc định (>=30 ngày, bán <=2) không có SP nào, tự mở rộng hiển thị tất cả SP để dễ chọn
        if (cheDoTaoMoi && modelSP.getRowCount() == 0) {
            txtTuoiTonToiThieu.setText("0");
            txtBan30NgayToiDa.setText("");
            taiBangSanPhamTonKho.run();
        }

        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.setSize(new Dimension(1220, 740));
        dlg.setMinimumSize(new Dimension(980, 620));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void napDanhSachSanPhamTang(JComboBox<SanPham> cb, String maSPDangChon) {
        cb.removeAllItems();
        try {
            damBaoKetNoi();
            List<SanPham> dsSP = sanPhamBUS.getAllSanPham();
            for (int i = 0; i < dsSP.size(); i++) {
                SanPham sp = dsSP.get(i);
                if ("Đang bán".equals(sp.getTrangThai())
                        || (maSPDangChon != null
                                && maSPDangChon.equalsIgnoreCase(sp.getMaSanPham()))) {
                    cb.addItem(sp);
                }
            }
            chonSanPhamTangTrongCombo(cb, maSPDangChon);
        } catch (SQLException ignore) {
            // Sẽ báo lỗi khi lưu nếu chưa kết nối được SQL
        }
    }

    private void chonSanPhamTangTrongCombo(JComboBox<SanPham> cb, String maSP) {
        if (maSP == null || maSP.trim().isEmpty()) {
            if (cb.getItemCount() > 0) {
                cb.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < cb.getItemCount(); i++) {
            SanPham sp = cb.getItemAt(i);
            if (sp != null && maSP.trim().equalsIgnoreCase(sp.getMaSanPham())) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    private void napBoLocLoaiVaHang(JComboBox<String> cbLoai, JComboBox<String> cbHang) {
        try {
            damBaoKetNoi();
            List<String> dsLoai = dashboardBUS.danhSachLoaiHang();
            List<String> dsHang = dashboardBUS.danhSachThuongHieu();
            cbLoai.removeAllItems();
            cbLoai.addItem("Tất cả");
            for (int i = 0; i < dsLoai.size(); i++) {
                cbLoai.addItem(dsLoai.get(i));
            }
            cbHang.removeAllItems();
            cbHang.addItem("Tất cả");
            for (int i = 0; i < dsHang.size(); i++) {
                cbHang.addItem(dsHang.get(i));
            }
        } catch (SQLException ignore) {
            // Giữ mặc định "Tất cả"
        }
    }

    private Double docGiamToiDa(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        double v = InHoaDon.soTien(text.trim());
        if (v <= 0) {
            throw new IllegalArgumentException(
                    "Mức giảm tối đa phải lớn hơn 0 VND (hoặc để trống nếu không giới hạn).");
        }
        return Double.valueOf(v);
    }

    private LocalDate docNgay(String text, String tenTruong) {
        kiemTraRong(text, tenTruong);
        return GiaoDien.docNgayVN(text, tenTruong);
    }

    private int docSoNguyenKhongAm(String text, int macDinh) {
        if (text == null || text.trim().isEmpty()) {
            return macDinh;
        }
        int n = Integer.parseInt(text.trim());
        if (n < 0) {
            throw new IllegalArgumentException("Tuổi tồn tối thiểu không được âm.");
        }
        return n;
    }

    private Integer docSoNguyenTuyChon(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        int n = Integer.parseInt(text.trim());
        if (n < 0) {
            throw new IllegalArgumentException("Số lượng bán tối đa không được âm.");
        }
        return Integer.valueOf(n);
    }

    private void damBaoKetNoi() throws SQLException {
        if (!SaoLuu_BUS.daKetNoiCSDL()) {
            SaoLuu_BUS.ketNoiCSDL();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnMoi)) {
                taoMoi();
            } else if (o.equals(btnSua)) {
                ChuongTrinhKhuyenMai chon = layChuongTrinhDangChon();
                if (chon == null) {
                    throw new IllegalArgumentException(
                            "Vui lòng chọn một chương trình khuyến mãi để sửa hoặc xem chi tiết.");
                }
                moHopThoaiKhuyenMai(chon);
            } else if (o.equals(btnXoa)) {
                xoaChuongTrinhDangChon();
            } else if (o.equals(btnTim)
                    || o.equals(txtTim)
                    || o.equals(cboLocLoai)
                    || o.equals(cboLocTrangThai)) {
                loadDataToTable();
            } else if (o.equals(btnBoLoc)) {
                txtTim.setText("");
                cboLocLoai.setSelectedIndex(0);
                cboLocTrangThai.setSelectedIndex(0);
                loadDataToTable();
            } else if (o.equals(btnTai)) {
                loadDataToTable();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this, "Lỗi SQL:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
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
                c, e.getMessage(), "Không thực hiện được", JOptionPane.WARNING_MESSAGE);
    }

    private JButton taoNut(String t) {
        return GiaoDien.nut(t);
    }

    private void kiemTraRong(String s, String ten) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + ten + ".");
        }
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTat(this, "control N", btnMoi);
        GiaoDien.phimTat(this, "DELETE", btnXoa);
        GiaoDien.phimTat(this, "F5", btnTai);
        GiaoDien.phimTat(this, "control F", () -> txtTim.requestFocusInWindow());
    }
}
