<#
.SYNOPSIS
    Restaure une base PostgreSQL (conteneur Docker) depuis un dump pg_dump (-Fc).
    Demande confirmation avant d'écraser des données existantes.
.EXAMPLE
    .\restore.ps1 -Database ecotrack_db -DumpFile .\backups\ecotrack_db_2026-08-27.dump
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Database,

    [Parameter(Mandatory = $true)]
    [string]$DumpFile,

    [string]$Service = "postgres",
    [string]$User = $env:POSTGRES_SUPERUSER
)

if (-not $User) {
    throw "Utilisateur non fourni : passez -User ou définissez POSTGRES_SUPERUSER."
}

if (-not (Test-Path $DumpFile)) {
    throw "Fichier de dump introuvable : $DumpFile"
}

$confirmation = Read-Host "Cette opération va écraser les données existantes de '$Database'. Continuer ? (o/N)"
if ($confirmation -ne "o") {
    Write-Host "Annulé."
    exit 0
}

Write-Host "Restauration de '$Database' depuis $DumpFile..."
Get-Content $DumpFile -Raw -Encoding Byte | docker compose exec -T $Service pg_restore -U $User -d $Database --clean --if-exists

if ($LASTEXITCODE -ne 0) {
    throw "Échec de pg_restore (code $LASTEXITCODE)."
}

Write-Host "Restauration terminée."
