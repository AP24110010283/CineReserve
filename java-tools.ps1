$ErrorActionPreference = 'Stop'
function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path -LiteralPath "$env:JAVA_HOME/bin/javac.exe")) { return $env:JAVA_HOME }
    foreach ($folder in @("$env:ProgramFiles/Java", "$env:ProgramFiles/Eclipse Adoptium", "$env:ProgramFiles/Microsoft")) {
        if (Test-Path -LiteralPath $folder) {
            foreach ($candidate in (Get-ChildItem -LiteralPath $folder -Directory | Sort-Object LastWriteTime -Descending)) {
                if (Test-Path -LiteralPath "$($candidate.FullName)/bin/javac.exe") { return $candidate.FullName }
            }
        }
    }
    $compiler = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($compiler) { return Split-Path (Split-Path $compiler.Source) }
    throw 'A JDK is required. Set JAVA_HOME to your installed JDK folder.'
}
$jdk = Find-Jdk
$classPath = 'bin;lib/sqlite-jdbc-3.49.1.0.jar'
$fxArgs = @('--module-path', 'lib/javafx/win', '--add-modules', 'javafx.controls,javafx.swing')
