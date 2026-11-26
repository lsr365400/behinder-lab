$ErrorActionPreference = 'Continue'

'===== 1. 23:10~23:28 的 1074(关机发起)/6006(日志停止)/109(内核关机)/7043 详情 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; StartTime=[datetime]'2026-11-15 23:10:00'; EndTime=[datetime]'2026-11-15 23:28:00'} -ErrorAction SilentlyContinue |
    Where-Object { $_.Id -in @(1074,6006,109,7043,7002,1076,13,42,107) } |
    Sort-Object TimeCreated | ForEach-Object {
        $_.TimeCreated.ToString('HH:mm:ss') + ' | ID=' + $_.Id + ' | ' + $_.ProviderName
        '    ' + (($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(300,($_.Message -replace '\s+',' ').Length)))
    }

'===== 2. 6008 完整消息（记录的意外关机时刻）====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=6008; StartTime=[datetime]'2026-11-15 00:00:00'} -ErrorAction SilentlyContinue | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') + ' | ' + ($_.Message -replace '\s+',' ') }

'===== 3. 41 事件 PowerButtonTimestamp 换算 ====='
$e = Get-WinEvent -FilterHashtable @{LogName='System'; Id=41; StartTime=[datetime]'2026-11-15 23:00:00'} -ErrorAction SilentlyContinue | Select-Object -First 1
if ($e) {
    $x = [xml]$e.ToXml(); $d = @{}; $x.Event.EventData.Data | ForEach-Object { $d[$_.Name] = $_.'#text' }
    $ft = [long]$d['PowerButtonTimestamp']
    'PowerButtonTimestamp(FILETIME) = ' + $ft
    '换算UTC = ' + [datetime]::FromFileTimeUtc($ft).ToString('yyyy-MM-dd HH:mm:ss')
    '换算本地 = ' + [datetime]::FromFileTime($ft).ToString('yyyy-MM-dd HH:mm:ss')
    'BugcheckCode = ' + $d['BugcheckCode'] + ' / SleepInProgress = ' + $d['SleepInProgress'] + ' / LongPowerButtonPress = ' + $d['LongPowerButtonPressDetected']
}

'===== 4. 电池/电源状态（是否电池耗尽导致掉电）====='
$b = Get-CimInstance Win32_Battery -ErrorAction SilentlyContinue
if ($b) { $b | Select-Object Name, BatteryStatus, EstimatedChargeRemaining, DesignVoltage | Format-List | Out-String } else { '无电池（台式机）' }
Get-WinEvent -FilterHashtable @{LogName='System'; Id=105,107,108,42,521; ProviderName='Microsoft-Windows-Kernel-Power'} -ErrorAction SilentlyContinue | Where-Object { $_.TimeCreated -ge [datetime]'2026-11-15 22:00:00' -and $_.TimeCreated -le [datetime]'2026-11-16 01:00:00' } | Select-Object -First 10 @{n='T';e={$_.TimeCreated.ToString('HH:mm:ss')}}, Id, @{n='Msg';e={($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(140,($_.Message -replace '\s+',' ').Length))}} | Format-Table -AutoSize | Out-String -Width 180

'===== 5. 16:32 虚拟内存不足 2004 完整详情 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=2004; StartTime=(Get-Date).AddDays(-2)} -ErrorAction SilentlyContinue | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') + ' | ' + ($_.Message -replace '\s+',' ') }

'===== 6. 07:50 1074 完整消息 + 08:08 唤醒事件 ====='
Get-WinEvent -FilterHashtable @{LogName='System'; Id=1074; StartTime=[datetime]'2026-11-16 07:00:00'} -ErrorAction SilentlyContinue | ForEach-Object { $_.TimeCreated.ToString('HH:mm:ss') + ' | ' + ($_.Message -replace '\s+',' ') }
Get-WinEvent -FilterHashtable @{LogName='System'; ProviderName='Microsoft-Windows-Power-Troubleshooter'; StartTime=[datetime]'2026-11-16 00:00:00'} -ErrorAction SilentlyContinue | ForEach-Object { $_.TimeCreated.ToString('MM-dd HH:mm:ss') + ' | ' + ($_.Message -replace '\s+',' ').Substring(0,[Math]::Min(220,($_.Message -replace '\s+',' ').Length)) }

'===== 7. 物理内存总量 ====='
$os = Get-CimInstance Win32_OperatingSystem
'总物理内存: ' + [math]::Round($os.TotalVisibleMemorySize/1MB,2) + ' GB ; 当前可用: ' + [math]::Round($os.FreePhysicalMemory/1MB,2) + ' GB'
