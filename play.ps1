<#
.SYNOPSIS
    Chạy game cờ vua (Java 21).

.DESCRIPTION
    .\play.ps1          Chơi trên terminal (mặc định, không cần giao diện đồ họa)
    .\play.ps1 -Gui     Mở giao diện JavaFX
    .\play.ps1 -Test    Chạy toàn bộ unit test

    Chế độ terminal chỉ cần JDK 21 trở lên (biên dịch bằng javac, không cần Maven, không cần mạng).
    -Gui và -Test dùng Maven qua mvnw.cmd (lần đầu cần có mạng).
#>
param(
    [switch]$Gui,
    [switch]$Test
)

Set-Location -LiteralPath $PSScriptRoot

# Hiển thị đúng tiếng Việt và ký tự quân cờ trong terminal.
try {
    chcp 65001 | Out-Null
    [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
    [Console]::InputEncoding = [System.Text.Encoding]::UTF8
} catch {
    # Bỏ qua: terminal không hỗ trợ đổi bảng mã (game vẫn chạy, chỉ có thể lỗi dấu).
}

function Stop-WithError([string]$Message) {
    Write-Host $Message -ForegroundColor Red
    exit 1
}

# Kiểm tra Java (cần cả java và javac, tức là JDK chứ không phải JRE).
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Stop-WithError 'Không tìm thấy Java. Cài JDK 21: winget install EclipseAdoptium.Temurin.21.JDK rồi MỞ LẠI PowerShell.'
}
if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    Stop-WithError 'Máy chỉ có JRE, thiếu javac. Cài JDK 21: winget install EclipseAdoptium.Temurin.21.JDK rồi MỞ LẠI PowerShell.'
}
$versionText = (cmd /c 'java -version 2>&1') -join "`n"
if ($versionText -match 'version "(\d+)') {
    if ([int]$Matches[1] -lt 21) {
        Stop-WithError ("Cần Java 21 trở lên, máy đang dùng Java {0}. Cài JDK 21 rồi mở lại PowerShell." -f $Matches[1])
    }
}

function Invoke-Maven([string[]]$MavenArgs) {
    & .\mvnw.cmd @MavenArgs
    if ($LASTEXITCODE -ne 0) {
        Stop-WithError "Maven thất bại (mã lỗi $LASTEXITCODE)."
    }
}

if ($Test) {
    Invoke-Maven @('test')
    exit 0
}

if ($Gui) {
    Invoke-Maven @('-q', 'javafx:run')
    exit 0
}

# Chế độ terminal: biên dịch trực tiếp bằng javac (bỏ qua các lớp JavaFX), rồi chạy ConsoleMain.
$source = Join-Path $PSScriptRoot 'src\main\java'
$classes = Join-Path $PSScriptRoot 'target\console-classes'
$files = @()
foreach ($dir in 'model', 'logic', 'controller') {
    $files += Get-ChildItem -LiteralPath (Join-Path $source $dir) -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
}
$files += (Join-Path $source 'view\ConsoleView.java')
$files += (Join-Path $source 'ConsoleMain.java')

New-Item -ItemType Directory -Force -Path $classes | Out-Null
& javac -encoding UTF-8 -d $classes $files
if ($LASTEXITCODE -ne 0) {
    Stop-WithError "Biên dịch thất bại (mã lỗi $LASTEXITCODE)."
}

& java '-Dfile.encoding=UTF-8' -cp $classes ConsoleMain
exit $LASTEXITCODE
