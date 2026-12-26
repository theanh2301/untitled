$suffix=[Guid]::NewGuid().ToString("N").Substring(0,12)
$buyer=Invoke-Api POST "/auth/register" @{username="buyer_$suffix";email="buyer_$suffix@example.test";password="FreshlyPass123!";fullName="Account Buyer"} 201
$badLogin=Invoke-Api POST "/auth/login" @{login="buyer_$suffix";password="wrong-password"} 401
$login=Invoke-Api POST "/auth/login" @{login="buyer_$suffix@example.test";password="FreshlyPass123!"}
Assert-True ($login.accessToken -and $login.user.role -eq "BUYER") "Buyer login returns token and role"
$script:ApiHeaders=@{Authorization="Bearer $($login.accessToken)"}
$me=Invoke-Api GET "/auth/me"
Assert-True ($me.email -eq "buyer_$suffix@example.test") "Authenticated account identity"
$profile=Invoke-Api PATCH "/me" @{name="Account Buyer Updated";phone="0901234567"}
Assert-True ($profile.name -eq "Account Buyer Updated") "Account profile update"
$settings=Invoke-Api PATCH "/me/settings" @{promotions=$true;emailUpdates=$false}
Assert-True ($settings.promotions -eq $true -and $settings.emailUpdates -eq $false) "Account settings persist"
$seller=Invoke-Api POST "/auth/register" @{username="seller_$suffix";email="seller_$suffix@example.test";password="FreshlyPass123!";fullName="Account Seller";role="SELLER"} 201
$sellerLogin=Invoke-Api POST "/auth/login" @{login="seller_$suffix";password="FreshlyPass123!"}
$script:ApiHeaders=@{Authorization="Bearer $($sellerLogin.accessToken)"}
$category=(Invoke-Api GET "/categories")[0].name
$product=Invoke-Api POST "/seller/products" @{name="Account fruit $suffix";category=$category;price=25000;stock=12;unit="kg"} 201
Assert-True ($product.shopId -eq $seller.user.id) "Seller owns created product"
$null=Invoke-Api GET "/seller/dashboard?days=7"
$script:ApiHeaders=@{Authorization="Bearer $($login.accessToken)"}
$cart=Invoke-Api POST "/cart/items" @{productId=$product.id;quantity=2}
Assert-True ($cart.totalQuantity -eq 2) "Buyer cart is linked to account"
$null=Invoke-Api PUT "/me/favorites/$($product.id)" $null 204
$favorites=Invoke-Api GET "/me/favorites"
Assert-True (@($favorites.items | Where-Object id -eq $product.id).Count -eq 1) "Buyer favorites are linked to account"
$null=Invoke-Api PUT "/shops/$($product.shopId)/follow"
$null=Invoke-Api GET "/shops/$($product.shopId)"
$order=Invoke-Api POST "/orders" @{items=@(@{productId=$product.id;quantity=1});customer=@{name="Account Buyer";email="buyer_$suffix@example.test";phone="0901234567";address="Account test address"};paymentMethod="COD";note=""} 201
$mine=Invoke-Api GET "/me/orders?status=all"
Assert-True (@($mine.items | Where-Object id -eq $order.id).Count -eq 1) "Buyer order history is account scoped"
$script:ApiHeaders=@{Authorization="Bearer $($sellerLogin.accessToken)"}
$sellerOrders=Invoke-Api GET "/seller/orders?status=all"
Assert-True (@($sellerOrders.items | Where-Object id -eq $order.id).Count -eq 1) "Seller sees orders containing owned products"
$null=Invoke-Api PATCH "/seller/orders/$($order.id)/status" @{status="SHIPPING"}
$done=Invoke-Api PATCH "/seller/orders/$($order.id)/status" @{status="COMPLETED"}
Assert-True ($done.status -eq "COMPLETED") "Seller can complete owned-product order"
$script:ApiHeaders=@{Authorization="Bearer $($login.accessToken)"}
$null=Invoke-Api POST "/orders/$($order.id)/reviews" @{score=5;text="Fresh fruit"}
$script:ApiHeaders=$null
Write-Host "PASS authenticated buyer and seller flows"
