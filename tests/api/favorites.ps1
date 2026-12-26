$id=(Invoke-Api GET "/products?limit=1").items[0].id
$null=Invoke-Api PUT "/me/favorites/$id" $null 204
$null=Invoke-Api GET "/me/favorites"
$null=Invoke-Api DELETE "/me/favorites/$id" $null 204
