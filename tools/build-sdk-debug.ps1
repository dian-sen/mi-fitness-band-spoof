[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$AndroidJar,
    [Parameter(Mandatory)][string]$BuildTools,
    [Parameter(Mandatory)][string]$XposedApiJar,
    [string]$JdkHome = $env:JAVA_HOME,
    [string]$OutputDirectory
)

$ErrorActionPreference = 'Stop'
if (Test-Path (Join-Path $PSScriptRoot '..\app\src\main\kotlin\io\github\mifitness\bandspoof\SettingsActivity.kt')) {
    throw 'The COUI settings require Gradle. Build with .\gradlew.bat :app:assembleDebug. This SDK-only script is for the Java-only 0.6.0 snapshot.'
}
if (-not $OutputDirectory) { $OutputDirectory = Join-Path $PSScriptRoot '..\build\sdk-debug' }

function Invoke-Checked {
    param([string]$Command, [string[]]$Arguments)
    & $Command @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Command exited with code $LASTEXITCODE" }
}

if (-not $JdkHome) { throw 'Set JAVA_HOME or supply -JdkHome.' }
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JdkHome).Path
$jdk = Join-Path $env:JAVA_HOME 'bin'
$android = (Resolve-Path -LiteralPath $AndroidJar).Path
$tools = (Resolve-Path -LiteralPath $BuildTools).Path
$xposed = (Resolve-Path -LiteralPath $XposedApiJar).Path
$expectedApi = 'F48C635F1C7469FDEC0E00AD2EA0B7A6B2F5B55065784A35B7CA3A84615E8E25'
if ((Get-FileHash -LiteralPath $xposed -Algorithm SHA256).Hash -ne $expectedApi) {
    throw 'Expected the upstream Legacy Xposed API 82 JAR (SHA-256 mismatch).'
}

$main = Join-Path (Split-Path $PSScriptRoot) 'app\src\main'
$null = New-Item -ItemType Directory -Force -Path $OutputDirectory
$out = (Resolve-Path -LiteralPath $OutputDirectory).Path
$work = Join-Path $out ('intermediates-' + [Guid]::NewGuid().ToString('N'))
$classes = Join-Path $work 'classes'
$dex = Join-Path $work 'dex'
$null = New-Item -ItemType Directory -Force -Path $classes,$dex
$manifest = New-Object System.Xml.XmlDocument
$manifest.Load((Join-Path $main 'AndroidManifest.xml'))
$manifest.DocumentElement.SetAttribute('package', 'io.github.mifitness.bandspoof')
$manifestPath = Join-Path $work 'AndroidManifest.xml'
$manifest.Save($manifestPath)

$sources = @(Get-ChildItem -LiteralPath (Join-Path $main 'java') -Recurse -Filter '*.java' -File | ForEach-Object FullName)
$resources = Join-Path $work 'resources.zip'
$classesJar = Join-Path $work 'module.jar'
$unsigned = Join-Path $work 'unsigned.apk'
$aligned = Join-Path $work 'aligned.apk'
$keystore = Join-Path $out 'sdk-debug.keystore'
$signed = Join-Path $out 'mi-fitness-catalog-model-debug.apk'

Invoke-Checked (Join-Path $jdk 'javac.exe') (@('--release', '17', '-encoding', 'UTF-8', '-classpath', "$android;$xposed", '-d', $classes) + $sources)
Invoke-Checked (Join-Path $jdk 'jar.exe') @('--create', '--file', $classesJar, '--no-manifest', '-C', $classes, '.')
Invoke-Checked (Join-Path $tools 'd8.bat') @('--min-api', '26', '--lib', $android, '--classpath', $xposed, '--output', $dex, $classesJar)
Invoke-Checked (Join-Path $tools 'aapt2.exe') @('compile', '--dir', (Join-Path $main 'res'), '-o', $resources)
Invoke-Checked (Join-Path $tools 'aapt2.exe') @('link', '-o', $unsigned, '--manifest', $manifestPath, '-I', $android, '-A', (Join-Path $main 'assets'), '--min-sdk-version', '26', '--target-sdk-version', '29', '--version-code', '6', '--version-name', '0.6.0', '--debug-mode', $resources)
Invoke-Checked (Join-Path $jdk 'jar.exe') @('--update', '--file', $unsigned, '-C', $dex, 'classes.dex')
Invoke-Checked (Join-Path $tools 'zipalign.exe') @('-f', '4', $unsigned, $aligned)
if (-not (Test-Path -LiteralPath $keystore)) {
    Invoke-Checked (Join-Path $jdk 'keytool.exe') @('-genkeypair', '-keystore', $keystore, '-storetype', 'PKCS12', '-storepass', 'android', '-keypass', 'android', '-alias', 'androiddebugkey', '-keyalg', 'RSA', '-keysize', '2048', '-validity', '10000', '-dname', 'CN=Mi Fitness Catalog Debug,O=Local Development,C=US')
}
Invoke-Checked (Join-Path $tools 'apksigner.bat') @('sign', '--ks', $keystore, '--ks-key-alias', 'androiddebugkey', '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--v4-signing-enabled', 'false', '--out', $signed, $aligned)
Invoke-Checked (Join-Path $tools 'apksigner.bat') @('verify', '--verbose', $signed)
Invoke-Checked (Join-Path $tools 'zipalign.exe') @('-c', '4', $signed)
Get-FileHash -LiteralPath $signed -Algorithm SHA256
