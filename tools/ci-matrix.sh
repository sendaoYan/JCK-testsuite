#!/usr/bin/env bash
# =============================================================================
# tools/ci-matrix.sh —— 多维 CI 质量门禁矩阵（W3-E 第一批落地）
#
# 把「JDK × 树 × 平台」三机全量/定向运行能力，固化成可重复、可门禁的单细胞运行器：
#   * 跑一个矩阵细胞（jdk × tree × platform），收集 failed.txt / counts.txt / rc.txt
#   * 门禁：failed 清单非空即失败；再按「已接受白名单 vs 新增回归」分类
#   * 产出结构化结果：exit code + 每细胞 gate.txt + 汇总 summary.tsv + failed/accepted/new 清单
#
# 用法：
#   tools/ci-matrix.sh <jdk> <tree> [platform] [tests...]    # 运行 + 门禁（默认模式）
#   tools/ci-matrix.sh --check <cell-dir> [jdk] [tree] [platform]   # 离线门禁（对已有结果分类，不跑 jtreg）
#   tools/ci-matrix.sh --plan <jdk> <tree> [platform]         # 只打印将执行的命令/产物路径（远程/Windows 对接用）
#   tools/ci-matrix.sh --help
#
#   维度：
#     jdk      : 8 | 27（或 jdk8 | jdk27）
#     tree     : API | JLS | JVMS | all（all = 逐个细胞跑、逐个门禁）
#     platform : linux-x64 | linux-aarch64 | windows | auto（默认 auto=按 uname -m 探测）
#                windows 本机不执行（Windows 侧用 windows/run-windows-full.ps1 收集结果后，
#                用 --check 对拷回的 failed.txt/counts.txt 做同一套门禁分类）。
#
#   环境变量（均可覆盖默认值）：
#     JDK8_HOME / JDK27_HOME   被测 JDK 根（默认 Temurin jdk8u372 / jdk-27）
#     JTREG / JTREG_JAVA       jtreg 与运行 jtreg 的 JVM（默认 8.3 / JDK-17）
#     CI_WHITELIST             白名单文件（默认 tools/ci-matrix.whitelist）
#     CI_BASELINE              基线 failed.txt（可选；额外给出 delta-new = 不在基线的 new 失败）
#     CI_RESULTS               结果根目录（默认 build/ci-matrix）
#     CI_INCLUDE_HEADFUL       1 = 跑 headful（需 Xvfb/DISPLAY）；0 = -keywords:!headful（默认）
#     CI_DISPLAY               跑 headful 时的 DISPLAY
#     CI_TIMEOUT_FACTOR        默认 4
#     CI_EXCLUDE_KEYS          额外 -keywords: 排除（逗号分隔，含 ! 前缀，默认空）
#     CI_CONC                  jtreg -conc:N（默认不设）
#     JTREG_EXTRA              追加原始 jtreg 参数（空格分隔单字符串）
#
#   exit code：
#     0  PASS（无失败，或失败全部命中白名单）
#     1  FAIL（存在未白名单的失败 = 新增回归）
#     2  ERROR（无法运行/不完整：缺 JDK、无 Test results 行、未选中测试、参数错等）
# =============================================================================
set -uo pipefail

SELF_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SELF_DIR/.." && pwd)"

# ---------- 工具链默认值 ----------
JTREG="${JTREG:-/data/yansendao/JDK/tools/jtreg/jtreg-8.3/bin/jtreg}"
JTREG_JAVA="${JTREG_JAVA:-/data/yansendao/JDK/binary/temurin/jdk-17.0.7+7/bin/java}"
JDK8_HOME="${JDK8_HOME:-${JDK8:-/data/yansendao/JDK/binary/temurin/jdk8u372-b07}}"
JDK27_HOME="${JDK27_HOME:-${JDK27:-/data/yansendao/JDK/binary/temurin/jdk-27.0.1.0.2+1}}"
WHITELIST="${CI_WHITELIST:-$SELF_DIR/ci-matrix.whitelist}"
BASELINE="${CI_BASELINE:-}"
RESULTS_ROOT="${CI_RESULTS:-$REPO_ROOT/build/ci-matrix}"
CI_INCLUDE_HEADFUL="${CI_INCLUDE_HEADFUL:-0}"
CI_TIMEOUT_FACTOR="${CI_TIMEOUT_FACTOR:-4}"
CI_EXCLUDE_KEYS="${CI_EXCLUDE_KEYS:-}"
CI_CONC="${CI_CONC:-}"
JTREG_EXTRA="${JTREG_EXTRA:-}"

# 当前矩阵细胞配置（全局，供白名单 scope 匹配等复用）
JDK_N=""; JDK_HOME=""; TREE=""; PLATFORM=""

info()  { echo "ci-matrix: $*"; }
warn()  { echo "ci-matrix: WARN: $*" >&2; }
die()   { echo "ci-matrix: ERROR: $*" >&2; exit 2; }

usage() {
  awk '
    /^# ={5,}/ { n++; if (n==2) exit; next }
    n==1 { sub(/^# ?/, ""); print }
  ' "$SELF_DIR/ci-matrix.sh"
}

normalize_jdk() {
  case "$1" in
    8|jdk8)   JDK_N=8;  JDK_HOME="$JDK8_HOME";;
    27|jdk27) JDK_N=27; JDK_HOME="$JDK27_HOME";;
    *) die "未知 jdk='$1'（期望 8|27|jdk8|jdk27）";;
  esac
}

normalize_tree() {
  case "$1" in
    API|JLS|JVMS|all) TREE="$1";;
    *) die "未知 tree='$1'（期望 API|JLS|JVMS|all）";;
  esac
}

detect_platform() {
  local p="${1:-auto}"
  case "$p" in
    auto|"")
      local m; m="$(uname -m)"
      case "$m" in
        x86_64|amd64)     PLATFORM=linux-x64;;
        aarch64|arm64)    PLATFORM=linux-aarch64;;
        *)                PLATFORM="linux-$m";;
      esac
      ;;
    linux-x64|linux-aarch64|windows) PLATFORM="$p";;
    *) die "未知 platform='$p'（期望 linux-x64|linux-aarch64|windows|auto）";;
  esac
}

native_arch() {
  case "$PLATFORM" in
    linux-x64)      echo amd64;;
    linux-aarch64)  echo aarch64;;
    *)              echo "";;
  esac
}

# ---------- 白名单 ----------
WL_SCOPE=(); WL_SUBSTR=()

load_whitelist() {
  WL_SCOPE=(); WL_SUBSTR=()
  [ -f "$WHITELIST" ] || { warn "白名单文件不存在：$WHITELIST（按空白名单处理）"; return 0; }
  local line scope sub
  while IFS= read -r line || [ -n "$line" ]; do
    line="${line%$'\r'}"           # 容忍 CRLF
    case "$line" in
      ""|\#*) continue;;
    esac
    scope="*"; sub="$line"
    if [[ "$line" == \[* ]]; then
      if [[ "$line" =~ ^\[([^]]*)\][[:space:]]*(.*)$ ]]; then
        scope="${BASH_REMATCH[1]}"; sub="${BASH_REMATCH[2]}"
        [ -z "$scope" ] && scope="*"
      fi
    fi
    sub="${sub#"${sub%%[![:space:]]*}"}"; sub="${sub%"${sub##*[![:space:]]}"}"
    [ -z "$sub" ] && continue
    WL_SCOPE+=("$scope"); WL_SUBSTR+=("$sub")
  done < "$WHITELIST"
}

# scope_match <scope> <jdk> <tree> <platform>；命中返回 0，否则 1
scope_match() {
  local sc="$1" j="$2" t="$3" p="$4" part k v
  [ "$sc" = "*" ] && return 0
  IFS=',' read -ra parts <<< "$sc"
  for part in "${parts[@]}"; do
    part="${part// /}"
    [ -z "$part" ] && continue
    k="${part%%=*}"; v="${part#*=}"
    case "$k" in
      jdk)      [ "$v" != "*" ] && [ "$v" != "$j" ] && return 1;;
      tree)     [ "$v" != "*" ] && [ "$v" != "$t" ] && return 1;;
      platform) [ "$v" != "*" ] && [ "$v" != "$p" ] && return 1;;
      *) warn "白名单 scope 含未知维度 '$k'（条目 '$sc'）"; return 1;;
    esac
  done
  return 0
}

# is_accepted <testname>；命中白名单返回 0
is_accepted() {
  local t="$1" i
  for i in "${!WL_SUBSTR[@]}"; do
    if scope_match "${WL_SCOPE[$i]}" "$JDK_N" "$TREE" "$PLATFORM"; then
      if [[ "$t" == *"${WL_SUBSTR[$i]}"* ]]; then return 0; fi
    fi
  done
  return 1
}

# ---------- 运行 ----------
run_jtreg() {
  local cell_dir="$1"; shift
  local tree_dirs=("$@")
  local na; na="$(native_arch)"
  local w="$cell_dir/work" r="$cell_dir/report"
  mkdir -p "$w" "$r"

  local args=()
  args+=("-jdk:$JDK_HOME" "-w" "$w" "-r" "$r")
  args+=("-verbose:summary" "-timeoutFactor:$CI_TIMEOUT_FACTOR")
  args+=("-javacoption:-encoding" "-javacoption:UTF-8")
  [ -n "$CI_CONC" ] && args+=("-conc:$CI_CONC")

  local kw=""
  if [ "$CI_INCLUDE_HEADFUL" = "1" ]; then
    export DISPLAY="${CI_DISPLAY:-${DISPLAY:-}}"
  else
    kw="!headful"
    unset DISPLAY
  fi
  if [ -n "$CI_EXCLUDE_KEYS" ]; then
    local ek="${CI_EXCLUDE_KEYS#,}"; ek="${ek%,}"
    [ -n "$kw" ] && kw="$kw,$ek" || kw="$ek"
  fi
  [ -n "$kw" ] && args+=("-keywords:$kw")

  # nativepath（存在才加；JNI 用例缺库会回退运行时 gcc 编译，见 dc39c3549）
  if [ -n "$na" ]; then
    local np="$REPO_ROOT/build/native/jdk${JDK_N}-$na"
    [ -d "$np" ] && args+=("-nativepath:$np")
  fi

  if [ -n "$JTREG_EXTRA" ]; then
    local extra; read -ra extra <<< "$JTREG_EXTRA"
    args+=("${extra[@]}")
  fi

  info "jtreg: $JTREG ${args[*]} ${tree_dirs[*]}"
  local log="$cell_dir/jtreg.log"
  ( cd "$REPO_ROOT" && env JTREG_JAVA="$JTREG_JAVA" "$JTREG" "${args[@]}" "${tree_dirs[@]}" ) > "$log" 2>&1
  local rc=$?
  echo "$rc" > "$cell_dir/rc.txt"

  # counts：优先 report/text/stats.txt（jtreg 权威 "Test results:" 行）
  if [ -f "$r/text/stats.txt" ]; then
    cp "$r/text/stats.txt" "$cell_dir/counts.txt"
  else
    : > "$cell_dir/counts.txt"
  fi

  # failed 清单：newfailures.txt（failed）+ other_errors.txt（error），去注释/空白
  : > "$cell_dir/failed.txt"
  local f
  for f in "$r/text/newfailures.txt" "$r/text/other_errors.txt"; do
    [ -f "$f" ] && grep -v '^#' "$f" | sed 's/[[:space:]]*$//' | grep -v '^$' >> "$cell_dir/failed.txt"
  done
  sort -u "$cell_dir/failed.txt" -o "$cell_dir/failed.txt"

  grep 'Test results:' "$log" 2>/dev/null | tail -1 | sed 's/^/  [jtreg] /'
}

# ---------- 门禁 ----------
gate_cell() {
  local cell_dir="$1"
  local raw=() t accepted=() new=() delta=()
  mapfile -t raw < "$cell_dir/failed.txt" 2>/dev/null || true

  for t in "${raw[@]}"; do
    [ -z "$t" ] && continue
    if is_accepted "$t"; then accepted+=("$t"); else new+=("$t"); fi
  done

  if [ "${#accepted[@]}" -gt 0 ]; then printf '%s\n' "${accepted[@]}" > "$cell_dir/accepted.txt"; else : > "$cell_dir/accepted.txt"; fi
  if [ "${#new[@]}" -gt 0 ]; then printf '%s\n' "${new[@]}" > "$cell_dir/new.txt"; else : > "$cell_dir/new.txt"; fi

  # delta vs 基线（可选）：new 中不在基线者 = 真正新增
  if [ -n "$BASELINE" ] && [ -f "$BASELINE" ]; then
    for t in "${new[@]}"; do
      grep -Fxq -- "$t" "$BASELINE" || delta+=("$t")
    done
  else
    delta=("${new[@]}")
  fi
  if [ "${#delta[@]}" -gt 0 ]; then printf '%s\n' "${delta[@]}" > "$cell_dir/delta-new.txt"; else : > "$cell_dir/delta-new.txt"; fi

  local counts=""; [ -f "$cell_dir/counts.txt" ] && counts="$(cat "$cell_dir/counts.txt")"
  local verdict status=0
  if printf '%s' "$counts" | grep -q 'Test results: no tests selected'; then
    verdict="ERROR: 未选中任何测试（检查测试路径）"; status=2
  elif ! printf '%s' "$counts" | grep -q 'Test results:'; then
    verdict="ERROR: 无 Test results 行（jtreg 未跑完/未运行），raw_fails=${#raw[@]}"; status=2
  elif [ "${#new[@]}" -eq 0 ]; then
    verdict="PASS: 无未白名单失败（raw=${#raw[@]} accepted=${#accepted[@]}）"; status=0
  else
    verdict="FAIL: ${#new[@]} 处新增回归（raw=${#raw[@]} accepted=${#accepted[@]}）"; status=1
  fi
  echo "$verdict" > "$cell_dir/gate.txt"
  return "$status"
}

emit_summary() {
  local cell_dir="$1" st="$2"
  local counts=""; [ -f "$cell_dir/counts.txt" ] && counts="$(cat "$cell_dir/counts.txt")"
  local raw accepted new delta
  raw=$(wc -l < "$cell_dir/failed.txt" 2>/dev/null || echo 0)
  accepted=$(wc -l < "$cell_dir/accepted.txt" 2>/dev/null || echo 0)
  new=$(wc -l < "$cell_dir/new.txt" 2>/dev/null || echo 0)
  delta=$(wc -l < "$cell_dir/delta-new.txt" 2>/dev/null || echo 0)

  local tag="${JDK_N}-${TREE}-${PLATFORM}"
  echo "==================================================================="
  echo "CELL  $tag"
  echo "  counts    : $counts"
  echo "  raw fails : $raw   accepted: $accepted   new(回归): $new   delta-new: $delta"
  echo "  gate      : $(cat "$cell_dir/gate.txt")"
  if [ "$new" -gt 0 ]; then
    echo "  --- new（新增回归）清单 ---"; sed 's/^/    /' "$cell_dir/new.txt"
  fi
  if [ "$accepted" -gt 0 ]; then
    echo "  --- accepted（已接受白名单）清单 ---"; sed 's/^/    /' "$cell_dir/accepted.txt"
  fi
  echo "  结果目录  : $cell_dir"

  local sumf="$RESULTS_ROOT/summary.tsv"
  mkdir -p "$RESULTS_ROOT"
  if [ ! -f "$sumf" ]; then
    printf 'jdk\ttree\tplatform\tpassed\tfailed\terror\traw_fails\taccepted\tnew\tdelta_new\tstatus\tgate\n' > "$sumf"
  fi
  local passed failed error
  passed=$(printf '%s' "$counts" | grep -o 'passed: *[0-9]*' | grep -o '[0-9]*$'); [ -z "$passed" ] && passed=0
  failed=$(printf '%s' "$counts" | grep -o 'failed: *[0-9]*' | grep -o '[0-9]*$'); [ -z "$failed" ] && failed=0
  error=$(printf '%s' "$counts" | grep -o 'error: *[0-9]*' | grep -o '[0-9]*$'); [ -z "$error" ] && error=0
  printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' \
    "$JDK_N" "$TREE" "$PLATFORM" "$passed" "$failed" "$error" "$raw" "$accepted" "$new" "$delta" "$st" "$(cat "$cell_dir/gate.txt")" >> "$sumf"
}

# ---------- 模式 ----------
run_mode() {
  local jdk="$1" tree="$2"
  local plat="auto"; local tests=()
  if [ $# -ge 3 ]; then plat="$3"; tests=("${@:4}"); fi
  normalize_jdk "$jdk"; normalize_tree "$tree"; detect_platform "$plat"

  if [ "$PLATFORM" = "windows" ]; then
    die "platform=windows 本机不执行（Windows 侧用 windows/run-windows-full.ps1）。对拷回的 failed.txt/counts.txt 用 --check 做同一套门禁分类。"
  fi
  [ -x "$JDK_HOME/bin/java" ] && [ -x "$JDK_HOME/bin/javac" ] || die "找不到被测 JDK：$JDK_HOME（需完整 JDK）"
  [ -x "$JTREG" ] || die "找不到 jtreg：$JTREG"
  [ -x "$JTREG_JAVA" ] || die "找不到 JTREG_JAVA：$JTREG_JAVA"

  load_whitelist

  local trees=()
  if [ "$tree" = "all" ]; then trees=(API JLS JVMS); else trees=("$tree"); fi
  [ "${#tests[@]}" -gt 0 ] && [ "$tree" = "all" ] && warn "tree=all 时忽略显式 tests 参数"

  local overall=0 t
  for t in "${trees[@]}"; do
    TREE="$t"
    local cell_dir="$RESULTS_ROOT/${JDK_N}-${TREE}-${PLATFORM}"
    mkdir -p "$cell_dir"

    local dirs=()
    if [ "${#tests[@]}" -gt 0 ]; then
      dirs=("${tests[@]}")
    else
      dirs=("$REPO_ROOT/JDK-$JDK_N/$TREE")
    fi
    local i p
    for i in "${!dirs[@]}"; do
      p="${dirs[$i]}"
      case "$p" in
        /*) :;;
        *) p="$REPO_ROOT/$p";;
      esac
      dirs[$i]="$p"
    done
    [ -e "${dirs[0]}" ] || die "测试路径不存在：${dirs[0]}"

    run_jtreg "$cell_dir" "${dirs[@]}"
    gate_cell "$cell_dir"; local st=$?
    [ "$st" -gt "$overall" ] && overall=$st
    emit_summary "$cell_dir" "$st"
  done
  return "$overall"
}

check_mode() {
  local dir="$1"; shift
  [ -d "$dir" ] || die "--check 需要 cell 结果目录（含 failed.txt/counts.txt）：$dir"
  local cell_dir="$dir"
  local d_jdk="" d_tree="" d_plat=""
  local base; base="$(basename "$cell_dir")"
  if [[ "$base" =~ ^([0-9]+)-([A-Za-z]+)-(linux-x64|linux-aarch64|windows)$ ]]; then
    d_jdk="${BASH_REMATCH[1]}"; d_tree="${BASH_REMATCH[2]}"; d_plat="${BASH_REMATCH[3]}"
  fi
  [ $# -ge 1 ] && d_jdk="$1"
  [ $# -ge 2 ] && d_tree="$2"
  [ $# -ge 3 ] && d_plat="$3"

  normalize_jdk "${d_jdk:-8}"
  normalize_tree "${d_tree:-API}"
  detect_platform "${d_plat:-auto}"
  load_whitelist

  [ -f "$cell_dir/failed.txt" ] || : > "$cell_dir/failed.txt"
  [ -f "$cell_dir/counts.txt" ] || : > "$cell_dir/counts.txt"

  gate_cell "$cell_dir"; local st=$?
  emit_summary "$cell_dir" "$st"
  return "$st"
}

plan_mode() {
  local jdk="$1" tree="$2" plat="${3:-auto}"
  normalize_jdk "$jdk"; normalize_tree "$tree"; detect_platform "$plat"
  local scope="${*:4}"
  echo "PLAN ${JDK_N}-${TREE}-${PLATFORM}"
  echo "  JDK       : $JDK_HOME"
  echo "  JTREG     : $JTREG"
  echo "  JTREG_JAVA: $JTREG_JAVA"
  echo "  测试范围  : ${scope:-$REPO_ROOT/JDK-$JDK_N/$TREE}"
  echo "  结果目录  : $RESULTS_ROOT/${JDK_N}-${TREE}-${PLATFORM}"
  echo "  白名单    : $WHITELIST"
  if [ "$PLATFORM" = "windows" ]; then
    echo "  [windows] 本脚本不在 Windows 执行；请用 windows/run-windows-full.ps1 收集"
    echo "            failed.txt/counts.txt 后，用 --check 对结果目录做同一套门禁分类。"
  fi
}

# ---------- 分发 ----------
case "${1:-}" in
  --help|-h)  usage; exit 0;;
  --plan)     shift; [ $# -ge 2 ] || die "--plan 需要 <jdk> <tree> [platform]"; plan_mode "$@";;
  --check)    shift; [ $# -ge 1 ] || die "--check 需要 <result-dir>"; check_mode "$@";;
  "")         usage; exit 2;;
  *)          [ $# -ge 2 ] || die "需要 <jdk> <tree> [platform] [tests...]"; run_mode "$@";;
esac
