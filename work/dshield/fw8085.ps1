$existing = Get-NetFirewallRule -DisplayName "PHP8085" -ErrorAction SilentlyContinue
if (-not $existing) {
    New-NetFirewallRule -DisplayName "PHP8085" -Direction Inbound -Protocol TCP -LocalPort 8085 -Action Allow -ErrorAction SilentlyContinue | Out-Null
    "FW-CREATED"
} else { "FW-EXISTS" }
