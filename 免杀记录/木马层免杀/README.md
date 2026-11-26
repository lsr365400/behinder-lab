# 木马层免杀文档库（按语言分类）

> 定位：**木马层（文件本体）免杀**的交付文档——每个语言一份，记录通杀马的设计、检测结果与复现方法。
> 与流量层（协议特征/响应加密外的请求形态改造）区分：本库只覆盖"文件落盘能否被引擎静态放行"及配套功能验证。
> 口径（2026-11-19 用户拍板）：一个马通杀各杀软 = 同一文件过 D 盾 + 河马在线 + 360/火绒/KES 三机静态放行，功能验收 = 命令执行（或建号，按形态标注）。

## 通杀马状态总表

| 语言 | 通杀马 | D 盾 | 河马 | 360 | 火绒 | KES | 功能口径 | 状态 |
|---|---|---|---|---|---|---|---|---|
| **PHP** | `a_round2_form.php` | 0 | 0/0/1 | ✓ | ✓ | ✓ | 三机建号 | ✅ 全绿 |
| **JSP** | `c6_cmd_full.jsp` | 0 | 0/0/1 | ✓ | ✓ | ✓ | 命令执行 | ✅ 全绿 |
| **JSP** | `c6e_cmd_encresp.jsp`（响应加密版） | 0 | 0/0/1 | ⏳ | ⏳ | ⏳ | 命令执行 | 🔶 三机待验 |
| **CSharp** | `b_round2_pure.ashx`（建号型） | 0 | 0/0/1 | ✓建号 | ✓建号 | ✓静态 | 建号 | ✅ 全绿（KES 建号挂起） |
| **CSharp** | `d3_ashx_strong.ashx`（命令型） | 0 | 0/0/1 | ✓ | ✓ | ✓ | 命令执行 | ✅ 全绿 |

## 目录指引

| 语言 | 文档 | 通杀马 |
|---|---|---|
| PHP | [PHP\PHP-纯密码学壳.md](PHP/PHP-纯密码学壳.md) | a_round2_form.php（wire 执行器 + 纯 PHP AES + form reader） |
| JSP | [JSP\JSP-命令壳与响应加密.md](JSP/JSP-命令壳与响应加密.md) | c6 / c6e（反射装配 ProcessBuilder + MethodHandle + 纯 Java AES） |
| CSharp | [CSharp\CSharp-ashx双形态.md](CSharp/CSharp-ashx双形态.md) | b_round2_pure.ashx（Assembly.Load 建号）+ d3（命令执行） |
| 通用 | [通用\引擎雷区地图与对抗教义.md](通用/引擎雷区地图与对抗教义.md) | 三引擎规则颗粒度 + 五条通用教义 |

## 五条通用教义（摘要，详见通用文档）

1. **敏感串清零**：eval/create_function/base64_decode/openssl/php://input/ProcessBuilder/Runtime/Process.Start 等字面一律不在文件里——执行器名与代码走加密报文（wire）
2. **纯密码学实现**：S 盒运行时生成（GF(2⁸) 逆元+仿射），无任何内置 crypto 类与常量表——BCL/javax.crypto 加密类单独即 2 分、与执行链组合即 5 分签名
3. **reader 选择**：PHP `$_POST['d']` / JSP `getReader` / ASPX `BinaryRead`——避开 php://input 可折叠形态与 getInputStream（河马规则 B）
4. **执行器防线**：D 盾模拟器可还原文件内一切构造（chr 链/拼接/循环/get_defined_functions），网络报文不可折叠 → wire 执行器（PHP `function_exists($fn)`）
5. **反射装配 + 拆拼**：类名/方法名/程序集强名全部字符串拆拼，运行时成型；JSP 用 MethodHandle 避开 D 盾「执行」规则（Method.invoke）

## 维护规则

- 任何变体改动（壳内代码变化）→ D 盾 + 河马**必须重扫**；原本三机验证过的不自动继承（文件 MD5 变了）
- 新语言/新形态 → 在对应语言文件夹新增文档，并更新本 README 总表
- 证据指针格式：台账行 / tid / 虚拟机验证输出（q 文件）
