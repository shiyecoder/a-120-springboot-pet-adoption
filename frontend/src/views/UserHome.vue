<template>
  <div class="user-home">
    <!-- Hero Banner -->
    <section class="hero">
      <div class="hero-content">
        <h1 class="hero-title">
          你好，{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '朋友' }} 👋
        </h1>
        <p class="hero-subtitle">在这里，每一个小生命都能找到温暖的家</p>
        <button class="hero-btn" @click="router.push('/u/pet/browse')">
          🐾 浏览待领养宠物
        </button>
      </div>
      <div class="hero-deco">
        <span class="deco-paw deco-1">🐾</span>
        <span class="deco-paw deco-2">🐱</span>
        <span class="deco-paw deco-3">🐶</span>
        <span class="deco-paw deco-4">🐰</span>
      </div>
    </section>

    <!-- Quick Nav -->
    <section class="quick-nav">
      <div
        v-for="item in navItems"
        :key="item.path"
        class="nav-card"
        @click="router.push(item.path)"
      >
        <span class="nav-icon">{{ item.icon }}</span>
        <span class="nav-label">{{ item.label }}</span>
        <span class="nav-desc">{{ item.desc }}</span>
      </div>
    </section>

    <!-- Latest Pets -->
    <section class="section" v-if="latestPets.length">
      <div class="section-header">
        <h2 class="section-title">🐾 最新待领养</h2>
        <button class="link-btn" @click="router.push('/u/pet/browse')">查看全部 →</button>
      </div>
      <div class="pet-grid">
        <div
          v-for="pet in latestPets"
          :key="pet.id"
          class="pet-card"
          @click="router.push('/u/pet/browse')"
        >
          <div class="pet-img-wrap">
            <img v-if="pet.photo" :src="pet.photo" class="pet-img" />
            <div v-else class="pet-img-empty">
              <el-icon :size="32"><Picture /></el-icon>
            </div>
            <span class="pet-badge" v-if="pet.adoptStatus === 0">待领养</span>
          </div>
          <div class="pet-body">
            <h4 class="pet-name">{{ pet.name }}</h4>
            <p class="pet-meta">{{ pet.breed }} · {{ pet.age }}月龄</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Latest Articles -->
    <section class="section" v-if="latestArticles.length">
      <div class="section-header">
        <h2 class="section-title">📖 科普文章</h2>
        <button class="link-btn" @click="router.push('/u/article')">查看全部 →</button>
      </div>
      <div class="article-grid">
        <div
          v-for="article in latestArticles"
          :key="article.id"
          class="article-card"
          @click="router.push('/u/article')"
        >
          <div class="article-cover-wrap">
            <el-image
              v-if="article.cover"
              :src="article.cover"
              fit="cover"
              class="article-cover"
            />
            <div v-else class="article-cover-empty">
              <el-icon :size="28"><Document /></el-icon>
            </div>
          </div>
          <div class="article-body">
            <h4 class="article-title">{{ article.title }}</h4>
            <p class="article-summary">{{ article.content ? article.content.substring(0, 60) + '...' : '暂无摘要' }}</p>
            <div class="article-meta">
              <span>{{ article.authorName || '匿名' }}</span>
              <span>{{ article.viewCount || 0 }} 阅读</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Latest Lost Pets -->
    <section class="section" v-if="latestLost.length">
      <div class="section-header">
        <h2 class="section-title">🔍 最新寻宠</h2>
        <button class="link-btn" @click="router.push('/u/lostpet')">查看全部 →</button>
      </div>
      <div class="lost-grid">
        <div
          v-for="item in latestLost"
          :key="item.id"
          class="lost-card"
          @click="router.push('/u/lostpet')"
        >
          <div class="lost-img-wrap">
            <el-image
              v-if="item.photo"
              :src="item.photo"
              fit="cover"
              class="lost-img"
            />
            <div v-else class="lost-img-empty">
              <el-icon :size="28"><Picture /></el-icon>
            </div>
            <span class="lost-status" :class="item.status === 0 ? 'seeking' : 'found'">
              {{ item.status === 0 ? '寻找中' : '已找到' }}
            </span>
          </div>
          <div class="lost-body">
            <h4 class="lost-title">{{ item.title }}</h4>
            <p class="lost-location">📍 {{ item.location || '未知地点' }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Stats Summary -->
    <section class="stats-bar">
      <div class="stat-item">
        <span class="stat-num">{{ stats.petTotal || 0 }}</span>
        <span class="stat-label">在册宠物</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-num">{{ stats.adoptionTotal || 0 }}</span>
        <span class="stat-label">领养申请</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-num">{{ stats.articleTotal || 0 }}</span>
        <span class="stat-label">科普文章</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-num">{{ stats.dynamicTotal || 0 }}</span>
        <span class="stat-label">宠物动态</span>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, Document } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const latestPets = ref([])
const latestArticles = ref([])
const latestLost = ref([])

const stats = reactive({
  petTotal: 0,
  adoptionTotal: 0,
  articleTotal: 0,
  dynamicTotal: 0
})

const navItems = [
  { icon: '🐾', label: '宠物浏览', desc: '寻找你的新伙伴', path: '/u/pet/browse' },
  { icon: '📋', label: '我的领养', desc: '查看申请进度', path: '/u/adoption/my' },
  { icon: '📖', label: '科普文章', desc: '学习养宠知识', path: '/u/article' },
  { icon: '🐶', label: '宠物动态', desc: '分享萌宠日常', path: '/u/dynamic' },
  { icon: '🔍', label: '寻宠信息', desc: '帮助走失宠物', path: '/u/lostpet' },
  { icon: '⭐', label: '我的收藏', desc: '收藏的宠物和文章', path: '/u/favorite' }
]

const loadData = async () => {
  try {
    const [petRes, articleRes, lostRes, dynamicRes] = await Promise.all([
      request.get('/api/pet/list', { params: { pageNum: 1, pageSize: 8 } }),
      request.get('/api/article/list', { params: { pageNum: 1, pageSize: 4 } }),
      request.get('/api/lostPet/list', { params: { pageNum: 1, pageSize: 4 } }),
      request.get('/api/dynamic/list', { params: { pageNum: 1, pageSize: 1 } })
    ])

    latestPets.value = (petRes.data?.list || []).filter(p => p.adoptStatus === 0).slice(0, 8)
    latestArticles.value = articleRes.data?.list || []
    latestLost.value = lostRes.data?.list || []

    stats.petTotal = petRes.data?.total || 0
    stats.adoptionTotal = 0
    stats.articleTotal = articleRes.data?.total || 0
    stats.dynamicTotal = dynamicRes.data?.total || 0

    try {
      const adoptRes = await request.get('/api/adoption/statistics')
      stats.adoptionTotal = adoptRes.data?.total || 0
    } catch {
      // adoption statistics may not be accessible for regular users
    }
  } catch (err) {
    console.error('首页数据加载失败:', err)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-home {
  padding: 0;
}

/* ===== Hero Banner ===== */
.hero {
  position: relative;
  background: linear-gradient(135deg, #e8a45a 0%, #f5c88a 40%, #fce8d0 100%);
  border-radius: 20px;
  padding: 48px 40px;
  margin-bottom: 24px;
  overflow: hidden;
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 28px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 8px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.hero-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0 0 24px;
}

.hero-btn {
  padding: 12px 28px;
  background: #fff;
  color: #e8a45a;
  border: none;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.hero-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.15);
}

.hero-deco {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 40%;
  pointer-events: none;
}

.deco-paw {
  position: absolute;
  font-size: 40px;
  opacity: 0.2;
  animation: float 6s ease-in-out infinite;
}

.deco-1 { top: 15%; right: 20%; animation-delay: 0s; }
.deco-2 { top: 55%; right: 8%; animation-delay: 1.5s; font-size: 48px; }
.deco-3 { top: 25%; right: 45%; animation-delay: 3s; font-size: 36px; }
.deco-4 { top: 70%; right: 35%; animation-delay: 4.5s; font-size: 32px; }

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* ===== Quick Nav ===== */
.quick-nav {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
  gap: 14px;
  margin-bottom: 28px;
}

.nav-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.nav-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(232, 164, 90, 0.15);
}

.nav-icon {
  font-size: 32px;
  margin-bottom: 4px;
}

.nav-label {
  font-size: 15px;
  font-weight: 600;
  color: #5a4a3a;
}

.nav-desc {
  font-size: 12px;
  color: #b5a898;
}

/* ===== Section Common ===== */
.section {
  margin-bottom: 28px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0;
}

.link-btn {
  background: none;
  border: none;
  color: #e8a45a;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.2s;
}

.link-btn:hover {
  color: #d4923e;
}

/* ===== Pet Grid ===== */
.pet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 14px;
}

.pet-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.pet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(232, 164, 90, 0.14);
}

.pet-img-wrap {
  position: relative;
  height: 150px;
  overflow: hidden;
}

.pet-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.pet-img-empty {
  width: 100%;
  height: 100%;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.pet-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  background: rgba(232, 164, 90, 0.9);
  color: #fff;
}

.pet-body {
  padding: 10px 12px 12px;
}

.pet-name {
  font-size: 14px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pet-meta {
  font-size: 12px;
  color: #a89070;
  margin: 0;
}

/* ===== Article Grid ===== */
.article-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

.article-card {
  display: flex;
  gap: 14px;
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(232, 164, 90, 0.12);
}

.article-cover-wrap {
  flex-shrink: 0;
  width: 100px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
}

.article-cover {
  width: 100%;
  height: 100%;
}

.article-cover-empty {
  width: 100%;
  height: 100%;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.article-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.article-title {
  font-size: 14px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-summary {
  font-size: 12px;
  color: #8a7a6a;
  margin: 0 0 auto;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #b5a898;
  margin-top: 6px;
}

/* ===== Lost Grid ===== */
.lost-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
}

.lost-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.lost-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(232, 164, 90, 0.14);
}

.lost-img-wrap {
  position: relative;
  height: 140px;
  overflow: hidden;
}

.lost-img {
  width: 100%;
  height: 100%;
}

.lost-img-empty {
  width: 100%;
  height: 100%;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.lost-status {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
}

.lost-status.seeking {
  background: rgba(239, 68, 68, 0.9);
}

.lost-status.found {
  background: rgba(34, 197, 94, 0.85);
}

.lost-body {
  padding: 10px 12px 12px;
}

.lost-title {
  font-size: 14px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.lost-location {
  font-size: 12px;
  color: #a89070;
  margin: 0;
}

/* ===== Stats Bar ===== */
.stats-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  background: #fff;
  border-radius: 16px;
  padding: 24px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 8px;
}

.stat-item {
  flex: 1;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 28px;
  font-weight: 800;
  color: #e8a45a;
}

.stat-label {
  font-size: 13px;
  color: #a89070;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: #f0e8de;
}
</style>
