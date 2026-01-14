package com.iflow.mobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.iflow.mobile.databinding.ItemMessageBinding

class MessageAdapter(
    private val messages: MutableList<ChatMessage> = mutableListOf(),
    private val onApproveClick: (String) -> Unit,
    private val onRejectClick: (String) -> Unit
) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    inner class MessageViewHolder(private val binding: ItemMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(message: ChatMessage) {
            binding.senderText.text = message.sender
            binding.messageText.text = message.content
            binding.timeText.text = message.getFormattedTime()

            // Set background based on message type
            val backgroundRes = when (message.type) {
                MessageType.USER -> com.iflow.mobile.R.drawable.message_background_user
                MessageType.ASSISTANT -> com.iflow.mobile.R.drawable.message_background_assistant
                MessageType.TOOL_CALL -> com.iflow.mobile.R.drawable.message_background_tool
                MessageType.PLAN -> com.iflow.mobile.R.drawable.message_background_plan
                MessageType.TASK_FINISH -> com.iflow.mobile.R.drawable.message_background_assistant
                MessageType.ERROR -> com.iflow.mobile.R.drawable.message_background_tool
            }
            binding.messageContainer.setBackgroundResource(backgroundRes)

            // Set text color based on message type
            val textColor = when (message.type) {
                MessageType.USER -> com.iflow.mobile.R.color.white
                else -> com.iflow.mobile.R.color.black
            }
            binding.senderText.setTextColor(
                binding.root.context.getColor(
                    if (message.type == MessageType.USER) com.iflow.mobile.R.color.white
                    else com.iflow.mobile.R.color.primary_color
                )
            )
            binding.messageText.setTextColor(
                binding.root.context.getColor(textColor)
            )

            // Handle tool call actions
            if (message.type == MessageType.TOOL_CALL && message.isPendingApproval) {
                binding.toolActionsLayout.visibility = android.view.View.VISIBLE
                binding.approveButton.setOnClickListener {
                    message.toolCallId?.let { onApproveClick(it) }
                }
                binding.rejectButton.setOnClickListener {
                    message.toolCallId?.let { onRejectClick(it) }
                }
            } else {
                binding.toolActionsLayout.visibility = android.view.View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    fun updateMessageApproval(messageId: String, isApproved: Boolean) {
        val index = messages.indexOfFirst { it.id == messageId }
        if (index != -1) {
            messages[index] = messages[index].copy(isPendingApproval = false)
            notifyItemChanged(index)
        }
    }

    fun clearMessages() {
        messages.clear()
        notifyDataSetChanged()
    }
}