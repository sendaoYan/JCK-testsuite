<#
.SYNOPSIS
  CPU governor: hard-cap Java CPU usage during Beijing daytime hours.

.DESCRIPTION
  run-windows-full.ps1 caps jtreg -conc to 20% of logical cores for configs
  STARTED during the day (10:00-21:00 Beijing). That is not enough: a config
  launched at 09:30 keeps its full concurrency and would run the whole day at
  full CPU. This governor closes that gap by setting the processor-affinity
  mask of every java.exe / javac.exe process dynamically:

      10:00-21:00 Beijing  ->  affinity = 20% of logical cores  (hard cap)
      otherwise            ->  affinity = all logical cores

  It re-applies every 60s so newly spawned test JVMs are capped too, and the
  switch happens at the exact 10:00 / 21:00 boundary regardless of when a
  config started. A named mutex makes it a singleton (safe to launch again).

  Launch detached (survives the reverse-shell session):
      powershell -NoProfile -File windows\cpu-governor.ps1
#>

$ErrorActionPreference = "Continue"

# singleton guard: exit if another instance is already governing
$mutex = New-Object System.Threading.Mutex($false, "Global\JCK-CPU-Governor")
try {
    if (-not $mutex.WaitOne(0)) { Write-Host "another cpu-governor is already running; exiting"; exit 0 }
} catch {
    # Global mutex may be unavailable in a restricted session; fall back to a
    # local name and just proceed (worst case: two governors set the same mask,
    # which is harmless).
}

$log = Join-Path $env:USERPROFILE "work\cpu-governor.log"

$cores = 0
try { $cores = [int](Get-CimInstance Win32_ComputerSystem -ErrorAction Stop).NumberOfLogicalProcessors } catch { }
if ($cores -le 0) { $cores = 32 }   # HEDR03: Xeon 8358P, 32 logical cores

$dayCores = [math]::Max(1, [int][math]::Floor($cores * 0.20))
$dayMask  = [IntPtr][int64]([math]::Pow(2, $dayCores) - 1)
$fullMask = [IntPtr][int64]([math]::Pow(2, $cores) - 1)

Add-Content -Path $log -Value ("$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') governor start: cores=$cores dayCores=$dayCores dayMask=$dayMask fullMask=$fullMask")

$prevMode = ""
while ($true) {
    $bjHour = [int]([DateTime]::UtcNow.AddHours(8).Hour)   # Beijing = UTC+8
    $day = ($bjHour -ge 10 -and $bjHour -lt 21)
    $mode = if ($day) { "day" } else { "night" }
    $mask = if ($day) { $dayMask } else { $fullMask }

    Get-Process java,javac -ErrorAction SilentlyContinue | ForEach-Object {
        try { $_.ProcessorAffinity = $mask } catch { }
    }

    if ($mode -ne $prevMode) {
        Add-Content -Path $log -Value ("$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') switch to $mode (mask=$mask)")
        $prevMode = $mode
    }

    Start-Sleep -Seconds 60
}
