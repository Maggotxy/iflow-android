@echo off
REM iFlow Launcher 启动脚本 (Windows)
REM 双击运行此文件以启动 iFlow Launcher

echo ========================================
echo    iFlow Launcher Starter
echo ========================================
echo.

REM 检查 Python 是否安装
python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Python
    echo 请先安装 Python 3.6 或更高版本
    echo 下载地址: https://www.python.org/downloads/
    echo.
    pause
    exit /b 1
)

echo [信息] Python 已安装
python --version

echo.
echo [启动] 正在启动 iFlow Launcher...
echo.

REM 启动 Python 脚本
python iflow_launcher.py

REM 如果出错，暂停以便查看错误信息
if %errorlevel% neq 0 (
    echo.
    echo [错误] 启动失败
    pause
)

