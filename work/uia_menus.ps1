Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process javaw
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$win = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$all = $win.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
for ($i=0; $i -lt $all.Count; $i++) {
  $e = $all.Item($i)
  $t = $e.Current.ControlType.ProgrammaticName -replace 'ControlType\.',''
  if ($t -in @('MenuBar','Menu','MenuItem','ToolBar','RadioButton','CheckBox','Edit','ComboBox')) {
    Write-Output ("{0} | {1} | [{2}] | {3} | off={4}" -f $i, $t, $e.Current.Name, $e.Current.AutomationId, $e.Current.IsOffscreen)
  }
}
