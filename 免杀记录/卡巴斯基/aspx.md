# 卡巴斯基 — ASPX 免杀实测报告

> 状态：**⏳ 未测试**

## ⚠️ OPSEC

KSN 云上报问题见 [php.md](php.md) 头部。

## 1. 测试环境（规划）

- 虚机：IIS（.NET Framework 4.x）+ 卡巴斯基
- 样本：ASPX Tab 反射版（卡巴引擎强，直接上对抗性最高的配置）+ 直调版作对照

## 2. 测试步骤

1. 落盘观察 → 扫描 → 记录报毒名（参考 HEUR:Trojan.MSIL.*）
2. 冰蝎连接（脚本类型 aspx）→ 功能验证
3. w3wp 内 Assembly.Load 行为检测观察

## 3. 实测记录（回填区）

| 项目 | 结果 | 备注 |
|---|---|---|
| sample 落盘存活 | | |
| 扫描报毒名 | | |
| 冰蝎连接 | | |
| Assembly.Load 行为检测 | | |

## 4. 特性备忘

- 卡巴对 .NET 内存加载（Assembly.Load 无落盘）的检测依赖行为引擎，静态层可能反而松
- 若直调版被杀而反射版存活 → 反射方向加码；若两者都死 → 上 AMSI 绕过（C# payload 内 amsiInitFailed patch）——属生成器后续版本课题
