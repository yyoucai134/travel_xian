<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '../api/travel';

const router = useRouter();
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
});
const isSubmitting = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

const submitRegister = async (e: Event) => {
  e.preventDefault();
  
  // 表单验证
  if (!registerForm.value.username) {
    errorMessage.value = '请输入用户名';
    return;
  }
  
  if (!registerForm.value.password) {
    errorMessage.value = '请输入密码';
    return;
  }
  
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致';
    return;
  }
  
  if (!registerForm.value.email) {
    errorMessage.value = '请输入邮箱';
    return;
  }
  
  isSubmitting.value = true;
  errorMessage.value = '';
  successMessage.value = '';
  
  try {
    // 调用注册API
    const response = await register(registerForm.value.username, registerForm.value.password, registerForm.value.email);
    console.log('注册成功:', response);
    
    // 显示成功消息
    successMessage.value = '注册成功！正在跳转到登录页面...';
    
    // 3秒后跳转到登录页面
    setTimeout(() => {
      router.push('/login');
    }, 3000);
  } catch (error: any) {
    console.error('注册失败:', error);
    errorMessage.value = error.response?.data?.message || '注册失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

const goToLogin = () => {
  router.push('/login');
};
</script>

<template>
  <div class="register">
    <h2>用户注册</h2>
    <p class="subtitle">创建您的账户</p>
    
    <form @submit="submitRegister" class="register-form">
      <div class="form-group">
        <label for="username">用户名：</label>
        <input 
          type="text" 
          id="username" 
          v-model="registerForm.username" 
          placeholder="请输入用户名" 
          :disabled="isSubmitting"
        />
      </div>
      
      <div class="form-group">
        <label for="email">邮箱：</label>
        <input 
          type="email" 
          id="email" 
          v-model="registerForm.email" 
          placeholder="请输入邮箱" 
          :disabled="isSubmitting"
        />
      </div>
      
      <div class="form-group">
        <label for="password">密码：</label>
        <input 
          type="password" 
          id="password" 
          v-model="registerForm.password" 
          placeholder="请输入密码" 
          :disabled="isSubmitting"
        />
      </div>
      
      <div class="form-group">
        <label for="confirmPassword">确认密码：</label>
        <input 
          type="password" 
          id="confirmPassword" 
          v-model="registerForm.confirmPassword" 
          placeholder="请再次输入密码" 
          :disabled="isSubmitting"
        />
      </div>
      
      <div v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>
      
      <div v-if="successMessage" class="success-message">
        {{ successMessage }}
      </div>
      
      <button 
        type="submit" 
        class="register-btn" 
        :disabled="isSubmitting"
      >
        {{ isSubmitting ? '注册中...' : '注册' }}
      </button>
      
      <div class="login-link">
        已有账户？ <a href="#" @click.prevent="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<style scoped>
.register {
  max-width: 400px;
  margin: 0 auto;
  padding: 2rem;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.register-form {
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

.register-btn {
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

.register-btn:hover:not(:disabled) {
  background: #6b4423;
}

.register-btn:disabled {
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

.success-message {
  margin-top: 1rem;
  padding: 1rem;
  background: #e8f5e8;
  border-radius: 4px;
  text-align: center;
  color: #2e7d32;
  font-weight: 600;
}

.login-link {
  margin-top: 1.5rem;
  text-align: center;
  color: #666;
}

.login-link a {
  color: #3d2914;
  text-decoration: none;
  font-weight: 600;
}

.login-link a:hover {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .register {
    padding: 1rem;
  }
  
  .register-form {
    padding: 1.5rem;
  }
}
</style>