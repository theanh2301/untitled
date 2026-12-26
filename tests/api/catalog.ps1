$p=Invoke-Api GET "/products?page=1&limit=3"
Assert-True ($p.items.Count -eq 3) "Pagination"
$id=$p.items[0].id
$null=Invoke-Api GET "/categories"
$null=Invoke-Api GET "/products/$id"
$null=Invoke-Api GET "/products/$id/related"
$null=Invoke-Api GET "/products/$id/reviews"
$null=Invoke-Api GET "/shops/$($p.items[0].shopId)"
$null=Invoke-Api GET "/shops/$($p.items[0].shopId)/products?sort=price_asc"
$null=Invoke-Api GET "/products?page=0" $null 400
$null=Invoke-Api GET "/products/999999" $null 404
$null=Invoke-Api GET "/shops/$($p.items[0].shopId)/products?sort=best_selling"
