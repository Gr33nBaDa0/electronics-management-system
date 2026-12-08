package gui;

import connectDB.ConnectDB;

import bus.PhieuNhapHang_BUS;
import bus.SanPhamSerial_BUS;
import bus.SanPham_BUS;

import entity.SanPham;
import entity.SanPhamSerial;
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
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class SanPham_GUI extends JPanel implements ActionListener {

    // Bảng 107 mẫu vạch chuẩn ISO/IEC 15417 Code 128 (0..105 gồm 6 phần tử = 11 mô-đun; 106 Stop =
    // 7 phần tử = 13 mô-đun)
    private static final String[] MAU_CODE128 = {
        "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312",
        "132212", "221213", "221312", "231212", "112232", "122132", "122231", "113222",
        "123122", "123221", "223211", "221132", "221231", "213212", "223112", "312131",
        "311222", "321122", "321221", "312212", "322112", "322211", "212123", "212321",
        "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
        "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121",
        "313121", "211331", "231131", "213113", "213311", "213131", "311123", "311321",
        "331121", "312113", "312311", "332111", "314111", "221411", "431111", "111224",
        "111422", "121124", "121421", "141122", "141221", "112214", "112412", "122114",
        "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
        "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112",
        "421211", "212141", "214121", "412121", "111143", "111341", "131141", "114113",
        "114311", "411113", "411311", "113141", "114131", "311141", "411131", "211412",
        "211214", "211232", "2331112"
    };

    private static final Color PRIMARY = GiaoDien.PRIMARY,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            BORDER = GiaoDien.BORDER;

    private final TaiKhoan tk;
    private final boolean laAdmin;
    private final SanPham_BUS sanPhamBUS = new SanPham_BUS();
    private final SanPhamSerial_BUS serialBUS = new SanPhamSerial_BUS();
    private List<SanPham> danhSach = new ArrayList<>();
    private final List<SanPham> hienThi = new ArrayList<>();

    private final JTextField txtTim = new JTextField(22);
    private final JTextField giaTu = new JTextField(9);
    private final JTextField giaDen = new JTextField(9);
    private final JComboBox<String> locLoai = new JComboBox<>();
    private final JComboBox<String> locHang = new JComboBox<>();
    private final JComboBox<String> locTT =
            new JComboBox<>(new String[] {"Tất cả", "Đang bán", "Ngưng bán"});
    private final JLabel lblSoLuong = new JLabel();

    private final JButton btnTim = taoNut("Tìm");
    private final JButton btnTai = taoNut("Tải lại / bỏ lọc");
    private final JButton btnMoi = GiaoDien.nutChinh("Tạo mới");
    private final JButton btnSua = taoNut("Sửa sản phẩm");
    private final JButton btnXoa = taoNut("Xóa");
    private final JButton btnXemSerial = taoNut("Xem Serial từng máy");
    private final JButton btnXuatPDF = GiaoDien.nutChinh("Xuất PDF Tem Mã vạch Demo");

    private final DefaultTableModel model;
    private final JTable table;

    public SanPham_GUI(TaiKhoan tk) {
        this.tk = tk;
        this.laAdmin = tk != null && "ADMIN".equals(tk.getQuyen());
        this.model = taoModelTheoQuyen(laAdmin);
        this.table = taoBang(model);
        this.table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        GiaoDien.boCuc(this);

        JPanel loc =
                GiaoDien.form(
                        3,
                        "Mã SP / Mã vạch / Tên / Thông tin",
                        txtTim,
                        "Loại hàng",
                        locLoai,
                        "Thương hiệu",
                        locHang,
                        "Trạng thái",
                        locTT,
                        "Giá bán từ",
                        giaTu,
                        "Giá bán đến",
                        giaDen);

        JPanel thanhTren = taoDong(btnTim, btnTai, lblSoLuong);

        JPanel thanhDuoi;
        if (laAdmin) {
            thanhDuoi = taoDong(btnMoi, btnSua, btnXoa, btnXemSerial, btnXuatPDF);
        } else {
            btnMoi.setVisible(false);
            btnMoi.setEnabled(false);
            btnSua.setVisible(false);
            btnSua.setEnabled(false);
            btnXoa.setVisible(false);
            btnXoa.setEnabled(false);
            thanhDuoi = taoDong(btnXemSerial, btnXuatPDF);
        }

        JPanel vungTrungTam = new JPanel(new BorderLayout(0, 12));
        vungTrungTam.setOpaque(false);
        vungTrungTam.add(GiaoDien.doc(loc, thanhTren), BorderLayout.NORTH);
        vungTrungTam.add(GiaoDien.cuon(table), BorderLayout.CENTER);

        JPanel khungChinh = GiaoDien.the("Danh sách sản phẩm & Quản lý mã vạch / Serial", vungTrungTam, thanhDuoi);
        add(khungChinh, BorderLayout.CENTER);

        GiaoDien.trangTri(this);

        for (JButton b :
                new JButton[] {btnTim, btnTai, btnMoi, btnSua, btnXoa, btnXemSerial, btnXuatPDF}) {
            b.addActionListener(this);
        }
        txtTim.addActionListener(this);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                            if (laAdmin) {
                                moHopThoaiSanPham(laySanPhamDangChon());
                            } else {
                                moHopThoaiXemSerial();
                            }
                        }
                    }
                });

        ganPhimTat();
        loadDataToTable();
    }

    private static DefaultTableModel taoModelTheoQuyen(boolean hienGiaNhap) {
        String[] cot =
                hienGiaNhap
                        ? new String[] {
                            "Mã SP",
                            "Mã vạch",
                            "Tên sản phẩm",
                            "Loại hàng",
                            "Thương hiệu",
                            "Giá bán",
                            "Giá nhập",
                            "Quản lý Serial",
                            "Tồn kho",
                            "Tuổi tồn (ngày)",
                            "Bảo hành (tháng)",
                            "Xuất xứ",
                            "Trạng thái",
                            "Thông số kỹ thuật"
                        }
                        : new String[] {
                            "Mã SP",
                            "Mã vạch",
                            "Tên sản phẩm",
                            "Loại hàng",
                            "Thương hiệu",
                            "Giá bán",
                            "Quản lý Serial",
                            "Tồn kho",
                            "Tuổi tồn (ngày)",
                            "Bảo hành (tháng)",
                            "Xuất xứ",
                            "Trạng thái",
                            "Thông số kỹ thuật"
                        };
        return new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    public void loadDataToTable() {
        model.setRowCount(0);
        hienThi.clear();
        try {
            if (ConnectDB.con == null || ConnectDB.con.isClosed()) {
                ConnectDB.getInstance().connect();
            }

            List<SanPham> list = sanPhamBUS.getAllSanPham();
            danhSach = list;

            Object loaiDangChon = locLoai.getSelectedItem();
            Object hangDangChon = locHang.getSelectedItem();

            locLoai.removeAllItems();
            locHang.removeAllItems();
            locLoai.addItem("Tất cả");
            locHang.addItem("Tất cả");
            List<String> dsLoai = new ArrayList<>();
            List<String> dsHang = new ArrayList<>();
            for (SanPham sp : list) {
                themKhongTrungSapXep(dsLoai, sp.getLoaiHang());
                themKhongTrungSapXep(dsHang, sp.getThuongHieu());
            }
            for (String ten : dsLoai) locLoai.addItem(ten);
            for (String ten : dsHang) locHang.addItem(ten);

            if (loaiDangChon != null) locLoai.setSelectedItem(loaiDangChon);
            if (hangDangChon != null) locHang.setSelectedItem(hangDangChon);

            if (!giaTu.getText().isBlank()
                    && !giaDen.getText().isBlank()
                    && InHoaDon.soTien(giaTu.getText()) > InHoaDon.soTien(giaDen.getText())) {
                throw new IllegalArgumentException("Giá từ không được lớn hơn giá đến.");
            }

            LocalDate homNay = LocalDate.now();
            String tim = txtTim.getText().trim().toLowerCase(Locale.ROOT);
            for (SanPham sp : list) {
                String noiDung =
                        (sp.getMaSanPham()
                                        + " "
                                        + (sp.getMaVach() == null ? "" : sp.getMaVach())
                                        + " "
                                        + sp.getTenSanPham()
                                        + " "
                                        + sp.getLoaiHang()
                                        + " "
                                        + sp.getThuongHieu()
                                        + " "
                                        + sp.getDonGiaBan()
                                        + (laAdmin ? " " + sp.getGiaNhap() : "")
                                        + " "
                                        + sp.getThongSoKiThuat()
                                        + " "
                                        + sp.getXuatXu()
                                        + " "
                                        + sp.getThoiHanBaoHanh()
                                        + " "
                                        + sp.getTrangThai())
                                .toLowerCase(Locale.ROOT);
                if (!noiDung.contains(tim)) continue;
                if (locLoai.getSelectedIndex() > 0
                        && !sp.getLoaiHang().equals(locLoai.getSelectedItem())) continue;
                if (locHang.getSelectedIndex() > 0
                        && !sp.getThuongHieu().equals(locHang.getSelectedItem())) continue;
                if (locTT.getSelectedIndex() > 0
                        && !sp.getTrangThai().equals(locTT.getSelectedItem())) continue;
                if (!giaTu.getText().isBlank()
                        && sp.getDonGiaBan() < InHoaDon.soTien(giaTu.getText())) continue;
                if (!giaDen.getText().isBlank()
                        && sp.getDonGiaBan() > InHoaDon.soTien(giaDen.getText())) continue;

                hienThi.add(sp);
                String cheDoSerial = sp.isQuanLySerial() ? "Theo Serial" : "Theo SL";
                int tuoiTon = sp.getSoLuongTon() <= 0 ? 0 : sp.getSoNgayTon(homNay);
                if (laAdmin) {
                    model.addRow(
                            new Object[] {
                                sp.getMaSanPham(),
                                sp.getMaVach() == null ? "" : sp.getMaVach(),
                                sp.getTenSanPham(),
                                sp.getLoaiHang(),
                                sp.getThuongHieu(),
                                formatGia(sp.getDonGiaBan()),
                                formatGia(sp.getGiaNhap()),
                                cheDoSerial,
                                sp.getSoLuongTon(),
                                tuoiTon,
                                sp.getThoiHanBaoHanh(),
                                sp.getXuatXu(),
                                sp.getTrangThai(),
                                sp.getThongSoKiThuat()
                            });
                } else {
                    model.addRow(
                            new Object[] {
                                sp.getMaSanPham(),
                                sp.getMaVach() == null ? "" : sp.getMaVach(),
                                sp.getTenSanPham(),
                                sp.getLoaiHang(),
                                sp.getThuongHieu(),
                                formatGia(sp.getDonGiaBan()),
                                cheDoSerial,
                                sp.getSoLuongTon(),
                                tuoiTon,
                                sp.getThoiHanBaoHanh(),
                                sp.getXuatXu(),
                                sp.getTrangThai(),
                                sp.getThongSoKiThuat()
                            });
                }
            }
            lblSoLuong.setText(
                    "Tổng hiển thị: " + hienThi.size() + " / " + danhSach.size() + " sản phẩm");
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

    private static void themKhongTrungSapXep(List<String> ds, String giaTri) {
        if (giaTri == null || giaTri.trim().isEmpty()) return;
        String chuan = giaTri.trim();
        for (int i = 0; i < ds.size(); i++) {
            int cmp = ds.get(i).compareToIgnoreCase(chuan);
            if (cmp == 0) return;
            if (cmp > 0) {
                ds.add(i, chuan);
                return;
            }
        }
        ds.add(chuan);
    }

    private SanPham laySanPhamDangChon() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= hienThi.size()) return null;
        return hienThi.get(modelRow);
    }

    private List<SanPham> layDanhSachSanPhamDangChon() {
        List<SanPham> ketQua = new ArrayList<>();
        int[] rows = table.getSelectedRows();
        if (rows == null || rows.length == 0) {
            return ketQua;
        }
        for (int viewRow : rows) {
            int modelRow = table.convertRowIndexToModel(viewRow);
            if (modelRow >= 0 && modelRow < hienThi.size()) {
                ketQua.add(hienThi.get(modelRow));
            }
        }
        return ketQua;
    }

    private void moHopThoaiSanPham(SanPham spSua) {
        if (!laAdmin) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ tài khoản Quản lý (ADMIN) mới được phép thêm hoặc sửa sản phẩm.",
                    "Phân quyền",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean taoMoi = (spSua == null);
        Window cha = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        cha,
                        taoMoi
                                ? "Tạo mới sản phẩm"
                                : "Cập nhật sản phẩm — " + spSua.getMaSanPham(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JTextField txtMaSP = new JTextField(16);
        txtMaSP.setEditable(false);
        JTextField txtMaVach = new JTextField(18);
        JTextField txtTen = new JTextField(22);
        JTextField txtLoai = new JTextField(16);
        JTextField txtHang = new JTextField(16);
        JTextField txtGiaBan = new JTextField(16);
        JTextField txtGiaNhap = new JTextField(16);
        JTextField txtXuatXu = new JTextField(16);
        JTextField txtBaoHanh = new JTextField(12);
        JComboBox<String> cbTrangThai =
                new JComboBox<>(new String[] {"Đang bán", "Ngưng bán"});
        JTextField txtThongSo = new JTextField(30);
        JCheckBox chkSerial =
                new JCheckBox("Quản lý theo Serial từng máy (IMEI / Số máy riêng biệt)");
        chkSerial.setFont(GiaoDien.phong(Font.BOLD, 13));
        chkSerial.setForeground(PRIMARY);

        JTextField txtDuongDanAnh = new JTextField(22);
        JLabel lblPreviewAnh = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblPreviewAnh.setPreferredSize(new Dimension(150, 150));
        lblPreviewAnh.setOpaque(true);
        lblPreviewAnh.setBackground(GiaoDien.BACKGROUND);
        lblPreviewAnh.setBorder(BorderFactory.createLineBorder(BORDER));

        if (taoMoi) {
            try {
                String maTiep = sanPhamBUS.layMaTiepTheo();
                txtMaSP.setText(maTiep);
                txtMaVach.setText("89385059" + maTiep.replaceAll("[^0-9]", ""));
            } catch (SQLException ex) {
                txtMaSP.setText("Tự sinh khi lưu");
            }
            txtBaoHanh.setText("12");
        } else {
            txtMaSP.setText(spSua.getMaSanPham());
            txtMaVach.setText(spSua.getMaVach() == null ? "" : spSua.getMaVach());
            txtTen.setText(spSua.getTenSanPham() == null ? "" : spSua.getTenSanPham());
            txtLoai.setText(spSua.getLoaiHang() == null ? "" : spSua.getLoaiHang());
            txtHang.setText(spSua.getThuongHieu() == null ? "" : spSua.getThuongHieu());
            txtGiaBan.setText(formatGia(spSua.getDonGiaBan()));
            txtGiaNhap.setText(formatGia(spSua.getGiaNhap()));
            txtXuatXu.setText(spSua.getXuatXu() == null ? "" : spSua.getXuatXu());
            txtBaoHanh.setText(String.valueOf(spSua.getThoiHanBaoHanh()));
            cbTrangThai.setSelectedItem(spSua.getTrangThai());
            txtThongSo.setText(
                    spSua.getThongSoKiThuat() == null ? "" : spSua.getThongSoKiThuat());
            chkSerial.setSelected(spSua.isQuanLySerial());
            if (spSua.getSoLuongTon() > 0) {
                chkSerial.setEnabled(false);
                chkSerial.setToolTipText(
                        "Không thể đổi chế độ Quản lý Serial khi sản phẩm đang còn tồn kho.");
            }
            txtDuongDanAnh.setText(spSua.getHinhAnh() == null ? "" : spSua.getHinhAnh());
            capNhatPreviewAnh(lblPreviewAnh, txtDuongDanAnh.getText());
        }

        JButton btnChonAnh = taoNut("Chọn ảnh...");
        JButton btnXoaAnh = taoNut("Xóa ảnh");
        btnChonAnh.addActionListener(
                ev -> {
                    JFileChooser fc = new JFileChooser(new File("resource/hinhanh"));
                    fc.setDialogTitle("Chọn hình ảnh sản phẩm");
                    fc.setFileFilter(
                            new FileNameExtensionFilter(
                                    "Hình ảnh (*.png, *.jpg, *.jpeg, *.gif)",
                                    "png",
                                    "jpg",
                                    "jpeg",
                                    "gif"));
                    if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                        File chon = fc.getSelectedFile();
                        String duongDanLuu = chon.getPath().replace('\\', '/');
                        try {
                            Path thuMucAnh = Paths.get("resource", "hinhanh").toAbsolutePath();
                            Files.createDirectories(thuMucAnh);
                            Path nguon = chon.toPath().toAbsolutePath();
                            if (!nguon.startsWith(thuMucAnh)) {
                                Path dich = thuMucAnh.resolve(chon.getName());
                                Files.copy(nguon, dich, StandardCopyOption.REPLACE_EXISTING);
                            }
                            duongDanLuu = "resource/hinhanh/" + chon.getName();
                        } catch (Exception ignore) {
                            // Nếu không sao chép được thì giữ nguyên đường dẫn ảnh người dùng chọn
                        }
                        txtDuongDanAnh.setText(duongDanLuu);
                        capNhatPreviewAnh(lblPreviewAnh, duongDanLuu);
                    }
                });
        btnXoaAnh.addActionListener(
                ev -> {
                    txtDuongDanAnh.setText("");
                    capNhatPreviewAnh(lblPreviewAnh, "");
                });

        JPanel formChinh =
                GiaoDien.form(
                        2,
                        "Mã sản phẩm",
                        txtMaSP,
                        "Mã vạch (Barcode)",
                        txtMaVach,
                        "Tên sản phẩm",
                        txtTen,
                        "Loại hàng",
                        txtLoai,
                        "Thương hiệu",
                        txtHang,
                        "Xuất xứ",
                        txtXuatXu,
                        "Giá bán (VND)",
                        txtGiaBan,
                        "Giá nhập (VND)",
                        txtGiaNhap,
                        "Bảo hành (tháng)",
                        txtBaoHanh,
                        "Trạng thái",
                        cbTrangThai);

        JPanel formPhu = GiaoDien.form(1, "Thông số kỹ thuật", txtThongSo);

        JPanel khungAnhPhai = new JPanel(new BorderLayout(12, 8));
        khungAnhPhai.setOpaque(false);
        khungAnhPhai.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        khungAnhPhai.add(lblPreviewAnh, BorderLayout.WEST);
        JPanel dieuKhienAnh =
                GiaoDien.doc(
                        GiaoDien.nhan("Ảnh đại diện sản phẩm", 13, true, TEXT),
                        txtDuongDanAnh,
                        taoDong(btnChonAnh, btnXoaAnh));
        khungAnhPhai.add(dieuKhienAnh, BorderLayout.CENTER);

        JPanel noiDungForm = GiaoDien.doc(formChinh, formPhu, chkSerial, khungAnhPhai);
        GiaoDien.trangTri(noiDungForm);
        chkSerial.setForeground(PRIMARY);
        chkSerial.setFont(GiaoDien.phong(Font.BOLD, 13));

        JButton btnLuuDialog = GiaoDien.nutChinh("Lưu sản phẩm");
        JButton btnHuyDialog = taoNut("Hủy");
        btnHuyDialog.addActionListener(ev -> dlg.dispose());
        btnLuuDialog.addActionListener(
                ev -> {
                    try {
                        kiemTraRong(txtTen.getText(), "Tên sản phẩm");
                        kiemTraRong(txtLoai.getText(), "Loại hàng");
                        kiemTraRong(txtHang.getText(), "Thương hiệu");
                        kiemTraRong(txtXuatXu.getText(), "Xuất xứ");
                        kiemTraRong(txtGiaBan.getText(), "Giá bán");
                        kiemTraRong(txtGiaNhap.getText(), "Giá nhập");
                        kiemTraRong(txtBaoHanh.getText(), "Thời hạn bảo hành");

                        SanPham sp = new SanPham();
                        sp.setMaSanPham(taoMoi ? null : spSua.getMaSanPham());
                        sp.setMaVach(txtMaVach.getText().trim());
                        sp.setTenSanPham(txtTen.getText().trim());
                        sp.setLoaiHang(txtLoai.getText().trim());
                        sp.setThuongHieu(txtHang.getText().trim());
                        sp.setDonGiaBan(InHoaDon.soTien(txtGiaBan.getText().trim()));
                        sp.setGiaNhap(InHoaDon.soTien(txtGiaNhap.getText().trim()));
                        sp.setXuatXu(txtXuatXu.getText().trim());
                        sp.setThoiHanBaoHanh(Integer.parseInt(txtBaoHanh.getText().trim()));
                        sp.setTrangThai((String) cbTrangThai.getSelectedItem());
                        sp.setThongSoKiThuat(txtThongSo.getText().trim());
                        sp.setQuanLySerial(chkSerial.isSelected());
                        String hinh = txtDuongDanAnh.getText().trim();
                        sp.setHinhAnh(hinh.isEmpty() ? null : hinh);

                        if (taoMoi) {
                            sanPhamBUS.insertSanPham(sp, tk);
                            JOptionPane.showMessageDialog(
                                    dlg,
                                    "Đã thêm sản phẩm "
                                            + sp.getMaSanPham()
                                            + " (Mã vạch: "
                                            + sp.getMaVach()
                                            + ").");
                        } else {
                            sanPhamBUS.updateSanPham(sp, tk);
                            JOptionPane.showMessageDialog(
                                    dlg, "Đã cập nhật sản phẩm " + sp.getMaSanPham() + ".");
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
                                "Giá bán, giá nhập và thời hạn bảo hành phải là số hợp lệ.",
                                "Dữ liệu chưa hợp lệ",
                                JOptionPane.WARNING_MESSAGE);
                    } catch (Exception ex) {
                        thongBaoLoi(dlg, ex);
                    }
                });

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));
        root.add(
                GiaoDien.nhan(
                        taoMoi
                                ? "Thông tin sản phẩm mới"
                                : "Chỉnh sửa thông tin sản phẩm " + spSua.getMaSanPham(),
                        17,
                        true,
                        GiaoDien.PRIMARY_DARK),
                BorderLayout.NORTH);
        root.add(GiaoDien.cuonForm(noiDungForm), BorderLayout.CENTER);
        JPanel chan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        chan.setOpaque(false);
        chan.add(btnHuyDialog);
        chan.add(btnLuuDialog);
        root.add(chan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnLuuDialog);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(820, dlg.getWidth()), Math.max(640, dlg.getHeight())));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void capNhatPreviewAnh(JLabel lbl, String duongDan) {
        lbl.setIcon(null);
        if (duongDan == null || duongDan.trim().isEmpty()) {
            lbl.setText("Chưa có ảnh");
            return;
        }
        String duongDanChuan = duongDan.trim();
        File f = new File(duongDanChuan);
        ImageIcon icon = null;
        if (duongDanChuan.startsWith("http://") || duongDanChuan.startsWith("https://")) {
            try {
                icon = new ImageIcon(new java.net.URI(duongDanChuan).toURL());
            } catch (Exception ignore) {
                icon = null;
            }
        } else if (f.isFile()) {
            icon = new ImageIcon(f.getAbsolutePath());
        } else {
            java.net.URL u =
                    SanPham_GUI.class.getResource(
                            duongDanChuan.startsWith("/") ? duongDanChuan : "/" + duongDanChuan);
            if (u != null) icon = new ImageIcon(u);
        }
        if (icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
            int w = icon.getIconWidth();
            int h = icon.getIconHeight();
            double tiLe = Math.min(136.0 / w, 136.0 / h);
            java.awt.Image scaled =
                    icon.getImage()
                            .getScaledInstance(
                                    Math.max(1, (int) (w * tiLe)),
                                    Math.max(1, (int) (h * tiLe)),
                                    java.awt.Image.SCALE_SMOOTH);
            lbl.setText("");
            lbl.setIcon(new ImageIcon(scaled));
        } else {
            lbl.setText("Không tìm thấy ảnh");
        }
    }

    private void moHopThoaiXemSerial() {
        SanPham sp = laySanPhamDangChon();
        if (sp == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một sản phẩm trên bảng để xem Serial từng máy.",
                    "Chưa chọn sản phẩm",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Window cha = SwingUtilities.getWindowAncestor(this);
        JDialog dlg =
                new JDialog(
                        cha,
                        "Serial từng máy — " + sp.getMaSanPham() + " · " + sp.getTenSanPham(),
                        Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JComboBox<String> cbLocTrangThai =
                new JComboBox<>(
                        new String[] {"Tất cả", "Trong kho", "Đã bán", "Lỗi đổi trả"});
        JTextField txtTimSerial = new JTextField(18);
        JButton btnLoc = taoNut("Lọc");
        JLabel lblThongKe = GiaoDien.nhan("", 13, true, PRIMARY);

        DefaultTableModel modelSerial =
                taoModel(
                        "Số Serial",
                        "Mã phiếu nhập",
                        "Ngày nhập",
                        "Tuổi tồn (ngày)",
                        "Trạng thái",
                        "Hóa đơn hiện tại");
        JTable bangSerial = taoBang(modelSerial);

        DateTimeFormatter fmtNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Runnable napDuLieu =
                () -> {
                    modelSerial.setRowCount(0);
                    try {
                        String chon = String.valueOf(cbLocTrangThai.getSelectedItem());
                        String trangThaiQuery = "Tất cả".equals(chon) ? null : chon;
                        List<SanPhamSerial> dsSr =
                                serialBUS.getTheoSanPham(sp.getMaSanPham(), trangThaiQuery);
                        String tuKhoa = txtTimSerial.getText().trim().toLowerCase(Locale.ROOT);
                        LocalDate homNay = LocalDate.now();
                        int dem = 0;
                        for (SanPhamSerial sr : dsSr) {
                            String gop =
                                    (sr.getSoSerial()
                                                    + " "
                                                    + (sr.getMaPhieuNhap() == null
                                                            ? ""
                                                            : sr.getMaPhieuNhap())
                                                    + " "
                                                    + (sr.getMaHoaDonHienTai() == null
                                                            ? ""
                                                            : sr.getMaHoaDonHienTai()))
                                            .toLowerCase(Locale.ROOT);
                            if (!tuKhoa.isEmpty() && !gop.contains(tuKhoa)) continue;
                            modelSerial.addRow(
                                    new Object[] {
                                        sr.getSoSerial(),
                                        sr.getMaPhieuNhap() == null ? "—" : sr.getMaPhieuNhap(),
                                        sr.getNgayNhap() == null
                                                ? "—"
                                                : sr.getNgayNhap().format(fmtNgay),
                                        sr.getSoNgayTon(homNay),
                                        sr.getTrangThai(),
                                        sr.getMaHoaDonHienTai() == null
                                                ? "—"
                                                : sr.getMaHoaDonHienTai()
                                    });
                            dem++;
                        }
                        lblThongKe.setText("Số lượng máy khớp lọc: " + dem);
                        GiaoDien.chinhCot(bangSerial);
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(
                                dlg,
                                "Lỗi tải danh sách Serial:\n" + ex.getMessage(),
                                "Lỗi SQL",
                                JOptionPane.ERROR_MESSAGE);
                    }
                };

        cbLocTrangThai.addActionListener(ev -> napDuLieu.run());
        btnLoc.addActionListener(ev -> napDuLieu.run());
        txtTimSerial.addActionListener(ev -> napDuLieu.run());

        JPanel dau =
                GiaoDien.doc(
                        GiaoDien.nhan(
                                sp.getMaSanPham()
                                        + " · "
                                        + sp.getTenSanPham()
                                        + "  |  Mã vạch: "
                                        + (sp.getMaVach() == null ? "—" : sp.getMaVach())
                                        + "  |  Chế độ: "
                                        + (sp.isQuanLySerial()
                                                ? "Quản lý theo Serial từng máy"
                                                : "Quản lý theo số lượng (không bắt buộc Serial)")
                                        + "  |  Tồn kho: "
                                        + sp.getSoLuongTon(),
                                14,
                                true,
                                GiaoDien.PRIMARY_DARK),
                        taoDong(
                                new JLabel("Trạng thái:"),
                                cbLocTrangThai,
                                new JLabel("Tìm Serial / Phiếu / HĐ:"),
                                txtTimSerial,
                                btnLoc,
                                lblThongKe));
        GiaoDien.trangTri(dau);

        JButton btnDong = taoNut("Đóng");
        btnDong.addActionListener(ev -> dlg.dispose());

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.add(dau, BorderLayout.NORTH);
        root.add(GiaoDien.cuon(bangSerial), BorderLayout.CENTER);
        JPanel chan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        chan.setOpaque(false);
        chan.add(btnDong);
        root.add(chan, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane()
                .registerKeyboardAction(
                        ev -> dlg.dispose(),
                        KeyStroke.getKeyStroke("ESCAPE"),
                        JComponent.WHEN_IN_FOCUSED_WINDOW);
        napDuLieu.run();
        dlg.setSize(new Dimension(920, 560));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void xuatPDFTemMaVachDemo() {
        List<SanPham> dsXuat = layDanhSachSanPhamDangChon();
        if (dsXuat.isEmpty()) {
            dsXuat = new ArrayList<>(hienThi);
        }
        if (dsXuat.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không có sản phẩm nào để xuất tem mã vạch.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<SanPhamSerial> dsSerialTrongKho = new ArrayList<>();
            for (SanPham sp : dsXuat) {
                if (sp.isQuanLySerial()) {
                    List<SanPhamSerial> trongKho =
                            serialBUS.getTheoSanPham(sp.getMaSanPham(), "Trong kho");
                    int gioiHan = Math.min(3, trongKho.size());
                    for (int i = 0; i < gioiHan; i++) {
                        dsSerialTrongKho.add(trongKho.get(i));
                    }
                }
            }

            Path fileDich = PhieuNhapHang_BUS.layDuongDanXuatMacDinh("BangMaVach_Demo.pdf");
            xuatFilePDFTemMaVach(fileDich, dsXuat, dsSerialTrongKho);
            try {
                InHoaDon.moFilePDF(fileDich.toFile());
            } catch (Exception ignore) {
                // Môi trường không hỗ trợ mở tự động vẫn thông báo đường dẫn đầy đủ
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Đã xuất PDF Tem Mã vạch & Serial (Code128B quét thật) thành công!\n"
                            + "Đường dẫn: "
                            + fileDich.toAbsolutePath()
                            + "\nSố sản phẩm: "
                            + dsXuat.size()
                            + " | Số tem Serial kèm theo: "
                            + dsSerialTrongKho.size(),
                    "Xuất PDF thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            thongBaoLoi(this, ex);
        }
    }

    /**
     * Mã hóa chuỗi ký tự ASCII chuẩn (32..126) sang dãy mô-đun đen ('1') / trắng ('0') theo chuẩn
     * ISO/IEC 15417 Code 128 Set B (gồm Start B = 104, dữ liệu, Checksum modulo 103 và Stop = 106).
     */
    public static String maHoaCode128B(String noiDung) {
        if (noiDung == null || noiDung.isEmpty()) {
            throw new IllegalArgumentException("Chuỗi mã vạch Code128B không được rỗng.");
        }
        List<Integer> maKyHieu = new ArrayList<>();
        maKyHieu.add(104); // Start Code B
        int tongKiemTra = 104;
        for (int i = 0; i < noiDung.length(); i++) {
            char c = noiDung.charAt(i);
            if (c < 32 || c > 126) {
                throw new IllegalArgumentException(
                        "Code128B chỉ hỗ trợ ký tự ASCII in được (32..126): '" + c + "'");
            }
            int giaTri = c - 32;
            maKyHieu.add(giaTri);
            tongKiemTra += giaTri * (i + 1);
        }
        maKyHieu.add(tongKiemTra % 103);
        maKyHieu.add(106); // Stop pattern

        StringBuilder dayBit = new StringBuilder();
        for (int idxKyHieu : maKyHieu) {
            String mau = MAU_CODE128[idxKyHieu];
            boolean laVachDen = true;
            for (int j = 0; j < mau.length(); j++) {
                int doRong = mau.charAt(j) - '0';
                for (int k = 0; k < doRong; k++) {
                    dayBit.append(laVachDen ? '1' : '0');
                }
                laVachDen = !laVachDen;
            }
        }
        return dayBit.toString();
    }

    private static BufferedImage taoAnhCode128B(String maCanVe) {
        String dayBit = maHoaCode128B(maCanVe);
        int quietZone = 10;
        int rongMoDun = 3;
        int chieuCao = 92;
        int tongRong = (dayBit.length() + quietZone * 2) * rongMoDun;

        BufferedImage img = new BufferedImage(tongRong, chieuCao, BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, tongRong, chieuCao);
        g.setColor(Color.BLACK);

        int i = 0;
        while (i < dayBit.length()) {
            if (dayBit.charAt(i) == '1') {
                int batDau = i;
                while (i < dayBit.length() && dayBit.charAt(i) == '1') {
                    i++;
                }
                int soMoDunDen = i - batDau;
                int x = (quietZone + batDau) * rongMoDun;
                int w = soMoDunDen * rongMoDun;
                g.fillRect(x, 4, w, chieuCao - 8);
            } else {
                i++;
            }
        }
        g.dispose();
        return img;
    }

    public static Path xuatFilePDFTemMaVach(
            Path fileDich, List<SanPham> dsSanPham, List<SanPhamSerial> dsSerialTrongKho)
            throws Exception {
        if (fileDich == null) {
            throw new IllegalArgumentException("Đường dẫn file PDF không hợp lệ.");
        }
        if (dsSanPham == null || dsSanPham.isEmpty()) {
            throw new IllegalArgumentException("Danh sách sản phẩm xuất tem không được rỗng.");
        }
        if (fileDich.getParent() != null) {
            Files.createDirectories(fileDich.getParent());
        }

        List<SanPhamSerial> nguonSerial =
                dsSerialTrongKho == null ? new ArrayList<>() : dsSerialTrongKho;
        String ngayXuat =
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        String[] tenTruong = {
            "ngayXuat", "nhanLoai", "tenSanPham", "dongGia", "maCode128", "anhMaVach"
        };
        List<Object[]> cacDong = new ArrayList<>();

        for (int sIdx = 0; sIdx < dsSanPham.size(); sIdx++) {
            SanPham sp = dsSanPham.get(sIdx);
            String maVach =
                    (sp.getMaVach() != null && !sp.getMaVach().trim().isEmpty())
                            ? sp.getMaVach().trim()
                            : ("89385059"
                                    + (sp.getMaSanPham() == null
                                            ? "0001"
                                            : sp.getMaSanPham().replaceAll("[^0-9]", "")));

            String nhanHangLoai =
                    "GREENSMART · "
                            + (sp.getThuongHieu() == null ? "" : sp.getThuongHieu().trim())
                            + (sp.getLoaiHang() == null || sp.getLoaiHang().isBlank()
                                    ? ""
                                    : " · " + sp.getLoaiHang().trim());
            cacDong.add(
                    new Object[] {
                        ngayXuat,
                        nhanHangLoai,
                        sp.getTenSanPham() == null ? "" : sp.getTenSanPham(),
                        "Giá niêm yết: " + formatGiaStatic(sp.getDonGiaBan()) + " đ",
                        maVach,
                        taoAnhCode128B(maVach)
                    });

            if (sp.isQuanLySerial()) {
                int daLay = 0;
                for (int rIdx = 0; rIdx < nguonSerial.size(); rIdx++) {
                    if (daLay >= 3) break;
                    SanPhamSerial sr = nguonSerial.get(rIdx);
                    if (sr == null
                            || sr.getSoSerial() == null
                            || sr.getSoSerial().trim().isEmpty()) continue;
                    String maSPTrenSerial =
                            sr.getSanPham() == null ? null : sr.getSanPham().getMaSanPham();
                    if (maSPTrenSerial != null
                            && !maSPTrenSerial.equalsIgnoreCase(sp.getMaSanPham())) {
                        continue;
                    }
                    if (sr.getTrangThai() != null
                            && !"Trong kho".equalsIgnoreCase(sr.getTrangThai().trim())) {
                        continue;
                    }
                    String maSerial = sr.getSoSerial().trim();
                    cacDong.add(
                            new Object[] {
                                ngayXuat,
                                "TEM IMEI / SERIAL · "
                                        + (sp.getThuongHieu() == null
                                                ? "GREENSMART"
                                                : sp.getThuongHieu().trim()),
                                sp.getTenSanPham() == null ? "" : sp.getTenSanPham(),
                                "Giá niêm yết: " + formatGiaStatic(sp.getDonGiaBan()) + " đ",
                                maSerial,
                                taoAnhCode128B(maSerial)
                            });
                    daLay++;
                }
            }
        }

        InHoaDon.xuatJasperRaPDF(
                "resource/report/BangTemMaVach.jrxml", tenTruong, cacDong, fileDich.toFile());
        return fileDich;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        try {
            if (o.equals(btnMoi)) {
                moHopThoaiSanPham(null);
            } else if (o.equals(btnSua)) {
                SanPham chon = laySanPhamDangChon();
                if (chon == null) {
                    throw new IllegalArgumentException("Vui lòng chọn một sản phẩm để sửa.");
                }
                moHopThoaiSanPham(chon);
            } else if (o.equals(btnXoa)) {
                if (!laAdmin) {
                    throw new IllegalArgumentException(
                            "Chỉ tài khoản ADMIN mới được xóa sản phẩm.");
                }
                SanPham chon = laySanPhamDangChon();
                if (chon == null) {
                    throw new IllegalArgumentException("Chọn sản phẩm cần xóa.");
                }
                if (xacNhan(
                        this,
                        "Xóa sản phẩm "
                                + chon.getMaSanPham()
                                + " (chỉ xóa được khi tồn = 0 và chưa phát sinh chứng từ)?")) {
                    sanPhamBUS.deleteSanPham(chon.getMaSanPham(), tk);
                    loadDataToTable();
                }
            } else if (o.equals(btnXemSerial)) {
                moHopThoaiXemSerial();
            } else if (o.equals(btnXuatPDF)) {
                xuatPDFTemMaVachDemo();
            } else if (o.equals(btnTim) || o.equals(txtTim)) {
                loadDataToTable();
            } else if (o.equals(btnTai)) {
                txtTim.setText("");
                giaTu.setText("");
                giaDen.setText("");
                locLoai.setSelectedIndex(0);
                locHang.setSelectedIndex(0);
                locTT.setSelectedIndex(0);
                table.clearSelection();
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

    public void chonSanPham(String maCanXem) {
        txtTim.setText(maCanXem == null ? "" : maCanXem);
        if (locLoai.getItemCount() > 0) locLoai.setSelectedIndex(0);
        if (locHang.getItemCount() > 0) locHang.setSelectedIndex(0);
        locTT.setSelectedIndex(0);
        giaTu.setText("");
        giaDen.setText("");
        loadDataToTable();
        if (model.getRowCount() > 0) table.setRowSelectionInterval(0, 0);
    }

    private static String formatGiaStatic(double gia) {
        DecimalFormat df =
                new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(gia);
    }

    private String formatGia(double gia) {
        return formatGiaStatic(gia);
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
        GiaoDien.phimTatChuan(this, btnMoi, btnSua, btnXoa, btnTai, txtTim);
    }
}
