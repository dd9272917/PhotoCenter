$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$jdk = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -ErrorAction SilentlyContinue | Where-Object {$_.Name -match '21' -and (Test-Path "$($_.FullName)\bin\java.exe")} | Select-Object -First 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
if (-not $env:JAVA_HOME) {
  $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
  if (Test-Path "$jbr\bin\java.exe") { $env:JAVA_HOME = $jbr }
}
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
$oldPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$version = & java -version 2>&1 | Out-String
$ErrorActionPreference = $oldPreference
if ($version -notmatch 'version "21[."]') { throw 'Select JDK 21 (JAVA_HOME) before running this script.' }
$base = Join-Path $env:LOCALAPPDATA 'PhotoCenterGradle'
$gradle = Join-Path $base 'gradle-8.9\bin\gradle.bat'
if (!(Test-Path $gradle)) {
  New-Item -ItemType Directory -Force $base | Out-Null
  $zip = Join-Path $base 'gradle-8.9-bin.zip'
  Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -OutFile $zip
  $expected = (Invoke-RestMethod 'https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256').Trim()
  if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne $expected) { throw 'Gradle checksum mismatch' }
  Expand-Archive $zip -DestinationPath $base -Force
}
$tmp = Join-Path $base 'wrapper-project'
New-Item -ItemType Directory -Force $tmp | Out-Null
Set-Content (Join-Path $tmp 'settings.gradle') "rootProject.name = 'wrapper-bootstrap'" -Encoding ASCII
& $gradle -p $tmp wrapper --gradle-version 8.9 --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'Gradle wrapper generation failed' }
Copy-Item (Join-Path $tmp 'gradlew') $PSScriptRoot -Force
Copy-Item (Join-Path $tmp 'gradlew.bat') $PSScriptRoot -Force
Copy-Item (Join-Path $tmp 'gradle\wrapper\gradle-wrapper.jar') (Join-Path $PSScriptRoot 'gradle\wrapper') -Force
Write-Host 'Ready. Open this folder in Android Studio.'
