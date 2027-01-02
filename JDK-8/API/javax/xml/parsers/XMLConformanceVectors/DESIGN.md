# XMLConformanceVectors — 设计案（W3-D：W3C XML 向量）

## 1. 目标
以 W3C XML 1.0 一致性向量（输入矩阵）驱动 JAXP 黑盒行为断言，覆盖
`javax.xml.parsers.SAXParser` / `DocumentBuilder`（DOM）与 `org.xml.sax`
错误上报路径，验证两类 JDK 8 / 27 上 well-formedness、非法字符、字符引用/实体、
命名空间、DTD 有效性的一致行为。

## 2. 向量矩阵
| 类别 | 向量 | 期望 |
|---|---|---|
| WFC（well-formedness） | 结束标签不匹配 / 未闭合元素 / 多根 / 根后文本 / 重复属性 / 属性引号未闭合 / 非法元素名 / 未声明前缀 | SAX+DOM 均抛 SAXParseException 且 line/col>0 |
| 非法字符（Char [2]） | 内容控制字符 \u0001 / 属性控制字符 / U+FFFF / U+FFFE / 文本中 "]]>" | SAXParseException；U+FFFD 合法 |
| 字符引用 | &#65; &#x41; &amp; &lt; &gt; &quot; &apos; | 解码为 AA&<>"' |
| 字符引用非法值 | &#0; / &#x110000; | SAXParseException |
| 实体 | 未定义实体 &foo; | SAXParseException |
| 实体解析 | 外部实体经 EntityResolver 替换 | 文本注入 characters() |
| 命名空间 | 声明前缀绑定 URI | startElement uri 正确 |
| DTD 有效性 | 符合内容模型 / 违反内容模型 | 前者通过；后者 error() 非致命 |

## 3. 断言纪律
- 所有断言黑盒、无自比较、无恒真；每个向量经 SAX 与 DOM 双入口验证。
- 只断言异常类型与 line/column>0，不断言实现相关的 message 文本，跨 JDK 稳定。
- JAXP 为两 JDK 强制模块，无能力缺失，不需 SkippedException。
