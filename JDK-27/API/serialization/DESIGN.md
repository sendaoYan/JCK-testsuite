# 跨版本黄金 .ser 序列化兼容库（工单 W3-B）

## 目的

固化若干核心 `Serializable` 类的参考序列化字节流（黄金 `.ser`），校验：

1. **反序列化**：黄金字节流反序列化后，对象 `equals` 固定构造值（真值比对，有鉴别力）。
2. **再序列化**：反序列化得到的对象再序列化，字节流与黄金字节流逐字节一致。
3. **serialVersionUID**：`ObjectStreamClass.lookup(clazz).getSerialVersionUID()` 与黄金 suid 一致。

黄金字节流在 JDK-8（8u372）与 JDK-27（27.0.1）上逐字节一致（见「生成与验证」），
因此同一份黄金库跨两个 JDK 版本稳定，能检出任何破坏序列化兼容性的回归。

## 覆盖的类与构造值

| 黄金文件 | 类 | 固定构造值 | serialVersionUID |
|---|---|---|---|
| `Date.b64` | `java.util.Date` | `new Date(1700000000123L)` | `7523967970034938905L` |
| `Currency.b64` | `java.util.Currency` | `Currency.getInstance("USD")` | `-158308464356906721L` |
| `UUID.b64` | `java.util.UUID` | `UUID.fromString("00112233-4455-6677-8899-aabbccddeeff")` | `-4856846361193249489L` |
| `URI.b64` | `java.net.URI` | `URI.create("https://example.com:8443/a/b?q=hello%20world#frag")` | `-6052424284110960213L` |
| `ArrayList.b64` | `java.util.ArrayList` | `[alpha, beta, gamma]` | `8683452581122892189L` |
| `HashMap.b64` | `java.util.HashMap` | `{one=1, two=2, three=3}` | `362498820763181265L` |
| `TreeMap.b64` | `java.util.TreeMap` | `{a=1, b=2, c=3}`（自然序） | `919286545866124006L` |
| `File.b64` | `java.io.File` | `new File("golden.txt")` | `301077366599181567L` |
| `Color.b64` | `java.awt.Color` | `new Color(255, 128, 64)` | `118526816881161077L` |
| `BigInteger.b64` | `java.math.BigInteger` | `new BigInteger("123456789012345678901234567890")` | `-8287574255936472291L` |
| `BigDecimal.b64` | `java.math.BigDecimal` | `new BigDecimal("12345.6789")` | `6108874887143696463L` |
| `Pattern.b64` | `java.util.regex.Pattern` | `Pattern.compile("a+b*c?")` | `5073258162644648461L` |

## 选型原则（避免跨版本漂移）

只选序列化形态由公开字段/规范固定的类，字节流在 JDK-8 与 JDK-27 之间逐字节相同：

- `Date` 只写一个 `long` 时间戳（1.1 起废弃字段已剔除）；`UUID` 只写两个 `long`；
  `URI`/`Currency`/`Pattern` 只写规范字符串（+ `Pattern` 的 `flags` int）。
- 集合类写 `size` + 元素，不写内部容量：`ArrayList` 写 `size`+元素，`TreeMap` 写 `size`+中序条目，
  `HashMap` 写 `loadFactor/threshold/buckets/size/entries`（JDK-8 与 27 序列化形态严格兼容）。
- `Color` 写 `falpha/value/cs/frgbvalue/fvalue`，`cs` 为 sRGB 单例，跨版本稳定。
- 刻意排除序列化形态含实现细节或平台差异的类：`String`（紧凑字符串在 JDK-9 改版）、
  `HashSet`/`LinkedHashMap`（内部容量与顺序敏感性更高，此处仅作覆盖取舍，非不可测）。

## File 的平台分隔符说明

`java.io.File.writeObject` 在末尾以 `writeChar` 写入平台 `separatorChar`
（Linux `'/'`、Windows `'\\'`）。黄金文件按 Linux `'/'` 形式存储；`SerializationGoldenTest.normalize`
在比较前把结尾分隔符归一到当前平台分隔符，其余字节必须一致，因此同一份黄金库在 Linux 与
Windows 都成立。构造值选用不含路径分隔符的单段文件名 `golden.txt`，使「结尾分隔符」成为唯一
平台差异字节（否则路径内的分隔符也会随平台改写）。

## 生成与验证方法

黄金字节流按上表「固定构造值」用 `ObjectOutputStream` 序列化、base64 编码后入库。入库前做了
两项逐字节核验（在 JDK-8 8u372 与 JDK-27 27.0.1 上各跑一遍）：

1. 同一构造值在双 JDK 上的序列化字节流完全一致（12/12 类逐字节 diff 相同）；
2. 每类的「反序列化 → 再序列化」字节级往返一致（含 HashMap/TreeMap 等带内部状态的集合类）。

因此同一份黄金库跨两个 JDK 版本稳定。上表的构造逻辑与 `SerializationGoldenTest.main()` 中
的 `verifyStream(...)` 期望值一一对应；要重算某一类，只需用表中构造值再序列化一次并与对应
`golden/<Name>.b64` 比对。

## 负向自检

`SerializationGoldenNegativeTest` 证明校验有鉴别力（非真空断言）：

1. 翻转 `Date` 时间戳最低字节 → 反序列化仍得 `Date`，但 `getTime()` 漂移，被 `equals` 拒收。
2. 翻转 `ArrayList` 末元素 `"gamma"` 的倒数第 2 字符 → 列表漂移为 `"gamla"`，`equals` 不一致。
3. 篡改类描述符类名首字符 → `readObject` 抛 `ClassNotFoundException`/`IOException`。
4. 非 `Serializable` 的 `Object`：`ObjectStreamClass.lookup` 返回 `null`（无 SUID），直接序列化抛
   `NotSerializableException`。

## 运行

```bash
export JAVA_HOME=~/JDK/binary/temurin/jdk-27.0.1.0.2+1
/data/yansendao/JDK/tools/jtreg/jtreg-8.3/bin/jtreg -jdk:$JAVA_HOME -dir:$PWD API/serialization
```

JDK-8 同理，把 `JAVA_HOME` 换成 `~/JDK/binary/temurin/jdk8u372-b07`、`-dir:../JDK-8`。
