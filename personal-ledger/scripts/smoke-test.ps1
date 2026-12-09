param(
    [string]$BaseUrl = 'http://localhost:8080'
)

$ErrorActionPreference = 'Stop'
$script:failed = 0

function Call-Api {
    param([string]$Method, [string]$Path, [string]$Token, $Body)
    $headers = @{}
    if ($Token) { $headers['Authorization'] = "Bearer $Token" }
    $request = @{ Uri = "$BaseUrl$Path"; Method = $Method; Headers = $headers; UseBasicParsing = $true; TimeoutSec = 20 }
    if ($null -ne $Body) {
        $request['ContentType'] = 'application/json; charset=utf-8'
        $request['Body'] = ($Body | ConvertTo-Json -Compress)
    }
    try {
        $response = Invoke-WebRequest @request
        [pscustomobject]@{ Status = [int]$response.StatusCode; Body = ($response.Content | ConvertFrom-Json) }
    } catch {
        $status = 0
        if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
        [pscustomobject]@{ Status = $status; Body = $null }
    }
}

function Check {
    param([string]$Name, $Result, [int]$Expected)
    $ok = $Result.Status -eq $Expected
    if (-not $ok) { $script:failed++ }
    $flag = if ($ok) { 'PASS' } else { 'FAIL' }
    Write-Output ("[{0}] {1} -> HTTP {2} (expected {3})" -f $flag, $Name, $Result.Status, $Expected)
}

$login = Call-Api 'POST' '/api/auth/login' $null @{ username = 'demo'; password = '123456' }
Check 'demo login' $login 200
$token = $login.Body.data.token

Check 'categories' (Call-Api 'GET' '/api/categories' $token $null) 200
Check 'no token -> 401' (Call-Api 'GET' '/api/bills' $null $null) 401

$month = Get-Date -Format 'yyyy-MM'
$today = Get-Date -Format 'yyyy-MM-dd'
$created = Call-Api 'POST' '/api/bills' $token @{
    type = 'EXPENSE'; categoryId = 1; amount = 28.50; billDate = $today; remark = 'smoke test'
}
Check 'create bill' $created 200
$billId = $created.Body.data.id

Check 'list bills' (Call-Api 'GET' "/api/bills?month=$month" $token $null) 200
Check 'stats' (Call-Api 'GET' "/api/stats?month=$month" $token $null) 200
Check 'update bill' (Call-Api 'PUT' "/api/bills/$billId" $token @{
    type = 'EXPENSE'; categoryId = 2; amount = 30.00; billDate = $today; remark = 'smoke test updated'
}) 200
Check 'delete bill' (Call-Api 'DELETE' "/api/bills/$billId" $token $null) 200

if ($script:failed -gt 0) {
    Write-Output "FAILED: $($script:failed) case(s)"
    exit 1
}
Write-Output 'ALL PASSED'
