#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""tb_sandbox.py - 微步在线云沙箱（s.threatbook.com 免费版）命令行工具

子命令：
    upload <file>                 上传文件并提交分析，输出 sha256 / task_id
    report <sha256|md5|sha1>      拉取 JSON 报告并保存到本地
    pdf    <sha256|md5|sha1> <out.pdf>   下载 PDF 报告

登录态（上传/私有样本/PDF 需要）：
    --cookie '<浏览器复制的 Cookie 头>'   或环境变量 TB_COOKIE

依赖：requests（仅此一个第三方库）
"""

import argparse
import json
import os
import re
import sys
import time
import warnings
from datetime import datetime, timezone

try:
    # 抑制 requests 对 urllib3/chardet 版本不匹配的导入期警告（不影响功能）
    warnings.filterwarnings("ignore", message=".*urllib3.*")
    warnings.filterwarnings("ignore", message=".*chardet.*")
    import requests
    from requests.exceptions import RequestsDependencyWarning

    warnings.filterwarnings("ignore", category=RequestsDependencyWarning)
except ImportError:  # pragma: no cover
    sys.stderr.write("缺少依赖 requests，请先执行: pip install requests\n")
    raise SystemExit(2)

BASE_URL = "https://s.threatbook.com"
API_BASE = BASE_URL + "/apis"
S_VERSION = "main-b14e4e9"
USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
)
DEFAULT_SANDBOX = "win10_1903_enx64_office2016"
DEFAULT_PACKAGE = "unknown"
DEFAULT_RUN_TIME = 120
DEFAULT_DEPTH = 2

# verbose_msg / 错误码 -> 可读提示
ERROR_HINTS = {
    "NOT_LOGIN": "未登录或登录态已失效，请用 --cookie 或环境变量 TB_COOKIE 提供登录 cookie（见 README）",
    "COOKIE_EMPTY": "cookie 无效或已过期，请重新从浏览器复制",
    "NO_AUTHORITY": "当前账号无该操作权限（免费账号可能不支持 PDF 下载或查看私有样本）",
    "SAMPLE_NOT_FOUND": "样本不存在或尚未入库；若刚上传，请稍后重试",
    "PARAM_ERROR": "参数错误（哈希格式、文件名或请求参数不合法）",
    "SYSTEM_ERROR": "服务端异常，请稍后重试",
    "FREQUENT_OPERATION": "操作过于频繁，请稍后再试",
    "BEYOND_ACCESS_LIMITATION": "超出账号当日提交/访问次数限制",
    "SIZE_LIMIT": "文件超过账号允许的最大大小",
    "IP_BLOCKED": "当前 IP 被封禁",
    "SENSITIVE": "文件名/内容命中敏感词，请改名后重试",
    "PRIVATE_SAMPLE_EXCEED": "当日私有样本隔离次数已用尽",
    "PDF_REPORT_PROCESSING": "PDF 报告生成中",
    "NO_REPORT_FOUND": "未找到报告（样本可能尚未分析完成）",
    "NO_SUBMIT_FILE": "未找到该样本的上传记录（需先成功上传，且使用同一 cookie 会话）",
    "RUN_TIME_EXCEED": "分析时长超出账号权限",
    "CONFIG_MISSING_TOKEN": "上传配置未返回 csrf token",
    "TIMEOUT": "请求超时",
    "NETWORK": "网络请求失败",
    "BAD_JSON": "接口返回的不是合法 JSON",
    "BAD_RESPONSE": "接口返回格式异常",
}

HEX64 = re.compile(r"^[a-fA-F0-9]{64}$")
HEX40 = re.compile(r"^[a-fA-F0-9]{40}$")
HEX32 = re.compile(r"^[a-fA-F0-9]{32}$")


class TBError(Exception):
    """带业务码的接口错误。"""

    def __init__(self, code, message=None, payload=None):
        self.code = str(code)
        self.payload = payload
        self.message = message or ERROR_HINTS.get(self.code) or self.code
        super().__init__(self.message)

    def __str__(self):
        if self.message and self.message != self.code:
            return "%s (%s)" % (self.message, self.code)
        return self.code


def log(msg):
    sys.stderr.write(msg + "\n")
    sys.stderr.flush()


def human_size(n):
    for unit in ("B", "KB", "MB", "GB"):
        if n < 1024 or unit == "GB":
            return "%.1f %s" % (n, unit) if unit != "B" else "%d B" % n
        n /= 1024.0


def get_cookie(args):
    raw = args.cookie or os.environ.get("TB_COOKIE") or ""
    raw = raw.strip()
    if raw.lower().startswith("cookie:"):
        raw = raw.split(":", 1)[1].strip()
    return raw or None


def describe_error(err):
    if isinstance(err, TBError):
        if err.message and err.message != err.code:
            return "%s (code=%s)" % (err.message, err.code)
        return err.code
    return str(err)


class TBClient(object):
    def __init__(self, cookie=None, timeout=30):
        self.timeout = timeout
        self.session = requests.Session()
        self.session.headers.update(
            {
                "User-Agent": USER_AGENT,
                "Accept": "application/json, text/plain, */*",
                "Accept-Language": "zh-CN,zh;q=0.9,en;q=0.8",
                "Referer": BASE_URL + "/",
                "Origin": BASE_URL,
                "S-Version": S_VERSION,
            }
        )
        if cookie:
            self.session.headers["Cookie"] = cookie
        self._csrf = None

    # ---------- 底层请求 ----------
    def _request(self, method, path, params=None, json_body=None, files=None,
                 stream=False, timeout=None):
        url = path if path.startswith(("http://", "https://")) else API_BASE + path
        headers = {}
        if json_body is not None:
            headers["Content-Type"] = "application/json"
        try:
            resp = self.session.request(
                method,
                url,
                params=params,
                json=json_body,
                files=files,
                headers=headers,
                timeout=timeout or self.timeout,
                stream=stream,
            )
        except requests.Timeout:
            raise TBError("TIMEOUT", "请求 %s 超时" % path)
        except requests.RequestException as exc:
            raise TBError("NETWORK", "请求 %s 失败: %s" % (path, exc))

        if resp.status_code != 200:
            detail = ""
            try:
                body = resp.json()
                detail = body.get("message") or body.get("error") or body.get("verbose_msg") or ""
            except ValueError:
                pass
            raise TBError(
                "HTTP_%d" % resp.status_code,
                "HTTP %d %s%s" % (resp.status_code, resp.reason, (" - " + detail) if detail else ""),
            )

        if stream:
            return resp

        try:
            return resp.json()
        except ValueError:
            raise TBError("BAD_JSON", "接口 %s 返回非 JSON 内容" % path)

    def _api(self, method, path, **kwargs):
        """调用接口并校验 response_code，成功返回 data。"""
        payload = self._request(method, path, **kwargs)
        if not isinstance(payload, dict):
            raise TBError("BAD_RESPONSE", "接口 %s 返回格式异常" % path)
        code = payload.get("response_code")
        if code != 0:
            verbose = str(payload.get("verbose_msg") or "UNKNOWN")
            raise TBError(verbose, ERROR_HINTS.get(verbose), payload)
        return payload.get("data")

    # ---------- 账号 / 配置 ----------
    def user_info(self):
        """返回用户信息；未登录返回 None（不抛错，便于探测）。"""
        payload = self._request("GET", "/user/info")
        if not isinstance(payload, dict) or payload.get("response_code") != 0:
            return None
        return payload.get("data")

    def upload_info(self):
        return self._api("GET", "/upload/upload_info") or {}

    def ensure_csrf(self):
        if self._csrf:
            return self._csrf
        payload = self._request("GET", "/upload/config")
        if not isinstance(payload, dict) or payload.get("response_code") != 0:
            raise TBError("CONFIG_MISSING_TOKEN", "获取上传配置失败")
        token = ((payload.get("data") or {}).get("token") or "").strip()
        if not token:
            raise TBError("CONFIG_MISSING_TOKEN", "上传配置未返回 csrf token")
        self._csrf = token
        self.session.headers["csrfToken"] = token
        return token

    # ---------- 查询 ----------
    def search(self, resource):
        return self._api("POST", "/search", json_body={"resource": resource}) or {}

    def sample_status(self, sha256):
        return self._api("GET", "/sample/status/%s" % sha256) or {}

    def sample_summary(self, sha256):
        return self._api("GET", "/sample/summary/%s" % sha256) or {}

    def sample_basic(self, sha256):
        return self._api("GET", "/sample/basic/%s" % sha256) or {}

    def sample_section(self, name, sha256, params=None):
        return self._api("GET", "/sample/%s/%s" % (name, sha256), params=params)

    def sandbox_section(self, name, sha256, sandbox_type, params=None):
        return self._api(
            "GET", "/sample/%s/%s-%s" % (name, sha256, sandbox_type), params=params
        )

    def fstatus(self, sha256):
        return self._api("GET", "/sample/fstatus/%s" % sha256) or {}

    def pdf_status(self, sha256):
        return self._api("GET", "/sample/pdf_status/%s" % sha256) or {}

    # ---------- 上传 ----------
    def submit_file(self, file_path):
        self.ensure_csrf()
        with open(file_path, "rb") as fh:
            files = {
                "file": (
                    os.path.basename(file_path),
                    fh,
                    "application/octet-stream",
                )
            }
            data = self._api("POST", "/upload/submit_file", files=files)
        return data or {}

    def submit_analysis(self, sha256, package, sandbox_type, run_time, depth,
                        private=False, password="", submit_params=None):
        self.ensure_csrf()
        payload = {
            "package": package,
            "submit_tasks": [
                {
                    "run_time": int(run_time),
                    "submit_params": submit_params or {},
                    "user_sandbox_type": sandbox_type,
                    "depth": int(depth),
                }
            ],
            "password": password or "",
            "sha256": sha256,
            "private": bool(private),
        }
        return self._api("POST", "/upload/submit_sha256", json_body=payload)

    # ---------- 下载 ----------
    def download(self, url, out_path, referer=None):
        headers = {}
        if referer:
            headers["Referer"] = referer
        try:
            resp = self.session.get(url, stream=True, timeout=max(self.timeout, 60), headers=headers)
        except requests.Timeout:
            raise TBError("TIMEOUT", "下载 PDF 超时")
        except requests.RequestException as exc:
            raise TBError("NETWORK", "下载 PDF 失败: %s" % exc)

        if resp.status_code != 200:
            raise TBError("HTTP_%d" % resp.status_code, "下载 PDF 返回 HTTP %d" % resp.status_code)

        content_type = resp.headers.get("Content-Type", "")
        if "json" in content_type:
            try:
                body = resp.json()
                code = str(body.get("verbose_msg") or body.get("message") or "BAD_RESPONSE")
                raise TBError(code, ERROR_HINTS.get(code), body)
            except ValueError:
                raise TBError("BAD_RESPONSE", "PDF 下载返回了 JSON 而非 PDF")

        tmp_path = out_path + ".part"
        total = 0
        first = b""
        try:
            with open(tmp_path, "wb") as fh:
                for chunk in resp.iter_content(chunk_size=65536):
                    if not chunk:
                        continue
                    if not first:
                        first = chunk[:8]
                    total += len(chunk)
                    fh.write(chunk)
        except OSError as exc:
            try:
                os.remove(tmp_path)
            except OSError:
                pass
            raise TBError("IO_ERROR", "写入文件失败: %s" % exc)

        if not first.startswith(b"%PDF"):
            try:
                os.remove(tmp_path)
            except OSError:
                pass
            raise TBError("NOT_PDF", "下载内容不是 PDF（缺少 %PDF 头）")
        if total < 1024:
            try:
                os.remove(tmp_path)
            except OSError:
                pass
            raise TBError("PDF_TOO_SMALL", "PDF 只有 %d 字节，疑似未生成完整" % total)
        os.replace(tmp_path, out_path)
        return total


def resolve_hash(client, sample):
    """接受 sha256 / md5 / sha1，统一解析为 sha256。"""
    value = sample.strip()
    if HEX64.match(value):
        return value.lower()
    if HEX40.match(value) or HEX32.match(value):
        info = client.search(value)
        sha = (info.get("resource") or "").strip()
        if HEX64.match(sha):
            return sha.lower()
        raise TBError("SAMPLE_NOT_FOUND", "无法将该哈希解析为 sha256: %s" % value)
    raise TBError(
        "PARAM_ERROR",
        "报告查询以 sha256 为键，请传入 sha256（也支持 md5/sha1 自动解析）。"
        "task_id 仅随上传结果打印，不能直接用于查询。",
    )


PROCESSING_STATES = {"processing", "pending", "waiting", "queueing", "queued"}


def collect_status_entries(status):
    """从 status 响应里收集所有带 status 字段的条目。"""
    entries = []

    def walk(node):
        if isinstance(node, dict):
            if "status" in node and isinstance(node.get("status"), str):
                entries.append(node)
            for value in node.values():
                if isinstance(value, (dict, list)):
                    walk(value)
        elif isinstance(node, list):
            for item in node:
                walk(item)

    walk(status or {})
    return entries


def status_is_finished(status):
    entries = collect_status_entries(status)
    return not any((e.get("status") or "").lower() in PROCESSING_STATES for e in entries)


def summary_is_placeholder(summary):
    if not summary:
        return True
    return not (summary.get("md5") or summary.get("sha1") or summary.get("has_sample"))


def sleep_backoff(delay, deadline):
    remaining = deadline - time.time()
    if remaining <= 0:
        return None
    time.sleep(min(delay, remaining))
    return min(delay * 2.0, 10.0)


def wait_for_status(client, sha256, deadline):
    """轮询 /sample/status 直到无 processing 条目或超时，返回最后一次状态。"""
    delay = 2.0
    last_status = None
    last_error = None
    while True:
        try:
            last_status = client.sample_status(sha256)
            last_error = None
            if status_is_finished(last_status):
                return last_status
        except TBError as exc:
            last_error = exc
            if exc.code in ("NOT_LOGIN", "COOKIE_EMPTY", "NO_AUTHORITY"):
                raise
        if time.time() >= deadline:
            break
        delay = sleep_backoff(delay, deadline) or delay
    if last_status is not None:
        return last_status
    if last_error is not None:
        raise last_error
    raise TBError("TIMEOUT", "等待分析完成超时")


def fetch_summary(client, sha256, deadline):
    """轮询 summary 直至拿到真实数据（非空占位）。"""
    delay = 2.0
    last = None
    last_error = None
    while True:
        try:
            last = client.sample_summary(sha256)
            last_error = None
            if not summary_is_placeholder(last):
                return last
        except TBError as exc:
            last_error = exc
            if exc.code in ("NOT_LOGIN", "COOKIE_EMPTY", "NO_AUTHORITY"):
                raise
        if time.time() >= deadline:
            break
        delay = sleep_backoff(delay, deadline) or delay
    if last is not None and not summary_is_placeholder(last):
        return last
    if last_error is not None:
        raise last_error
    raise TBError("SAMPLE_NOT_FOUND", "未取到样本摘要，样本可能尚未入库或需要登录 cookie")


def build_report(client, sha256, status, summary, full=False, search_info=None):
    report = {
        "sha256": sha256,
        "task_id": (search_info or {}).get("task_id"),
        "fetched_at": datetime.now(timezone.utc).astimezone().isoformat(timespec="seconds"),
        "source": BASE_URL,
        "search": search_info,
        "status": status,
        "summary": summary,
        "sections": {},
    }

    sections = [
        ("basic", lambda: client.sample_basic(sha256)),
        ("multi_engines", lambda: client.sample_section("multi_engines", sha256)),
        ("static", lambda: client.sample_section("static", sha256)),
        ("signatures", lambda: client.sample_section("signatures2", sha256)),
        ("intelligence_count", lambda: client.sample_section("intelligence/count", sha256)),
        ("cs_detection_count", lambda: client.sample_section("cs/detection/count", sha256)),
    ]
    for name, func in sections:
        try:
            report["sections"][name] = {"ok": True, "data": func()}
        except TBError as exc:
            report["sections"][name] = {"ok": False, "error": exc.code, "message": exc.message}

    if full:
        sandboxes = (status or {}).get("sandboxes") or []
        report["sandbox_sections"] = {}
        for box in sandboxes:
            stype = box.get("type")
            if not stype:
                continue
            item = {
                "display": box.get("display"),
                "type": stype,
                "status": box.get("status"),
                "sections": {},
            }
            full_sections = [
                ("process", None),
                ("suggestion", None),
                ("network/count", None),
                ("dropped", {"current_page": 1, "page_items": 10}),
                ("memdump", {"current_page": 1, "page_items": 10}),
                ("network/hosts", {"current_page": 1, "page_items": 10}),
                ("network/http", {"current_page": 1, "page_items": 10}),
                ("network/dns", {"current_page": 1, "page_items": 10}),
            ]
            for name, params in full_sections:
                try:
                    item["sections"][name] = {
                        "ok": True,
                        "data": client.sandbox_section(name, sha256, stype, params=params),
                    }
                except TBError as exc:
                    item["sections"][name] = {
                        "ok": False,
                        "error": exc.code,
                        "message": exc.message,
                    }
            report["sandbox_sections"][stype] = item

    return report


def print_verdict(summary):
    level = summary.get("threat_level") or "unknown"
    score = summary.get("threat_score")
    detection = summary.get("detectionCount")
    engines = summary.get("engineCount")
    family = summary.get("virusFamily") or summary.get("malwareType") or "-"
    print("样本: %s" % (summary.get("file_name") or "-"))
    print("判定: %s  评分: %s  引擎检出: %s/%s" % (level, score, detection, engines))
    print("家族: %s" % family)


def cmd_upload(args):
    cookie = get_cookie(args)
    if not cookie:
        raise TBError(
            "NOT_LOGIN",
            "上传必须登录。请用 --cookie 或环境变量 TB_COOKIE 提供 s.threatbook.com 的登录 cookie（见 README）",
        )

    file_path = os.path.abspath(args.file)
    if not os.path.isfile(file_path):
        raise TBError("PARAM_ERROR", "文件不存在: %s" % file_path)

    size = os.path.getsize(file_path)
    client = TBClient(cookie, timeout=args.timeout)

    info = client.user_info()
    if not info:
        log("[!] 未检测到有效登录态，仍尝试上传（若失败请更新 cookie）")

    upload_info = {}
    try:
        upload_info = client.upload_info()
    except TBError as exc:
        log("[!] 读取上传配置失败: %s" % describe_error(exc))

    limit = (((upload_info.get("submit_sample_size") or {}).get("value")) or 0)
    if limit and size > limit:
        raise TBError(
            "SIZE_LIMIT",
            "文件大小 %s 超过账号上限 %s" % (human_size(size), human_size(limit)),
        )

    print("文件: %s (%s)" % (file_path, human_size(size)))
    log("[*] 获取 csrf token ...")
    log("[*] 上传文件 ...")
    data = client.submit_file(file_path)

    sha256 = (data.get("sha256") or "").lower()
    if not sha256:
        raise TBError("BAD_RESPONSE", "上传接口未返回 sha256")
    print("SHA256: %s" % sha256)

    if args.json_out:
        with open(args.json_out, "w", encoding="utf-8") as fh:
            json.dump({"upload": data}, fh, ensure_ascii=False, indent=2)
        print("上传响应: %s" % os.path.abspath(args.json_out))

    task_id = None
    try:
        task_id = (client.search(sha256) or {}).get("task_id")
    except TBError:
        pass
    if task_id:
        print("TASK_ID: %s" % task_id)
    else:
        print("TASK_ID: - (报告查询以 SHA256 为键)")

    if args.no_submit:
        print("已上传，未提交分析（--no-submit）")
        return 0

    suggest_package = data.get("suggest_package") or {}
    suggest_sandbox = data.get("suggest_sandbox_type") or {}
    if isinstance(suggest_package, str):
        package = suggest_package
    else:
        package = suggest_package.get("package")
    if isinstance(suggest_sandbox, str):
        sandbox = suggest_sandbox
    else:
        sandbox = suggest_sandbox.get("user_sandbox_type")

    package = args.package or package or DEFAULT_PACKAGE
    sandbox = args.sandbox or sandbox or DEFAULT_SANDBOX

    if args.private is None:
        private = bool(data.get("isolation_open"))
    else:
        private = args.private
    if private and data.get("support_private") is False:
        log("[!] 服务端标记该样本不支持隔离，--private 可能被忽略")

    run_time = args.run_time
    if run_time is None:
        analyse_time = upload_info.get("analyse_time") or {}
        run_time = analyse_time.get("default") or DEFAULT_RUN_TIME
    if args.depth < 1 or args.depth > 20:
        raise TBError("PARAM_ERROR", "--depth 需要在 1-20 之间")

    log("[*] 提交分析环境: %s (package=%s, time=%ss, depth=%s, private=%s)"
        % (sandbox, package, run_time, args.depth, private))
    try:
        client.submit_analysis(
            sha256,
            package=package,
            sandbox_type=sandbox,
            run_time=run_time,
            depth=args.depth,
            private=private,
            password=args.password,
        )
    except TBError as exc:
        if exc.code == "NOT_LOGIN":
            raise
        raise
    print("已提交分析: sandbox=%s run_time=%ss depth=%s private=%s"
          % (sandbox, run_time, args.depth, private))
    print("下一步: python tb_sandbox.py report %s" % sha256)
    return 0


def cmd_report(args):
    cookie = get_cookie(args)
    client = TBClient(cookie, timeout=args.timeout)
    sha256 = resolve_hash(client, args.sample)
    if sha256 != args.sample.strip().lower():
        print("解析 SHA256: %s" % sha256)

    deadline = time.time() + max(args.wait, 0)
    status = None
    if args.wait > 0:
        log("[*] 等待分析完成（最长 %d 秒）..." % args.wait)
        status = wait_for_status(client, sha256, deadline)

    summary = fetch_summary(client, sha256, deadline)
    try:
        search_info = client.search(sha256)
    except TBError:
        search_info = None
    report = build_report(client, sha256, status, summary, full=args.full,
                          search_info=search_info)

    output = args.output or ("%s.json" % sha256)
    output = os.path.abspath(output)
    with open(output, "w", encoding="utf-8") as fh:
        json.dump(report, fh, ensure_ascii=False, indent=2)

    print("报告已保存: %s" % output)
    print_verdict(summary)
    return 0


def cmd_pdf(args):
    cookie = get_cookie(args)
    if not cookie:
        raise TBError(
            "NOT_LOGIN",
            "PDF 下载需要登录。请用 --cookie 或环境变量 TB_COOKIE 提供登录 cookie（见 README）",
        )

    client = TBClient(cookie, timeout=args.timeout)
    sha256 = resolve_hash(client, args.sample)

    try:
        fstatus = client.fstatus(sha256)
        pdf_info = fstatus.get("pdf") or {}
        if pdf_info and pdf_info.get("enable") is False:
            raise TBError("NO_AUTHORITY", pdf_info.get("tip") or "当前账号无下载 PDF 权限")
    except TBError as exc:
        if exc.code == "NO_AUTHORITY":
            raise
        log("[!] 权限预检失败（继续尝试）: %s" % describe_error(exc))

    deadline = time.time() + max(args.wait, 0)
    delay = 2.0
    pdf_url = None
    last_error = None
    log("[*] 请求生成 PDF（最长等待 %d 秒）..." % args.wait)
    while True:
        try:
            data = client.pdf_status(sha256)
            pdf_url = data.get("pdfurl") or data.get("pdf_url")
            if pdf_url:
                break
            last_error = TBError("PDF_REPORT_PROCESSING", "PDF 报告生成中")
        except TBError as exc:
            last_error = exc
            if exc.code in ("NOT_LOGIN", "COOKIE_EMPTY", "NO_AUTHORITY"):
                raise
            if exc.code not in ("PDF_REPORT_PROCESSING", "NO_REPORT_FOUND", "SYSTEM_ERROR"):
                raise
        if time.time() >= deadline:
            break
        delay = sleep_backoff(delay, deadline) or delay

    if not pdf_url:
        if last_error is not None:
            raise last_error
        raise TBError("TIMEOUT", "等待 PDF 生成超时")

    log("[*] 下载 PDF: %s" % pdf_url)
    out_path = os.path.abspath(args.output)
    out_dir = os.path.dirname(out_path)
    if out_dir and not os.path.isdir(out_dir):
        os.makedirs(out_dir, exist_ok=True)
    size = client.download(
        pdf_url,
        out_path,
        referer="%s/report/file/%s" % (BASE_URL, sha256),
    )
    print("PDF 已保存: %s (%s)" % (out_path, human_size(size)))
    return 0


def build_parser():
    parser = argparse.ArgumentParser(
        prog="tb_sandbox.py",
        description="微步在线云沙箱（s.threatbook.com 免费版）CLI：上传样本 / 拉取 JSON 报告 / 下载 PDF",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""示例:
  python tb_sandbox.py upload test_sample.txt
  python tb_sandbox.py report 5891b5b5...            # 保存为 <sha256>.json
  python tb_sandbox.py report 5891b5b5... -o out.json --full
  python tb_sandbox.py pdf 5891b5b5... out.pdf

登录 cookie（上传/私有样本/PDF 需要）:
  export TB_COOKIE='<浏览器 Cookie 头>'   或   --cookie '<Cookie 头>'
  不要把 cookie 写进脚本或提交到任何地方。
""",
    )
    sub = parser.add_subparsers(dest="command", required=True)

    up = sub.add_parser("upload", help="上传文件并提交分析")
    up.add_argument("file", help="要上传的本地文件")
    up.add_argument("--cookie", help="登录 cookie（默认读环境变量 TB_COOKIE）")
    up.add_argument("--sandbox", help="分析环境 user_sandbox_type，默认用服务端建议值")
    up.add_argument("--package", help="文件类型 package（如 exe/doc/php/unknown），默认用建议值")
    up.add_argument("--run-time", type=int, dest="run_time", help="分析时长（秒），默认服务端建议值")
    up.add_argument("--depth", type=int, default=DEFAULT_DEPTH, help="解压层数 1-20，默认 2")
    up.add_argument("--private", dest="private", action="store_true", default=None,
                    help="作为私有(隔离)样本提交；默认跟随服务端 isolation_open")
    up.add_argument("--public", dest="private", action="store_false",
                    help="强制作为公开样本提交")
    up.add_argument("--password", default="", help="压缩包密码")
    up.add_argument("--no-submit", action="store_true", help="只上传，不提交分析")
    up.add_argument("--json", dest="json_out", help="把上传接口响应另存为 JSON")
    up.add_argument("--timeout", type=int, default=60, help="单次请求超时秒数，默认 60")

    rep = sub.add_parser("report", help="拉取 JSON 报告")
    rep.add_argument("sample", help="sha256（也支持 md5/sha1 自动解析）")
    rep.add_argument("-o", "--output", help="输出文件，默认 <sha256>.json")
    rep.add_argument("--cookie", help="登录 cookie（默认读环境变量 TB_COOKIE）")
    rep.add_argument("--wait", type=int, default=180, help="等待分析完成的最长秒数，默认 180")
    rep.add_argument("--full", action="store_true", help="额外抓取每个沙箱的进程/网络/释放文件等片段")
    rep.add_argument("--timeout", type=int, default=30, help="单次请求超时秒数，默认 30")

    pdf = sub.add_parser("pdf", help="下载 PDF 报告")
    pdf.add_argument("sample", help="sha256（也支持 md5/sha1 自动解析）")
    pdf.add_argument("output", help="本地保存路径，如 out.pdf")
    pdf.add_argument("--cookie", help="登录 cookie（默认读环境变量 TB_COOKIE）")
    pdf.add_argument("--wait", type=int, default=180, help="等待 PDF 生成的最长秒数，默认 180")
    pdf.add_argument("--timeout", type=int, default=60, help="单次请求超时秒数，默认 60")

    return parser


def main(argv=None):
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace", line_buffering=True)
        sys.stderr.reconfigure(encoding="utf-8", errors="replace", line_buffering=True)
    except AttributeError:
        pass

    parser = build_parser()
    args = parser.parse_args(argv)

    try:
        if args.command == "upload":
            return cmd_upload(args)
        if args.command == "report":
            return cmd_report(args)
        if args.command == "pdf":
            return cmd_pdf(args)
        parser.error("未知命令: %s" % args.command)
    except TBError as exc:
        log("[错误] %s" % describe_error(exc))
        return 1
    except KeyboardInterrupt:
        log("[!] 已中断")
        return 130


if __name__ == "__main__":
    sys.exit(main())
