<template>
  <div class="register-page">
    <div class="register-left">
      <div class="brand-area">
        <div class="brand-icon">🐾</div>
        <h2 class="brand-title">宠物领养管理系统</h2>
        <p class="brand-desc">给每一个小生命一个温暖的家</p>
      </div>
    </div>

    <div class="register-right">
      <div class="register-card">
        <h3 class="card-title">创建账号</h3>
        <p class="card-subtitle">填写以下信息完成注册</p>

        <el-form
          ref="formRef"
          :model="formData"
          :rules="rules"
          class="register-form"
          label-position="top"
        >
          <div class="form-row">
            <el-form-item prop="username" label="用户名" class="form-row-item">
              <el-input
                v-model="formData.username"
                placeholder="3-20个字符"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item prop="nickname" label="昵称" class="form-row-item">
              <el-input
                v-model="formData.nickname"
                placeholder="选填"
                :prefix-icon="UserFilled"
                clearable
              />
            </el-form-item>
          </div>

          <el-form-item prop="password" label="密码">
            <el-input
              v-model="formData.password"
              type="password"
              placeholder="6-20位密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword" label="确认密码">
            <el-input
              v-model="formData.confirmPassword"
              type="password"
              placeholder="再次输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="form-row">
            <el-form-item prop="phone" label="手机号" class="form-row-item">
              <el-input
                v-model="formData.phone"
                placeholder="选填"
                :prefix-icon="Phone"
                clearable
              />
            </el-form-item>
            <el-form-item prop="email" label="邮箱" class="form-row-item">
              <el-input
                v-model="formData.email"
                placeholder="选填"
                :prefix-icon="Message"
                clearable
              />
            </el-form-item>
          </div>

          <el-button
            type="primary"
            class="register-btn"
            size="large"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form>

        <div class="card-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="to-login">返回登录</router-link>
        </div>
      </div>
      <div class="copyright">© 2026 宠物领养管理系统</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, UserFilled, Lock, Phone, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== formData.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { max: 20, message: '昵称不能超过20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await request.post('/api/user/register', {
        username: formData.username,
        password: formData.password,
        nickname: formData.nickname,
        phone: formData.phone,
        email: formData.email
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (err) {
      console.error('注册失败:', err)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
}

.register-left {
  flex: 1;
  background: url('/login-bg.jpg') center/cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.register-left::before {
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

.register-right {
  width: 480px;
  min-width: 480px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
}

.register-card {
  width: 100%;
  max-width: 380px;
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
  margin: 0 0 28px;
}

.form-row {
  display: flex;
  gap: 14px;
}

.form-row-item {
  flex: 1;
}

.register-form :deep(.el-form-item__label) {
  font-size: 13px;
  color: #666;
  font-weight: 500;
  padding-bottom: 4px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dcdfe6;
  padding: 2px 10px;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc;
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #e8a45a !important;
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 500;
  border-radius: 8px;
  background: #e8a45a;
  border-color: #e8a45a;
  margin-top: 8px;
  letter-spacing: 4px;
}

.register-btn:hover,
.register-btn:focus {
  background: #d4923e;
  border-color: #d4923e;
}

.card-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 13px;
  color: #999;
}

.to-login {
  color: #e8a45a;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
}

.to-login:hover {
  text-decoration: underline;
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #ccc;
}

@media (max-width: 768px) {
  .register-left {
    display: none;
  }
  .register-right {
    width: 100%;
    min-width: auto;
  }
}
</style>
