# -*- coding: utf-8 -*-
# D 盾 webshell 查杀工具（官方 CLI 模式封装）
# 来源: https://www.d99net.net/News.asp?id=134 （命令行查杀命令）
# 用法: python dshield_check.py <扫描目录> [--dshield <D_Safe_Manage.exe 路径>] [--script-only]
# CLI: D_Safe_Manage.exe /s <目录> /l <日志> /o [/script]；结果行 >|评分|路径|判定名
import argparse
import os
import re
import subprocess
import sys
import time

DEFAULT_DSHIELD = r"D:\冰蝎二开\downloads\dshield\app\D_Safe_Manage.exe"
LOG_NAME = "dshield_scan_log.txt"


def smart_read(path):
    with open(path, "rb") as f:
        raw = f.read()
    for enc in ("utf-8", "gbk"):
        try:
            return raw.decode(enc)
        except UnicodeDecodeError:
            continue
    return raw.decode("utf-8", errors="ignore")


def run_scan(scan_dir, dshield_exe, script_only, timeout):
    scan_dir = os.path.abspath(scan_dir)
    if not os.path.isdir(scan_dir):
        print("[ERR] 扫描目录不存在: %s" % scan_dir)
        sys.exit(1)
    if not os.path.isfile(dshield_exe):
        print("[ERR] 未找到 D 盾主程序: %s" % dshield_exe)
        print("      官网下载: http://www.d99net.net/ (d_safe_*.zip)，解压后 --dshield 指定")
        sys.exit(1)
    log_path = os.path.join(os.path.dirname(os.path.abspath(dshield_exe)), LOG_NAME)
    if os.path.exists(log_path):
        os.remove(log_path)
    cmd = [dshield_exe, "/s", scan_dir, "/l", log_path, "/o"]
    if script_only:
        cmd.append("/script")
    print("[SCAN] %s" % " ".join('"%s"' % c if " " in c else c for c in cmd))
    proc = subprocess.Popen(cmd, cwd=os.path.dirname(dshield_exe),
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    deadline = time.time() + timeout
    done = False
    while time.time() < deadline:
        if proc.poll() is not None:
            done = True
            break
        if os.path.exists(log_path):
            try:
                with open(log_path, "rb") as f:
                    if "扫描结束".encode("utf-8") in f.read() or "扫描结束".encode("gbk") in f.read():
                        done = True
                        break
            except OSError:
                pass
        time.sleep(2)
    if proc.poll() is None:
        proc.kill()
        print("[WARN] 超时强杀（%ds），用已有日志的部分结果" % timeout)
    elif not done:
        print("[INFO] 进程已退出")
    if not os.path.exists(log_path):
        print("[ERR] 未产生扫描日志 %s" % log_path)
        sys.exit(1)
    return log_path


def parse_log(text):
    hits = []
    summary = ""
    m = re.search(r"#扫描结束[_\s]*([0-9\-: ]+)。?\s*扫描文件[:：](\d+)\s*可疑[:：](\d+)", text)
    if m:
        summary = "扫描文件:%s 可疑:%s" % (m.group(2), m.group(3))
    for line in text.splitlines():
        line = line.strip()
        m2 = re.match(r"^>\|(\d+)\|(.+?)\|(.+)$", line)
        if m2:
            hits.append({"score": int(m2.group(1)), "file": m2.group(2).strip(), "verdict": m2.group(3).strip()})
    return hits, summary


def main():
    ap = argparse.ArgumentParser(description="D 盾 webshell 查杀（官方 CLI 封装）")
    ap.add_argument("scan_dir", help="待扫描目录")
    ap.add_argument("--dshield", default=DEFAULT_DSHIELD, help="D_Safe_Manage.exe 路径")
    ap.add_argument("--script-only", action="store_true", help="只扫脚本文件（/script）")
    ap.add_argument("--timeout", type=int, default=600, help="超时秒数")
    args = ap.parse_args()

    log_path = run_scan(args.scan_dir, args.dshield, args.script_only, args.timeout)
    text = smart_read(log_path)
    hits, summary = parse_log(text)
    print("=== D 盾扫描结果 ===")
    if summary:
        print("统计: " + summary)
    if hits:
        for h in sorted(hits, key=lambda x: -x["score"]):
            print("- [分=%d] %s | %s" % (h["score"], h["verdict"], h["file"]))
    else:
        print("(无可疑条目)")
    print("日志: %s" % log_path)


if __name__ == "__main__":
    main()
