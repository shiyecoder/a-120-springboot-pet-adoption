<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand-area">
        <div class="brand-icon">🐾</div>
        <h2 class="brand-title">宠物领养管理系统</h2>
        <p class="brand-desc">给每一个小生命一个温暖的家</p>
      </div>
    </div>

    <div class="login-right">
      <div class="login-card">
        <h3 class="card-title">欢迎回来</h3>
        <p class="card-subtitle">请登录您的账号</p>

        <el-form
          ref="formRef"
          :model="formData"
          :rules="rules"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="formData.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              size="large"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="formData.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </div>

          <el-button
            type="primary"
            class="login-btn"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form>

        <div class="card-footer">
          <span>还没有账号？</span>
          <router-link to="/register" class="to-register">立即注册</router-link>
        </div>
      </div>
      <div class="copyright">© 2026 宠物领养管理系统</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const formData = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  const saved = localStorage.getItem('pet_remember_user')
  if (saved) {
    formData.username = saved
    rememberMe.value = true
  }
})

const handleLogin = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/api/user/login', null, {
        params: {
          username: formData.username,
          password: formData.password
        }
      })
      const user = res.data
      userStore.setUserInfo(user)
      if (user.token) {
        localStorage.setItem('pet_token', user.token)
      }
      if (rememberMe.value) {
        localStorage.setItem('pet_remember_user', formData.username)
      } else {
        localStorage.removeItem('pet_remember_user')
      }
      ElMessage.success('登录成功')
      router.push('/home')
    } catch (err) {
      console.error('登录失败:', err)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: url('/login-bg.jpg') center/cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.login-left::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.45) 0%,
    rgba(0, 0, 0, 0.05) 50%,
    rgba(0, 0, 0, 0) 100%
  );
}

.brand-area {
  position: relative;
  z-index: 1;
  color: #fff;
}

.brand-icon {
  font-size: 42px;
  margin-bottom: 12px;
}

.brand-title {
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 15px;
  margin: 0;
  opacity: 0.85;
}

.login-right {
  width: 420px;
  min-width: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
}

.login-card {
  width: 100%;
  max-width: 320px;
}

.card-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin: 0 0 6px;
}

.card-subtitle {
  font-size: 13px;
  color: #999;
  margin: 0 0 32px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dcdfe6;
  padding: 4px 12px;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #e8a45a !important;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.form-options :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #e8a45a;
  border-color: #e8a45a;
}

.form-options :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #e8a45a;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 500;
  border-radius: 8px;
  background: #e8a45a;
  border-color: #e8a45a;
  letter-spacing: 4px;
}

.login-btn:hover,
.login-btn:focus {
  background: #d4923e;
  border-color: #d4923e;
}

.card-footer {
  text-align: center;
  margin-top: 28px;
  font-size: 13px;
  color: #999;
}

.to-register {
  color: #e8a45a;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
}

.to-register:hover {
  text-decoration: underline;
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #ccc;
}

@media (max-width: 768px) {
  .login-left {
    display: none;
  }
  .login-right {
    width: 100%;
    min-width: auto;
  }
}
</style>
