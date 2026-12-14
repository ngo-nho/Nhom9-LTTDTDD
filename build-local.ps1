param([string[]]$Tasks = @(':app:assembleDebug', ':app:testDebugUnitTest'))

$ErrorActionPreference = 'Stop'
$previousOptions = $env:JAVA_TOOL_OPTIONS
$previousCache = $env:GRADLE_USER_HOME
try {
    # Windows Java 17 needs a short path for its local Unix-domain socket.
    $temporaryDirectory = Join-Path $PSScriptRoot '.tmp'
    New-Item -ItemType Directory -Force -Path $temporaryDirectory | Out-Null
    $env:JAVA_TOOL_OPTIONS = "$previousOptions `"-Djdk.net.unixdomain.tmpdir=$temporaryDirectory`" `"-Djava.io.tmpdir=$temporaryDirectory`""
    if (-not $env:GRADLE_USER_HOME) {
        $env:GRADLE_USER_HOME = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.gradle'
    }
    & "$PSScriptRoot\gradlew.bat" --no-daemon @Tasks
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
} finally {
    $env:JAVA_TOOL_OPTIONS = $previousOptions
    $env:GRADLE_USER_HOME = $previousCache
}
