#!/usr/bin/env bash
# scan-vacuous.sh —— 真空/弱断言扫描器（review 修复的提交前硬门槛）
#
# 用法: tools/scan-vacuous.sh [root...]      # 默认扫 JDK-8 JDK-27
#
# 目标：把「复审反复返工」的根因之一——真空断言/静默 PASS——变成一条可重复的机器检查。
# 每次提交 review 修复前必须跑一遍，P0 类命中要么改真断言/抛 SkippedException，要么加入
# tools/scan-vacuous.whitelist 并注明理由，否则不得 commit。
#
# 分类（严重度递减）：
#   P0  capability-silent-pass   : check(true, "...unavailable/degraded/not available...")
#                                   —— 环境缺能力时静默 PASS，覆盖信号不可信，应抛 jtreg.SkippedException
#   P0  silent-return            : check(true, ...); return;  出现在主流程（非 checkField 的 check(false) 兜底对）
#   P1  literal-true             : 全部 check(true, ...)（含合法的 catch「未抛异常」标记，需人工过一眼）
#   P1  weak-final               : != null / size()>=0 / length()>=0 作为唯一断言
#   P1  fake-counter             : passed += <数字> 假计数
#   P1  unsupported-review       : check(true, "...unsupported/not supported...")
#                                   —— 绝大多数是 catch 内「预期 UnsupportedOperationException/IAE 已抛出」的合法标记，
#                                      但无法用 grep 区分，故降级为 P1 人工复核，不使门禁变红。
#
# 白名单：tools/scan-vacuous.whitelist（每行一个子串）。P0 capability-silent-pass 命中会按白名单过滤，
# 使已知合法的 catch 标记不再让门禁常红。

set -u
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WL="$DIR/scan-vacuous.whitelist"
ROOTS=("$@")
[ ${#ROOTS[@]} -eq 0 ] && ROOTS=(JDK-8 JDK-27)

p0_cap=0; p0_ret=0; p1_true=0; p1_weak=0; p1_fake=0; p1_unsup=0

echo "== P0 capability-silent-pass（环境缺能力时静默 PASS，应抛 SkippedException）=="
# 只匹配「能力缺失→静默通过」的无歧义关键词；「tolerated」通常是 catch 内合法「未抛异常」标记，排除。
# 「unsupported/not supported」歧义大（多为 catch 内预期异常标记），降级为 P1，见下。
grep -rnE 'check\(true,\s*"[^"]*(unavailable|degraded|not available)[^"]*"' "${ROOTS[@]}" 2>/dev/null \
  | grep -vFf "$WL" | sed 's/^/  /'
p0_cap=$(grep -rnE 'check\(true,\s*"[^"]*(unavailable|degraded|not available)[^"]*"' "${ROOTS[@]}" 2>/dev/null \
  | grep -vFf "$WL" | wc -l)

echo
echo "== P0 silent-return（主流程 check(true); return;，排除 checkField 兜底对）=="
grep -rnE 'check\(true[^;]*\);\s*return;' "${ROOTS[@]}" 2>/dev/null \
  | grep -vE 'checkField|check\(false' | sed 's/^/  /'
p0_ret=$(grep -rnE 'check\(true[^;]*\);\s*return;' "${ROOTS[@]}" 2>/dev/null \
  | grep -vE 'checkField|check\(false' | wc -l)

echo
echo "== P1 汇总计数 =="
p1_true=$(grep -rn 'check(true' "${ROOTS[@]}" 2>/dev/null | wc -l)
p1_weak=$(grep -rnE '(!= null|size\(\)\s*>=\s*0|length\(\)\s*>=\s*0)' "${ROOTS[@]}" 2>/dev/null | wc -l)
p1_fake=$(grep -rnE 'passed\s*\+=\s*[0-9]+' "${ROOTS[@]}" 2>/dev/null | wc -l)
p1_unsup=$(grep -rnE 'check\(true,\s*"[^"]*(unsupported|not supported)[^"]*"' "${ROOTS[@]}" 2>/dev/null | wc -l)
echo "  check(true, ...) 字面真断言: $p1_true 处（含合法 catch 标记，人工过一眼）"
echo "  != null / size()>=0 / length()>=0: $p1_weak 处"
echo "  passed += <数字> 假计数: $p1_fake 处"
echo "  unsupported/not supported 待人工复核: $p1_unsup 处（多为 catch 内预期异常标记）"

echo
echo "== 汇总 =="
echo "  P0 capability-silent-pass: $p0_cap"
echo "  P0 silent-return:          $p0_ret"
echo "  P1 literal-true:           $p1_true"
echo "  P1 weak-final:             $p1_weak"
echo "  P1 fake-counter:           $p1_fake"
echo "  P1 unsupported-review:     $p1_unsup"

[ "$p0_cap" -eq 0 ] && [ "$p0_ret" -eq 0 ] && echo "PASS: 无 P0 真空断言" || echo "FAIL: 存在 P0 真空断言，先修或加入 whitelist"
