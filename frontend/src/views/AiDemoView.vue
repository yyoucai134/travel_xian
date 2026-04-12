<script setup lang="ts">
import { ref } from "vue";
import { aiChat } from "../api/travel";

const input = ref("");
const loading = ref(false);
const error = ref("");

// 对话历史
const conversation = ref<Array<{ role: 'user' | 'assistant'; content: string }>>([
  {
    role: 'assistant',
    content: '你好！我是西安旅游智能助手，有什么可以帮您的吗？'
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
  
  // 添加用户消息到对话历史
  conversation.value.push({
    role: 'user',
    content: input.value
  });
  
  loading.value = true;
  error.value = '';
  
  try {
    // 构建包含上下文的消息
    const contextMessage = buildContextMessage();
    const res = await aiChat(contextMessage);
    
    if (res.code !== 0) {
      error.value = res.message || "错误";
      return;
    }
    
    // 添加AI回复到对话历史
    conversation.value.push({
      role: 'assistant',
      content: res.data?.reply || ""
    });
  } catch {
    error.value = "请求失败：请检查后端 DashScope 密钥与网络（见 README）。";
  } finally {
    loading.value = false;
    input.value = "";
  }
}

// 构建包含上下文的消息
function buildContextMessage() {
  let context = "你是西安旅游智能助手，需要根据上下文回答用户问题。\n";
  context += "上下文：\n";
  
  // 只取最近的5条消息作为上下文，避免消息过长
  const recentMessages = conversation.value.slice(-5);
  recentMessages.forEach((msg: { role: 'user' | 'assistant'; content: string }) => {
    context += `${msg.role === 'user' ? '用户' : '助手'}: ${msg.content}\n`;
  });
  
  return context;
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
      role: 'assistant' as const,
      content: '你好！我是西安旅游智能助手，有什么可以帮您的吗？'
    }
  ];
  error.value = '';
}
</script>

<template>
  <section class="ai-chat-container">
    <div class="card">
      <div class="chat-header">
        <h2>AI 对话助手</h2>
        <button class="clear-btn" @click="clearConversation">清空对话</button>
      </div>
      <p class="hint">后端走 Spring AI 的 OpenAI 兼容客户端，默认对接阿里云百炼；密钥请在后端配置 <code>DASHSCOPE_API_KEY</code>。</p>
      
      <!-- 对话历史 -->
      <div class="chat-history">
        <div 
          v-for="(message, index) in conversation" 
          :key="index" 
          :class="['message', message.role]"
        >
          <div class="message-content">
            {{ message.content }}
          </div>
        </div>
        <div v-if="loading" class="loading-message">
          <span class="loading-dots">AI正在思考</span>
        </div>
      </div>
      
      <!-- 错误消息 -->
      <div v-if="error" class="error-message">
        {{ error }}
      </div>
      
      <!-- 输入区域 -->
      <div class="input-area">
        <textarea 
          v-model="input" 
          rows="3" 
          class="input" 
          placeholder="请输入您的问题..."
          @keyup.enter.exact="send"
        />
        <button type="button" class="btn" :disabled="loading || !input.trim()" @click="send">
          {{ loading ? "发送中..." : "发送" }}
        </button>
      </div>
      
      <!-- 常见问题 -->
      <div class="common-questions">
        <h3>常见问题</h3>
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
  </section>
</template>

<style scoped>
.ai-chat-container {
  max-width: 800px;
  margin: 0 auto;
}

.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 12px;
  padding: 1.5rem;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

h2 {
  margin-top: 0;
  color: #8b4513;
}

.clear-btn {
  background: #f0f0f0;
  border: 1px solid #d4c4b0;
  padding: 0.25rem 0.75rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.875rem;
}

.clear-btn:hover {
  background: #e0e0e0;
}

.hint {
  color: #6b6358;
  font-size: 0.9rem;
  margin-bottom: 1.5rem;
}

.chat-history {
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: 1rem;
  padding: 1rem;
  background: #f9f6f1;
  border-radius: 8px;
}

.message {
  margin-bottom: 1rem;
  max-width: 80%;
  padding: 0.75rem 1rem;
  border-radius: 8px;
}

.message.user {
  align-self: flex-end;
  background: #e8e0d5;
  margin-left: auto;
  border-bottom-right-radius: 2px;
}

.message.assistant {
  align-self: flex-start;
  background: #ffffff;
  border: 1px solid #e5ddd0;
  border-bottom-left-radius: 2px;
}

.loading-message {
  text-align: center;
  padding: 1rem;
  color: #6b6358;
}

.loading-dots::after {
  content: '';
  animation: dots 1.5s infinite;
}

@keyframes dots {
  0%, 20% {
    content: '';
  }
  40% {
    content: '.';
  }
  60% {
    content: '..';
  }
  80%, 100% {
    content: '...';
  }
}

.input-area {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.input {
  flex: 1;
  padding: 0.75rem;
  border-radius: 8px;
  border: 1px solid #d4c4b0;
  font: inherit;
  resize: vertical;
}

.btn {
  background: #6b4423;
  color: #fff;
  border: none;
  padding: 0 1.5rem;
  border-radius: 8px;
  cursor: pointer;
  align-self: flex-end;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error-message {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  color: #c62828;
  border-radius: 4px;
  font-size: 0.875rem;
}

.common-questions {
  border-top: 1px solid #e5ddd0;
  padding-top: 1.5rem;
}

.common-questions h3 {
  margin-top: 0;
  color: #8b4513;
  margin-bottom: 1rem;
  font-size: 1rem;
}

.question-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.question-btn {
  background: #f0f0f0;
  border: 1px solid #d4c4b0;
  padding: 0.5rem 1rem;
  border-radius: 16px;
  cursor: pointer;
  font-size: 0.875rem;
  white-space: nowrap;
}

.question-btn:hover {
  background: #e0e0e0;
}

code {
  background: #f0ebe3;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
}

@media (max-width: 768px) {
  .input-area {
    flex-direction: column;
  }
  
  .btn {
    align-self: stretch;
    padding: 0.75rem;
  }
  
  .message {
    max-width: 90%;
  }
}
</style>
