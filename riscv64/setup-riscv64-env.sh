#!/usr/bin/env bash
# =============================================================================
# riscv64/setup-riscv64-env.sh
#
# 在 riscv64（原生）机器上初始化 JCK-testsuite 测试环境：
#   1) apt 依赖（xvfb / gcc / make / curl / unzip / zstd ...；有免密 sudo 才装）
#   2) riscv64 的 JDK 27 与 JDK 8：
#        优先从互联网下载预编译包（archriscv 仓库 / Adoptium API）；
#        下载不到时 git clone 源码直接构建（openjdk/jdk27u、openjdk/riscv-port-jdk8u）
#   3) jtreg 8.3
#   4) JCK-testsuite 仓库（本地没有就 git clone）
#   5) riscv64 native JNI/JVMTI .so（tools/build-native.sh -a riscv64）
#   6) ALSA null 配置 ~/.jck-alsa/null.conf
#
# 用法（在 riscv64 机器上）：
#     bash riscv64/setup-riscv64-env.sh
#
# 可用环境变量覆盖：
#     JDK27_SRC=/path/jdk27-riscv64.tar.gz     离线已有的 JDK27 包（tar.gz 或 Arch .pkg.tar.zst）
#     JDK8_SRC=/path/jdk8-riscv64.tar.gz       离线已有的 JDK8 包
#     SKIP_APT=1                               跳过 apt 安装
#     WORK=$HOME/jck-sweep
#     JDK_ROOT=$HOME/JDK/binary/temurin
#     REPO=$HOME/git/JCK-testsuite
#     JTREG_DIR=$HOME/JDK/tools/jtreg/jtreg-8.3
# =============================================================================
set -euo pipefail

ARCH=$(uname -m)
if [ "$ARCH" != "riscv64" ]; then
    echo "[warn] host arch is $ARCH (expected riscv64)" >&2
fi

WORK=${WORK:-$HOME/jck-sweep}
JDK_ROOT=${JDK_ROOT:-$HOME/JDK/binary/temurin}
JDK27_DIR=${JDK27_DIR:-$JDK_ROOT/jdk-27-riscv64}
JDK8_DIR=${JDK8_DIR:-$JDK_ROOT/jdk8-riscv64}
JTREG_DIR=${JTREG_DIR:-$HOME/JDK/tools/jtreg/jtreg-8.3}
REPO=${REPO:-$HOME/git/JCK-testsuite}
DL=${DL:-$WORK/dl}
BUILD=${BUILD:-$WORK/src-build}

# 预编译包候选（互联网）
URL_JDK27_ARCH_PKG="https://archriscv.felixc.at/repo/extra/jdk-openjdk-27.0.1.1.u4-1-riscv64.pkg.tar.zst"
URL_JDK27_ADOPTIUM="https://api.adoptium.net/v3/binary/latest/27/ea/linux/riscv64/jdk/hotspot/normal/eclipse"
URL_JDK8_ARCH_PKG="https://archriscv.felixc.at/repo/extra/jdk8-openjdk-8.514.u01-1-riscv64.pkg.tar.zst"
URL_JTREG="https://builds.shipilev.net/jtreg/jtreg-8.3%2B1.zip"
URL_JDK25_TUNA="https://mirrors.tuna.tsinghua.edu.cn/Adoptium/25/jdk/riscv64/linux/OpenJDK25U-jdk_riscv64_linux_hotspot_25.0.5.1_2.tar.gz"

SUDO=""
if command -v sudo >/dev/null 2>&1 && sudo -n true 2>/dev/null; then SUDO="sudo"; fi

say() { echo "[$(date '+%F %T')] $*"; }
die() { echo "ERROR: $*" >&2; exit 1; }

mkdir -p "$WORK" "$DL" "$JDK_ROOT" "$(dirname "$JTREG_DIR")" "$HOME/.jck-alsa" "$BUILD"

# ---------------------------------------------------------------------------
# 1. apt 依赖
# ---------------------------------------------------------------------------
if [ "${SKIP_APT:-0}" != "1" ]; then
    if [ -n "$SUDO" ] && command -v apt-get >/dev/null 2>&1; then
        say "apt-get install prerequisites"
        $SUDO apt-get update -qq || true
        $SUDO apt-get install -y -qq xvfb git gcc make tar gzip curl unzip zstd ca-certificates || true
    else
        say "no passwordless sudo: 请手工确认已装 xvfb git gcc make curl unzip zstd"
    fi
fi

fetch() {  # fetch <url> <dest>
    local url=$1 dest=$2
    say "download $url -> $dest"
    curl -fL --retry 3 --connect-timeout 20 -o "$dest.part" "$url" && mv "$dest.part" "$dest"
}

# 解包一个预编译 JDK 包（Arch .pkg.tar.zst 或普通 tar.gz），装到 $2
install_jdk_pkg() {  # install_jdk_pkg <pkg> <dest_dir>
    local pkg=$1 dest=$2 tmp jhome jdir
    tmp=$(mktemp -d)
    case "$pkg" in
        *.zst|*.tar.zst)
            tar --zstd -xf "$pkg" -C "$tmp" 2>/dev/null || tar -xf "$pkg" -C "$tmp" ;;
        *)
            tar -xzf "$pkg" -C "$tmp" ;;
    esac
    jhome=$(find "$tmp" -maxdepth 6 -type f -path '*/bin/java' | head -1 || true)
    if [ -z "$jhome" ]; then
        rm -rf "$tmp"
        return 1
    fi
    jdir=$(dirname "$(dirname "$jhome")")
    rm -rf "$dest"
    mv "$jdir" "$dest"
    rm -rf "$tmp"
    [ -x "$dest/bin/java" ]
}

# ---------------------------------------------------------------------------
# 2. JDK 27 (riscv64)
# ---------------------------------------------------------------------------
jdk27_ok() { [ -x "$JDK27_DIR/bin/java" ] && "$JDK27_DIR/bin/java" -version >/dev/null 2>&1; }

setup_jdk27() {
    if jdk27_ok; then
        say "JDK27 already present: $JDK27_DIR"; return 0
    fi
    if [ -n "${JDK27_SRC:-}" ] && [ -f "${JDK27_SRC}" ]; then
        say "install JDK27 from JDK27_SRC=$JDK27_SRC"
        install_jdk_pkg "$JDK27_SRC" "$JDK27_DIR" && jdk27_ok && return 0
        die "JDK27_SRC install failed: $JDK27_SRC"
    fi
    # (a) archriscv 预编译包
    if fetch "$URL_JDK27_ARCH_PKG" "$DL/jdk27.pkg.tar.zst" && install_jdk_pkg "$DL/jdk27.pkg.tar.zst" "$JDK27_DIR" && jdk27_ok; then
        say "JDK27 installed from archriscv package"; return 0
    fi
    # (b) Adoptium API (EA riscv64, 302 -> github release)
    if fetch "$URL_JDK27_ADOPTIUM" "$DL/jdk27-adoptium.tar.gz" && install_jdk_pkg "$DL/jdk27-adoptium.tar.gz" "$JDK27_DIR" && jdk27_ok; then
        say "JDK27 installed from Adoptium"; return 0
    fi
    # (c) 源码构建 fallback
    say "JDK27 download failed; building from source (openjdk/jdk27u)"
    build_jdk27_from_source
}

build_jdk27_from_source() {
    local boot="" src="$BUILD/jdk27u"
    if [ -x "$JDK27_DIR/bin/java" ] && "$JDK27_DIR/bin/java" -version >/dev/null 2>&1; then
        boot="$JDK27_DIR"
    elif command -v java >/dev/null 2>&1; then
        # 尝试系统 java（若版本 26/27）
        boot=$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")
    fi
    if [ -z "$boot" ] || [ ! -x "$boot/bin/java" ]; then
        say "no boot JDK for JDK27 (need JDK 26/27 riscv64); try download JDK25 from TUNA as boot"
        if fetch "$URL_JDK25_TUNA" "$DL/jdk25-riscv64.tar.gz"; then
            install_jdk_pkg "$DL/jdk25-riscv64.tar.gz" "$JDK_ROOT/jdk-25-riscv64" || true
            boot="$JDK_ROOT/jdk-25-riscv64"
            say "NOTE: jdk27u requires boot JDK 26/27; patching DEFAULT_ACCEPTABLE_BOOT_VERSIONS to include 25"
        fi
    fi
    [ -n "$boot" ] && [ -x "$boot/bin/java" ] || die "cannot obtain a boot JDK for JDK27 build"
    [ -d "$src/.git" ] || git clone --depth 1 https://github.com/openjdk/jdk27u.git "$src"
    if [ -d "$src/.git" ]; then
        # allow boot JDK 25 if that's what we have (best effort; build may still work)
        sed -i 's/^DEFAULT_ACCEPTABLE_BOOT_VERSIONS=.*/DEFAULT_ACCEPTABLE_BOOT_VERSIONS="25 26 27"/' "$src/make/conf/version-numbers.conf" 2>/dev/null || true
    fi
    ( cd "$src" && bash configure --with-boot-jdk="$boot" \
        --with-conf-name=linux-riscv64-server-release --with-jvm-variants=server \
        --disable-warnings-as-errors --with-jobs="$(nproc)" \
      && make images CONF=linux-riscv64-server-release )
    rm -rf "$JDK27_DIR"
    cp -a "$src/build/linux-riscv64-server-release/images/jdk" "$JDK27_DIR"
    jdk27_ok || die "JDK27 build produced unusable $JDK27_DIR"
}

# ---------------------------------------------------------------------------
# 3. JDK 8 (riscv64)
# ---------------------------------------------------------------------------
jdk8_ok() { [ -x "$JDK8_DIR/bin/java" ] && "$JDK8_DIR/bin/java" -version >/dev/null 2>&1; }

setup_jdk8() {
    if jdk8_ok; then
        say "JDK8 already present: $JDK8_DIR"; return 0
    fi
    if [ -n "${JDK8_SRC:-}" ] && [ -f "${JDK8_SRC}" ]; then
        say "install JDK8 from JDK8_SRC=$JDK8_SRC"
        install_jdk_pkg "$JDK8_SRC" "$JDK8_DIR" && jdk8_ok && return 0
        die "JDK8_SRC install failed: $JDK8_SRC"
    fi
    # (a) archriscv 预编译包
    if fetch "$URL_JDK8_ARCH_PKG" "$DL/jdk8.pkg.tar.zst" && install_jdk_pkg "$DL/jdk8.pkg.tar.zst" "$JDK8_DIR" && jdk8_ok; then
        say "JDK8 installed from archriscv package"; return 0
    fi
    # (b) 源码构建 fallback（需要 riscv64 的 JDK8 作 boot JDK）
    say "JDK8 download failed; building from source (openjdk/riscv-port-jdk8u)"
    build_jdk8_from_source
}

build_jdk8_from_source() {
    local boot="" src="$BUILD/riscv-port-jdk8u"
    # JDK8 构建需要 boot JDK 7/8（riscv64），先看 archriscv jdk8 能否用
    if [ -x "$JDK8_DIR/bin/java" ] && "$JDK8_DIR/bin/java" -version >/dev/null 2>&1; then
        boot="$JDK8_DIR"
    elif [ -x "$JDK_ROOT/jdk-8-riscv64/bin/java" ]; then
        boot="$JDK_ROOT/jdk-8-riscv64"
    fi
    if [ -z "$boot" ]; then
        die "JDK8 source build needs a riscv64 JDK 8 boot JDK (none found). 请用 JDK8_SRC 指定或先装一个 riscv64 JDK8"
    fi
    if [ ! -d "$src/.git" ]; then
        git clone --depth 1 -b riscv-port-jdk8u-squashed https://github.com/openjdk/riscv-port-jdk8u.git "$src" \
          || git clone --depth 1 -b minus-jbs8276799 https://github.com/openjdk/riscv-port-jdk8u.git "$src"
    fi
    ( cd "$src" && bash configure --with-boot-jdk="$boot" \
        --with-conf-name=linux-riscv64-server-release --with-jvm-variants=server \
        --with-debug-level=release --disable-warnings-as-errors \
      && make images CONF=linux-riscv64-server-release )
    rm -rf "$JDK8_DIR"
    cp -a "$src/build/linux-riscv64-server-release/images/j2sdk-image" "$JDK8_DIR"
    jdk8_ok || die "JDK8 build produced unusable $JDK8_DIR"
}

# ---------------------------------------------------------------------------
# 4. jtreg 8.3
# ---------------------------------------------------------------------------
setup_jtreg() {
    if [ -x "$JTREG_DIR/bin/jtreg" ]; then say "jtreg already present: $JTREG_DIR"; return 0; fi
    local tmp
    tmp=$(mktemp -d)
    if fetch "$URL_JTREG" "$tmp/jtreg.zip" && unzip -q "$tmp/jtreg.zip" -d "$tmp/x" && [ -d "$tmp/x/jtreg" ]; then
        rm -rf "$JTREG_DIR"
        mv "$tmp/x/jtreg" "$JTREG_DIR"
        rm -rf "$tmp"
        say "jtreg installed: $JTREG_DIR"
        return 0
    fi
    rm -rf "$tmp"
    if command -v apt-get >/dev/null 2>&1 && [ -n "$SUDO" ]; then
        $SUDO apt-get install -y -qq jtreg || true
        if command -v jtreg >/dev/null 2>&1; then
            say "jtreg installed via apt: $(command -v jtreg) (may be older than 8.3)"
            return 0
        fi
    fi
    die "jtreg download failed"
}

# ---------------------------------------------------------------------------
# 5. 仓库 / native / ALSA
# ---------------------------------------------------------------------------
setup_repo() {
    if [ -d "$REPO/JDK-8" ] && [ -d "$REPO/JDK-27" ]; then
        say "repo already present: $REPO"; return 0
    fi
    say "clone JCK-testsuite -> $REPO"
    git clone https://github.com/sendaoYan/JCK-testsuite.git "$REPO" || die "git clone JCK-testsuite failed"
}

setup_native() {
    say "build native .so (riscv64)"
    ( cd "$REPO" && JDK8_HOME="$JDK8_DIR" JDK27_HOME="$JDK27_DIR" tools/build-native.sh -a riscv64 )
}

setup_alsa() {
    printf 'pcm.!default { type null }\nctl.!default { type null }\n' > "$HOME/.jck-alsa/null.conf"
    say "ALSA null config -> $HOME/.jck-alsa/null.conf"
}

# ---------------------------------------------------------------------------
say "=== riscv64 env setup start ==="
setup_jdk27
setup_jdk8
setup_jtreg
setup_repo
setup_native
setup_alsa

JTREG_JAVA=${JTREG_JAVA:-$(command -v java || true)}
say "=== DONE ==="
cat <<EOF

Environment ready:
  JDK8        = $JDK8_DIR
  JDK27       = $JDK27_DIR
  JTREG       = $JTREG_DIR/bin/jtreg
  JTREG_JAVA  = ${JTREG_JAVA:-<set a JDK 17+ path>}
  REPO        = $REPO

Run full suite example:
  Xvfb :77 -screen 0 1920x1080x24 -nolisten tcp &
  export DISPLAY=:77
  export SWEEP_TMPDIR=$WORK/tmp
  JTREG_JAVA=$JTREG_JAVA $JTREG_DIR/bin/jtreg -jdk:$JDK27_DIR \\
      -w $WORK/w -r $WORK/r -conc:4 -timeoutFactor:5 \\
      -nativepath:$REPO/build/native/jdk27-riscv64 \\
      -e:ALSA_CONFIG_PATH=$HOME/.jck-alsa/null.conf \\
      -e:TMPDIR=$SWEEP_TMPDIR -javaoption:-Djava.io.tmpdir=$SWEEP_TMPDIR \\
      -javaoption:-Xms512m -javaoption:-Xmx512m -javaoption:-XX:+AlwaysPreTouch \\
      $REPO/JDK-27/API $REPO/JDK-27/JLS $REPO/JDK-27/JVMS
EOF
