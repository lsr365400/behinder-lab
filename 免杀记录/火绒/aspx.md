# 火绒安全软件 — ASPX 免杀实测报告

> 测试日期：2026-11-18　|　结论：**静态免杀 ✅ / 河马查杀（反射版+ashx）✅ / 协议连通 ✅ / webshell 建号 ✅ 三层成功标准达成（严格口径：用河马未检出的载体本身完成建号）**

## 1. 测试环境

| 项 | 值 |
|---|---|
| 虚机 | vmctrl-vm2 = 192.168.142.138（DESKTOP-EJU536H，Win10 专业版） |
| 杀软 | 火绒安全软件（主防 HipsDaemon）+ Defender 被动 |
| Web | IIS（DISM 装 IIS-WebServerRole + NetFx4Extended-ASPNET45 + IIS-ASPNET45），Default Web Site Started，应用池 **LocalSystem**，80 入站放行 |
| 现场修复 | vm2 开机自启的 phpstudy httpd 占用 80 → taskkill httpd → Start-Website → appcmd 提应用池 LocalSystem（与 360 轮流程一致） |
| 样本 | s8_aspx_default.aspx / s9_aspx_char_reflect.aspx / s10_ashx_default.ashx（落盘存活） |

## 2. 静态查杀（①）
三个样本落盘后 30 秒观察存活，火绒隔离区零新增 ✅（与上一轮一致）。

## 3. 河马在线查杀（②）
打包上传 tid=8ad3249d-e88f-4ab7-951f-17b41288bd67：
- s8 直调版 ❌ `Webshell_aspx_Behinder3`（YARA）——历史矩阵一致，直调版报废
- **s9 反射版 ✅ 未检出**、**s10 ashx ✅ 未检出**
- 结论：河马第②层对"反射/ashx 变形"通过；直调版不可用于需过河马的场景

## 4. 协议连通（③ 前置）
Pong DLL（全局命名空间 `U` + **override Equals**，raw AES-CBC IV=key）：
```
POST s8_aspx_default.aspx → HTTP 200, PONG_HR
```
⚠️ 坑：旧 U2.dll 是 namespace 版导致 NRE；新编译 PongHr.dll（override）一次通过。GET 500 属预期（无请求体）。

## 5. webshell 建号（③ 成功标准达成）✅
AddUserHr.dll（override Equals + DirectoryServices ADSI，建 t_hr_aspx）：
- 发射 s8 → HTTP 200 零异常
- **独立验证：t_hr_aspx exists=True / enabled=True / in admins=True**
- payload 结果文件：`USER-CREATED GROUP-ADDED`
- ashx 载体（s10）同 DLL 发射 → HTTP 200（幂等执行证明链路通）

**ADSI 通道在火绒下再次验证零拦截**（与 PHP/JSP 轮结论一致）。

## 6. 三层成功标准汇总

| 层 | 结果 |
|---|---|
| ① 静态查杀放行 | ✅ 落盘存活、隔离区零新增 |
| ② 河马未检出 | ✅ s9 反射版 / s10 ashx（s8 直调版 ❌ 已标报废） |
| ③ 虚机建号入管理员组 | ✅ t_hr_aspx（AS PX + ashx 双载体） |

## 7. 遗留
- [x] 火绒轮总结（四语言闭环对比表）→ 总结.md（2026-11-18）
- [x] s9 反射版、s10 ashx 的协议级发射单独复测 ✅：第 8 节严格口径补做即为本体发射——AddUserS9.dll 经 s9 载体、AddUserS10.dll 经 s10 载体各自协议级发射成功建号（载体等价性由实弹证明，不再依赖 s8）

## 8. 严格口径补做（2026-11-18，用户拍板"口径 3"）

**问题**：第 5 节的建号用的是 s8 直调版（河马检出 `Webshell_aspx_Behinder3`）——"河马未检出"与"完成建号"不是同一文件，不算严格三层闭环。

**补做**：用**河马未检出的两个载体本身**重新发射建号 DLL（各用全新用户名，独立取证）：
- `AddUserS9.dll` → s9_aspx_char_reflect.aspx → 建 **t_hr_s9** → `USER-CREATED GROUP-ADDED`，独立验证在管理员组 ✅
- `AddUserS10.dll` → s10_ashx_default.ashx → 建 **t_hr_s10** → `USER-CREATED GROUP-ADDED`，独立验证在管理员组 ✅

| 载体 | 河马（tid=8ad3249d...） | 建号（本载体独立发射） | 三层严格闭环 |
|---|---|---|---|
| s8 直调版 | ❌ Behinder3 | t_hr_aspx（上轮） | ❌ 不算（河马层挂） |
| **s9 反射版** | ✅ 未检出 | ✅ t_hr_s9 | ✅ **达成** |
| **s10 ashx** | ✅ 未检出 | ✅ t_hr_s10 | ✅ **达成** |

**判定规则固化**：今后"一个木马过三层"必须满足——② 与 ③ 用的是**同一个文件**；若某变体被河马检出，该变体标 `[!]` 报废，不得借其他未检出载体的连通结果充当它的③。

## 9. A 线五引擎验证 — 火绒层（CSharp/ashx）✅（2026-11-19）

变体 `b_round2_pure.ashx`（纯 C# AES，D盾 0 / 河马 0/0/1 同文件闭环）：

- [x] **火绒实时防护落盘存活 ✅**（隔离先行 OUT53=False；65s+ 存活，MD5 F008616CCC68E067462E91663347F7EC 宿主/虚机一致）
- [x] **协议连通 ✅**：PongHr.dll → resp='PONG_HR'（IIS Default Web Site 因 80 被 phpstudy Apache 占用而 Stopped，重绑 :8086 + New-NetFirewallRule IIS8086 后恢复服务）
- [x] **webshell 建号 ✅ 成功标准达成**：DirectoryServices 建 **t_360ashx2** 入 Administrators（本轮三机复用同一载荷，逐机独立验证）——独立验证 Get-LocalGroupMember 含 `DESKTOP-EJU536H\t_360ashx2 [Local]`——证据：q39
