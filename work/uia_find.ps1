Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process javaw
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$win = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$all = $win.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
for ($i=0; $i -lt $all.Count; $i++) {
  $e = $all.Item($i)
  $n = $e.Current.Name
  if ($n -and ($n -match '新增|添加|删除|刷新|shell|Shell')) {
    Write-Output ("{0} | [{1}] | {2} | {3}" -f $i, $n, $e.Current.ControlType.ProgrammaticName, $e.Current.AutomationId)
  }
}
