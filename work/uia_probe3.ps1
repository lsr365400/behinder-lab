Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$procId = (Get-Process javaw).Id
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $procId)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS: " + $wins.Count)
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  Write-Output ("[{0}] [{1}] id={2}" -f $i, $w.Current.Name, $w.Current.AutomationId)
}
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  $all = $w.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
  for ($j=0; $j -lt $all.Count; $j++) {
    $e = $all.Item($j)
    if ($e.Current.Name -match '免杀|生成') {
      Write-Output ("WIN{0}: {1} | [{2}] | {3}" -f $i, $e.Current.ControlType.ProgrammaticName, $e.Current.Name, $e.Current.AutomationId)
    }
  }
}
