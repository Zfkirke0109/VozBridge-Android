param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArguments = @("tasks")
)

$ErrorActionPreference = "Stop"
$Version = "9.5.0"
$Root = Split-Path -Parent $PSScriptRoot
$Tools = Join-Path $Root ".tools"
$Archive = Join-Path $Tools "gradle-$Version-bin.zip"
$GradleHome = Join-Path $Tools "gradle-$Version"
$GradleBat = Join-Path $GradleHome "bin\gradle.bat"

New-Item -ItemType Directory -Force -Path $Tools | Out-Null

if (-not (Test-Path $GradleBat)) {
    if (-not (Test-Path $Archive)) {
        Write-Host "Downloading Gradle $Version from the official Gradle distribution service..."
        Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-$Version-bin.zip" -OutFile $Archive
    }
    Write-Host "Extracting Gradle $Version..."
    Expand-Archive -Path $Archive -DestinationPath $Tools -Force
}

Push-Location $Root
try {
    & $GradleBat @GradleArguments
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle failed with exit code $LASTEXITCODE"
    }
} finally {
    Pop-Location
}
