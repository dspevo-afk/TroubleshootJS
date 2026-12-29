# Builds the Player app from the current commit and packs a download that runs
# on a Windows PC without Java or any developer tools.
[CmdletBinding()]
param(
    [string]$JavaHome = '',
    [string]$OutputDirectory = '',
    # For trying out packaging changes: the zip is marked "uncommitted".
    [switch]$AllowUncommitted,
    # Reuse the build that is already in war/.
    [switch]$SkipBuild
)

Set-StrictMode -Version 2
$ErrorActionPreference = 'Stop'
$repository = Split-Path -Parent $PSScriptRoot
if (-not $OutputDirectory) { $OutputDirectory = Join-Path $repository 'dist' }

function Invoke-Git([string[]]$Arguments) {
    $output = & git -C $repository @Arguments
    if ($LASTEXITCODE) { throw "git $($Arguments -join ' ') failed." }
    return $output
}

$dirty = @(Invoke-Git @('status', '--porcelain'))
if ($dirty.Count -and -not $AllowUncommitted) {
    throw 'Commit or set aside changes first, so the packaged source matches the build.'
}
$commit = [string](Invoke-Git @('rev-parse', 'HEAD'))
$short = $commit.Substring(0, 8)
$commitTime = [DateTimeOffset]::Parse([string](Invoke-Git @('show', '-s', '--format=%cI', 'HEAD')))
if ($dirty.Count) { $short += '-uncommitted' }

if (-not $SkipBuild) {
    $build = @{}
    if ($JavaHome) { $build.JavaHome = $JavaHome }
    & (Join-Path $PSScriptRoot 'build.ps1') @build
    if ($LASTEXITCODE) { throw 'The build failed.' }
}
$web = Join-Path $repository 'war'
if (-not (Test-Path (Join-Path $web 'circuitjs1\circuitjs1.nocache.js'))) {
    throw 'No build output. Run without -SkipBuild.'
}

# Zip entry name -> file. Only what the player needs; no developer pages or fonts.
$entries = New-Object 'System.Collections.Generic.SortedDictionary[string,string]' ([StringComparer]::Ordinal)
foreach ($name in 'circuitjs.html', 'iframe.html', 'lz-string.min.js') {
    $entries["app/$name"] = Join-Path $web $name
}
foreach ($file in Get-ChildItem $web -File -Filter 'tsj-*') { $entries["app/$($file.Name)"] = $file.FullName }
$compiled = Join-Path $web 'circuitjs1'
foreach ($file in Get-ChildItem $compiled -Recurse -File) {
    if ($file.Name -eq 'compilation-mappings.txt' -or $file.Name -eq 'circuitjs1.devmode.js') { continue }
    $relative = $file.FullName.Substring($compiled.Length + 1).Replace('\', '/')
    $entries["app/circuitjs1/$relative"] = $file.FullName
}
$packaging = Join-Path $repository 'packaging'
$entries['Start TroubleshootJS.cmd'] = Join-Path $packaging 'Start TroubleshootJS.cmd'
$entries['serve.ps1'] = Join-Path $packaging 'serve.ps1'
$entries['README.txt'] = Join-Path $packaging 'PLAYER-README.txt'
$entries['licenses/THIRD-PARTY-NOTICES.txt'] = Join-Path $packaging 'THIRD-PARTY-NOTICES.txt'
$entries['licenses/COPYING.txt'] = Join-Path $repository 'COPYING.txt'
$entries['licenses/Apache-2.0.txt'] = Join-Path $repository 'licenses\Apache-2.0.txt'

New-Item -ItemType Directory -Force $OutputDirectory | Out-Null
$work = Join-Path ([IO.Path]::GetTempPath()) ('tsj-package-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory $work | Out-Null
try {
    # The GPL source for this build: what compiles and packages it. Tests, project history,
    # the unshipped Electron wrapper and the unshipped fonts are left to the repository.
    $source = Join-Path $work 'TroubleshootJS-source.zip'
    Invoke-Git @('archive', '--format=zip', "--output=$source", 'HEAD', '--', '.',
        ':(exclude)docs', ':(exclude)tests', ':(exclude)app', ':(exclude)war/font') | Out-Null
    $entries['source/TroubleshootJS-source.zip'] = $source
    $version = Join-Path $work 'VERSION.txt'
    [IO.File]::WriteAllText($version, "TroubleshootJS`r`ncommit $commit`r`ndate $($commitTime.ToString('yyyy-MM-dd'))`r`n" +
        "source https://github.com/dspevo-afk/TroubleshootJS`r`n")
    $entries['VERSION.txt'] = $version

    Add-Type -AssemblyName System.IO.Compression
    $name = "TroubleshootJS-$($commitTime.ToString('yyyy-MM-dd'))-$short"
    $zipPath = Join-Path $OutputDirectory "$name.zip"
    $stream = New-Object IO.FileStream($zipPath, [IO.FileMode]::Create)
    try {
        $zip = New-Object IO.Compression.ZipArchive($stream, [IO.Compression.ZipArchiveMode]::Create)
        try {
            # Fixed order and timestamps, so one commit and build give the same zip.
            foreach ($pair in $entries.GetEnumerator()) {
                $entry = $zip.CreateEntry("TroubleshootJS/$($pair.Key)", [IO.Compression.CompressionLevel]::Optimal)
                $entry.LastWriteTime = $commitTime
                $target = $entry.Open()
                try {
                    $bytes = [IO.File]::ReadAllBytes($pair.Value)
                    $target.Write($bytes, 0, $bytes.Length)
                } finally { $target.Dispose() }
            }
        } finally { $zip.Dispose() }
    } finally { $stream.Dispose() }
} finally {
    Remove-Item -LiteralPath $work -Recurse -Force
}
$item = Get-Item $zipPath
Write-Host ("Package: {0} ({1:N1} MB, {2} files)" -f $item.FullName, ($item.Length / 1MB), $entries.Count)
