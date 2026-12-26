$id=(Invoke-Api GET "/products?limit=1").items[0].id
$null=Invoke-Api GET "/me/settings"
$null=Invoke-Api PATCH "/me/settings" @{promotions=$true}
