[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Serial,
    [Parameter(Mandatory)][ValidateSet('Enable','Disable')][string]$Mode,
    [ValidateSet('首页','分类','官方精选','我的表盘','排行榜','专题')][string]$Tab = '分类',
    [ValidatePattern('^[A-Za-z0-9][A-Za-z0-9._-]{0,95}$')][string]$ExpectedSource = 'miwear.watch.n67cn',
    [ValidatePattern('^[A-Za-z0-9][A-Za-z0-9._-]{0,95}$')][string]$ExpectedTarget = 'miwear.watch.m66',
    [Parameter(Mandatory)][string]$EvidenceDirectory,
    [ValidateRange(15,180)][int]$MaxWaitSeconds = 120,
    [ValidateSet('Any','Required','Forbidden')][string]$ExpectedRewrite = 'Any'
)
$ErrorActionPreference = 'Stop'
$modulePackage = 'io.github.mifitness.bandspoof'
$targetPackage = 'com.mi.health'
$null = New-Item -ItemType Directory -Force -Path $EvidenceDirectory
$evidence = (Resolve-Path -LiteralPath $EvidenceDirectory).Path
function Invoke-Adb {
    param([string[]]$CommandArgs)
    $output = & adb -s $Serial @CommandArgs
    if ($LASTEXITCODE) { throw ('adb failed: ' + $CommandArgs[0]) }
    $output
}
function Read-Ui([string]$name) {
    Invoke-Adb @('shell', 'uiautomator dump /data/local/tmp/mifitness-smoke-ui.xml 2>/dev/null') | Out-Null
    $destination = Join-Path $evidence ($name + '.xml')
    Invoke-Adb @('pull','/data/local/tmp/mifitness-smoke-ui.xml',$destination) | Out-Null
    [xml][IO.File]::ReadAllText($destination)
}
function Tap-Node($node) {
    if (-not $node -or $node.bounds -notmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') { throw 'UI node is not visible' }
    $tapX = [int](([int]$Matches[1] + [int]$Matches[3])/2)
    $tapY = [int](([int]$Matches[2] + [int]$Matches[4])/2)
    if ($tapX -le 0 -or $tapY -le 0) { throw 'UI node has no screen bounds' }
    Invoke-Adb @('shell','input','tap',"$tapX","$tapY") | Out-Null
}
function Tap-Text($ui,[string]$package,[string]$text) {
    Tap-Node $ui.SelectSingleNode("//node[@package='$package' and @text='$text' and @enabled='true']")
}
Invoke-Adb @('shell','input','keyevent','KEYCODE_WAKEUP') | Out-Null
Invoke-Adb @('shell','am','start','-W','-n',"$modulePackage/.SettingsActivity") | Out-Null
$ui = Read-Ui 'settings-before'
$box = $ui.SelectSingleNode("//node[@package='$modulePackage' and @class='android.widget.CheckBox']")
$desired = if ($Mode -eq 'Enable') { 'true' } else { 'false' }
if (-not $box) { throw 'Settings checkbox not found' }
if ($box.checked -ne $desired) { Tap-Node $box }
$ui = Read-Ui 'settings-configured'
$inputs = $ui.SelectNodes("//node[@package='$modulePackage' and @class='android.widget.EditText']")
if ($Mode -eq 'Enable' -and ($inputs.Count -ne 2 -or $inputs[0].text -ne $ExpectedSource -or $inputs[1].text -ne $ExpectedTarget)) {
    throw 'Saved model selection differs from this test configuration'
}
$save = $ui.SelectNodes("//node[@package='$modulePackage' and @class='android.widget.Button' and @enabled='true']") | Where-Object { $_.text -in @('SAVE SETTINGS','Save settings','保存设置') } | Select-Object -First 1
Tap-Node $save
Invoke-Adb @('shell','am','force-stop',$targetPackage) | Out-Null
Invoke-Adb @('shell','am','start','-W','-n',"$targetPackage/com.xiaomi.fitness.login.SplashActivity") | Out-Null
$ui = Read-Ui 'home'
$deviceTab = $ui.SelectSingleNode("//node[@package='$targetPackage' and @text='设备' and @enabled='true' and @bounds!='[0,0][0,0]']")
if ($deviceTab) { Tap-Node $deviceTab } else {
    $focus = Invoke-Adb @('shell','dumpsys','window') | Select-String 'mCurrentFocus'
    if ($focus -notmatch 'com.mi.health/com.xiaomi.fitness.main.MainActivity') { throw 'Main activity not in focus' }
    $size = Invoke-Adb @('shell','wm','size')
    if ($size -notmatch '1080x2340') { throw 'Fallback device-tab coordinates require the tested display size' }
    Invoke-Adb @('shell','input','tap','680','2230') | Out-Null
}
$ui = Read-Ui 'device'
if (-not $ui.SelectSingleNode("//node[@package='$targetPackage' and @text='表盘市场']")) { throw 'Catalog entrance unavailable' }
Tap-Text $ui $targetPackage '全部'
Start-Sleep -Seconds 6
$ui = Read-Ui 'catalog-home'
if ($Tab -ne '首页') {
    for ($attempt = 0; $attempt -lt [int][Math]::Ceiling($MaxWaitSeconds / 5); $attempt++) {
        $tabNode = $ui.SelectSingleNode("//node[@package='$targetPackage' and @text='$Tab' and @enabled='true' and @bounds!='[0,0][0,0]']")
        if ($tabNode) { break }
        Start-Sleep -Seconds 5
        $ui = Read-Ui ('catalog-wait-' + $attempt)
    }
    if (-not $tabNode) { throw ('Requested catalog control not loaded: ' + $Tab) }
    Tap-Node $tabNode
    Start-Sleep -Seconds 6
}
$ui = Read-Ui 'catalog-tab'
if ($Tab -in @('首页','官方精选','排行榜','我的表盘')) {
    $contentReady = $false
    for ($attempt = 0; $attempt -lt [int][Math]::Ceiling($MaxWaitSeconds / 5); $attempt++) {
        $visible = @($ui.SelectNodes("//node[@package='$targetPackage' and @text!='' and @bounds!='[0,0][0,0]']"))
        if ($visible.Count -gt 10) { $contentReady = $true; break }
        Start-Sleep -Seconds 5
        $ui = Read-Ui ('content-wait-' + $attempt)
    }
    if (-not $contentReady) { throw 'Requested page did not render enough content within the test timeout' }
}
$items = @($ui.SelectNodes("//node[@package='$targetPackage' and @text!='']") | ForEach-Object { $_.text })
$items | Set-Content -LiteralPath (Join-Path $evidence 'visible-text.txt') -Encoding UTF8
$processIdText = ((Invoke-Adb @('shell','pidof',$targetPackage)) -join '').Trim()
if ($processIdText -notmatch '^\d+$') { throw 'Target process unavailable' }
$logs = @(Invoke-Adb @('logcat','-d',"--pid=$processIdText",'-s','LSPosedFramework:I','ReactNativeJS:I') | Select-String 'MiFitnessCatalogModel:' | ForEach-Object { $_.Line })
$logs | Set-Content -LiteralPath (Join-Path $evidence 'module-events.log') -Encoding UTF8
Invoke-Adb @('shell','screencap','-p','/data/local/tmp/mifitness-smoke.png') | Out-Null
Invoke-Adb @('pull','/data/local/tmp/mifitness-smoke.png',(Join-Path $evidence 'catalog.png')) | Out-Null
$matchesFound = @($logs | Where-Object { $_ -match 'JS catalog model replaced:|Native catalog operation-list model replaced' }).Count
if ($ExpectedRewrite -eq 'Required' -and $matchesFound -eq 0) { throw 'No actual catalog replacement was observed' }
if ($ExpectedRewrite -eq 'Forbidden' -and $matchesFound -ne 0) { throw 'Unexpected catalog replacement observed' }
if ($Mode -eq 'Enable' -and -not ($logs -match 'Verified RN common bundle redirected')) { throw 'Known common script was not loaded through the hook' }
@{ mode=$Mode; tab=$Tab; process=$processIdText; expectedSource=$ExpectedSource; expectedTarget=$ExpectedTarget; expectedRewrite=$ExpectedRewrite; replacements=$matchesFound; visibleTextCount=$items.Count } | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $evidence 'result.json') -Encoding UTF8
"Mode=$Mode Tab=$Tab Process=$processIdText ActualReplacements=$matchesFound"
$items | Select-Object -First 32
$logs
