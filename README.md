# Chương 13 — Email List với JPA

Trang chính có biểu mẫu **Join our email list**. Ứng dụng lưu email, họ và tên vào PostgreSQL qua Jakarta Persistence và Hibernate. **Database Gateway** hiển thị kết quả truy vấn JPQL. Lần đầu bấm **Execute**, nhập mật khẩu quản trị rồi bấm **Execute** lần nữa. Sau khi đăng nhập, **Manage subscribers** cho phép sửa và xóa bản ghi. Bài Survey nằm ở `/survey-form.jsp`.

## Chạy trên máy

1. Tạo database PostgreSQL tên `ch13email`, hoặc dùng một database đã có và cấp quyền tạo bảng cho tài khoản của ứng dụng.
2. Đặt các biến môi trường trước khi khởi động Tomcat. Ví dụ PowerShell dưới đây dùng PostgreSQL trên máy và mật khẩu minh họa.

   ```powershell
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/ch13email'
   $env:DB_USER = 'postgres'
   $env:DB_PASSWORD = '<mật khẩu PostgreSQL>'
   $env:GATEWAY_PASSWORD = '<mật khẩu riêng cho Database Gateway>'
   mvn clean package
   ```

3. Chạy file `target/ltweb-project-1.0-SNAPSHOT.war` trên Tomcat 10.1 với JDK 21 trở lên. Nếu triển khai thành `ROOT.war`, mở [localhost:8080](http://localhost:8080/).
4. Nhập thông tin mẫu, bấm **Join Now**, rồi thử gửi lại cùng địa chỉ email. Trong **Database Gateway**, chạy `SELECT u FROM User u` để xem tối đa 100 người đăng ký. Có thể thêm một điều kiện `WHERE` dùng `=` hoặc `LIKE` và một mệnh đề `ORDER BY` trên `email`, `firstName` hoặc `lastName`.

Hibernate tạo bảng `email_list_users` ở lần đầu ứng dụng kết nối. Khóa duy nhất trên email loại bỏ bản ghi trùng. `UserDB` dùng JPQL để đọc dữ liệu và transaction JPA để thực hiện thao tác ghi.

## Dùng Docker trên Render

Repo có `Dockerfile` để build WAR và chạy trên Tomcat cổng `8080`. Khi tạo Web Service dùng Docker cho repo này, cấu hình các biến môi trường sau trong dịch vụ.

| Biến | Giá trị |
| --- | --- |
| `DB_URL` | JDBC URL của PostgreSQL, ví dụ `jdbc:postgresql://HOST:5432/DB_NAME?sslmode=require` |
| `DB_USER` | Tên tài khoản PostgreSQL có quyền tạo bảng và thao tác dữ liệu |
| `DB_PASSWORD` | Mật khẩu PostgreSQL |
| `GATEWAY_PASSWORD` | Mật khẩu quản trị để mở Database Gateway |

Khi nộp bài, dùng link repo GitHub và link Web Service của chính bạn. Dùng dữ liệu mẫu khi chụp giao diện hoặc minh họa các thao tác.
