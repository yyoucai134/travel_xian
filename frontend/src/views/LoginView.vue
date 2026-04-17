<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/travel';

const router = useRouter();
const loginForm = ref({
  username: '',
  password: ''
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
    
    // 跳转到游客社区
    router.push('/community');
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
  <div class="login">
    <h2>用户登录</h2>
    <p class="subtitle">请登录您的账户</p>
    
    <form @submit="submitLogin" class="login-form">
      <div class="form-group">
        <label for="username">用户名：</label>
        <input 
          type="text" 
          id="username" 
          v-model="loginForm.username" 
          placeholder="请输入用户名" 
          :disabled="isSubmitting"
        />
      </div>
      
      <div class="form-group">
        <label for="password">密码：</label>
        <input 
          type="password" 
          id="password" 
          v-model="loginForm.password" 
          placeholder="请输入密码" 
          :disabled="isSubmitting"
        />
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
        还没有账户？ <a href="#" @click.prevent="goToRegister">立即注册</a>
      </div>
    </form>
  </div>
</template>

<style scoped>
.login {
  max-width: 400px;
  margin: 0 auto;
  padding: 2rem;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.login-form {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.login-btn {
  width: 100%;
  padding: 0.75rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
  margin-top: 1rem;
}

.login-btn:hover:not(:disabled) {
  background: #6b4423;
}

.login-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.error-message {
  margin-top: 1rem;
  padding: 1rem;
  background: #ffebee;
  border-radius: 4px;
  text-align: center;
  color: #c62828;
  font-weight: 600;
}

.register-link {
  margin-top: 1.5rem;
  text-align: center;
  color: #666;
}

.register-link a {
  color: #3d2914;
  text-decoration: none;
  font-weight: 600;
}

.register-link a:hover {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .login {
    padding: 1rem;
  }
  
  .login-form {
    padding: 1.5rem;
  }
}
</style>