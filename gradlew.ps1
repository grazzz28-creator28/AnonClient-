param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArgs
)

$ErrorActionPreference = 'Stop'
$gradleVersion = '9.2.1'
$expectedSha256 = '72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f'
$gradleUserHome = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { Join-Path $HOME '.gradle' }
$cacheDir = Join-Path $gradleUserHome 'anonclient-bootstrap'
$distributionDir = Join-Path $cacheDir "gradle-$gradleVersion"
$gradleBat = Join-Path $distributionDir 'bin/gradle.bat'
$zipFile = Join-Path $cacheDir "gradle-$gradleVersion-bin.zip"
$url = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"

if (-not (Test-Path $gradleBat)) {
    New-Item -ItemType Directory -Force -Path $cacheDir | Out-Null
    if (-not (Test-Path $zipFile)) {
        Invoke-WebRequest -Uri $url -OutFile $zipFile
    }
    $actualSha256 = (Get-FileHash -Path $zipFile -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($actualSha256 -ne $expectedSha256) {
        Remove-Item -Force $zipFile
        throw 'Gradle distribution checksum mismatch; download was removed.'
    }
    Expand-Archive -Path $zipFile -DestinationPath $cacheDir -Force
}

& $gradleBat @GradleArgs
exit $LASTEXITCODE
