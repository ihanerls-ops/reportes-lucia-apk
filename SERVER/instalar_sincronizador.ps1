#requires -version 5.1

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$TaskName = "EstacionesLucia-SincronizadorFirebase"
$ServerDirectory = "C:\Galonajes\SERVER"
$SynchronizerScript = Join-Path $ServerDirectory "sincronizador_turnos.py"
$TurnsFile = Join-Path $ServerDirectory "datos\turnos.txt"
$GallonsFile = Join-Path $ServerDirectory "datos\registros_galonajes.txt"
$LogFile = Join-Path $ServerDirectory "datos\sincronizador.log"

function Test-IsAdministrator {
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = New-Object Security.Principal.WindowsPrincipal($identity)
    return $principal.IsInRole(
        [Security.Principal.WindowsBuiltInRole]::Administrator
    )
}

function Find-PythonExecutable {
    $pyLauncher = Get-Command "py.exe" -ErrorAction SilentlyContinue
    if ($null -ne $pyLauncher) {
        $result = & $pyLauncher.Source -3 -c "import sys; print(sys.executable)" 2>$null
        if ($LASTEXITCODE -eq 0 -and $null -ne $result) {
            $candidate = ($result | Select-Object -First 1).Trim()
            if (Test-Path -LiteralPath $candidate -PathType Leaf) {
                return $candidate
            }
        }
    }

    $pythonCommand = Get-Command "python.exe" -ErrorAction SilentlyContinue
    if ($null -ne $pythonCommand) {
        $result = & $pythonCommand.Source -c "import sys; print(sys.executable)" 2>$null
        if ($LASTEXITCODE -eq 0 -and $null -ne $result) {
            $candidate = ($result | Select-Object -First 1).Trim()
            if (Test-Path -LiteralPath $candidate -PathType Leaf) {
                return $candidate
            }
        }
    }

    throw "No se encontro una instalacion valida de Python."
}

function Find-FirebaseCredential {
    $preferredCandidates = @(
        "C:\ProgramData\EstacionesLucia\firebase-service-account.json",
        (Join-Path $ServerDirectory "firebase-service-account.json"),
        (Join-Path $ServerDirectory "datos\firebase-service-account.json")
    )

    foreach ($candidate in $preferredCandidates) {
        if (Test-Path -LiteralPath $candidate -PathType Leaf) {
            return $candidate
        }
    }

    $found = @()
    foreach ($directory in @($ServerDirectory, (Join-Path $ServerDirectory "datos"))) {
        if (Test-Path -LiteralPath $directory -PathType Container) {
            $found += Get-ChildItem `
                -LiteralPath $directory `
                -Filter "*firebase-adminsdk*.json" `
                -File `
                -ErrorAction SilentlyContinue
        }
    }

    $unique = @($found | Sort-Object -Property FullName -Unique)
    if ($unique.Count -eq 1) {
        return $unique[0].FullName
    }
    if ($unique.Count -gt 1) {
        $paths = ($unique | ForEach-Object { " - " + $_.FullName }) -join "`n"
        throw "Se encontraron varias credenciales de Firebase:`n$paths"
    }

    throw (
        "No se encontro la clave de Firebase en C:\Galonajes\SERVER " +
        "ni en C:\ProgramData\EstacionesLucia."
    )
}

if (-not (Test-IsAdministrator)) {
    throw "Abra PowerShell como Administrador y ejecute nuevamente este instalador."
}

$CredentialFile = Find-FirebaseCredential

$requiredFiles = @(
    $SynchronizerScript,
    $TurnsFile,
    $GallonsFile,
    $CredentialFile
)

foreach ($requiredFile in $requiredFiles) {
    if (-not (Test-Path -LiteralPath $requiredFile -PathType Leaf)) {
        throw "No existe el archivo requerido: $requiredFile"
    }
}

$pythonExecutable = Find-PythonExecutable
$currentUser = [Security.Principal.WindowsIdentity]::GetCurrent().Name
$pythonTaskExecutable = Join-Path `
    (Split-Path -Parent $pythonExecutable) `
    "pythonw.exe"
if (-not (Test-Path -LiteralPath $pythonTaskExecutable -PathType Leaf)) {
    $pythonTaskExecutable = $pythonExecutable
}

& $pythonExecutable -c "import firebase_admin" 2>$null
if ($LASTEXITCODE -ne 0) {
    throw (
        "firebase-admin no esta instalado para: $pythonExecutable`n" +
        "Ejecute: py -m pip install firebase-admin"
    )
}

Write-Host "Python detectado: $pythonExecutable" -ForegroundColor Cyan
Write-Host "Usuario de la tarea: $currentUser" -ForegroundColor Cyan
Write-Host "Registrando tarea de inicio automatico..." -ForegroundColor Cyan

$existingTask = Get-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue
if ($null -ne $existingTask) {
    Stop-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue
    Unregister-ScheduledTask -TaskName $TaskName -Confirm:$false
}

$action = New-ScheduledTaskAction `
    -Execute $pythonTaskExecutable `
    -Argument ('"{0}" --credencial "{1}"' -f $SynchronizerScript, $CredentialFile) `
    -WorkingDirectory $ServerDirectory

$trigger = New-ScheduledTaskTrigger -AtLogOn -User $currentUser

$principal = New-ScheduledTaskPrincipal `
    -UserId $currentUser `
    -LogonType Interactive `
    -RunLevel Highest

$settings = New-ScheduledTaskSettingsSet `
    -AllowStartIfOnBatteries `
    -DontStopIfGoingOnBatteries `
    -StartWhenAvailable `
    -RestartCount 999 `
    -RestartInterval (New-TimeSpan -Minutes 1) `
    -ExecutionTimeLimit ([TimeSpan]::Zero) `
    -MultipleInstances IgnoreNew

Register-ScheduledTask `
    -TaskName $TaskName `
    -Action $action `
    -Trigger $trigger `
    -Principal $principal `
    -Settings $settings `
    -Description "Sincroniza turnos y galonajes de Estaciones Lucia con Cloud Firestore." `
    -Force | Out-Null

Start-ScheduledTask -TaskName $TaskName
Start-Sleep -Seconds 5

$task = Get-ScheduledTask -TaskName $TaskName
$taskInfo = Get-ScheduledTaskInfo -TaskName $TaskName

Write-Host ""
Write-Host "INSTALACION COMPLETADA" -ForegroundColor Green
Write-Host "Tarea:       $TaskName"
Write-Host "Estado:      $($task.State)"
Write-Host "Usuario:     $currentUser"
Write-Host "Python:      $pythonTaskExecutable"
Write-Host "Script:      $SynchronizerScript"
Write-Host "Credencial:  $CredentialFile"
Write-Host "Log:         $LogFile"
Write-Host "Ultimo resultado de Windows: $($taskInfo.LastTaskResult)"
Write-Host ""

if ($task.State -ne "Running") {
    Write-Warning (
        "La tarea se registro, pero no aparece ejecutandose. " +
        "Revise el archivo: $LogFile"
    )
} else {
    Write-Host "El sincronizador ya esta ejecutandose en segundo plano." -ForegroundColor Green
}
