#!/bin/bash
# 流量层检测：Suricata + ET Open 回放（WSL root 执行）
# 用法: traffic_scan.sh <pcap路径> [端口=8080]
# 输出: 告警数 + 告警规则名；零告警 = 过 ET 规则集
PCAP="$1"; PORT="${2:-8080}"
[ -z "$PCAP" ] && { echo "用法: $0 <pcap> [port]"; exit 1; }
OUT="/tmp/suri_$(date +%s)"; mkdir -p "$OUT"
suricata -r "$PCAP" "tcp and port $PORT" -l "$OUT" --runmode single \
  --set vars.address-groups.HOME_NET=any \
  --set vars.address-groups.EXTERNAL_NET=any \
  --set vars.address-groups.HTTP_SERVERS=any 2>&1 | grep -E 'read|rror' | tail -1
N=$(wc -l < "$OUT/fast.log" 2>/dev/null || echo 0)
echo "ALERTS=$N"
if [ "$N" -gt 0 ]; then
  awk -F'[][]' '{print $2}' "$OUT/fast.log" | sort | uniq -c | sort -rn | head -10
  echo "--- 明细（前 10 条）---"
  head -10 "$OUT/fast.log"
fi
echo "LOGDIR=$OUT"
