<template>
  <!-- 主布局容器：左侧边栏 + 右侧内容 -->
  <el-container class="layout-container">
    <!-- ========== 左侧边栏 ========== -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <!-- Logo 区域 -->
      <div class="logo-area" @click="router.push('/home')">
        <span class="logo-icon">🐾</span>
        <span v-show="!isCollapse" class="logo-text">宠物领养管理系统</span>
      </div>

      <!-- 导航菜单：根据后端返回的菜单数据动态渲染 -->
      <el-scrollbar class="menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="true"
          background-color="#1E293B"
          text-color="#94A3B8"
          active-text-color="#60A5FA"
          router
        >
          <template v-for="menu in menuTree" :key="menu.id">
            <!-- 有子菜单的父级菜单 -->
            <el-sub-menu v-if="menu.children && menu.children.length" :index="String(menu.id)">
              <template #title>
                <el-icon><component :is="getIcon(menu.name)" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <!-- 子菜单项 -->
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
                @click="handleMenuClick(child)"
              >
                <el-icon><component :is="getIcon(child.name)" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 无子菜单的叶子菜单项 -->
            <el-menu-item v-else :index="menu.path" @click="handleMenuClick(menu)">
              <el-icon><component :is="getIcon(menu.name)" /></el-icon>
              <span>{{ menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- ========== 右侧主体区域 ========== -->
    <el-container class="main-wrapper">
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <!-- 折叠/展开按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title && route.path !== '/home'">
              {{ route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 用户头像与下拉菜单 -->
          <el-dropdown trigger="click" @command="handleDropdown">
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.avatar" class="user-avatar">
                <el-icon :size="20"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 页面内容区域 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

/** 侧边栏折叠状态 */
const isCollapse = ref(false)

/** 菜单树形数据（从后端获取并构建） */
const menuTree = ref([])

/** 当前激活的菜单项（根据路由路径自动高亮） */
const activeMenu = computed(() => route.path)

/** 切换侧边栏折叠/展开 */
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

/**
 * 菜单名称 -> Element Plus 图标映射
 * 根据菜单名称返回对应的图标组件名
 */
const iconMap = {
  '首页': 'HomeFilled',
  '宠物管理': 'Box',
  '宠物列表': 'List',
  '宠物浏览': 'Search',
  '领养管理': 'Document',
  '领养审核': 'DocumentChecked',
  '我的领养': 'Tickets',
  '资讯管理': 'ChatDotRound',
  '寻宠管理': 'Position',
  '动态管理': 'Notebook',
  '科普文章': 'Reading',
  '评论管理': 'Comment',
  '用户管理': 'User',
  '角色管理': 'Avatar',
  '菜单管理': 'Menu',
  '系统管理': 'Setting',
  '个人中心': 'UserFilled',
  '个人信息': 'UserFilled',
  '我的收藏': 'StarFilled',
  '宠物动态': 'Notebook'
}

/** 根据菜单名获取图标名称 */
const getIcon = (name) => {
  return iconMap[name] || 'Document'
}

/**
 * 将扁平菜单列表构建为树形结构
 * 后端返回的菜单数据通过 parentId 表示层级关系
 */
const buildMenuTree = (list) => {
  const map = {}
  const tree = []
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  list.forEach(item => {
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      tree.push(map[item.id])
    }
  })
  return tree
}

/** 页面挂载时根据用户角色获取菜单数据 */
onMounted(async () => {
  const roleId = userStore.userInfo?.roleId
  if (!roleId) return
  try {
    const res = await request.get(`/api/menu/role/${roleId}`)
    // 后端已构建好树形结构，直接使用
    const tree = res.data || []
    userStore.setMenus(tree)
    menuTree.value = tree
  } catch (err) {
    console.error('获取菜单失败:', err)
  }
})

/** 点击菜单项时跳转到对应路由 */
const handleMenuClick = (menu) => {
  if (menu.path) {
    router.push(menu.path)
  }
}

/** 处理顶部下拉菜单命令 */
const handleDropdown = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'password':
      router.push('/profile')
      break
    case 'logout':
      handleLogout()
      break
  }
}

/** 退出登录：弹出确认框后清除用户信息并跳转到登录页 */
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}
</script>

<style scoped>
/* ========== 整体布局 ========== */
.layout-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* ========== 侧边栏样式 ========== */
.sidebar {
  background-color: #1E293B;
  transition: width 0.3s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* Logo 区域 */
.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  color: #F1F5F9;
  margin-left: 8px;
  white-space: nowrap;
  letter-spacing: 1px;
}

/* 菜单滚动区域 */
.menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* 菜单组件覆盖样式 */
.sidebar :deep(.el-menu) {
  border-right: none;
}

.sidebar :deep(.el-menu-item),
.sidebar :deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  font-size: 14px;
}

.sidebar :deep(.el-menu-item:hover),
.sidebar :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.06) !important;
}

.sidebar :deep(.el-menu-item.is-active) {
  background-color: rgba(37, 99, 235, 0.2) !important;
  color: #60A5FA !important;
  border-right: 3px solid #2563EB;
}

/* ========== 右侧主体 ========== */
.main-wrapper {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ========== 顶部导航栏 ========== */
.header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #E5E7EB;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  color: #475569;
  cursor: pointer;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #2563EB;
}

.header-right {
  display: flex;
  align-items: center;
}

/* 用户信息区域 */
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #F1F5F9;
}

.user-avatar {
  background-color: #2563EB;
}

.user-nickname {
  font-size: 14px;
  color: #334155;
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow-icon {
  font-size: 12px;
  color: #94A3B8;
}

/* ========== 内容区域 ========== */
.main-content {
  background-color: #F3F4F6;
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}
</style>
