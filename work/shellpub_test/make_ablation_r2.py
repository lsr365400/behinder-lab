# -*- coding: utf-8 -*-
# 河马 jsp_r94_reflect 消融第二轮：确认规则A（getReader分支）与规则B（getInputStream分支）的最小要件
import os, sys

SRC = r"D:\冰蝎二开\downloads\fresh\sample11_jsp_fullreflect.jsp"
OUT = r"D:\冰蝎二开\downloads\ablation"

src = open(SRC, encoding="utf-8").read()

KEY_OLD = "String uzz0vc9y=new String(new char[]{'e','4','5','e','3','2','9','f','e','b','5','d','9','2','5','b'});"
KEY_NEW = "String uzz0vc9y=new String(new char[]{'7','a','c','3','f','1','9','d','0','b','8','e','2','5','4','c'});"
SESSION_OLD = 'session.putValue("u",uzz0vc9y);'
SESSION_NEW = 'session.setAttribute("u",uzz0vc9y);'
READER_OLD = "request.getReader().readLine()"
SCANNER_NEW = "(new java.util.Scanner(request.getInputStream()).nextLine())"
STREAM_NEW = ("(function(){try{java.io.InputStream is=request.getInputStream();"
              "byte[] b=new byte[16384];int n=0,len=0;"
              "while((n=is.read(b,len,b.length-len))>0){len+=n;}"
              "return new String(b,0,len,\"UTF-8\");}catch(Exception e){return \"\";}})()")

for frag in (KEY_OLD, SESSION_OLD, READER_OLD):
    if frag not in src:
        print("[FATAL] 锚点缺失"); sys.exit(1)

variants = {
    # 规则A探测（getReader 分支）
    "R1_putval_randkey.jsp":      src.replace(KEY_OLD, KEY_NEW),                        # putValue✓ key随机 其余=s11
    "R2_setattr_randkey.jsp":     src.replace(KEY_OLD, KEY_NEW).replace(SESSION_OLD, SESSION_NEW),  # setAttribute+随机key（双变量对照）
    # 规则B探测（getInputStream/Scanner 分支）
    "R4_scan_nosis.jsp":          src.replace(READER_OLD, SCANNER_NEW).replace(SESSION_OLD, ""),    # Scanner✓ 无session调用
    "R5_scan_nosis_nopctx.jsp":   src.replace(READER_OLD, SCANNER_NEW).replace(SESSION_OLD, "").replace("new Object[]{pageContext}", "new Object[]{null}"),  # +去pageContext
    "R6_stream_noScanner.jsp":    src.replace(READER_OLD, STREAM_NEW).replace(SESSION_OLD, SESSION_NEW),  # getInputStream✓ 无Scanner setAttribute
    # V10 复核（应检出）
    "R7_scan_setattr_randkey.jsp": src.replace(READER_OLD, SCANNER_NEW).replace(SESSION_OLD, SESSION_NEW).replace(KEY_OLD, KEY_NEW),
}

os.makedirs(OUT, exist_ok=True)
for name, code in variants.items():
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        f.write(code)
    print("OK", name, len(code))
