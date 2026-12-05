# GreenSmart – Hệ thống quản lý siêu thị điện máy (Nhóm 12)

Java Swing, JDBC, JasperReports 6.20.0 + OpenPDF (LGPL mã nguồn mở miễn phí thương mại) và Microsoft SQL Server (`sqljdbc42.jar`); project Eclipse chuẩn 3-Tier của **Nhóm 12**.

## Tổng quan bản nâng cấp sau thuyết trình lần 1

- **Chuẩn hóa CSDL lên 16 bảng (`database/GreenSmart_sql.sql`):**
  - Phân biệt rõ **hàng quản lý theo Serial/IMEI từng máy** (`SanPham.QuanLySerial = 1` + bảng `SanPhamSerial`) và **hàng quản lý theo số lượng** (`QuanLySerial = 0`); mỗi sản phẩm có `MaVach` (EAN-13 / Code128) riêng.
  - Khuyến mãi xuất phát từ **mục tiêu giải phóng hàng tồn kho** (`MucTieu`, `LoaiKhuyenMai` gồm `GIAM_PHAN_TRAM`, `GIAM_TIEN`, `MUA_TANG`) gắn với bảng `KhuyenMai_SanPham`; mỗi `HoaDon` chỉ áp dụng tối đa **1 chương trình khuyến mãi** (không cộng dồn).
  - Kiểm soát ca làm việc theo Quầy (`MaQuay`), kiểm đếm chi tiết **số tờ 9 mệnh giá tiền VNĐ** (`MenhGiaDauCa`, `MenhGiaCuoiCa`), và ghi nhận nhật ký vào/ra (`NhatKyHeThong`).
- **Kiến trúc chuẩn 3-Tier (`GUI` ↔ `BUS` ↔ `DAO` ↔ `SQL Server` — 77 file Java trong `src/`):**
  - **`src/gui/` (Presentation Layer – 22 file):** Hiển thị giao diện người dùng, chỉ gọi sang tầng `bus`, tuyệt đối không gọi trực tiếp `dao` hay SQL.
  - **`src/bus/` (Business Logic Layer – 18 file):** Kiểm tra toàn bộ ràng buộc nghiệp vụ, phân quyền, kiểm đếm 9 mệnh giá tiền, kiểm tra file CSV nhập kho, công thức tuổi tồn `DOI`, khóa 1 khuyến mãi/đơn, kiểm tra Serial đổi trả trước khi chuyển xuống `dao`.
  - **`src/dao/` (Data Access Layer – 18 file):** Thực thi câu lệnh SQL `PreparedStatement` và quản lý giao dịch `TRANSACTION_SERIALIZABLE` với SQL Server (`66` sản phẩm / `11` ngành hàng chuẩn Điện Máy Xanh).
  - **Đăng nhập & Ca làm việc:** Chặn ngay ngoài `DangNhap_GUI` nếu nhân viên `BAN_HANG` hôm nay không có ca làm việc (chỉ `ADMIN` vào tự do); buộc đổi mật khẩu lần đầu (`LanDauDangNhap = 1`); tách riêng 3 màn `CaHienTai_GUI`, `PhanCongCa_GUI`, `LichSuCaVaLog_GUI`.
  - **Bán hàng POS (`BanHang_GUI`):** Bỏ lưới danh mục hình ảnh; bán bằng **Quét mã vạch / Serial (`Enter`)** kết hợp khung **Đề xuất tự động sản phẩm bán chạy** bấm 1 chạm; sinh **VietQR khóa cứng số tiền**; hóa đơn PDF (`D:\HoaDonGreenSmart`) in kèm `Serial/IMEI`.
  - **2 màn Tra cứu chuyên biệt:** `TraCuuKhachHang_GUI` (Kiosk khách quét mã xem giá gốc, khuyến mãi, quà tặng, giá cuối; ẩn 100% giá nhập) và `TraCuuTuVan_GUI` (nhân viên lọc đồng thời đa tiêu chí + 3 bộ tính toán: *Giá lăn bánh*, *Trả góp tham khảo*, *So sánh 2–3 máy* + đẩy sang POS).
  - **Kho & Sản phẩm:** Xem danh sách Serial từng máy, xuất **PDF Tem Mã vạch vector Code128B** (`BangMaVach_Demo.pdf`) để quét demo trực tiếp, nhập hàng bằng **file CSV mẫu cố định** có kiểm tra lỗi dòng/trùng Serial trước khi nạp, đổi trả kiểm tra đúng Serial hóa đơn gốc và thu hồi quà tặng `MUA_TANG` khi mất điều kiện.
  - **2 Dashboard (`DashboardQuanLy_GUI` & `DashboardNhanVien_GUI`):** Bộ chọn kỳ thời gian rõ ràng, thẻ **Tiền mặt trong két hiện tại** (tách bạch với QR), thanh **Quy trình vận hành**, và công thức phân tích **Tuổi tồn kho & Vòng quay DOI** đưa sản phẩm dẫn đầu mỗi Loại hàng / Thương hiệu lên đầu.

## Phân công độc lập 4 thành viên Nhóm 12 (77 file Java & 16 bảng SQL)

| Thành viên | MSSV | Cụm chức năng & File phụ trách |
|---|---|---|
| **Huỳnh Vũ Trường** | `24689181` | `BanHang_GUI`, `ThanhToan_GUI`, `HoaDon_GUI`, `ChuongTrinhKhuyenMai_GUI`, `DashboardNhanVien_GUI`, `InHoaDon`, Entity + BUS + DAO của `HoaDon`, `ChiTietHoaDon`, `ChuongTrinhKhuyenMai` (+ `KhuyenMai_SanPham`). |
| **Huỳnh Thái Trọng** | `24700991` | `main.App`, `DangNhap_GUI`, `MainFrame`, `NhanVien_GUI`, `CaLamViec_GUI`, `PhanCongCa_GUI`, `CaHienTai_GUI`, `LichSuCaVaLog_GUI`, Entity + BUS + DAO của `NhanVien`, `TaiKhoan`, `CaLamViec`, `PhanCongCa`, `NhatKyHeThong`. |
| **Đào Tấn Tuyên** | `24696741` | `TraCuuKhachHang_GUI`, `TraCuuTuVan_GUI`, `KhachHang_GUI`, `PhieuDoiTra_GUI`, `TroGiup_GUI`, `GiaoDien`, Entity + BUS + DAO của `KhachHang`, `PhieuDoiTra`, `ChiTietDoiTra`. |
| **Võ Văn Tuấn** | `24694721` | `ConnectDB`, `SanPham_GUI`, `PhieuNhapHang_GUI`, `DashboardQuanLy_GUI`, `BaoCao_GUI`, `SaoLuu_GUI`, Entity + BUS + DAO của `SanPham`, `SanPhamSerial`, `PhieuNhapHang`, `ChiTietPhieuNhapHang`, `Dashboard`, `BaoCao`, `SaoLuu`, `database/GreenSmart_sql.sql`. |

## Mở và chạy trên Eclipse & SQL Server

1. Mở `database/GreenSmart_sql.sql` bằng SSMS và chạy toàn bộ script để tạo/làm mới 16 bảng cùng dữ liệu mẫu đồng bộ.
2. Kiểm tra thông tin kết nối SQL Server trong `src/connectDB/ConnectDB.java` (mặc định `localhost:1433`, database `GreenSmart`).
3. Trong Eclipse: chọn project → **F5 (Refresh) → Project → Clean**, sau đó chạy `main.App`.

### Tài khoản mẫu để chạy & demo

| Tên đăng nhập | Mật khẩu | Quyền | Kịch bản mẫu sẵn có |
|---|---|---|---|
| `QL001` | `Green@123` | Quản lý (`ADMIN`) | Đăng nhập mọi lúc không cần ca; duyệt phiếu, tạo KM xả tồn, xuất PDF tem mã vạch, xem Dashboard & Log. |
| `NV001` | `Green@123` | Bán hàng (`BAN_HANG`) | Có ca hôm nay đang mở sẵn tại `QUAY_01` → vào thẳng trong ca để bán POS / tra cứu / đổi trả. |
| `NV002` | `Green@123` | Bán hàng (`BAN_HANG`) | Có ca hôm nay `Chưa mở` tại `QUAY_02` → bật bảng kiểm đếm số tờ 9 mệnh giá tiền đầu ca khi đăng nhập. |
| `NV003` | `Green@123` | Bán hàng (`BAN_HANG`) | Bật `LanDauDangNhap = 1` và không có ca hôm nay → demo bắt đổi mật khẩu lần đầu và chặn khi không có ca. |
