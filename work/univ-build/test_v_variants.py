# -*- coding: utf-8 -*-
"""glm-5v-turbo 视觉参数变体测试"""
import json, base64, urllib.request

cfg = json.load(open(r'C:/Users/len/.zcode/v2/provider_config.json', encoding='utf-8'))
key = [r for r in cfg['config']['providerConfigRules']['providerRules'] if r['providerId'] == 'wb-proxy'][0]['config']['access']['apiKey']

px = base64.b64decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==')
b64 = base64.b64encode(px).decode()
URL = 'http://127.0.0.1:8788/v1/chat/completions'

def test(model, extra, with_image=True):
    content = ([{"type": "image_url", "image_url": {"url": "data:image/png;base64," + b64}},
                {"type": "text", "text": "图中是什么颜色？只答颜色名"}] if with_image else "只回复OK")
    body = {"model": model, "max_tokens": 40, "messages": [{"role": "user", "content": content}]}
    body.update(extra)
    req = urllib.request.Request(URL, data=json.dumps(body).encode(),
                                 headers={"Content-Type": "application/json", "Authorization": "Bearer " + key})
    tag = model + '+' + ','.join(extra.keys()) if extra else model
    try:
        d = json.loads(urllib.request.urlopen(req, timeout=120).read())
        print('OK  ', tag, '->', repr(str(d['choices'][0]['message']['content'])[:60]))
        return True
    except Exception as e:
        m2 = ''
        if hasattr(e, 'read'):
            try: m2 = e.read().decode()[:160]
            except Exception: pass
        print('FAIL', tag, '->', m2 or str(e)[:60])
        return False

test('glm-5v-turbo', {"reasoning_effort": "none"})
test('glm-5v-turbo', {"reasoning_effort": "low"})
test('glm-5.3', {}, True)
