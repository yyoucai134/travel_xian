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
      error.value = res.message || "错误";
      return;
    }
    
    conversation.value.push({
      role: 'assistant',
      content: typeof res.data === 'string' ? res.data : res.data?.reply || ""
    });
  } catch {
    error.value = "请求失败：请检查后端 DashScope 密钥与网络（见 README）。";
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
      role: 'assistant' as const,
      content: '你好！我是西安旅游智能助手，有什么可以帮您的吗？'
    }
  ];
  error.value = '';
}
</script>

<template>
  <section class="ai-chat-container">
    <h1>AI智能对话</h1>
    
    <!-- 智能对话 -->
    <div class="card">
      <div class="card-header">
        <h2>AI 智能对话</h2>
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
          <div class="message-content" v-if="message.role === 'user'">
            {{ message.content }}
          </div>
          <div class="message-content" v-else>{{ message.content }}</div>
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
  padding: 2rem 0;
}

.ai-chat-container h1 {
  color: #8b4513;
  text-align: center;
  margin-bottom: 2rem;
  font-size: 2rem;
  font-family: "STZhongsong", "SimSun", serif;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.1);
  border-bottom: 3px solid #c9a227;
  padding-bottom: 1rem;
  display: inline-block;
  width: 100%;
}

.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  /* 古典纹理 */
  background-image: 
    linear-gradient(rgba(168, 28, 0, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(168, 28, 0, 0.02) 1px, transparent 1px);
  background-size: 15px 15px;
  background-position: center center;
  border-top: 4px solid #a81c00;
  border-left: 2px solid #c9a227;
  border-right: 2px solid #c9a227;
  border-bottom: 4px solid #a81c00;
}

.card-header {
  margin-bottom: 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e5ddd0;
}

.card-header h2 {
  margin-top: 0;
  color: #8b4513;
  margin-bottom: 0.5rem;
  font-family: "STZhongsong", "SimSun", serif;
  font-size: 1.5rem;
}

.clear-btn {
  background: #f0f0f0;
  border: 1px solid #d4c4b0;
  padding: 0.25rem 0.75rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.875rem;
  align-self: flex-start;
  transition: all 0.3s ease;
  font-family: "Microsoft YaHei", "SimSun", serif;
  background: linear-gradient(135deg, #f7f3ed 0%, #f0ebe3 100%);
  border: 1px solid #c9a227;
}

.clear-btn:hover {
  background: #e0e0e0;
  background: linear-gradient(135deg, #f0ebe3 0%, #e5ddd0 100%);
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.hint {
  color: #6b6358;
  font-size: 0.9rem;
  margin-bottom: 1.5rem;
  font-family: "Microsoft YaHei", "SimSun", serif;
  background: rgba(201, 162, 39, 0.1);
  padding: 0.75rem;
  border-radius: 8px;
  border-left: 3px solid #c9a227;
}

/* 按钮样式 */
.btn {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 100%);
  color: #fff;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  font-family: "Microsoft YaHei", "SimSun", serif;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #c44536 0%, #a81c00 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 对话部分样式 */
.chat-history {
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: 1rem;
  padding: 1rem;
  background: #f9f6f1;
  border-radius: 8px;
  border: 1px solid #e5ddd0;
  /* 古典纹理 */
  background-image: 
    linear-gradient(rgba(168, 28, 0, 0.01) 1px, transparent 1px),
    linear-gradient(90deg, rgba(168, 28, 0, 0.01) 1px, transparent 1px);
  background-size: 10px 10px;
  background-position: center center;
}

.message {
  margin-bottom: 1rem;
  max-width: 80%;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-family: "Microsoft YaHei", "SimSun", serif;
  line-height: 1.5;
}

.message.user {
  align-self: flex-end;
  background: linear-gradient(135deg, #e8e0d5 0%, #d4c4b0 100%);
  margin-left: auto;
  border-bottom-right-radius: 2px;
  border: 1px solid #c4b497;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.message.assistant {
  align-self: flex-start;
  background: #ffffff;
  border: 1px solid #e5ddd0;
  border-bottom-left-radius: 2px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.loading-message {
  text-align: center;
  padding: 1rem;
  color: #6b6358;
  font-family: "Microsoft YaHei", "SimSun", serif;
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
  font-family: "Microsoft YaHei", "SimSun", serif;
  background: #fff;
  box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.input:focus {
  outline: none;
  border-color: #c9a227;
  box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.1), 0 0 0 3px rgba(201, 162, 39, 0.1);
}

.error-message {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  color: #c62828;
  border-radius: 4px;
  font-size: 0.875rem;
  font-family: "Microsoft YaHei", "SimSun", serif;
  border-left: 4px solid #c62828;
}

.common-questions {
  border-top: 2px solid #e5ddd0;
  padding-top: 1.5rem;
}

.common-questions h3 {
  margin-top: 0;
  color: #8b4513;
  margin-bottom: 1rem;
  font-size: 1rem;
  font-family: "STZhongsong", "SimSun", serif;
  border-bottom: 1px solid #c9a227;
  padding-bottom: 0.5rem;
  display: inline-block;
}

.question-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.question-btn {
  background: linear-gradient(135deg, #f7f3ed 0%, #f0ebe3 100%);
  border: 1px solid #d4c4b0;
  padding: 0.5rem 1rem;
  border-radius: 16px;
  cursor: pointer;
  font-size: 0.875rem;
  white-space: nowrap;
  transition: all 0.3s ease;
  font-family: "Microsoft YaHei", "SimSun", serif;
  border: 1px solid #c9a227;
}

.question-btn:hover {
  background: linear-gradient(135deg, #f0ebe3 0%, #e5ddd0 100%);
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

code {
  background: #f0ebe3;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  font-family: "Courier New", monospace;
  color: #8b4513;
  border: 1px solid #d4c4b0;
}

/* 滚动条样式 */
.chat-history::-webkit-scrollbar {
  width: 8px;
}

.chat-history::-webkit-scrollbar-track {
  background: #f9f6f1;
  border-radius: 4px;
}

.chat-history::-webkit-scrollbar-thumb {
  background: #c9a227;
  border-radius: 4px;
}

.chat-history::-webkit-scrollbar-thumb:hover {
  background: #a81c00;
}

@media (max-width: 768px) {
  .ai-chat-container {
    padding: 1rem;
  }
  
  .input-area {
    flex-direction: column;
  }
  
  .btn {
    align-self: stretch;
  }
  
  .message {
    max-width: 90%;
  }
  
  .card {
    padding: 1rem;
  }
  
  .ai-chat-container h1 {
    font-size: 1.5rem;
  }
  
  .card-header h2 {
    font-size: 1.2rem;
  }
}
</style>