# Inicia o PostgreSQL local e a aplicacao Spring Boot do Linha Fina.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHome = Get-ChildItem (Join-Path $root '.tools\jdk\jdk-*') -Directory | Select-Object -First 1
$maven = Get-ChildItem (Join-Path $root '.tools\maven\*\bin\mvn.cmd') -File | Select-Object -First 1
$pgBin = Join-Path $root '.tools\postgresql\pgsql\bin'
$pgData = Join-Path $root 'backend\data\postgresql'

if (-not $javaHome -or -not $maven -or -not (Test-Path $pgBin)) {
    throw 'Ferramentas locais nao encontradas. Consulte backend/README.md.'
}

if (-not (Get-NetTCPConnection -State Listen -LocalPort 5432 -ErrorAction SilentlyContinue)) {
    & (Join-Path $pgBin 'pg_ctl.exe') -D $pgData -l (Join-Path $root 'backend\data\postgresql.log') -w start
    if ($LASTEXITCODE -ne 0) { throw 'Nao foi possivel iniciar o PostgreSQL.' }
}

$env:JAVA_HOME = $javaHome.FullName
if (Get-NetTCPConnection -State Listen -LocalPort 8080 -ErrorAction SilentlyContinue) {
    Write-Output 'A porta 8080 esta ocupada. A aplicacao usara a porta 8090.'
    $env:SERVER_PORT = '8090'
} else {
    $env:SERVER_PORT = '8080'
}

Write-Output "Linha Fina: http://localhost:$env:SERVER_PORT/login"
& $maven.FullName -f (Join-Path $root 'backend\pom.xml') spring-boot:run
