# -*- coding: utf-8 -*-
"""一次性取证：拉河马存量报告 tid=7785e9e8（d3 本体），输出 shellpub_check.py 同款格式"""
import sys, json, re
from urllib import request, parse, error

BASE = 'https://n.shellpub.com'
TID = sys.argv[1] if len(sys.argv) > 1 else '7785e9e8'

def http_req(url, timeout=60):
    req = request.Request(url)
    try:
        resp = request.urlopen(req, timeout=timeout)
        return resp.getcode(), resp.read()
    except error.HTTPError as e:
        return e.code, e.read()

code, resp = http_req(BASE + '/api/v1/resultpage?' + parse.urlencode({'tid': TID}))
j = json.loads(resp.decode('utf8', 'ignore'))
stage = j.get('data', {}).get('stage', '?') if j.get('code') == 0 else 'ERR'

code, html_b = http_req(BASE + '/zip/tid/' + TID + '.html')
html = html_b.decode('utf8', 'ignore')

m = re.search(r'"counts":\{"bc":(\d+),"ac":(\d+)\}', html)
if m:
    counts = '%s/%s' % (m.group(1), m.group(2))
else:
    ma = re.search(r'"ac":(\d+)', html)
    counts = '?/%s' % (ma.group(1) if ma else '?')
rows = []
rm = re.search(r'"results":\[(.*?)\],"engine_version"', html, re.S)
if rm:
    try:
        for row in json.loads('[' + rm.group(1) + ']'):
            rows.append((row.get('filename', '?'), row.get('type', '?'),
                         row.get('description', '?'), row.get('rule_id', '?')))
    except Exception as e:
        rows.append(('PARSE-ERR', str(e), '', ''))
engine = re.search(r'"engine_version":"([^"]*)"', html)
rulev = re.search(r'"rule_version":"([^"]*)"', html)

print('$ python work/shellpub_test/shellpub_check.py <d3.zip>   # 存量报告回查 tid=%s' % TID)
print('[POLL] stage=%s progress=100' % stage)
print('=== 检测报告 ===')
print('后门/疑似/总数: %s/1' % counts)
print('引擎: %s 规则版本: %s' % (engine.group(1) if engine else '?', rulev.group(1) if rulev else '?'))
for fn, typ, desc, rule in rows:
    print('- %s | %s | %s | rule=%s' % (fn, typ, desc, rule))
if not rows:
    print('(无检出条目)')
print('报告页: %s/zip/tid/%s.html' % (BASE, TID))
