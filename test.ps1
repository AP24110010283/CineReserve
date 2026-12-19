$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$PSScriptRoot/build.ps1"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    . "$PSScriptRoot/java-tools.ps1"
    New-Item -ItemType Directory test-results -Force | Out-Null
    foreach ($suite in @('AcceptanceTestSuite','PasswordSecurityTest','ConcurrencyEngineTest','BookingIntegrityTest','AuditoriumRegressionTest','SeatScreenSmokeTest')) {
        $testDb = Join-Path ([IO.Path]::GetTempPath()) ('cinereserve-test-' + [guid]::NewGuid().ToString() + '.db')
        try {
            Write-Host "Running $suite"
            & "$jdk/bin/java.exe" '--enable-native-access=ALL-UNNAMED,javafx.graphics' '-Dfile.encoding=UTF-8' "-Dcineseat.db.path=$testDb" @fxArgs -ea -cp $classPath "test.$suite" 2>&1 | Tee-Object -FilePath "test-results/$suite.txt"
            if ($LASTEXITCODE -ne 0) { throw "$suite failed." }
        } finally {
            if (Test-Path -LiteralPath $testDb) { Remove-Item -LiteralPath $testDb }
        }
    }
    Write-Host 'All V4 test suites passed.'
} catch { Write-Error $_; exit 1 } finally { Pop-Location }
