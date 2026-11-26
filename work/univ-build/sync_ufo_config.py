# -*- coding: utf-8 -*-
"""UFO <- ZCode 配置桥接：从 provider_config.json 动态生成 UFO agents.yaml
   跟随 wb-proxy 通道（与 ZCode 当前对话同一 key/同一端点）。
   用法: python sync_ufo_config.py [模型名]   # 默认 glm-5.3（视觉）
"""
import json, sys, re

UFO_CFG = r'D:/desk/tools/UFO/config/ufo/agents.yaml.template'
UFO_OUT = r'D:/desk/tools/UFO/config/ufo/agents.yaml'
ZCODE = r'C:/Users/len/.zcode/v2/provider_config.json'

model = sys.argv[1] if len(sys.argv) > 1 else 'glm-5.3'

cfg = json.load(open(ZCODE, encoding='utf-8'))
rule = [r for r in cfg['config']['providerConfigRules']['providerRules'] if r['providerId'] == 'wb-proxy'][0]
key = rule['config']['access']['apiKey']
base = rule['config']['api']['baseUrl'].rstrip('/')  # http://127.0.0.1:8788/v1
# UFO 把 API_BASE 直接当 openai base_url（自己拼 /chat/completions），必须去掉尾缀
base = base.replace('/chat/completions', '')
print('BRIDGE base=', base, 'model=', model, 'key-len=', len(key))

tpl = open(UFO_CFG, encoding='utf-8').read()
# UFO 把 API_BASE 直接当 openai base_url（自己拼 /chat/completions）——替换值不带尾缀
out = re.sub(r'API_BASE:\s*"https://api\.openai\.com/v1/chat/completions"',
             'API_BASE: "%s"' % base, tpl)
out = re.sub(r'API_KEY:\s*"sk-YOUR_KEY_HERE"', 'API_KEY: "%s"' % key, out)
out = re.sub(r'API_MODEL:\s*"gpt-4o"', 'API_MODEL: "%s"' % model, out)
out = re.sub(r'API_MODEL:\s*"gpt-4-vision-preview"', 'API_MODEL: "%s"' % model, out)
# REASONING_MODEL 统一 False（glm-5.3 走 chat content）
out = re.sub(r'REASONING_MODEL:\s*True', 'REASONING_MODEL: False', out)
assert out != tpl, '模板替换未命中——字段格式变了？'
open(UFO_OUT, 'w', encoding='utf-8').write(out)
print('WROTE', UFO_OUT, len(out), 'bytes')
# 校验替换覆盖数
print('BASE-COUNT', out.count(base + '/chat/completions'), 'MODEL-COUNT', out.count('"%s"' % model))
