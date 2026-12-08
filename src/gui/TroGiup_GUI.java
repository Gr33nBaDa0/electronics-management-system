package gui;

import entity.TaiKhoan;

import until.GiaoDien;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình Trợ giúp & Về chúng tôi.
 * Thiết kế đồng bộ cùng phong cách thẻ, bảng và bộ lọc chuẩn của các màn hình khác.
 */
public class TroGiup_GUI extends JPanel implements DocumentListener {
    private static final long serialVersionUID = 1L;
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            PRIMARY_DARK = GiaoDien.PRIMARY_DARK,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED,
            BORDER = GiaoDien.BORDER;

    private final List<String[]> huongDan = new ArrayList<>();
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> danhMuc = new JList<>(model);
    private final JTextField tim = new JTextField(16);
    private final JButton btnBoLoc = GiaoDien.nut("Bỏ lọc");
    private final JLabel lblSoMuc = GiaoDien.nhan("", 12, false, MUTED);
    private final JLabel lblChuDe = GiaoDien.nhan("", 18, true, PRIMARY_DARK);
    private final JTextArea noiDung = new JTextArea();
    private final JTabbedPane tabs = new JTabbedPane();
    private final boolean laQuanLy;
    private boolean dangLoc;

    public TroGiup_GUI(TaiKhoan tk) {
        this.laQuanLy = tk != null && "ADMIN".equals(tk.getQuyen());
        taoHuongDan(laQuanLy);
        GiaoDien.boCuc(this);

        tabs.addTab("Hướng dẫn sử dụng", taoTabHuongDan());
        tabs.addTab("Về chúng tôi", taoTabGioiThieu());
        add(tabs, BorderLayout.CENTER);

        GiaoDien.trangTri(this);
        lblChuDe.setFont(GiaoDien.phong(Font.BOLD, 18));
        lblChuDe.setForeground(PRIMARY_DARK);
        lblSoMuc.setForeground(MUTED);
        noiDung.setFont(GiaoDien.phong(Font.PLAIN, 14));
        noiDung.setBackground(SURFACE);
        noiDung.setForeground(TEXT);
        danhMuc.setFont(GiaoDien.phong(Font.PLAIN, 14));
        danhMuc.setSelectionBackground(PRIMARY);
        danhMuc.setSelectionForeground(Color.WHITE);
        danhMuc.setBackground(SURFACE);
        danhMuc.setForeground(TEXT);

        tim.getDocument().addDocumentListener(this);
        btnBoLoc.addActionListener(
                e -> {
                    tim.setText("");
                    locChuDe();
                    tim.requestFocusInWindow();
                });
        danhMuc.addListSelectionListener(
                e -> {
                    if (!dangLoc && !e.getValueIsAdjusting()) {
                        hienChuDe();
                    }
                });

        GiaoDien.phimTatChuan(this, null, null, null, btnBoLoc, tim);
        GiaoDien.phimTat(
                this,
                "ctrl F",
                () -> {
                    tabs.setSelectedIndex(0);
                    GiaoDien.tieuDiem(tim);
                });
        locChuDe();
    }

    /** Chuyển nhanh sang tab Hướng dẫn sử dụng (0) hoặc Về chúng tôi (1). */
    public void chonTab(int idx) {
        if (idx >= 0 && idx < tabs.getTabCount()) {
            tabs.setSelectedIndex(idx);
        }
    }

    private JPanel taoTabHuongDan() {
        tim.setToolTipText(
                "Tìm hướng dẫn theo từ khóa (có thể gõ không dấu: bill, mệnh giá, trả góp, Serial, CSV)");
        JPanel hangTim = new JPanel(new BorderLayout(6, 0));
        hangTim.setOpaque(false);
        hangTim.add(tim, BorderLayout.CENTER);
        hangTim.add(btnBoLoc, BorderLayout.EAST);

        danhMuc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhMuc.setFixedCellHeight(36);

        JPanel noiDungTrai = new JPanel(new BorderLayout(0, 10));
        noiDungTrai.setOpaque(false);
        noiDungTrai.add(hangTim, BorderLayout.NORTH);
        noiDungTrai.add(GiaoDien.cuon(danhMuc), BorderLayout.CENTER);

        JPanel theTrai = GiaoDien.the("Danh mục hướng dẫn", noiDungTrai, lblSoMuc);
        theTrai.setMinimumSize(new Dimension(280, 200));

        noiDung.setEditable(false);
        noiDung.setLineWrap(true);
        noiDung.setWrapStyleWord(true);
        noiDung.setMargin(new Insets(10, 4, 10, 8));
        JScrollPane cuonNoiDung = GiaoDien.cuon(noiDung);
        cuonNoiDung.setBorder(null);

        JPanel dauPhai = new JPanel(new BorderLayout(0, 6));
        dauPhai.setOpaque(false);
        dauPhai.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE6EFE9)),
                        new EmptyBorder(0, 0, 8, 0)));
        dauPhai.add(lblChuDe, BorderLayout.CENTER);

        JPanel noiDungPhai = new JPanel(new BorderLayout(0, 8));
        noiDungPhai.setOpaque(false);
        noiDungPhai.add(dauPhai, BorderLayout.NORTH);
        noiDungPhai.add(cuonNoiDung, BorderLayout.CENTER);

        JLabel ghiChuPhim =
                GiaoDien.nhan(
                        "Vai trò đang xem: "
                                + (laQuanLy ? "Quản lý (ADMIN)" : "Nhân viên bán hàng (BAN_HANG)")
                                + "  ·  F1: Trợ giúp  ·  Shift+F1: Bảng phím tắt  ·  Ctrl+F: Tìm nhanh",
                        12,
                        false,
                        MUTED);
        JPanel thePhai = GiaoDien.the("Nội dung hướng dẫn", noiDungPhai, ghiChuPhim);
        thePhai.setMinimumSize(new Dimension(380, 200));

        JPanel tab = new JPanel(new BorderLayout());
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(8, 0, 0, 0));
        tab.add(GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, theTrai, thePhai, 0.34), BorderLayout.CENTER);
        return tab;
    }

    private JPanel taoTabGioiThieu() {
        // Thẻ trên: Thông tin chung của phần mềm & liên hệ (gọn, đồng bộ với các trang khác)
        JLabel lblLogo = new JLabel(GiaoDien.logo(64), SwingConstants.CENTER);
        lblLogo.setOpaque(true);
        lblLogo.setBackground(SURFACE);
        lblLogo.setPreferredSize(new Dimension(84, 84));
        lblLogo.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel bocLogo = new JPanel(new BorderLayout());
        bocLogo.setOpaque(false);
        bocLogo.add(lblLogo, BorderLayout.NORTH);

        JLabel lblTenHeThong =
                GiaoDien.nhan(
                        "GreenSmart — Hệ thống Quản lý Siêu thị Điện máy", 16, true, PRIMARY_DARK);
        JLabel lblHocPhan =
                GiaoDien.nhan(
                        "Đồ án Phát triển Ứng dụng · Nhóm 12 · Trường Đại học Công nghiệp TP.HCM (IUH)",
                        13,
                        false,
                        MUTED);

        JTextArea txtMoTa =
                taoDoanChu(
                        "Phần mềm phục vụ bán hàng tại quầy POS (quét mã vạch, theo dõi Serial/IMEI, thanh toán Tiền mặt & VietQR, in bill nhiệt 80mm/58mm), "
                                + "tra cứu tư vấn giá & trả góp, quản lý khách hàng tích điểm, đổi trả trong 14 ngày, quản lý ca trực theo mệnh giá tiền và báo cáo doanh thu.\n"
                                + "Cơ sở mẫu: 12 Nguyễn Văn Bảo, P.4, Q. Gò Vấp, TP.HCM  ·  Hotline: 0343 519 459  ·  MST: 0303217354");

        JPanel thongTinChu = new JPanel(new BorderLayout(0, 6));
        thongTinChu.setOpaque(false);
        thongTinChu.add(GiaoDien.doc(lblTenHeThong, lblHocPhan), BorderLayout.NORTH);
        thongTinChu.add(txtMoTa, BorderLayout.CENTER);

        JPanel noiDungThongTin = new JPanel(new BorderLayout(16, 0));
        noiDungThongTin.setOpaque(false);
        noiDungThongTin.add(bocLogo, BorderLayout.WEST);
        noiDungThongTin.add(thongTinChu, BorderLayout.CENTER);

        JPanel theThongTin = GiaoDien.the("Thông tin phần mềm", noiDungThongTin, null);

        // Thẻ dưới: Bảng danh sách thành viên Nhóm 12 dùng đúng chuẩn JTable của hệ thống
        DefaultTableModel modelTV =
                GiaoDien.model("MSSV", "Họ và tên", "Vai trò", "Phần việc phụ trách");
        modelTV.addRow(
                new Object[] {
                    "24689181",
                    "Huỳnh Vũ Trường",
                    "Facilitator",
                    "Bán hàng POS, Thanh toán Tiền mặt & VietQR, In bill nhiệt, Hóa đơn, Khuyến mãi, Dashboard nhân viên"
                });
        modelTV.addRow(
                new Object[] {
                    "24700991",
                    "Huỳnh Thái Trọng",
                    "Time Keeper",
                    "Đăng nhập, Phân quyền, Nhân viên, Ca làm việc, Phân công ca, Ca hiện tại, Lịch sử ca & Nhật ký"
                });
        modelTV.addRow(
                new Object[] {
                    "24694721",
                    "Võ Văn Tuấn",
                    "Note taker",
                    "CSDL SQL Server, Sản phẩm & Serial, Phiếu nhập CSV, Dashboard quản lý, Báo cáo, Sao lưu"
                });
        modelTV.addRow(
                new Object[] {
                    "24696741",
                    "Đào Tấn Tuyên",
                    "Reporter",
                    "Tra cứu tư vấn & trả góp, Khách hàng tích điểm, Đổi trả theo Serial, Trợ giúp & Giao diện chung"
                });

        JTable tblThanhVien = GiaoDien.bang(modelTV);
        tblThanhVien.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JLabel lblChanTrang =
                GiaoDien.nhan(
                        "Công nghệ: Java Swing · JDBC · Microsoft SQL Server · JasperReports (In bill nhiệt 80mm / 58mm)",
                        12,
                        false,
                        MUTED);
        JPanel theThanhVien =
                GiaoDien.the("Thành viên thực hiện — Nhóm 12", GiaoDien.cuon(tblThanhVien), lblChanTrang);

        JPanel tab = new JPanel(new BorderLayout(0, 12));
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(8, 0, 0, 0));
        tab.add(theThongTin, BorderLayout.NORTH);
        tab.add(theThanhVien, BorderLayout.CENTER);
        return tab;
    }

    private JTextArea taoDoanChu(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(GiaoDien.phong(Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setBorder(null);
        return area;
    }

    private void them(String ten, String... dong) {
        huongDan.add(new String[] {ten, String.join("\n\n", dong)});
    }

    private void taoHuongDan(boolean quanLy) {
        String nhanBanHang = quanLy ? "[Nghiệp vụ Bán hàng] " : "";

        them(
                "Bắt đầu sử dụng & Đăng nhập theo ca",
                "Mở ở đâu: Màn hình Đăng nhập → Dashboard.",
                "1. Đăng nhập bằng tài khoản được cấp. Nếu tài khoản đăng nhập lần đầu, hệ thống yêu cầu đổi mật khẩu trước khi vào làm việc.",
                "2. Với Nhân viên bán hàng (BAN_HANG): hệ thống tự kiểm tra ca được phân công trong ngày. Nếu có ca Chưa mở giữ két, bảng Kiểm đếm tiền mặt hiện ra để mở ca.",
                quanLy
                        ? "3. Với Quản lý (ADMIN): menu bên trái gồm quản lý sản phẩm, khuyến mãi, duyệt nhập/đổi trả, phân công ca, nhân sự, báo cáo và sao lưu (Quản lý không bán POS trực tiếp)."
                        : "3. Thanh trên cùng hiển thị Ca trực & Quầy hiện tại. Dashboard nhân viên theo dõi Tiền mặt trong két, đơn nháp chờ thu và phiếu đổi trả chờ hoàn.",
                "4. Mọi ô ngày trên hệ thống dùng định dạng dd/MM/yyyy. Nhấn F1 để mở Trợ giúp hoặc Shift+F1 để xem bảng phím tắt.");

        them(
                nhanBanHang + "Mở ca, Kết ca & Kiểm đếm mệnh giá tiền",
                "Mở ở đâu: Tự động khi đăng nhập hoặc tại menu Ca hiện tại (Ctrl+1).",
                "1. Nhập số tờ theo từng mệnh giá tiền mặt Việt Nam (từ 1.000đ đến 500.000đ), phần mềm tự nhân và cộng Tổng quỹ đầu ca.",
                "2. Mỗi quầy thu ngân (QUAY_01, QUAY_02...) tại một thời điểm chỉ có 1 ca Đang mở giữ két.",
                "3. Khi kết ca tại Ca hiện tại (Ctrl+1): nhập số tờ thực đếm cuối ca để đối chiếu với Tiền mặt trong két (= Đầu ca + Thu tiền mặt − Hoàn tiền mặt, không cộng chuyển khoản QR). Nếu lệch cần nhập lý do giải trình trước khi đóng ca.");

        them(
                nhanBanHang + "Bán hàng POS: Quét mã vạch & Serial",
                "Mở ở đâu: Menu Bán hàng POS (Ctrl+2). Yêu cầu có ca trực đang mở.",
                "1. Đặt con trỏ ở ô Quét mã vạch (F2), quét mã hoặc nhập mã sản phẩm rồi nhấn Enter.",
                "2. Hàng điện máy lớn quản lý theo Serial (Tivi, Tủ lạnh, Máy giặt, Điều hòa...) sẽ mở danh sách chọn Serial Trong kho (hoặc quét thẳng mã Serial để gắn vào giỏ). Hàng gia dụng không dùng Serial sẽ tự ẩn nút đổi Serial.",
                "3. Phía dưới giỏ hàng có danh sách Sản phẩm bán chạy (bấm để thêm nhanh) và nút 'Tra cứu tư vấn' để mở nhanh màn tư vấn.",
                "4. Chọn khách hàng (hoặc Khách vãng lai), chọn tối đa 1 Khuyến mãi cấp đơn (nếu là Mua tặng sẽ tự thêm dòng quà 0đ) và nhập điểm sử dụng nếu có.",
                "5. Bấm Lưu đơn nháp (F8) để giữ chỗ Serial hoặc Thanh toán (F9) để thu tiền và in bill nhiệt 80mm / 58mm.");

        them(
                "Tra cứu & Tư vấn bán hàng",
                "Mở ở đâu: Menu Tra cứu tư vấn ("
                        + (quanLy ? "Ctrl+7" : "Ctrl+3")
                        + ", hoặc nút 'Tra cứu tư vấn' từ POS).",
                "1. Bộ lọc đa tiêu chí: kết hợp đồng thời Từ khóa, Loại hàng, Thương hiệu, Xuất xứ, Tầm giá nhanh (< 2 triệu, 2–7 triệu, 7–15 triệu, > 15 triệu), Bảo hành tối thiểu và Thông số kỹ thuật (hỗ trợ nhập nhiều từ khóa, không phân biệt dấu).",
                "2. Chọn sản phẩm có quản lý Serial để xem nhanh danh sách Serial sẵn (ưu tiên FIFO) và bấm 'Đưa vào giỏ POS' để chuyển thẳng sang giỏ bán hàng (chỉ mở cho tài khoản Bán hàng).",
                "3. Tab 1 — Tính giá thực trả: chọn số lượng, tra số điện thoại khách lấy điểm tích lũy, chọn khuyến mãi → xem Tổng thực trả sau VAT 10%, Tiết kiệm và Quà tặng kèm.",
                "4. Tab 2 — Bảng tính trả góp tham khảo: chọn % trả trước, kỳ hạn (3–12 tháng) và mức lãi suất (0%, 1.29%, 1.59%/tháng) để tính số tiền trả trước và góp hàng tháng.",
                "5. Tab 3 — So sánh song song 2–3 sản phẩm: bấm 'Ghim so sánh' để đối chiếu giá sau giảm, khuyến mãi, bảo hành và thông số kỹ thuật.");

        them(
                nhanBanHang + "Thanh toán Tiền mặt, VietQR & In bill nhiệt",
                "Mở ở đâu: Bán hàng POS → Thanh toán (F9), hoặc in lại tại menu Hóa đơn (Ctrl+4).",
                "1. Tiền mặt: nhập tiền khách đưa (hoặc chọn Đúng số tiền), kiểm tra tiền thừa rồi xác nhận. Tiền mặt tự cộng vào két của ca đang mở.",
                "2. Chuyển khoản QR: bấm Hiện QR (F2) để tạo mã VietQR khóa đúng số tiền và nội dung mã hóa đơn. Chỉ xác nhận sau khi tiền đã vào tài khoản; tiền QR không cộng vào tiền mặt trong két.",
                "3. In bill nhiệt 80mm / 58mm: chọn khổ giấy và máy in bill; nếu chưa kết nối máy in vật lý, hệ thống mở cửa sổ xem trước bill ngay trên màn hình.");

        them(
                "Khách hàng, Điểm tích lũy & Tra cứu bảo hành",
                "Mở ở đâu: Menu Khách hàng (Ctrl+5) và menu Hóa đơn (Ctrl+4).",
                "1. Mỗi khách hàng đăng ký bằng số điện thoại duy nhất (10 chữ số, bắt đầu bằng 0). Ô tìm kiếm hỗ trợ lọc tự động theo tên (có dấu/không dấu), mã, SĐT và khoảng điểm.",
                "2. Quy tắc điểm: mỗi 100.000đ thanh toán tích 1 điểm; 1 điểm quy đổi 1.000đ (tối đa 50% tiền hàng sau khuyến mãi, trước VAT). Điểm chỉ thay đổi tự động qua giao dịch, không sửa tay.",
                "3. Bấm 'Lịch sử mua' (Ctrl+H) trong Khách hàng hoặc vào Hóa đơn nhập SĐT / mã hóa đơn / Serial để kiểm tra lịch sử mua, hạn bảo hành và in lại bill.");

        them(
                "Nhập hàng & Nhập nhanh từ file CSV",
                "Mở ở đâu: Menu Phiếu nhập hàng (" + (quanLy ? "Ctrl+2" : "Ctrl+7") + ").",
                "1. Thêm từng dòng sản phẩm (kèm đủ số Serial nếu hàng quản lý Serial) hoặc bấm 'Tải mẫu CSV' → điền dữ liệu → 'Nhập từ file CSV'.",
                "2. Nhân viên bấm Lưu chờ duyệt. Tồn kho và trạng thái Serial 'Trong kho' chỉ được cập nhật sau khi Quản lý kiểm tra và bấm Duyệt.");

        them(
                "Đổi trả theo Serial & Thu hồi quà tặng (Hạn 14 ngày)",
                "Mở ở đâu: Menu Đổi trả (" + (quanLy ? "Ctrl+3" : "Ctrl+6") + ").",
                "1. Điều kiện: áp dụng cho hóa đơn đã thanh toán còn trong hạn đổi trả (mặc định 14 ngày từ ngày thanh toán theo config.properties và bill nhiệt 80mm/58mm).",
                "2. Lập phiếu: bấm Phiếu mới, nhập mã hóa đơn gốc → Lấy sản phẩm. Với hàng có Serial, quét hoặc tick đúng Serial thuộc hóa đơn gốc. Chọn tình trạng Nguyên vẹn hoặc Lỗi (có thể tách 2 dòng cùng sản phẩm nếu có cả máy nguyên vẹn và máy lỗi).",
                "3. Thu hồi quà Mua tặng: nếu trả hàng làm phần mua giữ lại không đủ điều kiện khuyến mãi Mua tặng, bắt buộc bấm 'Thu hồi quà tặng khuyến mãi' (mặc định Nguyên vẹn; có thể chọn Lỗi sau khi xác nhận cảnh báo).",
                "4. Duyệt & Hoàn tất: Quản lý kiểm tra chi tiết ở Tab 2 rồi Duyệt/Từ chối. Sau khi Đã duyệt, nhân viên mở ca bấm 'Hoàn tất trả hàng' rồi xác nhận 'Đối soát khoản chi'. Hàng Nguyên vẹn cộng lại tồn & trả Serial về Trong kho; hàng Lỗi giữ nguyên tồn & chuyển Serial sang Lỗi đổi trả.");

        them(
                "Đổi mật khẩu, Đăng xuất & Phím tắt",
                "Mở ở đâu: Cuối menu bên trái · Nhấn Shift+F1 xem bảng phím tắt đầy đủ.",
                "1. Đổi mật khẩu (Ctrl+Shift+P): mật khẩu mới từ 8–20 ký tự, khác mật khẩu hiện tại.",
                "2. Phím tắt Nhân viên: Alt+Home Dashboard · Ctrl+1 Ca hiện tại · Ctrl+2 Bán hàng POS · Ctrl+3 Tra cứu tư vấn · Ctrl+4 Hóa đơn · Ctrl+5 Khách hàng · Ctrl+6 Đổi trả · Ctrl+7 Phiếu nhập hàng · Ctrl+8 Báo cáo cá nhân · Ctrl+9 Lịch sử ca & Log.",
                quanLy
                        ? "3. Phím tắt Quản lý: Alt+Home Dashboard · Ctrl+1 Sản phẩm · Ctrl+2 Phiếu nhập hàng · Ctrl+3 Đổi trả · Ctrl+4 Hóa đơn · Ctrl+5 Khách hàng · Ctrl+6 Khuyến mãi · Ctrl+7 Tra cứu tư vấn · Ctrl+8 Phân công ca · Ctrl+9 Danh mục ca · Ctrl+0 Lịch sử ca & Log · Alt+1 Nhân viên · Ctrl+B Báo cáo · Ctrl+G Sao lưu / thiết lập."
                        : "3. Trong POS & Danh mục: F2 quét mã vạch · F8 lưu đơn nháp · F9 thanh toán · Ctrl+N tạo mới · Ctrl+S lưu · Ctrl+D xóa · Ctrl+H lịch sử mua.",
                "4. Phím dùng chung: F1 Trợ giúp · Shift+F1 Phím tắt · F5 Tải lại · Ctrl+F Tìm kiếm · Ctrl+L Đăng xuất.");

        them(
                "Xử lý các lỗi thường gặp",
                "Serial báo không khả dụng: kiểm tra xem Serial đã bán, thuộc hóa đơn khác hoặc đang giữ trong đơn nháp Chưa thanh toán (vào Hóa đơn lọc Chưa thanh toán để thu tiếp hoặc hủy đơn nháp).",
                "Quầy đang có ca mở của người khác: mỗi quầy chỉ 1 nhân viên giữ két cùng lúc; cần kết ca trước khi mở ca mới trên cùng quầy.",
                "Không lưu được phiếu đổi trả: kiểm tra hóa đơn còn trong hạn 14 ngày; nếu là đơn Mua tặng mất điều kiện cần bấm 'Thu hồi quà tặng khuyến mãi'.",
                "Lỗi định dạng ngày: nhập đúng chuẩn dd/MM/yyyy (ví dụ: 08/12/2026) và là ngày hợp lệ trên lịch.",
                "Chưa tạo được QR hoặc chưa in bill: kiểm tra cấu hình tài khoản ngân hàng ở Sao lưu / thiết lập và kiểm tra kết nối máy in bill.");

        if (!quanLy) return;

        them(
                "Quản lý sản phẩm & Serial",
                "Mở ở đâu: Menu Sản phẩm (Ctrl+1).",
                "1. Thêm/sửa thông tin sản phẩm, mã vạch, loại hàng, thương hiệu, giá nhập, giá bán và bật/tắt quản lý Serial.",
                "2. Chọn sản phẩm và bấm 'Xem Serial từng máy' để theo dõi trạng thái Trong kho, Giữ đơn nháp, Đã bán, Lỗi đổi trả.");

        them(
                "Khuyến mãi xả tồn (Giảm %, Giảm tiền, Mua tặng)",
                "Mở ở đâu: Menu Khuyến mãi (Ctrl+6).",
                "1. Tạo và quản lý 3 loại khuyến mãi: Giảm % (có mức giảm tối đa), Giảm tiền trực tiếp và Mua tặng sản phẩm.",
                "2. Cấu hình mục tiêu chiến dịch, giá trị đơn tối thiểu, thời gian áp dụng và danh sách sản phẩm tham gia (mỗi hóa đơn áp dụng tối đa 1 khuyến mãi).");

        them(
                "Duyệt phiếu nhập & Duyệt đổi trả",
                "Mở ở đâu: Dashboard quản lý hoặc menu Phiếu nhập hàng (Ctrl+2) / Đổi trả (Ctrl+3).",
                "1. Mở chi tiết phiếu Chờ duyệt, kiểm tra danh sách sản phẩm, Serial và số tiền liên quan.",
                "2. Bấm Duyệt để xác nhận hoặc Từ chối kèm lý do bắt buộc; mọi thao tác duyệt đều được ghi nhật ký hệ thống.");

        them(
                "Báo cáo quản trị & Xuất CSV",
                "Mở ở đâu: Menu Báo cáo (Ctrl+B).",
                "1. Lọc số liệu theo kỳ thời gian (Hôm nay, 7 ngày, 30 ngày, Tháng này, Năm nay hoặc Tùy chọn dd/MM/yyyy), kết hợp lọc Loại hàng và Thương hiệu.",
                "2. Xem doanh thu thuần, lợi nhuận gộp ước tính, tổng hóa đơn, giá trị hoàn trả và nhấn Ctrl+E để xuất bảng dữ liệu sang file CSV.");

        them(
                "Danh mục ca làm việc",
                "Mở ở đâu: Menu Danh mục ca (Ctrl+9).",
                "1. Khai báo khung giờ các ca trực cố định (CA01 Ca sáng 08:00–12:00, CA02 Ca chiều 12:00–17:00, CA03 Ca tối 17:00–21:30).",
                "2. Giờ kết thúc phải lớn hơn giờ bắt đầu; danh mục ca được sử dụng trực tiếp trong màn Phân công ca.");

        them(
                "Phân công ca & Lịch sử ca / Nhật ký",
                "Mở ở đâu: Phân công ca (Ctrl+8) và Lịch sử ca & Log (Ctrl+0).",
                "1. Phân công nhân viên theo ngày, ca trực và quầy làm việc.",
                "2. Tra cứu lịch sử đóng/mở ca, đối chiếu tiền mặt đầu – cuối ca, đóng cưỡng chế ca treo nếu cần và xem nhật ký thao tác hệ thống.");

        them(
                "Nhân viên, Sao lưu CSDL & Thiết lập VietQR",
                "Mở ở đâu: Nhân viên / tài khoản (Alt+1) và Sao lưu / thiết lập (Ctrl+G).",
                "1. Quản lý hồ sơ nhân viên, tạo tài khoản đăng nhập và cấp lại mật khẩu tạm (Ctrl+R) khi nhân viên quên mật khẩu.",
                "2. Thiết lập đường dẫn sao lưu .bak cho SQL Server, cấu hình BIN/số tài khoản nhận VietQR và thời hạn đổi trả (returns.days trong config.properties, mặc định 14 ngày).");

        them(
                "Tổng quan hệ thống GreenSmart",
                "Phạm vi: Đồ án Quản lý Siêu thị Điện máy GreenSmart (Nhóm 12 · IUH).",
                "1. Kiến trúc 3 tầng (GUI – BUS – DAO) kết nối Microsoft SQL Server, phân quyền rõ giữa Quản lý (ADMIN) và Nhân viên bán hàng (BAN_HANG).",
                "2. Quản lý xuyên suốt: Sản phẩm & Serial/IMEI, Nhập kho CSV, Bán hàng POS & VietQR, In bill nhiệt 80mm/58mm, Khách hàng tích điểm, Đổi trả 14 ngày, Ca trực kiểm tiền mặt và Báo cáo.");
    }

    private String khongDau(String text) {
        if (text == null || text.isEmpty()) return "";
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd');
    }

    private void locChuDe() {
        dangLoc = true;
        try {
            String chon = danhMuc.getSelectedValue();
            String tuKhoa = khongDau(tim.getText().trim());
            model.clear();
            for (String[] muc : huongDan) {
                if (khongDau(muc[0] + " " + muc[1]).contains(tuKhoa)) {
                    model.addElement(muc[0]);
                }
            }
            lblSoMuc.setText(model.size() + " / " + huongDan.size() + " chủ đề");
            if (!model.isEmpty()) {
                if (chon != null && model.contains(chon)) {
                    danhMuc.setSelectedValue(chon, true);
                } else {
                    danhMuc.setSelectedIndex(0);
                }
            }
        } finally {
            dangLoc = false;
        }
        hienChuDe();
    }

    private String timHuongDan(String ten) {
        for (String[] muc : huongDan) {
            if (ten.equals(muc[0])) return muc[1];
        }
        return "";
    }

    private void hienChuDe() {
        String ten = danhMuc.getSelectedValue();
        lblChuDe.setText(ten == null ? "Không tìm thấy hướng dẫn phù hợp" : ten);
        noiDung.setText(
                ten == null
                        ? "Không có chủ đề khớp với từ khóa vừa nhập.\n\nThử tìm với từ ngắn hơn như: ca, bill, QR, mã vạch, trả góp, Serial, CSV hoặc bấm 'Bỏ lọc' để xem lại toàn bộ."
                        : timHuongDan(ten));
        noiDung.setCaretPosition(0);
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        locChuDe();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        locChuDe();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        locChuDe();
    }
}
