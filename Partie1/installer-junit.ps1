# Telecharge JUnit 5 dans lib\junit.jar (Windows PowerShell)
$ErrorActionPreference = "Stop"
$version = "1.11.4"
$url = "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$version/junit-platform-console-standalone-$version.jar"
$sha256 = "b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc"
$lib = Join-Path $PSScriptRoot "lib"
$jar = Join-Path $lib "junit.jar"
$tmp = "$jar.tmp"

New-Item -ItemType Directory -Force -Path $lib | Out-Null
if ((Test-Path $jar) -and ((Get-FileHash $jar -Algorithm SHA256).Hash -eq $sha256)) {
    Write-Host "JUnit est deja installe."
    exit 0
}

Write-Host "Telechargement de JUnit $version..."
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Invoke-WebRequest -Uri $url -OutFile $tmp -UseBasicParsing
if ((Get-FileHash $tmp -Algorithm SHA256).Hash -ne $sha256) {
    Remove-Item $tmp
    throw "Le fichier telecharge est incorrect. Relancez le script."
}
Move-Item -Force $tmp $jar
Write-Host "JUnit installe dans $jar"
