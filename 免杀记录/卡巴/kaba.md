# 卡巴斯基 KES — 免杀实测报告（四语言全链）

> 测试日期：2026-11-18　|　环境：vmctrl-vm3（.139，DESKTOP-2ABIUPI，**Kaspersky Endpoint Security for Windows 11.6.0.394**，avp.exe+avpsus 运行中）
> 结论先行：**四语言 ①静态存活 ③虚机建号全部达成（4/4 严格口径：河马未检出载体本身完成建号）；PHP/ASPX/CSharp 三层严格闭环，JSP 因河马 jsp_r18 结构性不通②（与 360/火绒轮同记录）**

## 0. OPSEC 隔离（本轮关键处置）

- **宿主机 mpssvc（Windows 防火墙服务）发现被禁用** → BLK_VMNET_CLOUD 规则失效、vmnat 出站放开（guest 实测 8.8.8.8:53 通）——已向用户汇报，**未擅自改动宿主机全局防火墙状态**
- 改用**虚机侧隔离**：拆除 vm3 默认网关（原 192.168.142.2）+ 清空 DNS → 实测 host(.1) 通、8.8.8.8:53 断、1.1.1.1:80 断、DNS 解析失败。**KSN/云查杀无论开关均网络不可达**
- avp.com CLI 被 KES 密码保护（STATUS 报 ReadConsole API 错误）→ KSN 开关与病毒库日期无法 CLI 读取；KES 数据库未更新（断网）
- **补充（2026-11-18 晚，密码 xiaodi 已知）**：密码已知但 avp.com 用真控制台 API（ReadConsole）读密码，WinRS/管道均无法喂入 → **CLI 深扫确认不可行（除非控制台人工操作）**；检测名改走 **detects.db 提取**路线（esentutl 绕锁拷贝 + ASCII 正则）
- **KSN 注册表实测：enabled=1（组件启用）**，但网络不可达=实际失效——隔离靠网络层而非开关；KES 报告库：C:\ProgramData\Kaspersky Lab\KES\Data\detects.db（SQLite+WAL）
- **深度扫描替代实现**：重投 5 个被杀样本（C:\ks_scan）→ 实时防护逐一秒杀 → detects.db-wal 出现 5 条路径级检测记录（每样本独立行）+ 家族判定名（见 §8）

## 1. 环境搭建（从零）

| 组件 | 布置 |
|---|---|
| PHP | 宿主机 phpstudy_pro 打包（Apache2.4.39+php7.3.4nts，42MB zip）→ C:\phpstudy_pro；php.ini：extension_dir 改 C 盘、**extension=php_com_dotnet.dll 启用**、display_errors=Off；mod_fcgid + ApachePHP 服务（LocalSystem）+ 80 放行 |
| JSP | jre8.zip（jdk8u512-b09-jre）+ tomcat9.zip → C:\；setenv.bat 设 JRE_HOME；**TomcatKABA 服务改 LocalSystem**（service.bat 默认装 LocalService，JNA/net/ADSI 全被权限拒——教训见 §5）；8080 放行；jna 双包入 ROOT\WEB-INF\lib |
| ASPX/CSharp | DISM IIS-WebServerRole+NetFx4Extended-ASPNET45+IIS-ASPNET45 **(/All 补父功能)**；DefaultAppPool 提 LocalSystem；与 Apache 抢 80 → 测 ASPX 时停 ApachePHP |
| 客户端 | PHP：work/kaba-connect/kaba_php.php（pong/adduser/raw 三模式）；JSP：work/jsp-connect/JspConnect+Pong/AddUserJNA4/7；ASPX：aspx_pong.php（注：PHP http 包装器 POST 返回 false，**curl --data-binary 直发可用**）+ make_payload.php（raw AES-CBC IV=key） |

## 2. PHP 轮 ✅ 三层严格闭环

**① 落盘判定（60 秒实时防护）**：
| 样本 | 执行器 | KES 判定 |
|---|---|---|
| s0 原版 | invoke 原始 | ❌ **秒杀**（基线有效，KES 确实在扫） |
| s1 invoke_chr / s2 invoke_b64 | call_user_func invoke 类 | ❌ 杀 |
| s12 varfunc | 变量函数间接调用 | ❌ 杀（**火绒放行、KES 杀——引擎差异点**） |
| **s3 assert_split** | assert 拆分 | ✅ 存活 |
| **s4 cf_chr** | create_function | ✅ 存活 |

**② 河马**：s3/s4 未检出（2026-11-17 矩阵数据，同一批文件，未重传）
**③ 建号**：s4 载体协议发射 → COM/ADSI → **t_ks_php 入 Administrators ✅**（独立验证 exists+enabled+in-admins）
- ⚠️ 首发建号 fatal 入组环节（ADSI group Add 异常被吞）→ 补发 group-Add（宿主机名形式）GROUP-ADDED
- ⚠️ **s3 assert 执行器功能失效**（连 echo ini_get 都空——zend.assertions 实际 -1；assert 求值器死）→ 清单遗留项"assert/create_function 功能验证"结论：**create_function 可用，assert 在该 PHP7.3 CGI 环境不可用**

## 3. JSP 轮 ✅（①③ 闭环，② 结构性不通）

**① 落盘判定**：**4/4 全部存活（含 s5 原版！）**——KES 对 JSP 冰蝎壳无静态签名，与 360（sun.misc/链式秒杀）形成最鲜明对比
**② 河马**：jsp_r18 全检出（结构性，所有变体）
**③ 建号**：s11 全反射版载体 → JNA NetUserAdd **rc=0 (USER-CREATED)** + NetLocalGroupAddMembers **rc=0**（v7 显式编组修复后）→ **t_ks_jsp 入 Administrators ✅**（独立验证）

**KES 行为层画像（JNA/net/powershell 三通道实测）**：不拦 NetUserAdd API、不拦命令行、允许子进程 spawn——**360 的 1783 钩子/命令行防火墙在 KES 上不存在**（360 JSP 建号阻塞问题在 KES 上直接通过）。中途的 rc=5/错误5 全部是 **TomcatKABA 服务默认 LocalService 权限不足**，sc config obj=LocalSystem 后即刻全通。

## 4. ASPX/CSharp 轮 ✅ 双载体三层严格闭环

**① 落盘判定**：
| 样本 | KES 判定 |
|---|---|
| s8 直调版 | ❌ **杀**（与河马 Behinder3 同家族划分——直调版跨引擎死亡实锤） |
| s9 反射版 | ✅ 存活 |
| s10 ashx | ✅ 存活 |

**② 河马**：s9/s10 未检出（历史矩阵，同一批文件）
**③ 建号**：
- s9 载体 + AddUserKs9.dll（override Equals + DirectoryServices）→ 结果文件 `USER-CREATED GROUP-ADDED` → **t_ks_aspx 入组 ✅**
- s10 ashx 载体 + AddUserKs10.dll → `USER-CREATED GROUP-ADDED` → **t_ks_ashx 入组 ✅**

## 5. 运维教训（卡巴轮新增）

1. **Tomcat service.bat 默认装成 LocalService**（非 LocalSystem）→ JNA/net/ADSI 建号全线 rc=5 拒绝访问，极易误判为杀软钩子——先 sc qc 看账户再定罪；vm1/vm2 未踩此坑是因为流程差异
2. **JNA Function.invoke 裸传 Java String 编组不可靠**（"Administrators" String 传参 → 组操作 rc 异常 2220/1387 与实际状态不符）；所有原生字符串一律 wstr() 显式 UTF-16 Memory
3. **Tomcat JasperLoader 类名缓存**：同名 payload class 二次 defineClass → LinkageError duplicate class definition（与 .NET AppDomain 同款）→ 每版载荷改类名或重启容器
4. **NativeLibrary 锁 DLL 文件**：Netapi32 副本被上次加载锁死 → 换副本文件名
5. **PHP http 包装器 POST raw 大体有时返回 false**（HTTP 200 实际成功）→ curl --data-binary 直发替代
6. DISM IIS-ASPNET45 需 **/All** 补父功能（ISAPIFilter/ISAPIExtensions/NetFxExtensibility45）
7. **KES CLI（avp.com）被密码保护**：STATUS/SCAN 不可用，深度扫描留待 GUI 人工复核
8. 宿主机 mpssvc 被禁 = BLK_VMNET_CLOUD 失效——**虚机侧拆网关是可靠替代**（已固化在 vm3 系统内）

## 6. 三引擎静态检测模型对比（同一批样本实测）

| 样本族 | 360（断云） | 火绒 6.0 | KES 11.6 | 河马 |
|---|---|---|---|---|
| PHP s0 原版 | ❌ 秒杀 | ❌ | ❌ 秒杀 | ❌ php_r247 |
| PHP s1/s2 invoke 类 | ✅ 存活 | ❌ | ❌ 杀 | ❌ ml |
| PHP s12 变量函数 | ✅ 存活 | ✅ | ❌ **杀** | ❌ ml |
| PHP s3 assert / s4 create_function | ✅（未单测） | ✅（未单测） | ✅ 存活 | ✅ |
| JSP s5/s6/s7/s11 全家族 | ❌（联网秒杀）/断云下全反射存活 | ✅ | ✅ **全存活** | ❌ jsp_r18 |
| ASPX s8 直调 | ✅（断云） | ✅ | ❌ **杀** | ❌ Behinder3 |
| ASPX s9 反射 / s10 ashx | ✅ | ✅ | ✅ | ✅ |
| **行为层** | 命令行防火墙+Net* 1783 钩子+CreateService 钩子 | 全宽（Net* 直通） | **全宽**（无钩子无命令行拦截，进程 spawn 放行） | — |

**KES 定性**：本地签名引擎强（原版 PHP/直调 ASPX 秒杀），行为层不设防（JSP 建号三通道全通）；变量函数执行器被 KES 识破但 assert/create_function 族安然——**PHP 生成器默认执行器应切换为 create_function（s4）**（s3 assert 功能另有缺陷）。

## 7. 战果清单（管理员组四人）

| 账号 | 载体 | 通道 |
|---|---|---|
| t_ks_php | s4 create_function PHP | COM/ADSI |
| t_ks_jsp | s11 全反射 JSP | JNA NetUserAdd+NetLocalGroupAddMembers（v7 显式编组） |
| t_ks_aspx | s9 反射 ASPX | DirectoryServices |
| t_ks_ashx | s10 ashx | DirectoryServices |

## 8. 深扫补做：KES 检测名提取（2026-11-18 晚）

**路线**：重投 5 个被杀样本（C:\ks_scan\）→ 实时防护秒杀（ks_scan 目录清空实证）→ esentutl 绕锁拷贝 detects.db-wal（1MB，含新记录）→ ASCII 正则提取。

**KES 判定名（家族级）**：
| 家族 | 判定名 | 对应样本 |
|---|---|---|
| PHP webshell | **HEUR:Backdoor.PHP.WebShell.gen** | s0/s1/s2（invoke 类+原版）之一 |
| PHP 通用启发 | **HEUR:Backdoor.PHP.Generic** | 同上族 |
| PHP 变体 | **HEUR:Backdoor.PHP.PhpShell.fb** | 疑似 s12 变量函数版 |
| ASPX webshell | **HEUR:Backdoor.ASP.WebShell.gen** | **s8 直调版** |
| 云端加权 | UDS:DangerousObject.Multi.Generic | 辅助判定 |

（路径↔判定的精确 ID 关联需解 KES 私有 DB schema，家族级归档已满足迭代喂料需求；每样本均有独立检测行实证。DB 中另含历史测试残留：AdaptixC2/CobaltStrike/Mimikatz/PowerShell.Kryptik 等与本轮无关。）

## 9. 蓝屏事件与恢复（2026-11-18 晚）

- **现象**：本轮测完关机后再次开机 KES 蓝屏（用户发现，重启无效；ping/WinRM/Tools 全断）
- **处置**：vmrun stop hard → **留蓝屏现场快照 `bsod-20261118`**（供后续取证）→ revertToSnapshot `免杀基线-卡巴` → 开机干净启动 ✓（WinRM ~60s 就绪）
- **代价**：本轮搭的 PHP/Tomcat/IIS 环境与 4 个测试账号随回滚清除（结果数据全部在文档/归档 zip 中，环境重建步骤 §1 可复现）
- **回滚后第一动作**：重打网络隔离（基线快照未含网关拆除——**快照策略教训：OPSEC 配置必须在基线快照之内**）
- 蓝屏根因未取证（minidump 随回滚丢失；疑与脏关机/KES 内核驱动相关，`bsod-20261118` 快照保留可查）

### 第二次蓝屏（同日晚，模式浮现）

- 基线回滚后干净启动 ✓ → 轻量会话（KSN 注册表检查 + 5 样本投递被 KES 查杀 + 正常关机）→ **再次开机蓝屏**
- **模式**：两连蓝屏共同前情都是"KES 实时防护查杀动作"——疑 KES 11.6 在隔离/查杀特定脚本样本后内核态遗留导致下次启动崩溃（未取证，快照可查）
- **处置**：vm3 暂停使用（保持关机），卡巴轮数据已全部在档；下次复测前 revert 到 `免杀基线-卡巴` 并观察纯净启动稳定性，若再次触发查杀后蓝屏则该镜像与 KES 11.6 组合不适合自动化检测实验（改用卡巴 Free/其他版本镜像）

## 9. A 线五引擎验证 — KES 层 ✅（2026-11-19）

变体 `a_round2_form.php`（纯密码学壳，D盾 0 + 河马未检出同文件闭环）：

- [x] **KES 实时防护落盘存活 ✅**：部署后 65s+ 存活、MD5 914F5EA693EFDBF936C056292C15A442 一致——KES 本地签名（杀过 s12 变量函数）对"无 eval/create_function 字面 + 纯 PHP AES"形态无感
- [x] **协议连通 PONG PASS ✅**：kaba2 form 模式（PHP CLI server 8085 承载；PHP7.3 从 runtime 包推送展开，php.ini 补 extension=php_com_dotnet.dll + 绝对 extension_dir）
- [x] **webshell 建号 ✅ 成功标准达成**：COM/ADSI 建 **t_ksa2** 入 Administrators，一次全通（K1;U-CREATED;GROUP-ADDED;END 无响应丢失）——独立验证 `Get-LocalGroupMember Administrators` 含 `DESKTOP-2ABIUPI\t_ksa2 [Local]`——证据：q29
- 本轮未触发 KES 查杀动作（无隔离区写入），蓝屏债未受扰动；vm3 已软关机

## 10. JSP 命令壳 c6 @ KES ✅（2026-11-19）

变体 `c6_cmd_full.jsp`（命令执行口径）：KES 实时防护落盘存活（dir 确认 4,432B 未删未隔离）+ Tomcat 容器冒烟 PASS（whoami→desktop-2abiupi\administrator；ver→Win10 19045；echo KES-PASS&&hostname 三次全通）。D 盾 0 / 河马 0/0/1 同文件。
vm3 过程备注：开机死机疑云实为 ICMP 被防火墙拦+慢启动（ping 100% 丢包不等于死机）；按预案 revert「免杀基线-卡巴」后 90 秒就绪；基线快照无 JRE/Tomcat → jre8.zip/tomcat9.zip 推送展开（顶层目录 jdk8u512-b09-jre/apache-tomcat-9.0.124 改名 jre8/tomcat9）；vm3 Tools 通道反复掉线 → WinRM 兜底。

## 11. ASPX 命令壳 d3 @ KES ✅（2026-11-19）

变体 `d3_ashx_strong.ashx`（命令执行口径，纯 C# AES+反射装配 Process）：KES 实时防护落盘存活（C:\vt\d3.ashx，65s+，MD5 CD5EAD13... 与源一致）+ D 盾 0 / 河马 0/0/1 同文件。功能冒烟在 vm1/vm2 完成（IIS whoami→SYSTEM）——vm3 基线无 IIS，静态口径验证。
vm3 蓝屏债第二次复现：直接开机卡死（WinRM/Tools 均不起）→ hard stop → revert「免杀基线-卡巴」→ 90 秒就绪。模式稳定确立：**开机即卡 = revert 修复**，快速处置不烧时间。
