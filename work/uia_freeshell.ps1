Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$procId = (Get-Process javaw).Id
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $procId)
$main = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$all = $main.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
$target = $null
for ($i=0; $i -lt $all.Count; $i++) {
  $e = $all.Item($i)
  if ($e.Current.Name -eq "免杀Webshell" -and $e.Current.ControlType.ProgrammaticName -eq "ControlType.MenuItem") { $target = $e; break }
}
if ($target -eq $null) { Write-Output "MENU ITEM NOT FOUND"; exit 1 }
$ip = $target.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern)
$ip.Invoke()
Start-Sleep -Seconds 2
# enumerate all windows of process
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS: " + $wins.Count)
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  Write-Output ("  [{0}] name=[{1}]" -f $i, $w.Current.Name)
}
