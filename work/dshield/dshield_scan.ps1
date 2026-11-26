# D 盾 GUI 自动化驱动 v2：坐标切"查杀"页 → UIA 填路径 → 开始扫描 → 轮询完成 → 读结果
# 用法: powershell -NoProfile -ExecutionPolicy Bypass -File dshield_scan.ps1 -ScanPath "D:\dir" [-TimeoutSec 300]
param(
  [Parameter(Mandatory=$true)][string]$ScanPath,
  [int]$TimeoutSec = 300
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName UIAutomationClient
Add-Type @'
using System;
using System.Text;
using System.Runtime.InteropServices;
public class W4 {
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern IntPtr FindWindowEx(IntPtr p, IntPtr a, string c, string t);
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumWindowsProc cb, IntPtr lp);
  [DllImport("user32.dll")] public static extern int GetClassName(IntPtr h, StringBuilder sb, int n);
  public delegate bool EnumWindowsProc(IntPtr h, IntPtr lp);
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, IntPtr e);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  public static IntPtr FindMain(uint target) {
    IntPtr f = IntPtr.Zero;
    EnumWindows((h, lp) => { uint pid; GetWindowThreadProcessId(h, out pid);
      if (pid == target) { var c = new StringBuilder(256); GetClassName(h, c, 256);
        if (c.ToString() == "TMain_Form") { f = h; return false; } }
      return true; }, IntPtr.Zero);
    return f;
  }
  public static void Click(int x, int y) {
    SetCursorPos(x, y);
    mouse_event(0x02, 0, 0, 0, IntPtr.Zero);
    mouse_event(0x04, 0, 0, 0, IntPtr.Zero);
  }
}
'@
[W4]::SetProcessDPIAware() | Out-Null

# 1. 找/启动 D 盾
$p = Get-Process D_Safe_Manage -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $p) {
  $app = Join-Path $PSScriptRoot 'app\D_Safe_Manage.exe'
  if (-not (Test-Path $app)) { Write-Output 'ERR:D_Safe_Manage.exe 不存在'; exit 1 }
  Start-Process $app | Out-Null
  Start-Sleep 8
  $p = Get-Process D_Safe_Manage | Select-Object -First 1
}
$hwnd = [W4]::FindMain($p.Id)
if ($hwnd -eq [IntPtr]::Zero) { Write-Output 'ERR:未找到 D 盾主窗体'; exit 1 }
[W4]::SetForegroundWindow($hwnd) | Out-Null
Start-Sleep 1
$root = [System.Windows.Automation.AutomationElement]::FromHandle($hwnd)

# 2. 坐标点击"查杀"页签（PageControl 顶部条，第二个页签）
$pc = [IntPtr]::Zero; $walk = [IntPtr]::Zero
do { $walk = [W4]::FindWindowEx($hwnd, $walk, 'TPageControl', $null); if ($walk -ne [IntPtr]::Zero -and $pc -eq [IntPtr]::Zero) { $pc = $walk } } while ($walk -ne [IntPtr]::Zero)
if ($pc -eq [IntPtr]::Zero) { Write-Output 'ERR:未找到 PageControl'; exit 1 }
$r = New-Object W4+RECT; [W4]::GetWindowRect($pc, [ref]$r) | Out-Null
$clickX = $r.L + 92; $clickY = $r.T + 13
[W4]::Click($clickX, $clickY)
Start-Sleep 2
$paneCond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Pane)
function Test-KillTabVisible {
  $panes = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $paneCond)
  foreach ($pn in $panes) {
    if ($pn.Current.ClassName -eq 'TTabSheet' -and $pn.Current.Name -like '查杀*' -and $pn.Current.NativeWindowHandle -ne 0 -and $pn.Current.IsOffscreen -eq $false) { return $true }
  }
  return $false
}
if (-not (Test-KillTabVisible)) {
  [W4]::Click($clickX + 45, $clickY); Start-Sleep 2
  if (-not (Test-KillTabVisible)) { [W4]::Click($clickX - 40, $clickY); Start-Sleep 2 }
}
if (-not (Test-KillTabVisible)) { Write-Output 'ERR:切查杀页失败（坐标点击未命中）'; exit 1 }
Write-Output 'TAB-OK'

# 3. 填路径（Edit AutomationId=1001）
$edit = $root.FindFirst([System.Windows.Automation.TreeScope]::Descendants, (New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::AutomationIdProperty, '1001')))
if (-not $edit) { Write-Output 'ERR:未找到路径输入框'; exit 1 }
$edit.GetCurrentPattern([System.Windows.Automation.ValuePattern]::Pattern).SetValue($ScanPath)
Start-Sleep 1

# 4. 点"开始扫描"
$btn = $root.FindFirst([System.Windows.Automation.TreeScope]::Descendants, (New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::NameProperty, '开始扫描')))
if (-not $btn) { Write-Output 'ERR:未找到开始扫描按钮'; exit 1 }
$btn.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern).Invoke()
Write-Output ('SCAN-STARTED ' + $ScanPath)

# 5. 轮询完成（按钮恢复可用 + 结果数稳定）
$sw = [System.Diagnostics.Stopwatch]::StartNew()
$stable = 0; $lastCount = -1; $resList = $null
$listCond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::DataGrid)
while ($sw.Elapsed.TotalSeconds -lt $TimeoutSec) {
  Start-Sleep 3
  $btn2 = $root.FindFirst([System.Windows.Automation.TreeScope]::Descendants, (New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::NameProperty, '开始扫描')))
  $cnt = 0
  if ($resList -eq $null) { $resList = $root.FindFirst([System.Windows.Automation.TreeScope]::Descendants, $listCond) }
  if ($resList) {
    $cnt = $resList.FindAll([System.Windows.Automation.TreeScope]::Children, [System.Windows.Automation.Condition]::TrueCondition).Count
  }
  $btnReady = $false
  if ($btn2 -and $btn2.Current.IsEnabled) { $btnReady = $true }
  if ($btnReady -and $cnt -eq $lastCount) { $stable++ } else { $stable = 0 }
  $lastCount = $cnt
  if ($stable -ge 2) { Write-Output ('SCAN-DONE items=' + $cnt); break }
}
if ($stable -lt 2) { Write-Output ('SCAN-TIMEOUT items=' + $lastCount) }

# 6. 读结果行
if ($resList) {
  $items = $resList.FindAll([System.Windows.Automation.TreeScope]::Children, [System.Windows.Automation.Condition]::TrueCondition)
  foreach ($it in $items) {
    $cells = $it.FindAll([System.Windows.Automation.TreeScope]::Children, [System.Windows.Automation.Condition]::TrueCondition)
    $vals = @()
    foreach ($c in $cells) { $vals += ($c.Current.Name -replace "[\r\n|]", ' ') }
    Write-Output ('ROW|' + ($vals -join '|'))
  }
} else { Write-Output 'NO-RESULT-LIST' }
