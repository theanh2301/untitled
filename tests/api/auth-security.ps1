$script:ApiHeaders=$null
$null=Invoke-Api GET "/auth/me" $null 401
$null=Invoke-Api GET "/cart" $null 401
$suffix=[Guid]::NewGuid().ToString("N").Substring(0,12)
$null=Invoke-Api POST "/auth/register" @{username="secured_buyer_$suffix";email="secured_buyer_$suffix@example.test";password="FreshlyPass123!";fullName="Secured Buyer"} 201
$buyer=Invoke-Api POST "/auth/login" @{login="secured_buyer_$suffix";password="FreshlyPass123!"}
$script:ApiHeaders=@{Authorization="Bearer $($buyer.accessToken)"}
$null=Invoke-Api GET "/cart"
$null=Invoke-Api GET "/seller/products" $null 401
$null=Invoke-Api POST "/auth/register" @{username="secured_seller_$suffix";email="secured_seller_$suffix@example.test";password="FreshlyPass123!";fullName="Secured Seller";role="SELLER"} 201
$seller=Invoke-Api POST "/auth/login" @{login="secured_seller_$suffix";password="FreshlyPass123!"}
$script:ApiHeaders=@{Authorization="Bearer $($seller.accessToken)"}
$null=Invoke-Api GET "/seller/products"
$script:ApiHeaders=$null
Write-Host "PASS non-demo authentication and role enforcement"
