<template>
  <div class="pet-browse-page">
    <div class="page-banner">
      <h2 class="banner-title">🐾 寻找你的新伙伴</h2>
      <p class="banner-desc">每一个小生命都值得被温柔以待</p>
    </div>

    <div class="filter-bar">
      <div class="filter-tags">
        <span
          class="filter-tag"
          :class="{ active: !searchForm.category }"
          @click="selectCategory('')"
        >全部</span>
        <span
          v-for="cat in ['猫', '狗', '兔', '其他']"
          :key="cat"
          class="filter-tag"
          :class="{ active: searchForm.category === cat }"
          @click="selectCategory(cat)"
        >{{ cat }}</span>
      </div>
      <div class="filter-inputs">
        <el-input
          v-model="searchForm.name"
          placeholder="搜索宠物名称"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-input
          v-model="searchForm.breed"
          placeholder="搜索品种"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select
          v-model="searchForm.gender"
          placeholder="性别"
          clearable
          class="search-select"
          @change="handleSearch"
        >
          <el-option label="公" value="公" />
          <el-option label="母" value="母" />
        </el-select>
        <el-input-number
          v-model="searchForm.minAge"
          placeholder="最小年龄"
          :min="0"
          :max="50"
          :controls="false"
          class="age-input"
          @change="handleSearch"
        />
        <span class="age-separator">~</span>
        <el-input-number
          v-model="searchForm.maxAge"
          placeholder="最大年龄"
          :min="0"
          :max="50"
          :controls="false"
          class="age-input"
          @change="handleSearch"
        />
        <el-button class="btn-warm" @click="handleSearch">搜索</el-button>
        <el-button class="btn-warm-plain" @click="handleReset">重置</el-button>
      </div>
    </div>

    <div class="card-grid" v-loading="loading">
      <div
        v-for="pet in petList"
        :key="pet.id"
        class="pet-card"
        @click="handleViewDetail(pet)"
      >
        <div class="card-img-wrap">
          <img v-if="pet.photo" :src="pet.photo" class="card-img" />
          <div v-else class="card-img-empty">
            <el-icon :size="40"><Picture /></el-icon>
          </div>
          <span class="status-badge" :class="'status-' + pet.adoptStatus">
            {{ adoptStatusText(pet.adoptStatus) }}
          </span>
          <span
            v-if="isUserSide"
            class="fav-btn card-fav"
            :class="{ active: favSet.has(pet.id) }"
            @click.stop="toggleFavorite(pet)"
          >{{ favSet.has(pet.id) ? '❤️' : '🤍' }}</span>
        </div>
        <div class="card-body">
          <h3 class="card-name">{{ pet.name }}</h3>
          <div class="card-meta">
            <span>{{ pet.breed }}</span>
            <span>{{ pet.age }}月龄</span>
          </div>
          <p class="card-health">{{ pet.healthStatus || '健康状况未知' }}</p>
          <button
            v-if="pet.adoptStatus === 0"
            class="btn-adopt"
            @click.stop="handleApply(pet)"
          >申请领养</button>
        </div>
      </div>

      <el-empty v-if="!loading && petList.length === 0" description="暂无宠物数据" />
    </div>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadData"
      />
    </div>

    <el-dialog v-model="detailVisible" title="宠物详情" width="600px" destroy-on-close class="warm-dialog">
      <div v-if="currentPet" class="detail-content">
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
          <el-descriptions-item label="创建时间">{{ formatTime(currentPet.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ currentPet.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="isUserSide && currentPet"
          :class="favSet.has(currentPet.id) ? 'btn-warm' : 'btn-warm-plain'"
          @click="toggleFavorite(currentPet)"
        >
          {{ favSet.has(currentPet.id) ? '❤️ 已收藏' : '🤍 收藏' }}
        </el-button>
        <el-button
          v-if="currentPet && currentPet.adoptStatus === 0"
          class="btn-warm"
          @click="handleApply(currentPet); detailVisible = false"
        >
          申请领养
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="applyVisible" title="领养申请" width="600px" destroy-on-close class="warm-dialog">
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-form-item label="宠物名称">
          <el-input :model-value="applyPet?.name" disabled />
        </el-form-item>
        <el-form-item label="品种">
          <el-input :model-value="applyPet?.breed" disabled />
        </el-form-item>
        <el-form-item label="领养理由" prop="reason">
          <el-input
            v-model="applyForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请详细说明您的领养理由"
          />
        </el-form-item>
        <el-form-item label="家庭环境" prop="homeEnvironment">
          <el-input
            v-model="applyForm.homeEnvironment"
            type="textarea"
            :rows="3"
            placeholder="请描述您的家庭环境（如住房类型、是否有院子等）"
          />
        </el-form-item>
        <el-form-item label="材料照片" prop="materialPhoto">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleMaterialUploadSuccess"
            accept="image/*"
          >
            <img v-if="applyForm.materialPhoto" :src="applyForm.materialPhoto" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button class="btn-warm" @click="handleSubmitApply" :loading="applyLoading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Plus, Picture } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/date'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const userStore = useUserStore()
const isUserSide = computed(() => route.path.startsWith('/u/'))

const searchForm = reactive({
  name: '',
  breed: '',
  category: '',
  gender: '',
  minAge: undefined,
  maxAge: undefined
})

const petList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const selectCategory = (cat) => {
  searchForm.category = cat
  handleSearch()
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      name: searchForm.name || undefined,
      breed: searchForm.breed || undefined,
      category: searchForm.category || undefined,
      gender: searchForm.gender || undefined,
      minAge: searchForm.minAge != null && searchForm.minAge !== '' ? searchForm.minAge : undefined,
      maxAge: searchForm.maxAge != null && searchForm.maxAge !== '' ? searchForm.maxAge : undefined
    }
    if (isUserSide.value) {
      params.adoptStatus = 0
    }
    const res = await request.get('/api/pet/list', { params })
    petList.value = res.data?.list || []
    total.value = res.data?.total || 0
    await checkFavorites(petList.value)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.breed = ''
  searchForm.category = ''
  searchForm.gender = ''
  searchForm.minAge = undefined
  searchForm.maxAge = undefined
  pageNum.value = 1
  loadData()
}

const adoptStatusTag = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

const adoptStatusText = (status) => {
  const map = { 0: '待领养', 1: '审核中', 2: '已领养' }
  return map[status] || '未知'
}

const favSet = ref(new Set())

const checkFavorites = async (list) => {
  if (!isUserSide.value || !userStore.userId) return
  const checks = list.map(item =>
    request.get('/api/favorite/check', {
      params: { userId: userStore.userId, targetId: item.id, targetType: 'pet' }
    }).then(res => ({ id: item.id, fav: res.data })).catch(() => ({ id: item.id, fav: false }))
  )
  const results = await Promise.all(checks)
  const s = new Set()
  results.forEach(r => { if (r.fav) s.add(r.id) })
  favSet.value = s
}

const toggleFavorite = async (pet) => {
  await request.post('/api/favorite/toggle', null, {
    params: { userId: userStore.userId, targetId: pet.id, targetType: 'pet' }
  })
  if (favSet.value.has(pet.id)) {
    favSet.value.delete(pet.id)
    ElMessage.success('已取消收藏')
  } else {
    favSet.value.add(pet.id)
    ElMessage.success('已收藏')
  }
  favSet.value = new Set(favSet.value)
}

const detailVisible = ref(false)
const currentPet = ref(null)

const handleViewDetail = (pet) => {
  currentPet.value = pet
  detailVisible.value = true
}

const applyVisible = ref(false)
const applyLoading = ref(false)
const applyFormRef = ref(null)
const applyPet = ref(null)

const applyForm = reactive({
  reason: '',
  homeEnvironment: '',
  materialPhoto: ''
})

const applyRules = {
  reason: [{ required: true, message: '请输入领养理由', trigger: 'blur' }],
  homeEnvironment: [{ required: true, message: '请描述家庭环境', trigger: 'blur' }],
  materialPhoto: [{ required: true, message: '请上传材料照片', trigger: 'change' }]
}

const handleApply = (pet) => {
  applyPet.value = pet
  applyForm.reason = ''
  applyForm.homeEnvironment = ''
  applyForm.materialPhoto = ''
  applyVisible.value = true
}

const handleMaterialUploadSuccess = (response) => {
  if (response.code === 200) {
    applyForm.materialPhoto = response.data
    ElMessage.success('照片上传成功')
  } else {
    ElMessage.error(response.message || '照片上传失败')
  }
}

const handleSubmitApply = async () => {
  if (!applyFormRef.value) return
  await applyFormRef.value.validate()
  applyLoading.value = true
  try {
    await request.post('/api/adoption/apply', {
      userId: userStore.userId,
      petId: applyPet.value.id,
      reason: applyForm.reason,
      homeEnvironment: applyForm.homeEnvironment,
      materialPhoto: applyForm.materialPhoto
    })
    ElMessage.success('领养申请已提交，请等待审核')
    applyVisible.value = false
    loadData()
  } finally {
    applyLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.pet-browse-page {
  padding: 0;
}

.page-banner {
  text-align: center;
  padding: 32px 20px 24px;
  background: linear-gradient(135deg, #fdf3e7 0%, #fce8d0 100%);
  border-radius: 16px;
  margin-bottom: 20px;
}

.banner-title {
  font-size: 24px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0 0 6px;
}

.banner-desc {
  font-size: 14px;
  color: #a89070;
  margin: 0;
}

.filter-bar {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.filter-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.filter-tag {
  padding: 6px 18px;
  border-radius: 20px;
  font-size: 13px;
  color: #6b5e52;
  background: #f5f0eb;
  cursor: pointer;
  transition: all 0.25s;
  user-select: none;
}

.filter-tag:hover {
  background: #fce8d0;
  color: #c88a3a;
}

.filter-tag.active {
  background: #e8a45a;
  color: #fff;
}

.filter-inputs {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: 180px;
}

.search-select {
  width: 100px;
}

.age-input {
  width: 100px;
}

.age-input :deep(.el-input__inner) {
  text-align: center;
}

.age-separator {
  color: #999;
  font-size: 14px;
  line-height: 32px;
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
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.pet-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.pet-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 28px rgba(232, 164, 90, 0.18);
}

.card-img-wrap {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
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

.status-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 3px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-0 {
  background: rgba(232, 164, 90, 0.9);
  color: #fff;
}

.status-1 {
  background: rgba(245, 158, 11, 0.9);
  color: #fff;
}

.status-2 {
  background: rgba(34, 197, 94, 0.85);
  color: #fff;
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

.card-fav {
  position: absolute;
  top: 10px;
  left: 10px;
  font-size: 20px;
  filter: drop-shadow(0 1px 2px rgba(0,0,0,0.3));
}

@keyframes fav-pop {
  0% { transform: scale(1); }
  50% { transform: scale(1.3); }
  100% { transform: scale(1); }
}

.card-body {
  padding: 14px 16px 16px;
}

.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  color: #a89070;
  font-size: 13px;
  margin-bottom: 6px;
}

.card-health {
  color: #a89070;
  font-size: 13px;
  margin: 0 0 12px;
}

.btn-adopt {
  width: 100%;
  padding: 8px 0;
  background: linear-gradient(135deg, #e8a45a, #d4923e);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-adopt:hover {
  opacity: 0.88;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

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

.upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #f5e6d0;
}

.upload-icon {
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

.upload-icon:hover {
  border-color: #e8a45a;
  color: #e8a45a;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #e8a45a;
}

:deep(.warm-dialog .el-dialog__header) {
  border-bottom: 1px solid #f5e6d0;
}

:deep(.warm-dialog .el-dialog__footer) {
  border-top: 1px solid #f5e6d0;
}
</style>
