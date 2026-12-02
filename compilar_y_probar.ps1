New-Item -ItemType Directory -Force -Path bin | Out-Null
$archivos = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin $archivos
if ($LASTEXITCODE -ne 0) {
    Write-Error "Error de compilación."
    exit 1
}
java -cp bin com.quitodrop.tests.PruebasSistema
