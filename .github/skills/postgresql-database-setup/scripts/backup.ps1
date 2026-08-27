<#
.SYNOPSIS
    Sauvegarde une base PostgreSQL (conteneur Docker) via pg_dump au format custom.
.EXAMPLE
    .\backup.ps1 -Database ecotrack_db
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Database,

    [string]$Service = "postgres",
    [string]$User = $env:POSTGRES_APP_USER,
    [string]$OutputDir = ".\backups"
)

if (-not $User) {
    throw "Utilisateur non fourni : passez -User ou définissez POSTGRES_APP_USER."
}

New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
$timestamp = Get-Date -Format "yyyy-MM-dd_HHmmss"
$outputFile = Join-Path $OutputDir "${Database}_${timestamp}.dump"

Write-Host "Sauvegarde de '$Database' vers $outputFile..."
docker compose exec -T $Service pg_dump -U $User -d $Database -Fc > $outputFile

if ($LASTEXITCODE -ne 0) {
    throw "Échec de pg_dump (code $LASTEXITCODE)."
}

Write-Host "Sauvegarde terminée : $outputFile"
