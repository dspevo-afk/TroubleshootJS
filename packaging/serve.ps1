# Serves the packaged game to this computer only, and opens it in the default browser.
# It listens on the loopback address, so nothing on the network can reach it.
[CmdletBinding()]
param(
    [ValidateRange(1024, 65535)]
    [int]$Port = 8899,
    [switch]$NoBrowser
)

Set-StrictMode -Version 2
$ErrorActionPreference = 'Stop'

$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot 'app'))
if (-not (Test-Path (Join-Path $root 'circuitjs.html') -PathType Leaf)) {
    throw 'The app folder is missing. Extract the whole download before starting.'
}
$types = @{
    '.html' = 'text/html; charset=utf-8'; '.js' = 'application/javascript; charset=utf-8'
    '.css' = 'text/css; charset=utf-8'; '.txt' = 'text/plain; charset=utf-8'
    '.gif' = 'image/gif'; '.png' = 'image/png'; '.svg' = 'image/svg+xml'
}

# A second copy of the game, or another program, may hold the usual port.
$listener = $null
foreach ($candidate in $Port..($Port + 9)) {
    try {
        $listener = New-Object Net.Sockets.TcpListener([Net.IPAddress]::Loopback, $candidate)
        $listener.Start()
        $Port = $candidate
        break
    } catch { $listener = $null }
}
if (-not $listener) { throw "Ports $Port to $($Port + 9) are all in use." }

function Send-Response($stream, [string]$status, [string]$type, [byte[]]$body, [bool]$headOnly) {
    $head = "HTTP/1.1 $status`r`nContent-Type: $type`r`nContent-Length: $($body.Length)`r`n" +
        "Cache-Control: no-cache`r`nX-Content-Type-Options: nosniff`r`nConnection: close`r`n`r`n"
    $bytes = [Text.Encoding]::ASCII.GetBytes($head)
    $stream.Write($bytes, 0, $bytes.Length)
    if (-not $headOnly -and $body.Length) { $stream.Write($body, 0, $body.Length) }
    $stream.Flush()
}

function Invoke-Request($client) {
    $stream = $client.GetStream()
    $stream.ReadTimeout = 2000
    $stream.WriteTimeout = 10000
    $text = New-Object Text.StringBuilder
    $buffer = New-Object byte[] 4096
    while ($text.ToString().IndexOf("`r`n`r`n") -lt 0 -and $text.Length -lt 16384) {
        $count = $stream.Read($buffer, 0, $buffer.Length)
        if ($count -le 0) { return }
        [void]$text.Append([Text.Encoding]::ASCII.GetString($buffer, 0, $count))
    }
    $lines = $text.ToString() -split "`r`n"
    $parts = $lines[0] -split ' '
    $empty = [byte[]]@()
    if ($parts.Count -lt 3 -or ($parts[0] -ne 'GET' -and $parts[0] -ne 'HEAD')) {
        Send-Response $stream '405 Method Not Allowed' 'text/plain' $empty $false; return
    }
    # Answer only requests addressed to this computer, so another site cannot use the server.
    $hostLine = @($lines | Where-Object { $_ -match '^Host:' })
    if ($hostLine.Count -ne 1 -or $hostLine[0] -notmatch "^Host:\s*(127\.0\.0\.1|localhost):$Port\s*$") {
        Send-Response $stream '403 Forbidden' 'text/plain' $empty $false; return
    }
    $path = [Uri]::UnescapeDataString(($parts[1] -split '\?')[0]).TrimStart('/')
    if (-not $path) { $path = 'circuitjs.html' }
    $file = $null
    try { $file = [IO.Path]::GetFullPath((Join-Path $root $path)) } catch { }
    if (-not $file -or -not $file.StartsWith($root + [IO.Path]::DirectorySeparatorChar,
            [StringComparison]::OrdinalIgnoreCase) -or -not [IO.File]::Exists($file)) {
        Send-Response $stream '404 Not Found' 'text/plain' $empty $false; return
    }
    $type = $types[[IO.Path]::GetExtension($file).ToLowerInvariant()]
    if (-not $type) { $type = 'application/octet-stream' }
    Send-Response $stream '200 OK' $type ([IO.File]::ReadAllBytes($file)) ($parts[0] -eq 'HEAD')
}

$url = "http://127.0.0.1:$Port/circuitjs.html"
Write-Host ''
Write-Host "TroubleshootJS is running at $url"
Write-Host 'Keep this window open while you play. Close it to stop.'
if (-not $NoBrowser) { Start-Process $url }

# Browsers open spare connections that send nothing, so wait for data before reading.
$waiting = New-Object Collections.ArrayList
try {
    while ($true) {
        while ($listener.Pending()) {
            [void]$waiting.Add(@{ Client = $listener.AcceptTcpClient(); Since = [DateTime]::UtcNow })
        }
        $served = $false
        foreach ($entry in @($waiting)) {
            $client = $entry.Client
            $ready = $false
            try { $ready = $client.Available -gt 0 } catch { $ready = $true }
            if ($ready) {
                try { Invoke-Request $client } catch { }
                $client.Close(); $waiting.Remove($entry); $served = $true
            } elseif (([DateTime]::UtcNow - $entry.Since).TotalSeconds -gt 30) {
                $client.Close(); $waiting.Remove($entry)
            }
        }
        if (-not $served) { Start-Sleep -Milliseconds 5 }
    }
} finally {
    foreach ($entry in @($waiting)) { $entry.Client.Close() }
    $listener.Stop()
}
