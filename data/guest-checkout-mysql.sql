-- MySQL / MariaDB: cho phép đơn hàng của khách chưa có tài khoản.
-- Sao lưu và chạy trên cơ sở dữ liệu đích trước khi sử dụng API đặt hàng khách.
ALTER TABLE orders MODIFY COLUMN buyer_id INT NULL;
