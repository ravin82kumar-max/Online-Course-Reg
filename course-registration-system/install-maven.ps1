$ErrorActionPreference = "Stop"

$MAVEN_VERSION = "3.9.6"
$MAVEN_URL = "https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"
$TEMP_DIR = "$env:USERPROFILE\AppData\Local\Temp"
$MAVEN_ZIP = "$TEMP_DIR\apache-maven-$MAVEN_VERSION-bin.zip"
$MAVEN_HOME = "$env:USERPROFILE\maven\apache-maven"

Write-Host "=== Maven Installation Script ===" -ForegroundColor Green
Write-Host "Downloading Maven $MAVEN_VERSION..."

# Create maven directory
if (-not (Test-Path "$env:USERPROFILE\maven")) {
    New-Item -ItemType Directory -Path "$env:USERPROFILE\maven" | Out-Null
}

# Download Maven
try {
    Invoke-WebRequest -Uri $MAVEN_URL -OutFile $MAVEN_ZIP -ErrorAction Stop
    Write-Host "Downloaded successfully" -ForegroundColor Green
} catch {
    Write-Host "Failed to download Maven: $_" -ForegroundColor Red
    exit 1
}

Write-Host "Extracting Maven..."
try {
    Expand-Archive -Path $MAVEN_ZIP -DestinationPath "$env:USERPROFILE\maven" -Force
    Write-Host "Extracted successfully" -ForegroundColor Green
} catch {
    Write-Host "Failed to extract: $_" -ForegroundColor Red
    exit 1
}

# Rename the extracted folder
$extracted = Get-ChildItem "$env:USERPROFILE\maven" -Directory | Where-Object { $_.Name -like "apache-maven-*" } | Select-Object -First 1
if ($extracted) {
    if (Test-Path "$MAVEN_HOME") {
        Remove-Item "$MAVEN_HOME" -Recurse -Force
    }
    Rename-Item -Path $extracted.FullName -NewName "apache-maven"
}

Write-Host "Adding Maven to PATH..."
$PATH = [Environment]::GetEnvironmentVariable("PATH", "User")
if ($PATH -notlike "*$MAVEN_HOME\bin*") {
    $newPath = "$MAVEN_HOME\bin;$PATH"
    [Environment]::SetEnvironmentVariable("PATH", $newPath, "User")
    Write-Host "Updated PATH variable" -ForegroundColor Green
}

Write-Host "Cleaning up..."
Remove-Item -Path $MAVEN_ZIP -Force -ErrorAction SilentlyContinue

Write-Host "=== Maven Installation Complete ===" -ForegroundColor Green
Write-Host "Maven location: $MAVEN_HOME" -ForegroundColor Cyan
Write-Host "Close this terminal and open a new one, then run: mvn --version" -ForegroundColor Yellow
