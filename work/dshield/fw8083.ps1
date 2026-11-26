$existing = Get-NetFirewallRule -DisplayName "PHP8083" -ErrorAction SilentlyContinue
if (-not $existing) {
    New-NetFirewallRule -DisplayName "PHP8083" -Direction Inbound -Protocol TCP -LocalPort 8083 -Action Allow -ErrorAction SilentlyContinue | Out-Null
    "FW-CREATED"
} else { "FW-EXISTS" }
