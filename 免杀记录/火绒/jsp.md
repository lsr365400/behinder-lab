# 火绒安全软件 — JSP 免杀实测报告

> 测试日期：2026-11-17　|　结论：**静态免杀 ✅（全反射模板落盘存活）/ 协议连通 ✅ / webshell 建号 ✅ 成功标准达成（JNA 建号 + PHP COM 入组）/ 火绒行为层零拦截**

## 1. 测试环境

| 项 | 值 |
|---|---|
| 虚机 | vmctrl-vm2 = 192.168.142.138，DESKTOP-EJU536H（Win10 专业版） |
| 杀软 | 火绒安全软件（主防开启，HipsDaemon/HipsMain Running）+ Defender 被动 |
| Web | **Tomcat 9.0.124（8080，进程方式）+ JRE 8u512（C:\jre8）**，jna/jna-platform 已入 ROOT\WEB-INF\lib |
| 样本 | `sample11_refl.jsp`（全反射隐匿模板，2495B）——与 360 轮同款，验证泛化性 |

## 2. 静态查杀实测 ✅

**全反射模板落盘存活**：sample11_refl.jsp（2495B）通过 HTTP 推送落盘到 `C:\tomcat9\webapps\ROOT\`，30 秒观察**存活**、隔离区零新增。
→ **火绒静态层对全反射模板同样放行**（与 360 断云后行为一致）——全反射模板的跨引擎泛化性验证通过 ✅

## 3. 功能连通 ✅

Tomcat 进程方式启动（8080 探活 200）→ JspConnect 协议连接：
```
HTTP 200  respLen=8
[PASS] 响应: PONG_JSP
```
→ base64 → AES/ECB → defineClass → newInstance → equals(pageContext) 全链路在火绒环境通。

## 4. webshell 建号（成功标准项）✅

**关键发现：火绒不钩 NetUserAdd**（对比 360 的基线级 API 钩子）：

| 步骤 | 载荷 | 结果 |
|---|---|---|
| 1 | AddUserJNA v3（JNA 建号，目标 C:\t9s） | JNA_ERR: NoSuchFileException（目录不存在，非火绒问题） |
| 2 | AddUserJNA2（copy 到 C:\Netapi32_c.dll + NetUserAdd） | ✅ **`NetUserAdd rc=0 (USER-CREATED)`** —— t_jsp 创建成功 |
| 3 | AddUserJNA3（NetLocalGroupAddMembers 入组） | ❌ `rc=2220 找不到组名`（JNA 对 NetLocalGroupAddMembers 的字符串编组问题，中文系统/编码相关） |
| 4 | **PHP COM/ADSI 入组**（webshell eval 通道） | ✅ **`GROUP-ADDED`** |

**独立验证**：管理员组成员含 `DESKTOP-EJU536H\t_jsp` ✅、账户启用 ✅、隔离区近期零新增 ✅。

**技术结论**：JNA 的 `NetUserAdd`（UNICODE_OPTIONS 接口 + Structure）在火绒/中文系统下工作正常（360 才有 API 钩子）；但 `NetLocalGroupAddMembers` 的 M3 结构字符串编组在中文系统下有兼容问题（2220 找不到组名——实际组存在，疑编组编码缺陷）。**入组用 PHP COM/ADSI 兜底（已双引擎验证）**。

## 5. 与 360 的 JSP 轮对比

| 维度 | 360 | 火绒 |
|---|---|---|
| 全反射模板静态 | 断云后存活（联网秒杀） | ✅ 直接存活（火绒静态引擎不识别） |
| 协议连通 | ✅ | ✅ |
| JNA NetUserAdd | ❌ API 钩子 1783（基线级常驻） | ✅ rc=0 正常 |
| 组成员添加 | — | JNA 2220 编组问题 → PHP COM 兜底 ✅ |
| 行为层（建号期间） | CreateService 1783 / java→powershell 拒绝 | **零拦截** |

## 6. 运维教训（本轮新增）

1. vm_push_file 的 base64 直写对**新建子目录**会整目录消失（C:\t9s 两次）→ 推送目标用**已存在目录**（C:\ 根、WEB-INF\lib）
2. JNA 结构体字符串编组在中文系统有坑（NetLocalGroupAddMembers 2220）→ **入组操作用 PHP COM/ADSI 兜底**（跨引擎已双验证）
3. 同名载荷类在同一 JspLoader 只能 define 一次 → 每次改载荷**换类名**（AddUserJNA → 2 → 3 → 3b）
4. vm_power start 超时但虚机实际已开机 → vm_status 复核

## 7. 遗留与下一步

- [ ] 火绒报毒名（第一轮 PHP 隔离区，界面人工查看）
- [ ] 火绒 ASPX/CSharp 轮（装 IIS）
- [ ] 火绒轮总结
- [ ] JNA M3 结构编组修复研究（WString 字段替代 String，跨引擎通用化）

## A 线五引擎验证 — 火绒层（JSP 命令壳）✅（2026-11-19）

变体 `c6_cmd_full.jsp`（命令执行口径）：火绒实时防护落盘存活（MD5 16E9383E... 未变）+ Tomcat 容器冒烟 PASS（whoami→desktop-eju536h\len；ver 二次命令通）。D 盾 0 / 河马 0/0/1 同文件（tid=ef216a5d）。
