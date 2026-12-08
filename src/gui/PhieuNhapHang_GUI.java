package gui;

import connectDB.ConnectDB;

import bus.ChiTietPhieuNhapHang_BUS;
import bus.PhieuNhapHang_BUS;
import bus.SanPhamSerial_BUS;
import bus.SanPham_BUS;

import entity.ChiTietPhieuNhapHang;
import entity.PhieuNhapHang;
import entity.SanPham;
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
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class PhieuNhapHang_GUI extends JPanel implements ActionListener {
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            SURFACE = GiaoDien.SURFACE,
            BORDER = GiaoDien.BORDER;

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private List<PhieuNhapHang> ds = new ArrayList<>();
    private final List<PhieuNhapHang> hienThi = new ArrayList<>();
    private final List<ChiTietPhieuNhapHang> dong = new ArrayList<>();
    private String ma;
    private PhieuNhapHang phieuDangMo;
    private int boDemSinhNhanh = 1;

    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextField nhaCC = new JTextField(18),
            chungTu = new JTextField(12),
            nguoiGiao = new JTextField(16),
            gia = new JTextField(12),
            txtTim = new JTextField(18);
    private final JSpinner sl = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JComboBox<SanPham> sp = new JComboBox<>();
    private final JComboBox<String> loc =
            new JComboBox<>(new String[] {"Tất cả", "Chờ duyệt", "Đã nhập", "Từ chối"});

    private final JTextArea txtSerialTam = new JTextArea(3, 40);
    private final JLabel lblDemSerial = new JLabel();
    private final JPanel panelSerialNhap = new JPanel(new BorderLayout(8, 6));
    private final JPanel nhapDong = new JPanel(new BorderLayout(8, 0));

    private final JButton btnTai = taoNut("Tải lại / lọc"),
            btnMoi = GiaoDien.nutChinh("Phiếu mới"),
            btnSua,
            btnXoa = taoNut("Xóa phiếu"),
            btnDuyet = GiaoDien.nutChinh("Duyệt hàng thực nhận"),
            btnTuChoi = taoNut("Từ chối"),
            btnDuyetCT = GiaoDien.nutChinh("Duyệt hàng thực nhận"),
            btnTuChoiCT = taoNut("Từ chối"),
            btnThem = GiaoDien.nutChinh("Thêm dòng"),
            btnBo = taoNut("Bỏ dòng"),
            btnSinhSerial = taoNut("Sinh nhanh Serial mẫu"),
            btnTaiMauCSV = taoNut("Tải mẫu CSV"),
            btnNhapCSV = GiaoDien.nutChinh("Nhập từ file CSV"),
            btnXemSerialDong = taoNut("Xem Serial dòng chọn"),
            btnLuu = GiaoDien.nutChinh("Lưu chờ duyệt");

    private final JLabel lblMa = new JLabel("Phiếu mới"), lblTong = new JLabel();
    private final DefaultTableModel
            model =
                    taoModel(
                            "Mã phiếu",
                            "Ngày lập",
                            "Nhà cung cấp",
                            "Số chứng từ",
                            "Người lập",
                            "Trạng thái",
                            "Người duyệt",
                            "Lý do từ chối"),
            modelCT =
                    taoModel(
                            "Mã SP",
                            "Tên sản phẩm",
                            "Mã vạch",
                            "Chế độ",
                            "Số lượng",
                            "Giá nhập",
                            "Thành tiền",
                            "Danh sách Serial tạm");
    private final JTable table = taoBang(model), tableCT = taoBang(modelCT);

    public PhieuNhapHang_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());
        this.btnSua =
                taoNut(laAdmin ? "Kiểm tra chi tiết phiếu" : "Mở sửa / chi tiết");

        hienThiLuaChon(sp, "Chọn sản phẩm", 260);
        GiaoDien.boCuc(this);

        // ===== Tab 1: Danh sách phiếu nhập =====
        JPanel danhSach = new JPanel(new BorderLayout(0, 8));
        danhSach.setOpaque(false);
        danhSach.add(taoDong(new JLabel("Tìm phiếu:"), txtTim, loc, btnTai), BorderLayout.NORTH);
        danhSach.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        JPanel thanhNutDanhSach;
        if (laAdmin) {
            btnMoi.setVisible(false);
            btnMoi.setEnabled(false);
            btnXoa.setVisible(false);
            btnXoa.setEnabled(false);
            thanhNutDanhSach = taoDong(btnSua, btnDuyet, btnTuChoi);
        } else {
            btnDuyet.setVisible(false);
            btnDuyet.setEnabled(false);
            btnTuChoi.setVisible(false);
            btnTuChoi.setEnabled(false);
            btnDuyetCT.setVisible(false);
            btnDuyetCT.setEnabled(false);
            btnTuChoiCT.setVisible(false);
            btnTuChoiCT.setEnabled(false);
            thanhNutDanhSach = taoDong(btnMoi, btnSua, btnXoa, btnTaiMauCSV, btnNhapCSV);
        }
        JPanel tren = GiaoDien.the(null, danhSach, thanhNutDanhSach);

        // ===== Tab 2: Chi tiết phiếu nhập =====
        JPanel thongTin =
                GiaoDien.form(
                        3, "Nhà cung cấp", nhaCC, "Số chứng từ", chungTu, "Người giao", nguoiGiao);

        nhapDong.setOpaque(false);
        nhapDong.add(sp, BorderLayout.CENTER);
        nhapDong.add(
                taoDong(new JLabel("SL:"), sl, new JLabel("Giá nhập:"), gia, btnThem, btnBo),
                BorderLayout.EAST);

        txtSerialTam.setLineWrap(true);
        txtSerialTam.setWrapStyleWord(false);
        txtSerialTam.setFont(GiaoDien.phong(Font.PLAIN, 13));
        txtSerialTam.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane cuonSerial = GiaoDien.cuon(txtSerialTam);
        cuonSerial.setPreferredSize(new Dimension(400, 72));

        lblDemSerial.setFont(GiaoDien.phong(Font.BOLD, 13));
        lblDemSerial.setForeground(PRIMARY);
        JPanel dauSerial = new JPanel(new BorderLayout(8, 0));
        dauSerial.setOpaque(false);
        dauSerial.add(lblDemSerial, BorderLayout.CENTER);
        dauSerial.add(btnSinhSerial, BorderLayout.EAST);

        panelSerialNhap.setBackground(GiaoDien.FORM_BACKGROUND);
        panelSerialNhap.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(8, 10, 8, 10)));
        panelSerialNhap.add(dauSerial, BorderLayout.NORTH);
        panelSerialNhap.add(cuonSerial, BorderLayout.CENTER);

        lblMa.setForeground(PRIMARY);
        lblMa.setFont(GiaoDien.phong(Font.BOLD, 15));

        JPanel dauChiTiet;
        if (laAdmin) {
            nhapDong.setVisible(false);
            panelSerialNhap.setVisible(false);
            btnTaiMauCSV.setVisible(false);
            btnTaiMauCSV.setEnabled(false);
            btnNhapCSV.setVisible(false);
            btnNhapCSV.setEnabled(false);
            btnLuu.setVisible(false);
            btnLuu.setEnabled(false);
            dauChiTiet = GiaoDien.doc(lblMa, thongTin);
        } else {
            JPanel thanhCSV =
                    taoDong(
                            btnTaiMauCSV,
                            btnNhapCSV,
                            GiaoDien.nhan(
                                    "Mẫu CSV: MaSanPham,MaVach,SoLuong,DonGiaNhap,DanhSachSerial (ngăn"
                                            + " cách Serial bằng dấu ;)",
                                    12,
                                    false,
                                    GiaoDien.MUTED));
            dauChiTiet = GiaoDien.doc(lblMa, thongTin, thanhCSV, nhapDong, panelSerialNhap);
        }

        JPanel noiDung = new JPanel(new BorderLayout(0, 8));
        noiDung.setOpaque(false);
        noiDung.add(dauChiTiet, BorderLayout.NORTH);
        noiDung.add(GiaoDien.cuon(tableCT), BorderLayout.CENTER);

        lblTong.setForeground(PRIMARY);
        lblTong.setFont(GiaoDien.phong(Font.BOLD, 16));

        JPanel thanhDuoiChiTiet =
                laAdmin
                        ? taoDong(btnXemSerialDong, btnDuyetCT, btnTuChoiCT, lblTong)
                        : taoDong(btnLuu, btnXemSerialDong, lblTong);
        JPanel duoi = GiaoDien.the("Chi tiết hàng nhập & Serial tạm", noiDung, thanhDuoiChiTiet);

        tabs.addTab("Danh sách phiếu", tren);
        tabs.addTab("Chi tiết phiếu", duoi);
        add(tabs, BorderLayout.CENTER);

        GiaoDien.trangTri(this);

        for (JButton b :
                new JButton[] {
                    btnTai,
                    btnMoi,
                    btnSua,
                    btnXoa,
                    btnDuyet,
                    btnTuChoi,
                    btnDuyetCT,
                    btnTuChoiCT,
                    btnThem,
                    btnBo,
                    btnSinhSerial,
                    btnTaiMauCSV,
                    btnNhapCSV,
                    btnXemSerialDong,
                    btnLuu
                }) {
            b.addActionListener(this);
        }
        txtTim.addActionListener(this);
        loc.addActionListener(this);

        sp.addActionListener(
                ev -> {
                    SanPham chon = (SanPham) sp.getSelectedItem();
                    if (chon != null && gia.isEditable()) {
                        gia.setText(formatGia(chon.getGiaNhap()));
                    }
                    capNhatKhungSerial();
                });
        sl.addChangeListener(ev -> capNhatNhanDemSerial());
        txtSerialTam
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            @Override
                            public void insertUpdate(DocumentEvent e) {
                                capNhatNhanDemSerial();
                            }

                            @Override
                            public void removeUpdate(DocumentEvent e) {
                                capNhatNhanDemSerial();
                            }

                            @Override
                            public void changedUpdate(DocumentEvent e) {
                                capNhatNhanDemSerial();
                            }
                        });

        table.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) capNhatNutPhieu();
                        });
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                            moChiTietPhieuDangChon();
                        }
                    }
                });
        tableCT.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && tableCT.getSelectedRow() >= 0) {
                            xemSerialDongDangChon();
                        }
                    }
                });

        napDanhMucSanPham();
        ganPhimTat();
        loadDataToTable();
        capNhatForm();
    }

    private void napDanhMucSanPham() {
        sp.removeAllItems();
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }
            for (SanPham x : new SanPham_BUS().getAllSanPham()) {
                sp.addItem(x);
            }
        } catch (Exception e) {
            // Chưa có kết nối SQL lúc khởi tạo vẫn không chặn mở màn hình
        }
        capNhatKhungSerial();
    }

    private void capNhatKhungSerial() {
        SanPham chon = (SanPham) sp.getSelectedItem();
        boolean canHien =
                !laAdmin && sp.isEnabled() && chon != null && chon.isQuanLySerial();
        panelSerialNhap.setVisible(canHien);
        capNhatNhanDemSerial();
        revalidate();
        repaint();
    }

    private void capNhatNhanDemSerial() {
        int canNhap = ((Number) sl.getValue()).intValue();
        int daNhap = SanPhamSerial_BUS.tachChuoiSerial(txtSerialTam.getText()).size();
        lblDemSerial.setText(
                "Danh sách Serial từng máy (ngăn cách bằng dấu ; hoặc xuống dòng — Đã nhập: "
                        + daNhap
                        + "/"
                        + canNhap
                        + " máy):");
        lblDemSerial.setForeground(daNhap == canNhap ? PRIMARY : GiaoDien.ERROR);
    }

    private void sinhNhanhSerialMau() {
        SanPham chon = (SanPham) sp.getSelectedItem();
        if (chon == null || !chon.isQuanLySerial()) {
            return;
        }
        int soLuong = ((Number) sl.getValue()).intValue();
        List<String> daCoTrongPhieu = gomTatCaSerialTrongBangTam();
        SanPhamSerial_BUS serialBUS = new SanPhamSerial_BUS();
        String dauThoiGian =
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));

        List<String> dsSinh = new ArrayList<>();
        int stt = 1;
        while (dsSinh.size() < soLuong) {
            String ungVien =
                    String.format(
                            Locale.ROOT,
                            "SN-%s-%s-%02d",
                            chon.getMaSanPham().trim(),
                            dauThoiGian,
                            stt);
            if (ungVien.length() > 40) {
                ungVien =
                        "SN-"
                                + chon.getMaSanPham().trim()
                                + "-"
                                + (System.currentTimeMillis() % 100000000L)
                                + "-"
                                + (boDemSinhNhanh++);
            }
            boolean trung = false;
            for (String s : daCoTrongPhieu) {
                if (s.equalsIgnoreCase(ungVien)) {
                    trung = true;
                    break;
                }
            }
            for (String s : dsSinh) {
                if (s.equalsIgnoreCase(ungVien)) {
                    trung = true;
                    break;
                }
            }
            if (!trung) {
                try {
                    if (ConnectDB.con != null
                            && !ConnectDB.con.isClosed()
                            && serialBUS.tonTaiSerial(ungVien)) {
                        trung = true;
                    }
                } catch (SQLException ignore) {
                }
            }
            if (!trung) {
                dsSinh.add(ungVien);
            } else {
                dauThoiGian =
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"))
                                + String.format(Locale.ROOT, "%02d", (boDemSinhNhanh++) % 100);
            }
            stt++;
        }
        txtSerialTam.setText(String.join(";", dsSinh));
    }

    private List<String> gomTatCaSerialTrongBangTam() {
        List<String> kq = new ArrayList<>();
        for (ChiTietPhieuNhapHang d : dong) {
            kq.addAll(d.tachDanhSachSerial());
        }
        return kq;
    }

    public void loadDataToTable() {
        int dongChon = table.getSelectedRow();
        String maChon =
                dongChon < 0
                        ? ma
                        : String.valueOf(
                                model.getValueAt(table.convertRowIndexToModel(dongChon), 0));
        model.setRowCount(0);
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }

            List<PhieuNhapHang> list = new PhieuNhapHang_BUS().getAllPhieuNhapHang();
            ds = list;
            hienThi.clear();
            String t = txtTim.getText().trim().toLowerCase(Locale.ROOT);
            for (PhieuNhapHang p : list) {
                String ngayLapStr = GiaoDien.ngayGioVN(p.getNgayLap());
                if (!(p.getMaPhieuNhap()
                                + " "
                                + p.getNhaCungCap()
                                + " "
                                + (p.getSoChungTu() == null ? "" : p.getSoChungTu())
                                + " "
                                + p.getNhanVienLap().getMaNhanVien()
                                + " "
                                + ngayLapStr
                                + " "
                                + p.getNgayLap())
                        .toLowerCase(Locale.ROOT)
                        .contains(t)) continue;
                if (loc.getSelectedIndex() > 0 && !p.getTrangThai().equals(loc.getSelectedItem()))
                    continue;
                hienThi.add(p);
                model.addRow(
                        new Object[] {
                            p.getMaPhieuNhap(),
                            ngayLapStr,
                            p.getNhaCungCap(),
                            p.getSoChungTu() == null ? "" : p.getSoChungTu(),
                            p.getNhanVienLap().getMaNhanVien(),
                            p.getTrangThai(),
                            p.getQuanLyDuyet() == null ? "—" : p.getQuanLyDuyet().getMaNhanVien(),
                            p.getLyDoTuChoi() == null ? "" : p.getLyDoTuChoi()
                        });
            }
            if (ma != null) {
                phieuDangMo = null;
                for (PhieuNhapHang p : ds) {
                    if (ma.equals(p.getMaPhieuNhap())) {
                        phieuDangMo = p;
                        lblMa.setText(
                                ma
                                        + " — "
                                        + p.getTrangThai()
                                        + " (Người lập: "
                                        + p.getNhanVienLap().getMaNhanVien()
                                        + ")");
                        break;
                    }
                }
            }
            if (maChon != null) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (maChon.equals(model.getValueAt(i, 0))) {
                        int vr = table.convertRowIndexToView(i);
                        if (vr >= 0) table.setRowSelectionInterval(vr, vr);
                        break;
                    }
                }
            }
            capNhatNutPhieu();
            capNhatForm();
            GiaoDien.chinhCot(table);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu SQL:\n" + e.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hienDong() {
        modelCT.setRowCount(0);
        double total = new PhieuNhapHang().getTongTienNhap(dong);
        for (ChiTietPhieuNhapHang d : dong) {
            SanPham sanPham = d.getSanPham();
            boolean qlSerial = sanPham != null && sanPham.isQuanLySerial();
            String tomTatSerial;
            if (qlSerial) {
                List<String> dsSr = d.tachDanhSachSerial();
                tomTatSerial =
                        dsSr.isEmpty()
                                ? "(Tự sinh khi duyệt dữ liệu mẫu cũ)"
                                : "(" + dsSr.size() + " mã) " + String.join("; ", dsSr);
            } else {
                tomTatSerial = "—";
            }
            modelCT.addRow(
                    new Object[] {
                        sanPham.getMaSanPham(),
                        sanPham.getTenSanPham(),
                        sanPham.getMaVach() == null ? "" : sanPham.getMaVach(),
                        qlSerial ? "Theo Serial" : "Theo SL",
                        d.getSoLuong(),
                        formatGia(d.getDonGiaNhap()),
                        formatGia(d.getThanhTien()),
                        tomTatSerial
                    });
        }
        lblTong.setText("Tổng giá trị nhập: " + formatGia(total) + " VND");
        GiaoDien.chinhCot(tableCT);
    }

    private void datVePhieuMoi() {
        ma = null;
        phieuDangMo = null;
        table.clearSelection();
        dong.clear();
        nhaCC.setText("");
        chungTu.setText("");
        nguoiGiao.setText("");
        txtSerialTam.setText("");
        lblMa.setText("Phiếu mới (Chờ lưu)");
        hienDong();
        capNhatForm();
    }

    private void moChiTietPhieuDangChon() {
        PhieuNhapHang p = layPhieuDangChonTrenBang();
        if (p == null) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn một phiếu nhập.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            phieuDangMo = p;
            ma = p.getMaPhieuNhap();
            nhaCC.setText(p.getNhaCungCap());
            chungTu.setText(p.getSoChungTu() == null ? "" : p.getSoChungTu());
            nguoiGiao.setText(p.getNguoiGiao() == null ? "" : p.getNguoiGiao());
            txtSerialTam.setText("");
            dong.clear();
            dong.addAll(new ChiTietPhieuNhapHang_BUS().getTheoPhieu(ma));
            lblMa.setText(
                    ma
                            + " — "
                            + p.getTrangThai()
                            + " (Người lập: "
                            + p.getNhanVienLap().getMaNhanVien()
                            + ")");
            hienDong();
            capNhatForm();
            capNhatNutPhieu();
            tabs.setSelectedIndex(1);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Lỗi tải chi tiết phiếu:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xemSerialDongDangChon() {
        int row = tableCT.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chọn một dòng hàng nhập trên bảng chi tiết để xem danh sách Serial tạm.",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tableCT.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= dong.size()) return;
        ChiTietPhieuNhapHang ct = dong.get(modelRow);
        SanPham sanPham = ct.getSanPham();
        if (!sanPham.isQuanLySerial()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sản phẩm "
                            + sanPham.getMaSanPham()
                            + " ("
                            + sanPham.getTenSanPham()
                            + ") quản lý theo số lượng, không có danh sách Serial từng máy.",
                    "Thông tin Serial",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<String> dsSr = ct.tachDanhSachSerial();
        StringBuilder sb = new StringBuilder();
        sb.append("Sản phẩm: ")
                .append(sanPham.getMaSanPham())
                .append(" · ")
                .append(sanPham.getTenSanPham())
                .append("\nSố lượng nhập: ")
                .append(ct.getSoLuong())
                .append(" máy\n\n");
        if (dsSr.isEmpty()) {
            sb.append("(Phiếu dữ liệu mẫu cũ chưa điền sẵn Serial tạm — khi ADMIN duyệt sẽ tự sinh chuẩn SN-")
                    .append(ma == null ? "PN" : ma)
                    .append("-")
                    .append(sanPham.getMaSanPham())
                    .append("-1..")
                    .append(ct.getSoLuong())
                    .append(")");
        } else {
            for (int i = 0; i < dsSr.size(); i++) {
                sb.append(i + 1).append(". ").append(dsSr.get(i)).append('\n');
            }
        }
        JTextArea area = new JTextArea(sb.toString(), 14, 46);
        area.setEditable(false);
        area.setFont(GiaoDien.phong(Font.PLAIN, 13));
        JOptionPane.showMessageDialog(
                this,
                GiaoDien.cuon(area),
                "Danh sách Serial tạm — " + sanPham.getMaSanPham(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void xuLyTaiMauCSV() {
        try {
            Path fileMau = new PhieuNhapHang_BUS().xuatFileMauCSV();
            JOptionPane.showMessageDialog(
                    this,
                    "Đã xuất file CSV mẫu (UTF-8 BOM) thành công!\n"
                            + "Đường dẫn: "
                            + fileMau.toAbsolutePath()
                            + "\n\nFile gồm header chuẩn và 2 dòng mẫu hợp lệ (1 mặt hàng quản lý"
                            + " Serial và 1 mặt hàng quản lý theo số lượng).",
                    "Đã tải mẫu CSV",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            thongBaoLoi(this, ex);
        }
    }

    private void xuLyNhapTuFileCSV() {
        if (laAdmin) return;
        boolean dangSuaPhieuCuHople =
                ma != null
                        && phieuDangMo != null
                        && "Chờ duyệt".equals(phieuDangMo.getTrangThai())
                        && cuaMinh(phieuDangMo);
        if (ma != null && !dangSuaPhieuCuHople) {
            datVePhieuMoi();
        }

        File thuMucGoiY = Paths.get("D:\\HoaDonGreenSmart").toFile();
        if (!thuMucGoiY.isDirectory()) {
            File duPhong = Paths.get("HoaDonGreenSmart").toFile();
            thuMucGoiY = duPhong.isDirectory() ? duPhong : new File(".");
        }
        JFileChooser fc = new JFileChooser(thuMucGoiY);
        fc.setDialogTitle("Chọn file CSV nhập hàng (UTF-8)");
        fc.setFileFilter(new FileNameExtensionFilter("Tập tin CSV (*.csv)", "csv"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fileChon = fc.getSelectedFile();
        try {
            List<ChiTietPhieuNhapHang> dsTuCSV =
                    new PhieuNhapHang_BUS().docVaKiemTraFileCSV(fileChon.toPath());
            dong.clear();
            dong.addAll(dsTuCSV);
            hienDong();
            capNhatForm();
            tabs.setSelectedIndex(1);
            JOptionPane.showMessageDialog(
                    this,
                    "Đã kiểm tra hợp lệ 100% và nạp "
                            + dsTuCSV.size()
                            + " dòng hàng nhập từ file CSV!\n"
                            + "Vui lòng kiểm tra thông tin Nhà cung cấp / Số chứng từ rồi bấm 'Lưu"
                            + " chờ duyệt'.",
                    "Nhập CSV thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JTextArea chiTietLoi = new JTextArea(ex.getMessage(), 12, 56);
            chiTietLoi.setEditable(false);
            chiTietLoi.setLineWrap(true);
            chiTietLoi.setWrapStyleWord(true);
            chiTietLoi.setFont(GiaoDien.phong(Font.PLAIN, 13));
            JOptionPane.showMessageDialog(
                    this,
                    GiaoDien.cuon(chiTietLoi),
                    "File CSV không hợp lệ — Đã từ chối nạp",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private PhieuNhapHang layPhieuMucTieuDuyet() {
        if (tabs.getSelectedIndex() == 1 && phieuDangMo != null) {
            return phieuDangMo;
        }
        PhieuNhapHang chon = layPhieuDangChonTrenBang();
        return chon != null ? chon : phieuDangMo;
    }

    private PhieuNhapHang layPhieuDangChonTrenBang() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= hienThi.size()) return null;
        return hienThi.get(modelRow);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            PhieuNhapHang_BUS bus = new PhieuNhapHang_BUS();
            if (o.equals(btnTai) || o.equals(txtTim) || o.equals(loc)) {
                loadDataToTable();
                return;
            }
            if (o.equals(btnMoi)) {
                if (laAdmin) return;
                napDanhMucSanPham();
                datVePhieuMoi();
                tabs.setSelectedIndex(1);
                return;
            }
            if (o.equals(btnSinhSerial)) {
                sinhNhanhSerialMau();
                return;
            }
            if (o.equals(btnTaiMauCSV)) {
                xuLyTaiMauCSV();
                return;
            }
            if (o.equals(btnNhapCSV)) {
                xuLyNhapTuFileCSV();
                return;
            }
            if (o.equals(btnXemSerialDong)) {
                xemSerialDongDangChon();
                return;
            }
            if (o.equals(btnThem)) {
                SanPham x = (SanPham) sp.getSelectedItem();
                if (x == null) throw new IllegalArgumentException("Chưa chọn sản phẩm.");
                for (ChiTietPhieuNhapHang d : dong) {
                    if (d.getSanPham().getMaSanPham().equals(x.getMaSanPham())) {
                        throw new IllegalArgumentException(
                                "Sản phẩm đã có trong danh sách, vui lòng bỏ dòng cũ trước khi thêm lại.");
                    }
                }
                int soLuong = ((Number) sl.getValue()).intValue();
                double donGiaNhap = InHoaDon.soTien(gia.getText());
                if (donGiaNhap <= 0) {
                    throw new IllegalArgumentException("Đơn giá nhập phải lớn hơn 0.");
                }

                String chuoiSerialTam = null;
                if (x.isQuanLySerial()) {
                    List<String> dsSr = SanPhamSerial_BUS.tachChuoiSerial(txtSerialTam.getText());
                    if (dsSr.size() != soLuong) {
                        throw new IllegalArgumentException(
                                "Sản phẩm "
                                        + x.getMaSanPham()
                                        + " quản lý theo Serial: cần nhập đủ đúng "
                                        + soLuong
                                        + " mã Serial (hiện có "
                                        + dsSr.size()
                                        + ").");
                    }
                    List<String> daCoTrongPhieu = gomTatCaSerialTrongBangTam();
                    List<String> kiemTraNoiBo = new ArrayList<>();
                    SanPhamSerial_BUS serialBUS = new SanPhamSerial_BUS();
                    for (String sr : dsSr) {
                        if (sr.length() > 40) {
                            throw new IllegalArgumentException(
                                    "Mã Serial tối đa 40 ký tự: " + sr);
                        }
                        for (String s : kiemTraNoiBo) {
                            if (s.equalsIgnoreCase(sr)) {
                                throw new IllegalArgumentException(
                                        "Trùng mã Serial ngay trong ô vừa nhập: " + sr);
                            }
                        }
                        for (String s : daCoTrongPhieu) {
                            if (s.equalsIgnoreCase(sr)) {
                                throw new IllegalArgumentException(
                                        "Mã Serial đã tồn tại ở dòng khác trong phiếu này: " + sr);
                            }
                        }
                        if (ConnectDB.con != null
                                && !ConnectDB.con.isClosed()
                                && serialBUS.tonTaiSerial(sr)) {
                            throw new IllegalArgumentException(
                                    "Mã Serial đã tồn tại trong kho/hệ thống: " + sr);
                        }
                        kiemTraNoiBo.add(sr);
                    }
                    chuoiSerialTam = SanPhamSerial_BUS.gopChuoiSerial(dsSr);
                }

                ChiTietPhieuNhapHang d =
                        new ChiTietPhieuNhapHang(null, x, soLuong, donGiaNhap, chuoiSerialTam);
                dong.add(d);
                txtSerialTam.setText("");
                hienDong();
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
            if (o.equals(btnLuu)) {
                PhieuNhapHang p = new PhieuNhapHang(ma);
                p.setNhaCungCap(nhaCC.getText());
                p.setNguoiGiao(nguoiGiao.getText());
                p.setSoChungTu(chungTu.getText());
                ma = bus.luu(p, dong, tk);
                lblMa.setText(ma + " — Chờ duyệt");
                loadDataToTable();
                JOptionPane.showMessageDialog(
                        this,
                        "Đã lưu phiếu nhập " + ma + " ở trạng thái Chờ duyệt.",
                        "Đã lưu phiếu nhập",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (o.equals(btnSua)) {
                moChiTietPhieuDangChon();
                return;
            }
            if (o.equals(btnDuyet) || o.equals(btnDuyetCT)) {
                PhieuNhapHang p = layPhieuMucTieuDuyet();
                if (p == null) throw new IllegalArgumentException("Chọn phiếu cần duyệt.");
                if (xacNhan(
                        this,
                        "Đã kiểm đếm hàng thực nhận của phiếu "
                                + p.getMaPhieuNhap()
                                + " và đồng ý cộng tồn kho + ghi nhận Serial?")) {
                    bus.duyet(p.getMaPhieuNhap(), true, null, tk);
                    loadDataToTable();
                    JOptionPane.showMessageDialog(
                            this,
                            "Đã duyệt nhập kho thành công phiếu " + p.getMaPhieuNhap() + "!",
                            "Đã duyệt phiếu nhập",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
            if (o.equals(btnTuChoi) || o.equals(btnTuChoiCT)) {
                PhieuNhapHang p = layPhieuMucTieuDuyet();
                if (p == null) throw new IllegalArgumentException("Chọn phiếu cần từ chối.");
                String lyDo =
                        JOptionPane.showInputDialog(
                                this, "Nhập lý do từ chối phiếu " + p.getMaPhieuNhap() + ":");
                if (lyDo != null) {
                    bus.duyet(p.getMaPhieuNhap(), false, lyDo, tk);
                    loadDataToTable();
                }
                return;
            }
            if (o.equals(btnXoa)) {
                PhieuNhapHang p = layPhieuDangChonTrenBang();
                if (p == null) throw new IllegalArgumentException("Chọn phiếu cần xóa.");
                if (xacNhan(this, "Xóa phiếu chờ duyệt " + p.getMaPhieuNhap() + " của mình?")) {
                    bus.xoa(p.getMaPhieuNhap(), tk);
                    if (p.getMaPhieuNhap().equals(ma)) {
                        datVePhieuMoi();
                    }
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

    private boolean cuaMinh(PhieuNhapHang p) {
        return p != null
                && p.getNhanVienLap() != null
                && tk != null
                && tk.getNhanVien() != null
                && tk.getNhanVien().getMaNhanVien().equals(p.getNhanVienLap().getMaNhanVien());
    }

    private void capNhatNutPhieu() {
        PhieuNhapHang p = layPhieuDangChonTrenBang();
        boolean cho = p != null && "Chờ duyệt".equals(p.getTrangThai());
        boolean duyetTrenDanhSach = cho && laAdmin && !cuaMinh(p);

        boolean choTrenChiTiet =
                phieuDangMo != null
                        && "Chờ duyệt".equals(phieuDangMo.getTrangThai())
                        && laAdmin
                        && !cuaMinh(phieuDangMo);

        btnSua.setEnabled(p != null);
        btnXoa.setEnabled(!laAdmin && cho && cuaMinh(p));
        btnDuyet.setEnabled(duyetTrenDanhSach);
        btnTuChoi.setEnabled(duyetTrenDanhSach);
        btnDuyetCT.setEnabled(choTrenChiTiet || duyetTrenDanhSach);
        btnTuChoiCT.setEnabled(choTrenChiTiet || duyetTrenDanhSach);
    }

    private void capNhatForm() {
        boolean sua =
                !laAdmin
                        && (ma == null
                                || (phieuDangMo != null
                                        && "Chờ duyệt".equals(phieuDangMo.getTrangThai())
                                        && cuaMinh(phieuDangMo)));
        nhaCC.setEditable(sua);
        chungTu.setEditable(sua);
        nguoiGiao.setEditable(sua);
        gia.setEditable(sua);
        sp.setEnabled(sua);
        sl.setEnabled(sua);
        txtSerialTam.setEditable(sua);
        btnSinhSerial.setEnabled(sua);
        btnThem.setEnabled(sua);
        btnBo.setEnabled(sua);
        btnLuu.setEnabled(sua);
        capNhatKhungSerial();
    }

    public void chonPhieu(String maCanXem) throws SQLException {
        txtTim.setText(maCanXem == null ? "" : maCanXem);
        loc.setSelectedIndex(0);
        loadDataToTable();
        tabs.setSelectedIndex(0);
        for (int i = 0; i < model.getRowCount(); i++) {
            if (maCanXem != null && maCanXem.equals(model.getValueAt(i, 0))) {
                int vr = table.convertRowIndexToView(i);
                if (vr >= 0) {
                    table.setRowSelectionInterval(vr, vr);
                    table.scrollRectToVisible(table.getCellRect(vr, 0, true));
                }
                return;
            }
        }
    }

    private String formatGia(double gia) {
        java.text.DecimalFormat df =
                new java.text.DecimalFormat(
                        "#,##0.##",
                        java.text.DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(gia);
    }

    private JTable taoBang(DefaultTableModel m) {
        return GiaoDien.bang(m);
    }

    private void hienThiLuaChon(JComboBox<?> c, String khiRong, int width) {
        c.setPreferredSize(new Dimension(width, 32));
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
        GiaoDien.phimTatChuan(this, btnMoi, btnLuu, btnXoa, btnTai, txtTim);
        if (!laAdmin) {
            GiaoDien.phimTat(this, "F4", btnThem);
        }
    }
}
