<template>
  <div class="dynamic-page">
    <div class="page-banner">
      <h2 class="banner-title">🐶 宠物动态</h2>
      <p class="banner-desc">分享你与毛孩子的温馨日常</p>
    </div>

    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchParams.title"
          placeholder="搜索动态标题"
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
        <el-icon><Plus /></el-icon>发布动态
      </el-button>
    </div>

    <div class="feed-list" v-loading="loading">
      <div
        v-for="item in tableData"
        :key="item.id"
        class="feed-card"
      >
        <div class="feed-header">
          <div class="feed-avatar">{{ (item.username || '匿')[0] }}</div>
          <div class="feed-user-info">
            <span class="feed-username">{{ item.username || '匿名用户' }}</span>
            <span class="feed-time">{{ item.createdAt }}</span>
          </div>
          <div class="feed-actions" @click.stop v-if="!isUserSide || item.userId === userStore.userId">
            <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(item.id)">删除</el-button>
          </div>
        </div>

        <h3 class="feed-title" @click="handleView(item)">{{ item.title }}</h3>
        <p class="feed-text">{{ item.content }}</p>

        <div class="feed-photo-wrap" v-if="item.photo" @click="handleView(item)">
          <el-image
            :src="item.photo"
            fit="cover"
            class="feed-photo"
            :preview-src-list="[item.photo]"
          />
        </div>

        <div class="feed-stats">
          <span class="stat-item">❤️ {{ item.likeCount || 0 }}</span>
          <span class="stat-item clickable" @click="handleView(item)">💬 查看评论</span>
        </div>
      </div>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无动态" />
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
      :title="isEdit ? '编辑动态' : '发布动态'"
      width="600px"
      destroy-on-close
      class="warm-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="分享你的宠物日常..." />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="(res) => { if (res.code === 200) form.photo = res.data; else ElMessage.error(res.message || '上传失败') }"
            accept="image/*"
          >
            <img v-if="form.photo" :src="form.photo" class="photo-preview" />
            <el-icon v-else class="photo-upload-icon"><Plus /></el-icon>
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
      title="动态详情"
      width="700px"
      destroy-on-close
      class="warm-dialog"
    >
      <div class="detail-content" v-if="currentRow">
        <div class="detail-header">
          <div class="feed-avatar">{{ (currentRow.username || '匿')[0] }}</div>
          <div class="feed-user-info">
            <span class="feed-username">{{ currentRow.username || '匿名用户' }}</span>
            <span class="feed-time">{{ currentRow.createdAt }}</span>
          </div>
        </div>

        <h3 class="detail-title">{{ currentRow.title }}</h3>
        <div class="detail-text">{{ currentRow.content }}</div>

        <el-image
          v-if="currentRow.photo"
          :src="currentRow.photo"
          class="detail-photo"
          fit="contain"
          :preview-src-list="[currentRow.photo]"
        />

        <div class="detail-stats">
          <span>❤️ {{ currentRow.likeCount || 0 }} 点赞</span>
        </div>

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
          <el-empty v-else description="暂无评论" :image-size="60" />

          <div class="comment-input">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="2"
              placeholder="写下你的评论..."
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
import { Search, Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const userStore = useUserStore()
const isUserSide = computed(() => route.path.startsWith('/u/'))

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
  photo: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const detailVisible = ref(false)
const currentRow = ref(null)
const comments = ref([])
const commentContent = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/dynamic/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        title: searchParams.title || undefined
      }
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pageNum.value = 1; loadData() }
const handleReset = () => { searchParams.title = ''; handleSearch() }

const resetForm = () => {
  form.id = null; form.title = ''; form.content = ''; form.photo = ''
}

const handleAdd = () => { resetForm(); isEdit.value = false; dialogVisible.value = true }

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, { id: row.id, title: row.title, content: row.content, photo: row.photo })
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const data = { ...form }
  if (!isEdit.value) data.userId = userStore.userId
  if (isEdit.value) {
    await request.put('/api/dynamic/update', data)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/dynamic/add', data)
    ElMessage.success('发布成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该动态吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.delete(`/api/dynamic/${id}`)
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
      params: { targetId, targetType: 'dynamic', pageNum: 1, pageSize: 100 }
    })
    comments.value = res.data?.list || []
  } catch { comments.value = [] }
}

const handleAddComment = async () => {
  if (!commentContent.value.trim()) { ElMessage.warning('请输入评论内容'); return }
  await request.post('/api/comment/add', {
    content: commentContent.value,
    targetId: currentRow.value.id,
    targetType: 'dynamic',
    userId: userStore.userId
  })
  ElMessage.success('评论成功')
  commentContent.value = ''
  await loadComments(currentRow.value.id)
}

onMounted(() => { loadData() })
</script>

<style scoped>
.dynamic-page {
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

.feed-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.feed-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.25s;
}

.feed-card:hover {
  box-shadow: 0 6px 20px rgba(232, 164, 90, 0.10);
}

.feed-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.feed-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: #e8a45a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
  flex-shrink: 0;
}

.feed-user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.feed-username {
  font-size: 14px;
  font-weight: 600;
  color: #5a4a3a;
}

.feed-time {
  font-size: 12px;
  color: #b5a898;
}

.feed-actions {
  flex-shrink: 0;
}

.feed-title {
  font-size: 16px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 8px;
  cursor: pointer;
}

.feed-title:hover {
  color: #e8a45a;
}

.feed-text {
  font-size: 14px;
  color: #6b5e52;
  line-height: 1.7;
  margin: 0 0 12px;
  white-space: pre-wrap;
}

.feed-photo-wrap {
  margin-bottom: 12px;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
}

.feed-photo {
  width: 100%;
  max-height: 360px;
}

.feed-stats {
  display: flex;
  gap: 20px;
  color: #b5a898;
  font-size: 13px;
}

.stat-item.clickable {
  cursor: pointer;
}

.stat-item.clickable:hover {
  color: #e8a45a;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.photo-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #f5e6d0;
}

.photo-upload-icon {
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

.photo-upload-icon:hover {
  border-color: #e8a45a;
  color: #e8a45a;
}

.detail-content {
  padding: 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.detail-title {
  font-size: 18px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0 0 10px;
}

.detail-text {
  line-height: 1.8;
  color: #5a4a3a;
  white-space: pre-wrap;
  font-size: 15px;
  margin-bottom: 16px;
}

.detail-photo {
  max-width: 100%;
  max-height: 360px;
  border-radius: 12px;
  margin-bottom: 12px;
}

.detail-stats {
  color: #b5a898;
  font-size: 13px;
  margin-bottom: 4px;
}

.comment-area {
  margin-top: 20px;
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
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #e8a45a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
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
