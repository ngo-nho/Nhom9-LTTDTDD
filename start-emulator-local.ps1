param(
    [string]$Avd = 'Pixel_6',
    [int]$Port = 5554,
    [int]$MemoryMb = 2048,
    [string]$SdkPath = $env:ANDROID_HOME
)

$ErrorActionPreference = 'Stop'
if (-not $SdkPath) {
    $line = Get-Content (Join-Path $PSScriptRoot 'local.properties') |
        Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
    if (-not $line) { throw 'Set ANDROID_HOME or sdk.dir in local.properties.' }
    $SdkPath = $line.Substring(8).Replace('\:', ':').Replace('\\', '\')
}
$adb = Join-Path $SdkPath 'platform-tools\adb.exe'
$emulator = Join-Path $SdkPath 'emulator\emulator.exe'
if (-not (Test-Path $adb) -or -not (Test-Path $emulator)) { throw 'Android SDK tools not found.' }
$previousSdkHome = $env:ANDROID_SDK_HOME
try {
    $env:ANDROID_SDK_HOME = [Environment]::GetFolderPath('UserProfile')
    $serial = "emulator-$Port"
    $devices = & $adb devices
    if (-not ($devices -match "^$serial\s+")) {
        $logs = Join-Path $PSScriptRoot '.tmp'
        New-Item -ItemType Directory -Force $logs | Out-Null
        Start-Process $emulator -ArgumentList '-avd', $Avd, '-port', $Port,
            '-memory', $MemoryMb, '-cores', '2', '-no-snapshot', '-no-audio', '-no-boot-anim' `
            -RedirectStandardOutput (Join-Path $logs "$serial.log") `
            -RedirectStandardError (Join-Path $logs "$serial-error.log") | Out-Null
    }
    $deadline = [DateTime]::UtcNow.AddMinutes(5)
    do {
        $boot = (& $adb -s $serial shell getprop sys.boot_completed 2>$null) -join ''
        if ($boot.Trim() -eq '1') {
            $service = (& $adb -s $serial shell service check package 2>$null) -join ''
            if ($service -match ': found') {
                & $adb -s $serial emu geo fix 108.2188 16.0609
                Write-Output "$serial ready ($Avd), GPS: Da Nang"
                return
            }
        }
        Start-Sleep -Seconds 3
    } while ([DateTime]::UtcNow -lt $deadline)
    throw "Emulator did not finish booting. See .tmp/$serial-error.log."
} finally {
    $env:ANDROID_SDK_HOME = $previousSdkHome
}
