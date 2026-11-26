# -*- coding: utf-8 -*-
"""模拟 UFO HostAgent 调用：看 glm-5.3 原始输出格式 / flash 是否支持视觉"""
import json, base64, yaml, sys
import openai

cfg = yaml.safe_load(open(r'D:/desk/tools/UFO/config/ufo/agents.yaml', encoding='utf-8'))
h = cfg['HOST_AGENT']
cli = openai.OpenAI(api_key=h['API_KEY'], base_url='http://127.0.0.1:8788/v1')

shot = open(r'D:/desk/tools/UFO/logs/smoke2/action_step0.png', 'rb').read()
b64 = base64.b64encode(shot).decode()

HOST_SYS = open(r'D:/desk/tools/UFO/ufo/prompts/share/base/host_agent.yaml', encoding='utf-8').read()

model = sys.argv[1] if len(sys.argv) > 1 else 'glm-5.3'
msgs = [
    {'role': 'system', 'content': HOST_SYS[:6000]},
    {'role': 'user', 'content': [
        {'type': 'image_url', 'image_url': {'url': 'data:image/png;base64,' + b64}},
        {'type': 'text', 'text': 'Request: 打开 Windows 记事本应用，在记事本中输入文本 UFO-OK\nPlease respond in the required JSON format.'},
    ]},
]
r = cli.chat.completions.create(model=model, max_tokens=1500, messages=msgs)
c = r.choices[0].message
out = c.content or ''
print('MODEL=', model, 'finish=', r.choices[0].finish_reason, 'len=', len(out))
print('HEAD-300:', out[:300].replace('\n', '\\n'))
print('TAIL-200:', out[-200:].replace('\n', '\\n'))
if getattr(c, 'reasoning_content', None):
    print('REASONING len=', len(c.reasoning_content))
