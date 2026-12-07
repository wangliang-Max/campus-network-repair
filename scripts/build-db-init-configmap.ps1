# Regenerate k8s/09-db-init-configmap.yaml from database/schema.sql and database/seed.sql.
# Usage: powershell -ExecutionPolicy Bypass -File scripts/build-db-init-configmap.ps1
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$schemaPath = Join-Path $repo 'database\schema.sql'
$seedPath = Join-Path $repo 'database\seed.sql'
$targetPath = Join-Path $repo 'k8s\09-db-init-configmap.yaml'

function ConvertTo-YamlBlock {
    param([string]$Text)
    $lines = ($Text -replace "`r`n", "`n") -split "`n"
    while ($lines.Count -gt 0 -and $lines[-1] -eq '') {
        $lines = $lines[0..($lines.Count - 2)]
    }
    ($lines | ForEach-Object { '    ' + $_ }) -join "`n"
}

$schema = [System.IO.File]::ReadAllText($schemaPath, [System.Text.Encoding]::UTF8)
$seed = [System.IO.File]::ReadAllText($seedPath, [System.Text.Encoding]::UTF8)

$content = @(
    'apiVersion: v1'
    'kind: ConfigMap'
    'metadata:'
    '  name: g18-db-init'
    '  namespace: enterprise-g18'
    'data:'
    '  schema.sql: |'
    (ConvertTo-YamlBlock $schema)
    '  seed.sql: |'
    (ConvertTo-YamlBlock $seed)
    ''
) -join "`n"

[System.IO.File]::WriteAllText($targetPath, $content, (New-Object System.Text.UTF8Encoding($false)))
Write-Host "Generated $targetPath"
