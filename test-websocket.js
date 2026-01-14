const WebSocket = require('ws');

const ws = new WebSocket('ws://localhost:8099/acp?peer=iflow');

ws.on('open', function open() {
  console.log('Connected to iFlow ACP server');

  // 测试不同的消息格式，包括可能的初始化命令
  const testMessages = [
    // 可能的初始化命令
    '//start',
    '//init',
    '//ready',
    
    // 纯文本
    '你好',
    'hello',
    
    // JSON 格式
    JSON.stringify({ type: 'message', content: '你好' }),
    JSON.stringify({ role: 'user', content: '你好' }),
    JSON.stringify({ message: '你好' }),
    JSON.stringify({ type: 'user', content: '你好' }),
    JSON.stringify({ type: 'prompt', content: '你好' }),
    JSON.stringify({ type: 'query', content: '你好' }),
    
    // 带 command 的格式
    JSON.stringify({ command: 'hello' }),
    JSON.stringify({ action: 'message', content: '你好' }),
  ];

  // 逐个发送测试消息
  let index = 0;
  const sendNext = () => {
    if (index < testMessages.length) {
      const msg = testMessages[index];
      console.log(`\n[${index + 1}/${testMessages.length}] Sending:`, msg);
      ws.send(msg);
      index++;
      setTimeout(sendNext, 3000); // 每3秒发送一条，给更多时间等待响应
    } else {
      console.log('\nAll test messages sent');
      setTimeout(() => ws.close(), 5000);
    }
  };

  // 等待2秒后开始发送
  setTimeout(sendNext, 2000);
});

ws.on('message', function message(data) {
  console.log('✅ Received:', data.toString());
});

ws.on('error', function error(err) {
  console.error('❌ WebSocket error:', err);
});

ws.on('close', function close() {
  console.log('🔌 Disconnected');
});

// 60秒后自动关闭
setTimeout(() => {
  console.log('⏰ Timeout, closing connection');
  ws.close();
  process.exit(0);
}, 60000);