<template>
  <div class="article-page">
    <div class="page-banner">
      <h2 class="banner-title">📖 科普文章</h2>
      <p class="banner-desc">了解宠物知识，做一个负责任的铲屎官</p>
    </div>

    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchParams.title"
          placeholder="搜索文章标题"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button class="btn-warm" @click="handleSearch">搜索</el-button>
        <el-button class="btn-warm-plain" @click="handleReset">重置</el-button>
      </div>
      <el-button class="btn-warm" @click="handleAdd">
        <el-icon><Plus /></el-icon>发布文章
      </el-button>
    </div>

    <div class="article-list" v-loading="loading">
      <div
        v-for="item in tableData"
        :key="item.id"
        class="article-card"
        @click="handleView(item)"
      >
        <div class="article-cover-wrap">
          <el-image
            v-if="item.cover"
            :src="item.cover"
            fit="cover"
            class="article-cover"
          />
          <div v-else class="article-cover-empty">
            <el-icon :size="36"><Document /></el-icon>
          </div>
        </div>
        <div class="article-body">
          <h3 class="article-title">{{ item.title }}</h3>
          <p class="article-summary">{{ item.content ? item.content.substring(0, 80) + '...' : '暂无内容' }}</p>
          <div class="article-footer">
            <div class="article-meta">
              <span class="meta-author">{{ item.authorName || '匿名' }}</span>
              <span class="meta-dot">·</span>
              <span>{{ item.createdAt }}</span>
              <span class="meta-dot">·</span>
              <span>{{ item.viewCount || 0 }} 阅读</span>
            </div>
            <div class="article-actions" @click.stop>
              <span
                v-if="isUserSide"
                class="fav-btn"
                :class="{ active: favSet.has(item.id) }"
                @click="toggleFavorite(item)"
              >{{ favSet.has(item.id) ? '❤️' : '🤍' }}</span>
              <template v-if="!isUserSide || item.authorId === userStore.userId">
                <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(item.id)">删除</el-button>
              </template>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无文章" />
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑文章' : '发布文章'"
      width="650px"
      destroy-on-close
      class="warm-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文章标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入文章内容" />
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="(res) => { if (res.code === 200) form.cover = res.data; else ElMessage.error(res.message || '上传失败') }"
            accept="image/*"
          >
            <img v-if="form.cover" :src="form.cover" class="cover-preview" />
            <el-icon v-else class="cover-upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button class="btn-warm" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailVisible"
      title="文章详情"
      width="750px"
      destroy-on-close
      class="warm-dialog"
    >
      <div class="detail-content" v-if="currentRow">
        <h2 class="detail-title">{{ currentRow.title }}</h2>
        <div class="detail-meta">
          <span>{{ currentRow.authorName || '匿名' }}</span>
          <span class="meta-dot">·</span>
          <span>{{ currentRow.createdAt }}</span>
          <span class="meta-dot">·</span>
          <span>{{ currentRow.viewCount || 0 }} 阅读</span>
          <span
            v-if="isUserSide"
            class="fav-btn detail-fav"
            :class="{ active: favSet.has(currentRow.id) }"
            @click="toggleFavorite(currentRow)"
          >{{ favSet.has(currentRow.id) ? '❤️ 已收藏' : '🤍 收藏' }}</span>
        </div>
        <el-image
          v-if="currentRow.cover"
          :src="currentRow.cover"
          class="detail-cover"
          fit="cover"
          :preview-src-list="[currentRow.cover]"
        />
        <div class="detail-text">{{ currentRow.content }}</div>

        <div class="comment-area">
          <h4 class="comment-title">💬 评论区</h4>
          <div v-if="comments.length > 0" class="comment-list">
            <div v-for="item in comments" :key="item.id" class="comment-item">
              <div class="comment-avatar">{{ (item.username || '匿')[0] }}</div>
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-user">{{ item.username || '匿名用户' }}</span>
                  <span class="comment-time">{{ item.createdAt }}</span>
                </div>
                <div class="comment-text">{{ item.content }}</div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无评论，快来发表第一条吧" :image-size="60" />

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
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Document } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const userStore = useUserStore()
const isUserSide = computed(() => route.path.startsWith('/u/'))

const favSet = ref(new Set())

const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchParams = reactive({ title: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  content: '',
  cover: '',
  authorId: null
})

const rules = {
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }]
}

const detailVisible = ref(false)
const currentRow = ref(null)
const comments = ref([])
const commentContent = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/article/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        title: searchParams.title || undefined
      }
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
    await checkFavorites(tableData.value)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pageNum.value = 1; loadData() }
const handleReset = () => { searchParams.title = ''; handleSearch() }

const resetForm = () => {
  form.id = null; form.title = ''; form.content = ''; form.cover = ''; form.authorId = null
}

const handleAdd = () => { resetForm(); isEdit.value = false; dialogVisible.value = true }

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, { id: row.id, title: row.title, content: row.content, cover: row.cover, authorId: row.authorId })
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const data = { ...form }
  if (!isEdit.value) data.authorId = userStore.userId
  if (isEdit.value) {
    await request.put('/api/article/update', data)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/article/add', data)
    ElMessage.success('发布成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该文章吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.delete(`/api/article/${id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleView = async (row) => {
  currentRow.value = row
  detailVisible.value = true
  await loadComments(row.id)
}

const loadComments = async (targetId) => {
  try {
    const res = await request.get('/api/comment/list', {
      params: { targetId, targetType: 'article', pageNum: 1, pageSize: 100 }
    })
    comments.value = res.data?.list || []
  } catch { comments.value = [] }
}

const handleAddComment = async () => {
  if (!commentContent.value.trim()) { ElMessage.warning('请输入评论内容'); return }
  await request.post('/api/comment/add', {
    content: commentContent.value,
    targetId: currentRow.value.id,
    targetType: 'article',
    userId: userStore.userId
  })
  ElMessage.success('评论成功')
  commentContent.value = ''
  await loadComments(currentRow.value.id)
}

const checkFavorites = async (list) => {
  if (!isUserSide.value || !userStore.userId) return
  const checks = list.map(item =>
    request.get('/api/favorite/check', {
      params: { userId: userStore.userId, targetId: item.id, targetType: 'article' }
    }).then(res => ({ id: item.id, fav: res.data })).catch(() => ({ id: item.id, fav: false }))
  )
  const results = await Promise.all(checks)
  const s = new Set()
  results.forEach(r => { if (r.fav) s.add(r.id) })
  favSet.value = s
}

const toggleFavorite = async (item) => {
  await request.post('/api/favorite/toggle', null, {
    params: { userId: userStore.userId, targetId: item.id, targetType: 'article' }
  })
  if (favSet.value.has(item.id)) {
    favSet.value.delete(item.id)
    ElMessage.success('已取消收藏')
  } else {
    favSet.value.add(item.id)
    ElMessage.success('已收藏')
  }
  favSet.value = new Set(favSet.value)
}

onMounted(() => { loadData() })
</script>

<style scoped>
.article-page {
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

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.toolbar-left {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 220px;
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

.btn-warm-plain {
  border: 1px solid #e8a45a;
  color: #e8a45a;
  background: #fff;
  border-radius: 8px;
}

.btn-warm-plain:hover {
  background: #fdf3e7;
  color: #d4923e;
  border-color: #d4923e;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.article-card {
  display: flex;
  gap: 20px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: box-shadow 0.25s, transform 0.25s;
}

.article-card:hover {
  box-shadow: 0 6px 20px rgba(232, 164, 90, 0.12);
  transform: translateY(-2px);
}

.article-cover-wrap {
  flex-shrink: 0;
  width: 180px;
  height: 120px;
  border-radius: 10px;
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
  font-size: 17px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-summary {
  font-size: 13px;
  color: #8a7a6a;
  margin: 0 0 auto;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.article-meta {
  font-size: 12px;
  color: #b5a898;
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-author {
  color: #e8a45a;
  font-weight: 500;
}

.meta-dot {
  color: #d0c4b8;
}

.article-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.fav-btn {
  cursor: pointer;
  font-size: 16px;
  transition: transform 0.2s;
  user-select: none;
}

.fav-btn:hover {
  transform: scale(1.2);
}

.fav-btn.active {
  animation: fav-pop 0.3s ease;
}

.detail-fav {
  margin-left: 12px;
  font-size: 14px;
  color: #e8a45a;
  cursor: pointer;
}

@keyframes fav-pop {
  0% { transform: scale(1); }
  50% { transform: scale(1.3); }
  100% { transform: scale(1); }
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.cover-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #f5e6d0;
}

.cover-upload-icon {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed #ddd0c0;
  border-radius: 8px;
  font-size: 28px;
  color: #c8b8a8;
  cursor: pointer;
  transition: border-color 0.3s;
}

.cover-upload-icon:hover {
  border-color: #e8a45a;
  color: #e8a45a;
}

.detail-content {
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

.detail-cover {
  display: block;
  width: 320px;
  height: 240px;
  border-radius: 12px;
  margin: 0 auto 16px;
  overflow: hidden;
}
.detail-cover :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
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
