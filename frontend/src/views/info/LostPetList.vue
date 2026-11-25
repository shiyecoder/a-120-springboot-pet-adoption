<template>
  <div class="lost-pet-page">
    <div class="page-banner">
      <h2 class="banner-title">🔍 寻宠信息</h2>
      <p class="banner-desc">帮助走失的毛孩子找到回家的路</p>
    </div>

    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchParams.title"
          placeholder="搜索标题"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <div class="status-tags">
          <span
            class="status-tag"
            :class="{ active: searchParams.status === '' }"
            @click="filterStatus('')"
          >全部</span>
          <span
            class="status-tag seeking"
            :class="{ active: searchParams.status === 0 }"
            @click="filterStatus(0)"
          >🔴 寻找中</span>
          <span
            class="status-tag found"
            :class="{ active: searchParams.status === 1 }"
            @click="filterStatus(1)"
          >🟢 已找到</span>
        </div>
        <el-button class="btn-warm" @click="handleSearch">搜索</el-button>
        <el-button class="btn-warm-plain" @click="handleReset">重置</el-button>
      </div>
      <el-button class="btn-warm" @click="handleAdd">
        <el-icon><Plus /></el-icon>发布寻宠
      </el-button>
    </div>

    <div class="card-grid" v-loading="loading">
      <div
        v-for="item in tableData"
        :key="item.id"
        class="lost-card"
      >
        <div class="card-img-wrap">
          <el-image
            v-if="item.photo"
            :src="item.photo"
            fit="cover"
            class="card-img"
            :preview-src-list="[item.photo]"
          />
          <div v-else class="card-img-empty">
            <el-icon :size="36"><Picture /></el-icon>
          </div>
          <span class="urgent-badge" :class="item.status === 0 ? 'seeking' : 'found'">
            {{ item.status === 0 ? '寻找中' : '已找到' }}
          </span>
        </div>
        <div class="card-body">
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.content ? item.content.substring(0, 60) + '...' : '暂无描述' }}</p>
          <div class="card-info-row">
            <span class="info-label">📍</span>
            <span class="info-text">{{ item.location || '未知地点' }}</span>
          </div>
          <div class="card-info-row">
            <span class="info-label">📞</span>
            <span class="info-text contact-text">{{ item.contact || '未提供' }}</span>
          </div>
          <div class="card-footer">
            <span class="card-time">{{ item.createdAt }}</span>
            <div class="card-actions" v-if="!isUserSide || item.userId === userStore.userId">
              <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(item.id)">删除</el-button>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无寻宠信息" />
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
      :title="isEdit ? '编辑寻宠信息' : '发布寻宠信息'"
      width="600px"
      destroy-on-close
      class="warm-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请详细描述宠物特征、走失时间地点等" />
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
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="丢失地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入丢失地点" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="寻找中" :value="0" />
            <el-option label="已找到" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button class="btn-warm" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Picture } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const userStore = useUserStore()
const isUserSide = computed(() => route.path.startsWith('/u/'))

const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const searchParams = reactive({
  title: '',
  status: ''
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  content: '',
  photo: '',
  contact: '',
  location: '',
  status: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  location: [{ required: true, message: '请输入丢失地点', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const filterStatus = (val) => {
  searchParams.status = val
  handleSearch()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/lostPet/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        title: searchParams.title || undefined,
        status: searchParams.status !== '' ? searchParams.status : undefined
      }
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pageNum.value = 1; loadData() }

const handleReset = () => {
  searchParams.title = ''
  searchParams.status = ''
  handleSearch()
}

const resetForm = () => {
  form.id = null; form.title = ''; form.content = ''; form.photo = ''
  form.contact = ''; form.location = ''; form.status = 0
}

const handleAdd = () => { resetForm(); isEdit.value = false; dialogVisible.value = true }

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id, title: row.title, content: row.content, photo: row.photo,
    contact: row.contact, location: row.location, status: row.status
  })
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const data = { ...form }
  if (!isEdit.value) data.userId = userStore.userId
  if (isEdit.value) {
    await request.put('/api/lostPet/update', data)
    ElMessage.success('更新成功')
  } else {
    await request.post('/api/lostPet/add', data)
    ElMessage.success('发布成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该寻宠信息吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    await request.delete(`/api/lostPet/${id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => { loadData() })
</script>

<style scoped>
.lost-pet-page {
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
  flex-wrap: wrap;
}

.search-input {
  width: 180px;
}

.status-tags {
  display: flex;
  gap: 6px;
}

.status-tag {
  padding: 5px 14px;
  border-radius: 16px;
  font-size: 12px;
  cursor: pointer;
  background: #f5f0eb;
  color: #6b5e52;
  transition: all 0.2s;
  user-select: none;
}

.status-tag:hover {
  background: #fce8d0;
}

.status-tag.active {
  background: #e8a45a;
  color: #fff;
}

.status-tag.seeking.active {
  background: #ef4444;
}

.status-tag.found.active {
  background: #22c55e;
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

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
  min-height: 200px;
}

.lost-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s, box-shadow 0.3s;
}

.lost-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(232, 164, 90, 0.14);
}

.card-img-wrap {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-img {
  width: 100%;
  height: 100%;
}

.card-img-empty {
  width: 100%;
  height: 100%;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.urgent-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 3px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.urgent-badge.seeking {
  background: rgba(239, 68, 68, 0.9);
  animation: pulse 2s infinite;
}

.urgent-badge.found {
  background: rgba(34, 197, 94, 0.9);
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.card-body {
  padding: 14px 16px 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-desc {
  font-size: 13px;
  color: #8a7a6a;
  margin: 0 0 10px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  font-size: 13px;
}

.info-label {
  flex-shrink: 0;
}

.info-text {
  color: #6b5e52;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.contact-text {
  color: #e8a45a;
  font-weight: 600;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f5f0eb;
}

.card-time {
  font-size: 12px;
  color: #b5a898;
}

.card-actions {
  flex-shrink: 0;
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
