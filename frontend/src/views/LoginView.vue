<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/travel';

const router = useRouter();
const loginForm = ref({
  username: '',
  password: '',
  remember: false
});
const isSubmitting = ref(false);
const errorMessage = ref('');

const submitLogin = async (e: Event) => {
  e.preventDefault();
  
  if (!loginForm.value.username || !loginForm.value.password) {
    errorMessage.value = '请输入用户名和密码';
    return;
  }
  
  isSubmitting.value = true;
  errorMessage.value = '';
  
  try {
    // 调用登录API
    const response = await login(loginForm.value.username, loginForm.value.password);
    console.log('登录成功:', response);
    
    // 存储token和用户名
    localStorage.setItem('token', response.data.token);
    localStorage.setItem('username', response.data.user.username);
    
    // 跳转到首页
    router.push('/');
  } catch (error: any) {
    console.error('登录失败:', error);
    errorMessage.value = error.response?.data?.message || '登录失败，请检查用户名和密码';
  } finally {
    isSubmitting.value = false;
  }
};

const goToRegister = () => {
  router.push('/register');
};
</script>

<template>
  <div class="login-container">
    <!-- 左侧绿色背景区域 -->
    <div class="login-left">
      <div class="login-left-content">
        <h1>西安旅游</h1>
        <p class="login-left-subtitle">探索古都魅力，开启文化之旅</p>
        
        <div class="login-left-features">
          <div class="feature-item">
            <div class="feature-icon">🗺️</div>
            <p>智能行程规划</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🏛️</div>
            <p>历史文化探索</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🏯</div>
            <p>景点大全</p>
          </div>
        </div>
        

      </div>
    </div>
    
    <!-- 右侧登录表单区域 -->
    <div class="login-right">
      <div class="login-form-container">
        <h2>欢迎回来</h2>
        <p class="login-right-subtitle">请登录你的账号</p>
        
        <form @submit="submitLogin" class="login-form">
          <div class="form-group">
            <div class="input-with-icon">
              <span class="input-icon">👤</span>
              <input 
                type="text" 
                id="username" 
                v-model="loginForm.username" 
                placeholder="请输入用户名" 
                :disabled="isSubmitting"
              />
            </div>
          </div>
          
          <div class="form-group">
            <div class="input-with-icon">
              <span class="input-icon">🔒</span>
              <input 
                type="password" 
                id="password" 
                v-model="loginForm.password" 
                placeholder="请输入密码" 
                :disabled="isSubmitting"
              />
            </div>
          </div>
          
          <div class="form-options">
            <div class="remember-me">
              <input 
                type="checkbox" 
                id="remember" 
                v-model="loginForm.remember"
                :disabled="isSubmitting"
              />
              <label for="remember">记住密码</label>
            </div>
            <a href="#" class="forgot-password">忘记密码？</a>
          </div>
          
          <div v-if="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>
          
          <button 
            type="submit" 
            class="login-btn" 
            :disabled="isSubmitting"
          >
            {{ isSubmitting ? '登录中...' : '登录' }}
          </button>
          
          <div class="register-link">
            还没有账号？ <a href="#" @click.prevent="goToRegister">立即注册</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* 左侧绿色背景区域 */
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #8b4513 0%, #d2b48c 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-left::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 0 50% 50% 0 / 0 100% 100% 0;
}

.login-left-content {
  z-index: 1;
  color: white;
  text-align: center;
  padding: 0 2rem;
}

.login-left h1 {
  font-size: 3rem;
  font-weight: 700;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.login-left-subtitle {
  font-size: 1.2rem;
  margin-bottom: 3rem;
  opacity: 0.9;
}

.login-left-features {
  display: flex;
  justify-content: center;
  gap: 3rem;
  margin-bottom: 4rem;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.feature-icon {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  background: rgba(255, 255, 255, 0.2);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.feature-item p {
  font-size: 1rem;
  font-weight: 500;
  margin: 0;
}

.login-left-footer {
  position: absolute;
  bottom: 2rem;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.progress-bar {
  width: 200px;
  height: 4px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
  overflow: hidden;
}

.progress {
  width: 30%;
  height: 100%;
  background: #f5deb3;
  border-radius: 2px;
  animation: progress 3s linear infinite;
}

@keyframes progress {
  0% {
    width: 0;
  }
  50% {
    width: 70%;
  }
  100% {
    width: 0;
  }
}

.time {
  font-size: 1rem;
  font-weight: 500;
  margin: 0;
  color: #f5deb3;
}

/* 右侧登录表单区域 */
.login-right {
  flex: 1;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-form-container {
  background: white;
  border-radius: 12px;
  padding: 3rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 400px;
}

.login-right h2 {
  font-size: 1.8rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #333;
}

.login-right-subtitle {
  font-size: 1rem;
  color: #666;
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.input-with-icon {
  position: relative;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  transition: border-color 0.3s ease;
}

.input-with-icon:focus-within {
  border-color: #8b4513;
  box-shadow: 0 0 0 2px rgba(139, 69, 19, 0.1);
}

.input-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  color: #8b4513;
  font-size: 1.1rem;
}

.input-with-icon input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: none;
  font-size: 1rem;
  outline: none;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  font-size: 0.9rem;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #666;
}

.remember-me input[type="checkbox"] {
  width: auto;
  cursor: pointer;
}

.forgot-password {
  color: #8b4513;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.forgot-password:hover {
  color: #5d2f0f;
  text-decoration: underline;
}

.error-message {
  margin-bottom: 1.5rem;
  padding: 1rem;
  background: #ffebee;
  border-radius: 8px;
  text-align: center;
  color: #c62828;
  font-weight: 600;
  font-size: 0.9rem;
}

.login-btn {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #8b4513 0%, #d2b48c 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s ease;
  margin-bottom: 1.5rem;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.3);
}

.login-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.register-link {
  text-align: center;
  font-size: 0.9rem;
  color: #666;
}

.register-link a {
  color: #8b4513;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.register-link a:hover {
  color: #5d2f0f;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-left {
    height: 40vh;
    border-radius: 0 0 50% 50% / 0 0 20% 20%;
  }
  
  .login-left h1 {
    font-size: 2rem;
  }
  
  .login-left-features {
    gap: 2rem;
  }
  
  .feature-icon {
    width: 60px;
    height: 60px;
    font-size: 1.8rem;
  }
  
  .login-form-container {
    padding: 2rem;
    margin-top: -3rem;
    width: 85%;
  }
}

@media (max-width: 480px) {
  .login-left-features {
    gap: 1.5rem;
  }
  
  .feature-icon {
    width: 50px;
    height: 50px;
    font-size: 1.5rem;
  }
  
  .login-form-container {
    padding: 1.5rem;
  }
  
  .login-right h2 {
    font-size: 1.5rem;
  }
}
</style>