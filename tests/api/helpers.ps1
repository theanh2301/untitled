function Invoke-Api {
 param([string]$Method,[string]$Path,$Body=$null,[int]$Expected=200)
 $argsMap=@{Uri=($BaseUrl+$Path);Method=$Method;SkipHttpErrorCheck=$true}
 if($null -ne $Body){$argsMap.Body=($Body|ConvertTo-Json -Depth 12 -Compress);$argsMap.ContentType="application/json"}
 $response=Invoke-WebRequest @argsMap
 if([int]$response.StatusCode -ne $Expected){throw "$Method $Path expected $Expected got $($response.StatusCode): $($response.Content)"}
 Write-Output "PASS $Method $Path" | Write-Host
 if($response.Content){return ($response.Content|ConvertFrom-Json)}
}
function Assert-True($Condition,[string]$Message){if(-not $Condition){throw $Message}}
