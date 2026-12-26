param([string]$BaseUrl = "http://localhost:8080/api")
$ErrorActionPreference = "Stop"
$checks = @(
    @{Path="/categories"; Status=200},
    @{Path="/products?page=1&limit=3"; Status=200},
    @{Path="/products?search=nonexistentfruitxyz"; Status=200},
    @{Path="/products/1"; Status=200},
    @{Path="/products/1/related"; Status=200},
    @{Path="/shops/1"; Status=200},
    @{Path="/shops/1/products?sort=price_asc&limit=3"; Status=200},
    @{Path="/products/999999"; Status=404},
    @{Path="/products?page=0"; Status=400},
    @{Path="/shops/1/products?sort=invalid"; Status=400}
)
foreach ($check in $checks) {
    $response = Invoke-WebRequest -Uri ($BaseUrl + $check.Path) -SkipHttpErrorCheck
    if ($response.StatusCode -ne $check.Status) {
        throw "$($check.Path): expected $($check.Status), got $($response.StatusCode)"
    }
    if ($check.Path -like "/products?search=nonexistent*") {
        $body = $response.Content | ConvertFrom-Json
        if ($body.total -ne 0) { throw "Expected empty results" }
    }
    Write-Output "PASS $($check.Path)"
}
