# Script de arranque — RDAM Backend (PowerShell)
# Uso: .\start-dev.ps1

Write-Host "🚀 Iniciando RDAM Backend..." -ForegroundColor Cyan

# Forzar JDK 21 (Adoptium) si existe, para evitar incompatibilidades con JDK 24+
$adoptiumJdk21 = Get-ChildItem -Path "C:\Program Files\Eclipse Adoptium" -Directory -Filter "jdk-21*" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($adoptiumJdk21) {
    $env:JAVA_HOME = $adoptiumJdk21.FullName
    $env:Path = "$env:JAVA_HOME\bin;" + $env:Path
    Write-Host "☕ JDK: $env:JAVA_HOME" -ForegroundColor Yellow
}

# Leer .env y exportar variables
$envFile = Join-Path $PSScriptRoot ".env"
if (-Not (Test-Path $envFile)) {
    Write-Host "❌ Archivo .env no encontrado. Copiá .env.example como .env" -ForegroundColor Red
    exit 1
}

Get-Content $envFile | ForEach-Object {
    if ($_ -match "^\s*([^#][^=]*)=(.*)$") {
        $key = $matches[1].Trim()
        $value = $matches[2].Trim()
        [System.Environment]::SetEnvironmentVariable($key, $value, "Process")
    }
}

Write-Host "✅ Variables de entorno cargadas desde .env" -ForegroundColor Green
Write-Host ""
Write-Host "🗄️  DB:      $env:DB_URL" -ForegroundColor Gray
Write-Host "📦 Storage: $env:STORAGE_PROVIDER" -ForegroundColor Gray
Write-Host "🌐 URL:     http://localhost:$env:PORT" -ForegroundColor Gray
Write-Host "📄 Swagger: http://localhost:$env:PORT/api/docs" -ForegroundColor Gray
Write-Host ""

# Levantar con Maven
mvn spring-boot:run
