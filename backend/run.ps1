$ErrorActionPreference = "Stop"
$backendDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$certDir = Join-Path $backendDir "certs"
$keystorePath = Join-Path $certDir "localhost.p12"

# Localiza keytool.exe aunque solo este javapath en PATH
function Resolve-Keytool {
  $cmd = Get-Command keytool -ErrorAction SilentlyContinue
  if ($cmd) { return $cmd.Source }
  if ($env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME "bin\keytool.exe"
    if (Test-Path $candidate) { return $candidate }
  }
  $found = Get-ChildItem "C:\Program Files\Java" -Recurse -Filter "keytool.exe" -ErrorAction SilentlyContinue |
    Select-Object -First 1 -ExpandProperty FullName
  if ($found) { return $found }
  throw "No se encontró keytool.exe. Comprueba que tienes un JDK instalado o define JAVA_HOME."
}

# Lee SSL_KEYSTORE_PASSWORD de .env si existe; si no, usa "changeit"
$keystorePass = "changeit"
$envFile = Join-Path (Split-Path -Parent $backendDir) ".env"
if (Test-Path $envFile) {
  foreach ($line in Get-Content $envFile) {
    if ($line -match '^\s*SSL_KEYSTORE_PASSWORD\s*=\s*(.+)\s*$') {
      $val = $Matches[1].Trim().Trim('"').Trim("'")
      if ($val) { $keystorePass = $val }
    }
  }
}

# Genera certificado SSL local autofirmado la primera vez (ignorado por Git)
if (-not (Test-Path $keystorePath)) {
  $keytool = Resolve-Keytool
  New-Item -ItemType Directory -Force -Path $certDir | Out-Null
  Write-Host "Generando certificado SSL local en backend/certs/localhost.p12..."
  & $keytool -genkeypair `
    -alias vulnfollowup `
    -keyalg RSA `
    -keysize 2048 `
    -storetype PKCS12 `
    -keystore $keystorePath `
    -storepass $keystorePass `
    -validity 365 `
    -dname "CN=localhost, OU=VulnFollowUp, O=DAM2, L=Madrid, C=ES" `
    -ext "SAN=dns:localhost,ip:127.0.0.1"
  if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

Write-Host "Iniciando Spring Boot sobre HTTPS (https://localhost:8443)..."
Set-Location $backendDir
.\mvnw.cmd spring-boot:run
