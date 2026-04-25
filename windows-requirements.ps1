# Smart Campus API - Windows dependency setup
# Run in PowerShell (preferably as Administrator):
#   powershell -ExecutionPolicy Bypass -File .\windows-requirements.ps1

$ErrorActionPreference = "Stop"

Write-Host "Checking winget..." -ForegroundColor Cyan
if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
    throw "winget was not found. Install App Installer from Microsoft Store first."
}

Write-Host "Installing OpenJDK 17..." -ForegroundColor Cyan
winget install --id EclipseAdoptium.Temurin.17.JDK --silent --accept-package-agreements --accept-source-agreements

Write-Host "Installing Maven..." -ForegroundColor Cyan
winget install --id Apache.Maven --silent --accept-package-agreements --accept-source-agreements

Write-Host "Refreshing PATH for current session..." -ForegroundColor Cyan
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

Write-Host "Verifying Java and Maven..." -ForegroundColor Cyan
java -version
mvn -v

Write-Host ""
Write-Host "Dependencies are ready. You can now run:" -ForegroundColor Green
Write-Host "  mvn clean package"
Write-Host "  mvn exec:java"
