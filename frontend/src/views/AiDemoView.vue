<!-- AiDemoView.vue - 优化后 -->
<script setup lang="ts">
import { ref } from "vue";
import { aiChat } from "../api/travel";

// 对话相关状态
const input = ref("");
const loading = ref(false);
const error = ref("");

// 对话历史
const conversation = ref<Array<{ role: 'user' | 'assistant'; content: string }>>([
  {
    role: 'assistant',
    content: '您好！我是古都智旅AI助手，很高兴为您服务。关于西安旅游的任何问题，都可以问我哦~'
  }
]);

// 常见问题
const commonQuestions = [
  '西安有哪些必去的景点？',
  '西安的特色美食有哪些？',
  '什么时候去西安旅游最好？',
  '西安的交通如何？',
  '西安的住宿推荐？'
];

// 发送消息
async function send() {
  if (!input.value.trim()) return;

  const userMessage = input.value;

  conversation.value.push({
    role: 'user',
    content: userMessage
  });

  loading.value = true;
  error.value = '';

  try {
    const history = conversation.value.slice(0, -1).map(msg => ({
      role: msg.role,
      content: msg.content
    }));

    const res = await aiChat(userMessage, history);

    if (res.code !== 0) {
      error.value = res.message || "请求失败";
      return;
    }

    conversation.value.push({
      role: 'assistant',
      content: typeof res.data === 'string' ? res.data : res.data?.reply || ""
    });
  } catch {
    error.value = "网络连接失败，请稍后重试";
  } finally {
    loading.value = false;
    input.value = "";
  }
}

// 快速提问
function quickQuestion(question: string) {
  input.value = question;
  send();
}

// 清空对话
function clearConversation() {
  conversation.value = [
    {
      role: 'assistant',
      content: '您好！我是古都智旅AI助手，很高兴为您服务。关于西安旅游的任何问题，都可以问我哦~'
    }
  ];
  error.value = '';
}
</script>

<template>
  <div class="ai-chat-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>AI智能对话</h1>
      <p>智能旅行顾问，24小时在线解答您的疑问</p>
    </div>

    <!-- 对话卡片 -->
    <div class="chat-card">
      <!-- 卡片头部 -->
      <div class="card-header">
        <div class="header-left">
          <span class="ai-avatar">🤖</span>
          <div class="header-info">
            <h2>古都智旅小助手</h2>
            <span class="online-badge">● 在线</span>
          </div>
        </div>
        <button class="clear-btn" @click="clearConversation">
          <span>🗑️</span> 清空对话
        </button>
      </div>

      <!-- 提示信息 -->
      <div class="hint-banner">
        <span class="hint-icon">💡</span>
        <span>AI助手内容由人工智能生成，仅供参考</span>
      </div>

      <!-- 对话历史区域 -->
      <div class="chat-history" ref="chatHistoryRef">
        <div
            v-for="(message, index) in conversation"
            :key="index"
            :class="['message', message.role]"
        >
          <div class="message-avatar">
            {{ message.role === 'user' ? '👤' : '🤖' }}
          </div>
          <div class="message-bubble">
            <div class="message-content">{{ message.content }}</div>
            <div class="message-time">{{ new Date().toLocaleTimeString() }}</div>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="message assistant">
          <div class="message-avatar">🤖</div>
          <div class="message-bubble loading-bubble">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 错误提示 -->
      <div v-if="error" class="error-message">
        <span class="error-icon">⚠️</span>
        {{ error }}
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <textarea
              v-model="input"
              rows="2"
              class="message-input"
              placeholder="输入您的问题，例如：兵马俑门票多少钱？"
              @keyup.enter.exact.prevent="send"
          />
          <button
              type="button"
              class="send-btn"
              :disabled="loading || !input.trim()"
              @click="send"
          >
            <span>✈️</span>
            {{ loading ? "发送中" : "发送" }}
          </button>
        </div>
      </div>

      <!-- 常见问题 -->
      <div class="common-questions">
        <div class="questions-header">
          <span class="questions-icon">📌</span>
          <h3>常见问题</h3>
        </div>
        <div class="question-list">
          <button
              v-for="(question, index) in commonQuestions"
              :key="index"
              class="question-btn"
              @click="quickQuestion(question)"
          >
            {{ question }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-chat-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 1rem 0;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 2rem;
}

.page-header h1 {
  font-size: 1.8rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
  letter-spacing: -0.01em;
}

.page-header p {
  color: #888;
  font-size: 0.9rem;
}

/* 对话卡片 */
.chat-card {
  background: white;
  border-radius: 28px;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  border: 1px solid #f0ebe4;
  transition: box-shadow 0.3s ease;
}

.chat-card:hover {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.2rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.ai-avatar {
  font-size: 2rem;
}

.header-info h2 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.2rem 0;
}

.online-badge {
  font-size: 0.7rem;
  color: #4caf50;
  letter-spacing: 0.3px;
}

.clear-btn {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  background: transparent;
  border: 1px solid #e0d8d0;
  padding: 0.4rem 0.9rem;
  border-radius: 40px;
  font-size: 0.8rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.clear-btn:hover {
  background: #f5f0ea;
  border-color: #d9b382;
  color: #b45f2b;
}

/* 提示横幅 */
.hint-banner {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.7rem 1.5rem;
  background: linear-gradient(135deg, #faf8f5 0%, #f5f0ea 100%);
  font-size: 0.75rem;
  color: #999;
  border-bottom: 1px solid #f0ebe4;
}

.hint-icon {
  font-size: 0.9rem;
}

/* 对话历史 */
.chat-history {
  height: 420px;
  overflow-y: auto;
  padding: 1.5rem;
  background: #ffffff;
}

/* 消息样式 */
.message {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1.25rem;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-avatar {
  width: 36px;
  height: 36px;
  background: #f5f0ea;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: #e8e0d5;
}

.message-bubble {
  max-width: 75%;
  flex: 1;
}

.message.user {
  flex-direction: row-reverse;
}

.message.user .message-bubble {
  text-align: right;
}

.message-content {
  background: #f5f0ea;
  padding: 0.85rem 1.1rem;
  border-radius: 20px;
  font-size: 0.9rem;
  line-height: 1.5;
  color: #2c2416;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.user .message-content {
  background: #e8e0d5;
}

.message-time {
  font-size: 0.65rem;
  color: #bbb;
  margin-top: 0.35rem;
  padding: 0 0.5rem;
}

/* 加载动画 */
.loading-bubble {
  background: #f5f0ea;
  padding: 0.85rem 1.2rem;
  border-radius: 20px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  align-items: center;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #d9b382;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) {
  animation-delay: 0s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-6px);
    opacity: 1;
  }
}

/* 错误消息 */
.error-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 1.5rem 1rem 1.5rem;
  padding: 0.75rem 1rem;
  background: #fff5f5;
  border-radius: 12px;
  color: #e53e3e;
  font-size: 0.85rem;
  border-left: 3px solid #e53e3e;
}

.error-icon {
  font-size: 1rem;
}

/* 输入区域 */
.input-area {
  padding: 1rem 1.5rem 1.5rem;
  border-top: 1px solid #f0ebe4;
  background: #ffffff;
}

.input-wrapper {
  display: flex;
  gap: 0.75rem;
  align-items: flex-end;
}

.message-input {
  flex: 1;
  padding: 0.85rem 1rem;
  border: 1px solid #e0d8d0;
  border-radius: 20px;
  font-size: 0.9rem;
  font-family: inherit;
  resize: none;
  background: #ffffff;
  transition: all 0.2s ease;
  line-height: 1.4;
}

.message-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.send-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #b45f2b;
  color: white;
  border: none;
  padding: 0.7rem 1.3rem;
  border-radius: 40px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-1px);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 常见问题 */
.common-questions {
  padding: 1rem 1.5rem 1.5rem;
  border-top: 1px solid #f0ebe4;
  background: #faf8f5;
}

.questions-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.questions-icon {
  font-size: 0.9rem;
}

.common-questions h3 {
  font-size: 0.85rem;
  font-weight: 500;
  color: #888;
  margin: 0;
}

.question-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
}

.question-btn {
  background: white;
  border: 1px solid #e0d8d0;
  padding: 0.5rem 1rem;
  border-radius: 40px;
  font-size: 0.8rem;
  color: #4a4a4a;
  cursor: pointer;
  transition: all 0.2s ease;
}

.question-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

/* 滚动条样式 */
.chat-history::-webkit-scrollbar {
  width: 5px;
}

.chat-history::-webkit-scrollbar-track {
  background: #f0ebe4;
  border-radius: 10px;
}

.chat-history::-webkit-scrollbar-thumb {
  background: #d9b382;
  border-radius: 10px;
}

.chat-history::-webkit-scrollbar-thumb:hover {
  background: #b45f2b;
}

/* 响应式 */
@media (max-width: 768px) {
  .ai-chat-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .card-header {
    padding: 1rem;
  }

  .chat-history {
    height: 380px;
    padding: 1rem;
  }

  .message-bubble {
    max-width: 85%;
  }

  .message-content {
    font-size: 0.85rem;
    padding: 0.7rem 0.9rem;
  }

  .input-area {
    padding: 0.8rem 1rem 1.2rem;
  }

  .common-questions {
    padding: 0.8rem 1rem 1.2rem;
  }

  .send-btn span:first-child {
    display: none;
  }

  .send-btn {
    padding: 0.7rem 1rem;
  }
}

@media (max-width: 480px) {
  .message-avatar {
    width: 30px;
    height: 30px;
    font-size: 1rem;
  }

  .message-bubble {
    max-width: 90%;
  }

  .question-btn {
    font-size: 0.75rem;
    padding: 0.4rem 0.8rem;
  }
}
</style>