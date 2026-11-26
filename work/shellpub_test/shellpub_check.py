#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
河马在线查杀（n.shellpub.com）自动化上传/查询工具

用法:
    python shellpub_check.py <zip文件路径> [等待秒数=90]

流程:
    POST /api/v1/zip (multipart, 字段 userfile)  -> tid
    轮询 GET /api/v1/resultpage?tid=<tid> 直到 stage=Finished
    GET  /zip/tid/<tid>.html -> 解析检出结果（后门/疑似/总数 + 报毒名）

OPSEC: 上传样本会被河马服务器留存并进入其特征库。
       只上传一次性变体，严禁上传核心模板。
"""
import sys, json, time, uuid, mimetypes
from urllib import request, parse, error

BASE = 'https://n.shellpub.com'


def http_req(url, data=None, headers=None, timeout=60):
    req = request.Request(url, data=data, headers=headers or {})
    try:
        resp = request.urlopen(req, timeout=timeout)
        return resp.getcode(), resp.read()
    except error.HTTPError as e:
        return e.code, e.read()


def upload_zip(path):
    boundary = '----spBoundary' + uuid.uuid4().hex[:16]
    fname = path.replace('\\', '/').split('/')[-1]
    ctype = mimetypes.guess_type(path)[0] or 'application/zip'
    with open(path, 'rb') as f:
        content = f.read()
    body = []
    body.append(('--' + boundary).encode())
    body.append(('Content-Disposition: form-data; name="userfile"; filename="' + fname + '"').encode())
    body.append(('Content-Type: ' + ctype).encode())
    body.append(b'')
    body.append(content)
    body.append(('--' + boundary).encode())
    body.append(b'')
    data = b'\r\n'.join(body)
    headers = {
        'Content-Type': 'multipart/form-data; boundary=' + boundary,
        'Content-Length': str(len(data)),
    }
    code, resp = http_req(BASE + '/api/v1/zip', data, headers, 120)
    j = json.loads(resp.decode('utf8', 'ignore'))
    if j.get('code') != 0:
        raise RuntimeError('upload resp: ' + resp.decode('utf8', 'ignore')[:300])
    return j['data']['tid'], j['data'].get('md5', '?')


def poll_result(tid, wait_sec):
    deadline = time.time() + max(wait_sec, 15)
    stage, progress = '', '?'
    while time.time() < deadline:
        time.sleep(5)
        code, resp = http_req(BASE + '/api/v1/resultpage?' + parse.urlencode({'tid': tid}),
                              headers={'Content-Type': 'application/x-www-form-urlencoded'})
        j = json.loads(resp.decode('utf8', 'ignore'))
        if j.get('code') == 0 and j.get('data'):
            stage = j['data'].get('stage', '')
            progress = j['data'].get('progress', '?')
            print('[POLL] stage=%s progress=%s' % (stage, progress))
            if stage in ('Finished', 'Failed'):
                break
    return stage


def fetch_report(tid):
    code, resp = http_req(BASE + '/zip/tid/' + tid + '.html', timeout=60)
    return resp.decode('utf8', 'ignore')


def parse_report(html):
    import re
    m = re.search(r'"counts":\{"bc":(\d+),"ac":(\d+)\}', html)
    counts = (m.group(1), m.group(2)) if m else ('?', '?')
    rows = []
    rm = re.search(r'"results":\[(.*?)\],"engine_version"', html, re.S)
    if rm:
        try:
            for row in json.loads('[' + rm.group(1) + ']'):
                rows.append((row.get('filename', '?'), row.get('type', '?'),
                             row.get('description', '?'), row.get('rule_id', '?'),
                             row.get('judger', '?')))
        except Exception as e:
            rows.append(('PARSE-ERR', str(e), '', '', ''))
    engine = re.search(r'"engine_version":"([^"]*)"', html)
    rulev = re.search(r'"rule_version":"([^"]*)"', html)
    return counts, rows, (engine.group(1) if engine else '?'), (rulev.group(1) if rulev else '?')


def main():
    if len(sys.argv) < 2:
        print('用法: python shellpub_check.py <zip文件> [等待秒数=90]')
        sys.exit(1)
    zip_path = sys.argv[1]
    wait_sec = int(sys.argv[2]) if len(sys.argv) > 2 else 90

    tid, md5v = upload_zip(zip_path)
    print('[UPLOAD] OK tid=%s md5=%s' % (tid, md5v))

    stage = poll_result(tid, wait_sec)
    if stage != 'Finished':
        print('[WARN] 扫描未完成 stage=%s, 稍后手动查: %s/resultpage?tid=%s' % (stage, BASE, tid))
        sys.exit(0)

    html = fetch_report(tid)
    counts, rows, engine, rulev = parse_report(html)
    print('=== 检测报告 ===')
    print('后门/疑似/总数: %s/%s' % counts)
    print('引擎: %s 规则版本: %s' % (engine, rulev))
    for fn, typ, desc, rule, jud in rows:
        print('- %s | %s | %s | rule=%s | judger=%s' % (fn, typ, desc, rule, jud))
    if not rows:
        print('(无检出条目)')
    print('报告页: %s/zip/tid/%s.html' % (BASE, tid))


if __name__ == '__main__':
    main()
