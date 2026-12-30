# 配套工具（在仓库 tools/ 下，本 skill 直接引用，不复制）

- `tools/enumerate_api.py` — 枚举 JDK 二进制里所有非 private 类型（含内部包，JDK8_JARS 已含 tools.jar/sa-jdi/ext），产出覆盖缺口。步骤 1「枚举定位」用它。
- `tools/gen_jdk8_gap_struct.py` — 给 JDK-8 缺口类型批量生成结构覆盖目录（白盒反射断言）。
- `tools/analyze_api_coverage.py` / `tools/CovTools.java` — 覆盖率分析。
- `tools/build-native.sh` — 编译 native .so（JNI/JVMTI），产 `build/native/{jdk8,jdk27}-<arch>`。

用法细节见各脚本头部注释。
