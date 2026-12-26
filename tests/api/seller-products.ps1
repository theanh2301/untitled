$null=Invoke-Api GET "/seller/products?stock=low"
$category=(Invoke-Api GET "/categories")[0].name
$p=Invoke-Api POST "/seller/products" @{name="Test fruit";category=$category;price=10000;stock=20;unit="kg"} 201
$null=Invoke-Api PATCH "/seller/products/$($p.id)" @{price=12000;stock=15}
$null=Invoke-Api DELETE "/seller/products/$($p.id)" $null 204
