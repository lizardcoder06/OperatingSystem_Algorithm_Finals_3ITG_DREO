$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    # Compile into a dedicated folder; package only application classes in the JAR.
    New-Item -ItemType Directory -Force bin/simulator-build, dist | Out-Null
    $sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
    javac --release 11 -d bin/simulator-build $sources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    jar --create --file dist/Simulator.jar --main-class ui.MainFrame -C bin/simulator-build .
    if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed.' }
    Write-Output 'Built dist/Simulator.jar. Run with: java -jar dist/Simulator.jar'
} finally { Pop-Location }
