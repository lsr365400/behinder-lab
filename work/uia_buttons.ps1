Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process javaw
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$win = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
$bcond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button)
$btns = $win.FindAll([System.Windows.Automation.TreeScope]::Descendants, $bcond)
Write-Output ("BUTTONS: " + $btns.Count)
for ($i=0; $i -lt $btns.Count; $i++) {
  $e = $btns.Item($i)
  Write-Output ("[{0}] name=[{1}] id=[{2}] enabled={3}" -f $i, $e.Current.Name, $e.Current.AutomationId, $e.Current.IsEnabled)
}
