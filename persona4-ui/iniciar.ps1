param(
    [switch]$Pruebas,
    [switch]$SoloBase,
    [switch]$SinConexion
)
$ErrorActionPreference = 'Stop'
$javaAnterior = $env:JAVA_HOME
Push-Location -LiteralPath $PSScriptRoot
try {
    # El ajuste de JAVA_HOME termina al salir de este proceso.
    if (-not (Test-Path -LiteralPath "$env:JAVA_HOME\bin\javac.exe")) {
        $compilador = Get-Command javac.exe -ErrorAction SilentlyContinue
        if (Test-Path -LiteralPath 'C:\Program Files\Java\jdk-24\bin\javac.exe') {
            $env:JAVA_HOME = 'C:\Program Files\Java\jdk-24'
        } elseif ($compilador) {
            $env:JAVA_HOME = Split-Path (Split-Path $compilador.Source)
        } else {
            throw 'Se requiere un JDK 17 o posterior. Indica su carpeta en JAVA_HOME.'
        }
    }
    $opciones = @()
    if ($SinConexion) { $opciones += '-o' }

    # Primero se usan los archivos del equipo. En master se lee la revision local auditada.
    $revision = '6c1fa6e73b84e4dcef968acb0a74890977061bcb'
    $algoritmos = '..\OptimizadorLogisticoEDAII\src\algorithms'
    if ($SoloBase) {
        $opciones += '-P!equipo,!expansion'
    } elseif (Test-Path -LiteralPath "$algoritmos\RecorridoDFS.java") {
        Write-Host 'Recorridos del proyecto local.'
    } else {
        $hayRevision = $false
        if (Get-Command git.exe -ErrorAction SilentlyContinue) {
            try {
                git --no-optional-locks cat-file -e $revision 2>$null
                $hayRevision = ($LASTEXITCODE -eq 0)
            } catch {
                # Una copia de la carpeta sin .git puede abrir el visor base.
                $hayRevision = $false
            }
        }
        if ($hayRevision) {
            New-Item -Path 'target' -ItemType Directory -Force | Out-Null
            $zip = Join-Path $PSScriptRoot 'target\algoritmos-6c1fa6e.zip'
            if (-not (Test-Path -LiteralPath $zip)) {
                git --no-optional-locks -C .. archive --format=zip --output=$zip "$($revision):OptimizadorLogisticoEDAII/src" -- algorithms/AdaptadorGrafo.java algorithms/ColaPropia.java algorithms/RecorridoBFS.java algorithms/RecorridoDFS.java algorithms/RedAdyacencia.java
                if ($LASTEXITCODE -ne 0) { throw 'No se pudo leer la revision de los recorridos.' }
            }
            $opciones += '-Precorridos'
            Write-Host 'BFS y DFS del equipo, revision local 6c1fa6e.'
        } else {
            Write-Host 'La revision del equipo no esta disponible. Se usara el visor base.'
        }
    }
    if ($Pruebas) { $opciones += 'test' } else { $opciones += 'javafx:run' }
    & mvn.cmd @opciones
    if ($LASTEXITCODE -ne 0) { throw 'Maven no pudo completar la tarea. Revisa el mensaje anterior.' }
} finally {
    $env:JAVA_HOME = $javaAnterior
    Pop-Location
}
