Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process javaw
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$win = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$all = $win.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
for ($i=0; $i -lt $all.Count; $i++) {
  $e = $all.Item($i)
  $n = $e.Current.Name
  $t = $e.Current.ControlType.ProgrammaticName -replace 'ControlType\.',''
  if ($t -in @('MenuBar','Menu','MenuItem','ToolBar','Custom','Pane','Group','Text','ComboBox','RadioButton','CheckBox','Edit','Button') -and $i -lt 130) {
    Write-Output ("{0} | {1} | [{2}] | {3}" -f $i, $t, $n, $e.Current.AutomationId)
  }
}
