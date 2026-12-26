$id=(Invoke-Api GET "/products?limit=1").items[0].id
$shop=(Invoke-Api GET "/products/$id").shopId
$null=Invoke-Api PUT "/shops/$shop/follow"
Assert-True ((Invoke-Api GET "/shops/$shop").following) "Following state"
$null=Invoke-Api DELETE "/shops/$shop/follow"
