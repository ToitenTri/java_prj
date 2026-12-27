# Hệ thống Quản lý Ký túc xá UTT

Ứng dụng desktop Java Swing quản lý sinh viên, phòng, hợp đồng và hóa đơn điện/nước của ký túc xá UTT. Dữ liệu được lưu trong MySQL và truy cập thông qua JDBC.

## Thành viên và phạm vi làm việc

Khi nhận task, hãy tạo branch riêng từ `main`:

```bash
git switch main
git pull
git switch -c <ten-nhom>/<ten-chuc-nang>
```

Ví dụ: `git switch -c dao/sinh-vien`, `git switch -c ui/dashboard-sinh-vien`.

Trước khi bắt đầu chỉnh sửa, kiểm tra thay đổi hiện có bằng `git status`. Không commit thư mục build `out/`, IDE cá nhân hoặc dữ liệu CSV sinh ra trong lúc chạy ứng dụng.

## Kiến trúc thư mục

```text
src/
├── Main.java                 # Điểm khởi động Swing
├── config/                   # Kết nối CSDL và phiên đăng nhập
├── Model/                    # Các đối tượng dữ liệu
├── Dao/                      # Truy cập CSDL và nghiệp vụ
├── ui/                       # Giao diện Java Swing
├── Database/
│   └── hau.sql               # Cấu trúc và dữ liệu mẫu chính
└── assets/
    └── utt_logo.png          # Logo ứng dụng

test/
├── ProjectTest.java          # Kiểm tra model, xác thực mẫu, tính tiền
└── KtxWorkflowIntegrationTest.java
                             # Kiểm tra luồng nghiệp vụ trên CSDL test

ktx_utt_5_bang.sql           # Bản SQL rút gọn 5 bảng
data/                        # Nơi xuất hoặc đọc file CSV
```

## Tổ chức package

| Package | Tệp tiêu biểu | Nhiệm vụ |
|---|---|---|
| `config` | `DBConnection`, `Session` | Mở JDBC kết nối MySQL, quản lý tài khoản đang đăng nhập và vai trò |
| `Model` | `SINHVIEN`, `PHONG`, `HOPDONG`, `HOADON` | Mô tả dữ liệu dùng qua lại giữa DAO và giao diện |
| `Dao` | `SINHVIENDAO`, `PHONGDAO`, `HOPDONGDAO`, `HOADONDAO` | CRUD, truy vấn và thao tác nghiệp vụ bằng `PreparedStatement` |
| `ui` | `LoginFrame`, `EmployeeDashboardFrame`, `StudentDashboardFrame` | Xây dựng màn hình Swing, điều hướng và xử lý tương tác người dùng |

Luồng xử lý chuẩn:

```text
Swing UI -> DAO -> MySQL
          <- Model
```

Không để câu SQL nghiệp vụ chính trực tiếp trong giao diện. UI thu thập dữ liệu đầu vào, DAO kiểm soát truy vấn và ghi CSDL, `Model` là kiểu dữ liệu truyền giữa các lớp.

## Yêu cầu môi trường

- JDK 17 trở lên
- IntelliJ IDEA
- MySQL Server 8.x
- MySQL Connector/J

Phần nguồn hiện dùng cú pháp Java 17 (`text block`, `switch expression`). Project IntelliJ đã khai báo Connector/J trong `java_prj.iml`; nếu IDE chưa nhận thư viện, thêm MySQL Connector/J vào `Project Structure -> Modules -> Dependencies`.

## Cài đặt CSDL

1. Khởi động MySQL.
2. Import `src/Database/hau.sql` bằng MySQL Workbench hoặc MySQL CLI.

```bash
mysql -u root -p < src/Database/hau.sql
```

Script tạo database `hau` và dữ liệu mẫu gồm phòng, sinh viên, nhân viên, hợp đồng và hóa đơn.

Thông tin kết nối mặc định trong `src/config/DBConnection.java`:

```text
URL:  jdbc:mysql://localhost:3306/hau
USER: root
PASS: (mật khẩu rỗng)
```

Nếu máy sử dụng mật khẩu khác, chỉ nên đổi local trong `DBConnection.java` hoặc dùng tham số JVM `-Dktx.jdbc.url=...` cho database thay thế.

Ví dụ:

```text
-Dktx.jdbc.url=jdbc:mysql://localhost:3306/hau?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok
```

Không commit mật khẩu database thật, tài khoản nội bộ hoặc dữ liệu khách hàng.

## Chạy ứng dụng

Trong IntelliJ IDEA:

1. Mở thư mục `java_prj` làm project.
2. Cấu hình JDK 17 cho project/module.
3. Mở `src/Main.java`.
4. Chạy class `Main`.

Ứng dụng bắt đầu tại `Main.java`, gọi `LoginFrame` và chuyển sang dashboard theo loại tài khoản.

## Tài khoản mẫu

Mật khẩu mặc định của các tài khoản sau là `123456`.

| Vai trò | Tên đăng nhập | Mã |
|---|---|---|
| Sinh viên | Mã sinh viên | Ví dụ `74DCTT20001` |
| Nhân viên Admin | `admin` | `NV01` |
| Nhân viên Hồ sơ | `hoso` | `NV02` |
| Nhân viên Quản lý | `quanly` | `NV03` |
| Nhân viên Thu ngân | `thungan` | `NV04` |

Danh sách sinh viên còn lại có trong `hau.sql`.

## Chức năng chính

### Sinh viên

- Tra cứu phòng còn chỗ theo giới tính.
- Xem danh sách hợp đồng.
- Gửi đăng ký ở ký túc xá.
- Xem hóa đơn điện/nước và trạng thái thanh toán.
- Cập nhật số điện thoại, email.

### Nhân viên

- Xem thống kê tổng quan.
- Thêm, sửa, xóa sinh viên và phòng.
- Tìm kiếm danh mục; sinh viên hỗ trợ xuất/đọc CSV.
- Duyệt hoặc từ chối hợp đồng.
- Xếp phòng và thiết lập thời hạn, tiền cọc.
- Lập hóa đơn theo chỉ số điện/nước.
- Xác nhận thu tiền.
- Cập nhật thông tin liên hệ.

## Quy tắc phát triển

- Đặt tên class theo PascalCase: `StudentManagementPanel`, `HOPDONGDAO`.
- Đặt tên method theo camelCase: `getById`, `updateContact`, `layThongKe`.
- Package Java đang sử dụng: `Model`, `Dao`, `config`, `ui`. Khi tạo class mới, giữ nguyên convention để tránh lỗi import.
- Gọi CSDL bằng `PreparedStatement`; không nối chuỗi dữ liệu người dùng vào SQL.
- UI không giữ logic tính tiền hoặc kiểm tra trạng thái hợp đồng phức tạp.
- Bất kỳ thay đổi về schema MySQL phải cập nhật cả `src/Database/hau.sql` và tài liệu trong README.
- Với cấu trúc dữ liệu, bổ sung getter/setter và cập nhật phần mapping trong DAO tương ứng.
- Nên xử lý `SQLException` ở ranh giới UI/DAO và hiển thị thông báo dễ hiểu cho người dùng.

## Kiểm thử

### Kiểm thử cơ bản

Chạy class `test/ProjectTest.java` trong IntelliJ. Test bao gồm model, session, xác thực demo, tính tiền hóa đơn và kiểm tra kết nối MySQL.

Nếu MySQL chưa chạy, nhóm test kết nối sẽ được ghi nhận là `SKIP`, không làm test logic cục bộ thất bại.

### Kiểm thử luồng nghiệp vụ

`test/KtxWorkflowIntegrationTest.java` chỉ được phép chạy trên database sao chép riêng có tên:

```text
ktx_workflow_test
```

Nạp dữ liệu vào database đó, rồi chạy test với VM option:

```text
-Dktx.jdbc.url=jdbc:mysql://localhost:3306/ktx_workflow_test?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok
```

Test này tạo/xóa dữ liệu thử, kiểm tra đăng ký trùng, phòng đầy, duyệt hợp đồng, lập hóa đơn, thu tiền và phân tách dữ liệu theo sinh viên.

Luôn dùng database test; không chạy test tích hợp trực tiếp trên dữ liệu vận hành.

## Ghi chú cho người phát triển

- `Session.java` hiện lưu trạng thái đăng nhập bằng biến static.
- `AuthService.authenticateDemo()` là cơ chế tài khoản mẫu trong bộ nhớ; luồng thực tế ưu tiên xác thực MySQL bằng `authenticate()`.
- Một số frame demo như `QuanLyKTXUI` và `QuanLyPhongFrame` đang lưu dữ liệu trong bộ nhớ và chưa phải luồng chính.
- `DirectoryPanel` hỗ trợ đọc/ghi CSV trong thư mục `data/`.
- Các trạng thái hợp đồng chính là `Chờ duyệt`, `Đã duyệt`, `Từ chối`, `Hết hạn`.
- Phòng có trạng thái `Còn chỗ` hoặc `Hết chỗ`.

## Quy trình đóng góp

1. Tạo branch.
2. Chỉ thay đổi các package nằm trong phạm vi task.
3. Chạy `ProjectTest` và test nghiệp vụ liên quan.
4. Kiểm tra `git diff`.
5. Commit với nội dung ngắn gọn, nêu đúng chức năng đã thay đổi.
6. Tạo Pull Request/Merge Request kèm mô tả thay đổi, bước kiểm tra và ảnh màn hình nếu liên quan UI.

```bash
git add <cac-file-da-thay-doi>
git commit -m "feat: them chuc nang xep phong"
git push -u origin <ten-branch>
```
