# JSP 木马层免杀 — 命令壳（c6）与响应加密版（c6e）

## 一、通杀马

| 项 | c6（已三机验证） | c6e（响应加密，三机待验） |
|---|---|---|
| 文件 | `downloads\dshield-tests\c-probe6\c6_cmd_full.jsp` | `downloads\dshield-tests\c-probe7\c6e_cmd_encresp.jsp` |
| MD5 | `16E9383E0DE8A0F2D839E3B4F6E6DF32` | （新文件，台账记） |
| 协议 | POST body = base64(AES-128-CBC 零IV(命令))，响应 = **base64(明文输出)** | 同请求；响应 = **base64(AES-128-CBC 零IV(输出))——双向密文** |
| 客户端 | `work\jsp-connect\c5_send.php` | `work\jsp-connect\c6e_send.php` |
| 功能口径 | **命令执行**（cmd /c 任意命令，回显 base64） | 同 c6 |

## 二、检测结果

| 引擎 | c6 | c6e |
|---|---|---|
| D 盾 | **0 条目** | **0 条目** |
| 河马在线 v27 | **未检出**（0/0/1，tid=ef216a5d） | **未检出**（0/0/1，tid=a482a872） |
| 360（vm1） | ✅ 存活 + 冒烟（whoami→desktop-eju536h\vm，dir） | ⏳ 待验 |
| 火绒（vm2） | ✅ 存活 + 冒烟（whoami→desktop-eju536h\len，ver） | ⏳ 待验 |
| KES（vm3） | ✅ 存活 + 冒烟（whoami→desktop-2abiupi\administrator，ver，echo&&hostname） | ⏳ 待验 |
| 本地全链 | ✅ C5Test（PHP 加密→Java 解密→执行→回显） | ✅ C5Test3（加密响应→PHP openssl 解密对拍一致） |

## 三、设计（为什么免杀）

```
request.getReader().readLine()          ← getReader（河马规则 A 语境，避开 getInputStream 规则 B）
→ java.util.Base64 解码
→ Pd7() 纯 Java AES-128-CBC 零IV 解密   ← S 盒运行时生成（GF(2⁸)+仿射），无 javax.crypto 字面
→ 明文 = 命令字符串
→ 反射装配 "java.lang.Pro"+"cess"+"Builder"（getConstructor().newInstance()，0 分）
→ MethodHandle：findVirtual("star"+"t") / asType / invokeExact（避开 D 盾 Method.invoke 规则）
→ getIn+"putStream"（同 MethodHandle 链）
→ 读输出 → [c6e: Pe7() AES 加密轮（SrF/SuF/McF/Eblk + PKCS7）] → base64 回显
```

| 段 | 规避的规则 |
|---|---|
| `getReader` | 河马 r94_reflect 规则 B 盯 `getInputStream`（任何读体必中）——getReader 走规则 A 语境且缺 putValue/pageContext 要件 |
| 纯 Java AES | D 盾对 javax.crypto/Cipher 的加密链判定；S 盒常量特征 |
| **反射装配 + 拆拼** | 河马 `jsp_r29_processBuilder`（YARA 盯 `ProcessBuilder` 字面）——运行时成型 |
| **MethodHandle.invokeExact** | D 盾「执行」规则 = **`Method.invoke`**（s2/s4 消融实证）——invokeExact 不在规则内 |
| 无 `Runtime` | 河马 `jsp_r31_runtime`（YARA） |
| try/catch(Throwable) | JSP scriptlet 里 invokeExact 声明抛 Throwable，不捕获会 Jasper 编译失败 |

## 四、引擎雷区地图（本项目消融实证，JSP 命令执行）

| 引擎 | 规则 | 触发物 | 分值/判定 |
|---|---|---|---|
| 河马 | `jsp_r29_processBuilder` | `ProcessBuilder` 字面 | SUSP |
| 河马 | `jsp_r31_runtime` | `Runtime` 字面 | BLACK |
| D 盾 | 「执行」 | `Method.invoke` 反射调用 | 2 分 |
| D 盾 | 「执行exec」 | `Runtime.exec` | 1 分 |
| D 盾 | （无效） | `Class.forName`、`getConstructor().newInstance()`、`MethodHandle.*` | 0 分 |

**唯一存活空隙 = 反射装配（拆拼）+ getConstructor/newInstance + MethodHandle.invokeExact**。

## 五、踩坑

1. **JasperLoader 类名缓存**：同名 payload 类只 define 一次，重复发必报 LinkageError duplicate class definition——**每个迭代变体必须换类名**（JSP 文件名即类名）
2. **Throwable**：`invokeExact` 抛 Throwable，scriptlet 必须 `try{...}catch(Throwable t){}` 否则 Jasper 编译失败
3. 冒烟首次无响应常是 Tomcat 启动瞬间——等 8080 LISTEN 后再发
4. vm2 的 IIS 与 phpstudy Apache 抢 80——JSP 用 Tomcat 8080 无冲突；ashx 则需 IIS 重绑 886x 端口

## 六、复现

```
1) D 盾 → 0；河马 zip 上传 → 0/0/1
2) 虚机部署 C:\tomcat9\webapps\ROOT\ → 启动 Tomcat（Bootstrap start）
3) php c5_send.php http://<host>:8080/c6_cmd_full.jsp whoami   → 输出用户名
4) c6e 用 c6e_send.php（自动解密响应）
```
