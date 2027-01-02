[CmdletBinding()]
param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$PythonExe = 'python',
    [string]$ReceiptOutputPath = '',
    [switch]$RetainedPreviewRecoveryContractOnly,
    [switch]$ActivePreviewRecoveryContractOnly,
    [switch]$NativeListenerContractOnly,
    [string[]]$Suite = @(),
    [long[]]$Q30ServiceSeeds = @(7,13,4,14,43,3,10,64),
    [long[]]$Q30SensitivitySeeds = @(7,13,4,14,43,3,10,64),
    [ValidateSet('DREV_OPEN','REN_OPEN','SENSOR_A_OPEN','DRIVE_A_OPEN','RELAY_A_COIL_OPEN','RELAY_B_COIL_OPEN')]
    [string[]]$Q30SensitivityFaults = @(),
    [long[]]$Q30CorpusSeeds = @(0,1,15,14,44,8,10,12,48,35,6,18,43,93,20,64,
        56,13,4,11,2,3,19,9,7,42,24,21,75,22,105,27,53,50,16,25,60,100,59,84,
        70,41,45,23,5,38,40,26,[long]::MinValue,[long]::MaxValue,9007199254740993L),
    [long[]]$QuickPlayGateSeeds = @(),
    [long[]]$Q30PlanSeeds = @(),
    [switch]$Rb100FaultMatrix,
    [switch]$Rb100NoPathPrefixCapture,
    [switch]$Rb100Load12Cap17Replay,
    [switch]$Rb100Load12Cost240Replay,
    [switch]$Rb100Load12Cost240RemainderReplay,
    [switch]$Rb100Load12Cost240GuardReplay,
    [switch]$Rb100Load12Cost240GuardGraphReplay,
    [switch]$Rb100ConvergenceTrace,
    [switch]$Rb100AdaptiveStudy,
    [string]$Rb100DiagnosticFault = '',
    [ValidateSet('0.0001','0.00005')][string]$Rb100DiagnosticDt = '0.0001'
)

# Maintained current seed, identity, geometry, recipe and construction contracts.
# Compiles the real client source once; the Q30/E02/E04/E05/full-suite JVM paths use an
# exact scratch JSNI logger adapter; E06 also restores GWT string dispatch and supplies
# the declared full-grid drawing preference without browser UI. Actual GWT gates remain separate.
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
if ($Rb100AdaptiveStudy) {
    throw 'Historical adaptive v0 study is retired; v3 requires fixed-step temporal batches.'
}
if ($Rb100ConvergenceTrace -and -not $Rb100DiagnosticFault) {
    throw 'The RB100 convergence trace requires a selected diagnostic fault and cannot run a healthy or full fault-matrix qualification.'
}
if ($Rb100FaultMatrix -and $Suite -notcontains 'Rb100ElectricalPilotContractTest') {
    throw 'The RB100 reference fault matrix requires an explicit Rb100ElectricalPilotContractTest selection.'
}
if ($Rb100ConvergenceTrace -and $Suite -notcontains 'Rb100ElectricalPilotContractTest') {
    throw 'The RB100 convergence diagnostic requires an explicit Rb100ElectricalPilotContractTest selection.'
}
if ($Rb100DiagnosticFault -and $Suite -notcontains 'Rb100ElectricalPilotContractTest') {
    throw 'An RB100 diagnostic requires an explicit Rb100ElectricalPilotContractTest selection.'
}
if ($Rb100DiagnosticFault -and $Rb100FaultMatrix) {
    throw 'A selected RB100 diagnostic fault excludes the complete qualification matrix.'
}
if ($Rb100DiagnosticDt -ne '0.0001' -and -not $Rb100DiagnosticFault) {
    throw 'An alternate RB100 diagnostic timestep requires an explicit selected diagnostic fault.'
}
if ($Rb100NoPathPrefixCapture) {
    if ($Suite.Count -ne 1) {
        throw '-Rb100NoPathPrefixCapture requires exactly -Suite Rb100FixedPrefixCaptureContractTest.'
    }
    if ($Suite[0] -cne 'Rb100FixedPrefixCaptureContractTest') {
        throw '-Rb100NoPathPrefixCapture requires exactly -Suite Rb100FixedPrefixCaptureContractTest.'
    }
    if ($Rb100FaultMatrix -or $Rb100ConvergenceTrace -or $Rb100AdaptiveStudy -or
            $Rb100DiagnosticFault -or $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100NoPathPrefixCapture excludes other RB100 diagnostic modes.'
    }
}
if ($Rb100Load12Cap17Replay) {
    if ($Rb100Load12Cost240Replay) {
        throw '-Rb100Load12Cap17Replay and -Rb100Load12Cost240Replay are mutually exclusive.'
    }
    if ($Rb100Load12Cost240RemainderReplay) {
        throw '-Rb100Load12Cap17Replay and -Rb100Load12Cost240RemainderReplay are mutually exclusive.'
    }
    if ($Suite.Count -ne 1) {
        throw '-Rb100Load12Cap17Replay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
    if ($Suite[0] -cne 'Rb100Load12DetachedBaselineContractTest') {
        throw '-Rb100Load12Cap17Replay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
    if ($Rb100NoPathPrefixCapture -or $Rb100FaultMatrix -or
            $Rb100ConvergenceTrace -or $Rb100AdaptiveStudy -or
            $Rb100DiagnosticFault -or $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100Load12Cap17Replay excludes other RB100 diagnostic modes.'
    }
}
if ($Rb100Load12Cost240Replay) {
    if ($Rb100Load12Cost240RemainderReplay) {
        throw '-Rb100Load12Cost240Replay and -Rb100Load12Cost240RemainderReplay are mutually exclusive.'
    }
    if ($Suite.Count -ne 1) {
        throw '-Rb100Load12Cost240Replay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
    if ($Suite[0] -cne 'Rb100Load12DetachedBaselineContractTest') {
        throw '-Rb100Load12Cost240Replay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
    if ($Rb100NoPathPrefixCapture -or $Rb100Load12Cap17Replay -or
            $Rb100Load12Cost240RemainderReplay -or $Rb100FaultMatrix -or
            $Rb100ConvergenceTrace -or $Rb100AdaptiveStudy -or
            $Rb100DiagnosticFault -or $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100Load12Cost240Replay excludes other RB100 diagnostic modes.'
    }
}
if ($Rb100Load12Cost240RemainderReplay) {
    if ($Rb100Load12Cap17Replay -or $Rb100Load12Cost240Replay) {
        throw '-Rb100Load12Cost240RemainderReplay excludes the other LOAD12 replay modes.'
    }
    if ($Suite.Count -ne 1 -or
            $Suite[0] -cne 'Rb100Load12DetachedBaselineContractTest') {
        throw '-Rb100Load12Cost240RemainderReplay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
    if ($Rb100NoPathPrefixCapture -or $Rb100FaultMatrix -or
            $Rb100ConvergenceTrace -or $Rb100AdaptiveStudy -or
            $Rb100DiagnosticFault -or $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100Load12Cost240RemainderReplay excludes other RB100 diagnostic modes.'
    }
}

if ($Rb100Load12Cost240GuardReplay) {
    if ($Rb100Load12Cap17Replay -or $Rb100Load12Cost240Replay -or
            $Rb100Load12Cost240RemainderReplay -or $Rb100NoPathPrefixCapture -or
            $Rb100FaultMatrix -or $Rb100ConvergenceTrace -or $Rb100AdaptiveStudy -or
            $Rb100DiagnosticFault -or $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100Load12Cost240GuardReplay excludes all other RB100 diagnostic modes.'
    }
    if ($Suite.Count -ne 1 -or
            $Suite[0] -cne 'Rb100Load12DetachedBaselineContractTest') {
        throw '-Rb100Load12Cost240GuardReplay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
}

if ($Rb100Load12Cost240GuardGraphReplay) {
    if ($RetainedPreviewRecoveryContractOnly -or $ActivePreviewRecoveryContractOnly -or
            $NativeListenerContractOnly -or $Rb100FaultMatrix -or
            $Rb100NoPathPrefixCapture -or $Rb100Load12Cap17Replay -or
            $Rb100Load12Cost240Replay -or $Rb100Load12Cost240RemainderReplay -or
            $Rb100Load12Cost240GuardReplay -or $Rb100ConvergenceTrace -or
            $Rb100AdaptiveStudy -or $Rb100DiagnosticFault -or
            $Rb100DiagnosticDt -ne '0.0001') {
        throw '-Rb100Load12Cost240GuardGraphReplay excludes all other diagnostic modes.'
    }
    if ($Suite.Count -ne 1 -or
            $Suite[0] -cne 'Rb100Load12DetachedBaselineContractTest') {
        throw '-Rb100Load12Cost240GuardGraphReplay requires exactly -Suite Rb100Load12DetachedBaselineContractTest.'
    }
}
function Write-Q30CasePlanMetadataFailure {
    param(
        [Parameter(Mandatory = $true)][string]$Seed,
        [Parameter(Mandatory = $true)][string]$Violation,
        [string[]]$Lines = @()
    )
    $safeViolation = [regex]::Replace($Violation,
        '(?i)(?:[A-Z]:\\|\\\\)[^\r\n,;)]*', '<path>')
    Write-Host ('Q30_CASE_PLAN_PREFLIGHT_FAILURE seed=' + $Seed +
        ' violation=' + $safeViolation)
    foreach ($line in @($Lines)) {
        if ($line -cmatch '^Q30_CASE_PLAN(?:\s|$)') {
            Write-Host $line
        }
    }
}
function Get-Q30CasePlanMetadata {
    param(
        [Parameter(Mandatory = $true)][string]$JavaExe,
        [Parameter(Mandatory = $true)][string]$ClassPath,
        [Parameter(Mandatory = $true)][string]$Seed
    )
    $arguments = @('-ea', '-cp', $ClassPath,
        'com.lushprojects.circuitjs1.client.Q30ServiceFlowContractTest',
        '--describe-plan', $Seed)
    $lines = @()
    try {
    $described = Invoke-VerifierBoundedProcess $JavaExe $arguments 60000
    $lines = @($described.Stdout -split '\r?\n' | Where-Object { $_.Length -gt 0 })
    if (-not $described.TerminationProven -or $described.ExitCode -ne 0 -or
            $lines.Count -ne 1 -or $lines[0] -cnotmatch '^Q30_CASE_PLAN \{.+\}$') {
        throw ('Q30 plan description failed exact seed ' + $Seed +
            ', exit=' + $described.ExitCode + ', termination=' +
            $described.TerminationProven)
    }
    $rawLine = $lines[0]
    try {
        $plan = $rawLine.Substring('Q30_CASE_PLAN '.Length) | ConvertFrom-Json -ErrorAction Stop
    } catch {
        throw ('Q30 plan description JSON is invalid for seed ' + $Seed + ': ' +
            $_.Exception.Message)
    }
    if ($plan.schema -ne 1 -or $plan.seed -isnot [string] -or
            $plan.seed -cne $Seed -or $plan.planEpoch -ne 4 -or
            $plan.canonical -isnot [string] -or
            $plan.canonical -cnotmatch ('^rb30-plan@4;seed=' +
                [regex]::Escape($Seed) + ';topology=[A-Z0-9_]+;support=')) {
        throw ('Q30 plan description has foreign schema, epoch, seed, or identity for ' + $Seed)
    }
    if ($plan.channelCount -notin @(1, 2)) {
        throw ('Q30 plan description has unsupported channel count for seed ' + $Seed)
    }
    [string[]]$expectedChannels = if ($plan.channelCount -eq 1) { @('A') } else { @('A', 'B') }
    $actualChannels = @($plan.activeChannels)
    if ($actualChannels.Count -ne $expectedChannels.Count) {
        throw ('Q30 active-channel count mismatch for seed ' + $Seed)
    }
    for ($index = 0; $index -lt $expectedChannels.Count; $index++) {
        if ($actualChannels[$index] -cne $expectedChannels[$index]) {
            throw ('Q30 active-channel order mismatch for seed ' + $Seed)
        }
    }
    if ($plan.support.C12 -isnot [bool] -or $plan.support.S5 -isnot [bool] -or
            $plan.support.S12 -isnot [bool] -or $plan.support.bleeder5 -isnot [bool] -or
            $plan.support.filters -notin @(0, 1, 2, 3) -or
            $plan.support.outputIndicators -notin @(0, 1, 2, 3)) {
        throw ('Q30 support identity is malformed for seed ' + $Seed)
    }
    $supportIdentity = 'C12:' + $plan.support.C12.ToString().ToLowerInvariant() +
        ',S5:' + $plan.support.S5.ToString().ToLowerInvariant() +
        ',S12:' + $plan.support.S12.ToString().ToLowerInvariant() +
        ',filters:' + $plan.support.filters +
        ',outputIndicators:' + $plan.support.outputIndicators +
        ',bleeder5:' + $plan.support.bleeder5.ToString().ToLowerInvariant()
    if ($plan.canonical -cnotmatch (';support=' + [regex]::Escape($supportIdentity) + ';')) {
        throw ('Q30 plan support JSON disagrees with canonical identity for seed ' + $Seed)
    }
    $axisMatch = [regex]::Match($plan.canonical,
        ';topology=(RB30_CH[12]_(SEPARATE_DIRECT|SHARED_DIRECT|SHARED_HYSTERETIC)_A_(BJT|NMOS)(?:_B_(BJT|NMOS))?);')
    if (-not $axisMatch.Success -or
            [int]$axisMatch.Groups[1].Value.Substring(7, 1) -ne $plan.channelCount -or
            ($plan.channelCount -eq 1 -and $axisMatch.Groups[4].Success) -or
            ($plan.channelCount -eq 2 -and -not $axisMatch.Groups[4].Success) -or
            $plan.referenceArrangement -cne $axisMatch.Groups[2].Value) {
        throw ('Q30 topology/reference identity is malformed for seed ' + $Seed)
    }
    $expectedTopology = $axisMatch.Groups[1].Value +
        '_C12_' + $(if ($plan.support.C12) { 'Y' } else { 'N' }) +
        '_S5_' + $(if ($plan.support.S5) { 'Y' } else { 'N' }) +
        '_S12_' + $(if ($plan.support.S12) { 'Y' } else { 'N' }) +
        '_F' + $plan.support.filters + '_O' + $plan.support.outputIndicators +
        '_B5_' + $(if ($plan.support.bleeder5) { 'Y' } else { 'N' })
    if ($plan.topology -cne $expectedTopology -or
            $plan.canonical -cnotmatch (';packages=' + $plan.packageCount + ';') -or
            $plan.packageCount -lt 20 -or $plan.packageCount -gt 40) {
        throw ('Q30 topology/package identity is inconsistent for seed ' + $Seed)
    }
    $relay = if ($plan.channelCount -eq 1) { 'KA' } else { 'KB' }
    $relayFault = if ($plan.channelCount -eq 1) {
        'RELAY_A_COIL_OPEN'
    } else {
        'RELAY_B_COIL_OPEN'
    }
    $expectedFaults = @(
        @{ Id = 'DREV_OPEN'; Owner = 'DREV' },
        @{ Id = 'REN_OPEN'; Owner = 'REN' },
        @{ Id = 'SENSOR_A_OPEN'; Owner = 'RSA' },
        @{ Id = 'DRIVE_A_OPEN'; Owner = 'RDA' },
        @{ Id = $relayFault; Owner = $relay }
    )
    $faults = @($plan.faults)
    if ($faults.Count -ne $expectedFaults.Count) {
        throw ('Q30 plan fault count mismatch for seed ' + $Seed)
    }
    for ($index = 0; $index -lt $expectedFaults.Count; $index++) {
        if ($faults[$index].id -cne $expectedFaults[$index].Id -or
                $faults[$index].owner -cne $expectedFaults[$index].Owner) {
            throw ('Q30 plan fault/owner/order mismatch for seed ' + $Seed +
                ' at ordinal ' + $index)
        }
    }
    $stateCount = 1 -shl $plan.channelCount
    $expectedSamples = (7 + $plan.channelCount) * $stateCount + 1
    $expectedWorkUnits = $stateCount + 1
    if ($plan.diagnosticProviderDeveloper -cne 'rb30-control-diagnostic@2' -or
            $plan.diagnosticProviderNormal -cne 'rb30-control-diagnostic@4' -or
            $plan.diagnosticTemplate -cne 'RB30_CHANNEL_INPUT_SWEEP_V1' -or
            $plan.temporalContract -cne 'RB30_CHANNEL_FUNCTION@4' -or
            $plan.diagnosticSamplesPerHypothesis -ne $expectedSamples -or
            $plan.sampleSeconds -ne 0.03 -or
            $plan.profileWorkUnits -ne $expectedWorkUnits -or
            $plan.customerRetestWorkUnits -ne $expectedWorkUnits -or
            $plan.maxJobMillis -ne 90000 -or $plan.maxJobSteps -ne 640 -or
            $plan.activeOperationMillis -ne 5000) {
        throw ('Q30 plan provider, evidence, or unchanged job-budget contract mismatch for seed ' + $Seed)
    }
    $executionFaults = New-Object Collections.Generic.List[string]
    $executionFaults.Add($relayFault)
    foreach ($fault in $expectedFaults[0..3]) { $executionFaults.Add($fault.Id) }
    return [pscustomobject]@{
        Seed = $Seed
        RawLine = $rawLine
        Canonical = $plan.canonical
        SupportIdentity = $supportIdentity
        Topology = $expectedTopology
        ChannelCount = [int]$plan.channelCount
        ActiveChannels = $expectedChannels
        PackageCount = [int]$plan.packageCount
        RelayFault = $relayFault
        FaultIds = @($executionFaults.ToArray())
    }
    } catch {
        Write-Q30CasePlanMetadataFailure -Seed $Seed -Violation ([string]$_.Exception.Message) -Lines $lines
        throw
    }
}

function Test-Q30SensitivityCaseOutput {
    param(
        [Parameter(Mandatory = $true)][string]$Stdout,
        [Parameter(Mandatory = $true)][string]$Seed,
        [Parameter(Mandatory = $true)][string]$FaultId,
        [Parameter(Mandatory = $true)][string]$SupportIdentity,
        [Parameter(Mandatory = $true)][string]$Topology,
        [Parameter(Mandatory = $true)][string]$Canonical,
        [Parameter(Mandatory = $true)][bool]$TerminationProven,
        [Parameter(Mandatory = $true)][int]$ExitCode
    )
    $pairRows = @($Stdout -split '\r?\n' | Where-Object {
        $_.StartsWith('Q30_STEP_PAIR ')
    })
    $caseIdentityPattern = ' support=' + [regex]::Escape($SupportIdentity) +
        ' topology=' + [regex]::Escape($Topology) +
        ' canonicalPlan=' + [regex]::Escape($Canonical)
    $pairPattern = '^Q30_STEP_PAIR seed=' + [regex]::Escape($Seed) +
        $caseIdentityPattern + ' fault=' + [regex]::Escape($FaultId) + ' '
    $finalPattern = '(?m)^PASS: Q30 production solver step sensitivity assertions=\d+ seed=' +
        [regex]::Escape($Seed) + $caseIdentityPattern + ' faults=1 ' +
        'referenceMaximumStepSeconds=2\.50000000e-06 ' +
        'productionCandidateMaximumStepSeconds=2\.00000000e-05 ' +
        'candidateKind=PRODUCTION_20_US elapsedMillis=\d+\r?$'
    $finalRows = @($Stdout -split '\r?\n' | Where-Object {
        [regex]::IsMatch($_, $finalPattern)
    })
    return $TerminationProven -and $ExitCode -eq 0 -and
        $pairRows.Count -eq 1 -and [regex]::IsMatch($pairRows[0], $pairPattern) -and
        $finalRows.Count -eq 1
}

function Test-CurrentContractPassMarker {
    param(
        [Parameter(Mandatory = $true)][AllowEmptyString()][string]$Stdout,
        [Parameter(Mandatory = $true)][string]$Marker,
        [Parameter(Mandatory = $true)][bool]$TerminationProven,
        [Parameter(Mandatory = $true)][int]$ExitCode
    )
    if (-not $TerminationProven -or $ExitCode -ne 0) { return $false }
    if ([String]::IsNullOrEmpty($Marker)) { return $false }
    $expected = 'PASS: ' + $Marker
    $matchingLines = @($Stdout -split '\r?\n' | Where-Object {
        $_.StartsWith($expected, [StringComparison]::Ordinal)
    })
    if ($matchingLines.Count -ne 1) { return $false }
    if (-not ($Marker.EndsWith(' ') -or $Marker.EndsWith('=') -or $Marker.EndsWith(':')) -and
            $matchingLines[0].Length -gt $expected.Length -and
            [Char]::IsLetterOrDigit($matchingLines[0][$expected.Length])) {
        return $false
    }
    return $true
}

function Invoke-CurrentRetainedPreviewRecoveryContract {
    param([string]$RepositoryRoot, [string]$PowerShellExe)
    $tested = Invoke-VerifierBoundedProcess $PowerShellExe @('-NoProfile',
        '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $RepositoryRoot 'tests/contracts/retained-preview-recovery-contract.ps1')) 60000
    Write-Host $tested.Stdout
    if ($tested.Stderr) { Write-Host $tested.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $tested.Stdout `
                -Marker 'retained preview recovery fixture contract; assertions=' `
                -TerminationProven $tested.TerminationProven `
                -ExitCode $tested.ExitCode)) {
        throw ('Retained preview recovery fixture contract failed, exit ' + $tested.ExitCode)
    }
    return [string]$tested.Stdout
}

function Invoke-CurrentActivePreviewRecoveryContract {
    param([string]$RepositoryRoot, [string]$PowerShellExe)
    $modulePath = Join-Path $RepositoryRoot 'scripts/VerifierIsolation.psm1'
    $expectedModuleSha256 = Get-VerifierFileSha256 $modulePath
    $tested = Invoke-VerifierBoundedProcess $PowerShellExe @('-NoProfile',
        '-ExecutionPolicy', 'Bypass', '-File', (Join-Path $RepositoryRoot 'tests/contracts/active-preview-recovery-contract.ps1'),
        '-ModulePath', $modulePath, '-ExpectedModuleSha256', $expectedModuleSha256) 60000
    Write-Host $tested.Stdout
    if ($tested.Stderr) { Write-Host $tested.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $tested.Stdout `
                -Marker 'active preview recovery synthetic admission/source-order fixtures; assertions=131; scope=synthetic-source-contract-only; host-recovery=NOT_RUN' `
                -TerminationProven $tested.TerminationProven `
                -ExitCode $tested.ExitCode)) {
        throw ('Active preview recovery synthetic fixture contract failed, exit ' + $tested.ExitCode)
    }
    return [string]$tested.Stdout
}

function Invoke-CurrentNativeListenerContract {
    param([string]$RepositoryRoot, [string]$PowerShellExe)
    $nativeTestPath = Join-Path $RepositoryRoot 'tests/contracts/native-listener.ps1'
    $nativeTested = Invoke-VerifierBoundedProcess $PowerShellExe @('-NoProfile',
        '-ExecutionPolicy', 'Bypass', '-File', $nativeTestPath) 60000
    Write-Host $nativeTested.Stdout
    if ($nativeTested.Stderr) { Write-Host $nativeTested.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $nativeTested.Stdout `
                -Marker 'native listener contracts assertions=' `
                -TerminationProven $nativeTested.TerminationProven `
                -ExitCode $nativeTested.ExitCode)) {
        throw ('Native listener pure contract failed, exit ' + $nativeTested.ExitCode)
    }

    $netstatTestPath = Join-Path $RepositoryRoot 'tests/contracts/native-listener-netstat.ps1'
    $netstatTested = Invoke-VerifierBoundedProcess $PowerShellExe @('-NoProfile',
        '-ExecutionPolicy', 'Bypass', '-File', $netstatTestPath) 60000
    Write-Host $netstatTested.Stdout
    if ($netstatTested.Stderr) { Write-Host $netstatTested.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $netstatTested.Stdout `
                -Marker 'native listener netstat contracts assertions=' `
                -TerminationProven $netstatTested.TerminationProven `
                -ExitCode $netstatTested.ExitCode)) {
        throw ('Native listener netstat contract failed, exit ' + $netstatTested.ExitCode)
    }
    return [String]::Join([Environment]::NewLine,
        @([string]$nativeTested.Stdout, [string]$netstatTested.Stdout))
}

function Get-DensePcbPackingCohortReceipt {
    param(
        [Parameter(Mandatory = $true)][string]$Stdout,
        [Parameter(Mandatory = $true)][ValidateSet('cohort-1','cohort-2')][string]$Cohort,
        [Parameter(Mandatory = $true)][string[]]$ExpectedSeeds
    )
    $lines = @($Stdout -split '\r?\n')
    $rows = @($lines | Where-Object {
        $_.StartsWith('DENSE_MATCHED ', [StringComparison]::Ordinal)
    })
    if ($rows.Count -ne $ExpectedSeeds.Count) {
        throw ('Dense PCB packing ' + $Cohort + ' expected ' + $ExpectedSeeds.Count +
            ' matched rows, found ' + $rows.Count)
    }
    $observedSeeds = New-Object Collections.Generic.List[string]
    for ($index = 0; $index -lt $ExpectedSeeds.Count; $index++) {
        $row = [regex]::Match($rows[$index],
            '^DENSE_MATCHED seed=(-?\d+) before=(\d+) after=(\d+) published=(\d+)x(\d+)$')
        if (-not $row.Success -or $row.Groups[1].Value -cne $ExpectedSeeds[$index]) {
            throw ('Dense PCB packing ' + $Cohort + ' matched row order/shape mismatch at ' +
                $index + '; expected seed ' + $ExpectedSeeds[$index])
        }
        $observedSeeds.Add($row.Groups[1].Value)
    }
    $summaryLines = @($lines | Where-Object {
        $_.StartsWith('PASS: dense PCB packing cohort=', [StringComparison]::Ordinal)
    })
    $summaryPattern = '^PASS: dense PCB packing cohort=' + [regex]::Escape($Cohort) +
        ' seeds=' + $ExpectedSeeds.Count + ' assertions=(\d+) reduced=(\d+) areaSum=(\d+)$'
    if ($summaryLines.Count -ne 1) {
        throw ('Dense PCB packing ' + $Cohort + ' expected one exact cohort summary, found ' +
            $summaryLines.Count)
    }
    $summary = [regex]::Match($summaryLines[0], $summaryPattern)
    if (-not $summary.Success -or [int]$summary.Groups[1].Value -lt 1 -or
            [int]$summary.Groups[2].Value -lt 1 -or
            [int]$summary.Groups[2].Value -gt $ExpectedSeeds.Count -or
            [long]$summary.Groups[3].Value -lt 1) {
        throw ('Dense PCB packing ' + $Cohort + ' summary values are invalid.')
    }
    return [pscustomobject]@{
        Cohort = $Cohort
        SeedCsv = [String]::Join(',', $observedSeeds)
        SeedCount = $observedSeeds.Count
        Assertions = [int]$summary.Groups[1].Value
        Reduced = [int]$summary.Groups[2].Value
        AreaSum = [long]$summary.Groups[3].Value
    }
}

$taskRoot = ''
$resultCode = 2
try {
    if ($RetainedPreviewRecoveryContractOnly) {
        $otherSelections = @($PSBoundParameters.Keys | Where-Object {
            $_ -notin @('RetainedPreviewRecoveryContractOnly', 'ReceiptOutputPath',
                'Verbose', 'Debug', 'ErrorAction', 'WarningAction', 'InformationAction',
                'ErrorVariable', 'WarningVariable', 'InformationVariable',
                'OutVariable', 'OutBuffer', 'PipelineVariable')
        })
        if ($otherSelections.Count -ne 0) {
            throw '-RetainedPreviewRecoveryContractOnly excludes other contract selections and toolchains.'
        }
        Import-Module (Join-Path $PSScriptRoot 'VerifierIsolation.psm1') -Force
        $repositoryRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
        $powershell = Join-Path $env:SystemRoot 'System32/WindowsPowerShell/v1.0/powershell.exe'
        $focusedReceipt = Invoke-CurrentRetainedPreviewRecoveryContract $repositoryRoot $powershell
        if ($ReceiptOutputPath) {
            [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                $focusedReceipt, (New-Object Text.UTF8Encoding($false)))
        }
        Write-Host 'PASS: focused retained preview recovery fixtures. Java matrix and real host recovery NOT RUN.'
        exit 0
    }
    if ($ActivePreviewRecoveryContractOnly) {
        $otherSelections = @($PSBoundParameters.Keys | Where-Object {
            $_ -notin @('ActivePreviewRecoveryContractOnly', 'ReceiptOutputPath',
                'Verbose', 'Debug', 'ErrorAction', 'WarningAction', 'InformationAction',
                'ErrorVariable', 'WarningVariable', 'InformationVariable',
                'OutVariable', 'OutBuffer', 'PipelineVariable')
        })
        if ($otherSelections.Count -ne 0) {
            throw '-ActivePreviewRecoveryContractOnly excludes other contract selections and toolchains.'
        }
        Import-Module (Join-Path $PSScriptRoot 'VerifierIsolation.psm1') -Force
        $repositoryRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
        $powershell = Join-Path $env:SystemRoot 'System32/WindowsPowerShell/v1.0/powershell.exe'
        $focusedReceipt = Invoke-CurrentActivePreviewRecoveryContract $repositoryRoot $powershell
        if ($ReceiptOutputPath) {
            [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                $focusedReceipt, (New-Object Text.UTF8Encoding($false)))
        }
        Write-Host 'PASS: focused active preview recovery synthetic fixtures. Java matrix and real host recovery NOT RUN.'
        exit 0
    }
    if ($NativeListenerContractOnly) {
        $otherSelections = @($PSBoundParameters.Keys | Where-Object {
            $_ -notin @('NativeListenerContractOnly', 'ReceiptOutputPath',
                'Verbose', 'Debug', 'ErrorAction', 'WarningAction', 'InformationAction',
                'ErrorVariable', 'WarningVariable', 'InformationVariable',
                'OutVariable', 'OutBuffer', 'PipelineVariable')
        })
        if ($otherSelections.Count -ne 0) {
            throw '-NativeListenerContractOnly excludes other contract selections and toolchains.'
        }
        Import-Module (Join-Path $PSScriptRoot 'VerifierIsolation.psm1') -Force
        $repositoryRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
        $powershell = Join-Path $env:SystemRoot 'System32/WindowsPowerShell/v1.0/powershell.exe'
        $focusedReceipt = Invoke-CurrentNativeListenerContract $repositoryRoot $powershell
        if ($ReceiptOutputPath) {
            [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                $focusedReceipt, (New-Object Text.UTF8Encoding($false)))
        }
        Write-Host 'PASS: focused native listener pure contracts. Java matrix and native OS queries NOT RUN.'
        exit 0
    }
    $distinctSuites = @($Suite | Select-Object -Unique)
    if ($distinctSuites.Count -ne $Suite.Count) {
        throw 'Select each current contract suite at most once.'
    }
    if ($PSBoundParameters.ContainsKey('QuickPlayGateSeeds')) {
        $fixtureSuites = @($Suite)
        if ($fixtureSuites.Count -ne 1 -or $fixtureSuites[0] -cne 'QuickPlayGateCorpus') {
            throw '-QuickPlayGateSeeds is allowed only with exactly -Suite QuickPlayGateCorpus.'
        }
        $distinctFixtureSeeds = @($QuickPlayGateSeeds | Select-Object -Unique)
        if ($QuickPlayGateSeeds.Count -lt 1 -or $QuickPlayGateSeeds.Count -gt 128 -or
                $distinctFixtureSeeds.Count -ne $QuickPlayGateSeeds.Count) {
            throw '-QuickPlayGateSeeds requires 1-128 distinct signed-long values.'
        }
    }
    if ($PSBoundParameters.ContainsKey('Q30PlanSeeds')) {
        $planFixtureSuites = @($Suite)
        if ($planFixtureSuites.Count -ne 1 -or $planFixtureSuites[0] -cne 'Q30PlanContractTest') {
            throw '-Q30PlanSeeds is allowed only with exactly -Suite Q30PlanContractTest.'
        }
        $distinctPlanSeeds = @($Q30PlanSeeds | Select-Object -Unique)
        if ($Q30PlanSeeds.Count -lt 1 -or $Q30PlanSeeds.Count -gt 128 -or
                $distinctPlanSeeds.Count -ne $Q30PlanSeeds.Count) {
            throw '-Q30PlanSeeds requires 1-128 distinct signed-long values.'
        }
    }
    Import-Module (Join-Path $PSScriptRoot 'VerifierIsolation.psm1') -Force
    $repositoryRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
    if ([String]::IsNullOrWhiteSpace($JavaHome)) {
        throw 'Select JDK 8 with -JavaHome or JAVA_HOME.'
    }
    $selectedJavaHome = (Resolve-Path -LiteralPath $JavaHome).Path
    $java = Join-Path $selectedJavaHome 'bin/java.exe'
    $javac = Join-Path $selectedJavaHome 'bin/javac.exe'
    $javaVersion = Invoke-VerifierBoundedProcess $java @('-version') 15000
    $javacVersion = Invoke-VerifierBoundedProcess $javac @('-version') 15000
    if ($javaVersion.ExitCode -ne 0 -or -not $javaVersion.TerminationProven -or
            ($javaVersion.Stdout + $javaVersion.Stderr) -notmatch 'version\s+"1\.8\.' -or
            $javacVersion.ExitCode -ne 0 -or -not $javacVersion.TerminationProven -or
            ($javacVersion.Stdout + $javacVersion.Stderr) -notmatch 'javac\s+1\.8\.') {
        throw 'The selected toolchain is not a verified JDK 8 compiler/runtime.'
    }
    Write-Host ('JDK: ' + ($javacVersion.Stdout + $javacVersion.Stderr).Trim())

    $powershell = Join-Path $env:SystemRoot 'System32/WindowsPowerShell/v1.0/powershell.exe'
    $runnerContractPath = Join-Path $repositoryRoot 'tests/contracts/current-contract-runner-contract.ps1'
    $runnerContract = Invoke-VerifierBoundedProcess $powershell @('-NoProfile',
        '-ExecutionPolicy', 'Bypass', '-File', $runnerContractPath) 60000
    Write-Host $runnerContract.Stdout
    if ($runnerContract.Stderr) { Write-Host $runnerContract.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $runnerContract.Stdout `
                -Marker 'current-contract runner pass detection assertions=' `
                -TerminationProven $runnerContract.TerminationProven `
                -ExitCode $runnerContract.ExitCode)) {
        throw ('Current-contract runner self-test failed, exit ' + $runnerContract.ExitCode)
    }

    $tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
    $taskRoot = Join-Path $tempRoot ('TroubleshootJS-current-contracts-' +
        [Guid]::NewGuid().ToString('N'))
    Assert-VerifierNoReparseAncestors $taskRoot
    if (Test-Path -LiteralPath $taskRoot) { throw 'Current-contract scratch already exists.' }
    New-Item -ItemType Directory -Path $taskRoot | Out-Null
    $classes = Join-Path $taskRoot 'classes'
    $emptySourcePath = Join-Path $taskRoot 'empty-sourcepath'
    New-Item -ItemType Directory -Path $classes, $emptySourcePath | Out-Null
    $gwtJars = @('gwt-user-2.7.0.jar', 'gwt-dev-2.7.0.jar') | ForEach-Object {
        $jar = Join-Path $repositoryRoot ('.tools/gwt-2.7.0/' + $_)
        if (-not (Test-Path -LiteralPath $jar -PathType Leaf)) {
            throw ('Missing repository GWT dependency: ' + $_)
        }
        $jar
    }
    $classPath = [String]::Join(';', @($classes) + @($gwtJars))

    # The accepted Task35 developer verifier contains a generic reference
    # comparison accepted by GWT but rejected by javac8. Exclude only that
    # unrelated verifier, with a fail-closed replacement: invoking it fails.
    # All current production source comes from the checkout, except for the
    # exact CirSim.console and E06 string/grid-UI scratch adapters selected below.
    $stub = Join-Path $taskRoot 'PhysicalSpecificationDeveloperVerifier.java'
    [IO.File]::WriteAllText($stub, @'
package com.lushprojects.circuitjs1.client;
final class PhysicalSpecificationDeveloperVerifier {
    static void verify(CirSim sim) {
        throw new UnsupportedOperationException(
            "Task35 verifier requires the separate GWT production gate");
    }
}
'@, (New-Object Text.UTF8Encoding($false)))
    $needsQ30NativeLoggerBridge = $Suite.Count -eq 0 -or $Suite -contains 'U05DifficultyContractTest' -or $Suite -contains 'ControlledSourceDerivativeContractTest' -or
        $Suite -contains 'Rb100ElectricalPilotContractTest' -or
        $Suite -contains 'A07ExecutionContractTest' -or
        $Suite -contains 'PcbPlacementDiagnosticsContractTest' -or
        $Suite -contains 'Rb100P07PolicyDiagnosticContractTest' -or
        $Suite -contains 'Rb100QualityZeroViaGraphContractTest' -or
        $Suite -contains 'Rb100Load12ZeroViaGraphContractTest' -or
        $Suite -contains 'Rb100Load12DetachedBaselineContractTest' -or
        $Suite -contains 'Rb100P07BranchDiagnosticContractTest' -or
        $Suite -contains 'P07BranchDiagnosticsContractTest' -or
        $Suite -contains 'P07TerminalOnlyDiagnosticsContractTest' -or
        $Suite -contains 'P07OrderingCandidatesContractTest' -or
        $Suite -contains 'P07RelaxedDistanceBoundContractTest' -or
        $Suite -contains 'P07GeometryEpochDiagnosticContractTest' -or
        $Suite -contains 'PcbCorridorOrientationContractTest' -or
        $Suite -contains 'P07GridEligibilityContractTest' -or
        $Suite -contains 'P07FixedPrefixObservationContractTest' -or
        $Suite -contains 'Rb100FixedPrefixCaptureContractTest' -or
        $Suite -contains 'PhysicalServiceabilityContractTest' -or
        $Suite -contains 'PcbRoleWidthOwnerIdentityContractTest' -or
        $Suite -contains 'InductorAcceptedStateContractTest' -or
        $Suite -contains 'Q30ServiceFlowContractTest' -or
        $Suite -contains 'Q30PowerReadinessContractTest' -or
        $Suite -contains 'Q30TemporalWorkContractTest' -or
        $Suite -contains 'DiagnosticServicePreparationContractTest' -or
        $Suite -contains 'Q30CatalogTransferContractTest' -or
        $Suite -contains 'Q30SolverStepSensitivityContractTest' -or
        $Suite -contains 'E02RegulatorContractTest' -or
        $Suite -contains 'E02RegulatorKneeContractTest' -or
        $Suite -contains 'E02BoundedTangentContractTest' -or
        $Suite -contains 'E04SensorControlContractTest' -or
        $Suite -contains 'E04DecisionMemoryContractTest' -or
        $Suite -contains 'E06ConverterPilotContractTest' -or $Suite -contains 'E06AcceptedStateContractTest' -or
        $Suite -contains 'Rb56PowerStageContractTest' -or
        $Suite -contains 'Rb56ModelIdentityContractTest' -or
        $Suite -contains 'ConverterPhysicalPartContractTest' -or
        $Suite -contains 'CapacitorStoragePartContractTest' -or
        $Suite -contains 'PowerServicePartContractTest' -or
        $Suite -contains 'Rb56ControlTailContractTest' -or
        $Suite -contains 'Rb56AssemblyContractTest' -or
        $Suite -contains 'Rb56SessionBackingContractTest' -or
        $Suite -contains 'Rb56FaultPopulationContractTest' -or
        $Suite -contains 'Rb56TemporalWorkContractTest' -or
        $Suite -contains 'Rb56DependencyCaptureContractTest' -or
        $Suite -contains 'Rb56InstrumentAdmissionContractTest' -or
        $Suite -contains 'InCircuitResistanceContractTest' -or
        $Suite -contains 'E08JumperContractTest' -or
        $Suite -contains 'E08TraceRepairContractTest' -or
        $Suite -contains 'E08EveryBoardCopperContractTest' -or
        $Suite -contains 'Rb56InCircuitReverseContractTest' -or
        $Suite -contains 'Rb56PhysicalOwnerContractTest' -or
        $Suite -contains 'Rb56NormalPackingCensusContractTest' -or
        $Suite -contains 'PcbBoardDensityContractTest' -or
        $Suite -contains 'QuickPlayPhysicalMatrixContractTest' -or
        $Suite -contains 'E05PowerContractTest' -or
        $Suite -contains 'E05InstalledFixtureContractTest' -or
        $Suite -contains 'SensorControlFamilyContractTest' -or
        $Suite -contains 'E07TimerContractTest' -or
        $Suite -contains 'E09PoweredChipContractTest' -or
        $Suite -contains 'E09LevelMonitorContractTest' -or
        $Suite -contains 'E09InterlockContractTest' -or
        $Suite -contains 'E10ToggleLightContractTest' -or
        $Suite -contains 'E10ButtonCounterContractTest' -or
        $Suite -contains 'E11SegmentDisplayContractTest' -or
        $Suite -contains 'E12LampDriverContractTest' -or
        $Suite -contains 'E12InterfaceBoardsContractTest' -or
        $Suite -contains 'E14MotorDriveContractTest' -or
        $Suite -contains 'McuFanControllerContractTest' -or
        $Suite -contains 'IntermittentRelayContractTest' -or
        $Suite -contains 'PartStressContractTest' -or
        $Suite -contains 'ThermalContractTest' -or
        $Suite -contains 'ServiceReturnContractTest' -or
        $Suite -contains 'JobReviewContractTest' -or
        $Suite -contains 'CapacitanceContractTest' -or
        $Suite -contains 'TimedLampContractTest' -or
        $Suite -contains 'ImportedCircuitContractTest' -or
        $Suite -contains 'ImportedChipContractTest' -or
        $Suite -contains 'ImportedRelayContractTest' -or
        $Suite -contains 'ImportedSupportContractTest' -or
        $Suite -contains 'ImportedCorpusContractTest' -or
        $Suite -contains 'ImportedScaleContractTest' -or
        $Suite -contains 'E13AcLampContractTest' -or
        $Suite -contains 'U11SignalGeneratorContractTest' -or
        $Suite -contains 'U11PreampContractTest' -or
        $Suite -contains 'U12CurrentMeterContractTest' -or
        $Suite -contains 'U10LogicProbeContractTest' -or
        $Suite -contains 'E10SequentialBoardsContractTest' -or
        $Suite -contains 'E10JkControlContractTest' -or
        $Suite -contains 'U09TwoChannelScopeContractTest'
    $needsE06NativeBridge = $Suite.Count -eq 0 -or $Suite -contains 'E08EveryBoardCopperContractTest' -or $Suite -contains 'U05DifficultyContractTest' -or $Suite -contains 'ControlledSourceDerivativeContractTest' -or $Suite -contains 'E06ConverterPilotContractTest' -or $Suite -contains 'E06AcceptedStateContractTest' -or
        $Suite -contains 'Rb100ElectricalPilotContractTest' -or
        $Suite -contains 'ProceduralFamilyContractTest' -or
        $Suite -contains 'A07ExecutionContractTest' -or
        $Suite -contains 'PcbPlacementDiagnosticsContractTest' -or
        $Suite -contains 'Rb100P07PolicyDiagnosticContractTest' -or
        $Suite -contains 'Rb100QualityZeroViaGraphContractTest' -or
        $Suite -contains 'Rb100Load12ZeroViaGraphContractTest' -or
        $Suite -contains 'Rb100Load12DetachedBaselineContractTest' -or
        $Suite -contains 'Rb100P07BranchDiagnosticContractTest' -or
        $Suite -contains 'P07BranchDiagnosticsContractTest' -or
        $Suite -contains 'P07TerminalOnlyDiagnosticsContractTest' -or
        $Suite -contains 'P07OrderingCandidatesContractTest' -or
        $Suite -contains 'P07RelaxedDistanceBoundContractTest' -or
        $Suite -contains 'P07GeometryEpochDiagnosticContractTest' -or
        $Suite -contains 'PcbCorridorOrientationContractTest' -or
        $Suite -contains 'P07GridEligibilityContractTest' -or
        $Suite -contains 'P07FixedPrefixObservationContractTest' -or
        $Suite -contains 'Rb100FixedPrefixCaptureContractTest' -or
        $Suite -contains 'PhysicalServiceabilityContractTest' -or
        $Suite -contains 'PcbRoleWidthOwnerIdentityContractTest' -or
        $Suite -contains 'Rb56PowerStageContractTest' -or $Suite -contains 'Rb56ModelIdentityContractTest' -or
        $Suite -contains 'ConverterPhysicalPartContractTest' -or
        $Suite -contains 'PowerServicePartContractTest' -or
        $Suite -contains 'Rb56ControlTailContractTest' -or
        $Suite -contains 'Rb56AssemblyContractTest' -or
        $Suite -contains 'Rb56SessionBackingContractTest' -or
        $Suite -contains 'Rb56FaultPopulationContractTest' -or
        $Suite -contains 'Rb56TemporalWorkContractTest' -or
        $Suite -contains 'Rb56DependencyCaptureContractTest' -or
        $Suite -contains 'Rb56InstrumentAdmissionContractTest' -or
        $Suite -contains 'Rb56InCircuitReverseContractTest' -or
        $Suite -contains 'Rb56PhysicalOwnerContractTest' -or
        $Suite -contains 'Rb56NormalPackingCensusContractTest' -or
        $Suite -contains 'PcbBoardDensityContractTest' -or
        $Suite -contains 'QuickPlayPhysicalMatrixContractTest' -or
        $Suite -contains 'E07TimerContractTest' -or
        $Suite -contains 'E09PoweredChipContractTest' -or
        $Suite -contains 'E09LevelMonitorContractTest' -or
        $Suite -contains 'E09InterlockContractTest' -or
        $Suite -contains 'E10ToggleLightContractTest' -or
        $Suite -contains 'E10ButtonCounterContractTest' -or
        $Suite -contains 'E11SegmentDisplayContractTest' -or
        $Suite -contains 'E12LampDriverContractTest' -or
        $Suite -contains 'E12InterfaceBoardsContractTest' -or
        $Suite -contains 'E14MotorDriveContractTest' -or
        $Suite -contains 'McuFanControllerContractTest' -or
        $Suite -contains 'IntermittentRelayContractTest' -or
        $Suite -contains 'PartStressContractTest' -or
        $Suite -contains 'ThermalContractTest' -or
        $Suite -contains 'ServiceReturnContractTest' -or
        $Suite -contains 'JobReviewContractTest' -or
        $Suite -contains 'CapacitanceContractTest' -or
        $Suite -contains 'TimedLampContractTest' -or
        $Suite -contains 'ImportedCircuitContractTest' -or
        $Suite -contains 'ImportedChipContractTest' -or
        $Suite -contains 'ImportedRelayContractTest' -or
        $Suite -contains 'ImportedSupportContractTest' -or
        $Suite -contains 'ImportedCorpusContractTest' -or
        $Suite -contains 'ImportedScaleContractTest' -or
        $Suite -contains 'E13AcLampContractTest' -or
        $Suite -contains 'U11SignalGeneratorContractTest' -or
        $Suite -contains 'U11PreampContractTest' -or
        $Suite -contains 'U12CurrentMeterContractTest' -or
        $Suite -contains 'U10LogicProbeContractTest' -or
        $Suite -contains 'E10SequentialBoardsContractTest' -or
        $Suite -contains 'E10JkControlContractTest' -or
        $Suite -contains 'U09TwoChannelScopeContractTest'
    $nativeLoggerShim = ''
    if ($needsQ30NativeLoggerBridge) {
        # CircuitJS's unconnected-node and convergence diagnostics use JSNI.
        # Keep those diagnostics visible on the JVM and preserve every solver
        # method/model while adapting the declared JVM-only seams in a
        # task-owned source copy. Never edit the checked-in production source.
        $cirSimSource = Join-Path $repositoryRoot 'src/com/lushprojects/circuitjs1/client/CirSim.java'
        $cirSimText = [IO.File]::ReadAllText($cirSimSource)
        $loggerPattern = 'public static native void console\(String text\)\s*/\*\-\{\s*console\.log\(text\);\s*\}\-\*/;'
        $loggerRegex = New-Object Text.RegularExpressions.Regex($loggerPattern)
        $loggerMatches = $loggerRegex.Matches($cirSimText)
        if ($loggerMatches.Count -ne 1) {
            throw ('Expected exactly one CirSim JSNI console logger, found ' +
                $loggerMatches.Count)
        }
        $nativeLoggerShim = Join-Path $taskRoot 'CirSim.java'
        $loggerShimText = $loggerRegex.Replace($cirSimText,
            'public static void console(String text) { System.err.println(text); }', 1)
        if ($loggerShimText -eq $cirSimText) {
            throw 'CirSim JSNI logger replacement did not change the scratch source.'
        }
        if ($needsE06NativeBridge) {
            # GWT compares Java strings by value. JVM reference equality in this
            # existing factory otherwise rejects CompositeElm's parsed type tokens.
            # Intern only its argument in the scratch source; models/stamps stay exact.
            $factoryEntry = 'public static CircuitElm constructElement(String n, int x1, int y1){'
            if ($loggerShimText.Split(@($factoryEntry), [StringSplitOptions]::None).Count -ne 2) {
                throw 'Expected exactly one CircuitJS named-element factory entry.'
            }
            $loggerShimText = $loggerShimText.Replace($factoryEntry,
                $factoryEntry + ' n = (n == null ? null : n.intern());')
            Write-Host 'NATIVE BRIDGE: E06 scratch-only factory-name interning preserves GWT string-value dispatch; actual compiled factory gate remains required.'
        }
        if ($Rb100ConvergenceTrace) {
            # Diagnostic-only observation of the exact existing iteration order.
            # Never change convergence flags, model values or stamps. This copy
            # cannot qualify performance; it nominates a model for investigation.
            $traceNeedle = 'iterationElements[i].doStep();'
            if ($loggerShimText.Split(@($traceNeedle), [StringSplitOptions]::None).Count -ne 2) {
                throw 'Expected one exact nonlinear element-step site for the RB100 trace.'
            }
            $traceReplacement = @'
{
    boolean tsjBeforeConverged = converged;
    CircuitElm tsjElement = iterationElements[i];
    tsjElement.doStep();
    if ((subiter >= subiterCount - 10 || subiter >= 1000 && subiter % 1000 < 10) &&
            (tsjBeforeConverged && !converged ||
             tsjElement instanceof E04SensorControlModel.DecisionElement ||
             tsjElement instanceof MosfetElm || tsjElement instanceof TransistorElm)) {
        int tsjVectorIndex = -1;
        for (int tsjIndex = 0; tsjIndex < elmList.size(); tsjIndex++)
            if (elmList.get(tsjIndex) == tsjElement) { tsjVectorIndex = tsjIndex; break; }
        String tsjRail = "";
        if (tsjElement instanceof AbstractRailRegulatorElm) {
            AbstractRailRegulatorElm tsjRegulator = (AbstractRailRegulatorElm)tsjElement;
            tsjRail = " railIn=" + tsjRegulator.getInputVoltage() +
                " railOut=" + tsjRegulator.getOutputVoltage() +
                " railEnable=" + tsjRegulator.getEnableVoltage() +
                " railTarget=" + tsjRegulator.getTargetVoltage() +
                " inputCurrent=" + tsjRegulator.getInputCurrent() +
                " outputCurrent=" + tsjRegulator.getOutputCurrent();
        }
        console("RB100_NEWTON_TRACE state=UNACCEPTED_NEWTON firstSetter=" +
            (tsjBeforeConverged && !converged) +
            " t=" + t + " dt=" + timeStep + " subiter=" + subiter +
            " solverIndex=" + i + " elmIndex=" + tsjVectorIndex +
            " type=" + tsjElement.getClass().getName() +
            " origin=" + tsjElement.x + "," + tsjElement.y +
            " nodes=" + java.util.Arrays.toString(tsjElement.nodes) +
            " volts=" + java.util.Arrays.toString(tsjElement.volts) +
            " current=" + tsjElement.current + tsjRail);
    }
}
'@
            $loggerShimText = $loggerShimText.Replace($traceNeedle, $traceReplacement)
            Write-Host 'DIAGNOSTIC: RB100 last-ten first-convergence-setter trace; timing is not qualification evidence.'
        }
        [IO.File]::WriteAllText($nativeLoggerShim, $loggerShimText,
            (New-Object Text.UTF8Encoding($false)))
        Write-Host 'NATIVE BRIDGE: scratch-only exact CirSim.console -> System.err.println; CircuitJS solver/models unchanged.'
    }
    $clientSource = Join-Path $repositoryRoot 'src/com/lushprojects/circuitjs1/client'
    $nativeChipShim = ''
    if ($needsE06NativeBridge) {
        # Chip construction only reads this menu to choose drawing-grid size.
        # The E06 native fixture declares gridSize=16 / smallGrid=false; loading
        # CheckboxMenuItem would initialize browser DOM/GWT.create on the JVM.
        # Supply that exact preference in scratch, leaving pins/models unchanged.
        $chipText = [IO.File]::ReadAllText((Join-Path $clientSource 'ChipElm.java'))
        $gridRead = 'setSize(sim.smallGridCheckItem.getState() ? 1 : 2);'
        if ($chipText.Split(@($gridRead), [StringSplitOptions]::None).Count -ne 2) {
            throw 'Expected exactly one ChipElm constructor drawing-grid menu read.'
        }
        $nativeChipShim = Join-Path $taskRoot 'ChipElm.java'
        [IO.File]::WriteAllText($nativeChipShim, $chipText.Replace($gridRead, 'setSize(2);'),
            (New-Object Text.UTF8Encoding($false)))
        Write-Host 'NATIVE BRIDGE: E06 scratch-only ChipElm full-grid drawing preference (smallGrid=false); actual compiled constructor gate remains required.'
    }
    $nativeE06TraceShim = ''
    if ($Rb100ConvergenceTrace) {
        $e06TraceText = [IO.File]::ReadAllText((Join-Path $clientSource 'E06AveragedConverterElm.java'))
        $entryNeedle = 'double vin = getInputVoltage(), output = getOutputVoltage();'
        $gateNeedle = 'double driveResidual = Math.abs(trialDrive - physicalDrive);'
        foreach ($needle in @($entryNeedle, $gateNeedle)) {
            if ($e06TraceText.Split(@($needle), [StringSplitOptions]::None).Count -ne 2) {
                throw 'Expected one exact E06 trial entry and convergence gate for diagnostic observation.'
            }
        }
        $entryTrace = @'
double vin = getInputVoltage(), output = getOutputVoltage();
        boolean tsjPriorTangentReady = tangentReady;
        double tsjPriorInput = evaluationInput, tsjPriorOutput = evaluationOutput;
        double tsjPriorCurrent = inputAtEvaluation;
        double tsjPriorInputGain = inputInputGain, tsjPriorOutputGain = inputOutputGain;
'@
        $gateTrace = @'
double driveResidual = Math.abs(trialDrive - physicalDrive);
        if (sim.subIterations >= 4990 || sim.subIterations >= 1000 && sim.subIterations % 1000 < 10) {
            double tsjPhysicalInput = E06ConverterContract.quiescentFor(vin);
            if (vin > 0 && driving)
                tsjPhysicalInput += (Math.max(0, output * physicalDrive) / E06ConverterContract.EFFICIENCY +
                    resistance * physicalDrive * physicalDrive) / vin;
            double tsjPriorPrediction = tsjPriorCurrent +
                tsjPriorInputGain * (vin - tsjPriorInput) +
                tsjPriorOutputGain * (output - tsjPriorOutput);
            System.err.println("RB100_E06_TRIAL_GUARD state=UNACCEPTED_NEWTON t=" + sim.t +
                " dt=" + sim.timeStep + " subiter=" + sim.subIterations +
                " targetChanged=" + targetChanged + " dropChanged=" + dropChanged +
                " inputDeltaChanged=" + changed(lastInput, inputAtEvaluation, 1e-9) +
                " inputResidualBad=" + inputResidualBad + " boundedTrial=" + boundedTrial +
                " driveResidualBad=" + (driveResidual > 1e-9) +
                " targetDelta=" + (target - lastTarget) + " dropDelta=" + (drop - lastDrop) +
                " inputDelta=" + (inputAtEvaluation - lastInput) +
                " boundedDelta=" + (drop - requestedDrop) + " driveResidual=" + driveResidual +
                " active=" + stepActive + " duty=" + stepDuty +
                " vin=" + vin + " output=" + output + " gain=" + gain + " target=" + target +
                " requestedDrop=" + requestedDrop + " drop=" + drop +
                " evaluationOutput=" + evaluationOutput + " conductance=" + conductance +
                " portPower=" + portPower + " conversionPower=" + conversionPower +
                " driveAtEvaluation=" + driveAtEvaluation + " physicalDrive=" + physicalDrive +
                " trialDrive=" + trialDrive + " inputAtEvaluation=" + inputAtEvaluation +
                " inputInputGain=" + inputInputGain + " inputOutputGain=" + inputOutputGain +
                " quiescent=" + quiescent + " priorReady=" + tsjPriorTangentReady +
                " stampAdjacent=" + previousInputStampReady +
                " priorPrediction=" + tsjPriorPrediction + " physicalInput=" + tsjPhysicalInput +
                " priorInputResidual=" + Math.abs(tsjPriorPrediction - tsjPhysicalInput));
        }
'@
        $e06TraceText = $e06TraceText.Replace($entryNeedle, $entryTrace).Replace($gateNeedle, $gateTrace)
        $nativeE06TraceShim = Join-Path $taskRoot 'E06AveragedConverterElm.java'
        [IO.File]::WriteAllText($nativeE06TraceShim, $e06TraceText, (New-Object Text.UTF8Encoding($false)))
    }
    $nativeE02TraceShim = ''
    if ($Rb100ConvergenceTrace) {
        $e02TraceText = [IO.File]::ReadAllText((Join-Path $clientSource 'AbstractRailRegulatorElm.java'))
        $e02GateNeedle = 'boolean outputChanged = changed(lastOutputDrop, evaluationDrop);'
        if ($e02TraceText.Split(@($e02GateNeedle), [StringSplitOptions]::None).Count -ne 2) {
            throw 'Expected one exact E02 convergence gate for diagnostic observation.'
        }
        $e02GateTrace = @'
boolean outputChanged = changed(lastOutputDrop, evaluationDrop);
        if (sim.subIterations >= 4990 || sim.subIterations >= 1000 && sim.subIterations % 1000 < 10) {
            double tsjPredictedOutput = priorNewtonOutputCurrent +
                priorNewtonOutputConductance * (priorNewtonEvaluationOutput - outputVoltage) -
                priorNewtonOutputInputGain * (inputVoltage - priorNewtonInputVoltage) -
                priorNewtonOutputEnableGain * (enableVoltage - priorNewtonEnableVoltage);
            double tsjActualOutput = outputCurrentForDrop(target - outputVoltage, outputActive);
            double tsjPredictedInput = priorNewtonInputCurrent +
                priorNewtonInputGain * (inputVoltage - priorNewtonInputVoltage) +
                priorNewtonInputOutputGain * (outputVoltage - priorNewtonEvaluationOutput) +
                priorNewtonInputEnableGain * (enableVoltage - priorNewtonEnableVoltage);
            double tsjActualInput = getInputCurrent() - getInputLeakCurrent();
            System.err.println("RB100_E02_TRIAL_GUARD state=UNACCEPTED_NEWTON variant=" +
                contract.getVariantId() + " origin=" + x + "," + y +
                " t=" + sim.t + " dt=" + sim.timeStep + " subiter=" + sim.subIterations +
                " targetChanged=" + targetChanged + " inputChanged=" + inputChanged +
                " enableChanged=" + enableChanged + " outputChanged=" + outputChanged +
                " boundedTrial=" + boundedTrial + " physicalResidualBad=" + physicalCurrentResidual +
                " targetDelta=" + (target - lastTarget) +
                " inputDelta=" + (input.current - lastInputCurrent) +
                " enableDelta=" + (enableFraction - lastEnableFraction) +
                " outputDropDelta=" + (evaluationDrop - lastOutputDrop) +
                " vin=" + inputVoltage + " output=" + outputVoltage + " enable=" + enableVoltage +
                " target=" + target + " requestedDrop=" + requestedDrop +
                " evaluationDrop=" + evaluationDrop + " evaluationOutput=" + evaluationOutput +
                " outputCurrent=" + outputCurrent + " inputCurrent=" + input.current +
                " priorStampValid=" + priorNewtonStampValid +
                " priorSubiter=" + priorNewtonSubIteration + " adjacent=" + adjacentSolvedPoint +
                " predictedOutput=" + tsjPredictedOutput + " actualOutput=" + tsjActualOutput +
                " outputResidual=" + Math.abs(tsjPredictedOutput - tsjActualOutput) +
                " predictedInput=" + tsjPredictedInput + " actualInput=" + tsjActualInput +
                " inputResidual=" + Math.abs(tsjPredictedInput - tsjActualInput));
        }
'@
        $e02TraceText = $e02TraceText.Replace($e02GateNeedle, $e02GateTrace)
        $nativeE02TraceShim = Join-Path $taskRoot 'AbstractRailRegulatorElm.java'
        [IO.File]::WriteAllText($nativeE02TraceShim, $e02TraceText, (New-Object Text.UTF8Encoding($false)))
    }
    $sourcePaths = @(Get-ChildItem -LiteralPath $clientSource -Filter '*.java' |
        Where-Object { $_.Name -ne 'PhysicalSpecificationDeveloperVerifier.java' -and
            (-not $needsQ30NativeLoggerBridge -or $_.Name -ne 'CirSim.java') -and
            (-not $needsE06NativeBridge -or $_.Name -ne 'ChipElm.java') -and
            (-not $Rb100ConvergenceTrace -or $_.Name -ne 'E06AveragedConverterElm.java') -and
            (-not $Rb100ConvergenceTrace -or $_.Name -ne 'AbstractRailRegulatorElm.java') } |
        Sort-Object Name | ForEach-Object { $_.FullName })
    $sourcePaths += $stub
    if ($needsQ30NativeLoggerBridge) { $sourcePaths += $nativeLoggerShim }
    if ($needsE06NativeBridge) { $sourcePaths += $nativeChipShim }
    if ($Rb100ConvergenceTrace) { $sourcePaths += $nativeE06TraceShim }
    if ($Rb100ConvergenceTrace) { $sourcePaths += $nativeE02TraceShim }
    $testDefinitions = @(
        @{ Name = 'StagedFamilyRegistrationContractTest'; Marker = 'staged family registration contracts ' },
        @{ Name = 'SharedLayoutContractTest'; Marker = 'shared layout contracts ' },
        @{ Name = 'GeneratedExternalPowerBindingsControlObservationContractTest'; Marker = 'generated power control observation contracts assertions=' },
        @{ Name = 'ProceduralFamilyContractTest'; Marker = 'procedural family contracts ' },
        @{ Name = 'QuickPlayPhysicalMatrixContractTest'; Marker = 'Quick Play physical matrix contracts ' },
        # Schedule the largest short-budget construction cohort first; cases and budgets are unchanged.
        @{ Name = 'QuickPlayContractTest'; Marker = 'Quick Play current seed envelopes and construction' },
        @{ Name = 'PcbCompactionContractTest'; Marker = 'PCB compaction contracts ' },
        @{ Name = 'PcbCompactnessContractTest'; Marker = 'actual RB56 geometry report ' },
        @{ Name = 'PcbFunctionalGroupingContractTest'; Marker = 'PCB functional grouping contracts ' },
        @{ Name = 'PcbOccupancyDiagnosticContractTest'; Marker = 'PCB occupancy diagnostic contracts ' },
        @{ Name = 'PcbCanvasBoundaryContractTest'; Marker = 'PCB canvas boundary contracts ' },
        @{ Name = 'PcbPostSelectionEdgeTrimTargetContractTest'; Marker = 'PCB post-selection edge trim target ' },
        @{ Name = 'PcbPostSelectionEdgeTrimCopyContractTest'; Marker = 'PCB post-selection edge trim copy ' },
        @{ Name = 'PcbPostSelectionEdgeTrimGraphContractTest'; Marker = 'PCB post-selection edge trim graph ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTest'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup2'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup3'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup4'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup5'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup6'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbPostSelectionEdgeTrimContractTestGroup7'; Marker = 'PCB post-selection edge trim ' },
        @{ Name = 'PcbCanvasOwnerBoundsContractTest'; Marker = 'PCB canvas owner bounds contracts ' },
        @{ Name = 'PcbCanvasOwnerFitContractTest'; Marker = 'PCB canvas owner fit contracts ' },
        @{ Name = 'PcbCanvasOwnerRegressionContractTest'; Marker = 'PCB canvas owner regression contracts ' },
        @{ Name = 'PcbCanvasOwnerFreshContractTest'; Marker = 'PCB canvas owner fresh contracts ' },
        @{ Name = 'PcbCanvasOwnerRecoveryContractTest'; Marker = 'PCB canvas owner recovery contracts ' },
        @{ Name = 'PcbNearestVacancyPreferenceContractTest'; Marker = 'PCB nearest vacancy preference contracts ' },
        @{ Name = 'PcbNearestVacancyContractTest'; Marker = 'PCB nearest vacancy contracts ' },
        @{ Name = 'PcbNearestVacancyHoldoutContractTest'; Marker = 'PCB nearest vacancy holdouts ' },
        @{ Name = 'PcbNearestVacancyIdentityContractTest'; Marker = 'nearest vacancy identity contracts ' },
        @{ Name = 'PcbSavedRoleWidthGeometryContractTest'; Marker = 'saved role-width geometry contracts ' },
        @{ Name = 'PcbSavedRoleWidthHoldoutContractTest'; Marker = 'saved role-width holdout contracts ' },
        @{ Name = 'PcbGuardedRouteSelectionContractTest'; Marker = 'guarded PCB route selection contracts ' },
        @{ Name = 'PcbSavedSingleGroupGeometryContractTest'; Marker = 'saved placement6 geometry contracts ' },
        @{ Name = 'PcbSavedGuardedGeometryContractTest'; Marker = 'saved placement7 geometry contracts ' },
        @{ Name = 'PcbSavedNarrowGeometryContractTest'; Marker = 'saved placement8 geometry contracts ' },
        @{ Name = 'PcbSavedConnectedGeometryContractTest'; Marker = 'saved placement9 geometry contracts ' },
        @{ Name = 'PcbConnectedPackingHoldoutContractTest'; Marker = 'connected packing holdouts ' },
        @{ Name = 'PcbSupportPairPlacementContractTest'; Marker = 'PCB support pair contracts ' },
        @{ Name = 'PcbPinLocalPackingContractTest'; Marker = 'pin-local packing contracts ' },
        @{ Name = 'PcbTraceWidthGeometryContractTest'; Marker = 'PCB trace width geometry contracts ' },
        @{ Name = 'PcbRoutingCourtyardIndexContractTest'; Marker = 'PCB routing courtyard index contracts ' },
        @{ Name = 'PcbTraceWidthProfileContractTest'; Marker = 'PCB trace width profile contracts ' },
        @{ Name = 'PcbRoleWidthRoutingContractTest'; Marker = 'PCB role width routing contracts ' },
        @{ Name = 'PcbRoleWidthReplayDiagnosticTest'; Marker = 'PCB role width replay diagnostic complete' },
        @{ Name = 'PcbRoleWidthTurnBoundContractTest'; Marker = 'PCB role width turn bound contracts ' },
        @{ Name = 'PcbRoleWidthHoldoutContractTest'; Marker = 'PCB role width holdout contracts ' },
        @{ Name = 'PcbPocketPackingContractTest'; Marker = 'pocket packing contracts ' },
        @{ Name = 'PcbPocketHoldoutContractTest'; Marker = 'pocket packing holdout contracts ' },
        @{ Name = 'PcbVacancyDomainContractTest'; Marker = 'PCB vacancy domain contracts ' },
        @{ Name = 'PcbVacancyTargetsContractTest'; Marker = 'PCB vacancy targets contracts ' },
        @{ Name = 'PcbSavedRealismGeometryContractTest'; Marker = 'saved placement3 geometry contracts ' },
        @{ Name = 'PcbSavedDensityGeometryContractTest'; Marker = 'saved placement4 geometry contracts ' },
        @{ Name = 'PcbSavedLargeGeometryContractTest'; Marker = 'saved placement5 geometry contracts ' },
        @{ Name = 'PcbSingleGroupDensityContractTest'; Marker = 'focused single-group density contracts ' },
        @{ Name = 'PcbSilkscreenScaleContractTest'; Marker = 'PCB silkscreen scale contracts: ' },
        @{ Name = 'PcbBoardFinishContractTest'; Marker = 'PCB board finish contracts: ' },
        @{ Name = 'PcbScreenLabelLayoutContractTest'; Marker = 'PcbScreenLabelLayoutContractTest: ' },
        # The former single 60s child could not finish eleven real constructions. Split 6+5,
        # retaining 60s per JVM and a maximum 120s total verifier budget; app limits stay 90s/640/5s.
        @{ Name = 'DensePcbPackingContractTest'; Marker = 'dense PCB packing cohort=cohort-1 seeds=' },
        @{ Name = 'DensePcbPackingContractTestGroup2'; Marker = 'dense PCB packing cohort=cohort-2 seeds=' },
        @{ Name = 'PcbConnectedPocketPackingContractTest'; Marker = 'PCB connected pocket packing contracts ' },
        @{ Name = 'PcbNormalPackingIdentityContractTest'; Marker = 'PCB normal packing identity contracts ' },
        @{ Name = 'PcbPackingMetricsContractTest'; Marker = 'PCB packing metrics contracts ' },
        @{ Name = 'PcbPackingProbeReceiptContractTest'; Marker = 'PCB packing probe receipt contracts ' },
        @{ Name = 'PcbNormalPackingCensusContractTest'; Marker = 'PCB normal packing census base-families-0-2 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup2'; Marker = 'PCB normal packing census base-families-3-6 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup3'; Marker = 'PCB normal packing census base-families-7-10 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup4'; Marker = 'PCB normal packing census trace-repair-and-controlled-indicator-all-roots ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup5'; Marker = 'PCB normal packing census rb30-root-0 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup6'; Marker = 'PCB normal packing census rb30-root-17 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup7'; Marker = 'PCB normal packing census rb30-root-13 ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup8'; Marker = 'PCB normal packing census rb30-root-Long.MIN_VALUE ' },
        @{ Name = 'PcbNormalPackingCensusContractTestGroup9'; Marker = 'PCB normal packing census e12-interface-families ' },
        @{ Name = 'Rb56NormalPackingCensusContractTest'; Marker = 'PCB normal packing census rb56-all-roots ' },
        @{ Name = 'PcbBoardDensityContractTest'; Marker = 'PCB board density contracts ' },
        @{ Name = 'Rb56ManifestContractTest'; Marker = 'RB56 manifest identities rows=30 ' },
        @{ Name = 'VisualWorkbenchContractTest'; Marker = 'visual workbench contracts ' },
        @{ Name = 'Task43PhysicalEndpointContractTest'; Marker = 'Task43 current physical endpoint contracts ' },
        @{ Name = 'PhysicalCopperObservationContractTest'; Marker = 'physical copper observation contracts assertions=' },
        @{ Name = 'ArchitectureFootprintContractTest'; Marker = 'architecture footprint contracts ' },
        @{ Name = 'PhysicalServiceabilityContractTest'; Marker = 'physical serviceability contracts ' },
        @{ Name = 'PcbRoleWidthOwnerIdentityContractTest'; Marker = 'PCB role width owner identity contracts assertions=' },
        @{ Name = 'FaultObservationInspectionContractTest'; Marker = 'fault observation inspection contracts ' },
        @{ Name = 'U04SessionContractTest'; Marker = 'U04 session contracts ' },
        @{ Name = 'U06SessionSaveContractTest'; Marker = 'U06 session save contracts ' },
        @{ Name = 'RelBSessionIdentityContractTest'; Marker = 'REL-B session identity contracts ' },
        @{ Name = 'PlayerSessionFingerprintContractTest'; Marker = 'PlayerSessionFingerprintContractTest assertions=' },
        @{ Name = 'U05DifficultyContractTest'; Marker = 'U05 difficulty contracts ' },
        @{ Name = 'E03RelayContractTest'; Marker = 'E03 relay contracts ' },
        @{ Name = 'E02RegulatorContractTest'; Marker = 'E02 regulator contracts ' },
        @{ Name = 'E02RegulatorKneeContractTest'; Marker = 'E02 regulator knee contracts ' },
        @{ Name = 'E02BoundedTangentContractTest'; Marker = 'E02 bounded tangent contracts ' },
        @{ Name = 'E04SensorControlContractTest'; Marker = 'E04 sensor-control contracts ' },
        @{ Name = 'E04DecisionMemoryContractTest'; Marker = 'E04 accepted decision memory contracts ' },
        @{ Name = 'InductorAcceptedStateContractTest'; Marker = 'native inductor accepted-state contracts ' },
        @{ Name = 'ControlledSourceDerivativeContractTest'; Marker = 'controlled source derivative contracts ' },
        @{ Name = 'E06ConverterPilotContractTest'; Marker = 'E06 nominal pilot mechanics ' },
        @{ Name = 'E06AcceptedStateContractTest'; Marker = 'E06 accepted-state contracts ' },
        @{ Name = 'E07TimerContractTest'; Marker = 'E07 timer contracts ' },
        @{ Name = 'E09PoweredChipContractTest'; Marker = 'E09 powered chip contracts ' },
        @{ Name = 'E09LevelMonitorContractTest'; Marker = 'E09 level monitor contracts ' },
        @{ Name = 'E09InterlockContractTest'; Marker = 'E09 guard interlock contracts ' },
        @{ Name = 'E10ToggleLightContractTest'; Marker = 'E10 toggle light contracts ' },
        @{ Name = 'E10ButtonCounterContractTest'; Marker = 'E10 button counter contracts ' },
        @{ Name = 'E11SegmentDisplayContractTest'; Marker = 'E11 segment display contracts ' },
        @{ Name = 'E12LampDriverContractTest'; Marker = 'E12 lamp driver contracts ' },
        @{ Name = 'E12InterfaceBoardsContractTest'; Marker = 'E12 interface board contracts ' },
        @{ Name = 'E14MotorDriveContractTest'; Marker = 'E14 motor drive contracts ' },
        @{ Name = 'McuFanControllerContractTest'; Marker = 'MCU fan controller contracts ' },
        @{ Name = 'IntermittentRelayContractTest'; Marker = 'intermittent relay contracts ' },
        @{ Name = 'PartStressContractTest'; Marker = 'part stress contracts ' },
        @{ Name = 'ThermalContractTest'; Marker = 'thermal contracts ' },
        @{ Name = 'ServiceReturnContractTest'; Marker = 'service return contracts ' },
        @{ Name = 'JobReviewContractTest'; Marker = 'job review contracts ' },
        @{ Name = 'CapacitanceContractTest'; Marker = 'capacitance contracts ' },
        @{ Name = 'TimedLampContractTest'; Marker = 'timed lamp contracts ' },
        @{ Name = 'ImportedCircuitContractTest'; Marker = 'imported circuit contracts ' },
        @{ Name = 'ImportedChipContractTest'; Marker = 'imported chip contracts ' },
        @{ Name = 'ImportedRelayContractTest'; Marker = 'imported relay contracts ' },
        @{ Name = 'ImportedSupportContractTest'; Marker = 'imported support contracts ' },
        @{ Name = 'ImportedCorpusContractTest'; Marker = 'imported corpus contracts ' },
        @{ Name = 'ImportedScaleContractTest'; Marker = 'imported scale contracts ' },
        @{ Name = 'E13AcLampContractTest'; Marker = 'E13 AC lamp contracts ' },
        @{ Name = 'U11SignalGeneratorContractTest'; Marker = 'U11 signal generator contracts ' },
        @{ Name = 'U11PreampContractTest'; Marker = 'U11 preamp board contracts ' },
        @{ Name = 'U12CurrentMeterContractTest'; Marker = 'U12 current meter contracts ' },
        @{ Name = 'U10LogicProbeContractTest'; Marker = 'U10 logic probe contracts ' },
        @{ Name = 'E10SequentialBoardsContractTest'; Marker = 'E10 sequential board contracts ' },
        @{ Name = 'E10JkControlContractTest'; Marker = 'E10 JK control contracts ' },
        @{ Name = 'Rb56PowerStageContractTest'; Marker = 'RB56 power-stage contracts ' },
        @{ Name = 'Rb100PlanContractTest'; Marker = 'RB100 plan contracts ' },
        @{ Name = 'Rb100ElectricalPilotContractTest'; Marker = 'RB100 electrical pilot contracts ' },
        @{ Name = 'PcbPlacementDiagnosticsContractTest'; Marker = 'PCB placement diagnostics contracts ' },
        @{ Name = 'Rb100P07PolicyDiagnosticContractTest'; Marker = 'RB100 P07 policy diagnostic contracts ' },
        @{ Name = 'Rb100QualityZeroViaGraphContractTest'; Marker = 'RB100 LOAD12 branch contracts ' },
        @{ Name = 'Rb100Load12ZeroViaGraphContractTest'; Marker = 'RB100 LOAD12 branch contracts ' },
        @{ Name = 'Rb100Load12DetachedBaselineContractTest'; Marker = 'RB100 LOAD12 detached baseline contracts ' },
        @{ Name = 'Rb100P07BranchDiagnosticContractTest'; Marker = 'RB100 P07 branch diagnostic contracts ' },
        @{ Name = 'PcbCorridorOrientationContractTest'; Marker = 'PCB corridor orientation contracts ' },
        @{ Name = 'Rb56ModelIdentityContractTest'; Marker = 'RB56 model-identity contracts ' },
        @{ Name = 'PowerResistorCatalogContractTest'; Marker = 'power resistor catalog contracts ' },
        @{ Name = 'ConverterPhysicalPartContractTest'; Marker = 'converter physical-part contracts ' },
        @{ Name = 'CapacitorStoragePartContractTest'; Marker = 'capacitor storage-part contracts ' },
        @{ Name = 'PowerServicePartContractTest'; Marker = 'power service-part contracts ' },
        @{ Name = 'Rb56ControlTailContractTest'; Marker = 'RB56 control-tail contracts ' },
        @{ Name = 'Rb56AssemblyContractTest'; Marker = 'RB56 assembly contracts ' },
        @{ Name = 'Rb56PhysicalOwnerContractTest'; Marker = 'RB56 physical-owner contracts ' },
        @{ Name = 'Rb56SessionBackingContractTest'; Marker = 'RB56 session backing contracts ' },
        @{ Name = 'Rb56FaultPopulationContractTest'; Marker = 'RB56 fault-population contracts ' },
        @{ Name = 'Rb56TemporalWorkContractTest'; Marker = 'RB56 temporal work contracts ' },
        @{ Name = 'Rb56DependencyCaptureContractTest'; Marker = 'RB56 dependency capture contracts ' },
        @{ Name = 'Rb56InstrumentAdmissionContractTest'; Marker = 'RB56 instrument admission contracts ' },
        @{ Name = 'InCircuitResistanceContractTest'; Marker = 'in-circuit resistance contracts ' },
        @{ Name = 'E08JumperContractTest'; Marker = 'E08 jumper contracts ' },
        @{ Name = 'E08TraceRepairContractTest'; Marker = 'E08 trace repair contracts ' },
        @{ Name = 'E08EveryBoardCopperContractTest'; Marker = 'E08 every-board copper contracts ' },
        @{ Name = 'Rb56InCircuitReverseContractTest'; Marker = 'RB56 in-circuit reverse resistance assertions=' },
        @{ Name = 'Rb56GeometryContractTest'; Marker = 'RB56 geometry contracts ' },
        @{ Name = 'E05PowerContractTest'; Marker = 'E05 power contracts ' },
        @{ Name = 'E05IsolationGeometryContractTest'; Marker = 'E05 isolation geometry contracts ' },
        @{ Name = 'E05NameplateContractTest'; Marker = 'E05 nameplate contracts ' },
        @{ Name = 'E05InstalledFixtureContractTest'; Marker = 'E05 installed fixture contracts ' },
        @{ Name = 'SensorControlFamilyContractTest'; Marker = 'SensorControl family contracts ' },
        @{ Name = 'Q15ControlBoardContractTest'; Marker = 'Q15 control board contracts ' },
        @{ Name = 'Q30PlanContractTest'; Marker = 'Q30 plan contracts ' },
        @{ Name = 'Q30RelayServiceContractTest'; Marker = 'Q30 relay service contracts ' },
        @{ Name = 'Q30ServiceFlowContractTest'; Marker = 'Q30 service flow contracts ' },
        @{ Name = 'Q30PowerReadinessContractTest'; Marker = 'Q30 power readiness contracts ' },
        @{ Name = 'Q30TemporalWorkContractTest'; Marker = 'Q30 temporal work contracts ' },
        @{ Name = 'DiagnosticServicePreparationContractTest'; Marker = 'diagnostic service preparation contracts ' },
        @{ Name = 'Q30SolverStepSensitivityContractTest'; Marker = 'Q30 production solver step sensitivity ' },
        @{ Name = 'Q30NormalCorpusContractTest'; Marker = 'Q30 normal corpus contracts ' },
        @{ Name = 'Q30GenerationRequestContractTest'; Marker = 'q30 generation request contracts ' },
        @{ Name = 'Q30GenerationMeasurementBudgetContractTest'; Marker = 'Q30 generation measurement budget contracts ' },
        @{ Name = 'Q30NormalExecutionPolicyContractTest'; Marker = 'Q30 normal execution policy contracts ' },
        @{ Name = 'Q30CatalogIdentityContractTest'; Marker = 'Q30 catalog identity contracts ' },
        @{ Name = 'Q30CatalogTransferContractTest'; Marker = 'Q30 catalog transfer contracts ' },
        @{ Name = 'Rb30PhysicalMetadataContractTest'; Marker = 'Q30 physical metadata contracts ' },
        @{ Name = 'MediumBoardPhysicalPolicyContractTest'; Marker = 'medium physical policy contracts ' },
        @{ Name = 'MediumBoardNormalAdmissionContractTest'; Marker = 'medium normal admission contracts ' },
        @{ Name = 'MediumBoardFloorplanningContractTest'; Marker = 'medium board floorplanning contracts ' },
        @{ Name = 'ChallengeDescriptorContractTest'; Marker = 'Task46 ' },
        @{ Name = 'FunctionalBlockContractTest'; Marker = 'Task44 ' },
        @{ Name = 'ElectricalPortContractTest'; Marker = 'Task45 ' },
        @{ Name = 'BoundedAssemblyContractTest'; Marker = 'current resistive assembly contracts ' },
        @{ Name = 'ControlledIndicatorAssemblyContractTest'; Marker = 'current controlled-indicator contracts ' },
        @{ Name = 'SwitchedLowSideCompatibilityContractTest'; Marker = 'current switched-low-side compatibility ' },
        @{ Name = 'Task49ValueSynthesisContractTest'; Marker = 'current value synthesis ' },
        @{ Name = 'A05RoleContractTest'; Marker = 'A05 role providers ' },
        @{ Name = 'E01SourceContractTest'; Marker = 'E01 source contracts ' },
        @{ Name = 'A06PowerContractTest'; Marker = 'A06 power contracts ' },
        @{ Name = 'A07ExecutionContractTest'; Marker = 'A07 execution contracts ' },
        @{ Name = 'DiagnosticReadinessWaitContractTest'; Marker = 'diagnostic readiness wait contracts ' },
        @{ Name = 'Q30OwnedLuZeroRowContractTest'; Marker = 'Q30 owned LU zero-row contracts ' },
        @{ Name = 'Q30LuPivotCollectionContractTest'; Marker = 'Q30 LU pivot collection contracts ' },
        @{ Name = 'A09DiagnosticContractTest'; Marker = 'A09 diagnostic contracts ' },
        @{ Name = 'D01DiagnosticContractTest'; Marker = 'D01 diagnostic contracts ' },
        @{ Name = 'A10GenerationContractTest'; Marker = 'A10 generation contracts ' },
        @{ Name = 'GenerationPublicationPreparationContractTest'; Marker = 'Generation publication preparation contracts assertions=' },
        @{ Name = 'A10RoutingContractTest'; Marker = 'A10 routing rejection contracts ' },
        @{ Name = 'A10DependencyContractTest'; Marker = 'A10 dependency contracts ' },
        @{ Name = 'A11ProviderConformanceTest'; Marker = 'A11 provider conformance' },
        @{ Name = 'A03IdentityContractTest'; Marker = 'A03IdentityContractTest ' },
        @{ Name = 'A03OperationalStateRuntimeContractTest'; Marker = 'A03 operational-state runtime contracts assertions=' },
        @{ Name = 'A02CandidateContractTest'; Marker = 'A02CandidateContractTest' },
        @{ Name = 'A02CandidateCorpusContractTest'; Marker = 'A02CandidateCorpusContractTest' },
        @{ Name = 'A02CandidateCorpusContractTestPart2'; Marker = 'A02CandidateCorpusContractTestPart2' },
        @{ Name = 'A02GeometryContractTest'; Marker = 'A02GeometryContractTest ' },
        @{ Name = 'P01PhysicalPoseContractTest'; Marker = 'P01 physical pose contracts ' },
        @{ Name = 'P02ConductorContractTest'; Marker = 'P02 conductor contracts ' },
        @{ Name = 'U01ViewportContractTest'; Marker = 'U01 viewport contracts ' },
        @{ Name = 'BenchInstrumentPresentationContractTest'; Marker = 'bench instrument presentation contracts ' },
        @{ Name = 'U02MeasurementContractTest'; Marker = 'U02 measurement contracts ' },
        @{ Name = 'U03ObservationContractTest'; Marker = 'U03 observation contracts ' },
        @{ Name = 'U09TwoChannelScopeContractTest'; Marker = 'U09 two-channel scope contracts ' },
        @{ Name = 'WorkbenchLiftedLeadAppearanceContractTest'; Marker = 'lifted lead appearance contracts ' },
        @{ Name = 'P03PlacementContractTest'; Marker = 'P03 placement contracts ' },
        @{ Name = 'RouterQueueContractTest'; Marker = 'router queue parity ' },
        @{ Name = 'P04RoutingContractTest'; Marker = 'P04 routing contracts ' },
        @{ Name = 'P05RoutingContractTest'; Marker = 'P05 routing contracts ' },
        @{ Name = 'P06FactoryLinkContractTest'; Marker = 'P06 factory-link contracts ' },
        @{ Name = 'P07ShortcutQueryContractTest'; Marker = 'P07 shortcut query contracts ' },
        @{ Name = 'P07ZeroViaGraphContractTest'; Marker = 'P07 zero-via graph contracts ' },
        @{ Name = 'P07PrefixAllocationContractTest'; Marker = 'P07 prefix-allocation contracts ' },
        @{ Name = 'P07AcceptedBranchCaptureContractTest'; Marker = 'P07 accepted branch capture contracts ' },
        @{ Name = 'P07DetachedBranchReplayContractTest'; Marker = 'P07 detached branch replay contracts ' },
        @{ Name = 'P07TwoLayerContractTest'; Marker = 'P07 two-layer contracts ' },
        @{ Name = 'P07GridEligibilityContractTest'; Marker = 'P07 grid eligibility contracts ' },
        @{ Name = 'P07BranchDiagnosticsContractTest'; Marker = 'P07 branch diagnostics contracts ' },
        @{ Name = 'P07TerminalOnlyDiagnosticsContractTest'; Marker = 'P07 terminal-only diagnostics contracts ' },
        @{ Name = 'P07OrderingCandidatesContractTest'; Marker = 'P07 ordering candidates contracts ' },
        @{ Name = 'P07NetOrderContractTest'; Marker = 'P07 net-order contracts assertions=' },
        @{ Name = 'P07RelaxedDistanceBoundContractTest'; Marker = 'P07 relaxed bound contracts ' },
        @{ Name = 'P07GeometryEpochDiagnosticContractTest'; Marker = 'P07 geometry epoch diagnostic contracts ' },
        @{ Name = 'P07ReachedPthContractTest'; Marker = 'P07 reached PTH contracts ' },
        @{ Name = 'P07LayeredRasterOracleContractTest'; Marker = 'P07 layered raster oracle contracts ' },
        @{ Name = 'P07FixedPrefixObservationContractTest'; Marker = 'P07 fixed-prefix observation contracts ' },
        @{ Name = 'Rb100FixedPrefixCaptureContractTest'; Marker = 'RB100 fixed-prefix capture contracts ' },
        @{ Name = 'PcbLayerRoutingResumptionContractTest'; Marker = 'Pcb layer routing resumption contracts ' },
        @{ Name = 'P08ScalabilityContractTest'; Marker = 'P08 scalable physical contracts ' },
        @{ Name = 'P08ReferenceWidthContractTest'; Marker = 'P08 reference width contracts ' },
        @{ Name = 'P09EnvelopeCorpus'; Marker = 'P09 physical envelope corpus ' },
        @{ Name = 'QuickPlayGateCorpus'; Marker = 'Quick Play gate corpus ' },
        @{ Name = 'QuickPlayGateHoldoutCorpus'; Marker = 'Quick Play gate corpus ' },
        @{ Name = 'QuickPlayGateContractTest'; Marker = 'Quick Play gate contracts ' },
        @{ Name = 'P09EnvelopeContractTest'; Marker = 'P09 physical envelope contracts ' },
        @{ Name = 'P07LayerCorpus'; Marker = 'P07 frozen layer corpus ' },
        @{ Name = 'P05RoutingCorpus'; Marker = 'P05 frozen corpus ' },
        @{ Name = 'P05GenerationCorpus'; Marker = 'P05 generation comparison ' },
        @{ Name = 'A02ReplayContractTest'; Marker = 'A02ReplayContractTest ' },
        @{ Name = 'ElectricalUnitPackageMapContractTest'; Marker = 'ElectricalUnitPackageMapContractTest ' },
        @{ Name = 'A04ConstructionContractTest'; Marker = 'A04ConstructionContractTest ' },
        @{ Name = 'A04ElementInventoryRuntimeContractTest'; Marker = 'A04 element inventory runtime contracts assertions=' },
        @{ Name = 'A04PhysicalDeclarationContractTest'; Marker = 'A04PhysicalDeclarationContractTest ' })
    $testClasses = @($testDefinitions | ForEach-Object { $_.Name })
    foreach ($selectedSuite in $Suite) {
        if ($testClasses -notcontains $selectedSuite) { throw ('Unknown current suite: ' + $selectedSuite) }
    }
    foreach ($testClass in $testClasses) {
        $testSource = Join-Path $repositoryRoot ('tests/contracts/' + $testClass + '.java')
        if (-not (Test-Path -LiteralPath $testSource -PathType Leaf)) {
            throw ('Missing current contract: ' + $testClass)
        }
        $sourcePaths += $testSource
    }
    $argumentsFile = Join-Path $taskRoot 'sources.txt'
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P03StructuralFixtures.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P08ReferenceConductorBuilder.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P07LayeredRasterOracle.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/Rb100PhysicalDiagnostics.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P07ShortcutQueryDiagnostics.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P07ZeroViaGraphDiagnostics.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P07PrefixAllocationDiagnostics.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P07AcceptedBranchCaptureDiagnostics.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/Rb100PhysicalReference.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/P08StructuralFixtures.java')
    $sourcePaths += (Join-Path $repositoryRoot 'tests/contracts/HeldFamilyCatalogFixture.java')
    [IO.File]::WriteAllLines($argumentsFile, @($sourcePaths | ForEach-Object {
        '"' + $_.Replace('\', '/') + '"'
    }), (New-Object Text.UTF8Encoding($false)))
    $compiled = Invoke-VerifierBoundedProcess $javac @('-source', '7', '-target', '7',
        '-encoding', 'UTF-8', '-classpath', $classPath, '-sourcepath', $emptySourcePath,
        '-d', $classes, ('@' + $argumentsFile)) 60000
    Write-Host $compiled.Stdout
    if ($compiled.Stderr) { Write-Host $compiled.Stderr }
    if (-not $compiled.TerminationProven -or $compiled.ExitCode -ne 0) {
        throw ('Current production-class compilation failed, exit ' + $compiled.ExitCode)
    }
    $receipts = New-Object Collections.Generic.List[string]
    $outputs = @{}
    $q30PlanBySeed = @{}
    $q30SensitivityFaultsBySeed = @{}
    $needsQ30CorpusPlans = $Suite.Count -eq 0 -or
        $Suite -contains 'Q30NormalCorpusContractTest'
    $needsQ30ServicePlans = $Suite.Count -eq 0 -or
        $Suite -contains 'Q30ServiceFlowContractTest'
    $needsQ30SensitivityPlans = $Suite.Count -eq 0 -or
        $Suite -contains 'Q30SolverStepSensitivityContractTest'
    $q30RequestedSeedValues = New-Object Collections.Generic.List[long]
    if ($needsQ30CorpusPlans) {
        if ($Q30CorpusSeeds.Count -lt 1 -or $Q30CorpusSeeds.Count -gt 64 -or
                @($Q30CorpusSeeds | Select-Object -Unique).Count -ne $Q30CorpusSeeds.Count) {
            throw 'Q30 corpus requires 1-64 distinct exact signed-long seeds.'
        }
        foreach ($seedValue in $Q30CorpusSeeds) { $q30RequestedSeedValues.Add($seedValue) }
    }
    if ($needsQ30ServicePlans) {
        if ($Q30ServiceSeeds.Count -lt 1 -or $Q30ServiceSeeds.Count -gt 32 -or
                @($Q30ServiceSeeds | Select-Object -Unique).Count -ne $Q30ServiceSeeds.Count) {
            throw 'Q30 service seeds require 1-32 distinct exact signed-long values.'
        }
        foreach ($seedValue in $Q30ServiceSeeds) { $q30RequestedSeedValues.Add($seedValue) }
    }
    if ($needsQ30SensitivityPlans) {
        if ($Q30SensitivitySeeds.Count -lt 1 -or $Q30SensitivitySeeds.Count -gt 32 -or
                @($Q30SensitivitySeeds | Select-Object -Unique).Count -ne $Q30SensitivitySeeds.Count) {
            throw 'Q30 sensitivity seeds require 1-32 distinct exact signed-long values.'
        }
        if ($PSBoundParameters.ContainsKey('Q30SensitivityFaults') -and
                ($Q30SensitivityFaults.Count -lt 1 -or
                    @($Q30SensitivityFaults | Select-Object -Unique).Count -ne $Q30SensitivityFaults.Count)) {
            throw 'Explicit Q30 sensitivity faults must be nonempty and distinct.'
        }
        foreach ($seedValue in $Q30SensitivitySeeds) { $q30RequestedSeedValues.Add($seedValue) }
    }
    $q30RequestedSeedTexts = New-Object Collections.Generic.List[string]
    $q30RequestedSeedSeen = @{}
    foreach ($seedValue in $q30RequestedSeedValues) {
        $seedText = $seedValue.ToString([Globalization.CultureInfo]::InvariantCulture)
        if (-not $q30RequestedSeedSeen.ContainsKey($seedText)) {
            $q30RequestedSeedSeen[$seedText] = $true
            $q30RequestedSeedTexts.Add($seedText)
        }
    }
    foreach ($seedText in $q30RequestedSeedTexts) {
        $planMetadata = Get-Q30CasePlanMetadata $java $classPath $seedText
        $q30PlanBySeed[$seedText] = $planMetadata
        Write-Host $planMetadata.RawLine
        $receipts.Add($planMetadata.RawLine)
    }
    if ($needsQ30SensitivityPlans) {
        foreach ($seedValue in $Q30SensitivitySeeds) {
            $seedText = $seedValue.ToString([Globalization.CultureInfo]::InvariantCulture)
            $planMetadata = $q30PlanBySeed[$seedText]
            $selectedFaults = if ($PSBoundParameters.ContainsKey('Q30SensitivityFaults')) {
                @($Q30SensitivityFaults)
            } else {
                @($planMetadata.FaultIds)
            }
            foreach ($faultId in $selectedFaults) {
                if ($planMetadata.FaultIds -cnotcontains $faultId) {
                    throw ('Explicit Q30 sensitivity fault ' + $faultId +
                        ' is not declared by seed ' + $seedText + '; no cases were started.')
                }
            }
            $q30SensitivityFaultsBySeed[$seedText] = @($selectedFaults)
        }
    }
    $densePcbPackingReceipts = @{}
    $denseFirstName = 'DensePcbPackingContractTest'
    $denseSecondName = 'DensePcbPackingContractTestGroup2'
    foreach ($definition in $testDefinitions) {
        $testClass = $definition.Name
        if ($Suite.Count -gt 0 -and $Suite -notcontains $testClass) { continue }
        if ($testClass -eq 'QuickPlayPhysicalMatrixContractTest') {
            # Preserve the original ten-family aggregate allowance. The added
            # medium census has 48 roots maximum plus 20 exact replays; its
            # separately reviewed 600s test cap does not change player budgets.
            $smallFamilies = @('LED_INDICATOR', 'DIODE_PROTECTED_INDICATOR',
                'PARALLEL_DUAL_INDICATOR', 'RC_DELAY', 'TIMER_555', 'NPN_LOW_SIDE_SWITCH',
                'NMOS_LOW_SIDE_SWITCH', 'RELAY_OUTPUT', 'INTERMITTENT_RELAY', 'WARM_RAIL', 'TWIN_LAMP', 'SENSOR_CONTROL',
                'RB15_CONTROL', 'LED_INDICATOR_B', 'COMPOSED_CONTROLLED_INDICATOR')
            $physicalGroups = @(
                @{ Args = @('--small-catalog'); Families = $smallFamilies; Budget = 180000 },
                @{ Args = @('--family', 'LEVEL_MONITOR'); Families = @('LEVEL_MONITOR'); Budget = 180000 },
                @{ Args = @('--family', 'DOOR_INTERLOCK'); Families = @('DOOR_INTERLOCK'); Budget = 180000 },
                @{ Args = @('--family', 'PUSH_TOGGLE'); Families = @('PUSH_TOGGLE'); Budget = 180000 },
                @{ Args = @('--family', 'PUSH_COUNTER'); Families = @('PUSH_COUNTER'); Budget = 180000 },
                @{ Args = @('--family', 'SEGMENT_DISPLAY'); Families = @('SEGMENT_DISPLAY'); Budget = 180000 },
                @{ Args = @('--family', 'LAMP_DRIVER'); Families = @('LAMP_DRIVER'); Budget = 180000 },
                @{ Args = @('--family', 'SUPPLY_WARNING'); Families = @('SUPPLY_WARNING'); Budget = 180000 },
                @{ Args = @('--family', 'WARM_RAIL'); Families = @('WARM_RAIL'); Budget = 180000 },
                @{ Args = @('--family', 'TWIN_LAMP'); Families = @('TWIN_LAMP'); Budget = 180000 },
                @{ Args = @('--family', 'TIMED_LAMP'); Families = @('TIMED_LAMP'); Budget = 180000 },
                @{ Args = @('--family', 'BATTERY_CHECK'); Families = @('BATTERY_CHECK'); Budget = 180000 },
                @{ Args = @('--family', 'SIGNAL_SELECTOR'); Families = @('SIGNAL_SELECTOR'); Budget = 180000 },
                @{ Args = @('--family', 'FAN_CONTROLLER'); Families = @('FAN_CONTROLLER'); Budget = 180000 },
                @{ Args = @('--family', 'SIGNAL_AMP'); Families = @('SIGNAL_AMP'); Budget = 180000 },
                @{ Args = @('--family', 'AC_LAMP'); Families = @('AC_LAMP'); Budget = 180000 },
                @{ Args = @('--family', 'JK_CONTROL'); Families = @('JK_CONTROL'); Budget = 180000 },
                @{ Args = @('--family', 'SHIFT_LIGHT'); Families = @('SHIFT_LIGHT'); Budget = 180000 },
                @{ Args = @('--family', 'ALARM_LATCH'); Families = @('ALARM_LATCH'); Budget = 180000 },
                @{ Args = @('--family', 'MOTOR_REVERSING'); Families = @('MOTOR_REVERSING'); Budget = 180000 },
                @{ Args = @('--family', 'MOTOR_DRIVER'); Families = @('MOTOR_DRIVER'); Budget = 180000 },
                @{ Args = @('--family', 'RB30_CONTROL'); Families = @('RB30_CONTROL'); Budget = 600000 },
                @{ Args = @('--family', 'RB56_CONTROL'); Families = @('RB56_CONTROL'); Budget = 600000 }
            )
            $physicalOutputs = New-Object Collections.Generic.List[string]
            foreach ($group in $physicalGroups) {
                $arguments = @('-ea', '-cp', $classPath,
                    'com.lushprojects.circuitjs1.client.QuickPlayPhysicalMatrixContractTest') + $group.Args
                $tested = Invoke-VerifierBoundedProcess $java $arguments $group.Budget
                Write-Host $tested.Stdout
                if ($tested.Stderr) { Write-Host $tested.Stderr }
                $receipts.Add($tested.Stdout)
                $physicalOutputs.Add($tested.Stdout)
                $matrixRows = @($tested.Stdout -split '\r?\n' | Where-Object { $_.StartsWith('PHYSICAL_MATRIX|') })
                $completion = '^PASS: Quick Play physical matrix contracts pairs=' +
                    $group.Families.Count + ' assertions=\d+$'
                $completionRows = @($tested.Stdout -split '\r?\n' | Where-Object {
                    [regex]::IsMatch($_, $completion)
                })
                if (-not $tested.TerminationProven -or $tested.ExitCode -ne 0 -or
                        $completionRows.Count -ne 1 -or
                        $matrixRows.Count -ne $group.Families.Count) {
                    throw ('Physical matrix group failed or incomplete: ' + [String]::Join(',', $group.Families) +
                        ', exit ' + $tested.ExitCode)
                }
                for ($rowIndex = 0; $rowIndex -lt $matrixRows.Count; $rowIndex++) {
                    $fields = $matrixRows[$rowIndex] -split '\|'
                    $family = $group.Families[$rowIndex]
                    $profile = if ($family -in @('RB30_CONTROL','RB56_CONTROL')) { 'HARD' }
                    elseif ($family -in @('LED_INDICATOR','LED_INDICATOR_B','DIODE_PROTECTED_INDICATOR','PARALLEL_DUAL_INDICATOR','RC_DELAY','SUPPLY_WARNING','BATTERY_CHECK','SEGMENT_DISPLAY','MOTOR_DRIVER','NPN_LOW_SIDE_SWITCH','NMOS_LOW_SIDE_SWITCH')) { 'EASY' }
                    else { 'MEDIUM' }
                    if ($fields.Count -ne 13 -or $fields[1] -ne $family -or $fields[2] -ne $profile -or
                            $fields[3] -ne '20' -or $fields[4] -ne '20' -or
                            [int]$fields[11] -gt 48 -or [int]$fields[11] -lt 20) {
                        throw ('Physical matrix family/count identity changed: ' + $family)
                    }
                }
            }
            $outputs[$testClass] = [String]::Join([Environment]::NewLine, $physicalOutputs)
            $coverage = 'PASS: physical matrix partition coverage families=35 accepted=700 exactReplays=700 smallChildBudgetMs=180000 levelMonitorChildBudgetMs=180000 doorInterlockChildBudgetMs=180000 pushToggleChildBudgetMs=180000 pushCounterChildBudgetMs=180000 segmentDisplayChildBudgetMs=180000 lampDriverChildBudgetMs=180000 e12BoardChildBudgetMs=180000 mediumChildBudgetMs=600000'
            Write-Host $coverage
            $receipts.Add($coverage)
            continue
        }
        if ($testClass -eq 'ProceduralFamilyContractTest') {
            # The prior ten families retain their exact-seed oracle and 60s
            # cohort cap. Q30 separately checks the same 16 values as public
            # roots: at most four candidates plus one exact accepted replay.
            # Its reviewed 300s cohort cap covers at most 40 constructions;
            # production budgets and the independent raw Q30 corpus are unchanged.
            $proceduralClass = 'com.lushprojects.circuitjs1.client.ProceduralFamilyContractTest'
            $listed = Invoke-VerifierBoundedProcess $java @('-ea', '-cp', $classPath,
                $proceduralClass, '--list-families') 60000
            if (-not $listed.TerminationProven -or $listed.ExitCode -ne 0) {
                throw ('Procedural family catalog enumeration failed, exit ' + $listed.ExitCode)
            }
            $familyFrames = @([regex]::Matches($listed.Stdout,
                '(?m)^PROCEDURAL_FAMILIES\|([A-Z0-9_,]+)\r?$'))
            if ($familyFrames.Count -ne 1) { throw 'Missing unique procedural family catalog frame' }
            $families = @($familyFrames[0].Groups[1].Value -split ',')
            $expectedFamilies = @('LED_INDICATOR', 'DIODE_PROTECTED_INDICATOR',
                'PARALLEL_DUAL_INDICATOR', 'RC_DELAY', 'TIMER_555', 'LEVEL_MONITOR', 'DOOR_INTERLOCK', 'PUSH_TOGGLE', 'PUSH_COUNTER', 'SEGMENT_DISPLAY', 'LAMP_DRIVER', 'SUPPLY_WARNING', 'BATTERY_CHECK', 'SIGNAL_SELECTOR', 'MOTOR_DRIVER', 'MOTOR_REVERSING', 'ALARM_LATCH', 'SHIFT_LIGHT', 'JK_CONTROL', 'AC_LAMP', 'SIGNAL_AMP', 'FAN_CONTROLLER', 'NPN_LOW_SIDE_SWITCH',
                'NMOS_LOW_SIDE_SWITCH', 'RELAY_OUTPUT', 'INTERMITTENT_RELAY', 'WARM_RAIL', 'TWIN_LAMP', 'TIMED_LAMP', 'SENSOR_CONTROL',
                'RB15_CONTROL', 'LED_INDICATOR_B', 'COMPOSED_CONTROLLED_INDICATOR',
                'RB30_CONTROL', 'RB56_CONTROL')
            if ($families.Count -ne $expectedFamilies.Count -or
                    [String]::Join(',', $families) -ne
                    [String]::Join(',', $expectedFamilies)) {
                throw 'Invalid procedural family catalog enumeration'
            }
            $cohortSeeds = @{
                '0' = @('0', '1', '4', '17', '42', '-1',
                    '-9223372036854775808', '9223372036854775807')
                '1' = @('936927718510540323', '-6751984890832468710',
                    '4374486180868546127', '-1470617604193128648',
                    '9007199254740993', '-9007199254740993',
                    '281474976710656', '-4194978729361594021')
            }
            $proceduralReceipts = New-Object Collections.Generic.List[string]
            foreach ($family in $families) {
                $rootMode = $family -ceq 'RB30_CONTROL'
                $cohortBudget = if ($rootMode) { 300000 } else { 60000 }
                $rowPrefix = if ($rootMode) { 'PROCEDURAL_ROOT_ROW|' } else { 'PROCEDURAL_ROW|' }
                $summaryPrefix = if ($rootMode) { 'PROCEDURAL_ROOT_SUMMARY|' } else { 'PROCEDURAL_SUMMARY|' }
                foreach ($cohort in @(0, 1)) {
                    $tested = Invoke-VerifierBoundedProcess $java @('-ea', '-cp', $classPath,
                        $proceduralClass, '--family', $family, '--cohort',
                        [string]$cohort) $cohortBudget
                    Write-Host $tested.Stdout
                    if ($tested.Stderr) { Write-Host $tested.Stderr }
                    $rows = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_.StartsWith($rowPrefix)
                    })
                    $summaries = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_.StartsWith($summaryPrefix)
                    })
                    $summary = $summaryPrefix + $family + '|' + $cohort + '|'
                    if (-not (Test-CurrentContractPassMarker -Stdout $tested.Stdout `
                                -Marker $definition.Marker `
                                -TerminationProven $tested.TerminationProven `
                                -ExitCode $tested.ExitCode) -or
                            $rows.Count -ne 8 -or $summaries.Count -ne 1 -or
                            -not $summaries[0].StartsWith($summary)) {
                        throw ('Procedural family cohort did not provide a qualified result: ' +
                            $family + '/' + $cohort + ', exit ' + $tested.ExitCode)
                    }
                    $attempts = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_.StartsWith('PROCEDURAL_ROOT_ATTEMPT|')
                    })
                    $replays = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_.StartsWith('PROCEDURAL_ROOT_REPLAY|')
                    })
                    $checkedAttempts = 0
                    $acceptedRoots = 0
                    for ($rowIndex = 0; $rowIndex -lt 8; $rowIndex++) {
                        $fields = $rows[$rowIndex] -split '\|'
                        if ($fields.Count -lt 5 -or $fields[1] -ne [string]$cohort -or
                                $fields[2] -ne $family -or
                                $fields[3] -ne $cohortSeeds[[string]$cohort][$rowIndex]) {
                            throw ('Procedural family seed/order mismatch: ' +
                                $family + '/' + $cohort + '/' + $rowIndex)
                        }
                        if ($rootMode) {
                            $rootSeed = $cohortSeeds[[string]$cohort][$rowIndex]
                            $attemptPrefix = 'PROCEDURAL_ROOT_ATTEMPT|' + $cohort + '|' + $family + '|' + $rootSeed + '|'
                            $rootAttempts = @($attempts | Where-Object { $_.StartsWith($attemptPrefix) })
                            if ($fields.Count -ne 12 -or $fields[4] -cnotin @('ACCEPT', 'REJECTED') -or
                                    $rootAttempts.Count -lt 1 -or $rootAttempts.Count -gt 4) {
                                throw ('Invalid Q30 root census row: ' + $rows[$rowIndex])
                            }
                            for ($ordinal = 0; $ordinal -lt $rootAttempts.Count; $ordinal++) {
                                $attempt = $rootAttempts[$ordinal] -split '\|', 8
                                $expectedSeed = [bigint]::Parse($rootSeed) +
                                    [bigint]::Parse('-7046029254386353131') * $ordinal
                                while ($expectedSeed -lt [long]::MinValue) {
                                    $expectedSeed += [bigint]::Parse('18446744073709551616')
                                }
                                while ($expectedSeed -gt [long]::MaxValue) {
                                    $expectedSeed -= [bigint]::Parse('18446744073709551616')
                                }
                                $expectedOutcome = if ($fields[4] -ceq 'ACCEPT' -and
                                    $ordinal -eq $rootAttempts.Count - 1) { 'ACCEPT' } else { 'REJECT' }
                                if ($attempt.Count -ne 8 -or $attempt[4] -cne [string]$ordinal -or
                                        $attempt[5] -cne $expectedSeed.ToString([Globalization.CultureInfo]::InvariantCulture) -or
                                        ($expectedOutcome -ceq 'ACCEPT' -and $attempt[6] -cne 'ACCEPT') -or
                                        ($expectedOutcome -ceq 'REJECT' -and $attempt[6] -cnotin @('ROUTE_REJECT', 'ENVELOPE_REJECT', 'NORMAL_ADMISSION_REJECT'))) {
                                    throw ('Q30 candidate identity/order/outcome mismatch: ' + $rootAttempts[$ordinal])
                                }
                            }
                            $checkedAttempts += $rootAttempts.Count
                            if ($fields[4] -ceq 'ACCEPT') {
                                $acceptedRoots++
                                $lastAttempt = $rootAttempts[-1] -split '\|', 8
                                $replay = 'PROCEDURAL_ROOT_REPLAY|' + $cohort + '|' + $family + '|' + $rootSeed + '|' + $fields[5] + '|PASS'
                                if ($fields[5] -cne $lastAttempt[5] -or $fields[6] -cne $lastAttempt[4] -or
                                        @($replays | Where-Object { $_ -ceq $replay }).Count -ne 1) {
                                    throw ('Q30 accepted root lacks its exact candidate replay: ' + $rootSeed)
                                }
                            } elseif ($rootAttempts.Count -ne 4 -or $fields[5] -cne 'none' -or $fields[6] -cne '-1') {
                                throw ('Q30 rejected root did not exhaust exactly four candidates: ' + $rootSeed)
                            }
                        }
                    }
                    if ($rootMode -and ($checkedAttempts -ne $attempts.Count -or
                            $replays.Count -ne $acceptedRoots -or $acceptedRoots -lt 6)) {
                        throw 'Q30 root attempt/replay population is incomplete or contains foreign rows'
                    }
                    $proceduralReceipts.Add($tested.Stdout)
                    $receipts.Add($tested.Stdout)
                }
            }
            $outputs[$testClass] = [String]::Join([Environment]::NewLine,
                $proceduralReceipts)
            $proceduralCoverage = 'PASS: procedural family partition coverage registeredFamilies=' +
                $families.Count + ' cohorts=' + $proceduralReceipts.Count +
                ' rows=' + ($proceduralReceipts.Count * 8) +
                ' exactSeedRows=176 rootRows=16 smallCohortBudgetMs=60000 q30RootCohortBudgetMs=300000'
            Write-Host $proceduralCoverage
            $receipts.Add($proceduralCoverage)
            continue
        }
        $testArguments = @('-ea', '-cp', $classPath,
            ('com.lushprojects.circuitjs1.client.' + $testClass))
        if ($testClass -eq 'Rb100FixedPrefixCaptureContractTest' -and
                $Rb100NoPathPrefixCapture) {
            $testArguments += '--completed-no-path'
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cap17Replay) {
            $testArguments += '--cap17'
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240Replay) {
            $testArguments += '--cost240'
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240RemainderReplay) {
            $testArguments += '--cost240-remainder'
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240GuardReplay) {
            $testArguments += '--cost240-guard'
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240GuardGraphReplay) {
            $testArguments += '--cost240-guard-graph'
        }
        if ($testClass -eq 'Q30PlanContractTest' -and
                $PSBoundParameters.ContainsKey('Q30PlanSeeds')) {
            $planSeedTexts = @($Q30PlanSeeds | ForEach-Object {
                $_.ToString([Globalization.CultureInfo]::InvariantCulture)
            })
            $planSeedCsv = [String]::Join(',', $planSeedTexts)
            $exportArguments = @($testArguments) + @('--describe-plans', $planSeedCsv)
            $exported = Invoke-VerifierBoundedProcess $java $exportArguments 60000
            Write-Host $exported.Stdout
            if ($exported.Stderr) { Write-Host $exported.Stderr }
            $exportLines = @($exported.Stdout -split '\r?\n' |
                Where-Object { $_.Length -gt 0 })
            $exportMarker = 'PASS: Q30 plan contracts exported=' + $planSeedTexts.Count
            if (-not $exported.TerminationProven -or $exported.ExitCode -ne 0 -or
                    $exportLines.Count -ne ($planSeedTexts.Count + 1) -or
                    $exportLines[-1] -cne $exportMarker) {
                throw ('Q30 pure-plan export did not return the exact requested census; exit=' +
                    $exported.ExitCode + ', termination=' + $exported.TerminationProven)
            }
            $planExportSeen = @{}
            for ($planIndex = 0; $planIndex -lt $planSeedTexts.Count; $planIndex++) {
                $rawPlanRow = $exportLines[$planIndex]
                $planRowFields = $rawPlanRow -split '\|', 3
                $expectedPlanSeed = $planSeedTexts[$planIndex]
                if ($planRowFields.Count -ne 3 -or
                        $planRowFields[0] -cne 'Q30_PLAN_CANONICAL' -or
                        $planRowFields[1] -cne ('seed=' + $expectedPlanSeed) -or
                        $planRowFields[2] -cnotmatch ('^plan=rb30-plan@4;seed=' +
                            [regex]::Escape($expectedPlanSeed) + ';topology=[A-Z0-9_]+;support=')) {
                    throw ('Q30 pure-plan export row/order/canonical mismatch at ordinal ' +
                        $planIndex + ' for seed ' + $expectedPlanSeed)
                }
                if ($planExportSeen.ContainsKey($expectedPlanSeed)) {
                    throw ('Duplicate Q30 pure-plan export seed: ' + $expectedPlanSeed)
                }
                $planExportSeen[$expectedPlanSeed] = $true
                $receipts.Add($rawPlanRow)
            }
            if ($planExportSeen.Count -ne $planSeedTexts.Count) {
                throw ('Q30 pure-plan export expected ' + $planSeedTexts.Count +
                    ' distinct seeds, found ' + $planExportSeen.Count)
            }
            $receipts.Add($exportMarker)
            $outputs[$testClass] = $exported.Stdout
            continue
        }
        if ($testClass -eq 'QuickPlayGateCorpus' -and
                $PSBoundParameters.ContainsKey('QuickPlayGateSeeds')) {
            $testArguments += '--fixture-census'
            foreach ($seedValue in $QuickPlayGateSeeds) {
                $testArguments += $seedValue.ToString([Globalization.CultureInfo]::InvariantCulture)
            }
        }
        if ($testClass -eq 'Q30NormalCorpusContractTest') {
            if ($Q30CorpusSeeds.Count -lt 1 -or $Q30CorpusSeeds.Count -gt 64 -or
                    @($Q30CorpusSeeds | Select-Object -Unique).Count -ne $Q30CorpusSeeds.Count) {
                throw 'Q30 corpus requires 1-64 distinct exact signed-long seeds.'
            }
            $corpusFailures = New-Object Collections.Generic.List[string]
            $corpusOutputs = New-Object Collections.Generic.List[string]
            $acceptedRows = 0
            $rejectedRows = 0
            foreach ($seedValue in $Q30CorpusSeeds) {
                $seedText = $seedValue.ToString([Globalization.CultureInfo]::InvariantCulture)
                $tested = Invoke-VerifierBoundedProcess $java (@($testArguments) +
                    @('--seed', $seedText)) 60000
                Write-Host $tested.Stdout
                if ($tested.Stderr) { Write-Host $tested.Stderr }
                $jsonLines = @($tested.Stdout -split '\r?\n' | Where-Object {
                    $_.StartsWith('Q30_CORPUS_JSON:')
                })
                $marker = '(?m)^PASS: Q30 normal corpus contracts .* seed=' +
                    [regex]::Escape($seedText) + '\r?$'
                $markerRows = @($tested.Stdout -split '\r?\n' | Where-Object {
                    [regex]::IsMatch($_, $marker)
                })
                $qualified = $tested.TerminationProven -and $tested.ExitCode -eq 0 -and
                    $jsonLines.Count -eq 1 -and $markerRows.Count -eq 1
                if ($qualified) {
                    try {
                        $row = $jsonLines[0].Substring('Q30_CORPUS_JSON:'.Length) | ConvertFrom-Json
                        $qualified = $row.seed -ceq $seedText -and $row.cleanup -eq $true -and
                            $row.outcome -cin @('ACCEPTED', 'REJECTED')
                        if ($qualified -and $row.outcome -ceq 'ACCEPTED') { $acceptedRows++ }
                        if ($qualified -and $row.outcome -ceq 'REJECTED') { $rejectedRows++ }
                    } catch { $qualified = $false }
                }
                if (-not $qualified) { $corpusFailures.Add($seedText) }
                $rowReceipt = 'Q30_CORPUS_CASE seed=' + $seedText + ' exit=' +
                    $tested.ExitCode + ' termination=' + $tested.TerminationProven +
                    ' rowContract=' + $qualified + [Environment]::NewLine +
                    $tested.Stdout + [Environment]::NewLine + $tested.Stderr
                $receipts.Add($rowReceipt)
                $corpusOutputs.Add($rowReceipt)
            }
            $corpusSummary = 'Q30_CORPUS_CENSUS attempted=' + $Q30CorpusSeeds.Count +
                ' accepted=' + $acceptedRows + ' rejected=' + $rejectedRows +
                ' failed=' + $corpusFailures.Count + ' childBudgetMs=60000'
            Write-Host $corpusSummary
            $receipts.Add($corpusSummary)
            $corpusOutputs.Add($corpusSummary)
            $outputs[$testClass] = [String]::Join([Environment]::NewLine, $corpusOutputs)
            if ($ReceiptOutputPath -and $corpusFailures.Count -gt 0) {
                [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                    [String]::Join([Environment]::NewLine, $receipts),
                    (New-Object Text.UTF8Encoding($false)))
            }
            if ($corpusFailures.Count -gt 0) {
                throw ('Q30 corpus failed row contracts: ' + [String]::Join(',', $corpusFailures))
            }
            continue
        }
        if ($testClass -eq 'Q30SolverStepSensitivityContractTest') {
            if ($Q30SensitivitySeeds.Count -lt 1 -or $Q30SensitivitySeeds.Count -gt 32 -or
                    @($Q30SensitivitySeeds | Select-Object -Unique).Count -ne $Q30SensitivitySeeds.Count) {
                throw 'Q30 sensitivity requires 1-32 distinct exact signed-long seeds.'
            }
            $sensitivityFailures = New-Object Collections.Generic.List[string]
            $sensitivityOutputs = New-Object Collections.Generic.List[string]
            $sensitivityPassed = 0
            $sensitivityAttempted = 0
            foreach ($exactSeed in $Q30SensitivitySeeds) {
                $seedText = $exactSeed.ToString([Globalization.CultureInfo]::InvariantCulture)
                foreach ($faultId in $q30SensitivityFaultsBySeed[$seedText]) {
                    $sensitivityAttempted++
                    $tested = Invoke-VerifierBoundedProcess $java (@($testArguments) +
                        @('--seed', $seedText, '--fault', $faultId)) 60000
                    Write-Host $tested.Stdout
                    if ($tested.Stderr) { Write-Host $tested.Stderr }
                    $planMetadata = $q30PlanBySeed[$seedText]
                    $qualified = Test-Q30SensitivityCaseOutput -Stdout $tested.Stdout `
                        -Seed $seedText -FaultId $faultId `
                        -SupportIdentity $planMetadata.SupportIdentity `
                        -Topology $planMetadata.Topology -Canonical $planMetadata.Canonical `
                        -TerminationProven $tested.TerminationProven -ExitCode $tested.ExitCode
                    if ($qualified) { $sensitivityPassed++ }
                    else { $sensitivityFailures.Add($seedText + '/' + $faultId) }
                    $caseReceipt = 'Q30_SENSITIVITY_CASE seed=' + $seedText + ' fault=' +
                        $faultId + ' exit=' + $tested.ExitCode + ' termination=' +
                        $tested.TerminationProven + ' qualified=' + $qualified +
                        [Environment]::NewLine + $tested.Stdout + [Environment]::NewLine + $tested.Stderr
                    $receipts.Add($caseReceipt)
                    $sensitivityOutputs.Add($caseReceipt)
                }
            }
            $sensitivitySummary = 'Q30_SENSITIVITY_CENSUS attempted=' +
                $sensitivityAttempted +
                ' passed=' + $sensitivityPassed + ' failed=' + $sensitivityFailures.Count +
                ' childBudgetMs=60000'
            Write-Host $sensitivitySummary
            $receipts.Add($sensitivitySummary)
            $sensitivityOutputs.Add($sensitivitySummary)
            $outputs[$testClass] = [String]::Join([Environment]::NewLine, $sensitivityOutputs)
            if ($ReceiptOutputPath -and $sensitivityFailures.Count -gt 0) {
                [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                    [String]::Join([Environment]::NewLine, $receipts),
                    (New-Object Text.UTF8Encoding($false)))
            }
            if ($sensitivityFailures.Count -gt 0) {
                throw ('Q30 solver sensitivity failed cases: ' + [String]::Join(',', $sensitivityFailures))
            }
            continue
        }
        if ($testClass -eq 'Q30ServiceFlowContractTest') {
            # Keep every seed/fault service path inside its own original child
            # budget. Start with the metadata-declared relay so its physical
            # energy guard precedes the four common hypotheses.
            if ($Q30ServiceSeeds.Count -lt 1 -or $Q30ServiceSeeds.Count -gt 32 -or
                    @($Q30ServiceSeeds | Select-Object -Unique).Count -ne $Q30ServiceSeeds.Count) {
                throw 'Q30 service seeds require 1-32 distinct exact signed-long values.'
            }
            $q30Seeds = @($Q30ServiceSeeds | ForEach-Object {
                $_.ToString([Globalization.CultureInfo]::InvariantCulture)
            })
            $q30CaseReceipts = New-Object Collections.Generic.List[string]
            $q30CaseFailures = New-Object Collections.Generic.List[string]
            $q30Seen = @{}
            $q30ExpectedCount = 0
            foreach ($q30Seed in $q30Seeds) {
                $q30Faults = @($q30PlanBySeed[$q30Seed].FaultIds)
                $q30ExpectedCount += $q30Faults.Count
                foreach ($q30Fault in $q30Faults) {
                    $caseArguments = @($testArguments) + @('--seed', $q30Seed,
                        '--fault', $q30Fault)
                    $tested = Invoke-VerifierBoundedProcess $java $caseArguments 60000
                    Write-Host $tested.Stdout
                    if ($tested.Stderr) { Write-Host $tested.Stderr }
                    $passRows = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_ -cmatch '^PASS: Q30 service flow seed='
                    })
                    $finalMarkers = @($tested.Stdout -split '\r?\n' | Where-Object {
                        $_ -cmatch '^PASS: Q30 service flow contracts '
                    })
                    $rowPattern = '(?m)^PASS: Q30 service flow seed=' +
                        [regex]::Escape($q30Seed) + ' fault=' +
                        [regex]::Escape($q30Fault) +
                        ' target=[A-Z0-9_]+ fingerprintHash=[0-9a-fA-F]{1,8}$'
                    $finalPattern = '(?m)^PASS: Q30 service flow contracts \d+ assertions seed=' +
                        [regex]::Escape($q30Seed) + ' fault=' +
                        [regex]::Escape($q30Fault) + '\r?$'
                    $caseKey = $q30Seed + '|' + $q30Fault
                    if ($q30Seen.ContainsKey($caseKey)) {
                        throw ('Duplicate Q30 service case receipt: ' + $caseKey)
                    }
                    $rowQualified = $passRows.Count -eq 1 -and
                        [regex]::IsMatch($passRows[0], $rowPattern)
                    $finalQualified = $finalMarkers.Count -eq 1 -and
                        [regex]::IsMatch($finalMarkers[0], $finalPattern)
                    $caseIssues = New-Object Collections.Generic.List[string]
                    if (-not $tested.TerminationProven) { $caseIssues.Add('termination unproven') }
                    if ($tested.ExitCode -ne 0) { $caseIssues.Add('exit=' + $tested.ExitCode) }
                    if (-not $rowQualified) { $caseIssues.Add('exact PASS row missing or ambiguous') }
                    if (-not $finalQualified) { $caseIssues.Add('exact final marker missing or ambiguous') }
                    $caseOutcome = if ($caseIssues.Count -eq 0) { 'PASS' } else { 'FAIL' }
                    $caseReason = if ($caseIssues.Count -eq 0) { 'qualified' } else {
                        [String]::Join(', ', $caseIssues)
                    }
                    $q30Seen[$caseKey] = $caseOutcome
                    if ($caseOutcome -eq 'FAIL') {
                        $q30CaseFailures.Add($caseKey)
                        Write-Host ('Q30_CASE_FAIL|' + $caseKey + '|' + $caseReason)
                    }
                    $caseReceipt = 'Q30_CASE|' + $caseKey + '|outcome=' +
                        $caseOutcome + '|reason=' + $caseReason + [Environment]::NewLine +
                        'STDOUT_BEGIN' + [Environment]::NewLine + $tested.Stdout +
                        [Environment]::NewLine + 'STDOUT_END' + [Environment]::NewLine +
                        'STDERR_BEGIN' + [Environment]::NewLine + $tested.Stderr +
                        [Environment]::NewLine + 'STDERR_END'
                    $q30CaseReceipts.Add($caseReceipt)
                    $receipts.Add($caseReceipt)
                }
            }
            foreach ($q30Seed in $q30Seeds) {
                foreach ($q30Fault in $q30PlanBySeed[$q30Seed].FaultIds) {
                    $caseKey = $q30Seed + '|' + $q30Fault
                    if (-not $q30Seen.ContainsKey($caseKey)) {
                        throw ('Missing Q30 service case from complete census: ' + $caseKey)
                    }
                }
            }
            if ($q30Seen.Count -ne $q30ExpectedCount) {
                throw ('Q30 service census expected ' + $q30ExpectedCount +
                    ' attempted cases, found ' + $q30Seen.Count)
            }
            $q30PassedCount = 0
            foreach ($outcome in $q30Seen.Values) {
                if ($outcome -eq 'PASS') { $q30PassedCount++ }
            }
            $q30CensusPrefix = if ($q30CaseFailures.Count -eq 0) { 'PASS:' } else { 'FAIL:' }
            $q30FailedText = if ($q30CaseFailures.Count -eq 0) { 'none' } else {
                [String]::Join(',', $q30CaseFailures)
            }
            $q30Census = $q30CensusPrefix + ' Q30 service flow census attempted=' +
                $q30ExpectedCount + ' passed=' +
                $q30PassedCount + ' failed=' + $q30CaseFailures.Count +
                ' failedCases=' + $q30FailedText + ' seeds=' +
                [String]::Join(',', $q30Seeds) + ' faults=5 ' +
                'order=RELAY_<channel>_COIL_OPEN,DREV_OPEN,REN_OPEN,SENSOR_A_OPEN,DRIVE_A_OPEN ' +
                'childBudgetMs=60000'
            Write-Host $q30Census
            $q30CaseReceipts.Add($q30Census)
            $receipts.Add($q30Census)
            $outputs[$testClass] = [String]::Join([Environment]::NewLine,
                $q30CaseReceipts)
            if ($ReceiptOutputPath -and $q30CaseFailures.Count -gt 0) {
                [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                    [String]::Join([Environment]::NewLine, $receipts),
                    (New-Object Text.UTF8Encoding($false)))
            }
            if ($q30CaseFailures.Count -gt 0) {
                throw ('Q30 service census failed cases: ' +
                    [String]::Join(',', $q30CaseFailures))
            }
            continue
        }
        if ($testClass -eq 'A03IdentityContractTest') {
            $testArguments += (Join-Path $taskRoot 'parity')
        }
        if ($testClass -eq 'Rb100ElectricalPilotContractTest' -and $Rb100FaultMatrix) {
            $testArguments += '--faults'
        }
        if ($testClass -eq 'Rb100ElectricalPilotContractTest' -and $Rb100DiagnosticFault) {
            $testArguments += @('--diagnostic-fault', $Rb100DiagnosticFault, $Rb100DiagnosticDt)
        }
        if ($testClass -eq 'Rb100ElectricalPilotContractTest' -and $Rb100ConvergenceTrace) {
            $testArguments = @('-Dtsj.q100.newtonTrace=true') + $testArguments
        }
        # The NEW P07 54-row structural comparison has its own explicit ten-minute budget.
        # Dense packing deliberately keeps two separate 60s children (maximum 120s logical census).
        # Existing suites retain their original one-minute bounds.
        # Existing private P07 observations have two independently bounded
        # 90s operations and 120s cleanups. The new fixed-prefix pair has four operations
        # and a 900s aggregate (4*(90+120)+60); no per-case or existing suite limit changes.
        $testBudget = if ($testClass -eq 'Rb100FixedPrefixCaptureContractTest') { 900000 } elseif ($testClass -eq 'P07GeometryEpochDiagnosticContractTest') { 180000 } elseif ($testClass -in @('Rb100P07PolicyDiagnosticContractTest','Rb100P07BranchDiagnosticContractTest','Rb100QualityZeroViaGraphContractTest','Rb100Load12ZeroViaGraphContractTest','Rb100Load12DetachedBaselineContractTest')) { 480000 } elseif ($testClass -eq 'Rb100ElectricalPilotContractTest' -and $Rb100FaultMatrix) { 1200000 } elseif ($testClass -eq 'Rb100ElectricalPilotContractTest' -and $Rb100DiagnosticFault) { 240000 } elseif ($testClass -eq 'P07LayerCorpus') { 600000 } elseif ($testClass -in @('P09EnvelopeCorpus','QuickPlayPhysicalMatrixContractTest')) { 180000 } elseif ($testClass -in @('QuickPlayGateCorpus','QuickPlayGateHoldoutCorpus')) { 600000 } else { 60000 }
        $tested = Invoke-VerifierBoundedProcess $java $testArguments $testBudget
        Write-Host $tested.Stdout
        if ($tested.Stderr) { Write-Host $tested.Stderr }
        $receipts.Add($tested.Stdout)
        $outputs[$testClass] = $tested.Stdout
        $expectedMarker = $definition.Marker
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cap17Replay) {
            $expectedMarker = 'RB100 LOAD12 detached cap17 contracts '
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240Replay) {
            $expectedMarker = 'RB100 LOAD12 detached cost240 contracts '
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240RemainderReplay) {
            $expectedMarker = 'RB100 LOAD12 detached cost240 remainder contracts '
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240GuardReplay) {
            $expectedMarker = 'RB100 LOAD12 detached cost240 guard contracts '
        }
        if ($testClass -eq 'Rb100Load12DetachedBaselineContractTest' -and
                $Rb100Load12Cost240GuardGraphReplay) {
            $expectedMarker = 'RB100 LOAD12 detached cost240 guard graph contracts '
        }
        if (-not (Test-CurrentContractPassMarker -Stdout $tested.Stdout `
                    -Marker $expectedMarker `
                    -TerminationProven $tested.TerminationProven `
                    -ExitCode $tested.ExitCode)) {
            throw ('Current contract did not provide a qualified result: ' + $testClass +
                ', exit ' + $tested.ExitCode)
        }
        if ($testClass -eq 'DensePcbPackingContractTest') {
            $densePcbPackingReceipts[$testClass] = Get-DensePcbPackingCohortReceipt `
                -Stdout $tested.Stdout -Cohort 'cohort-1' `
                -ExpectedSeeds @('0','1','2','3','17','42')
        } elseif ($testClass -eq 'DensePcbPackingContractTestGroup2') {
            $densePcbPackingReceipts[$testClass] = Get-DensePcbPackingCohortReceipt `
                -Stdout $tested.Stdout -Cohort 'cohort-2' `
                -ExpectedSeeds @('101','-1','9007199254740993',
                    '-9223372036854775808','9223372036854775807')
        }
    }
    [string[]]$expectedOutputNames = if ($Suite.Count -gt 0) {
        @($Suite | Select-Object -Unique)
    } else {
        @($testClasses)
    }
    foreach ($expectedOutputName in $expectedOutputNames) {
        if (-not $outputs.ContainsKey($expectedOutputName)) {
            throw ('Current contract suite was not executed: ' + $expectedOutputName)
        }
    }
    if ($outputs.Count -ne $expectedOutputNames.Count) {
        throw ('Current contract output census expected ' + $expectedOutputNames.Count +
            ' suites, found ' + $outputs.Count)
    }
    $denseFirstRequested = $Suite.Count -eq 0 -or $Suite -contains $denseFirstName
    $denseSecondRequested = $Suite.Count -eq 0 -or $Suite -contains $denseSecondName
    if ($denseFirstRequested -and $denseSecondRequested) {
        $expectedDenseSeeds = @('0','1','2','3','17','42','101','-1',
            '9007199254740993','-9223372036854775808','9223372036854775807')
        $actualDenseSeeds = @($densePcbPackingReceipts[$denseFirstName].SeedCsv.Split(',') +
            $densePcbPackingReceipts[$denseSecondName].SeedCsv.Split(','))
        if ($actualDenseSeeds.Count -ne 11 -or
                [String]::Join(',', $actualDenseSeeds) -cne [String]::Join(',', $expectedDenseSeeds) -or
                $densePcbPackingReceipts[$denseFirstName].SeedCount -ne 6 -or
                $densePcbPackingReceipts[$denseSecondName].SeedCount -ne 5) {
            throw 'Dense PCB packing combined census did not cover all 11 exact seeds in canonical order.'
        }
        $denseCensusSummary = 'PASS: dense PCB packing census seeds=11 cohorts=2 ' +
            'perCohortChildBudgetMs=60000 maxLogicalDenseCaseBudgetMs=120000 seedOrder=' +
            [String]::Join(',', $actualDenseSeeds)
        Write-Host $denseCensusSummary
        $receipts.Add($denseCensusSummary)
    } elseif ($denseFirstRequested -or $denseSecondRequested) {
        $partialReceipt = if ($denseFirstRequested) {
            $densePcbPackingReceipts[$denseFirstName]
        } else {
            $densePcbPackingReceipts[$denseSecondName]
        }
        $densePartialSummary = 'PARTIAL: dense PCB packing seeds=' + $partialReceipt.SeedCount +
            '/11 aggregate census NOT RUN; cohort=' + $partialReceipt.Cohort +
            ' perCohortChildBudgetMs=60000 maxLogicalDenseCaseBudgetMs=120000'
        Write-Host $densePartialSummary
        $receipts.Add($densePartialSummary)
    }
    if ($Suite.Count -gt 0) {
        if ($ReceiptOutputPath) {
            [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
                [String]::Join([Environment]::NewLine, $receipts),
                (New-Object Text.UTF8Encoding($false)))
        }
        Write-Host ('PASS: focused current contracts; ' + $Suite.Count + ' Java suites. Full matrix and independent oracles NOT RUN.')
    } else {
    $python = (Get-Command $PythonExe -ErrorAction Stop).Source
    if (-not $python -or -not (Test-Path -LiteralPath $python -PathType Leaf)) {
        throw 'Select an available Python executable with -PythonExe.'
    }
    $valueMatch = [regex]::Match($outputs['Task49ValueSynthesisContractTest'],
        '(?m)^CURRENT_VALUE_RECEIPT_BEGIN\r?\n([\s\S]*?)^CURRENT_VALUE_RECEIPT_END\r?$')
    $seedMatch = [regex]::Match($outputs['ChallengeDescriptorContractTest'],
        '(?m)^TASK46_PARITY_BEGIN\r?\n([\s\S]*?)^TASK46_PARITY_END\r?$')
    if (-not $valueMatch.Success -or -not $seedMatch.Success) {
        throw 'A current seed/value corpus is missing its complete frame.'
    }
    $valuePath = Join-Path $taskRoot 'current-values.txt'
    [IO.File]::WriteAllText($valuePath, $valueMatch.Groups[1].Value,
        (New-Object Text.UTF8Encoding($false)))
    $rolesPath = Join-Path $taskRoot 'a05-roles.txt'
    [IO.File]::WriteAllText($rolesPath, $outputs['A05RoleContractTest'],
        (New-Object Text.UTF8Encoding($false)))
    $providerMatch = [regex]::Match($outputs['A11ProviderConformanceTest'],
        '(?m)^A11_PROVIDER_REPORT (.+)\r?$')
    if (-not $providerMatch.Success) { throw 'Missing actual A11 declaration report.' }
    $providerPath = Join-Path $taskRoot 'a11-providers.json'
    [IO.File]::WriteAllText($providerPath, $providerMatch.Groups[1].Value.Trim(),
        (New-Object Text.UTF8Encoding($false)))
    $oracles = @(
        @{ File = 'task46_seed_reference.py'; Arguments = @(); Marker = 'Task46 independent seed oracle ' },
        @{ File = 'a11_provider_contract.py'; Arguments = @('--report', $providerPath); Marker = 'A11 provider boundaries/report ' },
        @{ File = 'a09_diagnostic_contract.py'; Arguments = @(); Marker = 'A09 independent diagnostic contracts ' },
        @{ File = 'task49_value_synthesis_reference.py'; Arguments = @($valuePath, $rolesPath); Marker = 'current value synthesis oracle ' })
    foreach ($oracle in $oracles) {
        $oracleArguments = @((Join-Path $repositoryRoot ('tests/contracts/' + $oracle.File))) + $oracle.Arguments
        $checked = Invoke-VerifierBoundedProcess $python $oracleArguments 60000
        Write-Host $checked.Stdout
        if ($checked.Stderr) { Write-Host $checked.Stderr }
        if (-not (Test-CurrentContractPassMarker -Stdout $checked.Stdout `
                    -Marker $oracle.Marker `
                    -TerminationProven $checked.TerminationProven `
                    -ExitCode $checked.ExitCode)) {
            throw ('Independent current oracle failed: ' + $oracle.File + ', exit ' + $checked.ExitCode)
        }
        $receipts.Add($checked.Stdout)
    }
    $protocol = Invoke-VerifierBoundedProcess $powershell @('-NoProfile', '-ExecutionPolicy',
        'Bypass', '-File', (Join-Path $repositoryRoot 'tests/contracts/a04-report-contract.ps1')) 60000
    Write-Host $protocol.Stdout
    if ($protocol.Stderr) { Write-Host $protocol.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $protocol.Stdout `
                -Marker 'A04 report contracts assertions=' `
                -TerminationProven $protocol.TerminationProven `
                -ExitCode $protocol.ExitCode)) {
        throw ('Current browser report protocol failed, exit ' + $protocol.ExitCode)
    }
    $receipts.Add($protocol.Stdout)
    $listenerContract = Invoke-VerifierBoundedProcess $powershell @('-NoProfile', '-ExecutionPolicy',
        'Bypass', '-File', (Join-Path $repositoryRoot 'tests/contracts/preview-listener-identity.ps1')) 60000
    Write-Host $listenerContract.Stdout
    if ($listenerContract.Stderr) { Write-Host $listenerContract.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $listenerContract.Stdout `
                -Marker 'preview listener identity contracts assertions=' `
                -TerminationProven $listenerContract.TerminationProven `
                -ExitCode $listenerContract.ExitCode)) {
        throw ('Preview listener identity contract failed, exit ' + $listenerContract.ExitCode)
    }
    $receipts.Add($listenerContract.Stdout)
    $receipts.Add((Invoke-CurrentNativeListenerContract $repositoryRoot $powershell))
    $promotionContract = Invoke-VerifierBoundedProcess $powershell @('-NoProfile', '-ExecutionPolicy',
        'Bypass', '-File', (Join-Path $repositoryRoot 'tests/contracts/build-module-promotion-contract.ps1')) 60000
    Write-Host $promotionContract.Stdout
    if ($promotionContract.Stderr) { Write-Host $promotionContract.Stderr }
    if (-not (Test-CurrentContractPassMarker -Stdout $promotionContract.Stdout `
                -Marker 'production build module promotion assertions=' `
                -TerminationProven $promotionContract.TerminationProven `
                -ExitCode $promotionContract.ExitCode)) {
        throw ('Production build promotion contract failed, exit ' + $promotionContract.ExitCode)
    }
    $receipts.Add($promotionContract.Stdout)
    $receipts.Add((Invoke-CurrentRetainedPreviewRecoveryContract $repositoryRoot $powershell))
    $receipts.Add((Invoke-CurrentActivePreviewRecoveryContract $repositoryRoot $powershell))
    if ($ReceiptOutputPath) {
        foreach ($parityName in @('vectors', 'manifest-resistive', 'manifest-controlled', 'manifest-controlled-alt')) {
            $paritySource = Join-Path $taskRoot ('parity.' + $parityName + '.txt')
            if (-not (Test-Path -LiteralPath $paritySource -PathType Leaf)) {
                throw ('Missing exact JVM parity artifact: ' + $parityName)
            }
            [IO.File]::WriteAllBytes([IO.Path]::GetFullPath(
                    $ReceiptOutputPath + '.' + $parityName + '.txt'),
                [IO.File]::ReadAllBytes($paritySource))
        }
        [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath + '.seeds.txt'),
            $seedMatch.Groups[1].Value, (New-Object Text.UTF8Encoding($false)))
        [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath + '.roles.txt'),
            $outputs['A05RoleContractTest'], (New-Object Text.UTF8Encoding($false)))
        [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath + '.values.txt'),
            $valueMatch.Groups[1].Value, (New-Object Text.UTF8Encoding($false)))
        [IO.File]::WriteAllText([IO.Path]::GetFullPath($ReceiptOutputPath),
            [String]::Join([Environment]::NewLine, $receipts),
            (New-Object Text.UTF8Encoding($false)))
    }
    Write-Host ('PASS: current contracts; ' + $testDefinitions.Count + ' Java suites, independent seed/value/role oracles and report protocol.')
    }
    $resultCode = 0
} catch {
    Write-Host ('CURRENT_CONTRACT_FAILURE: ' + $_.Exception.Message)
    $resultCode = 2
} finally {
    if ($taskRoot -and (Test-Path -LiteralPath $taskRoot)) {
        try {
            Remove-VerifierOwnedTree ([IO.Path]::GetFullPath([IO.Path]::GetTempPath())) $taskRoot
            Write-Host 'CLEANUP: current JVM contract classes and task-owned scratch removed.'
        } catch {
            Write-Host ('CURRENT_CONTRACT_CLEANUP: ' + $_.Exception.Message)
            $resultCode = 2
        }
    }
}
exit $resultCode
