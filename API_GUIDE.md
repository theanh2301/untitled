# Freshly API

Các controller và service nằm trong `src/main/java/com/fruitstore/controller`, `service`, `repository` và `entity`. Mỗi nhóm kiểm thử có file riêng trong `tests/api`.

## Chạy thử

Dùng Java 17+, Maven và PowerShell 7. Chạy với H2 trong bộ nhớ để không thay đổi dữ liệu đang dùng.

```powershell
mvn spring-boot:run '-Dspring-boot.run.arguments=--spring.profiles.active=demo --server.port=18983 --spring.datasource.url=jdbc:h2:mem:freshlydemo;MODE=MySQL --spring.datasource.username=sa --spring.datasource.password='
```

Ở terminal khác

```powershell
./tests/api/run-all.ps1 -BaseUrl 'http://localhost:18983/api'
```

Bộ test thay đổi dữ liệu mẫu. Các file `catalog.ps1`, `profile.ps1`, `settings.ps1`, `favorites.ps1`, `follow.ps1`, `cart.ps1`, `orders.ps1`, `seller-products.ps1`, `analytics.ps1` chứa từng nhóm kiểm tra. `helpers.ps1` cung cấp hàm gọi HTTP. Script dừng khi mã HTTP khác kỳ vọng.

## Phạm vi

- Danh mục, tìm kiếm, chi tiết, liên quan, cửa hàng và sản phẩm cửa hàng.
- Giỏ hàng, yêu thích, theo dõi, hồ sơ và cài đặt.
- Tạo đơn, lịch sử, chi tiết, hủy, đánh giá và chuyển trạng thái.
- Sản phẩm người bán, dashboard và thống kê.

Các API gắn người dùng chỉ bật với profile `demo` và sử dụng một buyer và một seller mẫu cố định. Chưa có API đăng nhập/đăng xuất hay quản lý tài khoản thực. Không dùng profile này cho dữ liệu thật hoặc triển khai công khai. Phí giao hàng hiện bằng 0. Đơn chuyển khoản chỉ lưu phương thức, chưa xử lý thanh toán. Shop có thông tin hiển thị mặc định. Quy tắc khách mới trong dashboard hiện đếm khách mua trong kỳ. FE chưa được nối API.

Kiểm thử đã chạy trên H2, chưa xác nhận trên MySQL hoặc dưới tải 1.000 người dùng đồng thời.
