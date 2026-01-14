#!/usr/bin/env python3
"""
iFlow Launcher - 可视化启动器
用于选择工作目录并启动 iFlow CLI 服务器
"""

import tkinter as tk
from tkinter import filedialog, messagebox, scrolledtext
import subprocess
import threading
import socket
import os
import sys
import shutil

class iFlowLauncher:
    def __init__(self, root):
        self.root = root
        self.root.title("iFlow CLI Launcher")
        self.root.geometry("700x650")
        self.root.resizable(True, True)
        
        self.process = None
        self.working_dir = os.getcwd()
        
        # 创建 UI
        self.create_ui()
        
        # 自动获取本机IP
        self.update_ip_addresses()
        
    def create_ui(self):
        """创建用户界面"""
        # 标题
        title_frame = tk.Frame(self.root, bg="#2196F3", height=60)
        title_frame.pack(fill=tk.X)
        title_frame.pack_propagate(False)
        
        title_label = tk.Label(
            title_frame, 
            text="🚀 iFlow CLI Launcher", 
            font=("Arial", 18, "bold"),
            bg="#2196F3",
            fg="white"
        )
        title_label.pack(pady=15)
        
        # 主内容区
        content_frame = tk.Frame(self.root, padx=20, pady=20)
        content_frame.pack(fill=tk.BOTH, expand=True)
        
        # 工作目录选择
        dir_frame = tk.LabelFrame(content_frame, text="工作目录", font=("Arial", 10, "bold"), padx=10, pady=10)
        dir_frame.pack(fill=tk.X, pady=(0, 15))
        
        self.dir_label = tk.Label(dir_frame, text=self.working_dir, anchor="w", bg="#f0f0f0", padx=10, pady=5)
        self.dir_label.pack(side=tk.LEFT, fill=tk.X, expand=True)
        
        btn_frame = tk.Frame(dir_frame)
        btn_frame.pack(side=tk.RIGHT, padx=(10, 0))
        
        browse_btn = tk.Button(btn_frame, text="浏览...", command=self.browse_directory, width=10)
        browse_btn.pack(side=tk.LEFT, padx=(0, 5))
        
        open_folder_btn = tk.Button(btn_frame, text="📂 打开", command=self.open_folder, width=10)
        open_folder_btn.pack(side=tk.LEFT)
        
        # 网络信息
        network_frame = tk.LabelFrame(content_frame, text="网络信息", font=("Arial", 10, "bold"), padx=10, pady=10)
        network_frame.pack(fill=tk.X, pady=(0, 15))
        
        self.ip_text = scrolledtext.ScrolledText(network_frame, height=4, font=("Courier", 9), bg="#f0f0f0")
        self.ip_text.pack(fill=tk.X)
        
        refresh_btn = tk.Button(network_frame, text="🔄 刷新 IP", command=self.update_ip_addresses, width=10)
        refresh_btn.pack(anchor=tk.E, pady=(5, 0))
        
        # 服务器配置
        config_frame = tk.LabelFrame(content_frame, text="服务器配置", font=("Arial", 10, "bold"), padx=10, pady=10)
        config_frame.pack(fill=tk.X, pady=(0, 15))
        
        port_row = tk.Frame(config_frame)
        port_row.pack(fill=tk.X, pady=5)
        tk.Label(port_row, text="端口:", width=10, anchor="w").pack(side=tk.LEFT)
        self.port_entry = tk.Entry(port_row, width=10)
        self.port_entry.insert(0, "8090")
        self.port_entry.pack(side=tk.LEFT)
        
        # 控制按钮
        control_frame = tk.Frame(content_frame)
        control_frame.pack(fill=tk.X, pady=(0, 15))
        
        self.start_btn = tk.Button(
            control_frame, 
            text="▶ 启动 iFlow", 
            command=self.start_iflow,
            bg="#4CAF50",
            fg="white",
            font=("Arial", 11, "bold"),
            height=2
        )
        self.start_btn.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 5))
        
        self.stop_btn = tk.Button(
            control_frame, 
            text="⏹ 停止服务", 
            command=self.stop_iflow,
            bg="#f44336",
            fg="white",
            font=("Arial", 11, "bold"),
            height=2,
            state=tk.DISABLED
        )
        self.stop_btn.pack(side=tk.RIGHT, fill=tk.X, expand=True, padx=(5, 0))
        
        # 日志输出
        log_frame = tk.LabelFrame(content_frame, text="运行日志", font=("Arial", 10, "bold"), padx=10, pady=10)
        log_frame.pack(fill=tk.BOTH, expand=True, pady=(0, 0))
        
        self.log_text = scrolledtext.ScrolledText(log_frame, font=("Courier", 9))
        self.log_text.pack(fill=tk.BOTH, expand=True)
        
    def browse_directory(self):
        """选择工作目录"""
        directory = filedialog.askdirectory(initialdir=self.working_dir)
        if directory:
            self.working_dir = directory
            self.dir_label.config(text=directory)
            self.log(f"工作目录已设置: {directory}")
    
    def open_folder(self):
        """打开工作目录"""
        try:
            if os.path.exists(self.working_dir):
                os.startfile(self.working_dir)
                self.log(f"已打开文件夹: {self.working_dir}")
            else:
                messagebox.showerror("错误", f"文件夹不存在: {self.working_dir}")
        except Exception as e:
            messagebox.showerror("错误", f"无法打开文件夹: {e}")
    
    def get_local_ips(self):
        """获取所有本地 IP 地址"""
        ips = []
        try:
            # 获取主机名
            hostname = socket.gethostname()
            
            # 获取所有 IP 地址
            ip_list = socket.getaddrinfo(hostname, None)
            
            for ip_info in ip_list:
                ip = ip_info[4][0]
                # 只保留局域网地址（192.168.x.x），排除其他地址
                if ip.startswith('192.168.'):
                    if ip not in ips:
                        ips.append(ip)
        except Exception as e:
            self.log(f"获取 IP 地址失败: {e}")
        
        return ips
    
    def update_ip_addresses(self):
        """更新 IP 地址显示"""
        self.ip_text.delete(1.0, tk.END)
        ips = self.get_local_ips()
        
        if ips:
            port = self.port_entry.get()
            self.ip_text.insert(tk.END, "📱 手机连接地址:\n")
            for ip in ips:
                connection_url = f"ws://{ip}:{port}/acp?peer=iflow"
                self.ip_text.insert(tk.END, f"  • {connection_url}\n")
        else:
            self.ip_text.insert(tk.END, "未找到局域网 IP 地址")
        
        self.ip_text.config(state=tk.DISABLED)

    def start_iflow(self):
        """启动 iFlow CLI 服务器"""
        try:
            if self.process:
                messagebox.showwarning("警告", "iFlow 已经在运行中")
                return

            port = self.port_entry.get()

            if not port or not port.isdigit():
                messagebox.showerror("错误", "请输入有效的端口号")
                return

            # 检查工作目录是否存在
            if not os.path.exists(self.working_dir):
                messagebox.showerror("错误", f"工作目录不存在: {self.working_dir}")
                return

            # 查找 iflow 命令的完整路径
            # 优先查找 .cmd 版本，因为在 Windows 上更可靠
            npm_global_dir = os.path.join(os.path.expanduser("~"), "AppData", "Roaming", "npm")
            iflow_cmd_path = os.path.join(npm_global_dir, "iflow.cmd")
            
            if os.path.exists(iflow_cmd_path):
                iflow_path = iflow_cmd_path
            else:
                # 尝试使用 shutil.which
                iflow_path = shutil.which("iflow")
                if not iflow_path:
                    messagebox.showerror("错误", "找不到 iflow 命令\n\n请确保:\n1. iFlow CLI 已正确安装\n2. 已添加到 PATH 环境变量\n3. 重启了 Python/编辑器\n\n安装方法: npm install -g @iflow/cli")
                    return

            self.log("=" * 60)
            self.log(f"🚀 正在启动 iFlow ACP 服务器...")
            self.log(f"📁 工作目录: {self.working_dir}")
            self.log(f"🔌 端口: {port}")
            self.log("=" * 60)

            # 构建命令 - 使用完整路径
            # 在 Windows 上，使用 cmd /c 调用 .cmd 文件更可靠
            command = f'cmd /c "{iflow_path}" --experimental-acp --port {port}'

            # 在新线程中启动进程
            def run_process():
                try:
                    # 使用 shell=True 让系统自动处理环境变量和路径
                    self.process = subprocess.Popen(
                        command,
                        cwd=self.working_dir,
                        stdout=subprocess.PIPE,
                        stderr=subprocess.STDOUT,
                        text=True,
                        bufsize=1,
                        universal_newlines=True,
                        shell=True  # 使用 shell 来执行，确保能找到环境变量中的命令
                    )

                    self.log(f"✅ 服务器已启动 (PID: {self.process.pid})")
                    self.log("-" * 60)

                    # 读取输出
                    for line in self.process.stdout:
                        if line.strip():
                            self.log(line.rstrip())

                    # 等待进程结束
                    return_code = self.process.wait()
                    self.log("-" * 60)
                    self.log(f"⏹ iFlow ACP 服务器已停止 (退出码: {return_code})")

                except FileNotFoundError:
                    self.log("❌ 错误: 找不到 iflow 命令")
                    self.log("请确保 iFlow CLI 已正确安装并添加到 PATH 环境变量")
                    self.log("安装方法: npm install -g @iflow/cli")
                except Exception as e:
                    self.log(f"❌ 运行时错误: {e}")
                    import traceback
                    self.log(traceback.format_exc())
                finally:
                    self.root.after(0, self.on_process_stopped)

            thread = threading.Thread(target=run_process, daemon=True)
            thread.start()

            # 更新 UI 状态
            self.start_btn.config(state=tk.DISABLED)
            self.stop_btn.config(state=tk.NORMAL)
            self.port_entry.config(state=tk.DISABLED)

        except Exception as e:
            error_msg = f"启动失败: {e}"
            self.log(f"❌ {error_msg}")
            import traceback
            self.log(traceback.format_exc())
            messagebox.showerror("错误", error_msg)

    def stop_iflow(self):
        """停止 iFlow CLI 服务器"""
        if self.process:
            self.log("正在停止 iFlow 服务器...")
            try:
                self.process.terminate()
                self.process.wait(timeout=5)
            except subprocess.TimeoutExpired:
                self.log("强制终止进程...")
                self.process.kill()
            except Exception as e:
                self.log(f"停止进程时出错: {e}")

            self.process = None
            self.on_process_stopped()

    def on_process_stopped(self):
        """进程停止后的回调"""
        self.start_btn.config(state=tk.NORMAL)
        self.stop_btn.config(state=tk.DISABLED)
        self.port_entry.config(state=tk.NORMAL)

    def log(self, message):
        """输出日志"""
        self.log_text.config(state=tk.NORMAL)
        self.log_text.insert(tk.END, message + "\n")
        self.log_text.see(tk.END)
        self.log_text.config(state=tk.DISABLED)

    def on_closing(self):
        """关闭窗口时的处理"""
        if self.process:
            if messagebox.askokcancel("退出", "iFlow 服务器正在运行，是否停止并退出？"):
                self.stop_iflow()
                self.root.destroy()
        else:
            self.root.destroy()

def main():
    root = tk.Tk()
    app = iFlowLauncher(root)
    root.protocol("WM_DELETE_WINDOW", app.on_closing)
    root.mainloop()

if __name__ == "__main__":
    main()

