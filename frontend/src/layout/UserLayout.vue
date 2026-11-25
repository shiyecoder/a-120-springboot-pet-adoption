<template>
  <div class="user-layout">
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-brand" @click="router.push('/u/home')">
          <span class="brand-icon">🐾</span>
          <span class="brand-text">宠物领养</span>
        </div>

        <nav class="nav-links">
          <router-link to="/u/home" class="nav-item" :class="{ active: route.path === '/u/home' }">首页</router-link>
          <router-link to="/u/pet/browse" class="nav-item" :class="{ active: route.path === '/u/pet/browse' }">宠物浏览</router-link>
          <router-link to="/u/article" class="nav-item" :class="{ active: route.path === '/u/article' }">科普文章</router-link>
          <router-link to="/u/dynamic" class="nav-item" :class="{ active: route.path === '/u/dynamic' }">宠物动态</router-link>
          <router-link to="/u/lostpet" class="nav-item" :class="{ active: route.path === '/u/lostpet' }">寻宠信息</router-link>
          <router-link to="/u/adoption/my" class="nav-item" :class="{ active: route.path === '/u/adoption/my' }">我的领养</router-link>
        </nav>

        <div class="nav-user">
          <el-dropdown trigger="click" @command="handleDropdown">
            <div class="user-trigger">
              <el-avatar :size="34" :src="userStore.avatar" class="u-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="u-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}</span>
              <el-icon class="u-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="favorite">
                  <el-icon><StarFilled /></el-icon>我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="user-main">
      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>

    <footer class="user-footer">
      <p>© 2026 宠物领养管理系统 — 给每一个小生命一个温暖的家</p>
    </footer>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const handleDropdown = (command) => {
  switch (command) {
    case 'profile':
      router.push('/u/profile')
      break
    case 'favorite':
      router.push('/u/favorite')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        router.push('/login')
        ElMessage.success('已退出登录')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #faf7f2;
}

.top-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.06);
}

.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 24px;
}

.nav-brand {
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-right: 40px;
  flex-shrink: 0;
}

.brand-icon {
  font-size: 26px;
}

.brand-text {
  font-size: 17px;
  font-weight: 700;
  color: #5a4a3a;
  margin-left: 8px;
  letter-spacing: 1px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
}

.nav-item {
  padding: 6px 16px;
  font-size: 14px;
  color: #6b5e52;
  text-decoration: none;
  border-radius: 20px;
  transition: all 0.25s;
  font-weight: 500;
}

.nav-item:hover {
  color: #e8a45a;
  background: #fdf3e7;
}

.nav-item.active {
  color: #fff;
  background: #e8a45a;
}

.nav-user {
  flex-shrink: 0;
  margin-left: 20px;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 24px;
  transition: background 0.2s;
}

.user-trigger:hover {
  background: #fdf3e7;
}

.u-avatar {
  background: #e8a45a;
}

.u-name {
  font-size: 14px;
  color: #5a4a3a;
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.u-arrow {
  font-size: 12px;
  color: #a89888;
}

.user-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 24px 24px 0;
}

.user-footer {
  text-align: center;
  padding: 20px 0;
  color: #b5a898;
  font-size: 13px;
}

.user-footer p {
  margin: 0;
}
</style>
