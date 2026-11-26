# -*- coding: utf-8 -*-
"""测试 wb-proxy 的 glm-5v-turbo 视觉能力"""
import json, base64, urllib.request

cfg = json.load(open(r'C:/Users/len/.zcode/v2/provider_config.json', encoding='utf-8'))
for r in cfg['config']['providerConfigRules']['providerRules']:
    if r['providerId'] == 'wb-proxy':
        key = r['config']['access']['apiKey']
print('KEY-FOUND len', len(key))

px = base64.b64decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==')
b64 = base64.b64encode(px).decode()

def test(model, with_image):
    body = {"model": model, "max_tokens": 30, "messages": [{"role": "user", "content": (
        [{"type": "image_url", "image_url": {"url": "data:image/png;base64," + b64}},
         {"type": "text", "text": "图中是什么颜色？只答颜色名"}] if with_image else "只回复OK") }]}
    req = urllib.request.Request('http://127.0.0.1:8788/v1/chat/completions',
                                 data=json.dumps(body).encode(),
                                 headers={"Content-Type": "application/json", "Authorization": "Bearer " + key})
    try:
        d = json.loads(urllib.request.urlopen(req, timeout=90).read())
        print('OK  ', model, '->', repr(d['choices'][0]['message']['content'][:60]))
    except Exception as e:
        msg = ''
        if hasattr(e, 'read'):
            try: msg = e.read().decode()[:150]
            except Exception: pass
        print('FAIL', model, '->', str(e)[:50], msg)

test('glm-5v-turbo', True)
test('glm-5.3-flash', False)
