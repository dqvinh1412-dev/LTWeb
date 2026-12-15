# Chương 13 — Email List với JPA

Trang chính có biểu mẫu **Join our email list**. Ứng dụng lưu email, họ và tên vào PostgreSQL qua Jakarta Persistence và Hibernate. **Database Gateway** cho phép khách chạy truy vấn JPQL đọc hai bản ghi mẫu từ bài chương 12 mà không cần mật khẩu. **Manage subscribers** ở `/database-gateway/manage` dùng mật khẩu quản trị để xem, sửa và xóa người đăng ký. Bài Survey nằm ở `/survey-form.jsp`.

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
4. Trong **Database Gateway**, chạy `SELECT u FROM User u` để xem hai dòng mẫu `do.vinh@example.com` và `nguyen.viet@example.com`. Có thể thêm một điều kiện `WHERE` dùng `=` hoặc `LIKE` và một mệnh đề `ORDER BY` trên `email`, `firstName` hoặc `lastName`. Để kiểm tra luồng đăng ký, gửi biểu mẫu **Join Now** rồi mở trang **Manage subscribers** để kiểm tra bản ghi vừa lưu.

Hibernate tạo bảng `email_list_users` ở lần đầu ứng dụng kết nối. Khóa duy nhất trên email loại bỏ bản ghi trùng. `UserDB` dùng JPQL để đọc dữ liệu và transaction JPA để thực hiện thao tác ghi.

## Dùng Docker trên Render

Repo có `Dockerfile` để build WAR và chạy trên Tomcat cổng `8080`. Khi tạo Web Service dùng Docker cho repo này, cấu hình các biến môi trường sau trong dịch vụ.

| Biến | Giá trị |
| --- | --- |
| `DB_URL` | JDBC URL của PostgreSQL, ví dụ `jdbc:postgresql://HOST:5432/DB_NAME?sslmode=require` |
| `DB_USER` | Tên tài khoản PostgreSQL có quyền tạo bảng và thao tác dữ liệu |
| `DB_PASSWORD` | Mật khẩu PostgreSQL |
| `GATEWAY_PASSWORD` | Mật khẩu quản trị cho `/database-gateway/manage`. Gateway công khai vẫn chạy khi bỏ biến này |

Khi nộp bài, dùng link repo GitHub và link Web Service của chính bạn. Dùng dữ liệu mẫu khi chụp giao diện hoặc minh họa các thao tác.
