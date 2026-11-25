<template>
  <div class="profile-page">
    <div class="profile-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <el-upload
          action="/api/file/upload"
          :show-file-list="false"
          :on-success="handleAvatarSuccess"
          accept="image/*"
        >
          <el-avatar :size="90" :src="userInfo.avatar" class="profile-avatar">
            <el-icon :size="36"><User /></el-icon>
          </el-avatar>
        </el-upload>
        <h2 class="profile-name">{{ userInfo.username }}</h2>
        <span class="profile-role">
          {{ userInfo.roleId === 1 ? '管理员' : '普通用户' }}
        </span>
        <p class="profile-upload-hint">点击头像更换</p>
      </div>
    </div>

    <div class="profile-body">
      <div class="info-section">
        <h3 class="section-title">个人信息</h3>
        <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" class="warm-form">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="简介" prop="intro">
            <el-input
              v-model="infoForm.intro"
              type="textarea"
              :rows="3"
              placeholder="介绍一下自己吧..."
            />
          </el-form-item>
          <el-form-item>
            <el-button class="btn-warm" @click="handleSaveInfo" :loading="infoLoading">
              保存修改
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="info-section">
        <h3 class="section-title">修改密码</h3>
        <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px" class="warm-form">
          <el-form-item label="旧密码" prop="oldPassword">
            <el-input
              v-model="pwdForm.oldPassword"
              type="password"
              placeholder="请输入旧密码"
              show-password
            />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="pwdForm.newPassword"
              type="password"
              placeholder="请输入新密码"
              show-password
            />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="pwdForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button class="btn-warm" @click="handleChangePassword" :loading="pwdLoading">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const userInfo = reactive({
  id: null,
  username: '',
  avatar: '',
  roleId: 2
})

const infoFormRef = ref(null)
const infoLoading = ref(false)

const infoForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  intro: ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const pwdFormRef = ref(null)
const pwdLoading = ref(false)

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  const userId = userStore.userId
  if (!userId) return
  const res = await request.get(`/api/user/${userId}`)
  const data = res.data || {}
  userInfo.id = data.id
  userInfo.username = data.username
  userInfo.avatar = data.avatar
  userInfo.roleId = data.roleId
  infoForm.nickname = data.nickname || ''
  infoForm.phone = data.phone || ''
  infoForm.email = data.email || ''
  infoForm.intro = data.intro || ''
}

const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarUrl = response.data
    try {
      await request.put('/api/user/update', { id: userInfo.id, avatar: avatarUrl })
      userInfo.avatar = avatarUrl
      userStore.updateAvatar(avatarUrl)
      ElMessage.success('头像更新成功')
    } catch {
      ElMessage.error('头像保存失败')
    }
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

const handleSaveInfo = async () => {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate()
  infoLoading.value = true
  try {
    await request.put('/api/user/update', {
      id: userInfo.id,
      nickname: infoForm.nickname,
      phone: infoForm.phone,
      email: infoForm.email,
      intro: infoForm.intro
    })
    userStore.setUserInfo({
      ...userStore.userInfo,
      nickname: infoForm.nickname,
      phone: infoForm.phone,
      email: infoForm.email,
      intro: infoForm.intro
    })
    ElMessage.success('个人信息更新成功')
  } finally {
    infoLoading.value = false
  }
}

const handleChangePassword = async () => {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    await request.put('/api/user/password', null, {
      params: {
        id: userInfo.id,
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      }
    })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  padding: 0;
}

.profile-banner {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 24px;
}

.banner-bg {
  height: 160px;
  background: linear-gradient(135deg, #e8a45a 0%, #f5c88a 50%, #fce8d0 100%);
}

.banner-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: -50px;
  padding-bottom: 20px;
  position: relative;
  z-index: 1;
}

.profile-avatar {
  border: 4px solid #fff;
  box-shadow: 0 4px 16px rgba(232, 164, 90, 0.3);
  cursor: pointer;
  transition: transform 0.2s;
  background: #e8a45a;
}

.profile-avatar:hover {
  transform: scale(1.05);
}

.profile-name {
  font-size: 20px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 12px 0 4px;
}

.profile-role {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 12px;
  font-size: 12px;
  background: #fdf3e7;
  color: #e8a45a;
  font-weight: 500;
}

.profile-upload-hint {
  font-size: 12px;
  color: #b5a898;
  margin: 6px 0 0;
}

.profile-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 17px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 20px;
  padding-left: 10px;
  border-left: 3px solid #e8a45a;
}

.warm-form :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.warm-form :deep(.el-textarea__inner) {
  border-radius: 8px;
}

.warm-form :deep(.el-input__wrapper:focus-within) {
  box-shadow: 0 0 0 1px #e8a45a inset;
}

.warm-form :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #e8a45a inset;
}

.btn-warm {
  background: #e8a45a;
  border-color: #e8a45a;
  color: #fff;
  border-radius: 8px;
  font-weight: 500;
  padding: 10px 28px;
}

.btn-warm:hover,
.btn-warm:focus {
  background: #d4923e;
  border-color: #d4923e;
  color: #fff;
}
</style>
