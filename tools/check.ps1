$ErrorActionPreference = 'Stop'
function Get-Sha256($path) {
    $stream = [System.IO.File]::OpenRead($path)
    try { [System.BitConverter]::ToString([System.Security.Cryptography.SHA256]::Create().ComputeHash($stream)).Replace('-', '') }
    finally { $stream.Dispose() }
}

$game = Join-Path $env:APPDATA '.steelfront'
$list = Join-Path $PSScriptRoot '..\launcher\dist\launcher\manifest.json'
$local = Get-Content $list -Raw -Encoding UTF8
$web = New-Object System.Net.WebClient
$web.Headers.Add('User-Agent', 'steelfront-check')
$web.Encoding = [System.Text.Encoding]::UTF8
$live = $web.DownloadString('https://mc.timorousshadow.xyz/launcher/manifest.json')
if (($live -replace "`r", '') -ne ($local -replace "`r", '')) {
    Write-Host 'The list on the server is different from the one in this copy of the repo. Get the latest version of the repo.' -ForegroundColor Yellow
}
$manifest = $local | ConvertFrom-Json
Write-Host "Steelfront $($manifest.version), $game"
$bad = 0
foreach ($file in $manifest.files) {
    $path = Join-Path $game $file.path
    if (-not (Test-Path -LiteralPath $path)) { $state = 'missing'; $colour = 'Yellow'; $bad++ }
    elseif ((Get-Sha256 $path) -eq $file.sha256) { $state = 'matches'; $colour = 'Green' }
    else { $state = 'DIFFERENT'; $colour = 'Red'; $bad++ }
    Write-Host ('{0,-10} {1}' -f $state, $file.path) -ForegroundColor $colour
}
$known = $manifest.files | ForEach-Object { $_.path }
Get-ChildItem (Join-Path $game 'mods') -File -ErrorAction SilentlyContinue | Where-Object { $known -notcontains "mods/$($_.Name)" } | ForEach-Object {
    Write-Host ('{0,-10} mods/{1}' -f 'extra', $_.Name) -ForegroundColor Yellow
    $bad++
}
if ($bad) { Write-Host "$bad files need a look. Open the launcher and press Play to repair them."; exit 1 }
Write-Host 'Everything matches.'
