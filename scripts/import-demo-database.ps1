param(
    [Parameter(Mandatory = $true)]
    [string]$InputPath
)

$ErrorActionPreference = "Stop"
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$input = [IO.Path]::GetFullPath((Join-Path $repoRoot $InputPath))
$composeFile = Join-Path $repoRoot "docker-compose.yml"

if (-not (Test-Path -LiteralPath $input)) {
    throw "Khong tim thay file SQL dump: $InputPath"
}

docker compose -f $composeFile up -d mysql | Out-Null
if ($LASTEXITCODE -ne 0) {
    throw "Khong khoi dong duoc MySQL Docker service."
}

Get-Content -LiteralPath $input -Raw |
    docker compose -f $composeFile exec -T mysql sh -c 'exec mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"'

if ($LASTEXITCODE -ne 0) {
    throw "Import database that bai."
}

Write-Output "Da import database demo tu $InputPath"
