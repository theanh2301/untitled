function Invoke-Api {
 param([string]$Method,[string]$Path,$Body=$null,[int]$Expected=200)
 $argsMap=@{Uri=($BaseUrl+$Path);Method=$Method;UseBasicParsing=$true}
 if($script:ApiHeaders){$argsMap.Headers=$script:ApiHeaders}
 if($null -ne $Body){$argsMap.Body=($Body|ConvertTo-Json -Depth 12 -Compress);$argsMap.ContentType="application/json"}
 try{$response=Invoke-WebRequest @argsMap;$status=[int]$response.StatusCode;$content=$response.Content}
 catch{
  if(-not $_.Exception.Response){throw}
  $status=[int]$_.Exception.Response.StatusCode
  $reader=New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
  $content=$reader.ReadToEnd();$reader.Dispose()
 }
 if($status -ne $Expected){throw "$Method $Path expected $Expected got $status`: $content"}
 Write-Output "PASS $Method $Path" | Write-Host
 if($content){return ($content|ConvertFrom-Json)}
}
function Assert-True($Condition,[string]$Message){if(-not $Condition){throw $Message}}
