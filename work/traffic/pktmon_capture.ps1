# 流量层抓包：pktmon（Win11 内置，需管理员运行）
# 用法:
#   powershell -File pktmon_capture.ps1 -Out C:\traffic\run1 -Action start
#   ...产生流量...
#   powershell -File pktmon_capture.ps1 -Out C:\traffic\run1 -Action stop   # 停抓+转 pcapng
param(
  [string]$Out = "C:\traffic\run",
  [ValidateSet("start","stop")][string]$Action = "start"
)
if ($Action -eq "start") {
  New-Item -ItemType Directory -Path (Split-Path $Out) -Force | Out-Null
  & pktmon stop 2>&1 | Out-Null   # 清掉可能残留的旧会话
  & pktmon start --capture --comp nics --pkt-size 0 --file "$Out.etl" 2>&1 | Select-Object -First 3
  "PKTMON-STARTED -> $Out.etl"
} else {
  & pktmon stop 2>&1 | Select-Object -Last 1
  Start-Sleep -Seconds 1
  & pktmon etl2pcap "$Out.etl" -o "$Out.pcapng" 2>&1 | Select-Object -Last 2
  if (Test-Path "$Out.pcapng") { "PCAP -> $Out.pcapng (" + (Get-Item "$Out.pcapng").Length + " bytes)" }
}
