#!/usr/bin/env bash
# linux/setup-linux-env.sh —— 在 Linux sweep 主机（Ubuntu 22.04 / Debian）上安装
# 跑 JCK-testsuite 全量测试所需的系统软件/库。
#
# 覆盖三类：
#   1) Xvfb + X11 客户端库：headful 用例（AWT/Swing）需要 X server 与渲染/输入库
#   2) GTK 3/2 运行库：java.awt.Desktop 的 Linux 实现由 GTK 提供，缺 libgtk 会
#      报 "Desktop API is not supported on the current platform"（JDK 内部 XDesktopPeer
#      判定依赖 GTK native 库 + 已注册的 action）
#   3) 通用工具链 + 字体/ALSA
#
# 用法（交给管理员在目标机执行）：
#     sudo bash linux/setup-linux-env.sh
#
# 可加 SKIP_VERIFY=1 跳过最后的自检。
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
    echo "请用 root 执行：sudo bash $0" >&2
    exit 1
fi
if ! command -v apt-get >/dev/null 2>&1; then
    echo "本脚本面向 apt 系发行版（Ubuntu/Debian）" >&2
    exit 1
fi

PKGS=(
    # Xvfb 与 X 诊断
    xvfb x11-utils
    # X11 客户端库（headful AWT 需要）
    libxtst6 libxi6 libxrender1 libxrandr2 libxcursor1 libxinerama1 libxxf86vm1
    libgl1 libglx0 libglvnd0 libx11-6 libxext6
    # Desktop API 的 GTK 依赖（缺了 isDesktopSupported=false）
    libgtk-3-0 libgtk-3-common libgtk2.0-0 libgtk2.0-common
    # 声音（无 /dev/snd 时测试走 ALSA null 配置，但仍需 libasound.so.2）
    libasound2
    # 字体与渲染
    fonts-dejavu-core fontconfig libfreetype6
    # 通用工具链
    git curl unzip zstd tar rsync gcc make
)

echo "[init] apt-get update"
apt-get update -qq
echo "[init] installing: ${PKGS[*]}"
apt-get install -y "${PKGS[@]}"

if [ "${SKIP_VERIFY:-0}" = "1" ]; then
    echo "[init] skip verify"
    exit 0
fi

echo "[init] verify Xvfb + xdpyinfo"
Xvfb :99 -screen 0 1280x1024x24 -nolisten tcp >/tmp/xvfb99-init.log 2>&1 &
XVFB_PID=$!
sleep 2
DISPLAY=:99 xdpyinfo >/dev/null 2>&1 && echo "[init]   Xvfb :99 OK" || echo "[init]   Xvfb :99 FAIL"
kill "$XVFB_PID" 2>/dev/null || true

echo "[init] verify GTK libs present"
if ldconfig -p 2>/dev/null | grep -q 'libgtk-3'; then echo "[init]   libgtk-3 OK"; else echo "[init]   libgtk-3 MISSING"; fi
if ldconfig -p 2>/dev/null | grep -q 'libgtk-x11-2.0'; then echo "[init]   libgtk2 OK"; else echo "[init]   libgtk2 MISSING"; fi

echo "[init] DONE"
