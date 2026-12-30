---
name: spec-to-conformance-test
description: 从 Java SE 规范（JLS/JVMS）或 API 文档生成 jtreg 一致性测试用例，按契约维度做白盒+黑盒覆盖，跨 JDK/跨平台稳定。
---

# Spec → Conformance Test

把一段规范（JLS/JVMS 章节、API javadoc）转成 jtreg 一致性测试用例。目标是对标 JCK 的 **conformance 证据**，不是 happy-path 冒烟。

## 两种输入，两种产出

**A. 语言/VM 规范（JLS / JVMS）**
- 产出 `JDK-{27,8}/JLS/<章>/<节>/<Case>Test.java` 或 `.java`/`.jasm`/`.jcod`（负例）。
- 正例：`@run main` 跑字节码/行为断言；负例：`@compile/fail/ref=<Case>.out -XDrawDiagnostics <Case>.java`，`.out` 用真实 javac `-XDrawDiagnostics` 输出逐字节固化。
- 每类边界/负例都要，不只是 happy path。

**B. 导出 API（java.* / javax.* 用户会读的）**
- 行为测试优先导出/文档化 API（lang/util/io/nio/time/stream/concurrent/math/text/regex/net/security 等）；内部包（com.sun.*/sun.*/jdk.internal.*）只做结构覆盖、用户不读、行为化价值低。
- 流程：**先写 DESIGN.md 再写测试**，白盒黑盒合并到同一 `<Simple>Test.java`。

## 标准流程（每个目标类/章节走一遍）

1. **枚举定位**：`tools/enumerate_api.py` 列出缺口/未覆盖类型；挑要深化的目标。
2. **DESIGN.md**（与 `<Simple>Test.java` 同目录，四部分）：
   1. API 提供哪些功能（构造/操作/查询/转换，按方法分组）
   2. Java 用户如何使用（构造/工厂 + 每个方法典型调用 + 组合链路）
   3. 开源代码实际用法调研（GitHub 真实项目 Spring/Guava/Commons/Netty + JDK `test/jdk` + 源码仓；给 2-5 个片段并标注来源，**不凭记忆编造**）
   4. 测试用例设计 + 自动化实现（从 1-3 推导场景，指向 `<Simple>Test.java`）
3. **写测试**：白盒结构（反射/形态）+ 黑盒行为（实例化 → 多步组合操作 → 断言可观察行为）。分区 `testWhiteBox()`/`testBlackBox()`，不另开 BehaviorTest，不删已有白盒。
4. **契约覆盖**：套用 `references/contract-coverage-checklist.md`，逐项勾选，不凭记忆。
5. **负例 + 诊断基线**：编译期负例用 `@compile/fail/ref`，`.out` 用真实 javac 生成。
6. **验证**：jtreg 跑（JDK-8 用 `JTREG_JAVA=jdk-17.0.7+7`），双侧 JDK 都要过。

## 硬性纪律

**行为权威**：JDK 源码仓 `~/git/jdk8u-dev` / `~/git/jdk25u-dev` + JDK 自带 `test/jdk` 用例；**勿凭记忆**（JDK-8 与 27 行为有差异）。

**确定性**：固定输入、迭代时排序（不断言 HashMap 迭代顺序）、固定 Locale/TimeZone、不依赖墙钟（固定 Instant/Clock）、不 sleep。

**健壮性（硬性）**：
- 多次运行一致（幂等，不依赖墙钟/随机/无序迭代/gc/默认 Locale-TimeZone-Charset）
- 多用例并跑一致（不改全局 System 属性/默认时区；临时文件独立目录并清理；不绑端口/不真联网/不留非 daemon 线程/不 System.exit）
- 跨平台一致（不硬编码分隔符/换行；标准 charset 必有；浮点断容差非位相等；不依赖 getenv/ProcessBuilder/平台专属 FS 属性）

**修复纪律（见 references/flaky-and-platform.md）**：
- 并发/flaky 用**带 deadline 的 retry 循环**（确定性），禁止裸 `sleep` 压概率；注释只写代码真实做的事。
- 断言类修改前先**探测真值**（javap/反射/实际运行），不假设。
- 提交前自检：① 根因已定位 ② 修复确定性 ③ 注释==代码 ④ 在失败的那个平台/JDK 实测通过。

## 提交

- commit 带路径（`git add <具体文件>`，不 `git add -A`，避免混入别 agent 的改动）。
- commit message 末尾加 `Co-Authored-By: Claude Code <noreply@anthropic.com>`（见会话 system-reminder；若用户自己的规则说不要，以用户规则为准）。

## 参考

- `references/contract-coverage-checklist.md` — 逐契约维度覆盖清单
- `references/flaky-and-platform.md` — 竞态修法 + 跨 JDK/跨平台差异与踩坑
