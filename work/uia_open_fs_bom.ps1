Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$procId = (Get-Process javaw).Id
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $procId)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
$main = $null
for ($i=0; $i -lt $wins.Count; $i++) { if ($wins.Item($i).Current.Name -like "冰蝎*") { $main = $wins.Item($i) } }
if ($main -eq $null) { Write-Output "NO MAIN"; exit 1 }
$all = $main.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
$target = $null
for ($i=0; $i -lt $all.Count; $i++) {
  $e = $all.Item($i)
  if ($e.Current.Name -eq "免杀Webshell" -and $e.Current.ControlType.ProgrammaticName -eq "ControlType.MenuItem") { $target = $e; break }
}
if ($target -eq $null) { Write-Output "MENU ITEM NOT FOUND in main"; exit 1 }
$ip = $target.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern)
$ip.Invoke()
Start-Sleep -Seconds 2
$wins2 = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS NOW: " + $wins2.Count)
for ($i=0; $i -lt $wins2.Count; $i++) { Write-Output ("  [{0}]" -f $wins2.Item($i).Current.Name) }
