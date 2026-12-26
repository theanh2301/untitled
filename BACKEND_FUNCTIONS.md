# Danh mục chức năng và API đề xuất cho Freshly

Nguồn đối chiếu: src/App.jsx. FE React hiện lưu dữ liệu trong localStorage, chưa gọi API. Các đường dẫn dưới đây do đề xuất cho BE, chưa tồn tại trong FE. Ví dụ dùng JSON và ID số cho sản phẩm, ID chuỗi cho đơn hàng.

## Quy ước dữ liệu

- Product: id, name, category, price (VND), stock, unit, emoji, color, rating (số), sold (số), origin, shopId.
- Shop: id, name, logo, tone, tagline. Hiện shop là danh sách cố định và được suy từ ID sản phẩm.
- User: id, name, email, phone, address. Vai trò giao diện buyer hoặc seller.
- Cart: items [{productId, quantity, selected}], totalQuantity, selectedTotal. Có thể trả kèm product cho mỗi dòng.
- Order: id, date (nên trả ISO 8601), status, customer {name,email,phone,address}, paymentMethod, note, items [{productId,name,price,quantity,unit,emoji}], subtotal, shippingFee, total.
- Review: id, orderId, productId, userName, score, text, date.
- Quy ước lỗi đề xuất: HTTP 400/404/409 kèm {message, fields?}. FE hiển thị thông báo và giữ dữ liệu nhập khi thất bại.
- Các ví dụ là hợp đồng đề xuất, cần nối API vào FE. Trạng thái hiện dùng nhãn tiếng Việt, có thể thống nhất mã CONFIRMING, SHIPPING, COMPLETED, CANCELLED và ánh xạ khi hiển thị.

## 1. Đăng nhập và chọn vai trò

Nhiệm vụ: mở giao diện người mua hoặc người bán. Form có họ tên, email, mật khẩu, vai trò. Hiện FE chỉ lấy tên, email và vai trò khi submit. Nút demo submit cùng form.

Flow: nhập form → submit → nhận tài khoản và vai trò → mở home hoặc dashboard → tải dữ liệu tương ứng. Chuyển vai trò hiện chỉ đổi state và localStorage.

Đề xuất POST /api/session với {email,password}; GET /api/me trả {user,role}; POST /api/session/logout trả 204. Form hiện có name và role, cần thống nhất cách xử lý hai trường này với mô hình tài khoản BE. Khi đăng xuất FE xóa user và về màn đăng nhập.

## 2. Danh mục và tìm kiếm cửa hàng

Nhiệm vụ: hiển thị sản phẩm, lọc nội địa/nhập khẩu, tìm theo tên, đếm kết quả và hiển thị khi không có kết quả.

Flow: mở home → tải danh sách → nhập từ khóa hoặc chọn danh mục → cập nhật lưới → chọn thẻ để xem chi tiết hoặc thêm giỏ. Ctrl+K tập trung ô tìm kiếm. Banner và carousel cuộn tới danh sách hoặc đặt bộ lọc, hiện là nội dung tĩnh.

GET /api/products?search=cam&category=local&page=1&limit=20
Response { "items": [{"id":1,"name":"Cam Navel Úc","category":"Trái cây nhập khẩu","price":89000,"stock":34,"unit":"kg","emoji":"🍊","color":"#fff0dc","rating":4.9,"sold":128,"origin":"Úc","shopId":"freshly"}], "total":1 }
category có thể bỏ khi chọn tất cả. FE hiện lọc chuỗi không phân biệt hoa thường, chưa có phân trang. GET /api/categories có thể trả [{id,name}] nếu muốn danh mục động.

## 3. Chi tiết sản phẩm và đề xuất

Nhiệm vụ: xem tên, giá, đơn vị, xuất xứ, tồn kho, điểm, số bán, đánh giá, cửa hàng và sản phẩm liên quan.

Flow: chọn sản phẩm → tải chi tiết và đánh giá → hiển thị → thêm giỏ, yêu thích, mở shop hoặc chuyển sản phẩm liên quan.

GET /api/products/{id} trả Product cùng description và shopId. GET /api/products/{id}/reviews trả {items:[Review],total}. GET /api/products/{id}/related trả {sameShop:[Product],otherShops:[Product]}. FE hiện tạo mô tả, đánh giá mẫu và lọc liên quan tại máy.

## 4. Trang cửa hàng

Nhiệm vụ: hiển thị thông tin shop, thống kê và sản phẩm theo shop, sắp xếp theo bán chạy hoặc giá.

Flow: chi tiết → xem cửa hàng → tải shop và sản phẩm → đổi sắp xếp → xem sản phẩm. Nút theo dõi hiện chỉ đổi class giao diện, chưa lưu.

GET /api/shops/{id} trả {id,name,logo,tone,tagline,rating,positiveRate,deliveryEstimate,productCount,following}. GET /api/shops/{id}/products?sort=best_selling hoặc price_asc / price_desc trả {items:[Product],total}. Nếu triển khai theo dõi, PUT /api/shops/{id}/follow và DELETE cùng đường dẫn trả {following:boolean}.

## 5. Yêu thích

Nhiệm vụ: lưu hoặc bỏ sản phẩm yêu thích và xem danh sách đã lưu.

Flow: nhấn tim → cập nhật danh sách → cập nhật biểu tượng và số lượng → mở trang yêu thích → thêm giỏ hoặc bỏ tim.

GET /api/me/favorites trả {items:[Product]}. PUT /api/me/favorites/{productId} và DELETE cùng đường dẫn trả 204. FE hiện lưu mảng ID.

## 6. Giỏ hàng

Nhiệm vụ: thêm hàng, tăng giảm số lượng, xóa dòng, chọn từng dòng hoặc tất cả và tính tạm tính theo dòng đã chọn.

Flow: thêm sản phẩm → kiểm tra số lượng với stock khi thêm từ thẻ → mở giỏ → chỉnh số lượng/chọn dòng → xem lại đơn khi có dòng được chọn.

GET /api/cart trả Cart. POST /api/cart/items với {productId,quantity:1} trả Cart. PATCH /api/cart/items/{productId} với {quantity,selected} trả Cart. DELETE cùng đường dẫn trả Cart. Có thể lưu lựa chọn chỉ tại FE nếu muốn.

Ví dụ response {"items":[{"productId":1,"quantity":2,"selected":true,"product":{"id":1,"name":"Cam Navel Úc","price":89000,"unit":"kg","stock":34,"emoji":"🍊","color":"#fff0dc"}}],"totalQuantity":2,"selectedTotal":178000}

Lưu ý FE hiện cho tăng số lượng trong giỏ và màn xác nhận mà chưa chặn theo stock. BE cần kiểm tra số lượng và trả tồn khả dụng khi không đủ.

## 7. Xác nhận và tạo đơn

Nhiệm vụ: xem lại dòng đã chọn, chỉnh số lượng, nhập người nhận, địa chỉ, phương thức và ghi chú. Hiện có thanh toán khi nhận hàng và chuyển khoản ngân hàng, chưa có luồng thanh toán trực tuyến.

Flow: giỏ → xác nhận → nhập name, phone, email, address bắt buộc và note tùy chọn → gửi đơn → BE tính giá và phí, kiểm tra tồn → tạo đơn và trừ kho cùng giao dịch → trả đơn → FE xóa các dòng đã mua và mở lịch sử.

POST /api/orders
{"items":[{"productId":1,"quantity":2}],"customer":{"name":"Minh Anh","email":"minhanh@email.com","phone":"0901234567","address":"12 Nguyễn Huệ, TP HCM"},"paymentMethod":"COD","note":""}

Response 201 trả Order đầy đủ. Ví dụ status CONFIRMING, subtotal 178000, shippingFee 0, total 178000. FE hiện tạo trạng thái Đang giao ngay và miễn phí giao hàng mọi đơn. Banner nói miễn phí từ 299k nhưng chưa có công thức tương ứng. Cần chốt quy tắc phí và trạng thái khi tích hợp. Với BANK_TRANSFER cần xác định cách hiển thị hướng dẫn chuyển khoản nếu bổ sung.

## 8. Lịch sử và chi tiết đơn

Nhiệm vụ: liệt kê đơn, đếm theo trạng thái, xem chi tiết sản phẩm, giá tại thời điểm mua, phí, người nhận, phương thức và ghi chú.

Flow: mở đơn của tôi → tải danh sách → chọn tab Tất cả/Đang xử lý/Hoàn thành/Đã hủy → xem chi tiết. Người bán có màn danh sách tương tự.

GET /api/me/orders?status=all trả {items:[Order],total,counts:{all,processing,completed,cancelled}}. GET /api/orders/{id} trả Order. GET /api/seller/orders?status=all trả danh sách đơn của cửa hàng.

FE hiện dùng cùng một mảng orders cho hai vai trò và không phân tách theo tài khoản.

## 9. Hủy và đặt lại

Nhiệm vụ: người mua hủy đơn đang xác nhận hoặc đang giao, khôi phục tồn; đặt lại đơn đã hủy.

Flow hủy: chọn hủy → gửi yêu cầu → BE xác nhận trạng thái cho phép → cập nhật đơn và hoàn kho một lần → trả Order và làm mới danh sách.
POST /api/orders/{id}/cancel với {} trả Order.

Flow đặt lại: chọn đơn đã hủy → tìm sản phẩm hiện còn bán → thêm số lượng vào giỏ → mở giỏ → xác nhận đơn mới theo giá và tồn hiện tại. FE hiện ghép theo ID hoặc tên, bỏ qua sản phẩm không tìm thấy. Nên thông báo các dòng không còn bán.

## 10. Đánh giá

Nhiệm vụ: đánh giá đơn hoàn thành bằng 1–5 sao và nhận xét.

Flow: đơn hoàn thành → mở modal → chọn sao, nhập nhận xét → gửi → lưu đánh giá cho từng sản phẩm trong đơn → hiển thị ở chi tiết sản phẩm.

POST /api/orders/{id}/reviews với {score:5,text:"Trái cây tươi"} trả {items:[Review]}. FE hiện ghi một đánh giá cho mỗi dòng sản phẩm, nhưng kiểm tra đã đánh giá theo reviews[orderId] trong khi lưu theo productId; cần thống nhất dữ liệu đã đánh giá từ BE, chẳng hạn order.reviewed.

## 11. Hồ sơ và cài đặt

Nhiệm vụ: sửa tên, email, điện thoại, địa chỉ; lưu tùy chọn thông báo cập nhật đơn, khuyến mãi và email.

Flow hồ sơ: GET /api/me → sửa form → PATCH /api/me với {name,email,phone,address} → trả User mới → cập nhật giao diện. Checkout điền trước từ hồ sơ.
Flow cài đặt: GET /api/me/settings trả {orderUpdates:true,promotions:false,emailUpdates:true} → đổi công tắc → PATCH cùng đường dẫn với trường thay đổi → trả settings. FE hiện chỉ lưu tùy chọn, chưa gửi thông báo thực tế.

## 12. Quản lý sản phẩm và kho

Nhiệm vụ: xem danh sách, tìm tên, lọc tất cả/sắp hết/hết hàng, thêm sửa xóa, xuất CSV. Hai mục menu Sản phẩm và Quản lý kho cùng mở màn này.

Flow: tải sản phẩm của shop → lọc → thêm hoặc sửa form → gửi → cập nhật bảng và các chỉ số. Form gồm name, category, origin, price, stock, unit, emoji. Giá và tồn không âm. Trạng thái hiển thị stock=0 hết hàng, stock<10 sắp hết.

GET /api/seller/products?search=&stock=low trả {items:[Product],total}.
POST /api/seller/products với {name:"Cam",category:"Trái cây trong nước",origin:"Đà Lạt",price:89000,stock:34,unit:"kg",emoji:"🍊"} trả 201 Product.
PATCH /api/seller/products/{id} với các trường thay đổi trả Product.
DELETE /api/seller/products/{id} trả 204. Cần giữ thông tin dòng đơn cũ khi ngừng bán.
Xuất CSV hiện tạo file tại trình duyệt từ danh sách đang lọc gồm tên, danh mục, giá, tồn. Không cần API riêng nếu FE đã tải đủ dữ liệu.

## 13. Tổng quan người bán

Nhiệm vụ: doanh thu, số đơn, khách mới, hàng sắp hết, biểu đồ 7 ngày, top sản phẩm, bảng kho và nút thêm sản phẩm.

Flow: mở dashboard → tải tổng hợp → hiển thị → đi tới kho hoặc thêm sản phẩm.
GET /api/seller/dashboard?days=7 trả {revenue,orderCount,newCustomerCount,lowStockCount,series:[{date,revenue}],topProducts:[Product],inventory:[Product]}.
FE hiện doanh thu = tổng sold × price, số đơn cộng 248, khách mới 186, biểu đồ và nhãn thời gian cố định. BE nên tổng hợp theo đơn và kỳ đã thống nhất, gồm quy tắc đơn nào được tính doanh thu.

## 14. Thống kê bán hàng

Nhiệm vụ: tổng doanh thu, số lượng bán, số sản phẩm, đánh giá trung bình, biểu đồ doanh thu và top 5 sản phẩm.

Flow: mở thống kê → tải dữ liệu theo kỳ → hiển thị chỉ số, biểu đồ và bảng.
GET /api/seller/analytics?from=2026-12-01&to=2026-12-30 trả {revenue,unitsSold,productCount,averageRating,series:[{date,revenue}],topProducts:[Product]}.
FE hiện tính từ products, dùng giá hiện tại, biểu đồ cố định và nút 30 ngày chưa đổi kỳ.

## 15. Các phần giao diện phụ

Ngôn ngữ VI/EN được lưu ở máy, dịch một phần. Thông báo trên thanh đầu hiện chỉ hiện toast, không có danh sách thông báo. Hỗ trợ chỉ hiện hotline. Carousel đổi slide và banner lọc sản phẩm tại FE. Menu mobile, breadcrumb, modal và toast hoạt động tại FE. Các phần này chưa cần API nếu giữ hành vi hiện tại.

## Thứ tự tích hợp

1. Thống nhất định dạng ID, trạng thái, tiền VND và thời gian.
2. Tài khoản, hồ sơ, danh mục và sản phẩm.
3. Giỏ, tạo đơn, lịch sử, hủy và hoàn tồn.
4. Quản lý sản phẩm, xử lý đơn người bán.
5. Yêu thích, đánh giá, shop, thống kê và cài đặt.
6. Thay các state khởi tạo từ localStorage bằng dữ liệu API, thêm trạng thái loading/error và làm mới dữ liệu sau cập nhật.

## Điểm cần lưu ý khi triển khai

- Không dùng giá, tổng tiền hay số bán do FE gửi làm nguồn tính toán đơn hàng.
- Xử lý thay đổi tồn giữa lúc xem giỏ và xác nhận, tránh trừ hoặc hoàn kho lặp.
- Hiện seller chuyển Đang xác nhận → Đang giao → Hoàn thành, nhưng đơn mới được tạo ở Đang giao.
- Nút xóa sản phẩm hiện xóa ngay. Đơn cũ cần giữ snapshot tên, giá, đơn vị.
- Một số dữ liệu và nhãn là mẫu cố định. Chốt phạm vi thực tế trước khi dùng làm báo cáo kinh doanh.

## 16. Người bán xử lý đơn

Nhiệm vụ: xem thông tin người nhận, dòng hàng và xác nhận giao hàng.

Flow hiện tại: mở danh sách → xem chi tiết → nếu Đang xác nhận chọn xác nhận và giao → Đang giao → xác nhận đã giao → Hoàn thành. Đơn mới trong mã hiện đi thẳng vào Đang giao.

PATCH /api/seller/orders/{id}/status
Request {"status":"COMPLETED"}
Response 200 trả Order mới, ví dụ:
{"id":"FR123456","date":"2026-12-26T09:00:00Z","status":"COMPLETED","customer":{"name":"Minh Anh","email":"minhanh@email.com","phone":"0901234567","address":"12 Nguyễn Huệ, TP HCM"},"paymentMethod":"COD","note":"","items":[{"productId":1,"name":"Cam Navel Úc","price":89000,"quantity":2,"unit":"kg","emoji":"🍊"}],"subtotal":178000,"shippingFee":0,"total":178000}

FE thay đơn trong danh sách bằng response. Nếu trạng thái đã đổi ở nơi khác, BE trả 409 và trạng thái hiện tại để FE tải lại.

## Ánh xạ trạng thái và thanh toán

CONFIRMING = Đang xác nhận; SHIPPING = Đang giao; COMPLETED = Hoàn thành; CANCELLED = Đã hủy.
COD = Thanh toán khi nhận hàng; BANK_TRANSFER = Chuyển khoản ngân hàng. Đây là mã đề xuất, FE hiện dùng chuỗi tiếng Việt.

## Phạm vi kiểm tra

Đã đọc mã nguồn src/App.jsx và package.json. Chưa chạy trình duyệt hoặc kiểm thử tích hợp với BE. Không có server trong phần mã FE đã đọc. Các endpoint và mẫu response là đề xuất thiết kế.

## Trạng thái backend hiện tại

Các nhóm API đã được triển khai gồm catalog, guest checkout, xác thực tài khoản, giỏ hàng, đơn hàng người mua, hồ sơ/cài đặt, yêu thích/theo dõi, sản phẩm người bán, dashboard/analytics người bán và reviews. Các controller nghiệp vụ không còn bị giới hạn bởi profile `demo`; profile đó chỉ bật compatibility cho các test cũ không token. Ngoài `demo`, API riêng tư yêu cầu JWT và API `/api/seller/**` yêu cầu vai trò SELLER. Kiểm tra theo tài khoản: `tests/api/auth-accounts.ps1`.
