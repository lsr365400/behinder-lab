# -*- coding: utf-8 -*-
# 生成盲审会话样本：请求文本 + 响应（真实形态）合并，文件名中性，顺序打乱
import os

REQ = r"D:\冰蝎二开\免杀记录\流量层\请求文本样本"
OUT = r"D:\冰蝎二开\免杀记录\流量层\会话样本"
os.makedirs(OUT, exist_ok=True)

# 响应形态（与服务端真实输出一致）
RESP_PHP = ("HTTP/1.1 200 OK\r\nHost: 192.168.142.140:8085\r\nDate: Sun, 22 Nov 2026 15:00:00 GMT\r\n"
            "Connection: close\r\nX-Powered-By: PHP/7.3.4\r\nContent-type: text/html; charset=UTF-8\r\n\r\n"
            "TRAFFIC-PHP1")
RESP_C6 = ("HTTP/1.1 200 OK\r\nServer: Apache-Coyote/1.1\r\nContent-Type: text/plain\r\n"
           "Content-Length: 28\r\nDate: Sun, 22 Nov 2026 15:00:01 GMT\r\n\r\n"
           "ZGVza3RvcC1lanU1MzZoXHZt")
RESP_C6E = ("HTTP/1.1 200 OK\r\nServer: Apache-Coyote/1.1\r\nContent-Type: text/plain\r\n"
            "Content-Length: 44\r\nDate: Sun, 22 Nov 2026 15:00:02 GMT\r\n\r\n"
            "WVdkME1qYzFZelE1WVRKb1pqRTBPVFF4TnpZPQ==")
RESP_D3 = ("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nServer: Microsoft-IIS/10.0\r\n"
           "X-Powered-By: ASP.NET\r\nDate: Sun, 22 Nov 2026 15:00:03 GMT\r\nContent-Length: 44\r\n\r\n"
           "bnQgYXV0aG9yaXR5XHN5c3RlbQ==")
RESP_GUI = ("HTTP/1.1 200 OK\r\nDate: Sun, 22 Nov 2026 15:00:04 GMT\r\n"
            "Server: Apache/2.4.39 (Win64) OpenSSL/1.1.1b mod_fcgid/2.3.9\r\n"
            "X-Powered-By: PHP/7.3.4\r\nContent-Length: 20\r\nKeep-Alive: timeout=5, max=100\r\n"
            "Connection: Keep-Alive\r\nContent-Type: text/html; charset=UTF-8\r\n\r\nDESKTOP-EJU536H\\vm")

pairs = [
    ("php_a_round2.txt", RESP_PHP),
    ("ashx_d3_cmd.txt", RESP_D3),
    ("jsp_c6e_cmd.txt", RESP_C6E),
    ("gui_baseline_sample12.txt", RESP_GUI),
]

# 打乱顺序（固定种子可复现）
import random
random.seed(20261119)
order = [0, 3, 1, 2]   # 中性排列：gui 放第 2 位
for i, idx in enumerate(order, 1):
    req = open(os.path.join(REQ, pairs[idx][0]), encoding="utf-8", errors="ignore", newline="").read()
    session = req + "\r\n===== RESPONSE =====\r\n" + pairs[idx][1] + "\r\n"
    open(os.path.join(OUT, "session_%d.txt" % i), "w", encoding="utf-8", newline="").write(session)
    print("session_%d.txt <- %s" % (i, pairs[idx][0]))
print("SESSIONS OK")
