package gui;

import bus.ChiTietDoiTra_BUS;
import bus.ChiTietHoaDon_BUS;
import bus.HoaDon_BUS;
import bus.PhieuDoiTra_BUS;
import bus.SanPhamSerial_BUS;

import entity.ChiTietDoiTra;
import entity.ChiTietHoaDon;
import entity.ChuongTrinhKhuyenMai;
import entity.HoaDon;
import entity.PhieuDoiTra;
import entity.TaiKhoan;

import until.GiaoDien;
import until.InHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PhieuDoiTra_GUI extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            TEXT = GiaoDien.TEXT,
            BORDER = GiaoDien.BORDER,
            ERROR = GiaoDien.ERROR,
            MUTED = GiaoDien.MUTED;

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private String ma;
    private PhieuDoiTra phieuDangMo;
    private boolean dangCapNhatBoLoc;
    private final JTabbedPane tabs = new JTabbedPane();
    private List<PhieuDoiTra> ds = new ArrayList<>();
    private List<Object[]> diemTinhLai = new ArrayList<>();
    private final List<PhieuDoiTra> ketQuaLoc = new ArrayList<>();
    private final List<PhieuDoiTra> hienThi = new ArrayList<>();
    private final GiaoDien.ThanhPhanTrang phanTrang =
            new GiaoDien.ThanhPhanTrang(this::hienThiTrangHienTai);
    private final List<ChiTietDoiTra> dong = new ArrayList<>();
    private final List<JCheckBox> dsCheckSerial = new ArrayList<>();

    private final JTextField hd = new JTextField(18),
            lyDo = new JTextField(28),
            txtGhiChuTinhTrang = new JTextField(18),
            txtQuetSerialTra = new JTextField(18),
            txtTim = new JTextField(16),
            tu = new JTextField("01/01/2020", 10),
            den = new JTextField(GiaoDien.ngayVN(LocalDate.now()), 10);

    private final JComboBox<ChiTietHoaDon> dongGoc = new JComboBox<>();
    private final JComboBox<String> loaiTinhTrang =
                    new JComboBox<>(new String[] {"Nguyên vẹn", "Lỗi"}),
            loc =
                    new JComboBox<>(
                            new String[] {
                                "Tất cả", "Chờ duyệt", "Đã duyệt", "Hoàn tất", "Từ chối"
                            });
    private final JSpinner sl = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));

    private final JButton btnTai = taoNut("Làm mới"),
            btnMoi = GiaoDien.nutChinh("Phiếu mới"),
            btnSua,
            btnXoa = taoNut("Xóa phiếu"),
            btnDuyet = GiaoDien.nutChinh("Duyệt"),
            btnTuChoi = taoNut("Từ chối"),
            btnDuyetCT = GiaoDien.nutChinh("Duyệt phiếu"),
            btnTuChoiCT = taoNut("Từ chối"),
            btnHoan = GiaoDien.nutChinh("Hoàn tất trả hàng"),
            btnHoanCT = GiaoDien.nutChinh("Hoàn tất trả hàng"),
            btnTaiHD = GiaoDien.nutChinh("Lấy sản phẩm"),
            btnChonDuSerial = taoNut("Chọn theo số lượng"),
            btnBoChonSerial = taoNut("Bỏ chọn Serial"),
            btnThem = GiaoDien.nutChinh("Thêm dòng trả"),
            btnThemQuaTang = GiaoDien.nutVang("Thu hồi quà tặng khuyến mãi"),
            btnBo = taoNut("Bỏ dòng"),
            btnXemSerialDong = taoNut("Xem Serial dòng chọn"),
            btnLuu = GiaoDien.nutChinh("Lưu chờ duyệt");

    private final JLabel lblMa = new JLabel("Phiếu mới"),
            lblThongTinHD = GiaoDien.nhan(" ", 12, false, MUTED),
            lblHuongDanSerial = GiaoDien.nhan("Sản phẩm không quản lý Serial.", 12, true, PRIMARY),
            lblTongHoanDuKien = GiaoDien.nhan("Tổng hoàn dự kiến: 0 đ", 13, true, PRIMARY);

    private final JPanel panelChonSerial = new JPanel(new BorderLayout(8, 6));
    private final JPanel danhSachTickSerial = GiaoDien.dong();
    private final JPanel nhapDong = new JPanel(new BorderLayout(8, 6));

    private final DefaultTableModel
            model =
                    taoModel(
                            "Mã phiếu",
                            "Hóa đơn gốc",
                            "Ngày lập",
                            "Người lập",
                            "Trạng thái",
                            "Điểm hoàn",
                            "Điểm thu hồi",
                            "Lý do"),
            modelCT =
                    taoModel(
                            "Mã sản phẩm",
                            "Tên sản phẩm",
                            "Loại dòng",
                            "Số lượng trả",
                            "Loại tình trạng",
                            "Mô tả tình trạng",
                            "Serial trả",
                            "Tiền hoàn dự kiến / đã chốt");
    private final JTable table = taoBang(model), tableCT = taoBang(modelCT);

    public PhieuDoiTra_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());
        this.btnSua = taoNut(laAdmin ? "Kiểm tra chi tiết phiếu" : "Mở / sửa phiếu");

        hienThiLuaChon(dongGoc, "Chọn sản phẩm trong hóa đơn gốc", 300);
        GiaoDien.boCuc(this);

        // ===== Tab 1: Danh sách phiếu đổi trả =====
        JPanel danhSach = new JPanel(new BorderLayout(0, 8));
        danhSach.setOpaque(false);
        txtTim.setColumns(14);
        danhSach.add(
                GiaoDien.doc(
                        GiaoDien.form(
                                4,
                                "Phiếu / Hóa đơn / Số điện thoại / Nhân viên",
                                txtTim,
                                "Trạng thái",
                                loc,
                                "Từ ngày",
                                GiaoDien.oNgay(tu, false, false, () -> locBangTaiCho(true, true)),
                                "Đến ngày",
                                GiaoDien.oNgay(den, false, false, () -> locBangTaiCho(true, true))),
                        taoDong(btnTai)),
                BorderLayout.NORTH);
        danhSach.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        JPanel thanhNutDanhSach;
        if (laAdmin) {
            btnMoi.setVisible(false);
            btnMoi.setEnabled(false);
            btnXoa.setVisible(false);
            btnXoa.setEnabled(false);
            btnHoan.setText("Đối soát khoản chi");
            btnHoan.setEnabled(false);
            btnHoan.setVisible(false);
            btnHoanCT.setText("Đối soát khoản chi");
            btnHoanCT.setEnabled(false);
            btnHoanCT.setVisible(false);
            thanhNutDanhSach = taoDong(btnSua, btnDuyet, btnTuChoi, btnHoan);
        } else {
            btnDuyet.setVisible(false);
            btnDuyet.setEnabled(false);
            btnTuChoi.setVisible(false);
            btnTuChoi.setEnabled(false);
            btnDuyetCT.setVisible(false);
            btnDuyetCT.setEnabled(false);
            btnTuChoiCT.setVisible(false);
            btnTuChoiCT.setEnabled(false);
            thanhNutDanhSach = taoDong(btnMoi, btnSua, btnXoa, btnHoan);
        }
        JPanel chanDanhSach = new JPanel(new BorderLayout(8, 0));
        chanDanhSach.setOpaque(false);
        chanDanhSach.add(thanhNutDanhSach, BorderLayout.WEST);
        chanDanhSach.add(phanTrang, BorderLayout.EAST);
        JPanel tren = GiaoDien.the(null, danhSach, chanDanhSach);

        // ===== Tab 2: Chi tiết phiếu đổi trả =====
        JPanel hoaDonGoc = new JPanel(new BorderLayout(8, 0));
        hoaDonGoc.setOpaque(false);
        hoaDonGoc.add(hd, BorderLayout.CENTER);
        if (!laAdmin) {
            hoaDonGoc.add(btnTaiHD, BorderLayout.EAST);
        }
        JPanel form = GiaoDien.form(2, "Hóa đơn gốc", hoaDonGoc, "Lý do đổi trả", lyDo);

        txtGhiChuTinhTrang.setToolTipText("Ghi chú thực tế: Đủ hộp phụ kiện, Trầy xước, Lỗi nguồn...");
        nhapDong.setOpaque(false);
        nhapDong.add(dongGoc, BorderLayout.CENTER);
        nhapDong.add(
                taoDong(
                        new JLabel("Số lượng:"),
                        sl,
                        new JLabel("Tình trạng:"),
                        loaiTinhTrang,
                        new JLabel("Mô tả:"),
                        txtGhiChuTinhTrang,
                        btnThem,
                        btnThemQuaTang,
                        btnBo),
                BorderLayout.SOUTH);
        btnThemQuaTang.setVisible(false);

        txtQuetSerialTra.setToolTipText("Quét hoặc nhập mã Serial khách mang trả rồi nhấn Enter");
        JPanel dauSerial =
                taoDong(
                        lblHuongDanSerial,
                        new JLabel("Quét Serial trả:"),
                        txtQuetSerialTra,
                        btnChonDuSerial,
                        btnBoChonSerial);
        JScrollPane cuonTickSerial = GiaoDien.cuon(danhSachTickSerial);
        cuonTickSerial.setPreferredSize(new Dimension(500, 74));

        panelChonSerial.setBackground(GiaoDien.FORM_BACKGROUND);
        panelChonSerial.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(6, 10, 8, 10)));
        panelChonSerial.add(dauSerial, BorderLayout.NORTH);
        panelChonSerial.add(cuonTickSerial, BorderLayout.CENTER);
        panelChonSerial.setVisible(false);

        lblMa.setFont(GiaoDien.phong(Font.BOLD, 15));
        lblMa.setForeground(PRIMARY);

        JPanel dauChiTiet;
        if (laAdmin) {
            nhapDong.setVisible(false);
            panelChonSerial.setVisible(false);
            btnLuu.setVisible(false);
            btnLuu.setEnabled(false);
            dauChiTiet = GiaoDien.doc(lblMa, lblThongTinHD, form);
        } else {
            dauChiTiet = GiaoDien.doc(lblMa, lblThongTinHD, form, nhapDong, panelChonSerial);
        }

        JPanel chiTiet = new JPanel(new BorderLayout(0, 8));
        chiTiet.setOpaque(false);
        chiTiet.add(dauChiTiet, BorderLayout.NORTH);
        chiTiet.add(GiaoDien.cuon(tableCT), BorderLayout.CENTER);

        hd.setToolTipText("Nhập mã hóa đơn đã thanh toán rồi bấm Lấy sản phẩm");
        btnTaiHD.setToolTipText("Tải danh sách sản phẩm thuộc hóa đơn gốc đã thanh toán");
        btnThemQuaTang.setToolTipText(
                "Thêm dòng thu hồi quà tặng khuyến mãi MUA_TANG vào phiếu trả");
        loaiTinhTrang.setToolTipText(
                "Nguyên vẹn: cộng lại tồn bán & trả Serial về Trong kho · Lỗi: đưa Serial sang Lỗi đổi trả");
        btnLuu.setToolTipText(
                "Lưu phiếu chờ duyệt (Nguyên vẹn: cộng tồn & trả Serial về kho · Lỗi: chuyển Serial sang Lỗi đổi trả)");
        btnDuyetCT.setToolTipText(
                "Quản lý kiểm tra kỹ Serial & tình trạng hàng trước khi duyệt phiếu");
        btnTuChoiCT.setToolTipText(
                "Quản lý kiểm tra kỹ Serial & tình trạng hàng trước khi từ chối phiếu");

        JPanel thanhNutChiTiet =
                laAdmin
                        ? taoDong(
                                btnXemSerialDong,
                                btnDuyetCT,
                                btnTuChoiCT,
                                btnHoanCT,
                                lblTongHoanDuKien)
                        : taoDong(
                                btnLuu,
                                btnHoanCT,
                                btnXemSerialDong,
                                lblTongHoanDuKien);
        JPanel duoi = GiaoDien.the("Nội dung phiếu đổi trả & Serial", chiTiet, thanhNutChiTiet);

        tabs.addTab("Danh sách phiếu", tren);
        tabs.addTab("Chi tiết phiếu", duoi);
        add(tabs, BorderLayout.CENTER);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tableCT.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        GiaoDien.trangTri(this);

        JButton[] cacNut = {
            btnTai,
            btnMoi,
            btnSua,
            btnXoa,
            btnDuyet,
            btnTuChoi,
            btnDuyetCT,
            btnTuChoiCT,
            btnHoan,
            btnHoanCT,
            btnTaiHD,
            btnChonDuSerial,
            btnBoChonSerial,
            btnThem,
            btnThemQuaTang,
            btnBo,
            btnXemSerialDong,
            btnLuu
        };
        for (int i = 0; i < cacNut.length; i++) {
            cacNut[i].addActionListener(this);
        }
        tu.addActionListener(this);
        den.addActionListener(this);
        loc.addActionListener(
                e -> {
                    if (!dangCapNhatBoLoc) {
                        locBangTaiCho(false, false);
                    }
                });
        txtTim.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                if (!dangCapNhatBoLoc) locBangTaiCho(false, false);
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                if (!dangCapNhatBoLoc) locBangTaiCho(false, false);
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                if (!dangCapNhatBoLoc) locBangTaiCho(false, false);
                            }
                        });
        GiaoDien.ganBoQuet1D(txtTim, false, () -> locBangTaiCho(true, true));
        GiaoDien.ganBoQuet1D(
                hd,
                true,
                () -> {
                    if (!laAdmin && btnTaiHD.isEnabled()) {
                        btnTaiHD.doClick();
                    }
                });
        GiaoDien.ganBoQuet1D(txtQuetSerialTra, true, this::xuLyQuetSerialTra);
        dongGoc.addActionListener(e -> capNhatKhungSerialTheoDongGoc());
        tabs.addChangeListener(e -> focusOQuet());

        table.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) capNhatNutPhieu();
                        });
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && btnSua.isEnabled()) {
                            btnSua.doClick();
                        }
                    }
                });
        txtTim.setToolTipText("Gõ mã phiếu, mã hóa đơn, mã nhân viên hoặc nhập số điện thoại khách rồi nhấn Enter");
        tu.setToolTipText("Ngày lập từ: dd/MM/yyyy");
        den.setToolTipText("Ngày lập đến: dd/MM/yyyy");
        ganPhimTat();
        loadDataToTable();
        capNhatForm();
    }

    public void focusOQuet() {
        javax.swing.SwingUtilities.invokeLater(
                () -> {
                    if (tabs.getSelectedIndex() == 0) {
                        GiaoDien.tieuDiem(txtTim);
                        return;
                    }
                    if (hd.isEditable() && hd.isEnabled() && hd.getText().trim().isEmpty()) {
                        GiaoDien.tieuDiem(hd);
                    } else if (panelChonSerial.isVisible()
                            && txtQuetSerialTra.isEnabled()
                            && txtQuetSerialTra.isEditable()) {
                        GiaoDien.tieuDiem(txtQuetSerialTra);
                    } else if (hd.isEditable() && hd.isEnabled()) {
                        GiaoDien.tieuDiem(hd);
                    }
                });
    }

    public void loadDataToTable() {
        try {
            ds = new PhieuDoiTra_BUS().getAllPhieuDoiTra();
            diemTinhLai = new PhieuDoiTra_BUS().getDiemTinhLai();
            locBangTaiCho(true, true);
        } catch (SQLException e) {
            hienLoiSQL(e);
        }
    }

    private void locBangTaiCho(boolean traHoaDonTheoSDT, boolean baoLoiNhap) {
        PhieuDoiTra dangChon = phieuDangChon();
        String maChon = dangChon == null ? ma : dangChon.getMaPhieuDoiTra();
        try {
            String t = txtTim.getText().trim().toLowerCase(Locale.ROOT);
            LocalDate a = GiaoDien.docNgayVN(tu.getText(), "Từ ngày");
            LocalDate b = GiaoDien.docNgayVN(den.getText(), "Đến ngày");
            if (b.isBefore(a)) throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");

            model.setRowCount(0);
            hienThi.clear();

            List<String> phieuKhop = new ArrayList<>();
            boolean canTraMoRong = !t.isEmpty() && (traHoaDonTheoSDT || t.length() >= 3);
            if (canTraMoRong) {
                phieuKhop = new PhieuDoiTra_BUS().timTheoKhachHoacSerialTra(t, a, b);
            }
            ketQuaLoc.clear();
            for (int idx = 0; idx < ds.size(); idx++) {
                PhieuDoiTra p = ds.get(idx);
                if (p == null) continue;
                if (p.getNgayLap() != null) {
                    LocalDate ngayPhieu = p.getNgayLap().toLocalDate();
                    if (ngayPhieu.isBefore(a) || ngayPhieu.isAfter(b)) continue;
                }
                String maHDGoc = p.getHoaDonGoc() == null ? "" : p.getHoaDonGoc().getMaHoaDon();
                String maNVLap =
                        p.getNhanVienLap() == null ? "" : p.getNhanVienLap().getMaNhanVien();
                String lyDoPhieu = p.getLyDo() == null ? "" : p.getLyDo();
                String gop =
                        (p.getMaPhieuDoiTra() + " " + maHDGoc + " " + maNVLap + " " + lyDoPhieu)
                                .toLowerCase(Locale.ROOT);
                if (!gop.contains(t) && !phieuKhop.contains(p.getMaPhieuDoiTra())) continue;
                if (loc.getSelectedIndex() > 0 && !loc.getSelectedItem().equals(p.getTrangThai()))
                    continue;
                ketQuaLoc.add(p);
            }
            phanTrang.veTrangDau();
            hienThiTrangHienTai();
            if (ma != null) {
                phieuDangMo = null;
                for (int i = 0; i < ds.size(); i++) {
                    PhieuDoiTra p = ds.get(i);
                    if (ma.equals(p.getMaPhieuDoiTra())) {
                        phieuDangMo = p;
                        lblMa.setText(
                                ma
                                        + " — "
                                        + (p.isChoDoiSoatChi()
                                                ? "Hoàn tất · Chờ đối soát chi"
                                                : p.getTrangThai()));
                        break;
                    }
                }
            }
            if (maChon != null) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (maChon.equals(model.getValueAt(i, 0))) {
                        int viewRow = table.convertRowIndexToView(i);
                        if (viewRow >= 0) {
                            table.setRowSelectionInterval(viewRow, viewRow);
                        }
                        break;
                    }
                }
            }
            capNhatForm();
            capNhatNutPhieu();
        } catch (SQLException e) {
            if (baoLoiNhap) {
                hienLoiSQL(e);
            }
        } catch (IllegalArgumentException e) {
            if (baoLoiNhap) {
                JOptionPane.showMessageDialog(
                        this, e.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void hienThiTrangHienTai() {
        model.setRowCount(0);
        hienThi.clear();
        List<PhieuDoiTra> trang = phanTrang.layTrangHienTai(ketQuaLoc);
        for (int idx = 0; idx < trang.size(); idx++) {
            PhieuDoiTra p = trang.get(idx);
            String maHDGoc = p.getHoaDonGoc() == null ? "" : p.getHoaDonGoc().getMaHoaDon();
            String maNVLap =
                    p.getNhanVienLap() == null ? "" : p.getNhanVienLap().getMaNhanVien();
            String lyDoPhieu = p.getLyDo() == null ? "" : p.getLyDo();
            hienThi.add(p);
            int[] diem = {0, 0};
            for (int dIdx = 0; dIdx < diemTinhLai.size(); dIdx++) {
                Object[] dongDiem = diemTinhLai.get(dIdx);
                if (p.getMaPhieuDoiTra().equals(dongDiem[0])) {
                    diem[0] = ((Number) dongDiem[1]).intValue();
                    diem[1] = ((Number) dongDiem[2]).intValue();
                    break;
                }
            }
            model.addRow(
                    new Object[] {
                        p.getMaPhieuDoiTra(),
                        maHDGoc,
                        GiaoDien.ngayGioVN(p.getNgayLap()),
                        maNVLap,
                        p.isChoDoiSoatChi() ? "Hoàn tất · Chờ đối soát chi" : p.getTrangThai(),
                        diem[0],
                        diem[1],
                        lyDoPhieu
                    });
        }
        capNhatNutPhieu();
        GiaoDien.chinhCot(table);
    }

    private void hienDong() throws SQLException {
        modelCT.setRowCount(0);
        ChiTietDoiTra_BUS chiTietBUS = new ChiTietDoiTra_BUS();
        List<Object[]> tienTinhLai =
                ma == null ? new ArrayList<>() : chiTietBUS.getTienHoanTinhLai(ma);
        double tongHoan = chiTietBUS.tinhTongTienHoan(tienTinhLai);
        boolean coDongChuaLuu = false;
        for (int idx = 0; idx < dong.size(); idx++) {
            if (dong.get(idx).getPhieuDoiTra() == null) {
                coDongChuaLuu = true;
                break;
            }
        }
        if (ma == null) {
            lblTongHoanDuKien.setText("Tổng hoàn dự kiến: Tính khi lưu");
        } else if (phieuDangMo != null && "Từ chối".equals(phieuDangMo.getTrangThai())) {
            lblTongHoanDuKien.setText("Phiếu đã từ chối (0 đ)");
        } else if (phieuDangMo != null && "Hoàn tất".equals(phieuDangMo.getTrangThai())) {
            lblTongHoanDuKien.setText("Tổng hoàn đã chốt: " + formatGia(tongHoan) + " đ");
        } else if (coDongChuaLuu) {
            lblTongHoanDuKien.setText("Tổng hoàn dự kiến: Tính lại khi lưu");
        } else {
            lblTongHoanDuKien.setText("Tổng hoàn dự kiến: " + formatGia(tongHoan) + " đ");
        }
        boolean[] daGanTien = new boolean[tienTinhLai.size()];

        for (int idx = 0; idx < dong.size(); idx++) {
            ChiTietDoiTra d = dong.get(idx);
            String maSP = d.getChiTietHoaDon().getSanPham().getMaSanPham();
            String tenSP = d.getChiTietHoaDon().getSanPham().getTenSanPham();
            if (tenSP == null || tenSP.isBlank()) {
                tenSP = maSP;
            }
            double tien = 0.0;
            for (int k = 0; k < tienTinhLai.size(); k++) {
                if (daGanTien[k]) continue;
                Object[] dongTien = tienTinhLai.get(k);
                boolean khopSP = maSP.equals(dongTien[0]);
                boolean khopPhu =
                        dongTien.length < 4
                                || (Boolean.valueOf(d.isLaQuaTang()).equals(dongTien[2])
                                        && d.isNguyenVen()
                                                == "Nguyên vẹn"
                                                        .equals(String.valueOf(dongTien[3])));
                if (khopSP && khopPhu) {
                    tien = ((Number) dongTien[1]).doubleValue();
                    daGanTien[k] = true;
                    break;
                }
            }
            String loaiDong = d.isLaQuaTang() ? "Quà tặng khuyến mãi (0đ)" : "Hàng mua";
            String serialTxt =
                    (d.getDanhSachSerialTra() == null || d.getDanhSachSerialTra().isBlank())
                            ? "—"
                            : d.getDanhSachSerialTra();
            String tienHienThi;
            if (d.isLaQuaTang()) {
                tienHienThi = "0 đ (Thu hồi quà)";
            } else if (d.getPhieuDoiTra() == null) {
                tienHienThi = "Tính khi lưu";
            } else {
                tienHienThi = formatGia(tien) + " đ";
            }
            modelCT.addRow(
                    new Object[] {
                        maSP,
                        tenSP,
                        loaiDong,
                        d.getSoLuongTra(),
                        d.getLoaiTinhTrang(),
                        d.getTinhTrangHang(),
                        serialTxt,
                        tienHienThi
                    });
        }
        GiaoDien.chinhCot(tableCT);
        capNhatKhungSerialTheoDongGoc();
        capNhatForm();
        capNhatGioiHanSoLuongTra();
    }

    private void taiDongHD() throws Exception {
        dongGoc.removeAllItems();
        btnThemQuaTang.setVisible(false);
        String maHDNhap = hd.getText().trim();
        HoaDon h = new HoaDon_BUS().tim(maHDNhap);
        if (h == null || !"Đã thanh toán".equals(h.getTrangThaiThanhToan())) {
            lblThongTinHD.setForeground(ERROR);
            lblThongTinHD.setText("Chưa tìm thấy hóa đơn đã thanh toán: " + maHDNhap);
            throw new IllegalArgumentException(
                    "Nhập mã hóa đơn đã thanh toán. Tra số điện thoại hoặc Serial trong mục Hóa đơn để lấy mã.");
        }
        List<ChiTietHoaDon> dsDongGoc = new ChiTietHoaDon_BUS().getTheoHoaDon(h.getMaHoaDon());
        boolean coQuaTang = false;
        for (int i = 0; i < dsDongGoc.size(); i++) {
            ChiTietHoaDon d = dsDongGoc.get(i);
            dongGoc.addItem(d);
            if (d.isLaQuaTang()) {
                coQuaTang = true;
            }
        }
        String moTaKM = "Không có khuyến mãi";
        if (h.getKhuyenMai() != null) {
            ChuongTrinhKhuyenMai km = h.getKhuyenMai();
            moTaKM =
                    km.getTenChuongTrinh()
                            + (ChuongTrinhKhuyenMai.MUA_TANG.equals(km.getLoaiKhuyenMai())
                                    ? " [MUA TẶNG — lưu ý thu hồi quà tặng nếu đơn giữ lại dưới mức tối thiểu]"
                                    : "");
        }
        lblThongTinHD.setForeground(PRIMARY);
        lblThongTinHD.setText(
                "Hóa đơn: "
                        + h.getMaHoaDon()
                        + " · Ngày: "
                        + GiaoDien.ngayVN(h.getNgayThanhToan())
                        + " · Thanh toán: "
                        + h.getHinhThucThanhToan()
                        + " · Khuyến mãi: "
                        + moTaKM);
        btnThemQuaTang.setVisible(!laAdmin && coQuaTang);
        capNhatKhungSerialTheoDongGoc();
    }

    private List<String> laySerialConChonDuocChoDongGoc(ChiTietHoaDon g) {
        List<String> ketQua = new ArrayList<>();
        if (g == null
                || g.getSanPham() == null
                || !g.getSanPham().isQuanLySerial()
                || g.getHoaDon() == null) {
            return ketQua;
        }
        try {
            List<String> tuDB =
                    new PhieuDoiTra_BUS()
                            .layDanhSachSerialConDuocTra(
                                    g.getHoaDon().getMaHoaDon(),
                                    g.getSanPham().getMaSanPham(),
                                    g.isLaQuaTang(),
                                    ma);
            for (int i = 0; i < tuDB.size(); i++) {
                String sr = tuDB.get(i);
                if (!daChonSerialTrongBangTam(sr)) {
                    ketQua.add(sr);
                }
            }
        } catch (SQLException ex) {
            List<String> gocSr = g.tachDanhSachSerial();
            for (int i = 0; i < gocSr.size(); i++) {
                String sr = gocSr.get(i);
                if (!daChonSerialTrongBangTam(sr)) {
                    ketQua.add(sr);
                }
            }
        }
        return ketQua;
    }

    private boolean daChonSerialTrongBangTam(String soSerial) {
        for (int i = 0; i < dong.size(); i++) {
            List<String> dsSr = dong.get(i).tachDanhSachSerialTra();
            for (int j = 0; j < dsSr.size(); j++) {
                if (dsSr.get(j).equalsIgnoreCase(soSerial)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void capNhatKhungSerialTheoDongGoc() {
        if (laAdmin) {
            panelChonSerial.setVisible(false);
            return;
        }
        dsCheckSerial.clear();
        danhSachTickSerial.removeAll();
        ChiTietHoaDon g = (ChiTietHoaDon) dongGoc.getSelectedItem();
        if (g == null || g.getSanPham() == null || !g.getSanPham().isQuanLySerial()) {
            panelChonSerial.setVisible(false);
            revalidate();
            repaint();
            return;
        }
        List<String> khaDung = laySerialConChonDuocChoDongGoc(g);
        for (int i = 0; i < khaDung.size(); i++) {
            JCheckBox chk = new JCheckBox(khaDung.get(i));
            chk.setOpaque(false);
            chk.setFont(GiaoDien.phong(Font.BOLD, 12));
            chk.setForeground(TEXT);
            chk.addActionListener(
                    ev -> {
                        int dem = demSoSerialDangTick();
                        if (dem > 0) {
                            sl.setValue(Integer.valueOf(dem));
                        }
                        capNhatNhanDemSerial(khaDung.size());
                    });
            dsCheckSerial.add(chk);
            danhSachTickSerial.add(chk);
        }
        capNhatNhanDemSerial(khaDung.size());
        panelChonSerial.setVisible(true);
        danhSachTickSerial.revalidate();
        danhSachTickSerial.repaint();
        panelChonSerial.revalidate();
        panelChonSerial.repaint();
        capNhatGioiHanSoLuongTra();
    }

    /** Khóa giới hạn JSpinner số lượng trả ngay theo số còn lại của dòng gốc đang chọn. */
    private void capNhatGioiHanSoLuongTra() {
        if (laAdmin) return;
        boolean formMo =
                ma == null
                        || (phieuDangMo != null
                                && "Chờ duyệt".equals(phieuDangMo.getTrangThai())
                                && cuaMinh(phieuDangMo));
        if (!formMo) return;

        ChiTietHoaDon g = (ChiTietHoaDon) dongGoc.getSelectedItem();
        if (g == null || g.getSanPham() == null || g.getHoaDon() == null) {
            return;
        }
        int conDuocTraDB = g.getSoLuong();
        try {
            conDuocTraDB =
                    new PhieuDoiTra_BUS()
                            .soConTra(
                                    g.getHoaDon().getMaHoaDon(),
                                    g.getSanPham().getMaSanPham(),
                                    g.isLaQuaTang(),
                                    ma);
        } catch (SQLException ignore) {
        }
        int daThem = tinhTongSoLuongTrongBangTam(g.getSanPham().getMaSanPham(), g.isLaQuaTang());
        int soConLai = Math.max(0, conDuocTraDB - daThem);
        if (soConLai > 0) {
            int hienTai = ((Number) sl.getValue()).intValue();
            int giaTriMoi = Math.max(1, Math.min(hienTai, soConLai));
            sl.setModel(new SpinnerNumberModel(giaTriMoi, 1, soConLai, 1));
            javax.swing.JComponent ed = sl.getEditor();
            if (ed instanceof JSpinner.DefaultEditor) {
                javax.swing.JFormattedTextField ftf = ((JSpinner.DefaultEditor) ed).getTextField();
                if (ftf.getFormatter() instanceof javax.swing.text.NumberFormatter) {
                    javax.swing.text.NumberFormatter nf =
                            (javax.swing.text.NumberFormatter) ftf.getFormatter();
                    nf.setAllowsInvalid(false);
                    nf.setCommitsOnValidEdit(true);
                }
            }
            sl.setEnabled(true);
            btnThem.setEnabled(true);
            btnThem.setToolTipText("Thêm dòng sản phẩm trả vào danh sách");
            if (!g.getSanPham().isQuanLySerial()) {
                lblHuongDanSerial.setText(
                        "Còn được trả: " + soConLai + " / " + conDuocTraDB + " sản phẩm.");
            }
        } else {
            sl.setModel(new SpinnerNumberModel(0, 0, 0, 1));
            sl.setEnabled(false);
            btnThem.setEnabled(false);
            btnThem.setToolTipText("Sản phẩm này đã được chọn đủ số lượng còn lại (0 khả dụng).");
            lblHuongDanSerial.setText("Đã chọn đủ số lượng tối đa của sản phẩm này.");
        }
    }

    private int demSoSerialDangTick() {
        int dem = 0;
        for (int i = 0; i < dsCheckSerial.size(); i++) {
            if (dsCheckSerial.get(i).isSelected()) {
                dem++;
            }
        }
        return dem;
    }

    private List<String> layDanhSachSerialDangTick() {
        List<String> chon = new ArrayList<>();
        for (int i = 0; i < dsCheckSerial.size(); i++) {
            JCheckBox chk = dsCheckSerial.get(i);
            if (chk.isSelected()) {
                chon.add(chk.getText());
            }
        }
        return chon;
    }

    private void capNhatNhanDemSerial(int tongKhaDung) {
        int daTick = demSoSerialDangTick();
        lblHuongDanSerial.setText(
                "Serial thuộc hóa đơn gốc còn trả được: "
                        + tongKhaDung
                        + " · Đã chọn: "
                        + daTick
                        + " mã");
    }

    private void xuLyQuetSerialTra() {
        String nhap = GiaoDien.chuanHoaMaQuet(txtQuetSerialTra.getText());
        if (nhap.isEmpty()) return;
        for (int i = 0; i < dsCheckSerial.size(); i++) {
            JCheckBox chk = dsCheckSerial.get(i);
            if (chk.getText().equalsIgnoreCase(nhap)) {
                chk.setSelected(true);
                sl.setValue(Integer.valueOf(demSoSerialDangTick()));
                capNhatNhanDemSerial(dsCheckSerial.size());
                txtQuetSerialTra.setText("");
                txtQuetSerialTra.requestFocusInWindow();
                return;
            }
        }
        JOptionPane.showMessageDialog(
                this,
                "Mã Serial '"
                        + nhap
                        + "' không thuộc dòng hóa đơn gốc đang chọn hoặc đã được đổi trả!",
                "Serial không hợp lệ",
                JOptionPane.WARNING_MESSAGE);
        txtQuetSerialTra.selectAll();
        txtQuetSerialTra.requestFocusInWindow();
    }

    private void chonDuSerialTheoSoLuong() {
        int canChon = ((Number) sl.getValue()).intValue();
        if (canChon > dsCheckSerial.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ còn "
                            + dsCheckSerial.size()
                            + " mã Serial khả dụng trên dòng hóa đơn gốc.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            canChon = dsCheckSerial.size();
            if (canChon > 0) {
                sl.setValue(Integer.valueOf(canChon));
            }
        }
        for (int i = 0; i < dsCheckSerial.size(); i++) {
            dsCheckSerial.get(i).setSelected(i < canChon);
        }
        capNhatNhanDemSerial(dsCheckSerial.size());
    }

    private void themDongThuHoiQuaTangNhanh() throws Exception {
        for (int i = 0; i < dongGoc.getItemCount(); i++) {
            ChiTietHoaDon g = dongGoc.getItemAt(i);
            if (g.isLaQuaTang()) {
                dongGoc.setSelectedIndex(i);
                int conTra =
                        new PhieuDoiTra_BUS()
                                .soConTra(
                                        g.getHoaDon().getMaHoaDon(),
                                        g.getSanPham().getMaSanPham(),
                                        true,
                                        ma);
                int daCoTrongBang = tinhTongSoLuongTrongBangTam(g.getSanPham().getMaSanPham(), true);
                int canTra = conTra - daCoTrongBang;
                if (canTra <= 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Sản phẩm quà tặng đã được thêm vào danh sách thu hồi.",
                            "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                sl.setValue(Integer.valueOf(canTra));
                loaiTinhTrang.setSelectedItem("Nguyên vẹn");
                if (g.getSanPham().isQuanLySerial()) {
                    chonDuSerialTheoSoLuong();
                }
                themDongVaoBangTam();
                return;
            }
        }
        JOptionPane.showMessageDialog(
                this,
                "Hóa đơn này không có dòng quà tặng khuyến mãi.",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private int tinhTongSoLuongTrongBangTam(String maSP, boolean laQuaTang) {
        int tong = 0;
        for (int i = 0; i < dong.size(); i++) {
            ChiTietDoiTra d = dong.get(i);
            if (maSP.equalsIgnoreCase(d.getChiTietHoaDon().getSanPham().getMaSanPham())
                    && laQuaTang == d.isLaQuaTang()) {
                tong += d.getSoLuongTra();
            }
        }
        return tong;
    }

    private void themDongVaoBangTam() throws SQLException {
        PhieuDoiTra_BUS bus = new PhieuDoiTra_BUS();
        ChiTietHoaDon g = (ChiTietHoaDon) dongGoc.getSelectedItem();
        if (g == null) throw new IllegalArgumentException("Lấy sản phẩm từ hóa đơn gốc trước.");
        String maHD = hd.getText().trim();
        if (!maHD.equals(g.getHoaDon().getMaHoaDon())) {
            throw new IllegalArgumentException("Mã hóa đơn đã đổi, vui lòng bấm Lấy sản phẩm lại.");
        }
        String loaiChon = String.valueOf(loaiTinhTrang.getSelectedItem());
        boolean nguyenVenMoi = "Nguyên vẹn".equals(loaiChon);
        String maSP = g.getSanPham().getMaSanPham();
        boolean quaTang = g.isLaQuaTang();
        if (quaTang && !nguyenVenMoi) {
            int luaChon =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Bạn đang thu hồi quà tặng khuyến mãi ở trạng thái LỖI.\n"
                                    + "Hàng lỗi sẽ KHÔNG cộng lại tồn bán và Serial (nếu có) sẽ chuyển sang 'Lỗi đổi trả'.\n"
                                    + "Xác nhận tiếp tục thêm dòng quà tặng lỗi?",
                            "Cảnh báo thu hồi quà tặng lỗi",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
            if (luaChon != JOptionPane.YES_OPTION) {
                return;
            }
        }

        int n = ((Number) sl.getValue()).intValue();
        if (n <= 0) {
            throw new IllegalArgumentException("Số lượng trả phải lớn hơn 0.");
        }
        int conDuocTra = bus.soConTra(maHD, maSP, quaTang, ma);
        int daCoCungNhom = tinhTongSoLuongTrongBangTam(maSP, quaTang);
        if (daCoCungNhom + n > conDuocTra) {
            throw new IllegalArgumentException(
                    "Số lượng trả vượt số còn được trả ("
                            + (conDuocTra - daCoCungNhom)
                            + " sản phẩm khả dụng).");
        }

        String chuoiSerial = null;
        List<String> dsSrMoi = new ArrayList<>();
        if (g.getSanPham().isQuanLySerial()) {
            dsSrMoi = layDanhSachSerialDangTick();
            if (dsSrMoi.size() != n) {
                throw new IllegalArgumentException(
                        "Sản phẩm '"
                                + g.getSanPham().getTenSanPham()
                                + "' quản lý theo Serial: vui lòng tick chọn đúng "
                                + n
                                + " mã Serial khách mang trả (đang chọn "
                                + dsSrMoi.size()
                                + ").");
            }
            chuoiSerial = SanPhamSerial_BUS.gopChuoiSerial(dsSrMoi);
        }

        String ghiChu = txtGhiChuTinhTrang.getText().trim();
        if (ghiChu.isEmpty()) {
            ghiChu = loaiChon;
        }

        // Chặn trùng dòng cùng sản phẩm + cùng tình trạng; khác tình trạng được tách dòng riêng
        ChiTietDoiTra dongCungTinhTrang = null;
        for (int i = 0; i < dong.size(); i++) {
            ChiTietDoiTra a = dong.get(i);
            if (a.getChiTietHoaDon().getSanPham().getMaSanPham().equalsIgnoreCase(maSP)
                    && a.isLaQuaTang() == quaTang
                    && a.isNguyenVen() == nguyenVenMoi) {
                dongCungTinhTrang = a;
                break;
            }
        }
        if (dongCungTinhTrang != null) {
            throw new IllegalArgumentException(
                    "Sản phẩm '"
                            + g.getSanPham().getTenSanPham()
                            + "' với tình trạng '"
                            + loaiChon
                            + "' đã có trong danh sách trả. Hãy bỏ dòng cũ để thêm lại hoặc chọn tình trạng khác.");
        }
        ChiTietDoiTra d = new ChiTietDoiTra();
        d.setChiTietHoaDon(g);
        d.setLaQuaTang(quaTang);
        d.setSoLuongTra(n);
        d.setLoaiTinhTrang(loaiChon);
        d.setTinhTrangHang(ghiChu);
        d.setDanhSachSerialTra(chuoiSerial);
        dong.add(d);

        txtGhiChuTinhTrang.setText("");
        txtQuetSerialTra.setText("");
        hd.setEditable(false);
        hienDong();
    }

    private void xemSerialDongChon() {
        int r = tableCT.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chọn 1 dòng sản phẩm trong bảng chi tiết để xem danh sách Serial trả.",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelIdx = tableCT.convertRowIndexToModel(r);
        if (modelIdx < 0 || modelIdx >= dong.size()) return;
        ChiTietDoiTra d = dong.get(modelIdx);
        List<String> sr = d.tachDanhSachSerialTra();
        String noiDung =
                sr.isEmpty()
                        ? "Dòng sản phẩm này không quản lý theo Serial từng máy."
                        : "Sản phẩm: "
                                + d.getChiTietHoaDon().getSanPham().getMaSanPham()
                                + " · Tình trạng: "
                                + d.getLoaiTinhTrang()
                                + " ("
                                + d.getTinhTrangHang()
                                + ")\nDanh sách "
                                + sr.size()
                                + " mã Serial khách trả:\n• "
                                + String.join("\n• ", sr);
        JOptionPane.showMessageDialog(
                this, noiDung, "Chi tiết Serial đổi trả", JOptionPane.INFORMATION_MESSAGE);
    }

    private void datLaiTabChiTiet() throws SQLException {
        ma = null;
        phieuDangMo = null;
        table.clearSelection();
        hd.setEditable(true);
        hd.setText("");
        lyDo.setText("");
        txtGhiChuTinhTrang.setText("");
        txtQuetSerialTra.setText("");
        dong.clear();
        dongGoc.removeAllItems();
        btnThemQuaTang.setVisible(false);
        lblMa.setText("Phiếu mới");
        lblThongTinHD.setForeground(MUTED);
        lblThongTinHD.setText("Nhập mã hóa đơn đã thanh toán rồi bấm Lấy sản phẩm.");
        hienDong();
        capNhatNutPhieu();
        GiaoDien.chinhCot(table);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            PhieuDoiTra_BUS bus = new PhieuDoiTra_BUS();
            if (o.equals(btnTai) || o.equals(txtTim) || o.equals(tu) || o.equals(den)) {
                loadDataToTable();
                return;
            }
            if (o.equals(btnMoi)) {
                datLaiTabChiTiet();
                tabs.setSelectedIndex(1);
                focusOQuet();
                return;
            }
            if (o.equals(btnTaiHD)) {
                taiDongHD();
                focusOQuet();
                return;
            }
            if (o.equals(btnChonDuSerial)) {
                chonDuSerialTheoSoLuong();
                return;
            }
            if (o.equals(btnBoChonSerial)) {
                for (int i = 0; i < dsCheckSerial.size(); i++) {
                    dsCheckSerial.get(i).setSelected(false);
                }
                capNhatNhanDemSerial(dsCheckSerial.size());
                return;
            }
            if (o.equals(btnThem)) {
                themDongVaoBangTam();
                return;
            }
            if (o.equals(btnThemQuaTang)) {
                themDongThuHoiQuaTangNhanh();
                return;
            }
            if (o.equals(btnBo)) {
                int i = tableCT.getSelectedRow();
                if (i >= 0) {
                    int modelIdx = tableCT.convertRowIndexToModel(i);
                    if (modelIdx >= 0 && modelIdx < dong.size()) {
                        dong.remove(modelIdx);
                    }
                }
                hienDong();
                return;
            }
            if (o.equals(btnXemSerialDong)) {
                xemSerialDongChon();
                return;
            }
            if (o.equals(btnLuu)) {
                ma = bus.luu(ma, hd.getText().trim(), lyDo.getText(), dong, tk);
                dong.clear();
                dong.addAll(new ChiTietDoiTra_BUS().getTheoPhieu(ma));
                lblMa.setText(ma + " — Chờ duyệt");
                loadDataToTable();
                hienDong();
                JOptionPane.showMessageDialog(
                        this,
                        "Đã lưu phiếu đổi trả chờ quản lý duyệt: " + ma,
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            boolean laThaoTacTabChiTiet =
                    o.equals(btnDuyetCT) || o.equals(btnTuChoiCT) || o.equals(btnHoanCT);
            PhieuDoiTra p = laThaoTacTabChiTiet ? phieuDangMo : phieuDangChon();
            if (p == null) {
                throw new IllegalArgumentException(
                        laThaoTacTabChiTiet
                                ? "Vui lòng mở chi tiết một phiếu đổi trả từ Tab Danh sách trước."
                                : "Chọn phiếu đổi trả trong bảng.");
            }

            if (o.equals(btnSua)) {
                phieuDangMo = p;
                ma = p.getMaPhieuDoiTra();
                hd.setText(p.getHoaDonGoc().getMaHoaDon());
                hd.setEditable(false);
                lyDo.setText(p.getLyDo());
                dong.clear();
                dong.addAll(new ChiTietDoiTra_BUS().getTheoPhieu(ma));
                lblMa.setText(
                        ma
                                + " — "
                                + (p.isChoDoiSoatChi()
                                        ? "Hoàn tất · Chờ đối soát chi"
                                        : p.getTrangThai()));
                taiDongHD();
                hienDong();
                capNhatNutPhieu();
                tabs.setSelectedIndex(1);
                return;
            } else if (o.equals(btnXoa)) {
                if (xacNhan(this, "Xóa phiếu chờ của mình (" + p.getMaPhieuDoiTra() + ")?")) {
                    bus.xoa(p.getMaPhieuDoiTra(), tk);
                    if (p.getMaPhieuDoiTra().equals(ma)) {
                        datLaiTabChiTiet();
                    }
                }
            } else if (o.equals(btnDuyet) || o.equals(btnDuyetCT)) {
                if (xacNhan(
                        this,
                        "Duyệt phiếu "
                                + p.getMaPhieuDoiTra()
                                + "? Bước này chưa hoàn tiền, tồn hoặc điểm.")) {
                    bus.duyet(p.getMaPhieuDoiTra(), true, null, tk);
                }
            } else if (o.equals(btnTuChoi) || o.equals(btnTuChoiCT)) {
                String reason = JOptionPane.showInputDialog(this, "Lý do từ chối:");
                if (reason != null) {
                    bus.duyet(p.getMaPhieuDoiTra(), false, reason, tk);
                }
            } else if (o.equals(btnHoan) || o.equals(btnHoanCT)) {
                if (p.isChoDoiSoatChi()) {
                    if (xacNhan(
                            this,
                            "Đối chiếu tiền mặt hoặc giao dịch chuyển khoản. Khách đã nhận tiền hoàn của phiếu "
                                    + p.getMaPhieuDoiTra()
                                    + "?")) {
                        bus.xacNhanDaChi(p.getMaPhieuDoiTra(), tk);
                        loadDataToTable();
                    }
                    return;
                }
                double tien = bus.duTinh(p.getMaPhieuDoiTra(), tk);
                HoaDon h = new HoaDon_BUS().tim(p.getHoaDonGoc().getMaHoaDon());
                String hinhThuc =
                        (h == null || h.getHinhThucThanhToan() == null)
                                ? "hình thức thanh toán gốc"
                                : h.getHinhThucThanhToan();
                if (xacNhan(
                        this,
                        "Hoàn "
                                + formatGia(tien)
                                + " đ theo "
                                + hinhThuc
                                + "? Ghi nhận phiếu trước khi giao tiền cho khách.")) {
                    bus.hoanTat(p.getMaPhieuDoiTra(), tien, tk);
                    if (xacNhan(
                            this,
                            "Giao "
                                    + formatGia(tien)
                                    + " đ qua "
                                    + hinhThuc
                                    + ". Xác nhận khi khách đã nhận tiền. Đóng hộp thoại để đối soát sau.")) {
                        bus.xacNhanDaChi(p.getMaPhieuDoiTra(), tk);
                    }
                }
            }
            loadDataToTable();
            if (ma != null) {
                dong.clear();
                dong.addAll(new ChiTietDoiTra_BUS().getTheoPhieu(ma));
                hienDong();
            }
        } catch (SQLException ex) {
            hienLoiSQL(ex);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    private void hienLoiSQL(SQLException ex) {
        if (ex.getSQLState() != null) {
            ex.printStackTrace();
        }
        String thongDiep = ex.getMessage();
        if (thongDiep == null || thongDiep.trim().isEmpty()) {
            thongDiep = "Không thể kết nối cơ sở dữ liệu SQL Server.";
        }
        JOptionPane.showMessageDialog(
                this, thongDiep, "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private PhieuDoiTra phieuDangChon() {
        int i = table.getSelectedRow();
        if (i < 0) return null;
        i = table.convertRowIndexToModel(i);
        return (i >= 0 && i < hienThi.size()) ? hienThi.get(i) : null;
    }

    private boolean cuaMinh(PhieuDoiTra p) {
        return p != null
                && p.getNhanVienLap() != null
                && tk != null
                && tk.getNhanVien() != null
                && tk.getNhanVien().getMaNhanVien().equals(p.getNhanVienLap().getMaNhanVien());
    }

    private void capNhatNutPhieu() {
        PhieuDoiTra p = phieuDangChon();
        boolean choDuyet = p != null && "Chờ duyệt".equals(p.getTrangThai());
        btnSua.setEnabled(p != null);
        btnXoa.setEnabled(!laAdmin && choDuyet && cuaMinh(p));
        btnDuyet.setEnabled(laAdmin && choDuyet);
        btnTuChoi.setEnabled(laAdmin && choDuyet);
        if (laAdmin) {
            boolean choDoiSoat = p != null && p.isChoDoiSoatChi();
            btnHoan.setText("Đối soát khoản chi");
            btnHoan.setVisible(choDoiSoat);
            btnHoan.setEnabled(choDoiSoat);
        } else {
            btnHoan.setText(
                    p != null && p.isChoDoiSoatChi() ? "Đối soát khoản chi" : "Hoàn tất trả hàng");
            btnHoan.setEnabled(
                    p != null && (p.isChoDoiSoatChi() || "Đã duyệt".equals(p.getTrangThai())));
        }

        boolean choDuyetCT = phieuDangMo != null && "Chờ duyệt".equals(phieuDangMo.getTrangThai());
        btnDuyetCT.setEnabled(laAdmin && choDuyetCT);
        btnTuChoiCT.setEnabled(laAdmin && choDuyetCT);
        if (laAdmin) {
            boolean choDoiSoatCT = phieuDangMo != null && phieuDangMo.isChoDoiSoatChi();
            btnHoanCT.setText("Đối soát khoản chi");
            btnHoanCT.setVisible(choDoiSoatCT);
            btnHoanCT.setEnabled(choDoiSoatCT);
        } else {
            btnHoanCT.setText(
                    phieuDangMo != null && phieuDangMo.isChoDoiSoatChi()
                            ? "Đối soát khoản chi"
                            : "Hoàn tất trả hàng");
            btnHoanCT.setEnabled(
                    phieuDangMo != null
                            && (phieuDangMo.isChoDoiSoatChi()
                                    || "Đã duyệt".equals(phieuDangMo.getTrangThai())));
        }
    }

    /** Chỉ nhân viên lập mới sửa phiếu chờ duyệt của mình; Quản lý chỉ kiểm tra & duyệt. */
    private void capNhatForm() {
        boolean sua =
                !laAdmin
                        && (ma == null
                                || (phieuDangMo != null
                                        && "Chờ duyệt".equals(phieuDangMo.getTrangThai())
                                        && cuaMinh(phieuDangMo)));
        hd.setEditable(sua && ma == null && dong.isEmpty());
        lyDo.setEditable(sua);
        dongGoc.setEnabled(sua);
        sl.setEnabled(sua);
        loaiTinhTrang.setEnabled(sua);
        txtGhiChuTinhTrang.setEditable(sua);
        txtQuetSerialTra.setEditable(sua);
        btnTaiHD.setEnabled(sua && ma == null && dong.isEmpty());
        btnChonDuSerial.setEnabled(sua);
        btnBoChonSerial.setEnabled(sua);
        btnThem.setEnabled(sua);
        btnThemQuaTang.setEnabled(sua);
        btnBo.setEnabled(sua);
        btnLuu.setEnabled(sua);
        for (int i = 0; i < dsCheckSerial.size(); i++) {
            dsCheckSerial.get(i).setEnabled(sua);
        }
    }

    public void chonPhieu(String maCanXem) throws SQLException {
        if (maCanXem == null || maCanXem.trim().isEmpty()) {
            return;
        }
        String maChuan = maCanXem.trim();
        dangCapNhatBoLoc = true;
        try {
            txtTim.setText(maChuan);
            loc.setSelectedIndex(0);
            List<PhieuDoiTra> tatCa = new PhieuDoiTra_BUS().getAllPhieuDoiTra();
            for (int i = 0; i < tatCa.size(); i++) {
                PhieuDoiTra p = tatCa.get(i);
                if (maChuan.equals(p.getMaPhieuDoiTra()) && p.getNgayLap() != null) {
                    String ngayVN = GiaoDien.ngayVN(p.getNgayLap());
                    tu.setText(ngayVN);
                    den.setText(ngayVN);
                    break;
                }
            }
        } finally {
            dangCapNhatBoLoc = false;
        }
        loadDataToTable();
        tabs.setSelectedIndex(0);
        for (int i = 0; i < model.getRowCount(); i++) {
            if (maChuan.equals(model.getValueAt(i, 0))) {
                int viewRow = table.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                }
                return;
            }
        }
    }

    private String formatGia(double gia) {
        return InHoaDon.tien(gia);
    }

    private JTable taoBang(DefaultTableModel m) {
        return GiaoDien.bang(m);
    }

    private void hienThiLuaChon(JComboBox<?> c, String khiRong, int width) {
        c.setPreferredSize(new Dimension(width, 36));
        c.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> l, Object v, int i, boolean selected, boolean focus) {
                        return super.getListCellRendererComponent(
                                l, v == null ? khiRong : v, i, selected, focus);
                    }
                });
    }

    private JPanel taoDong(Component... cs) {
        return GiaoDien.dong(cs);
    }

    private void thongBaoLoi(Component c, Exception e) {
        JOptionPane.showMessageDialog(
                c, e.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
    }

    private DefaultTableModel taoModel(String... cot) {
        return GiaoDien.model(cot);
    }

    private JButton taoNut(String t) {
        return GiaoDien.nut(t);
    }

    private boolean xacNhan(Component c, String s) {
        return JOptionPane.showConfirmDialog(c, s, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void ganPhimTat() {
        GiaoDien.phimTatChuan(
                this,
                laAdmin ? null : btnMoi,
                laAdmin ? null : btnLuu,
                laAdmin ? null : btnXoa,
                btnTai,
                txtTim);
        if (!laAdmin) {
            GiaoDien.phimTat(this, "F4", btnThem);
        }
    }
}
