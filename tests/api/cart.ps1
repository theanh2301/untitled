$id=(Invoke-Api GET "/products?limit=1").items[0].id
$null=Invoke-Api GET "/cart"
$c=Invoke-Api POST "/cart/items" @{productId=$id;quantity=1}
Assert-True ($c.totalQuantity -ge 1) "Cart quantity"
$null=Invoke-Api PATCH "/cart/items/$id" @{quantity=2;selected=$false}
$null=Invoke-Api DELETE "/cart/items/$id"
$null=Invoke-Api POST "/cart/items" @{productId=$id;quantity=999999} 409
