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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Hướng dẫn thao tác; chỉ đọc nội dung, không truy cập hoặc thay đổi dữ liệu. */
public class TroGiup_GUI extends JPanel implements DocumentListener {
    private static final long serialVersionUID = 1L;
    private static final Color PRIMARY = GiaoDien.PRIMARY,
            SURFACE = GiaoDien.SURFACE,
            TEXT = GiaoDien.TEXT,
            MUTED = GiaoDien.MUTED;

    private final List<String[]> huongDan = new ArrayList<>();
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> danhMuc = new JList<>(model);
    private final JTextField tim = new JTextField(18);
    private final JButton btnBoLoc = GiaoDien.nut("Bỏ lọc");
    private final JLabel lblSoMuc = new JLabel(), lblChuDe = new JLabel();
    private final JTextArea noiDung = new JTextArea();
    private boolean dangLoc;

    public TroGiup_GUI(TaiKhoan tk) {
        boolean quanLy = tk != null && "ADMIN".equals(tk.getQuyen());
        taoHuongDan(quanLy);
        GiaoDien.boCuc(this);

        JPanel dau =
                GiaoDien.doc(
                        GiaoDien.ghiChu(
                                "Chọn công việc bên trái để xem từng bước. Bạn đang xem hướng dẫn cho "
                                        + (quanLy ? "Quản lý (ADMIN)." : "Nhân viên bán hàng (BAN_HANG).")));
        add(dau, BorderLayout.NORTH);

        tim.setToolTipText(
                "Tìm theo nội dung, ví dụ: bill, mệnh giá, mã vạch, trả góp, CSV, Serial, Jasper. Có thể gõ không dấu.");
        JPanel timKiem = new JPanel(new BorderLayout(6, 6));
        timKiem.setOpaque(false);
        timKiem.add(new JLabel("Tìm hướng dẫn"), BorderLayout.NORTH);
        timKiem.add(tim, BorderLayout.CENTER);
        timKiem.add(btnBoLoc, BorderLayout.EAST);
        danhMuc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhMuc.setFixedCellHeight(40);
        danhMuc.setVisibleRowCount(10);
        JPanel trai = new JPanel(new BorderLayout(0, 10));
        trai.setBackground(SURFACE);
        trai.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        trai.add(timKiem, BorderLayout.NORTH);
        trai.add(GiaoDien.cuon(danhMuc), BorderLayout.CENTER);
        trai.add(lblSoMuc, BorderLayout.SOUTH);
        trai.setMinimumSize(new Dimension(280, 200));

        noiDung.setEditable(false);
        noiDung.setLineWrap(true);
        noiDung.setWrapStyleWord(true);
        noiDung.setMargin(new Insets(12, 0, 12, 10));
        JScrollPane cuon = new JScrollPane(noiDung);
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        JPanel phai = new JPanel(new BorderLayout(0, 8));
        phai.setBackground(SURFACE);
        phai.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 18));
        phai.add(lblChuDe, BorderLayout.NORTH);
        phai.add(cuon, BorderLayout.CENTER);
        phai.add(
                GiaoDien.ghiChu(
                        "Ctrl+F: tìm hướng dẫn · F1: mở Trợ giúp · Shift+F1: bảng phím tắt"),
                BorderLayout.SOUTH);
        phai.setMinimumSize(new Dimension(380, 200));

        JSplitPane chia = GiaoDien.tach(JSplitPane.HORIZONTAL_SPLIT, trai, phai, 0.32);
        add(chia, BorderLayout.CENTER);
        GiaoDien.trangTri(this);
        lblChuDe.setFont(GiaoDien.phong(Font.BOLD, 21));
        lblChuDe.setForeground(PRIMARY);
        lblSoMuc.setForeground(MUTED);
        noiDung.setFont(GiaoDien.phong(Font.PLAIN, 15));
        noiDung.setBackground(SURFACE);
        noiDung.setForeground(TEXT);
        danhMuc.setFont(GiaoDien.phong(Font.PLAIN, 14));
        danhMuc.setSelectionBackground(PRIMARY);
        danhMuc.setSelectionForeground(Color.WHITE);
        danhMuc.setBackground(SURFACE);
        danhMuc.setForeground(TEXT);
        tim.getAccessibleContext().setAccessibleName("Tìm hướng dẫn sử dụng");
        danhMuc.getAccessibleContext().setAccessibleName("Danh mục công việc");
        noiDung.getAccessibleContext().setAccessibleName("Các bước thao tác");

        tim.getDocument().addDocumentListener(this);
        btnBoLoc.addActionListener(
                e -> {
                    tim.setText("");
                    locChuDe();
                    tim.requestFocusInWindow();
                });
        danhMuc.addListSelectionListener(
                e -> {
                    if (!dangLoc && !e.getValueIsAdjusting()) hienChuDe();
                });
        GiaoDien.phimTat(
                this,
                "ctrl F",
                () -> {
                    tim.requestFocusInWindow();
                    tim.selectAll();
                });
        locChuDe();
    }

    private void them(String ten, String... dong) {
        huongDan.add(new String[] {ten, String.join("\n\n", dong)});
    }

    private void taoHuongDan(boolean quanLy) {
        String nhanBanHang = quanLy ? "[Nghiệp vụ Bán hàng] " : "";

        them(
                "Bắt đầu sử dụng & Đăng nhập theo ca",
                "MỞ Ở ĐÂU: Màn hình Đăng nhập → tự động kiểm tra ca trực → Dashboard.",
                "1. Đăng nhập bằng tài khoản được cấp. Nếu tài khoản đánh dấu Lần đầu đăng nhập, hệ thống yêu cầu đổi mật khẩu ngay trước khi vào làm việc.",
                "2. Với Nhân viên bán hàng (BAN_HANG): ngay khi đăng nhập, hệ thống tự tra ca được phân công hôm nay. Nếu có ca Chưa mở giữ két, bảng Kiểm đếm 9 mệnh giá VND hiện ra để nhận bàn giao quỹ đầu ca ngay lập tức.",
                quanLy
                        ? "3. Với Quản lý (ADMIN): menu bên trái tách biệt các chức năng quản trị hàng hóa, khuyến mãi xả tồn, duyệt nhập/đổi trả, phân công ca, nhân sự và báo cáo (Quản lý không đứng bán POS trực tiếp)."
                        : "3. Trên thanh tiêu đề trên cùng luôn hiển thị Ca trực & Quầy hiện tại của bạn. Trên Dashboard nhân viên, theo dõi ngay Tiền mặt thực tế trong két ca, đơn nháp chờ thu và đổi trả chờ hoàn.",
                "4. Mọi ô nhập ngày trên toàn hệ thống dùng định dạng chuẩn Việt Nam dd/MM/yyyy. Nhấn F1 bất kỳ lúc nào để mở Trợ giúp hoặc Shift+F1 để xem nhanh bảng phím tắt theo vai trò.");

        them(
                nhanBanHang + "Mở ca & Kiểm đếm 9 mệnh giá VND",
                "MỞ Ở ĐÂU: Tự động lúc đăng nhập hoặc tại menu Ca hiện tại (Ctrl+8).",
                "1. Hệ thống sử dụng bảng đếm tiền mặt 9 mệnh giá chuẩn Việt Nam: 500,000đ · 200,000đ · 100,000đ · 50,000đ · 20,000đ · 10,000đ · 5,000đ · 2,000đ · 1,000đ.",
                "2. Nhập số tờ thực tế của từng mệnh giá; ứng dụng tự nhân thành tiền và cộng Tổng quỹ đầu ca chính xác tuyệt đối, tránh gõ nhầm số 0.",
                "3. Mỗi quầy thu ngân (QUAY_01, QUAY_02...) tại một thời điểm chỉ có 1 ca Đang mở giữ két.",
                "4. KẾT CA CUỐI NGÀY: Vào Ca hiện tại (Ctrl+8), nhập số tờ 9 mệnh giá thực đếm cuối ca. Hệ thống tự đối chiếu Quỹ lý thuyết (= Đầu ca + Thu tiền mặt − Hoàn tiền mặt, không cộng chuyển khoản QR). Nếu lệch phải nhập Lý do giải trình. Sau khi xác nhận kết ca, ứng dụng tự động ghi nhật ký và đăng xuất an toàn.");

        them(
                nhanBanHang + "Bán hàng POS: Quét mã vạch & Đề xuất bán chạy",
                "MỞ Ở ĐÂU: Menu Bán hàng POS (Ctrl+1). Cần có ca trực đang mở.",
                "1. Đặt con trỏ tại ô Quét mã vạch sản phẩm (F2), quét mã vạch sản phẩm hoặc nhập mã rồi nhấn Enter.",
                "2. Với điện máy lớn quản lý theo Serial (Tivi, Tủ lạnh, Máy giặt, Điều hòa): hộp thoại chọn Serial Trong kho sẽ bật lên (hoặc quét thẳng Serial máy để gắn ngay vào giỏ và chặn trùng Serial). Với gia dụng quản lý theo số lượng, nút Đổi Serial tự ẩn cho gọn.",
                "3. Khu vực bên dưới giỏ hàng hiển thị lưới Sản phẩm bán chạy (bấm 1 chạm để thêm nhanh vào giỏ) và nút 'Tra cứu tư vấn' để mở nhanh màn tư vấn sâu.",
                "4. Ở cột phải, chọn khách hàng (hoặc để Khách vãng lai), chọn 1 Chương trình khuyến mãi cấp đơn (mặc định tự chọn mã ưu đãi lời nhất, tự thêm dòng [Quà tặng KM] 0đ nếu là chương trình Mua tặng) và nhập Điểm tích lũy sử dụng nếu có.",
                "5. Bấm Lưu đơn nháp · F8 (giữ chỗ Serial cho đơn nháp) hoặc Thanh toán · F9 để thu tiền và in bill nhiệt / xuất hóa đơn PDF.");

        them(
                "Tra cứu & Tư vấn bán hàng nâng cao",
                "MỞ Ở ĐÂU: Menu Tra cứu tư vấn · phím tắt Ctrl+F2 (hoặc nút 'Tra cứu tư vấn' từ POS).",
                "1. BỘ LỌC ĐA TIÊU CHÍ & THÔNG SỐ SÂU: Kết hợp đồng thời Từ khóa (Tên / Mã vạch), Loại hàng, Thương hiệu, Xuất xứ, Tầm giá nhanh (< 2 triệu, 2–7 triệu, 7–15 triệu, > 15 triệu), Bảo hành tối thiểu, và Ô lọc Thông số kỹ thuật (gõ nhiều từ như 'Inverter 4K' để lọc máy có đủ mọi thông số đó).",
                "2. ƯU TIÊN ĐẨY TỒN KHO & XEM SERIAL SẴN: Sắp xếp theo Ưu tiên đẩy tồn kho để tư vấn các lô hàng tồn lâu ngày trước. Khi chọn máy có quản lý Serial, ô Serial sẵn hiện ngay danh sách đang Trong kho (ưu tiên FIFO) và bấm '+ Đưa vào giỏ POS' để chuyển thẳng sang giỏ bán hàng.",
                "3. TAB 1 — TÍNH GIÁ THỰC TRẢ (GIÁ LĂN BÁNH): Chọn số lượng + nhập SĐT khách (tự tra số dư điểm) + chọn khuyến mãi → báo ngay cho khách Tổng thực trả cuối cùng sau VAT 10%, Tổng tiết kiệm và Quà tặng kèm.",
                "4. TAB 2 — BẢNG TÍNH TRẢ GÓP THAM KHẢO: Chọn % trả trước (0%–50%), kỳ hạn (3–12 tháng) và gói lãi suất (0%, 1.29%, 1.59%/tháng) → báo ngay Số tiền trả trước hôm nay, Khoản vay lại, Góp mỗi tháng và Chênh lệch so với mua thẳng.",
                "5. TAB 3 — SO SÁNH SONG SONG 2–3 SẢN PHẨM: Bấm 'Ghim vào bảng so sánh' cho 2–3 mẫu khách đang phân vân để đối chiếu cạnh nhau toàn bộ giá, ưu đãi, bảo hành, thông số và đọc dòng kết luận gợi ý tự động.");

        them(
                nhanBanHang + "Thanh toán Tiền mặt, Chuyển khoản QR & In bill nhiệt",
                "MỞ Ở ĐÂU: Bán hàng POS → Thanh toán · F9 (hoặc in lại tại Hóa đơn · Ctrl+2).",
                "1. TIỀN MẶT: Chọn Tiền mặt, nhập Tiền khách đưa (hoặc bấm Đúng số tiền), kiểm tra tiền thừa trả khách rồi bấm Thanh toán & in hóa đơn. Tiền mặt thu được tự cộng vào Quỹ tiền mặt trong két của ca đang mở.",
                "2. CHUYỂN KHOẢN QR: Chọn Chuyển khoản QR, bấm Hiện QR (F2) để tạo mã VietQR đúng số tiền và nội dung mã hóa đơn. Kiểm tra tiền đã thực sự vào tài khoản ngân hàng cửa hàng rồi mới bấm xác nhận. Tiền QR được ghi nhận doanh thu nhưng KHÔNG cộng vào tiền mặt trong két.",
                "3. IN BILL NHIỆT K80 (80mm) / K58 (58mm) TỰ ĐỘNG: Tick 'Tự động in ra máy in bill ngay sau khi thanh toán', chọn khổ giấy (80mm hoặc 58mm) và chọn máy in bill kết nối Windows. Nếu chưa cắm máy in vật lý, hệ thống tự lưu và mở bản xem trước PDF bill nhiệt qua JasperReports.",
                "4. XUẤT PDF A4 & IN LẠI: Tại menu Hóa đơn (Ctrl+2), dùng nút 'Xuất PDF A4' hoặc 'In bill nhiệt 80mm' bất kỳ lúc nào. File PDF lưu mặc định tại D:\\HoaDonGreenSmart (hoặc thư mục HoaDonGreenSmart trong thư mục người dùng nếu máy không có ổ D:).");

        them(
                "Khách hàng, Điểm tích lũy & Bảo hành",
                "MỞ Ở ĐÂU: Menu Khách hàng (Ctrl+4) và menu Hóa đơn (Ctrl+2).",
                "1. Quản lý hồ sơ khách hàng theo số điện thoại duy nhất (10 chữ số, bắt đầu bằng 0); hỗ trợ lọc tự động tức thì khi gõ từ khóa hoặc khoảng điểm. Mỗi 100,000đ thanh toán thành công tích lũy 1 điểm; 1 điểm quy đổi 1,000đ (dùng tối đa 50% giá trị đơn sau khuyến mãi trước VAT). Điểm chỉ đổi tự động qua giao dịch, không sửa tay.",
                "2. LỊCH SỬ MUA & BẢO HÀNH THEO SERIAL: Trong Khách hàng bấm 'Lịch sử mua' (Ctrl+H) hoặc vào Hóa đơn (Ctrl+2), gõ Mã hóa đơn, SĐT khách hoặc quét trực tiếp Số Serial/IMEI để tìm đúng hóa đơn gốc, xem hạn bảo hành và in lại chứng từ.");

        them(
                "Nhập kho Serial tạm & File CSV mẫu",
                "MỞ Ở ĐÂU: Menu Phiếu nhập hàng (Ctrl+6).",
                "1. NHẬP TỪNG DÒNG & SERIAL TẠM: Khi thêm sản phẩm có quản lý Serial, nhập hoặc quét đủ danh sách mã Serial thực nhận khớp đúng số lượng nhập.",
                "2. NHẬP NHANH TỪ FILE CSV MẪU: Bấm 'Tải mẫu CSV' để lấy file mẫu chuẩn (MaSanPham,MaVach,SoLuong,DonGiaNhap,DanhSachSerial), điền lô hàng từ nhà cung cấp rồi bấm 'Nhập từ file CSV' để nạp tự động toàn bộ dòng hàng và Serial vào phiếu.",
                "3. LƯU & CHỜ DUYỆT: Nhân viên bấm Lưu chờ duyệt. Chỉ khi Quản lý kiểm tra và bấm 'Duyệt hàng thực nhận', tồn kho mới tăng lên và các mã Serial chính thức vào kho ở trạng thái Trong kho.");

        them(
                "Đổi trả theo Serial & Thu hồi quà tặng (Hạn 07 ngày)",
                "MỞ Ở ĐÂU: Menu Đổi trả (Ctrl+3).",
                "1. THỜI HẠN & LẬP PHIẾU THEO SERIAL HÓA ĐƠN GỐC: Áp dụng cho hóa đơn đã thanh toán còn trong hạn đổi trả (mặc định 07 ngày tính từ ngày lập, khớp thông tin in trên hóa đơn A4 & bill nhiệt 80mm). Nhân viên bấm Phiếu mới, nhập mã hóa đơn và bấm Lấy sản phẩm; với hàng quản lý Serial, tick chọn hoặc quét đúng mã Serial khách mang trả thuộc hóa đơn gốc.",
                "2. PHÂN LOẠI TÌNH TRẠNG HÀNG TRẢ: Chọn rõ Nguyên vẹn hoặc Lỗi kèm mô tả thực tế. Có thể tách dòng cùng 1 mã sản phẩm trên cùng phiếu (ví dụ 1 máy Nguyên vẹn + 1 máy Lỗi).",
                "3. RÀNG BUỘC QUÀ TẶNG MUA TẶNG: Nếu hóa đơn gốc áp dụng khuyến mãi Mua tặng và sau khi trả hàng phần mua giữ lại không còn đủ điều kiện nhận quà, bắt buộc bấm '+ Thu hồi quà tặng KM' (mặc định chọn Nguyên vẹn; nếu quà bị hư hỏng vẫn có thể chuyển sang Lỗi sau khi xác nhận cảnh báo).",
                "4. DUYỆT & HOÀN TẤT: Quản lý kiểm tra chi tiết ở Tab 2 và bấm Duyệt / Từ chối. Sau khi Quản lý Đã duyệt, nhân viên mở ca bấm 'Hoàn tất trả hàng': trong cùng 1 giao dịch SQL, hàng Nguyên vẹn cộng lại tồn bán & trả Serial về Trong kho; hàng Lỗi giữ nguyên tồn bán & chuyển Serial sang Lỗi đổi trả; quỹ tiền mặt ca, điểm khách và Nhật ký hệ thống cập nhật đồng bộ.");

        them(
                "Đổi mật khẩu, Đăng xuất & Phím tắt",
                "MỞ Ở ĐÂU: Cuối thanh menu bên trái · Shift+F1 xem bảng phím tắt.",
                "1. ĐỔI MẬT KHẨU (Ctrl+Shift+P): Nhập mật khẩu hiện tại, mật khẩu mới (6–128 ký tự, khác mật khẩu cũ) và xác nhận.",
                "2. PHÍM TẮT NHÂN VIÊN (BAN_HANG): Alt+Home Dashboard · Ctrl+8 Ca hiện tại · Ctrl+1 Bán hàng POS · Ctrl+F2 Tra cứu tư vấn · Ctrl+2 Hóa đơn · Ctrl+4 Khách hàng · Ctrl+3 Đổi trả · Ctrl+6 Phiếu nhập · Alt+L Lịch sử ca & Log.",
                quanLy
                        ? "3. PHÍM TẮT QUẢN LÝ (ADMIN): Alt+Home Dashboard · Ctrl+5 Sản phẩm · Ctrl+6 Phiếu nhập · Ctrl+3 Đổi trả · Ctrl+7 Khuyến mãi · Ctrl+F2 Tra cứu tư vấn · Ctrl+8 Phân công ca · Ctrl+9 Danh mục ca · Alt+L Lịch sử ca & Log · Ctrl+0 Nhân viên/tài khoản · Ctrl+B Báo cáo · Ctrl+G Sao lưu/thiết lập."
                        : "3. TRONG POS & DANH MỤC: F2 ô quét mã vạch · F8 lưu đơn nháp · F9 thanh toán · Ctrl+N tạo mới · Ctrl+S lưu · Ctrl+D xóa · Ctrl+H lịch sử khách.",
                "4. PHÍM CHUNG: F1 mở Trợ giúp · Shift+F1 bảng phím tắt · F5 tải lại dữ liệu · Ctrl+F tìm kiếm · Ctrl+L đăng xuất.");

        them(
                "Khi gặp vướng mắc thường gặp",
                "QUÉT SERIAL BÁO KHÔNG KHẢ DỤNG: Kiểm tra Serial đó đã bán, thuộc hóa đơn khác hoặc đang giữ trong một đơn nháp Chưa thanh toán (vào Hóa đơn → lọc Chưa thanh toán để thu tiếp hoặc hủy đơn nháp giải phóng Serial).",
                "BÁO QUẦY ĐANG CÓ CA MỞ CỦA NGƯỜI KHÁC: Mỗi quầy chỉ 1 nhân viên giữ két cùng lúc; kiểm tra lại quầy được phân công hoặc nhờ nhân viên ca trước kết ca bàn giao két.",
                "KHÔNG LƯU ĐƯỢC ĐỔI TRẢ ĐƠN MUA TẶNG HOẶC QUÁ HẠN: Kiểm tra hóa đơn còn trong hạn đổi trả 07 ngày; nếu đơn có khuyến mãi Mua tặng mất điều kiện, bấm nút '+ Thu hồi quà tặng KM' để thu hồi quà kèm theo.",
                "NHẬP NGÀY BÁO LỖI: Nhập đúng định dạng dd/MM/yyyy (ví dụ: 05/12/2026) và đảm bảo ngày tồn tại hợp lệ trên lịch.",
                "KHÔNG HIỆN QR HOẶC LỖI XUẤT PDF: Kiểm tra kết nối mạng và cấu hình BIN ngân hàng ở Sao lưu / thiết lập; đóng file PDF cũ nếu đang mở để hệ thống ghi đè file mới.");

        if (!quanLy) return;

        them(
                "Quản lý sản phẩm, Serial & In tem mã vạch",
                "MỞ Ở ĐÂU: Menu Sản phẩm (Ctrl+5). Dành cho Quản lý.",
                "1. Thêm / sửa sản phẩm với Mã vạch tiêu chuẩn, chế độ Quản lý theo Serial (bật cho Tivi, Tủ lạnh, Máy giặt, Điều hòa) hoặc Quản lý theo số lượng (gia dụng nhỏ).",
                "2. Chọn sản phẩm và bấm 'Xem Serial từng máy' để tra cứu toàn bộ Serial theo trạng thái (Trong kho, Giữ đơn nháp, Đã bán, Lỗi đổi trả) cùng tuổi tồn từng máy.",
                "3. Bấm 'Xuất PDF Tem Mã vạch Demo' để tạo bảng tem giá & mã vạch Code128B qua JasperReports phục vụ dán kệ và kiểm thử đầu đọc mã vạch.");

        them(
                "Khuyến mãi xả tồn (Giảm %, Giảm tiền, Mua tặng)",
                "MỞ Ở ĐÂU: Menu Khuyến mãi (Ctrl+7) hoặc nút '4. Xả tồn / Khuyến mãi' từ Dashboard quản lý.",
                "1. Hỗ trợ 3 loại hình khuyến mãi thực tế: Giảm theo % (có trần giảm tối đa), Giảm tiền trực tiếp, và Mua sản phẩm tặng sản phẩm (MUA_TANG).",
                "2. Thiết lập Mục tiêu chiến dịch (ví dụ Giải phóng hàng tồn kho lâu ngày), Đơn tối thiểu và tick chọn danh sách sản phẩm áp dụng (hoặc để trống nếu áp dụng toàn cửa hàng).",
                "3. Mỗi hóa đơn áp dụng tối đa 1 chương trình khuyến mãi cấp đơn để kiểm soát biên lợi nhuận chặt chẽ.");

        them(
                "Duyệt nhập hàng & Duyệt đổi trả",
                "MỞ Ở ĐÂU: Dashboard quản lý (bảng Phiếu cần duyệt) hoặc menu Phiếu nhập hàng (Ctrl+6) / Đổi trả (Ctrl+3).",
                "1. DUYỆT NHẬP KHO: Mở chi tiết phiếu Chờ duyệt, bấm 'Xem Serial dòng chọn' để kiểm tra danh sách Serial thực nhận và giá nhập, sau đó bấm 'Duyệt hàng thực nhận' (hoặc Từ chối kèm lý do).",
                "2. DUYỆT ĐỔI TRẢ: Mở Tab 2 Chi tiết phiếu Chờ duyệt, kiểm tra mã hóa đơn gốc, mã Serial khách trả, phân loại Nguyên vẹn / Lỗi, tổng tiền hoàn dự kiến và dòng thu hồi quà tặng (nếu có), sau đó bấm Duyệt phiếu hoặc Từ chối.");

        them(
                "Báo cáo quản trị & Xuất PDF (JasperReports)",
                "MỞ Ở ĐÂU: Menu Báo cáo (Ctrl+B). Dành cho Quản lý.",
                "1. CHỌN KỲ & BỘ LỌC ĐA CHIỀU: Chọn nhanh kỳ (30 ngày, Hôm nay, 7 ngày, Tháng này, Năm nay hoặc Tùy chọn ngày theo định dạng dd/MM/yyyy), kết hợp lọc Loại hàng và Thương hiệu.",
                "2. 5 CHỈ SỐ KPI & BIỂU ĐỒ TRỰC QUAN: Theo dõi Doanh thu thuần, Lợi nhuận gộp ước tính, Tổng hóa đơn, Giá trị hoàn trả, và biểu đồ doanh thu / cơ cấu ngành hàng kèm Gợi ý điều hành xả tồn thông minh.",
                "3. XUẤT CHỨNG TỪ: Nhấn Ctrl+P (Xuất PDF JasperReports) để in báo cáo quản trị chuẩn khổ A4 hoặc Ctrl+E để xuất dữ liệu CSV phân tích trên Excel.");

        them(
                "Danh mục ca làm việc (Ctrl+9)",
                "MỞ Ở ĐÂU: Menu Danh mục ca (Ctrl+9). Dành cho Quản lý.",
                "1. Khai báo và cập nhật các khung giờ ca cố định của siêu thị (ví dụ: CA01 Ca sáng 08:00–12:00, CA02 Ca chiều 12:00–17:00, CA03 Ca tối 17:00–21:30).",
                "2. Giờ kết thúc phải lớn hơn giờ bắt đầu; danh mục ca sau khi khai báo được dùng trực tiếp trong màn Phân công ca (Ctrl+8).");

        them(
                "Dashboard quản lý, Phân công ca & Nhật ký Log",
                "MỞ Ở ĐÂU: Dashboard (Alt+Home), Phân công ca (Ctrl+8) và Lịch sử ca & Log (Alt+L).",
                "1. TIỀN MẶT TRONG KÉT THỜI GIAN THỰC: Thẻ đầu tiên trên Dashboard hiển thị tổng tiền mặt thực có tại các quầy đang mở; bấm 'Xem quầy' để đối chiếu từng quầy ngay lập tức.",
                "2. PHÂN TÍCH TUỔI TỒN & DOI: Chuyển đổi linh hoạt giữa Hàng tồn lâu cần đẩy, Top bán chạy, Tồn thấp sắp hết và bấm 'Tạo KM xả tồn' ngay trên mặt hàng chậm luân chuyển.",
                "3. PHÂN CÔNG CA & CƯỠNG CHẾ ĐÓNG CA: Phân công nhân viên theo ngày và ca trực. Trong Lịch sử ca & Log (Alt+L), Quản lý đối chiếu chi tiết tờ mệnh giá đầu ca / cuối ca, đóng cưỡng chế ca treo nếu nhân viên quên kết ca và tra cứu toàn bộ nhật ký thao tác hệ thống.");

        them(
                "Nhân viên, Sao lưu CSDL & Thiết lập VietQR",
                "MỞ Ở ĐÂU: Nhân viên / tài khoản (Ctrl+0) và Sao lưu / thiết lập (Ctrl+G).",
                "1. NHÂN VIÊN & CẤP LẠI MẬT KHẨU TẠM (Ctrl+R): Tạo mới hoặc cập nhật hồ sơ nhân viên kèm tài khoản đăng nhập (tài khoản mới mặc định yêu cầu đổi mật khẩu ở lần đầu). Khi nhân viên quên mật khẩu, Quản lý chọn tài khoản và bấm 'Cấp lại MK tạm' (Ctrl+R) để cấp mật khẩu tạm thời và bật cờ bắt đổi ở lần đăng nhập kế tiếp.",
                "2. SAO LƯU CSDL & VIETQR: Thiết lập đường dẫn sao lưu .bak trên máy chủ SQL Server và cấu hình mã BIN ngân hàng, số tài khoản, tên chủ tài khoản cho tính năng tạo mã VietQR tại quầy.",
                "3. THỜI HẠN ĐỔI TRẢ (returns.days): Mặc định hệ thống áp dụng 07 ngày khớp hóa đơn A4 & bill nhiệt; khi cần thay đổi chính sách dài hơn, chỉnh khóa returns.days trong tệp cấu hình config.properties.");

        them(
                "Giới thiệu kiến trúc hệ thống GreenSmart",
                "PHẠM VI: Hệ thống Quản lý Siêu thị Điện máy GreenSmart (Nhóm 12 · Phát triển ứng dụng).",
                "1. KIẾN TRÚC 3 TẦNG (3-TIER): Tách biệt rạch ròi tầng Giao diện (src/gui/), tầng Nghiệp vụ (src/bus/), tầng Truy xuất dữ liệu & Giao dịch SQL (src/dao/) cùng tầng Thực thể (src/entity/) và Tiện ích dùng chung (src/until/).",
                "2. CƠ SỞ DỮ LIỆU CHUẨN HÓA 3NF: Gồm 16 bảng trên SQL Server quản lý đồng bộ Nhân sự – Ca trực – Két tiền 9 mệnh giá – Nhật ký hệ thống – Kho sản phẩm & Serial/IMEI – Nhập hàng – Bán hàng POS – Khuyến mãi xả tồn – Khách hàng tích điểm – Đổi trả theo Serial.",
                "3. BÁO CÁO & IN ẤN: Sử dụng JasperReports 6.20.0 với 5 mẫu biểu chuẩn hóa (Hóa đơn A4, Bill nhiệt K80 80mm, Bill nhiệt K58 58mm, Bảng tem mã vạch Code128B, Báo cáo quản trị A4) và VietQR thanh toán chuyển khoản.");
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
                if (khongDau(muc[0] + " " + muc[1]).contains(tuKhoa)) model.addElement(muc[0]);
            }
            lblSoMuc.setText(model.size() + " / " + huongDan.size() + " chủ đề");
            if (!model.isEmpty()) {
                if (chon != null && model.contains(chon)) danhMuc.setSelectedValue(chon, true);
                else danhMuc.setSelectedIndex(0);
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
        lblChuDe.setText(ten == null ? "Chưa tìm thấy hướng dẫn" : ten);
        noiDung.setText(
                ten == null
                        ? "Thử từ khóa ngắn hơn như: ca, bill, QR, mã vạch, trả góp, Serial, Jasper.\n\nBấm Bỏ lọc để xem toàn bộ hướng dẫn phù hợp vai trò của bạn."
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
