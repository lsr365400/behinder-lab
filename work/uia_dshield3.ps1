Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process D_Safe_Manage -ErrorAction SilentlyContinue
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$w = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$all = $w.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
for ($j=0; $j -lt $all.Count; $j++) {
  $e = $all.Item($j)
  $r = $e.Current.BoundingRectangle
  Write-Output ("{0} | name=[{1}] | class={2} | id={3} | rect={4},{5},{6},{7}" -f $j, $e.Current.Name, $e.Current.ClassName, $e.Current.AutomationId, [int]$r.X, [int]$r.Y, [int]$r.Width, [int]$r.Height)
}
