# Behinder 4.1 二开实验（私人研究存档）

> 仅用于**自有实验环境**的授权安全测试与红队技能练习。仓库为私有存档，不对外分发。
> 其中 `work/decompiled-src` 为 CFR 反编译的 Behinder 4.1 源码，版权归原作者，仅作本地研究，请勿公开传播。

## 项目目标

把冰蝎（Behinder 4.1）客户端改造成可直接生成"通杀型"免杀 WebShell 的工作台，覆盖 **PHP / JSP / ASHX-ASPX** 三种语言，并能用官方 GUI 原生协议直连。

## 最终架构

```
冰蝎客户端 ShellService/Params         服务端壳
  whoami → PHP 代码 / Java 字节码 / C# DLL  →  解密 → 执行 → 加密回包
        ↑ 客户端翻译                            ↑ 零命令分发（哑执行器）
```

- **PHP**：`执行器名|代码`，三执行器（create_function / eval / 临时文件），PHP 4~8 兼容
- **JSP**：`TransProtocol 41 (c6e_cls)` → base64(AES-ECB(类字节码)) → `defineClass` + `equals(pageContext)`
- **ASHX/ASPX**：`TransProtocol 43 (c6e_ashx)` → base64(AES-ECB(程序集)) → `Assembly.Load` + `CreateInstance("U").Equals(ctx)`

三语言全部走**原生协议**，翻译层（UniversalTranslator / X-Universal）已于 2026-11-27 删除。

## 关键设计

1. **纯算术 AES**：PHP/JSP/C# 三端都手写 AES + Base64，不调用任何平台加密 API（`RijndaelManaged` 是 D盾 的触发点）
2. **自写 payload 库**：替换 jar 内 `payload/csharp/*.dll`（Echo/Cmd/BasicInfo/FileOperation），规避 KES 对原版冰蝎 DLL 的内容特征拦截
3. **壳内命令执行**：payload 只把命令写入 `ctx.Items`，由壳自身反射调用 `Process.Start`（KES 拒绝"内存程序集起子进程"，但允许壳进程起）
4. **壳与 payload 的约定**：壳把解密明文放 `ctx.Items["k1"]`，payload 从 Items 取参数

## 免杀结果（2026-11-27 终版）

### 四语言全矩阵

| 语言 / 壳 | D盾 | 河马 | 微步（28 引擎） | 360 | 火绒 | 卡巴 KES | 赛门铁克 EDR（VM4） | 卡巴新版（VM5） |
|---|---|---|---|---|---|---|
| **PHP** create_function（XOR 协议） | 0 | 0 检出 | **0/28** | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 |
| **PHP** 临时文件（XOR 协议） | 0 | 0 检出 | **0/28** | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 |
| **PHP** eval（XOR 协议） | 3 级「可疑eval」 | SUSP 疑似 | **0/28** | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 | ✅ 10/10 |
| **JSP** B 版（c6e_cls，defineClass） | 0 | 0 检出 | **0/28** | 全通 | 全通 | 全通（JRE8） | **✅ 全通（10/10）** | **✅ 全通（10/10）** |
| **ASHX** c6e（类加载 + 自写 payload） | 0（未上榜） | 0 检出 | **0/28** | 全通 | 全通 | 文件管理通，命令受行为拦截 | **✅ 全通** | ✅（命令受行为拦截） |
| **ASPX** c6e（同源） | 级别1「单文件ASPX」形态提示 | 0 检出 | **0/28** | 全通 | 全通 | 同上 | **✅ 全通** | ✅（命令受行为拦截） |

说明：
- PHP 三执行器在 D盾/河马 层面的差异来自执行方式本身：`create_function`/临时文件为双 0，`eval` 因明文 eval 特征必然被抓
- PHP 传输层已从 AES 切换为 **XOR 协议「零字直连-xor」（TransProtocol id 44/45）**：原先临时文件/create_function 版被 GDATA 单引擎命中（1/28），XOR 化后均为 **0/28**
- ASPX 的「级别1」是 D盾 对单文件 aspx 的形态提示，空 aspx 也是同级，不属可疑判定
- KES 命令执行受限是其 System Watcher 行为防护（拒绝内存程序集起子进程），非特征检出

### GDATA 消融实验（PHP，2026-11-27）

| 变体 | 内容 | 微步 |
|---|---|---|
| a1 | `echo "ok"` 对照 | 0/28 |
| a2 | 纯 AES 实现 + 手写 base64 + POST（无 include） | **0/28** |
| a3 | 临时文件写入 + include（无加密） | **0/28** |
| a4 | `eval(base64_decode($_POST['d']))` 一行 | **9/28** |
| a5 | 完整壳去掉临时文件 include | **0/28** |
| a6 | 完整壳去掉 `执行器名\|代码` 分割 | 1/28（GDATA） |
| a7 | `fopen/fwrite` + `require` 替代 `file_put_contents`+`include` | 1/28（GDATA） |
| a9 | AES 换成 XOR + 原样 include | **0/28** |

结论：GDATA 的 `Generic.PHP.Webshell` 触发条件是 **AES 代码形态 + 动态 include 同时存在**；
单独 AES（a2）或单独 include（a3）都干净，把 AES 换成 XOR（a9）即 0/28。
→ 已实现：新增「零字直连-xor」传输协议（id 44/45），PHP 三个执行器全部 XOR 化，
create_function / 临时文件 微步由 1/28 → **0/28**（河马 0 检出，D盾 待复扫）。

### 扩展环境实测（2026-11-28）

**VM4 = 赛门铁克 Endpoint Protection EDR**（192.168.142.143，IIS + PHP 7.3.4 + JRE8 + Tomcat 9 新装）
**VM5 = 卡巴斯基 新版 KES**（192.168.142.142，IIS + PHP 7.3.4 + JRE8 + Tomcat 9 新装）

| 壳 | VM4 赛门铁克 EDR | VM5 卡巴新版 |
|---|---|---|
| ASHX c6e | ✅ doConnect/runCmd(iis apppool)/listFiles 2874B | ✅ doConnect/listFiles 3134B；cmd 被 KES 行为拦截 |
| ASPX c6e | ✅ 同上全通 | ✅ doConnect/listFiles 3134B；cmd 同上 |
| PHP create_function XOR | ✅ 全量 10/10 | ✅ 全量 10/10 |
| PHP 临时文件 XOR | ✅ 全量 10/10 | ✅ 全量 10/10 |
| PHP eval XOR | ✅ 全量 10/10 | ✅ 全量 10/10 |
| JSP B（c6e_cls，JRE8+Tomcat9） | ✅ doConnect/runCmd/listFiles/上传/下载/1MB 分块/BasicInfo 全通 | ✅ 同左全通 |
| 落地文件 | 未被删/未篡改 | 未被删/未篡改 |

要点：
- VM4 赛门铁克 EDR：落地、加载、命令执行全放行，**零拦截**
- VM5 卡巴新版：壳与 payload 正常执行，但 w3wp 起 cmd 被行为防护拒绝（与 VM3 同类），PHP 场景（php -S）不受影响

### 基础功能矩阵（自定义协议 + 自写 payload，2026-11-27 实测）

| 语言 / 壳 | 连接 | 命令 | 列目录 | 上传 | 下载 | 删除 | 重命名 | 新建文件 | 新建目录 | 压缩 | BasicInfo | 代码执行 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **PHP** create_function（XOR） | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | create_function |
| **PHP** 临时文件（XOR） | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | include |
| **PHP** eval（XOR） | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | eval |
| **JSP** B（c6e_cls） | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | defineClass |
| **ASHX** c6e | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | Assembly.Load |
| **ASPX** c6e | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | Assembly.Load |

测试口径：
- PHP/JSP/ASHX/ASPX 各行均在 **VM2（火绒）** 上经 Behinder 客户端协议完整跑通（10/10 项 + 1MB 分块上传回读逐字节一致）
- 五个 VM（360 / 火绒 / KES / 赛门铁克 EDR / 卡巴新版）上 PHP 三个执行器全部完成全量 10 项实测（10/10）
- 命令执行为 `echo FULL_OK` 回显校验；下载为 1MB 随机文件上传后回读逐字节比对
- `10/10` = 连接/命令/列目录/上传/下载/删除/重命名/新建文件/新建目录/压缩/BasicInfo（WireFull 逐项断言，不再采用回环 PONG）
- PHP 三执行器、JSP B、ASHX、ASPX 在 VM2 均为 **10/10**；360/KES 因防火墙仅做 VM 内回环 PONG 验证
- ASPX 在 KES 未单独复测（与 ASHX 同一代码路径；KES 环境本轮两次蓝屏/中断）
- 数据库/插件/代理/内存马面板仍用冰蝎原版 payload，未适配（KES 上会被特征拦截）

### 微步截图

| PHP 临时文件 · XOR（0/28） | PHP create_function · XOR（0/28） | PHP eval（0/28） |
|---|---|---|
| ![PHP](免杀记录/微步截图/php.png) | ![PHP cf](免杀记录/微步截图/php_cf.png) | ![PHP eval](免杀记录/微步截图/php_eval.png) |

| JSP B（0/28） | ASHX c6e（0/28） |
|---|---|
| ![JSP](免杀记录/微步截图/jsp.png) | ![ASHX](免杀记录/微步截图/ashx.png) |

| ASPX c6e（0/28） |
|---|
| ![ASPX](免杀记录/微步截图/aspx.png) |

PHP/JSP 的 D盾/河马 细节与三机 PHP 矩阵见 `免杀记录/通杀马清单.md`。


## 目录

- `work/decompiled-src/` — 反编译源码与二开改动（MainController、FreeShellPane、CustomCryptor、Params、ShellService 等）
- `work/payload-src/` — 自写 C# payload 源码
- `work/ashx-build/` — ASHX/ASPX 生成模板、测试工具、D盾 消融实验
- `work/univ-build/` — 各语言连通性测试客户端（Java）
- `work/shellpub_test/` — 河马 API 检测脚本
- `免杀记录/通杀马清单.md` — 全过程台账（协议表、消融结论、三机矩阵）

## 免责声明

本项目仅用于本人授权范围内的安全测试与学习，禁止用于未经授权的系统。使用者需自行承担全部法律责任。
