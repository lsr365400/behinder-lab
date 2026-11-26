# -*- coding: utf-8 -*-
"""生成 PHP 通杀壳 v6：基于 a-round2e，四项打包
   1) 删 session 块（原 5-8 行）
   2) 响应随机化：随机非 hex 终止符 + 随机填充（ZZZZ 退场）
   3) JSON 包裹（application/json）
   4) 非法/非协议请求返回诱饵页（消除 0 字节 200 oracle）
   5) 删死代码 cb64e + explode limit=2
"""
import os

SRC = r"D:/冰蝎二开/downloads/dshield-tests/a-round2e/a_round2_form_encresp.php"
DST_DIR = r"D:/冰蝎二开/downloads/dshield-tests/a-round2f"
DST = os.path.join(DST_DIR, "a_round2_v6.php")
os.makedirs(DST_DIR, exist_ok=True)

lines = open(SRC, encoding="utf-8").read().split("\n")

# 行号按 1 起始（Read 输出的行号）：5-8 session 块，18 cb64e
out = []
for i, ln in enumerate(lines, 1):
    if i in (5, 7, 8):         # 删 session 三行（保留 6：$kx8hb 密钥定义）
        continue
    if i == 18:                # 删 cb64e 死代码
        continue
    if i == 26:                # explode limit=2
        ln = ln.replace("explode('|',$pt6)", "explode('|',$pt6,2)")
    if i == 34:
        # 响应随机化 + JSON 包裹
        ln = "\t$tc='';while($tc===''){$ch=chr(random_int(33,126));if(!ctype_xdigit($ch)){$tc=$ch;}}"
        out.append(ln)
        out.append("\t$t=bhx($ob).$tc.random_bytes(random_int(0,15));")
        out.append("\t$t=$t.random_bytes(16-(strlen($t)%16));")
        out.append("\theader('Content-Type: application/json; charset=UTF-8');")
        out.append("\techo '{\"code\":0,\"msg\":\"ok\",\"data\":\"'.bhx(pd7r($t,$kx8hb)).'\"}';")
        continue
    if i in (35, 36):          # 旧响应两行已被替换
        continue
    if i == 37:                # 文件尾：补 else 诱饵分支
        out.append("}else{")
        out.append("\theader('Content-Type: text/html; charset=UTF-8');")
        out.append("\techo '<!DOCTYPE html><html><head><title>Index of /</title></head><body><h1>Index of /</h1><hr><pre>Directory listing is disabled.</pre></body></html>';")
        out.append("}")
        continue
    out.append(ln)

text = "\n".join(out)
if not text.endswith("\n"):
    text += "\n"
open(DST, "w", encoding="utf-8", newline="\n").write(text)
print("WROTE", DST, len(text), "bytes")
print("---- preview ----")
print("\n".join(text.split("\n")[:8]))
print("...")
print("\n".join(text.split("\n")[-12:]))
