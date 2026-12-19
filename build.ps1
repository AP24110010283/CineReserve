$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    . "$PSScriptRoot/java-tools.ps1"
    if (!(Test-Path 'lib/sqlite-jdbc-3.49.1.0.jar')) { throw 'SQLite driver missing from lib.' }
    New-Item -ItemType Directory -Path bin -Force | Out-Null
    $sources = Get-ChildItem -LiteralPath src -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
    $argFile = Join-Path $PSScriptRoot 'sources.txt'
    [IO.File]::WriteAllLines($argFile, $sources, [Text.UTF8Encoding]::new($false))
    Write-Host "Building CineReserve with $jdk"
    & "$jdk/bin/javac.exe" -encoding UTF-8 @fxArgs -cp 'lib/sqlite-jdbc-3.49.1.0.jar;src' -d bin "@$argFile"
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. See the errors above.' }
    Remove-Item -LiteralPath $argFile
    Write-Host 'BUILD SUCCESSFUL'
} catch { Write-Error $_; exit 1 } finally { Pop-Location }
