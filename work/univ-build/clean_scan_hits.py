# -*- coding: utf-8 -*-
"""核对并删除 D 盾 GUI 扫描记录里命中的 37 个历史探针/消融样本。
   删除前先确认：与当前在用通杀壳零交集。"""
import os, hashlib

BASE = r"D:/冰蝎二开/downloads/dshield-tests"

# D 盾 web 扫描记录（2026-11-23 00:52）命中的 37 条
HITS = [
    "a-probe/e1_sel_cf.php", "a-probe/e2_arr_cf.php", "a-probe/e3_mbr_e.php",
    "a-probe/p1_body.php", "a-probe/p2_fread.php", "a-probe/p3_loopinput.php",
    "a-probe/p4_input_micro.php", "a-probe/p5_ssl_micro.php",
    "a-probe2/g1_wire_cf.php", "a-probe2/g3_datainc.php", "a-probe2/g4_streamwrap.php",
    "a-probe2/m2_reader_ssl.php", "a-probe2/m3_min_body.php",
    "a-probe3/h1_wire_xor.php", "a-probe3/h2_wire_aes.php",
    "a-probe3/m4_xor_body.php", "a-probe3/m5_no_ssl.php",
    "a-probe4/a1_raw_pure.php", "a-probe4/a_round2_dual.php",
    "a-probe4/h5_wire_ssl.php", "a-probe4/h7_raw_wire.php",
    "a-round2b/a_round2_form_encresp.php",
    "a-round2b-ablation/b1_encfuncs.php", "a-round2b-ablation/b3_simpleresp.php",
    "b-ablation/b10_crypto.ashx", "b-ablation/b10_full.ashx",
    "b-ablation/b10_nodecoy.ashx", "b-ablation/b10_noequals.ashx",
    "b-ablation2/c2_thread.ashx", "b-ablation2/c5_aes.ashx",
    "b-ablation2/c6_b64.ashx", "b-ablation2/c7_session2.ashx",
    "c-ablation/s2_reflect.jsp", "c-ablation/s4_full.jsp",
    "c-probe2/c2_cmd_reflect.jsp", "c-probe3/c3_cmd_runtime.jsp",
    "d-probe1/d1_ashx_cmd.ashx",
]

# 当前在用资产（一个都不能删）
IN_USE = [
    r"D:/冰蝎二开/downloads/fresh/sample13_a_round2_form.php",
    r"D:/冰蝎二开/downloads/dshield-tests/a-round2e/a_round2_form_encresp.php",
    r"D:/冰蝎二开/downloads/dshield-tests/c-probe6/c6_cmd_full.jsp",
    r"D:/冰蝎二开/downloads/dshield-tests/c-probe7/c6e_cmd_encresp.jsp",
    r"D:/冰蝎二开/downloads/dshield-tests/d-probe3/d3_ashx_strong.ashx",
    r"D:/冰蝎二开/downloads/dshield-tests/d-round2/d3b_ashx_encresp.ashx",
    r"D:/冰蝎二开/downloads/dshield-tests/b-round2-up/b_round2_pure.ashx",
]

def md5(p):
    return hashlib.md5(open(p, "rb").read()).hexdigest().upper()

# ---- 1) 核对：命中集 vs 在用集 ----
in_use_md5 = {md5(p): p for p in IN_USE if os.path.isfile(p)}
in_use_paths = {os.path.normcase(os.path.abspath(p)) for p in IN_USE}
overlap = []
for rel in HITS:
    p = os.path.join(BASE, rel)
    ap = os.path.normcase(os.path.abspath(p))
    if ap in in_use_paths:
        overlap.append(("PATH", rel))
    if os.path.isfile(p) and md5(p) in in_use_md5:
        overlap.append(("MD5", rel, md5(p)))

print("=== 核对 ===")
print("命中文件总数:", len(HITS))
print("在用资产数:", len(IN_USE))
print("交集(路径或MD5):", overlap if overlap else "无 —— 37 条全部是历史探针/中间变体")
if overlap:
    raise SystemExit("ABORT: 命中集含在用资产，禁止删除")

exist = [p for p in (os.path.join(BASE, r) for r in HITS) if os.path.isfile(p)]
print("实际存在的命中文件:", len(exist), "/", len(HITS))

# ---- 2) 删除 ----
print("\n=== 删除 ===")
ok, fail = 0, []
for p in exist:
    try:
        os.remove(p)
        ok += 1
    except Exception as e:
        fail.append((p, str(e)))
print("已删除:", ok, "失败:", len(fail))
for p, e in fail:
    print("  FAIL", p, e)

# ---- 3) 复验在用资产 ----
print("\n=== 在用资产复验 ===")
for p in IN_USE:
    print(("OK   " if os.path.isfile(p) else "MISS ") + os.path.basename(p) + "  " + (md5(p) if os.path.isfile(p) else ""))

# ---- 4) 顺带确认 jar 内置模板完好 ----
import zipfile
jp = r"D:/冰蝎二开/Behinder免杀版/Behinder.jar"
z = zipfile.ZipFile(jp)
res = [n for n in z.namelist() if "freekill/" in n]
print("\njar 内置通杀壳模板:", len(res), "个 ->", [os.path.basename(n) for n in res])
