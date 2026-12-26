# Đăng ký và xác thực

Backend cung cấp đăng ký, đăng nhập bằng username hoặc email, và endpoint xem thông tin tài khoản hiện tại. Mật khẩu được lưu bằng BCrypt; access token là JWT HS256, hết hạn sau 24 giờ. Đăng ký nhận `role` tùy chọn `BUYER` hoặc `SELLER` (mặc định `BUYER`); không thể tự đăng ký `ADMIN`.

## API

`POST /api/auth/register`

```json
{"username":"minhanh","email":"minhanh@example.com","password":"MatKhau123!","fullName":"Minh Anh","role":"BUYER"}
```

`POST /api/auth/login`

```json
{"login":"minhanh@example.com","password":"MatKhau123!"}
```

Cả hai endpoint trả về `accessToken`, `tokenType`, `expiresIn` và đối tượng `user`. Dùng token cho endpoint được bảo vệ:

```http
GET /api/auth/me
Authorization: Bearer <accessToken>
```

## Cấu hình

Đặt `APP_AUTH_JWT_SECRET` thành chuỗi bí mật ngẫu nhiên tối thiểu 32 ký tự trong môi trường chạy backend. Profile `production` sẽ không khởi động nếu biến này thiếu hoặc quá ngắn. Không commit secret vào kho mã nguồn. Các profile phát triển dùng secret mặc định cục bộ, không dùng giá trị đó khi triển khai.

Khi dùng profile khác `demo`, catalog và guest checkout công khai; các endpoint giỏ hàng, hồ sơ, cài đặt, yêu thích, theo dõi, đơn hàng và đánh giá yêu cầu token. Các route `/api/seller/**` yêu cầu vai trò SELLER. Tài khoản demo cũ chỉ được dùng khi chạy profile `demo`; mọi nghiệp vụ được gọi với token sẽ đọc/ghi dữ liệu theo tài khoản đó.

Luồng buyer hỗ trợ `/api/cart/**`, `/api/me`, `/api/me/settings`, `/api/me/favorites`, `/api/shops/{id}/follow`, `/api/orders/**`, `/api/me/orders` và đánh giá đơn đã hoàn thành. Luồng seller hỗ trợ `/api/seller/products/**`, `/api/seller/orders/**`, `/api/seller/dashboard` và `/api/seller/analytics`. Tạo đơn buyer giữ tồn kho và lưu buyer_id trong cùng giao dịch; guest checkout vẫn lưu đơn với buyer_id rỗng.
