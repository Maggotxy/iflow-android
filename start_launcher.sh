#!/bin/bash
# iFlow Launcher 启动脚本 (Linux/macOS)
# 运行此脚本以启动 iFlow Launcher

echo "========================================"
echo "    iFlow Launcher Starter"
echo "========================================"
echo ""

# 检查 Python 是否安装
if ! command -v python3 &> /dev/null; then
    echo "[错误] 未找到 Python3"
    echo "请先安装 Python 3.6 或更高版本"
    exit 1
fi

echo "[信息] Python 已安装"
python3 --version

echo ""
echo "[启动] 正在启动 iFlow Launcher..."
echo ""

# 启动 Python 脚本
python3 iflow_launcher.py

# 检查退出状态
if [ $? -ne 0 ]; then
    echo ""
    echo "[错误] 启动失败"
    read -p "按 Enter 键继续..."
fi

