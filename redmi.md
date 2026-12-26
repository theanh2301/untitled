# Freshly Backend

Backend Spring Boot cho website bán trái cây Freshly. Dự án dùng Java 17, Maven, Spring Web, Spring Data JPA và H2/MySQL.

## Chức năng

- Danh mục, tìm kiếm, phân trang, chi tiết và sản phẩm liên quan.
- Thông tin cửa hàng, theo dõi và yêu thích.
- Giỏ hàng, tạo đơn, xem đơn, hủy đơn và đánh giá.
- Hồ sơ, cài đặt, quản lý sản phẩm người bán.
- Dashboard và thống kê doanh thu.

Các API theo tài khoản hiện dùng dữ liệu mẫu trong profile `demo`. Đăng nhập và đăng xuất thực chưa được triển khai. Không sử dụng profile này cho khách hàng thật.

## Chạy cục bộ

Cài Java 17+ và Maven. Tại thư mục chứa `pom.xml` chạy

```bash
mvn spring-boot:run
```

Ứng dụng mặc định chạy tại `http://localhost:8080`. H2 lưu dữ liệu trong thư mục `data`.

Ví dụ

```bash
curl "http://localhost:8080/api/products?page=1&limit=20"
curl "http://localhost:8080/api/categories"
```

## Chạy thử chức năng demo

Dùng H2 trong bộ nhớ với profile `demo`. Xem lệnh khởi động trong [API_GUIDE.md](API_GUIDE.md).

Các bộ test HTTP PowerShell 7 nằm trong `tests/api`.

```powershell
./tests/api/run-all.ps1 -BaseUrl 'http://localhost:18983/api'
```

## Đóng gói và triển khai

```bash
mvn package
java -jar target/fruit-store-server-0.0.1-SNAPSHOT.jar
```

Có `Dockerfile` để build container. Profile `production` sử dụng `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` và `PORT` từ môi trường. Profile này không tự tạo dữ liệu mẫu và không bật các API tài khoản demo.

Chưa có luồng tài khoản thực. FE cần tích hợp API riêng.

## Kiểm thử tải

Các script nằm trong `tests/load`. Phép thử cục bộ 1.000 người dùng ảo trong 600 giây đã gọi API danh sách sản phẩm trên H2. Kết quả lưu tại `tests/load/sustained-600s-result.json`. Kết quả này chỉ áp dụng cho tải đọc đã thử, chưa xác nhận tải hỗn hợp hoặc MySQL.

## Cấu trúc

- `src/main/java/com/fruitstore/controller` chứa các HTTP controller.
- `src/main/java/com/fruitstore/service` chứa logic nghiệp vụ.
- `src/main/java/com/fruitstore/repository` chứa Spring Data JPA repository.
- `src/main/java/com/fruitstore/entity` chứa các entity JPA.
- `src/main/resources` chứa cấu hình ứng dụng.
- `tests/api` chứa test HTTP theo chức năng.
- `tests/load` chứa test tải và báo cáo.
- `BACKEND_FUNCTIONS.md` mô tả hợp đồng API đề xuất.

## Dữ liệu mẫu và ảnh

Profile mặc định và demo nạp dữ liệu mẫu có thể chạy lại. Profile `production` không tự nạp mẫu. Ảnh thật CC0 nằm trong `src/main/resources/static/images/fruits`; nguồn xem [PHOTO_CREDITS.md](PHOTO_CREDITS.md). API trả đường dẫn ảnh tương đối, FE ghép với base URL của backend.

### Số dòng trên H2 mới

Dữ liệu mẫu được nạp lặp lại theo mã cố định. Số dòng trên cơ sở dữ liệu đã có có thể cao hơn.

| Bảng | Số dòng |
|---|---:|
| categories | 53 |
| products | 65 |
| users | 77 |
| roles | 50 |
| orders | 124 |
| order_items | 248 |
| inventory_logs | 65 |
| review_entries | 100 |
| shopping_state | 72 |
| cart_lines | 132 |
| cart_selection | 60 |
| favorite_products | 72 |
| followed_shops | 72 |

Trong `roles`, 47 dòng `DEMO_ROLE_*` chỉ phục vụ dữ liệu mẫu. Ứng dụng hiện dùng ba vai trò BUYER, SELLER và ADMIN. Ảnh trái cây là ảnh minh họa loại quả, có thể không đúng giống hoặc quy cách cụ thể.
