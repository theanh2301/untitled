$id=(Invoke-Api GET "/products?limit=1").items[0].id
$body=@{items=@(@{productId=$id;quantity=1});customer=@{name="Demo";email="demo@example.test";phone="0901234567";address="Demo address"};paymentMethod="COD";note=""}
$o=Invoke-Api POST "/orders" $body 201
Assert-True ($o.status -eq "CONFIRMING") "New order status"
$null=Invoke-Api GET "/orders/$($o.id)"
$null=Invoke-Api GET "/me/orders?status=all"
$null=Invoke-Api GET "/seller/orders?status=all"
$null=Invoke-Api PATCH "/seller/orders/$($o.id)/status" @{status="SHIPPING"}
$null=Invoke-Api PATCH "/seller/orders/$($o.id)/status" @{status="COMPLETED"}
$null=Invoke-Api POST "/orders/$($o.id)/reviews" @{score=5;text="Fresh"}
$null=Invoke-Api POST "/orders/$($o.id)/reviews" @{score=5;text="Fresh"} 409
$o2=Invoke-Api POST "/orders" $body 201
$null=Invoke-Api POST "/orders/$($o2.id)/cancel"
$null=Invoke-Api POST "/orders/$($o2.id)/cancel" $null 409
