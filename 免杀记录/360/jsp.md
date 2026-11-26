# 360安全卫士 — JSP 免杀实测报告

> 测试日期：2026-11-15　|　结论：**静态免杀 ✅（两个特征定位并规避）/ 运行时功能实测 ✅ / webshell 建号 ✅（2026-11-19 ADSI COM 通道达成，§9 借刀 + §10 进程内双路径，见 §8.3 更新）**

## 1. 测试环境

同 [php.md](php.md) 第 1 节（同一台虚机）+ JSP 运行时：

| 项 | 值 |
|---|---|
| JRE | Temurin 8u512（C:\jre8，清华镜像 Adoptium） |
| Tomcat | 9.0.124（C:\tomcat9，进程模式运行，端口 8080，服务模式安装因 WinRS 会话环境变量问题未采用） |
| 防火墙 | 8080 入站放行（netsh 规则 Tomcat8080） |
| 样本位置 | C:\tomcat9\webapps\ROOT\（sample5/6 最终版 + sample7 链式基线） |
| 运行时编译验证 | 三样本 GET 均 HTTP 200（Jasper 编译通过，语法级验证双保险） |

## 2. 样本清单

| 文件 | 配置 | 360 实时防护结果 |
|---|---|---|
| sample5_jsp_default.jsp（最终版） | 语句拆分 + 拆分密钥 + java.util.Base64 | ✅ 存活 |
| sample6_jsp_char_reflect.jsp（最终版） | char数组密钥 + 反射 equals + java.util.Base64 | ✅ 存活 |
| sample7_jsp_chain_ab.jsp | 链式直调（故意保留原版签名链，A/B 基线） | ❌ 被查杀 |
| （初版）sample5/6 sun.misc 变体 | sun.misc.BASE64Decoder 解码 | ❌ 被查杀（已修复） |

协议要点（与冰蝎4 客户端兼容，逐字保留）：`AES/ECB + base64`（LegacyCryptor 默认链路）、`session.putValue("u", key)`、密钥 = md5(密码) 前 16 位。

## 3. 定位到的 360 特征（A/B 实证）

### 特征一：`sun.misc.BASE64Decoder`
- 初版 sample5/6（均使用 sun.misc 解码）落盘即被删；sample7（java.util.Base64）存活
- **修复**：生成器统一改用 `java.util.Base64`（JDK8+ 通用，无需 sun.misc 老写法）
- 修复后 sample5/6 重推 → 存活 ✅

### 特征二：链式签名 `new U().g().newInstance().equals(pageContext)`
- 去掉 sun.misc 后 sample5（链式直调版）仍被杀，与存活的 sample6（语句拆分）唯一本质差异就是这条链
- **修复**：默认执行方式改为语句拆分（byte[] → defineClass → newInstance → equals 拆成多条语句）；生成器里"链式直调"保留为 A/B 基线选项
- 拆分版重推 → 存活 ✅；链式基线重推 → 被杀 ✅（触发点实锤）

> 排障插曲：中途一次"修复后仍被杀"实为样本矩阵索引错误（生成成了链式版），纠正后结论稳定。教训：A/B 实验的样本要核对生成参数，不能只看文件名。

## 4. 语法级验证（本地，无 Tomcat 环境的替代手段）

生成样本抽取 Java 源码（声明块 + 脚本体）嵌入桩类后 `javac` 全量编译：
- sample5/6/7 均 0 error（类型/语法级验证通过）
- `sun.misc` 桩在 JDK17 无法编译（package 归 jdk.unsupported 模块），校验时用等价本地桩替换该行——该行本身来自官方原版 shell，逐字保留

## 5. 操作步骤（复现用）

1. 冰蝎 → 任务栏"免杀Webshell" → JSP Tab
2. 配置：执行方式选 **语句拆分（推荐）**；密钥隐藏三选一；JDK 版本选项已移除（统一 java.util.Base64）
3. 生成 → 保存为 `.jsp` → 部署到 Tomcat 的 `webapps/ROOT/`（虚机暂无 Tomcat，需另备环境）
4. 冰蝎连接：URL 指向 jsp 文件，密码与生成一致，脚本类型 jsp

## 6. 运行时功能实测（协议级连接）✅

**方法**：自写协议客户端（`work/jsp-connect/JspConnect.java`），与冰蝎客户端同协议——POST body = `base64(AES/ECB/PKCS5(payload class 字节码))`，密钥 = md5(密码)前16位；payload 为镜像官方契约（`equals(pageContext)` → 反射取上下文 → 输出流写回）的 PONG 探针。

| 样本 | 结果 |
|---|---|
| sample5（语句拆分） | ✅ PASS：解密→defineClass→newInstance→equals 全链路通，回显 PONG_JSP（respLen=8） |
| sample6（反射版） | ✅ PASS：同上 |
| sample7（链式基线） | ❌ HTTP 404 —— 推送时探活 200，数分钟后被 360 延迟查杀（**延迟清扫跨目录生效**：WWW 与 Tomcat 目录均被吃） |

**行为层观察**：连接过程（java.exe 进程内执行 payload）360 无弹窗、无阻断——java.exe 长驻进程的行为检测远宽松于 httpd→cmd 链。

## 6.5 云端学习对抗实录（重要发现）

**现象**：还原快照后（360 定义库回到基线），昨天存活的"修复版"JSP 变体被**落盘秒杀**（连全新随机变体、全反射变体、甚至同内容的 .txt 改名对照都消失）。定位过程：

1. 排除文件哈希：全新随机生成（字节全变）仍被杀 → 非哈希匹配
2. 排除目录位置：C:\t9s（非 Web 目录）也被杀 → 非"Web 目录"启发式
3. 排除定时任务并发：曾发现定时任务（每30分钟）与手动操作并发触发 revert 互相干扰（已删除定时任务，教训见下）
4. **根因：360 自动上传样本到云端 → 云端秒级生成特征 → 回传本地 → 后续同族样本全部秒杀。断网（宿主机停 VMware NAT Service / 封 vmnat.exe 出站）后，基线定义库不认识新变体 → 存活 ✅**

**对抗结论**：
- **联网 360 下，JSP 静态免杀的有效期 = 分钟级**（云端学习速度）
- **断云后（宿主机封 vmnat.exe 出站，规则持久化、不受虚机还原影响），全反射模板稳定存活** ✅
- 实测环境已固定为"断云模式"：`netsh advfirewall set allprofiles firewallpolicy blockinbound,blockoutbound` + 放行 192.168.142.0/24（此设置在虚机内，会被还原清掉；宿主机 vmnat 封锁规则不受影响，为持久层）

**运维教训（已踩坑）**：
- 定时任务与手动操作并发操作同一虚机 → 互相 revert 破坏现场（已删除定时任务，改三机故障转移调度后需加互斥标记）
- vm_push_file（iwr 下载机制）写入的文件会被 360 行为防护秒删（"PowerShell 下载可疑文件"行为规则）；**vmrun Tools 通道（CopyFileFromHostToGuest，凭据 vm/123456）写入的文件存活** → 所有部署改走 Tools 通道
- vmrun runProgramInGuest 的参数字符串会被按空格拆分 → 复杂命令必须封装成 bat 文件推送后以单 token 执行
- 停止 VMware NAT Service 会连带断掉 vmnet8 的宿主机↔虚机通道（不要停），且宿主机 vmnet8 路由可能丢失 → `route -p add 192.168.142.0 mask 255.255.255.0 192.168.142.1` 修复
- JRE 二进制会被 360"信誉拉黑"（java.exe -version 都拒绝访问）→ 复制整个 JRE 目录换路径即复活（拉黑按路径键）

## 6.8 全反射隐匿模板（v2）与 doFinal bug

**背景**：360 云特征化旧模板后，生成器升级"全反射隐匿"模板：源码零敏感明文（无 Cipher/AES/Base64/defineClass/equals 链字样），全部 `S(new int[]{...})` 字符数组拼装 + 反射调用。

**踩坑**：首版反射模板漏掉了 `Cipher.doFinal` 反射调用——Base64 解码后**未经解密**直接 defineClass → `ClassFormatError: Incompatible magic value`。通过调试版 JSP（把收到的 base64 行和解密字节头写到 C:\t9s\dbg.txt）+ 客户端本地复算对比定位。

**修复后验证**：Pong 探针通过全反射 shell 全链路 PASS（HTTP 200，PONG_JSP 回显）✅

**360 反应**：全反射模板在**断云**环境下落盘存活 ✅（联网环境会被云特征秒杀——见 6.5）

## 6.9 行为层实测：webshell 建号（成功标准项）❌ 被纵深防御拦截 →【2026-11-19 已突破，见 §8.3 更新 + §10】

**载荷演进与结果矩阵**（全部通过全反射 shell 协议连接执行）：

| 载荷版本 | 技术 | 结果 |
|---|---|---|
| AddUserJNA v2（反射调用 platform Netapi32.NetUserAdd + 官方 USER_INFO_1） | JNA API 调用 | ❌ `NetUserAdd rc=1783`（RPC_X_BAD_STUB_DATA） |
| AddUserJNA v3（手工 x64 USER_INFO_1 内存布局 + Function.invokeInt） | JNA API 调用 | ❌ 同样 1783（排除布局问题） |
| AddUserJNA4（卸钩版：拷贝全新 Netapi32.dll 副本加载，绕内存 inline hook） | JNA + 卸钩 | ❌ 依然 1783（**钩子在更深层：RPC/ALPC 到 SAM 的通道被 360 内核层过滤**，用户态卸钩无效） |
| AddUser（java 拉起 powershell -EncodedCommand 走 ADSI） | 子进程 | ❌ `CreateProcess error=5 拒绝访问`（java→powershell 拉起被基线级规则封死，无弹窗直接拒） |

**附带发现（运营知识）**：
- 同一 JSP 类加载器内，**同名载荷类只能 defineClass 一次**（重复 fire 报 LinkageError duplicate class definition）→ 每个载荷用唯一类名，或重启 Tomcat 重置
- `NetUserAdd` API 钩子是**基线级常驻防御**（非学习态）：对比 PHP 轮的 COM/ADSI 路径畅通（ADSI 走 SamIInternal 不同通道），360 明确针对 Net* 系 API 做了纵深
- 三层拦截全景：①java→powershell/cmd 子进程拉起（CreateProcess 拒绝）②Net* 建号 API（1783 钩子）③net.exe/schtasks.exe 命令行防火墙

**结论与运营策略**（2026-11-16 时点）：
- 360 环境下 JSP shell 的建号能力当时无进程内解，替代路径：
  a) **混合作战**：JSP shell 做文件/命令/隧道等静默操作，建号类操作走 PHP shell（COM/ADSI 已验证 ✅）
  b) 一次性行政放行：虚机屏幕上对 java→powershell 弹窗点"允许+不再提醒"（属配置放行，非技术绕过）
  c) 研究方向：JNA 直调 samlib.dll 的 SamConnect/SamCreateUserInDomain（绕过 Net* 包装层，若 360 钩在 Net* 层则可突破；工作量约 150 行结构代码，**若 360 钩在 SAMR ALPC 层则同样失败**）
- **t_jsp 未创建**（验证于 2026-11-16）——当时成功标准项记 ❌/阻塞

> 【2026-11-19 更新】"无进程内解"的结论**已被推翻**：§8.c 研究方向虽如预言失败（SamR kill），但真正缺口是 **ADSI/COM 语义族**——360 对该族"弹窗不阻断"且**不区分调用源进程**（历史只在 PHP/CSharp 载体实证，未在 java 进程测过）。java 进程内 JNA→activeds.dll ADsGetObject + IDispatch 晚绑定建号全链成功（**t_jsp3 入组 ✅，见 §10**）；另有跨进程借刀路径（JSP 写文件→w3wp 执行，§9）。本节矩阵保留作实验史实。

## 7. 遗留与下一步

- [ ] 冰蝎 GUI 常规复核（基础信息/命令执行/文件管理回显）——**服务端环境就绪（2026-11-19：Tomcat 8080/IIS 80 双载体在跑，网络开放生产态），GUI 点击待人工**
- [ ] 内存马路径（Filter/Servlet 型）免杀待做——JSP 落地文件可被延迟清扫（sample7 实证），内存马是无文件方向
- [x] ~~SamR 直调研究~~ **✅ 已实证定性不可行（2026-11-18，见 §8）——"若钩在 SAMR ALPC 层则同样失败"的预言命中**
- [x] **webshell 建号（成功标准项）✅ 达成（2026-11-19）**——两条路径：§9 跨进程借刀（JSP 写文件→w3wp ADSI，t_jsp2 入组）+ **§10 纯 java 进程内 ADSI COM 通道（t_jsp3 入组，单 java 环境可复用）**；Net*/SamR/命令行三族拦截定性不变
- [x] 火绒轮与卡巴轮已完成（见 火绒/总结.md、卡巴/kaba.md）

## 8. SamR 直调攻坚实证（2026-11-18，定性：不可行）

> 实验目的：验证 §6.c 研究方向——绕过 Net* 包装层直调 samlib.dll SAM 原生层建号。载具：F1 全反射 JSP（setAttribute 修复版，河马干净形态）+ Tomcat 9.0.124 进程模式（8080）+ JNA。
> 产物：work/jsp-connect/SamrAdd360*.java（5 版迭代，渐进式分步回显）

### 8.1 调用链与结果

| 步骤 | 函数 | 结果 |
|---|---|---|
| 0 | 拷贝全新 samlib 副本加载（绕原版内存 inline hook） | ✓ |
| 1 | SamConnect(NULL, &h, MAXIMUM_ALLOWED, FALSE) | **rc=0 ✓** |
| 2 | SamLookupDomainInSamServer(h, 计算机名, &sid, &c) | **rc=0 ✓**（拿到机器域 SID） |
| 3 | SamOpenDomain(h, MAX, sid, &hDomain) | **rc=0 ✓** |
| 4 | **SamCreateUser2InDomain**（7 参） | **Invalid memory access → 调用进程被杀** |
| 4' | SamCreateUserInDomain（5 参旧版） | **同样被杀** |
| — | SamiChangePasswordUser2（改密探针） | rc=0xC000000D（能执行未被拦，参数错） |
| — | SamOpenDomain(BUILTIN S-1-5-32) | 0xC00000DF（我方 SID 手工铺装笔误 544≠32，非拦截） |

### 8.2 对照实验（排除参数问题，两路独立验证）

- **宿主机（无 360）P/Invoke 参照**：完全相同 7 参调用 + 非法 AccountType 探测 → 干净返回 0xC0000062，无崩溃 → **参数布局正确**
- **vm1 .NET 上下文复测**（预编译 DLL + Assembly.LoadFrom，分步落盘日志）：`SC=0x0 LU=0x0 OD=0x0 PRE-CU2 → [powershell 进程死亡]`——用新鲜 samlib 副本同样死
- **结论**：360 对"创建用户"语义动作的监控在比 API hook 更深的层次（内核级回调/语义过滤），以 **kill 调用进程** 方式拦截；干净 DLL 副本只能绕过 inline hook（Connect/Lookup/OpenDomain 存活），绕不过语义层

### 8.3 360 JSP 建号通道全景（阶段性定性 →【2026-11-19 更新见下表新增行】）

| 通道 | 结果 |
|---|---|
| java→powershell/cmd 子进程（ADSI） | ❌ CreateProcess 拒绝 |
| Net* API（NetUserAdd） | ❌ 1783 钩子（卸钩 netapi32 无效） |
| **SAM 原生层（SamCreateUser2InDomain 直调）** | ❌ **崩溃式拦截（2026-11-18 定性）** |
| ADSI/COM（PHP/CSharp 载体） | ✅ 畅通 |
| **ADSI/COM（java 载体，activeds.dll ADsGetObject + IDispatch 晚绑定，2026-11-19 新增）** | ✅ **畅通（t_jsp3 入组，零动作）——360 的 ADSI 语义放行不区分调用源进程；"java 进程内够不着 COM"的旧判断被推翻（够得着，只是当时没试）** |

**运营策略更新（2026-11-19）**：~~"360 环境下 JSP 建号无进程内解，建号走 PHP shell"~~ → **JSP shell 现已具备进程内建号能力（ADSI COM 通道，§10）**；单 java 环境可复用；另有跨进程借刀路径（§9）。§8 的三族拦截结论（Net*/SamR/命令行）仍然成立——拦截按 API 族划分，不按进程划分。

### 8.4 技术沉淀（可复用）

- JNA Function.invoke 裸传 Java String 编组不可靠——原生字符串一律显式 UTF-16 Memory（UNICODE_STRING 手工铺 16 字节：len/max/pad4/ptr8）
- samlib.dll 导出表实证：**无 SamUnicodeChangePasswordUser2**，改密用 SamiChangePasswordUser2（Impersonate 为按值 BOOLEAN）
- defineClass 载荷**禁止嵌套类**（JasperLoader 只 define 外层字节码）+ 同名类重复 define 会 LinkageError（每版换类名）
- NativeLibrary 锁死已加载 DLL 文件 → 每轮实验换副本文件名
- WinRM 通道注意：EncodedCommand 内层命令 >5.5KB 静默截断（分片写入）；360 秒删落盘 .ps1（内存 EncodedCommand 可用）；Add-Type 被 360 静默阻断（预编译 DLL + LoadFrom 可用）；360 拦 WMI Win32_Process.Create（rc=2）；Git Bash 调 winrs 需 MSYS_NO_PATHCONV=1
- 实验资产保留：work/jsp-connect/SamrAdd360*.java、SamV*.cs、免杀记录/卡巴/kaba.md（同款 KES 环境 JNA 全通对照）

## 9. JSP 壳建号 · 跨进程借刀路径 ✅（2026-11-19，GUI 复核场景衍生）

> 与 §8 的关系：§8 定性的"java 进程内建号不可行"（JNA 1783 / SamR kill / 命令行防火墙）**仍然成立**——本节是绕开 java 进程建号语义的**间接路径**，不构成推翻。

### 攻击链（全程 360 无阻断）
```
冰蝎协议(JSP) → JSP 壳[只写文件] → add.dll(t_jsp2 建号载荷, DirectoryServices)
                                → add_loader.aspx(Assembly.Load(File.ReadAllBytes) 反射加载页, 无 BCL crypto)
→ HTTP 触发 add_loader.aspx → w3wp(IIS, LocalSystem) 进程内建号 → 360 弹窗不阻断(COM/ADSI 通道, t_360ashx2 同款)
→ t_jsp2 入 Administrators ✅
```
- **三证据**：结果文件 aspx_jsp2_result.txt=`USER-CREATED GROUP-ADDED`；`USER=t_jsp2 Enabled=True`；独立验证 `Get-LocalGroupMember` 含 `DESKTOP-EJU536H\t_jsp2 [Local]`（q49）
- **语义转移原理**：360 内核语义监控抓的是 java 进程内的 Net*/建号动作；JSP 壳只做文件写入（java 写 aspx/dll 不触发建号语义，实测无拦），建号发生在 w3wp 的 COM/ADSI 路径（360 对该路径弹窗不阻断）
- **aspx 形态注意**：add_loader.aspx = `Assembly.Load(File.ReadAllBytes)` 无 BCL 加密类（D 盾 b10_loadonly 实测该形态 0 分）；直接 `@Assembly Name="System.DirectoryServices"` 页面编译会报"未能加载程序集"（vm1 实测），必须走 DLL 反射
- **工具**：payload `work/jsp-connect/Wfx3.class`（模板+生成器 gen_wfx3.py，转义层级注意：bash→python→java 双层）；发射器 `jsp_send.php`（base64+AES-128-ECB 一行 POST）
- **GUI 复刻**：冰蝎 JSP 壳的文件管理上传 add.dll + add_loader.aspx 两文件后浏览器访问 add_loader.aspx 即可复现，无需协议客户端
- **网络状态**：本节操作在联网（云查杀在线）状态下完成，360 无动作——跨进程借刀路径同时是"过云查杀"观察对象

## 10. 纯 java 单环境建号 · ADSI COM 通道 ✅（2026-11-19，发散思维首项）

> 实战约束：靶机常只有一个语言环境（仅 Tomcat/JSP，无 IIS/.NET）。§9 借刀链依赖 w3wp，本节在 **java 进程内**直接建号——绕开 §8 已拦的三层（netapi32 1783 / SamR kill / 命令行防火墙），走 **ADSI COM 语义**。

### 技术链
```
JNA(core) → ole32.CoInitializeEx(0) → activeds.dll.ADsGetObject("WinNT://.,computer", IID_IDispatch)
→ IDispatch::GetIDsOfNames / Invoke 晚绑定：
   computer.Create("user","t_jsp3") → user.SetPassword → user.SetInfo
→ ADsGetObject("WinNT://<host>/Administrators,group") → group.Add("WinNT://<host>/t_jsp3,user") → group.SetInfo
→ 全链 HRESULT=0 → t_jsp3 入 Administrators ✅
```

### 三证据（q50）
- 载荷回显 `ADS5 C=h0 ... AD=h0 NI2=h0d9 SI2=h0 OK`（全链 h0，每步诊断码）
- `USER=t_jsp3 Enabled=True`
- 独立验证 `Get-LocalGroupMember Administrators` 含 `DESKTOP-EJU536H\t_jsp3 [Local]`

### 360 行为
- **零动作**（联网态，云查杀在线）：无 1783、无 kill、无弹窗阻断——ADSI COM 语义与 w3wp/PHP 的放行通道一致，**且 360 不区分调用源进程**（这是历史未测的关键假设，本次实证）
- 对比：同 java 进程 JNA NetUserAdd=1783、SamR=kill——**语义层拦截按"API 族"而非"进程"划分，ADSI 族全放行**

### 踩坑清单（COM 编组四坑，逐个修复闭环）
1. GetIDsOfNames 返回值是 HRESULT，dispid 在出参 Memory——误用 hr 当 dispid → BADPARAMCOUNT(8002000e)
2. DISPPARAMS.rgvarg 必须指向**连续 VARIANT 数组**（24 字节步长）而非指针数组 → BADVARTYPE(80020008)
3. IDispatch 参数**倒序**映射（rgvarg[0]=签名最后一参）：Create(bstrClass,bstrName) 传反 → provider EXCEPTION(80020009, EXSRC="Active Directory")
4. JasperLoader 类名缓存：每轮迭代必须换类名（教训 14）
- EXCEPINFO x64：bstrSource@8 / bstrDescription@24，读取可精确定位 provider 报错

### 工具
- `work/jsp-connect/AdsiAdd5.class`（源 AdsiAdd.java/AdsiAdd5.java，换用户名改 `t_`+`jsp3` 两处拼装）
- 发射器 `work/jsp-connect/jsp_send.php`（base64+AES-128-ECB 一行 POST）
- 结果文件 `C:\vt\adsi4_result.txt`；GUI 复刻：冰蝎 JSP 壳"自定义代码执行"等价 java 逻辑即可

## 11. JSP 通杀马 c6（命令执行口径）@ 360 ✅（2026-11-19）

变体 `c6_cmd_full.jsp`（纯 Java AES-128-CBC 零IV + 反射装配 ProcessBuilder(拆拼) + MethodHandle.invokeExact + cmd /c 执行 + base64 回显；无 javax.crypto/defineClass/ProcessBuilder 字面）：

- D 盾 0 条目 / 河马 0/0/1（tid=ef216a5d）同文件闭环
- **360 落盘存活**（Tomcat ROOT 下 4,432B，MD5 16E9383E... 未变）
- **容器冒烟 PASS**：whoami→desktop-eju536h\vm；dir 二次命令通
- 引擎雷区地图（本轮消融）：河马 r29=ProcessBuilder 字面、r31=Runtime 字面；D 盾「执行」=Method.invoke、「执行exec」=Runtime.exec → 唯一空隙=反射装配+MethodHandle
