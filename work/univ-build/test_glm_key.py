# -*- coding: utf-8 -*-
"""测试 BigModel coding-plan key 是否可用 glm-4.6v 视觉模型"""
import json, base64, urllib.request

cfg = json.load(open(r'C:/Users/len/.zcode/v2/provider_config.json', encoding='utf-8'))
rules = cfg['config']['providerConfigRules']['providerRules']
key = None
for r in rules:
    if r['providerId'] == 'bigmodel-api':
        key = r['config']['access']['apiKey']
print('KEY-FOUND' if key else 'NO-KEY')

# 1x1 红色像素 PNG
px = base64.b64decode(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='
)
b64 = base64.b64encode(px).decode()

def test(url, model, with_image):
    body = {
        "model": model,
        "messages": [{
            "role": "user",
            "content": ([{"type": "image_url", "image_url": {"url": "data:image/png;base64," + b64}},
                         {"type": "text", "text": "图里是什么颜色？只答颜色"}] if with_image
                        else "回复OK两个字母"),
        }],
        "max_tokens": 20,
    }
    req = urllib.request.Request(url, data=json.dumps(body).encode(),
                                 headers={"Content-Type": "application/json", "Authorization": "Bearer " + key})
    try:
        r = urllib.request.urlopen(req, timeout=40)
        d = json.loads(r.read())
        txt = d.get('choices', [{}])[0].get('message', {}).get('content', '')
        print('OK  ', url.split('.cn')[1], model, '->', repr(txt[:40]))
    except Exception as e:
        msg = ''
        if hasattr(e, 'read'):
            try: msg = e.read().decode()[:120]
            except Exception: pass
        print('FAIL', url.split('.cn')[1], model, '->', str(e)[:60], msg)

test('https://open.bigmodel.cn/api/paas/v4/chat/completions', 'glm-4.6v', True)
test('https://open.bigmodel.cn/api/coding/paas/v4/chat/completions', 'glm-4.6v', True)
test('https://open.bigmodel.cn/api/coding/paas/v4/chat/completions', 'glm-5.3-flash', False)
