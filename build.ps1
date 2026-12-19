# Script de build e empacotamento - Personal Assistant
$ErrorActionPreference = "Stop"

Write-Host "==> 1. Encerrando processo antigo (se estiver aberto)..." -ForegroundColor Cyan
Stop-Process -Name "PersonalAssistant" -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 500

Write-Host "==> 2. Compilando projeto com Maven..." -ForegroundColor Cyan
mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "Erro no build do Maven. Abortando." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "==> 3. Preparando target\dist-input..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path "target\dist-input" | Out-Null
Copy-Item "target\*-runner.jar" "target\dist-input\app.jar" -Force

Write-Host "==> 4. Limpando pasta dist antiga..." -ForegroundColor Cyan
if (Test-Path "dist") {
    Remove-Item -Recurse -Force "dist"
}

Write-Host "==> 5. Gerando executavel com jpackage..." -ForegroundColor Cyan
jpackage `
  --type app-image `
  --name "PersonalAssistant" `
  --input "target\dist-input" `
  --main-jar "app.jar" `
  --dest "dist"

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nBuild concluido com sucesso! Executavel em: dist\PersonalAssistant\PersonalAssistant.exe" -ForegroundColor Green
} else {
    Write-Host "`nErro ao executar o jpackage." -ForegroundColor Red
    exit $LASTEXITCODE
}