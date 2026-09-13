param(
    [string]$OutputPath = "backups/local-demo/smart_gym_management.sql"
)

$ErrorActionPreference = "Stop"
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$output = [IO.Path]::GetFullPath((Join-Path $repoRoot $OutputPath))
$outputDirectory = Split-Path -Parent $output

if (-not (Test-Path (Join-Path $repoRoot "docker-compose.yml"))) {
    throw "Khong tim thay docker-compose.yml trong repository."
}

New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null
$composeFile = Join-Path $repoRoot "docker-compose.yml"
$runningServices = @(docker compose -f $composeFile ps --services --status running)
if ($LASTEXITCODE -ne 0 -or $runningServices -notcontains "mysql") {
    throw "MySQL Docker service chua chay. Hay khoi dong bang: docker compose up -d mysql"
}

$dump = docker compose -f $composeFile exec -T mysql sh -c 'exec mysqldump --single-transaction --routines --triggers --events -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"'
if ($LASTEXITCODE -ne 0) {
    throw "Export database that bai."
}

$dump | Set-Content -LiteralPath $output -Encoding utf8

if (-not (Test-Path $output) -or (Get-Item $output).Length -eq 0) {
    throw "Export database khong tao duoc file dump hop le."
}

Write-Output "Da export database demo vao $OutputPath"
