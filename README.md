# Book & Study Store — Spring Boot 3 REST API, Swagger 3 & AJAX CRUD

Dự án thực hành môn **Lập trình Web (WEBPR330479)**:
- **RESTful API** quản lý `Category` (`/api/v1/categories`) và `Product` (`/api/v1/products`) kèm upload hình ảnh (`MediaStorageService`) và xử lý ngoại lệ tập trung (`@RestControllerAdvice`).
- **Swagger 3 (SpringDoc OpenAPI 3)** cấu hình sẵn tại `/swagger-ui/index.html`.
- **Giao diện AJAX CRUD** sử dụng Thymeleaf, Bootstrap 5, Bootstrap Icons và jQuery AJAX tách module (`/js/category-ajax.js`, `/js/product-ajax.js`).

## Cấu hình Database
Mở [application.properties](src/main/resources/application.properties):
- Mặc định: `spring.profiles.active=h2` (chạy thử ngay với H2 `MODE=MSSQLServer`, tự nạp dữ liệu mẫu).
- SQL Server: Đổi sang `spring.profiles.active=sqlserver` và chỉnh thông tin kết nối trong [application-sqlserver.properties](src/main/resources/application-sqlserver.properties).

## Chạy ứng dụng
```bash
mvn spring-boot:run
```

## Đường dẫn truy cập (Port `8083`)
- Trang tổng quan: `http://localhost:8083/`
- Quản lý Danh mục (AJAX): `http://localhost:8083/manage/categories`
- Quản lý Sản phẩm (AJAX): `http://localhost:8083/manage/products`
- Swagger 3 UI: `http://localhost:8083/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8083/v3/api-docs`
