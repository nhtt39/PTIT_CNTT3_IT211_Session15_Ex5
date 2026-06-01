# Phân tích logic: Xây dựng Auth API đăng ký và đăng nhập JSON

## 1. Vai trò của `@RestController`

Trong Spring Boot, `@RestController` là annotation dùng để xây dựng RESTful API. Nó là sự kết hợp giữa `@Controller` và `@ResponseBody`.

Khi một class được đánh dấu bằng `@RestController`, các phương thức xử lý request bên trong class đó sẽ trả dữ liệu trực tiếp về client thay vì trả về tên file giao diện HTML.

Điều này rất phù hợp với ứng dụng mobile hoặc single-page app, vì client thường giao tiếp với backend thông qua JSON. Ví dụ, khi người dùng đăng nhập, backend không render trang HTML mà trả về response JSON thông báo đăng nhập thành công hoặc thất bại.

Trong bài toán QuickPay, `AuthController` được đánh dấu bằng `@RestController` để xây dựng hai API:

```text
POST /api/auth/register
POST /api/auth/login
```

Hai API này nhận dữ liệu JSON từ client và trả về phản hồi JSON tương ứng.

---

## 2. Vai trò của `@RequestBody`

`@RequestBody` dùng để lấy dữ liệu từ phần body của HTTP request và ánh xạ dữ liệu đó vào một object Java.

Khi client gửi request đăng ký hoặc đăng nhập với JSON như sau:

```json
{
  "username": "admin",
  "password": "password123"
}
```

Spring Boot sẽ tự động chuyển JSON này thành đối tượng DTO, ví dụ `AuthRequest`.

Nhờ `@RequestBody`, controller không cần tự đọc chuỗi JSON thủ công. Việc xử lý dữ liệu trở nên rõ ràng, dễ bảo trì và phù hợp với RESTful API.

Trong bài này, `AuthRequest` đóng vai trò là DTO nhận dữ liệu đầu vào gồm `username` và `password`.

---

## 3. Vai trò của `ResponseEntity`

`ResponseEntity` là đối tượng giúp tùy chỉnh toàn bộ HTTP response trả về cho client. Nó cho phép lập trình viên kiểm soát:

* HTTP status code.
* Response body.
* Header nếu cần.

Trong RESTful API, việc trả đúng HTTP status code rất quan trọng vì client dựa vào status code để xử lý kết quả.

Ví dụ trong bài QuickPay:

* Đăng ký thành công trả về `201 Created`.
* Username đã tồn tại trả về `409 Conflict`.
* Đăng nhập thành công trả về `200 OK`.
* Sai thông tin đăng nhập trả về `401 Unauthorized`.

Nhờ `ResponseEntity`, API có thể trả phản hồi rõ ràng, đúng chuẩn REST và dễ tích hợp với mobile app.

---

## 4. Vai trò của PasswordEncoder

`PasswordEncoder` là thành phần dùng để mã hóa và kiểm tra mật khẩu trong Spring Security.

Khi người dùng đăng ký tài khoản, mật khẩu không được lưu trực tiếp dưới dạng văn bản thuần túy. Thay vào đó, hệ thống sử dụng:

```java
passwordEncoder.encode(rawPassword)
```

để mã hóa mật khẩu trước khi lưu.

Khi người dùng đăng nhập, hệ thống không giải mã mật khẩu đã lưu. Thay vào đó, hệ thống dùng:

```java
passwordEncoder.matches(rawPassword, encodedPassword)
```

để kiểm tra mật khẩu người dùng nhập có khớp với mật khẩu đã mã hóa hay không.

Trong bài này, `BCryptPasswordEncoder` được sử dụng vì đây là thuật toán mã hóa mật khẩu an toàn, có sử dụng salt và giúp hạn chế rủi ro nếu dữ liệu người dùng bị rò rỉ.

---

## 5. Kết luận

Việc kết hợp `@RestController`, `@RequestBody`, `ResponseEntity` và `PasswordEncoder` giúp xây dựng một Auth API đúng chuẩn RESTful.

`@RestController` giúp backend trả dữ liệu JSON thay vì HTML.

`@RequestBody` giúp nhận dữ liệu JSON từ client và ánh xạ thành DTO.

`ResponseEntity` giúp trả về response JSON kèm HTTP status code phù hợp.

`PasswordEncoder` giúp bảo vệ mật khẩu bằng cách mã hóa trước khi lưu và kiểm tra mật khẩu an toàn khi đăng nhập.

Với thiết kế này, hệ thống QuickPay có thể cung cấp hai API đăng ký và đăng nhập phù hợp cho mobile app hoặc các client hiện đại.
