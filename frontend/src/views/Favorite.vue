<template>
  <div class="favorite-page">
    <div class="page-banner">
      <h2 class="banner-title">⭐ 我的收藏</h2>
      <p class="banner-desc">收藏你喜欢的宠物和文章</p>
    </div>

    <div class="tab-bar">
      <span
        class="tab-item"
        :class="{ active: activeTab === 'pet' }"
        @click="switchTab('pet')"
      >🐾 宠物收藏</span>
      <span
        class="tab-item"
        :class="{ active: activeTab === 'article' }"
        @click="switchTab('article')"
      >📖 文章收藏</span>
    </div>

    <!-- Pet Favorites -->
    <div v-if="activeTab === 'pet'" v-loading="petLoading">
      <div v-if="petList.length" class="fav-grid">
        <div
          v-for="item in petList"
          :key="item.id"
          class="fav-card"
          @click="handleViewPet(item)"
        >
          <div class="fav-img-wrap">
            <el-image
              v-if="item.targetInfo?.photo"
              :src="item.targetInfo.photo"
              fit="cover"
              class="fav-img"
            />
            <div v-else class="fav-img-empty">
              <el-icon :size="32"><Picture /></el-icon>
            </div>
          </div>
          <div class="fav-body">
            <h4 class="fav-name">{{ item.targetInfo?.name || '未知宠物' }}</h4>
            <p class="fav-desc">
              <span v-if="item.targetInfo?.breed">{{ item.targetInfo.breed }}</span>
              <span v-if="item.targetInfo?.category"> · {{ item.targetInfo.category }}</span>
            </p>
            <div class="fav-footer">
              <span class="fav-time">{{ formatTime(item.createdAt) }}</span>
              <button class="btn-cancel" @click.stop="handleCancelFavorite(item, 'pet')">取消收藏</button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无宠物收藏" />

      <div class="pagination-wrap" v-if="petTotal > 0">
        <el-pagination
          v-model:current-page="petPageNum"
          v-model:page-size="petPageSize"
          :total="petTotal"
          layout="total, prev, pager, next, jumper"
          @current-change="loadPetFavorites"
        />
      </div>
    </div>

    <!-- Article Favorites -->
    <div v-if="activeTab === 'article'" v-loading="articleLoading">
      <div v-if="articleList.length" class="fav-grid">
        <div
          v-for="item in articleList"
          :key="item.id"
          class="fav-card"
          @click="handleViewArticle(item)"
        >
          <div class="fav-img-wrap">
            <el-image
              v-if="item.targetInfo?.cover"
              :src="item.targetInfo.cover"
              fit="cover"
              class="fav-img"
            />
            <div v-else class="fav-img-empty">
              <el-icon :size="32"><Document /></el-icon>
            </div>
          </div>
          <div class="fav-body">
            <h4 class="fav-name">{{ item.targetInfo?.title || '未知文章' }}</h4>
            <p class="fav-desc">{{ item.targetInfo?.summary || '暂无摘要' }}</p>
            <div class="fav-footer">
              <span class="fav-time">{{ formatTime(item.createdAt) }}</span>
              <button class="btn-cancel" @click.stop="handleCancelFavorite(item, 'article')">取消收藏</button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无文章收藏" />

      <div class="pagination-wrap" v-if="articleTotal > 0">
        <el-pagination
          v-model:current-page="articlePageNum"
          v-model:page-size="articlePageSize"
          :total="articleTotal"
          layout="total, prev, pager, next, jumper"
          @current-change="loadArticleFavorites"
        />
      </div>
    </div>

    <!-- Pet Detail Dialog -->
    <el-dialog v-model="petDetailVisible" title="宠物详情" width="600px" destroy-on-close class="warm-dialog">
      <div v-if="currentPet" v-loading="petDetailLoading">
        <div class="detail-photo-wrap">
          <el-image
            v-if="currentPet.photo"
            :src="currentPet.photo"
            :preview-src-list="[currentPet.photo]"
            fit="cover"
            class="detail-photo"
          />
          <div v-else class="detail-photo-placeholder">
            <el-icon :size="64"><Picture /></el-icon>
          </div>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="名称">{{ currentPet.name }}</el-descriptions-item>
          <el-descriptions-item label="品种">{{ currentPet.breed }}</el-descriptions-item>
          <el-descriptions-item label="类别">{{ currentPet.category }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ currentPet.age }} 月</el-descriptions-item>
          <el-descriptions-item label="性别">{{ currentPet.gender || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="健康状况">{{ currentPet.healthStatus || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="领养状态">
            <el-tag :type="adoptStatusTag(currentPet.adoptStatus)">
              {{ adoptStatusText(currentPet.adoptStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentPet.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ currentPet.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="petDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- Article Detail Dialog -->
    <el-dialog v-model="articleDetailVisible" title="文章详情" width="700px" destroy-on-close class="warm-dialog">
      <div v-if="currentArticle" v-loading="articleDetailLoading" class="article-detail">
        <h2 class="detail-title">{{ currentArticle.title }}</h2>
        <div class="detail-meta">
          <span>{{ currentArticle.authorName || '匿名' }}</span>
          <span class="meta-dot">·</span>
          <span>{{ currentArticle.createdAt }}</span>
          <span class="meta-dot">·</span>
          <span>{{ currentArticle.viewCount || 0 }} 阅读</span>
        </div>
        <el-image
          v-if="currentArticle.cover"
          :src="currentArticle.cover"
          class="detail-cover"
          fit="contain"
          :preview-src-list="[currentArticle.cover]"
        />
        <div class="detail-text">{{ currentArticle.content }}</div>

        <div class="comment-area">
          <h4 class="comment-title">💬 评论区</h4>
          <div v-if="comments.length > 0" class="comment-list">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="comment-avatar">{{ (c.username || '匿')[0] }}</div>
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-user">{{ c.username || '匿名用户' }}</span>
                  <span class="comment-time">{{ c.createdAt }}</span>
                </div>
                <div class="comment-text">{{ c.content }}</div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无评论" :image-size="60" />

          <div class="comment-input">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="2"
              placeholder="写下你的想法..."
            />
            <el-button class="btn-warm" @click="handleAddComment" style="margin-top: 10px;">
              发表评论
            </el-button>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="articleDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, Document } from '@element-plus/icons-vue'
import request from '../utils/request'
import { formatTime } from '../utils/date'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const activeTab = ref('pet')

/* ==================== Pet Favorites ==================== */

const petList = ref([])
const petLoading = ref(false)
const petPageNum = ref(1)
const petPageSize = ref(12)
const petTotal = ref(0)

const loadPetFavorites = async () => {
  petLoading.value = true
  try {
    const res = await request.get('/api/favorite/list', {
      params: {
        userId: userStore.userId,
        targetType: 'pet',
        pageNum: petPageNum.value,
        pageSize: petPageSize.value
      }
    })
    petList.value = res.data?.list || []
    petTotal.value = res.data?.total || 0
  } finally {
    petLoading.value = false
  }
}

/* ==================== Article Favorites ==================== */

const articleList = ref([])
const articleLoading = ref(false)
const articlePageNum = ref(1)
const articlePageSize = ref(12)
const articleTotal = ref(0)

const loadArticleFavorites = async () => {
  articleLoading.value = true
  try {
    const res = await request.get('/api/favorite/list', {
      params: {
        userId: userStore.userId,
        targetType: 'article',
        pageNum: articlePageNum.value,
        pageSize: articlePageSize.value
      }
    })
    articleList.value = res.data?.list || []
    articleTotal.value = res.data?.total || 0
  } finally {
    articleLoading.value = false
  }
}

/* ==================== Tab Switch ==================== */

const switchTab = (tab) => {
  activeTab.value = tab
  if (tab === 'pet') loadPetFavorites()
  else loadArticleFavorites()
}

/* ==================== Cancel Favorite ==================== */

const handleCancelFavorite = (item, type) => {
  ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.post('/api/favorite/toggle', null, {
      params: {
        userId: userStore.userId,
        targetId: item.targetId,
        targetType: type
      }
    })
    ElMessage.success('已取消收藏')
    if (type === 'pet') loadPetFavorites()
    else loadArticleFavorites()
  }).catch(() => {})
}

/* ==================== Pet Detail ==================== */

const petDetailVisible = ref(false)
const petDetailLoading = ref(false)
const currentPet = ref(null)

const adoptStatusTag = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

const adoptStatusText = (status) => {
  const map = { 0: '待领养', 1: '审核中', 2: '已领养' }
  return map[status] || '未知'
}

const handleViewPet = async (item) => {
  petDetailVisible.value = true
  petDetailLoading.value = true
  currentPet.value = item.targetInfo || null
  try {
    if (item.targetId) {
      const res = await request.get(`/api/pet/${item.targetId}`)
      currentPet.value = res.data || item.targetInfo
    }
  } catch {
    // fallback to targetInfo from list
  } finally {
    petDetailLoading.value = false
  }
}

/* ==================== Article Detail ==================== */

const articleDetailVisible = ref(false)
const articleDetailLoading = ref(false)
const currentArticle = ref(null)
const comments = ref([])
const commentContent = ref('')

const handleViewArticle = async (item) => {
  articleDetailVisible.value = true
  articleDetailLoading.value = true
  currentArticle.value = item.targetInfo || null
  comments.value = []
  commentContent.value = ''
  try {
    if (item.targetId) {
      const res = await request.get(`/api/article/${item.targetId}`)
      currentArticle.value = res.data || item.targetInfo
      await loadComments(item.targetId)
    }
  } catch {
    // fallback to targetInfo from list
  } finally {
    articleDetailLoading.value = false
  }
}

const loadComments = async (targetId) => {
  try {
    const res = await request.get('/api/comment/list', {
      params: { targetId, targetType: 'article', pageNum: 1, pageSize: 100 }
    })
    comments.value = res.data?.list || []
  } catch {
    comments.value = []
  }
}

const handleAddComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  await request.post('/api/comment/add', {
    content: commentContent.value,
    targetId: currentArticle.value.id,
    targetType: 'article',
    userId: userStore.userId
  })
  ElMessage.success('评论成功')
  commentContent.value = ''
  await loadComments(currentArticle.value.id)
}

/* ==================== Init ==================== */

onMounted(() => {
  loadPetFavorites()
})
</script>

<style scoped>
.favorite-page {
  padding: 0;
}

.page-banner {
  text-align: center;
  padding: 28px 20px 20px;
  background: linear-gradient(135deg, #fdf3e7 0%, #fce8d0 100%);
  border-radius: 16px;
  margin-bottom: 20px;
}

.banner-title {
  font-size: 22px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0 0 6px;
}

.banner-desc {
  font-size: 14px;
  color: #a89070;
  margin: 0;
}

.tab-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.tab-item {
  padding: 8px 22px;
  border-radius: 20px;
  font-size: 14px;
  color: #6b5e52;
  background: #f5f0eb;
  cursor: pointer;
  transition: all 0.25s;
  user-select: none;
  font-weight: 500;
}

.tab-item:hover {
  background: #fce8d0;
  color: #c88a3a;
}

.tab-item.active {
  background: #e8a45a;
  color: #fff;
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
}

.fav-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.fav-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(232, 164, 90, 0.14);
}

.fav-img-wrap {
  height: 160px;
  overflow: hidden;
}

.fav-img {
  width: 100%;
  height: 100%;
}

.fav-img-empty {
  width: 100%;
  height: 100%;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.fav-body {
  padding: 12px 16px 16px;
}

.fav-name {
  font-size: 15px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fav-desc {
  font-size: 13px;
  color: #8a7a6a;
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fav-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fav-time {
  font-size: 12px;
  color: #b5a898;
}

.btn-cancel {
  padding: 4px 12px;
  background: transparent;
  border: 1px solid #e8a45a;
  color: #e8a45a;
  border-radius: 14px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: #e8a45a;
  color: #fff;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* ===== Pet Detail Dialog ===== */
.detail-photo-wrap {
  text-align: center;
  margin-bottom: 20px;
}

.detail-photo {
  width: 100%;
  max-height: 320px;
  border-radius: 12px;
  object-fit: cover;
}

.detail-photo-placeholder {
  width: 100%;
  height: 200px;
  background: #f5f0eb;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

/* ===== Article Detail Dialog ===== */
.article-detail {
  padding: 0;
}

.detail-title {
  font-size: 20px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0 0 10px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #b5a898;
  font-size: 13px;
  margin-bottom: 16px;
}

.meta-dot {
  color: #d0c4b8;
}

.detail-cover {
  max-width: 100%;
  max-height: 300px;
  border-radius: 12px;
  margin-bottom: 16px;
}

.detail-text {
  line-height: 1.8;
  color: #5a4a3a;
  white-space: pre-wrap;
  font-size: 15px;
}

.comment-area {
  margin-top: 24px;
  border-top: 1px solid #f5e6d0;
  padding-top: 20px;
}

.comment-title {
  font-size: 16px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 14px;
}

.comment-list {
  max-height: 300px;
  overflow-y: auto;
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f0eb;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e8a45a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.comment-user {
  font-weight: 600;
  color: #e8a45a;
  font-size: 13px;
}

.comment-time {
  color: #b5a898;
  font-size: 12px;
}

.comment-text {
  color: #5a4a3a;
  font-size: 14px;
  line-height: 1.6;
}

.comment-input {
  margin-top: 16px;
}

.btn-warm {
  background: #e8a45a;
  border-color: #e8a45a;
  color: #fff;
  border-radius: 8px;
  font-weight: 500;
}

.btn-warm:hover,
.btn-warm:focus {
  background: #d4923e;
  border-color: #d4923e;
  color: #fff;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #e8a45a;
}

:deep(.warm-dialog .el-dialog__header) {
  border-bottom: 1px solid #f5e6d0;
  padding-bottom: 14px;
}

:deep(.warm-dialog .el-dialog__footer) {
  border-top: 1px solid #f5e6d0;
  padding-top: 14px;
}
</style>
