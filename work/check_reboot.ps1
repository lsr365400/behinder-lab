$ErrorActionPreference = 'Continue'
$OutputEncoding = [Console]::OutputEncoding = [Text.Encoding]::UTF8

'===== 1. Kernel-Power 41 完整属性（判断崩溃/断电/长按电源）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=41; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue | ForEach-Object {
    '时间: ' + $_.TimeCreated
    $x = [xml]$_.ToXml()
    $x.Event.EventData.Data | ForEach-Object { '  ' + $_.Name + ' = ' + $_.'#text' }
}

'===== 2. 异常关机前后 30 分钟（22:50~23:35）的错误/警告/关键事件 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; StartTime=[datetime]'2026-11-15 22:50:00'; EndTime=[datetime]'2026-11-15 23:35:00'} -ErrorAction SilentlyContinue |
    Where-Object { $_.LevelDisplayName -in @('错误','关键','警告') } |
    Sort-Object TimeCreated |
    Select-Object -First 40 TimeCreated, Id, ProviderName, LevelDisplayName, @{n='Msg';e={($_.Message -replace '\s+',' ')}} |
    Format-Table -Wrap -AutoSize | Out-String -Width 200

'===== 3. 蓝屏 BugCheck 1001 / WER / dump 文件 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=1001; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue | ForEach-Object { 'BugCheck: ' + $_.TimeCreated + ' ' + ($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(300,($_.Message -replace '\s+',' ').Length)) }
Get-ChildItem 'C:\Windows\Minidump' -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 5 Name, LastWriteTime, Length | Format-Table -AutoSize | Out-String
Get-ChildItem 'C:\Windows\MEMORY.DMP' -ErrorAction SilentlyContinue | Select-Object Name, LastWriteTime, Length | Format-Table -AutoSize | Out-String

'===== 4. Windows Update 重启（4:36 计划内）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=1074; StartTime=[datetime]'2026-11-16 04:00:00'} -ErrorAction SilentlyContinue | ForEach-Object { '1074: ' + $_.TimeCreated + ' | ' + ($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(260,($_.Message -replace '\s+',' ').Length)) }
Get-HotFix -ErrorAction SilentlyContinue | Sort-Object InstalledOn -Descending | Select-Object -First 5 HotFixID, InstalledOn | Format-Table -AutoSize | Out-String

'===== 5. 7:50 之后的开/关机事件与最近开机时间 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=1074,6005,6006,6008,41; StartTime=[datetime]'2026-11-16 07:00:00'} -ErrorAction SilentlyContinue | Sort-Object TimeCreated | ForEach-Object { $_.TimeCreated.ToString('HH:mm:ss') + ' | ' + $_.Id + ' | ' + $_.ProviderName + ' | ' + ($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(150,($_.Message -replace '\s+',' ').Length)) }
'LastBootUpTime: ' + (Get-CimInstance Win32_OperatingSystem).LastBootUpTime
