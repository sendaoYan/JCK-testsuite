# 契约覆盖清单（逐类套用，逐项勾选，不凭记忆）

happy-path 冒烟不构成 conformance 证据。每类按下面维度逐项覆盖：

## 构造器 / 工厂
- 所有重载 + 参数边界（负/0/NaN/±Inf/MIN_VALUE/null）+ 精确异常类型 + 合法边界可用。

## null 语义
- null 参数是否合法；null 返回值歧义（缺失 vs 映射到 null）；默认方法/callback 对 null 的专门分支。

## 视图 / 迭代器 / 活对象
- 写通道全量（iterator.remove / remove / removeAll / retainAll / clear）、fail-fast CME、未 next 先 remove→ISE、空迭代器 next→NSEE、`setValue`/`set` 返旧值、`toArray` 契约（引用复用/null 终止符）、只读视图 add→UOE。

## 默认方法 / 回调
- 函数**何时被调用**（副作用计数器证明「已存在不调」「absent 不调」）；返回 null 语义（删/不插入）；异常中继（原始异常对象透传、无副作用）。

## 状态不变量
- 删除/失败操作后逐项验证其余映射；clear 后逐 key 验证。

## 跨实现契约
- equals/hashCode/compareTo 跨实现对称（如 HashMap vs TreeMap/LinkedHashMap）；toString/entry.toString 对 null 安全。

## 序列化 / clone
- Serializable → serialVersionUID + round-trip（含 null 元素、复活后可操作）；Cloneable → clone 浅拷贝 + 结构独立。

## 边界交叉
- 容量×负载、null×扩容、碰撞×树化、迭代×修改、并发类的多线程一致性。

## 子类 / 扩展性
- 覆写 size/isEmpty/get 后默认方法/操作不异常。

## 资源释放
- clear/close 后 WeakReference 可回收（有界 GC 重试，不挂死）。

## 权威来源
- javadoc 异常契约 + `~/git/jdk8u-dev`/`~/git/jdk`/`~/git/jdk25u-dev` 的 `test/jdk` 回归 + `~/JDK/testsuite/jck8b/JCK-runtime-8b/tests/` 的边界值表/等价类矩阵。**逐项勾选，不凭记忆。**

## 深化流程
读现有测试 → 枚举该类型完整公开 API → 对照权威逐项勾 P0/P1/P2 → 更新 DESIGN.md → 深化 `<Simple>Test.java` → jtreg 验证 → 提交（带路径）。
