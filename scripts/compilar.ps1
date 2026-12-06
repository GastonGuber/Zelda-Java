# Genera Zelda.jar (Java 8) con el codigo y los recursos del juego.
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $raiz

function Find-Javac {
    $enPath = Get-Command javac -ErrorAction SilentlyContinue
    if ($enPath) {
        return $enPath.Source
    }
    $busqueda = @(
        "$env:USERPROFILE\.cursor\extensions",
        "$env:USERPROFILE\.vscode\extensions",
        "C:\Program Files\Java",
        "C:\Program Files\Eclipse Adoptium",
        "C:\Program Files\Microsoft",
        "C:\Program Files\Amazon Corretto"
    )
    foreach ($carpeta in $busqueda) {
        if (-not (Test-Path $carpeta)) {
            continue
        }
        $hallado = Get-ChildItem $carpeta -Filter javac.exe -Recurse -ErrorAction SilentlyContinue |
            Select-Object -First 1
        if ($hallado) {
            return $hallado.FullName
        }
    }
    throw "No se encontro javac. Instala un JDK 8 o superior y volve a ejecutar este script."
}

$javac = Find-Javac
$jar = Join-Path (Split-Path $javac) "jar.exe"
if (-not (Test-Path $jar)) {
    throw "Se encontro javac pero no jar.exe en la misma carpeta: $javac"
}

$salida = Join-Path $raiz "build\clases"
if (Test-Path $salida) {
    Remove-Item $salida -Recurse -Force
}
New-Item -ItemType Directory -Path $salida | Out-Null

$fuentes = Get-ChildItem $raiz -Recurse -Filter *.java -File |
    Where-Object {
        $_.FullName -notmatch '\\build\\' -and
        $_.FullName -notmatch '\\bin\\' -and
        $_.FullName -notmatch '\\scripts\\'
    }
$lista = Join-Path $raiz "build\fuentes.txt"
# javac trata la barra invertida como escape dentro del archivo de argumentos.
$lineas = foreach ($fuente in $fuentes) { '"' + ($fuente.FullName -replace '\\', '/') + '"' }
$utf8 = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllLines($lista, $lineas, $utf8)

Write-Host "Compilando con $javac"
& $javac -encoding UTF-8 --release 8 -d $salida "@$lista"
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Copy-Item (Join-Path $raiz "imagenes") (Join-Path $salida "imagenes") -Recurse
New-Item -ItemType Directory -Path (Join-Path $salida "Datos\EspecificacionNiveles") -Force | Out-Null
Copy-Item (Join-Path $raiz "Datos\EspecificacionNiveles\*.txt") (Join-Path $salida "Datos\EspecificacionNiveles")
New-Item -ItemType Directory -Path (Join-Path $salida "Datos\Ranking") -Force | Out-Null
Copy-Item (Join-Path $raiz "Datos\Ranking\ranking.txt") (Join-Path $salida "Datos\Ranking")

$manifest = Join-Path $raiz "build\MANIFEST.MF"
[System.IO.File]::WriteAllText($manifest, "Main-Class: GUI.Programa`r`n`r`n", $utf8)

# El paquete Java es Sonidos/ y el juego pide los wav como sonidos/.
# En Windows son la misma carpeta; dentro del JAR las mayusculas se distinguen,
# asi que los wav se agregan aparte, con el nombre en minuscula.
$recursos = Join-Path $raiz "build\recursos"
$sonidosDestino = Join-Path $recursos "sonidos"
if (Test-Path $recursos) {
    Remove-Item $recursos -Recurse -Force
}
New-Item -ItemType Directory -Path $sonidosDestino -Force | Out-Null
Copy-Item (Join-Path $raiz "Sonidos\*.wav") $sonidosDestino
if (Test-Path (Join-Path $raiz "Sonidos\alternativo")) {
    Copy-Item (Join-Path $raiz "Sonidos\alternativo") (Join-Path $sonidosDestino "alternativo") -Recurse
}

$destino = Join-Path $raiz "Zelda.jar"
if (Test-Path $destino) {
    Remove-Item $destino -Force
}
& $jar cfm $destino $manifest -C $salida .
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
& $jar uf $destino -C $recursos sonidos
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Listo: $destino"
