$null=Invoke-Api GET "/seller/dashboard?days=7"
$today=Get-Date -Format "yyyy-MM-dd"
$null=Invoke-Api GET "/seller/analytics?from=$today&to=$today"
