# 360安全卫士 — CSharp(.ashx) 免杀实测报告

> 测试日期：2026-11-15　|　结论：**静态免杀 ✅ / ⏳ IIS 运行时功能实测待做**

## 1. 测试环境

同 [php.md](php.md) 第 1 节。本机无 IIS，运行时功能未实测，结论限于 360 实时防护落盘查杀层。

## 2. 样本清单

| 文件 | 配置 | 360 实时防护结果 |
|---|---|---|
| sample10_ashx_default.ashx | IHttpHandler 通用处理程序，处理类名随机化 | ✅ 存活 |

## 3. 说明

- **协议与 ASPX 同源**：RijndaelManaged CBC（IV=密钥）、二进制请求体、`Session[0]` 取密钥、`Assembly.Load().CreateInstance("U").Equals(ctx)`
- 差异点：无 aspx 页面模型，改为实现 `IHttpHandler` + `IRequiresSessionState` 的独立类，`ProcessRequest(HttpContext ctx)` 内完成解密加载；`webhandler` 指令中的 class 名与实际类名同步随机化
- 变形选项与 ASPX Tab 一致（执行方式 / 密钥隐藏 / 变量随机 / 垃圾方法）
- 垃圾方法直接放处理类体内（ashx 是纯类文件，无需 script 块）

## 4. 语法级验证

ashx 首行指令剥离后即为纯 C# 类文件，`csc.exe /r:System.Web.dll` 编译通过（0 error）。

## 5. 使用场景

ASPX 被拦/被删时的替代落点：部分站点禁用 aspx 但放行 ashx；或需要无页面模型的处理程序挂载。连接方式与 ASPX 相同（脚本类型选 aspx——冰蝎按协议通讯，载体文件后缀不影响客户端解析）。

## 6. 遗留与下一步

- [ ] IIS 环境下 ashx 运行时功能实测
- [ ] 对比测试：同站点 aspx 与 ashx 的 360 反应差异（确认 ashx 是否更隐蔽）

## 8. A 线五引擎验证 — 360 层（CSharp/ashx）✅（2026-11-19）

变体 `b_round2_pure.ashx`（纯 C# AES-128-CBC IV=key PKCS7 解密 + Assembly.Load wire 执行器，s10 协议等价，D盾 0 / 河马 0/0/1 同文件闭环）：

- [x] **D 盾 0 条目 ✅**——证据：D盾/dshield.md §6 + 台账（消融 12 件定位签名=RijndaelManaged→Assembly.Load 组合数据流）
- [x] **河马在线未检出 ✅**（0/0/1，rule v27，tid=a0de65b1）
- [x] **360 实时防护落盘存活 ✅**（隔离先行 OUT53=False——本 boot route.exe 被 360 拦杀，Remove-NetRoute PS 原生通道成功；65s+ 存活，MD5 F008616CCC68E067462E91663347F7EC 宿主/虚机一致）
- [x] **协议连通 ✅**：aspx_pong.php PongHr.dll → resp='PONG_HR'（客户端 grep 串 PONG_ASPX 与该载荷回显不符，判读以响应为准——工具已记）
- [x] **webshell 建号 ✅ 成功标准达成**：DirectoryServices 建 **t_360ashx2** 入 Administrators（AddUserA2.dll 载荷，结果文件 aspx_a2_result.txt=USER-CREATED GROUP-ADDED）+ 独立验证 Get-LocalGroupMember 含 `DESKTOP-EJU536H\t_360ashx2 [Local]`——证据：q33

## 9. ASPX 命令壳 d3（命令执行口径）@ 360 ✅（2026-11-19）

变体 `d3_ashx_strong.ashx`（纯 C# AES-128-CBC IV=key + BinaryRead + 反射装配 System.Diagnostics.Process（类名/属性名/程序集强名全拆拼）+ base64 回显）：

- D 盾 0 条目 / 河马 0/0/1（tid=7785e9e8）同文件闭环
- **360 落盘存活**（MD5 CD5EAD13... 未变）+ **IIS 冒烟 PASS**：whoami→`nt authority\system`（应用池 LocalSystem）；dir 二次命令通
- 引擎雷区地图（C# 侧）：d1 直写 ProcessStartInfo/Process.Start 字面 → D 盾 2 分「执行」+ 河马 BLACK `Webshell_aspx_Backdoor`；反射装配拆拼 → 双 0（d2）；**关键坑：`Type.GetType("..., System")` 简单名在 .NET 4.8 fusion 返回 null（宿主 csc 实测），必须完整强名 `Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089`（同样拆拼）**→ d3 全通
