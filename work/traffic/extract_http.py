# -*- coding: utf-8 -*-
"""从 pcapng 提取 8085 端口的 HTTP 请求文本样本（供 traffic_audit.py 审计）"""
import sys, os
from scapy.all import rdpcap, TCP, Raw, IP

pcap = sys.argv[1]
outdir = sys.argv[2]
os.makedirs(outdir, exist_ok=True)
port = 8085

pkts = rdpcap(pcap)
streams = {}
for p in pkts:
    if IP not in p or TCP not in p or Raw not in p:
        continue
    t = p[TCP]
    if t.dport != port and t.sport != port:
        continue
    key = (p[IP].src, t.sport, p[IP].dst, t.dport)
    streams.setdefault(key, b"")
    streams[key] += bytes(p[Raw].load)

# 请求流（dport==port），按载荷里的 POST 行切分
reqs = []
for (src, sport, dst, dport), data in streams.items():
    if dport != port:
        continue
    if b"POST " not in data:
        continue
    idx = 0
    while True:
        i = data.find(b"POST ", idx)
        if i < 0:
            break
        j = data.find(bytes([13, 10, 13, 10]), i)
        if j < 0:
            break
        # 按 Content-Length 截 body
        head = data[i:j].decode("latin-1", "ignore")
        m = None
        for ln in head.splitlines():
            if ln.lower().startswith("content-length:"):
                m = int(ln.split(":", 1)[1].strip())
        if m is None:
            break
        body = data[j+4:j+4+m]
        reqs.append(head + "\r\n\r\n" + body.decode("latin-1", "ignore"))
        idx = j + 4 + m

print("提取请求数:", len(reqs))
for n, r in enumerate(reqs):
    fn = os.path.join(outdir, "req_%02d.txt" % n)
    open(fn, "w", encoding="latin-1", newline="").write(r)
    print("WROTE", fn, "len=", len(r))
