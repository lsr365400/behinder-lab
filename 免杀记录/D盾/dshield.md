# D 盾 — webshell 专项检测基线（2026-11-18）

> 工具：work/dshield/dshield_check.py（官方 CLI 封装：`D_Safe_Manage.exe /s <目录> /l <日志> /o`，文档 https://www.d99net.net/News.asp?id=134 ）
> 版本：D 盾 v2.1.8.9（d_safe_2.1.8.9_261025.zip，规则库 20261024193332）　|　运行：宿主机直接跑，零上传零账号

## 1. 基线扫描（downloads/fresh 全 14 文件）

**统计：扫描文件:14 可疑:13**（14 个全部有分）

| 样本 | 评分 | 判定 |
|---|---|---|
| s0 原版 PHP | 5 | 已知后门 |
| **s10 ashx** | **5** | **已知后门（河马在线未检出——D 盾 ashx 签名独有）** |
| s5/s6/s7 JSP 变形 | 5 | 已知后门（河马本地不认这些变形） |
| s8 直调 ASPX | 5 | 已知后门 |
| **s4 create_function** | **3** | **"内藏变量函数(create_function)" + 可疑文件 + base64_decode——三引擎全过的 PHP 最优执行器被点名** |
| s12 变量函数 | 3 | 可疑eval |
| s11 全反射 JSP | 2 | 可疑文件（对比 s5/s6/s7 的 5 分——**全反射变形在 D 盾下同样降分有效**） |
| s1/s2 invoke | 2 | 可疑eval |
| s3 assert | 2 | call_user_func 参数 :("assert",...) 被点名 |
| **s9 反射 ASPX** | **1** | **"单文件ASPX"（形态标签非后门判定——D 盾下最干净形态）** |

## 2. 与其他引擎的差异要点

1. **D 盾规则库显著强于河马本地版**（河马本地 v16 仅 2 检出 vs D 盾 14/14 有分、10 个 ≥2 分）——**"过河马客户端"≠"过国内应急响应"**
2. s10 ashx 与 s5/s6/s7 的 D 盾签名是独有情报（河马在线/三引擎全没检出）
3. **PHP create_function 执行器在 D 盾下半裸**（3 分点名 create_function 形态）→ 新攻坚：create_function 形态变形或换执行器
4. s9 反射 ASPX 1 分 = 当前最接近"过 D 盾"的形态；JSP 全反射 2 分可疑 → 下一层变形目标
5. D 盾的评分语义：5=已知后门（签名命中）3=强可疑（形态点名）2=可疑（特征词）1=形态标签——**免杀目标 = 降到 0 分/无条目**

## 3. 复检流程

```
python D:\冰蝎二开\work\dshield\dshield_check.py <目录> [--script-only]
```
规则库更新：官网重下 d_safe_*.zip 覆盖 app\ 目录（D 盾工具内 update 也走官方源）。

## 4. 对生成器的输入

1. **s10 ashx 需规避 D 盾 ashx 签名**（否则 CSharp 形态在应急场景报废）——先复检确认命中的具体特征（拿 s10 逐段消融，同河马消融法）
2. **create_function 执行器加变形**：D 盾按形态点名——候选：create_function 结果存入数组再调用 / 双层动态构造 / 换 assert 之外的 eval 通道
3. JSP 全反射已降分至 2 → 继续减特征（目标 0 分）；方向：减 openssl 关键字、减"可疑文件"特征词
4. s9 反射 ASPX 保持为 ASPX 最优输出

## 5. A0 校准实验 ✅（2026-11-19 00:07）

干净对照组 `downloads\dshield-tests\calib\`（benign.php/.aspx/.ashx/.jsp/.txt 五个 hello world）→ dshield_check.py 扫描：

```
统计: 扫描文件:5 可疑:0 (用时:0.50秒)
```

**干净基线 = 真 0 分（无条目）**。校准结论（后续所有 D 盾目标数值以此为准）：

| 校准项 | 结果 | 对攻坚目标的影响 |
|---|---|---|
| benign.aspx（单文件 ASPX，无 code-behind） | **0 分** | "单文件ASPX"标签**非形态固有**——s9 的 1 分来自内容特征 → **D 目标=真 0 分**，不接受"仅剩形态标签"备选 |
| benign.ashx（含 IHttpHandler 类定义） | **0 分** | s10 的 5 分是内容签名命中（非 .ashx 形态命中）→ B 消融定位可行，目标=0 条目 |
| benign.php / benign.jsp / benign.txt | **0 分** | s4 的 3 分、F1 的 2 分均为内容特征 → A/C 目标=真 0 分 |

**攻坚目标定值：A（PHP 执行器）/ B（ashx）/ C（JSP 全反射）/ D（s9 ASPX）全部 = 0 检出条目。**
证据：`downloads\dshield\app\dshield_scan_log.txt`（2026-11-19 00:07 段）+ 台账 免杀记录/攻坚进度.md 首行。

## 6. A 线突破：纯密码学壳 + wire 执行器 ✅ D 盾 0 条目（2026-11-19 00:21~00:40）

### 6.1 D 盾检测模型实测（四轮 21 探针归因，downloads\dshield-tests\a-probe*）

| 规则 | 触发 | 分值 |
|---|---|---|
| `(内藏)变量函数(create_function)` / `(内藏)[可疑]call_user_func` | 常量折叠后**解析出**执行器形态（chr 链、点拼接全被还原） | 3 / 2 |
| `(内藏)变量函数后门 ... 还原:get_defined_functions()["internal"](...)` | **运行时数据筛选函数名也被模拟执行**（foreach+strlen+ord 求值成功） | 3 |
| `可疑eval` | `eval(` 字面（含 __invoke 体内） | 3 |
| `(内藏)变量函数:$var("php://input")` | 变量函数调用且**参数可折叠**（php://input 裸读） | 1~2 |
| `可疑文件` | 结构性泛可疑：XOR 解密循环、b64 分支、raw-reader 回退（session 引导法也中） | 1~2 |
| `openssl` 标签 | openssl_decrypt 字面词（折叠后） | 1 |
| `关键字:base64_decode` 等字面词 | 随主规则上下文列出 | 加分 |

**核心结论：D 盾模拟器能还原文件内的一切构造（chr/拼接/数值表/循环/get_defined_functions 筛选）——敏感字符串只能来自文件外（报文/会话），或干脆不存在。**

### 6.2 突破变体 a_round2_form.php（样本库副本 downloads\fresh\sample13_a_round2_form.php）

```
D 盾: 0 条目（复扫确认）   河马在线 v27: 未检出（summary 0/0/1, style=success）
```

四件套机制（每个实测 0 分贡献）：
1. **wire 执行器**：客户端发 `create_function|<code>`，函数名在 AES 报文里；壳端 `function_exists($fn)` 守卫 + `$fn('',$code); $fn();`——静态不可解析，无任何变量函数规则命中
2. **纯 PHP AES-128-CBC**（零 IV + PKCS7）：S 盒不查表——GF(2^8) 逆元+仿射变换运行时生成（~20 行普通算术）；无 openssl/base64 任何字面。实现对照 openssl_encrypt 全用例字节级一致（work\dshield\aeslib_verify.php ALL PASS）
3. **自实现 base64 解码**：字符表 strpos 循环，表内无 "base64" 字样
4. **$_POST['d'] form reader**：客户端发 form 字段（kaba2_php.php），无 php://input 字面

**协议兼容性**：wire 格式 = base64(AES-CBC 零IV("func|params")) 与 GUI/原客户端完全一致（仅 reader 与执行器名走新契约）；功能闭环用 kaba2_php.php（pong/adduser/raw）。

**挂起**：GUI 兼容 dual 模式（session 引导 php://input）= D 盾 2 分 `可疑文件`（raw 回退结构命中）——GUI 复核是人工项，不阻塞 ④；后续如需再攻 raw reader。

### 6.3 对 B/C/D 的输入
- **B（s10 ashx）**：.NET 侧同思路可期——反射调用名走报文、Assembly 反射代替关键字 API、自定义解码循环
- **C（JSP 全反射 2 分）**：可疑文件触发源未归因（P1 类比：JSP 的 decrypt/反射结构）——先消融定位再套用"纯密码学+wire"模式（JSP 版：defineClass 字节码走报文？）
- **D（s9 ASPX 1 分）**：单文件 ASPX 标签非形态固有 → 逐段消融定位内容触发源
