[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Serial,
    [Parameter(Mandatory)][ValidatePattern('^[A-Za-z0-9][A-Za-z0-9._-]{0,95}$')][string]$Source,
    [Parameter(Mandatory)][ValidatePattern('^[A-Za-z0-9][A-Za-z0-9._-]{0,95}$')][string]$Target,
    [Parameter(Mandatory)][string]$EvidenceDirectory
)
$ErrorActionPreference = 'Stop'
$module = 'io.github.mifitness.bandspoof'
$project = Split-Path $PSScriptRoot
$catalog = Get-Content -Raw -Encoding UTF8 (Join-Path $project 'app\src\main\assets\model_catalog.json') | ConvertFrom-Json
$null = New-Item -ItemType Directory -Force -Path $EvidenceDirectory
$evidence = (Resolve-Path -LiteralPath $EvidenceDirectory).Path
function Invoke-Adb([string[]]$CommandArgs) {
    $output = & adb -s $Serial @CommandArgs
    if ($LASTEXITCODE) { throw 'ADB operation failed' }
    $output
}
function Read-Ui([string]$name) {
    Invoke-Adb @('shell','uiautomator dump /data/local/tmp/mifitness-select-ui.xml 2>/dev/null') | Out-Null
    $path = Join-Path $evidence ($name + '.xml')
    Invoke-Adb @('pull','/data/local/tmp/mifitness-select-ui.xml',$path) | Out-Null
    [xml][IO.File]::ReadAllText($path)
}
function Tap-Node($node) {
    if (-not $node -or $node.bounds -notmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') { throw 'Selection control unavailable' }
    $tapX = [int](([int]$Matches[1] + [int]$Matches[3])/2)
    $tapY = [int](([int]$Matches[2] + [int]$Matches[4])/2)
    if ($tapX -le 0 -or $tapY -le 0) { throw 'Selection control offscreen' }
    Invoke-Adb @('shell','input','tap',"$tapX","$tapY") | Out-Null
}
function Choose([string]$button,[string]$model,[string]$prefix) {
    $entry = @($catalog.models | Where-Object { $_.model -eq $model })
    if ($entry.Count -ne 1) { throw 'Model must be in the verified offline catalog' }
    $ui = Read-Ui ($prefix+'-settings')
    Tap-Node $ui.SelectSingleNode("//node[@package='$module' and @text='$button' and @enabled='true']")
    $ui = Read-Ui ($prefix+'-families')
    Tap-Node $ui.SelectSingleNode("//node[@package='$module' and @text='$($entry[0].family)' and @enabled='true']")
    for ($attempt=0; $attempt -lt 5; $attempt++) {
        $ui = Read-Ui ($prefix+'-variants-'+$attempt)
        $node = $ui.SelectSingleNode("//node[@package='$module' and contains(@text,'$model') and @enabled='true']")
        if ($node -and $node.text -match ('(?:^|\n)'+[regex]::Escape($model)+'$')) { Tap-Node $node; return }
        Invoke-Adb @('shell','input','swipe','550','1510','550','900','350') | Out-Null
    }
    throw 'Requested variant not found in the picker'
}
if ($Source -eq $Target) { throw 'Choose distinct source and target models' }
Invoke-Adb @('shell','input','keyevent','KEYCODE_WAKEUP') | Out-Null
Invoke-Adb @('shell','am','start','-W','-n',"$module/.SettingsActivity") | Out-Null
Choose '选择真实机型' $Source 'source'
Choose '选择商店机型' $Target 'target'
$ui = Read-Ui 'configured'
$inputs = $ui.SelectNodes("//node[@package='$module' and @class='android.widget.EditText']")
if ($inputs.Count -ne 2 -or $inputs[0].text -cne $Source -or $inputs[1].text -cne $Target) { throw 'Selected tokens do not match' }
$checkbox = $ui.SelectSingleNode("//node[@package='$module' and @class='android.widget.CheckBox']")
if ($checkbox.checked -eq 'true') { Tap-Node $checkbox; $ui = Read-Ui 'disabled-before-save' }
Tap-Node $ui.SelectSingleNode("//node[@package='$module' and @text='保存设置' and @enabled='true']")
"Saved verified models with override disabled: $Source -> $Target"
