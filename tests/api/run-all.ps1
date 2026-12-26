param([string]$BaseUrl="http://localhost:8080/api")
$ErrorActionPreference="Stop"
. "$PSScriptRoot/helpers.ps1"
foreach($suite in @("catalog.ps1","profile.ps1","settings.ps1","favorites.ps1","follow.ps1","cart.ps1","orders.ps1","seller-products.ps1","analytics.ps1","auth-accounts.ps1")){
 Write-Host "Running $suite"
 . "$PSScriptRoot/$suite"
}
Write-Host "Running guest-checkout.ps1"
& "$PSScriptRoot/guest-checkout.ps1" -BaseUrl ($BaseUrl -replace '/api$','')
Write-Host "All API suites passed."
