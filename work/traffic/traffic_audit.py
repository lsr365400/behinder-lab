# -*- coding: utf-8 -*-
# 流量特征审计：单样本 7 条 + 跨样本 4 条（固定首块/重复 body/Cookie/响应形态）
# 用法: python traffic_audit.py <目录>
#   目录里可以是：单请求 .txt（请求文本样本）或含 "===== RESPONSE =====" 的会话 .txt
import os, re, sys, hashlib, base64
from urllib.parse import unquote_to_bytes

DIR = sys.argv[1] if len(sys.argv) > 1 else r"D:\冰蝎二开\免杀记录\流量层\会话样本R2"
MODERN_UA = re.compile(r"Chrome/1[2-9]\d|Chrome/2\d\d|Firefox/1[2-9]\d|Edg/1[2-9]\d", re.I)
OLD_UA = re.compile(r"Chrome/8\d\.|Chrome/9\d\.|Windows NT 6\.|Macintosh; Intel Mac OS X 10_1[0-6]", re.I)
PHP_UA = re.compile(r"^\s*PHP/", re.I)
B64 = re.compile(r"[A-Za-z0-9+/=]")

def parse(text):
    head, _, body = text.partition("\r\n\r\n")
    lines = head.split("\r\n")
    reqline = lines[0]
    headers = []
    for ln in lines[1:]:
        if ":" in ln:
            k, _, v = ln.partition(":")
            headers.append((k.strip(), v.strip()))
    return reqline, headers, body

def b64_ratio(body):
    s = re.sub(r"\s|%[0-9A-Fa-f]{2}", "", body)
    if not s: return 0.0
    hit = sum(1 for ch in s if B64.match(ch))
    return hit / len(s)

def d_field_bytes(body):
    """从 body 提取 d=<urlencode> 并解码为原始密文字节；非 d= 形态返回 None"""
    m = re.match(r"^d=([^&]+)$", body.strip())
    if not m: return None
    raw = unquote_to_bytes(m.group(1))
    try:
        return base64.b64decode(raw, validate=False)
    except Exception:
        return None

def audit(name, text):
    reqline, headers, body = parse(text)
    hmap = {k.lower(): v for k, v in headers}
    order = [k.lower() for k, _ in headers]
    res = {}

    ct = hmap.get("content-type", "").lower()
    if "urlencoded" in ct:
        ok = "=" in body and "&" in body or body.startswith("d=")
        res["1_CT与body自洽"] = ("PASS" if ok else "FAIL") + "（urlencoded 且 body 有键值）"
    elif "json" in ct:
        ok = body.strip().startswith("{")
        res["1_CT与body自洽"] = ("PASS" if ok else "FAIL") + "（json）"
    elif "octet-stream" in ct or "text/plain" in ct:
        res["1_CT与body自洽"] = "PASS（二进制/文本裸体声明一致）"
    else:
        res["1_CT与body自洽"] = "WARN（CT=" + ct + "）"

    ratio = b64_ratio(body)
    padded = body.rstrip().endswith("=")
    if ratio > 0.95 and padded:
        res["2_body_base64特征"] = "FAIL（占比 %.0f%%，含 padding——裸 base64 blob）" % (ratio * 100)
    elif ratio > 0.95:
        res["2_body_base64特征"] = "WARN（占比 %.0f%% 无 padding）" % (ratio * 100)
    else:
        res["2_body_base64特征"] = "PASS（占比 %.0f%%，已混编码）" % (ratio * 100)

    res["3_头顺序指纹"] = "INFO（顺序：" + " > ".join(order[:6]) + "）"

    ua = hmap.get("user-agent", "")
    if not ua: res["4_UA拟真"] = "FAIL（无 UA）"
    elif PHP_UA.search(ua): res["4_UA拟真"] = "FAIL（PHP 默认 UA——强特征）"
    elif OLD_UA.search(ua): res["4_UA拟真"] = "FAIL（过时 UA：" + ua[:60] + "）"
    elif MODERN_UA.search(ua): res["4_UA拟真"] = "PASS（现代浏览器 UA）"
    else: res["4_UA拟真"] = "WARN（UA=" + ua[:60] + "）"

    ref = hmap.get("referer", "")
    if not ref: res["5_Referer时序"] = "WARN（无 Referer——需 GET 前置时序补齐）"
    elif re.search(r"/[A-Z0-9]{10,}\.php", ref): res["5_Referer时序"] = "FAIL（随机大写文件名 Referer）"
    else: res["5_Referer时序"] = "PASS（Referer 形态正常）"

    if "cookie" in hmap: res["5b_Cookie存在"] = "PASS（带 Cookie）"
    else: res["5b_Cookie存在"] = "WARN（无 Cookie——会话不连续）"

    acc = hmap.get("accept", "").lower()
    faces = set()
    if acc: faces.add("json" if "json" in acc else "html" if "html" in acc else "other")
    if ct: faces.add("json" if "json" in ct else "form" if "urlencoded" in ct else "binary")
    if body.strip().startswith("{"): faces.add("json")
    elif body.startswith("d="): faces.add("form")
    res["6_三张脸一致"] = ("PASS" if len(faces) <= 2 else "FAIL") + "（faces=" + ",".join(sorted(faces)) + "）"

    res["7_响应密文性"] = "见响应侧审计（会话样本）/ 本样本不含响应"
    return res

def response_audit(text):
    """会话样本的响应段审计：纯 hex 形态 / Content-Type 矛盾 / 重复"""
    res = {}
    if "===== RESPONSE =====" not in text:
        return None
    resp = text.split("===== RESPONSE =====", 1)[1].strip()
    head, _, body = resp.partition("\r\n\r\n")
    body = body.strip()
    hmap = {}
    for ln in head.split("\r\n")[1:]:
        if ":" in ln:
            k, _, v = ln.partition(":")
            hmap[k.strip().lower()] = v.strip()
    ct = hmap.get("content-type", "").lower()
    if not body:
        res["R1_响应体"] = "WARN（空响应）"
        return res
    is_hex = bool(re.fullmatch(r"[0-9a-fA-F]+", body))
    mod32 = (len(body) % 32 == 0)
    if is_hex and mod32:
        res["R1_响应体形态"] = "FAIL（纯 hex 且长度%%32==0，len=%d——加密 blob 强特征）" % len(body)
    elif is_hex:
        res["R1_响应体形态"] = "WARN（纯 hex 但长度非 32 倍数，len=%d）" % len(body)
    else:
        res["R1_响应体形态"] = "PASS（非纯 hex，len=%d）" % len(body)
    if is_hex and ("html" in ct or "json" in ct):
        res["R2_CT矛盾"] = "FAIL（Content-Type=%s 但 body 是纯 hex）" % ct
    else:
        res["R2_CT矛盾"] = "PASS"
    sess_headers = [k for k in ("set-cookie", "pragm", "cache-control", "expires") if any(k in h for h in hmap)]
    if "set-cookie" in hmap:
        res["R3_Session头"] = "WARN（Set-Cookie + PHP session 四件套——壳的 session_start 痕迹）"
    else:
        res["R3_Session头"] = "PASS（无 session 四件套）"
    return res

def cross_audit(samples):
    """跨样本：固定首块 / body 重复"""
    res = {}
    blocks, bodies = {}, {}
    for fn, text in samples:
        _, _, body = parse(text)
        ct = d_field_bytes(body)
        if ct and len(ct) >= 16:
            blocks.setdefault(ct[:16].hex(), []).append(fn)
        if body:
            bodies.setdefault(hashlib.md5(body.encode("latin-1", "ignore")).hexdigest(), []).append(fn)
    fixed = {k: v for k, v in blocks.items() if len(v) > 1}
    dup = {k: v for k, v in bodies.items() if len(v) > 1}
    if fixed:
        res["X1_固定首块"] = "FAIL（%d 个首块跨样本重复：%s）" % (len(fixed), "; ".join("%s<- %s" % (k[:16], ",".join(v)) for k, v in list(fixed.items())[:3]))
    else:
        res["X1_固定首块"] = "PASS（%d 个样本首块各不相同）" % max(1, len(blocks))
    if dup:
        res["X2_body重复"] = "FAIL（%d 组相同 body：%s）" % (len(dup), "; ".join(",".join(v) for v in list(dup.values())[:3]))
    else:
        res["X2_body重复"] = "PASS（无重复 body）"
    return res

def main():
    files = [f for f in sorted(os.listdir(DIR)) if f.endswith(".txt")]
    samples = []
    for fn in files:
        text = open(os.path.join(DIR, fn), encoding="utf-8", errors="ignore", newline="").read()
        samples.append((fn, text))
        print("=" * 8, fn, "=" * 8)
        fails = 0
        for k, v in audit(fn, text).items():
            mark = "❌" if v.startswith("FAIL") else ("⚠️" if v.startswith("WARN") or v.startswith("INFO") else "✅")
            if v.startswith("FAIL"): fails += 1
            print(" ", mark, k, "→", v)
        ra = response_audit(text)
        if ra:
            for k, v in ra.items():
                mark = "❌" if v.startswith("FAIL") else ("⚠️" if v.startswith("WARN") else "✅")
                if v.startswith("FAIL"): fails += 1
                print(" ", mark, k, "→", v)
        print("  >>> 硬特征数:", fails)
        print()
    if len(samples) > 1:
        print("=" * 8, "跨样本审计", "=" * 8)
        for k, v in cross_audit(samples).items():
            mark = "❌" if v.startswith("FAIL") else "✅"
            print(" ", mark, k, "→", v)

if __name__ == "__main__":
    main()
