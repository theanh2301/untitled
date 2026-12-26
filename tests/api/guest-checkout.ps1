param([string]$BaseUrl = "http://localhost:18765")
$ErrorActionPreference = "Stop"
if (([uri]$BaseUrl).Host -notin @("localhost","127.0.0.1")) { throw "Chỉ chạy trên máy cục bộ vì test tạo đơn hàng." }
function Send-GuestRequest($Path, $Body, $Expected) {
    $json = ConvertTo-Json -InputObject $Body -Depth 8 -Compress
    try {
        $response = Invoke-WebRequest -Uri "$BaseUrl$Path" -Method Post -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($json)) -UseBasicParsing
        $status = [int]$response.StatusCode; $content = $response.Content
    } catch {
        if (-not $_.Exception.Response) { throw }
        $status = [int]$_.Exception.Response.StatusCode
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $content = $reader.ReadToEnd(); $reader.Dispose()
    }
    if ($status -ne $Expected) { throw "$Path : expected $Expected, received $status ($content)" }
    if ($content) { return ($content | ConvertFrom-Json) }
}
$products = Invoke-RestMethod "$BaseUrl/api/products?limit=100"
$product = $products.items | Where-Object { $_.stock -ge 3 } | Select-Object -First 1
if (!$product) { throw "Không có sản phẩm đủ tồn kho." }
$line = @{productId=$product.id; quantity=1}
$quote = Send-GuestRequest "/api/guest/cart/quote" @{items=@($line,$line)} 200
if ($quote.items.Count -ne 1 -or $quote.items[0].quantity -ne 2 -or $quote.total -ne (2 * $product.price)) { throw "Sai tổng tiền." }
$null = Send-GuestRequest "/api/guest/cart/quote" @{items=@()} 400
$null = Send-GuestRequest "/api/guest/cart/quote" @{items=@(@{productId=$product.id;quantity=0})} 400
$null = Send-GuestRequest "/api/guest/cart/quote" @{items=@(@{productId=$product.id;quantity=10000})} 409
$null = Send-GuestRequest "/api/guest/cart/quote" @{items=@(@{productId=2147483647;quantity=1})} 404
$customer = @{name="Khach test";email="test@example.com";phone="0123456789";address="Dia chi test"}
$null = Send-GuestRequest "/api/guest/orders" @{items=@($line);customer=$customer;paymentMethod="INVALID"} 400
$order = Send-GuestRequest "/api/guest/orders" @{items=@($line);customer=$customer;paymentMethod="COD"} 201
if (!$order.id -or $order.total -ne $product.price) { throw "Đơn hàng không hợp lệ." }
$after = Invoke-RestMethod "$BaseUrl/api/products/$($product.id)"
if ($after.stock -ne ($product.stock - 1)) { throw "Tồn kho chưa cập nhật." }
"PASS: quote, gộp dòng, dữ liệu sai, tồn kho, không tìm thấy, thanh toán và tạo đơn."

