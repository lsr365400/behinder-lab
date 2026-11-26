$ErrorActionPreference = 'Continue'

'===== A. 23:00~23:30 全部系统事件（异常前 30 分钟完整时间线）====='
Get-WinEvent -FilterHashtable @{LogName='System'; StartTime=[datetime]'2026-11-15 23:00:00'; EndTime=[datetime]'2026-11-15 23:30:00'} -ErrorAction SilentlyContinue |
    Sort-Object TimeCreated |
    Select-Object @{n='T';e={$_.TimeCreated.ToString('HH:mm:ss')}}, Id, ProviderName, LevelDisplayName |
    Format-Table -AutoSize | Out-String -Width 200

'===== B. Power-Troubleshooter 1（从低电/异常中恢复的原因）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=1; ProviderName='Microsoft-Windows-Power-Troubleshooter'} -ErrorAction SilentlyContinue | Select-Object -First 3 | ForEach-Object {
    '时间: ' + $_.TimeCreated
    ($_.Message -split "`n") | Select-Object -First 12
}

'===== C. Kernel-Power 41 前后 5 分钟 Kernel-General / 电源相关 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; StartTime=[datetime]'2026-11-15 23:20:00'; EndTime=[datetime]'2026-11-15 23:30:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object {
    $_.TimeCreated.ToString('HH:mm:ss') + ' | ' + $_.Id + ' | ' + $_.ProviderName + ' | ' + $_.LevelDisplayName
}

'===== D. 应用程序日志中 23:00~23:30 的错误/崩溃 ====='
Get-WinEvent -FilterHashtable @{LogName='Application'; StartTime=[datetime]'2026-11-15 23:00:00'; EndTime=[datetime]'2026-11-15 23:30:00'} -ErrorAction SilentlyContinue |
    Where-Object { $_.LevelDisplayName -in @('错误','关键') } |
    Sort-Object TimeCreated | Select-Object -First 20 @{n='T';e={$_.TimeCreated.ToString('HH:mm:ss')}}, Id, ProviderName, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(160,($_.Message -replace '\s+',' ').Length))}} |
    Format-Table -Wrap -AutoSize | Out-String -Width 200

'===== E. 内存/页面文件与 WHEA 硬件错误（近2天）====='
Get-WinEvent -FilterHashtable @{LogName='System'; ProviderName='Microsoft-Windows-WHEA-Logger'; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue | Select-Object -First 5 TimeCreated, Id, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,120)}} | Format-Table -AutoSize | Out-String -Width 160
Get-WinEvent -FilterHashtable @{LogName='System'; Id=2004,2013; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue | Select-Object -First 5 TimeCreated, Id, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,120)}} | Format-Table -AutoSize | Out-String -Width 160
'资源耗尽事件数(2004): ' + @(Get-WinEvent -FilterHashtable @{LogName='System'; Id=2004; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue).Count

'===== F. Windows Update 历史（11/15~11/16）====='
Get-WinEvent -FilterHashtable @{LogName='System'; ProviderName='Microsoft-Windows-WindowsUpdateClient'; StartTime=[datetime]'2026-11-15 00:00:00'} -ErrorAction SilentlyContinue | Select-Object -First 8 @{n='T';e={$_.TimeCreated.ToString('MM-dd HH:mm')}}, Id, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(180,($_.Message -replace '\s+',' ').Length))}} | Format-Table -Wrap -AutoSize | Out-String -Width 200

'===== G. 7:50 关机后是否有开机（确认用户手动开机）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=6005,6009,41,1074; StartTime=[datetime]'2026-11-16 07:45:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') + ' | ' + $_.Id + ' | ' + $_.ProviderName }
