# -*- coding: utf-8 -*-
# 第三轮：验证 putValue→setAttribute 变换的泛化性（全新文件，非历史样本重传）
import os

OUT = r"D:\冰蝎二开\downloads\ablation"

# F1: s11 全反射 + setAttribute + 变量重命名（字节级新文件）
src11 = open(r"D:\冰蝎二开\downloads\fresh\sample11_jsp_fullreflect.jsp", encoding="utf-8").read()
f1 = src11.replace('session.putValue("u",uzz0vc9y);', 'session.setAttribute("u",uzz0vc9y);')
f1 = f1.replace("uzz0vc9y", "r7qk2mwe").replace("lhklq3nmi", "b4t9xsdw").replace("guqeeqxp", "y3nv8kqc")
f1 = f1.replace("z1cy7u64k", "e5ph2rta").replace("vcu6xj0", "k8wd3mnf").replace("z5h2qcpmo", "q2ec7byh")
f1 = f1.replace("mroqj0", "t6aj9xls").replace("p1m11", "w9kf2ndu").replace("dnwbc18j", "h4sq7zcm")
f1 = f1.replace("cy99z", "d3rn6vxb").replace("sjtmi1", "g7tw2pya").replace("mesy9", "j5cz8kqf")
f1 = f1.replace("yyo9k47gb", "m2xf6tqh")

# F2: s5 非反射模板 + setAttribute
src5 = open(r"D:\冰蝎二开\downloads\fresh\sample5_jsp_default.jsp", encoding="utf-8").read()
f2 = src5.replace('session.putValue("u",wtn87);', 'session.setAttribute("u",wtn87);')

for name, code in [("F1_reflect_setattr.jsp", f1), ("F2_plain_setattr.jsp", f2)]:
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        f.write(code)
    print("OK", name, len(code))
