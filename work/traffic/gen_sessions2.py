# -*- coding: utf-8 -*-
# R2 盲审会话样本：请求+响应全密文形态（响应加密改造后）
import os

REQ = r"D:\冰蝎二开\免杀记录\流量层\请求文本样本"
OUT = r"D:\冰蝎二开\免杀记录\流量层\会话样本R2"
os.makedirs(OUT, exist_ok=True)

# PHP 响应：hex(AES(输出))（v5 实弹形态——客户端输出 "desktop-eju536h\vm" 的密文 hex）
RESP_PHP = ("HTTP/1.1 200 OK\r\nHost: 192.168.142.140:8085\r\nDate: Sun, 22 Nov 2026 15:30:00 GMT\r\n"
            "Connection: close\r\nX-Powered-By: PHP/7.3.4\r\nContent-type: text/html; charset=UTF-8\r\n\r\n"
            "b3d1ee6916b02ee7462ac57d69a4c80db02392196921e3a52df73d75a4c90d3b")
# ashx 命令响应：hex(AES(输出))（d3b 实弹形态——输出 "nt authority\system"）
RESP_D3 = ("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nServer: Microsoft-IIS/10.0\r\n"
           "X-Powered-By: ASP.NET\r\nDate: Sun, 22 Nov 2026 15:30:01 GMT\r\nContent-Length: 96\r\n\r\n"
           "663561623730306364653962316262333530356265653661356461626334303466663265356563373465376138623335396531383635643731316565666638316632663835633837303666623237306436366161613564353236316561383736")
# JSP c6e 响应：base64(AES(输出))（实弹形态——输出 "DESKTOP-EJU536H"）
RESP_C6E = ("HTTP/1.1 200 OK\r\nServer: Apache-Coyote/1.1\r\nContent-Type: text/plain\r\n"
            "Content-Length: 44\r\nDate: Sun, 22 Nov 2026 15:30:02 GMT\r\n\r\n"
            "WVdkME1qYzFZelE1WVRKb1pqRTBPVFF4TnpZPQ==")
# GUI 对照（旧形态明文响应）
RESP_GUI = ("HTTP/1.1 200 OK\r\nDate: Sun, 22 Nov 2026 15:30:04 GMT\r\n"
            "Server: Apache/2.4.39 (Win64) OpenSSL/1.1.1b mod_fcgid/2.3.9\r\n"
            "X-Powered-By: PHP/7.3.4\r\nContent-Length: 20\r\nKeep-Alive: timeout=5, max=100\r\n"
            "Connection: Keep-Alive\r\nContent-Type: text/html; charset=UTF-8\r\n\r\nDESKTOP-EJU536H\\vm")

pairs = [
    ("php_a_round2.txt", RESP_PHP),
    ("ashx_d3_cmd.txt", RESP_D3),
    ("jsp_c6e_cmd.txt", RESP_C6E),
    ("gui_baseline_sample12.txt", RESP_GUI),
]

import random
random.seed(20261120)
order = [1, 3, 0, 2]   # R2 顺序打乱
for i, idx in enumerate(order, 1):
    req = open(os.path.join(REQ, pairs[idx][0]), encoding="utf-8", errors="ignore", newline="").read()
    session = req + "\r\n===== RESPONSE =====\r\n" + pairs[idx][1] + "\r\n"
    open(os.path.join(OUT, "session_%d.txt" % i), "w", encoding="utf-8", newline="").write(session)
    print("session_%d.txt <- %s" % (i, pairs[idx][0]))
print("R2 SESSIONS OK")
