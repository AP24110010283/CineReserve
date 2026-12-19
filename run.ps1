$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    . "$PSScriptRoot/java-tools.ps1"
    if (!(Test-Path 'bin/app/Main.class')) {
        & powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$PSScriptRoot/build.ps1"
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    & "$jdk/bin/java.exe" '--enable-native-access=ALL-UNNAMED,javafx.graphics' '-Dfile.encoding=UTF-8' @fxArgs -cp $classPath app.Main @args
    exit $LASTEXITCODE
} finally { Pop-Location }
