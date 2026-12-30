# 竞态修法 + 跨 JDK/跨平台差异

## 并发/flaky 修法（确定性，禁止裸 sleep 压概率）

**通用优先级**：poll 目标状态（带 deadline）> latch 放 blocking 之后 > 断言放宽到硬不变量。

**阻塞 I/O 的 settle 竞态**：阻塞在 native 的线程 `Thread.getState()` 是 `RUNNABLE`（不是 WAITING），Thread.State 轮询识别不了。正确修法：**每次全新 channel + settle(300ms) + 触发 + join，拿到期望异常才 break，最多 5 次 retry**；循环外统一断言异常类型；额外断言（isOpen/interrupt flag/alive）移入成功分支。别用 `sleep(300)` 单发 + 注释谎称 "retried"。

**连接就绪竞态**：`SocketChannel.open(addr)`（阻塞 connect）返回不保证 server 端 select() 立即可见（Windows 尤其）。用 poll `selectNow()` 直到 ==1（带 deadline），别断言单次 `selectNow()==1`。

**其它已知竞态族**：
- cancel() interrupt 与 release 竞态 → 阻塞在永不释放的 latch 上，interrupt 成为唯一解阻塞途径。
- 异步 onSubscribe 派发 → 加 subscribed latch，使用前 await。
- getDelay 调度延迟 → 只保留硬上界 `remaining<=N`，删 `>0`。
- isDone() 与 latch → 中间加 `f.get(5s)` 阻塞到真正完成。
- 加密"应解密失败" → 断言写成 `结果≠明文 || 抛 BadPaddingException`，不只赌异常。

## 运行层 vs 测试层（环境问题只动运行层）

- **`-Xms` 冲突**：sweep 运行层 `-javaoption:-Xms1024m` 与 `@run -Xmx64m`（OutOfMemoryErrorTest）冲突 → JVM 报 "Initial heap size larger than max"。修运行层脚本去掉 `-Xms` 只留 `-Xmx`，不改用例。
- **locale**：`LANG=zh_CN.UTF-8` + `LANGUAGE=zh_CN` 会让 javac "N errors" 本地化。Linux 运行层 `export LANG=en_US.UTF-8; unset LANGUAGE`；`@compile/fail/ref` 测试自身加 `-J-Duser.language=en -J-Duser.country=US`（跨平台稳定）。
- **tmpfs inode**：`/tmp` inode 被别的用户占满 → 一堆 `FileSystemException: No space left`。运行层把 `-w/-r` 和 `-Djava.io.tmpdir` 指向根盘。
- **Xvfb stale socket**：`[ -S /tmp/.X11-unix/X97 ]` 会误判 dead display。用 `DISPLAY=:97 xdpyinfo` 探测真伪，再 `setsid Xvfb ... &` 重启。
- **headful/sound**：无音频设备 → ALSA null PCM（`pcm.!default { type null }`）+ `-e:ALSA_CONFIG_PATH`。

## 结构断言漂移（jdk8u372 → jdk8u502 → jdk-8.0.512.9-hotspot）

- JavaCC 生成类（com.sun.tools.example.debug.expr 等）内部名漂移：`jj_3R_107..155` 仅 372、`readFullyAt`→`readAt/readNBytesAt`、`ASCII_UCodeESC_CharStream`→`JavaCharStream`、`getMessage`→`initialise`。修法：精确名改**模式断言**（`anyMatch(ms, "jj_3R_\\d+")` / `hasCtorEnding(c,"CharStream")`），保留公开 API 精确断言。
- `_get_delegate` 从不是 CORBA.Object 的方法（是 `_get_interface_def`/`_get_policy`）；断言真实存在的方法。
- serialVersionUID 用 `ObjectStreamClass.lookup(...).getSerialVersionUID()` 实测，不硬编猜。
- 内部包白盒断言改子集 + 去 final（jdk8u502 加成员/static→final 漂移）。

## 跨平台（Windows 尤其）

- Windows 无 `sun.tools.attach.LinuxAttachProvider`（Linux 专属）→ 加 `@requires os.family == "linux"`。
- Windows ACL：`setAcl` 只留 READ_DATA 的 ALLOW 条目会去掉 READ_CONTROL → 后续 getAcl() AccessDeniedException。ALLOW 条目补 READ_ACL/READ_ATTRIBUTES，断言放宽为「含 owner 的 ALLOW 条目」（Windows 会规范化 ACL）。
- Windows GBK 码页 → `@compile/fail/ref` 加 locale 参数（见上）。
- .jasm/.jcod 对 CRLF 敏感 → `.gitattributes` 钉 `eol=lf`；.ps1/.bat 钉 `eol=crlf`。
- helper javac/java 默认 16GB heap 撞低 commit → `-e:JAVA_TOOL_OPTIONS=-Xmx512m` 钳制。

## 本机拓扑提醒

本机就是 taoyuanming（10.59.44.174），Windows 反向隧道直连 `printf "%s\r\n" "<cmd>" | nc 127.0.0.1 4444`（别 `ssh taoyuanming`，会走 jump 链连自己）。
