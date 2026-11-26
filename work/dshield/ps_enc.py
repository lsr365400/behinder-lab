# -*- coding: utf-8 -*-
# PowerShell -> EncodedCommand 辅助：读入 PS 脚本文件，输出 UTF-16LE base64
import base64, sys

path = sys.argv[1]
with open(path, "r", encoding="utf-8") as f:
    ps = f.read()
print(base64.b64encode(ps.encode("utf-16-le")).decode())
