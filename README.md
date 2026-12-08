# GreenSmart

<img src="resource/logo_greensmart.png" alt="Logo GreenSmart" width="128">

![Java](https://img.shields.io/badge/Java-JDK%2017%2B-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20Server-Supported-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Database%20Access-4479A1?style=for-the-badge)
![JasperReports](https://img.shields.io/badge/JasperReports-In%20bill%20nhiet-149682?style=for-the-badge)

GreenSmart là ứng dụng desktop quản lý cửa hàng điện máy. Ứng dụng kết nối nghiệp vụ bán hàng tại quầy với quản lý tồn kho, theo dõi từng thiết bị theo serial hoặc IMEI, đổi trả và đối soát tiền mặt theo ca.

## Chức năng

| Phân hệ | Nghiệp vụ |
| --- | --- |
| Bán hàng | Quét mã vạch hoặc serial, lưu hóa đơn nháp, nhận thanh toán bằng tiền mặt hoặc VietQR. Xem trước, in và in lại hóa đơn nhiệt khổ 58 mm hoặc 80 mm. |
| Sản phẩm và kho | Quản lý danh mục theo ngành hàng và thương hiệu, theo dõi số lượng tồn và serial từng thiết bị, lập và duyệt phiếu nhập. Hỗ trợ nhập phiếu từ CSV. |
| Khuyến mãi | Thiết lập chương trình giảm theo phần trăm, giảm theo số tiền hoặc mua tặng. Mỗi hóa đơn áp dụng tối đa một chương trình. |
| Khách hàng và hậu mãi | Quản lý thông tin khách hàng, tra cứu hóa đơn và bảo hành theo serial, xử lý đổi trả và đối soát khoản hoàn tiền. |
| Ca làm việc | Phân công ca theo quầy, kiểm đếm tiền đầu và cuối ca theo mệnh giá, ghi nhật ký hoạt động. |
| Báo cáo | Theo dõi doanh thu, sản phẩm bán chạy, tuổi tồn kho và tiền mặt tại quầy. Quản lý xem số liệu toàn cửa hàng, nhân viên xem báo cáo cá nhân. |

Ứng dụng có hai vai trò. **Quản lý** phụ trách danh mục, duyệt nghiệp vụ, phân công ca, báo cáo và sao lưu. **Nhân viên bán hàng** thực hiện giao dịch tại quầy theo ca được phân công.

## Cài đặt và khởi động

**Yêu cầu** gồm JDK 17 trở lên, Eclipse IDE và Microsoft SQL Server. Các thư viện Java đi kèm trong thư mục [`lib/`](lib/) và được khai báo trong [`.classpath`](.classpath).

1. Mở [`database/GreenSmart_sql.sql`](database/GreenSmart_sql.sql) trong SQL Server Management Studio và chạy trên môi trường cài đặt mới. Script tạo cơ sở dữ liệu `GreenSmart`, cấu trúc bảng và dữ liệu khởi tạo.
2. Trong [`ConnectDB.java`](src/connectDB/ConnectDB.java), đặt thông tin kết nối theo môi trường của bạn. Cấu hình mặc định kết nối đến `localhost:1433` và cơ sở dữ liệu `GreenSmart`.
3. Trong Eclipse, chọn **File → Import → General → Existing Projects into Workspace**, trỏ đến thư mục gốc của dự án rồi bấm **Finish**. Kiểm tra JDK đang dùng trong **Java Build Path**.
4. Mở [`App.java`](src/main/App.java) và chọn **Run As → Java Application**. Thông tin tài khoản khởi tạo nằm trong phần dữ liệu của bảng `TaiKhoan` trong script SQL.

> Script khởi tạo xóa và tạo lại các bảng GreenSmart. Hãy sao lưu trước khi áp dụng thay đổi vào cơ sở dữ liệu đang sử dụng.

## Cấu hình vận hành

Ứng dụng đọc `config.properties` ở thư mục gốc dự án khi chạy từ Eclipse, hoặc cạnh tệp JAR khi chạy bản đóng gói. Có thể chỉ định tệp riêng bằng tham số JVM `-Dgreensmart.config=<đường-dẫn-tệp>`.

- **Thanh toán VietQR.** Quản lý nhập thông tin tài khoản nhận tiền trong mục **Sao lưu / thiết lập → Tài khoản ngân hàng VietQR**. Thu ngân xác nhận khoản chuyển trước khi ghi nhận thanh toán.
- **Sao lưu cơ sở dữ liệu.** Mục **Sao lưu / thiết lập** cho phép tạo và kiểm tra tệp `.bak` tại đường dẫn mà dịch vụ SQL Server có quyền ghi. Khi cần phục hồi, dùng chức năng **Restore Database** trong SQL Server Management Studio.
- **Nhập hàng từ CSV.** Các tệp trong [`database/csv_mau/`](database/csv_mau/) mô tả định dạng dữ liệu mà màn hình nhập hàng hỗ trợ.

## Kiến trúc và cấu trúc mã nguồn

Luồng nghiệp vụ chính đi từ giao diện Swing qua lớp dịch vụ nghiệp vụ (BUS) và lớp truy cập dữ liệu (DAO) đến SQL Server qua JDBC. JasperReports đảm nhiệm việc xem trước và in hóa đơn.

| Đường dẫn | Nội dung |
| --- | --- |
| [`src/gui/`](src/gui/), [`src/main/`](src/main/) | Màn hình ứng dụng và điểm khởi động |
| [`src/bus/`](src/bus/), [`src/entity/`](src/entity/) | Quy tắc nghiệp vụ và mô hình dữ liệu |
| [`src/dao/`](src/dao/), [`src/connectDB/`](src/connectDB/) | Truy cập và kết nối cơ sở dữ liệu |
| [`src/until/`](src/until/) | Tiện ích giao diện, thiết lập và in hóa đơn |
| [`database/`](database/), [`resource/`](resource/) | Script cơ sở dữ liệu, ảnh sản phẩm và mẫu báo cáo |

## Nhóm phát triển

| Thành viên | MSSV | Vai trò | Phạm vi phụ trách |
| --- | --- | --- | --- |
| Huỳnh Vũ Trường | `24689181` | Facilitator | POS, khuyến mãi, hóa đơn, in bill và bảng tổng quan nhân viên |
| Huỳnh Thái Trọng | `24700991` | Time Keeper | Đăng nhập, phân quyền, nhân viên, ca làm việc và nhật ký |
| Đào Tấn Tuyên | `24696741` | Reporter | Tra cứu tư vấn, khách hàng, đổi trả và tiện ích giao diện |
| Võ Văn Tuấn | `24694721` | Note taker | Sản phẩm, nhập hàng, báo cáo, cấu hình cơ sở dữ liệu và sao lưu |
