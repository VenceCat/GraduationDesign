<template>
  <div class="register-page">
    <div class="register-card">
      <h1>创建账户</h1>
      <p>加入极客数谈社区</p>
      
      <!-- 提示信息 -->
      <div v-if="message" class="message" :class="{ error: isError }">
        {{ message }}
      </div>

      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input 
            type="text" 
            v-model="form.username" 
            placeholder="请输入用户名"
            required
          />
        </div>
        
        <div class="form-group">
          <label>邮箱</label>
          <input 
            type="email" 
            v-model="form.email" 
            placeholder="请输入邮箱"
            required
          />
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input 
            type="password" 
            v-model="form.password" 
            placeholder="请输入密码"
            required
          />
        </div>
        
        <button type="submit" class="submit-btn" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          <span>{{ loading ? '注册中...' : '注册' }}</span>
        </button>
      </form>
      
      <p class="footer-text">
        已有账户？<router-link to="/login">立即登录</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { register } from '@/api'

export default {
  name: 'RegisterPage',
  data() {
    return {
      form: {
        username: '',
        email: '',
        password: ''
      },
      loading: false,
      message: '',
      isError: false
    }
  },
  methods: {
    async handleRegister() {
      this.loading = true
      this.message = ''
      
      try {
        const res = await register(this.form)
        
        if (res.data.code === 200) {
          this.isError = false
          this.message = '注册成功！正在跳转到登录页...'
          
          // 跳转到登录页
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          this.isError = true
          this.message = res.data.message
        }
      } catch (error) {
        this.isError = true
        this.message = '注册失败，请检查网络连接'
      }
      
      this.loading = false
    }
  }
}
</script>

<style scoped>
.register-page {
  min-height: calc(100vh - 120px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  /* 与个人中心、登录页统一背景 */
  background: #f8fafc;
}

.register-card {
  width: 100%;
  max-width: 400px;
  background: white;
  border: 1px solid #e2e8f0;
  /* 统一的圆角 */
  border-radius: 20px;
  padding: 48px;
  text-align: center;
  /* 三层阴影体系（与个人中心、登录页完全一致） */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
}

/* 悬浮效果（与个人中心统一） */
.register-card:hover {
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
  transform: translateY(-2px);
}

/* 标题样式优化 */
h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.register-card > p:first-of-type {
  font-size: 15px;
  color: #64748b;
  margin-bottom: 32px;
}

/* 消息提示优化 */
.message {
  padding: 12px 16px;
  border-radius: 12px;
  margin-bottom: 24px;
  font-size: 14px;
  background: #f0fdf4;
  color: #16a34a;
  border: 1px solid #bbf7d0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.message::before {
  content: '✓';
  font-weight: bold;
}

.message.error {
  background: #fef2f2;
  color: #dc2626;
  border-color: #fecaca;
}

.message.error::before {
  content: '✕';
}

.form-group {
  margin-bottom: 20px;
  text-align: left;
}

label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

input {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  font-size: 15px;
  background: #fafafa;
  transition: all 0.2s;
  box-sizing: border-box;
}

input:hover {
  border-color: #cbd5e1;
  background: white;
}

input:focus {
  outline: none;
  border-color: #2563eb;
  background: white;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

/* 提交按钮优化（与个人中心、登录页统一） */
.submit-btn {
  width: 100%;
  height: 48px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25);
  transition: all 0.2s;
}

.submit-btn:hover:not(:disabled) {
  background: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.35);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
}

/* 按钮加载动画 */
.btn-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 底部文字优化 */
.footer-text {
  margin-top: 24px;
  font-size: 14px;
  color: #64748b;
}

.footer-text a {
  color: #2563eb;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.footer-text a:hover {
  color: #1d4ed8;
  text-decoration: underline;
}

/* 响应式优化 */
@media (max-width: 640px) {
  .register-card {
    padding: 36px 24px;
    border-radius: 16px;
  }
  
  h1 {
    font-size: 24px;
  }
}
</style>