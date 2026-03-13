<template>
  <div class="login-container">
    <div class="bg-pattern"></div>
    <div class="bg-effects">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="gradient-orb orb-3"></div>
      <div class="gradient-orb orb-4"></div>
      <div class="grid-overlay"></div>
      <div class="floating-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
        <div class="shape shape-5"></div>
      </div>
    </div>

    <div class="login-content">
      <div class="login-card">
        <div class="card-glow"></div>
        
        <div class="brand-section">
          <div class="logo-wrapper">
            <div class="logo-bg">
              <BookOpen class="logo-icon" />
            </div>
            <div class="logo-ring"></div>
          </div>
          <h1 class="brand-title">NoteBook</h1>
          <p class="brand-subtitle">记录灵感，书写生活</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group" :class="{ focused: usernameFocused, error: usernameError }">
            <div class="input-wrapper">
              <User class="input-icon" />
              <input
                v-model="form.username"
                type="text"
                placeholder="用户名"
                autocomplete="username"
                @focus="usernameFocused = true"
                @blur="handleUsernameBlur"
              />
              <div class="input-highlight"></div>
            </div>
            <Transition name="fade">
              <span v-if="usernameError" class="error-text">{{ usernameError }}</span>
            </Transition>
          </div>

          <div class="form-group" :class="{ focused: passwordFocused, error: passwordError }">
            <div class="input-wrapper">
              <Lock class="input-icon" />
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="密码"
                autocomplete="current-password"
                @focus="passwordFocused = true"
                @blur="handlePasswordBlur"
              />
              <button 
                type="button" 
                class="toggle-password"
                @click="showPassword = !showPassword"
              >
                <EyeOff v-if="showPassword" class="w-4 h-4" />
                <Eye v-else class="w-4 h-4" />
              </button>
              <div class="input-highlight"></div>
            </div>
            <Transition name="fade">
              <span v-if="passwordError" class="error-text">{{ passwordError }}</span>
            </Transition>
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            <span class="btn-bg"></span>
            <span class="btn-content">
              <Loader2 v-if="loading" class="w-5 h-5 animate-spin" />
              <template v-else>
                <span>登录</span>
                <ArrowRight class="w-5 h-5 ml-2" />
              </template>
            </span>
          </button>
        </form>

        <div class="footer-text">
          <Shield class="w-3.5 h-3.5" />
          <span>数据安全加密存储</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { 
  BookOpen, User, Lock, Eye, EyeOff, ArrowRight, 
  Loader2, Shield 
} from 'lucide-vue-next'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const showPassword = ref(false)
const usernameFocused = ref(false)
const passwordFocused = ref(false)
const usernameError = ref('')
const passwordError = ref('')

const form = ref({
  username: '',
  password: ''
})

function handleUsernameBlur() {
  usernameFocused.value = false
  if (!form.value.username) {
    usernameError.value = '请输入用户名'
  } else {
    usernameError.value = ''
  }
}

function handlePasswordBlur() {
  passwordFocused.value = false
  if (!form.value.password) {
    passwordError.value = '请输入密码'
  } else {
    passwordError.value = ''
  }
}

function validate() {
  let valid = true
  if (!form.value.username) {
    usernameError.value = '请输入用户名'
    valid = false
  }
  if (!form.value.password) {
    passwordError.value = '请输入密码'
    valid = false
  }
  return valid
}

async function handleLogin() {
  if (!validate()) return
  
  loading.value = true
  try {
    await authStore.login(form.value)
    ElMessage.success('登录成功')
    router.push('/stats')
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0a0f1a 0%, #111827 50%, #0f172a 100%);
  position: relative;
  overflow: hidden;
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(99, 102, 241, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(139, 92, 246, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(6, 182, 212, 0.05) 0%, transparent 40%),
    url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%239C92AC' fill-opacity='0.02'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
  pointer-events: none;
}

.bg-effects {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.6;
  animation: float 20s ease-in-out infinite;
}

.orb-1 {
  width: 700px;
  height: 700px;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.35) 0%, transparent 70%);
  top: -250px;
  right: -150px;
  animation-delay: 0s;
}

.orb-2 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.3) 0%, transparent 70%);
  bottom: -200px;
  left: -150px;
  animation-delay: -7s;
}

.orb-3 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(6, 182, 212, 0.25) 0%, transparent 70%);
  top: 30%;
  left: 20%;
  animation-delay: -14s;
}

.orb-4 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(236, 72, 153, 0.15) 0%, transparent 70%);
  bottom: 20%;
  right: 10%;
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -30px) scale(1.05); }
  50% { transform: translate(-20px, 20px) scale(0.95); }
  75% { transform: translate(-30px, -20px) scale(1.02); }
}

.floating-shapes {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1) 0%, rgba(139, 92, 246, 0.05) 100%);
  border: 1px solid rgba(255, 255, 255, 0.05);
  animation: floatShape 15s ease-in-out infinite;
}

.shape-1 {
  width: 80px;
  height: 80px;
  top: 15%;
  left: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 60px;
  height: 60px;
  top: 70%;
  left: 15%;
  animation-delay: -3s;
}

.shape-3 {
  width: 100px;
  height: 100px;
  top: 20%;
  right: 15%;
  animation-delay: -6s;
}

.shape-4 {
  width: 50px;
  height: 50px;
  bottom: 25%;
  right: 20%;
  animation-delay: -9s;
}

.shape-5 {
  width: 70px;
  height: 70px;
  bottom: 15%;
  left: 40%;
  animation-delay: -12s;
}

@keyframes floatShape {
  0%, 100% { transform: translateY(0) rotate(0deg); opacity: 0.5; }
  50% { transform: translateY(-20px) rotate(180deg); opacity: 0.8; }
}

.grid-overlay {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.015) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.015) 1px, transparent 1px);
  background-size: 50px 50px;
  mask-image: radial-gradient(ellipse at center, black 30%, transparent 80%);
}

.login-content {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 480px;
  padding: 24px;
}

.login-card {
  position: relative;
  background: rgba(15, 23, 42, 0.75);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 28px;
  padding: 48px 44px;
  box-shadow: 
    0 0 0 1px rgba(255, 255, 255, 0.05) inset,
    0 25px 50px -12px rgba(0, 0, 0, 0.5),
    0 0 100px rgba(99, 102, 241, 0.1);
}

.card-glow {
  position: absolute;
  top: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 200px;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(99, 102, 241, 0.6), transparent);
  border-radius: 2px;
}

.brand-section {
  text-align: center;
  margin-bottom: 36px;
}

.logo-wrapper {
  position: relative;
  width: 72px;
  height: 72px;
  margin: 0 auto 20px;
}

.logo-bg {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2) 0%, rgba(139, 92, 246, 0.2) 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.logo-icon {
  width: 36px;
  height: 36px;
  color: #818cf8;
}

.logo-ring {
  position: absolute;
  inset: -4px;
  border: 2px solid transparent;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.3), transparent, rgba(139, 92, 246, 0.3)) border-box;
  -webkit-mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  animation: rotate 8s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  color: #f1f5f9;
  letter-spacing: -0.02em;
  margin-bottom: 8px;
}

.brand-subtitle {
  font-size: 14px;
  color: #64748b;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  position: relative;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  width: 18px;
  height: 18px;
  color: #475569;
  transition: color 0.2s;
  z-index: 1;
}

.form-group.focused .input-icon {
  color: #818cf8;
}

.form-group.error .input-icon {
  color: #ef4444;
}

.input-wrapper input {
  width: 100%;
  height: 52px;
  padding: 0 48px;
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  color: #f1f5f9;
  font-size: 15px;
  transition: all 0.2s;
  outline: none;
}

.input-wrapper input::placeholder {
  color: #475569;
}

.input-wrapper input:focus {
  background: rgba(30, 41, 59, 0.8);
  border-color: rgba(99, 102, 241, 0.5);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-group.error .input-wrapper input {
  border-color: rgba(239, 68, 68, 0.5);
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.1);
}

.input-highlight {
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, #6366f1, #8b5cf6);
  border-radius: 2px;
  transition: all 0.3s;
  transform: translateX(-50%);
}

.form-group.focused .input-highlight {
  width: calc(100% - 28px);
}

.toggle-password {
  position: absolute;
  right: 16px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #475569;
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.toggle-password:hover {
  color: #94a3b8;
  background: rgba(255, 255, 255, 0.05);
}

.error-text {
  display: block;
  margin-top: 8px;
  padding-left: 4px;
  font-size: 12px;
  color: #f87171;
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

.submit-btn {
  position: relative;
  height: 52px;
  margin-top: 8px;
  border: none;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  transition: opacity 0.3s;
}

.submit-btn:hover:not(:disabled) .btn-bg {
  opacity: 0.9;
}

.submit-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, transparent 0%, rgba(255, 255, 255, 0.1) 50%, transparent 100%);
  transform: translateX(-100%);
  transition: transform 0.5s;
}

.submit-btn:hover:not(:disabled)::before {
  transform: translateX(100%);
}

.btn-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 15px;
  font-weight: 600;
}

.footer-text {
  margin-top: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #475569;
  font-size: 12px;
}

@media (max-width: 540px) {
  .login-content {
    padding: 16px;
    max-width: 100%;
  }
  
  .login-card {
    padding: 36px 28px;
    border-radius: 24px;
  }
  
  .logo-wrapper {
    width: 64px;
    height: 64px;
  }
  
  .logo-bg {
    border-radius: 16px;
  }
  
  .logo-icon {
    width: 32px;
    height: 32px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .floating-shapes {
    display: none;
  }
}
</style>
