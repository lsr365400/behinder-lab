$ErrorActionPreference = 'Continue'

'===== 1. 11/15 18:00 ~ 11/16 05:00 所有 6006(日志服务正常停止) —— 判断哪些重启是"正常"的 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=6006; StartTime=[datetime]'2026-11-15 18:00:00'; EndTime=[datetime]'2026-11-16 05:00:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') }
'6006 总数: ' + @(Get-WinEvent -FilterHashtable @{LogName='System'; Id=6006; StartTime=[datetime]'2026-11-15 18:00:00'; EndTime=[datetime]'2026-11-16 05:00:00'} -ErrorAction SilentlyContinue).Count

'===== 2. 近 7 天所有 Kernel-Power 41（异常重启次数）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=41; StartTime=(Get-Date).AddDays(-7)} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') + ' | BugcheckCode=' + (([xml]$_.ToXml()).Event.EventData.Data | Where-Object {$_.Name -eq 'BugcheckCode'}).'#text' }

'===== 3. 安全日志 23:00~23:30 注销/关机相关 ====='
Get-WinEvent -FilterHashtable @{LogName='Security'; Id=4647,4634,4608,4609; StartTime=[datetime]'2026-11-15 23:00:00'; EndTime=[datetime]'2026-11-15 23:30:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | Select-Object -First 10 @{n='T';e={$_.TimeCreated.ToString('HH:mm:ss')}}, Id, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(120,($_.Message -replace '\s+',' ').Length))}} | Format-Table -AutoSize | Out-String -Width 160

'===== 4. Windows Update 客户端 11/15 全天事件（更新卡死线索）====='
Get-WinEvent -FilterHashtable @{LogName='System'; ProviderName='Microsoft-Windows-WindowsUpdateClient'; StartTime=[datetime]'2026-11-15 00:00:00'; EndTime=[datetime]'2026-11-16 00:00:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('HH:mm:ss') + ' | ID=' + $_.Id + ' | ' + ($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(170,($_.Message -replace '\s+',' ').Length)) }

'===== 5. 04:36 计划内重启前后 1074/109/6006 序列（对照组：正常重启长什么样）====='
Get-WinEvent -FilterHashtable @{LogName='System'; StartTime=[datetime]'2026-11-16 04:30:00'; EndTime=[datetime]'2026-11-16 04:45:00'} -ErrorAction SilentlyContinue | Where-Object { $_.Id -in @(1074,109,6006,6005) } | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('HH:mm:ss') + ' | ID=' + $_.Id + ' | ' + $_.ProviderName }

'===== 6. 当前电源计划 / 快速启动 / 睡眠设置 ====='
powercfg /a 2>&1 | Select-Object -First 12
$hib = Get-ItemProperty 'HKLM:\SYSTEM\CurrentControlSet\Control\Power' -ErrorAction SilentlyContinue
'HiberbootEnabled(快速启动) = ' + $hib.HiberbootEnabled
