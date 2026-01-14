package com.iflow.mobile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.iflow.mobile.databinding.ActivityMainBinding
import com.iflow.sdk.IFlowClient
import com.iflow.sdk.IFlowOptions
import com.iflow.sdk.models.*
import com.iflow.sdk.exceptions.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var messageAdapter: MessageAdapter
    private var iFlowClient: IFlowClient? = null
    private var isConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(
            onApproveClick = { toolId ->
                approveToolCall(toolId)
            },
            onRejectClick = { toolId ->
                rejectToolCall(toolId)
            }
        )

        binding.messagesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity).apply {
                stackFromEnd = true
            }
            adapter = messageAdapter
        }
    }

    private fun setupListeners() {
        // Connect/Disconnect button
        binding.connectButton.setOnClickListener {
            if (isConnected) {
                disconnect()
            } else {
                connect()
            }
        }

        // Send button
        binding.sendButton.setOnClickListener {
            sendMessage()
        }

        // Enable/disable send button based on input
        binding.messageEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                binding.sendButton.isEnabled = isConnected && !s.isNullOrEmpty()
            }
        })
    }

    private fun connect() {
        val url = binding.serverUrlEditText.text.toString().trim()
        if (url.isEmpty()) {
            showToast("请输入服务器地址")
            return
        }

        // 获取工作目录（可选）
        val workingDir = binding.workingDirEditText.text.toString().trim()

        updateStatus("连接中...")
        binding.connectButton.isEnabled = false

        lifecycleScope.launch {
            try {
                // 工作目录将通过 iFlow CLI 服务端配置
                if (workingDir.isNotEmpty()) {
                    android.util.Log.i("MainActivity", "期望工作目录: $workingDir")
                }

                val options = IFlowOptions(
                    url = url,
                    timeout = 300_000L,
                    permissionMode = PermissionMode.AUTO
                )

                iFlowClient = IFlowClient(options)
                
                // 连接到服务器
                iFlowClient?.connect()
                
                // 等待一小段时间让连接建立
                kotlinx.coroutines.delay(1000)
                
                isConnected = true
                runOnUiThread {
                    updateStatus("已连接")
                    binding.connectButton.text = "断开"
                    binding.connectButton.isEnabled = true
                    binding.sendButton.isEnabled = !binding.messageEditText.text.isNullOrEmpty()
                    showToast("连接成功")
                }

                // 开始接收消息
                iFlowClient?.receiveMessages { message ->
                    runOnUiThread {
                        handleMessage(message)
                    }
                }
            } catch (e: ConnectionException) {
                android.util.Log.e("MainActivity", "Connection error", e)
                runOnUiThread {
                    showToast("连接失败: ${e.message}")
                    updateStatus("连接失败 - 请检查服务器地址和端口")
                    binding.connectButton.isEnabled = true
                    isConnected = false
                }
            } catch (e: AuthenticationException) {
                android.util.Log.e("MainActivity", "Auth error", e)
                runOnUiThread {
                    showToast("认证失败: ${e.message}")
                    updateStatus("认证失败")
                    binding.connectButton.isEnabled = true
                    isConnected = false
                }
            } catch (e: TimeoutException) {
                android.util.Log.e("MainActivity", "Timeout error", e)
                runOnUiThread {
                    showToast("连接超时，请检查网络")
                    updateStatus("连接超时")
                    binding.connectButton.isEnabled = true
                    isConnected = false
                }
            } catch (e: IFlowException) {
                android.util.Log.e("MainActivity", "iFlow error", e)
                runOnUiThread {
                    showToast("iFlow错误: ${e.message}")
                    updateStatus("iFlow错误")
                    binding.connectButton.isEnabled = true
                    isConnected = false
                }
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Unknown error", e)
                runOnUiThread {
                    showToast("未知错误: ${e.message}")
                    updateStatus("连接失败")
                    binding.connectButton.isEnabled = true
                    isConnected = false
                }
            }
        }
    }

    private fun disconnect() {
        lifecycleScope.launch {
            try {
                iFlowClient?.disconnect()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Disconnect error", e)
            }
        }
        iFlowClient = null
        isConnected = false
        updateStatus("未连接")
        binding.connectButton.text = "连接"
        binding.sendButton.isEnabled = false
        showToast("已断开连接")
    }

    private fun sendMessage() {
        val text = binding.messageEditText.text.toString().trim()
        if (text.isEmpty()) return

        // Add user message to chat
        messageAdapter.addMessage(
            ChatMessage(
                type = MessageType.USER,
                sender = "你",
                content = text
            )
        )

        // Clear input
        binding.messageEditText.text?.clear()
        hideKeyboard()

        // Send to iFlow
        lifecycleScope.launch {
            try {
                iFlowClient?.sendMessage(text)
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Send message error", e)
                runOnUiThread {
                    showToast("发送失败: ${e.message}")
                }
            }
        }
    }

    private fun handleMessage(message: com.iflow.sdk.models.Message) {
        android.util.Log.d("MainActivity", "Received message: ${message.javaClass.simpleName}")

        when (message) {
            is AssistantMessage -> {
                // 累积文本内容
                val content = message.chunk.text ?: ""
                messageAdapter.addMessage(
                    ChatMessage(
                        type = MessageType.ASSISTANT,
                        sender = "iFlow",
                        content = content
                    )
                )
            }
            is ToolCallMessage -> {
                val content = "工具: ${message.label}\n状态: ${message.status}"
                messageAdapter.addMessage(
                    ChatMessage(
                        type = MessageType.TOOL_CALL,
                        sender = "工具调用",
                        content = content,
                        toolCallId = message.id,
                        isPendingApproval = message.confirmation?.required == true
                    )
                )
            }
            is PlanMessage -> {
                val planText = buildString {
                    append("执行计划:\n")
                    message.entries.forEach { entry ->
                        val statusIcon = when (entry.status) {
                            "completed" -> "✅"
                            "in_progress" -> "⏳"
                            else -> "⬜"
                        }
                        append("$statusIcon [${entry.priority}] ${entry.content}\n")
                    }
                }
                messageAdapter.addMessage(
                    ChatMessage(
                        type = MessageType.PLAN,
                        sender = "计划",
                        content = planText
                    )
                )
            }
            is TaskFinishMessage -> {
                messageAdapter.addMessage(
                    ChatMessage(
                        type = MessageType.TASK_FINISH,
                        sender = "系统",
                        content = "任务完成: ${message.stopReason}"
                    )
                )
            }
            is ErrorMessage -> {
                messageAdapter.addMessage(
                    ChatMessage(
                        type = MessageType.ERROR,
                        sender = "错误",
                        content = message.message
                    )
                )
            }
            else -> {
                android.util.Log.d("MainActivity", "Unknown message type: ${message.javaClass.simpleName}")
            }
        }

        // Scroll to bottom
        binding.messagesRecyclerView.post {
            binding.messagesRecyclerView.smoothScrollToPosition(messageAdapter.itemCount - 1)
        }
    }

    private fun approveToolCall(toolId: String) {
        lifecycleScope.launch {
            try {
                iFlowClient?.approveToolCall(toolId)
                showToast("已批准工具调用")
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Approve tool call error", e)
                showToast("批准失败: ${e.message}")
            }
        }
    }

    private fun rejectToolCall(toolId: String) {
        lifecycleScope.launch {
            try {
                iFlowClient?.rejectToolCall(toolId)
                showToast("已拒绝工具调用")
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Reject tool call error", e)
                showToast("拒绝失败: ${e.message}")
            }
        }
    }

    private fun updateStatus(status: String) {
        binding.statusText.text = status
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.messageEditText.windowToken, 0)
    }

    override fun onDestroy() {
        super.onDestroy()
        disconnect()
    }
}