<template>
  <div class="my-adoption-page">
    <div class="page-header">
      <h2 class="page-title">📋 我的领养申请</h2>
      <p class="page-desc">查看您提交的所有宠物领养申请及审核结果</p>
    </div>

    <div class="card-list" v-loading="loading">
      <div
        v-for="item in tableData"
        :key="item.id"
        class="adoption-card"
      >
        <div class="card-left">
          <el-image
            v-if="item.petPhoto"
            :src="item.petPhoto"
            :preview-src-list="[item.petPhoto]"
            fit="cover"
            class="pet-thumb"
            preview-teleported
          />
          <div v-else class="pet-thumb-empty">
            <el-icon :size="28"><Picture /></el-icon>
          </div>
        </div>
        <div class="card-center">
          <h3 class="pet-name">{{ item.petName }}</h3>
          <p class="card-reason">{{ item.reason || '未填写领养理由' }}</p>
          <div class="card-time">{{ item.createdAt }}</div>
        </div>
        <div class="card-right">
          <span class="status-pill" :class="'status-' + item.status">
            {{ statusText(item.status) }}
          </span>
          <button class="btn-detail" @click="handleDetail(item)">查看详情</button>
        </div>
      </div>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无领养申请记录" />
    </div>

    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      title="领养申请详情"
      width="600px"
      destroy-on-close
      class="warm-dialog"
    >
      <div class="detail-sections">
        <div class="detail-section">
          <h4 class="section-label">宠物信息</h4>
          <el-descriptions :column="2" border size="default">
            <el-descriptions-item label="宠物名称">{{ detailRow.petName }}</el-descriptions-item>
            <el-descriptions-item label="宠物类别">{{ detailRow.petCategory || '未知' }}</el-descriptions-item>
          </el-descriptions>
          <div class="detail-img-wrap" v-if="detailRow.petPhoto">
            <el-image
              :src="detailRow.petPhoto"
              :preview-src-list="[detailRow.petPhoto]"
              fit="contain"
              class="detail-pet-img"
              preview-teleported
            />
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-label">领养理由</h4>
          <div class="section-text">{{ detailRow.reason || '无' }}</div>
        </div>

        <div class="detail-section">
          <h4 class="section-label">家庭环境</h4>
          <div class="section-text">{{ detailRow.homeEnvironment || '未提供' }}</div>
        </div>

        <div class="detail-section" v-if="detailRow.materialPhoto">
          <h4 class="section-label">证明材料</h4>
          <el-image
            :src="detailRow.materialPhoto"
            :preview-src-list="[detailRow.materialPhoto]"
            fit="contain"
            class="material-img"
            preview-teleported
          />
        </div>

        <div class="detail-section">
          <h4 class="section-label">审核信息</h4>
          <el-descriptions :column="2" border size="default">
            <el-descriptions-item label="审核状态">
              <el-tag :type="statusTagType(detailRow.status)">
                {{ statusText(detailRow.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审核意见">{{ detailRow.reviewComment || '暂无' }}</el-descriptions-item>
            <el-descriptions-item label="申请时间">{{ detailRow.createdAt }}</el-descriptions-item>
            <el-descriptions-item label="审核时间">{{ detailRow.reviewTime || '暂无' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'
import { Picture } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const detailDialogVisible = ref(false)
const detailRow = ref({})

const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      userId: userStore.userId
    }
    const res = await request.get('/api/adoption/list', { params })
    tableData.value = res.data?.records || res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (err) {
    console.error('加载我的领养申请失败:', err)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.pageNum = 1
  loadData()
}

const handlePageChange = () => {
  loadData()
}

const handleDetail = (row) => {
  detailRow.value = { ...row }
  detailDialogVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.my-adoption-page {
  padding: 0;
}

.page-header {
  text-align: center;
  padding: 28px 20px 20px;
  background: linear-gradient(135deg, #fdf3e7 0%, #fce8d0 100%);
  border-radius: 16px;
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #5a4a3a;
  margin: 0 0 6px;
}

.page-desc {
  font-size: 14px;
  color: #a89070;
  margin: 0;
}

.card-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}

.adoption-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.25s, transform 0.25s;
}

.adoption-card:hover {
  box-shadow: 0 6px 20px rgba(232, 164, 90, 0.12);
  transform: translateY(-2px);
}

.card-left {
  flex-shrink: 0;
}

.pet-thumb {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  object-fit: cover;
}

.pet-thumb-empty {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  background: #f5f0eb;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c8b8a8;
}

.card-center {
  flex: 1;
  min-width: 0;
}

.pet-name {
  font-size: 16px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 4px;
}

.card-reason {
  font-size: 13px;
  color: #8a7a6a;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-time {
  font-size: 12px;
  color: #b5a898;
}

.card-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}

.status-pill {
  padding: 4px 14px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
}

.status-0 {
  background: #fef3cd;
  color: #b8860b;
}

.status-1 {
  background: #d4edda;
  color: #28a745;
}

.status-2 {
  background: #f8d7da;
  color: #dc3545;
}

.btn-detail {
  padding: 5px 16px;
  background: transparent;
  border: 1px solid #e8a45a;
  color: #e8a45a;
  border-radius: 16px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-detail:hover {
  background: #e8a45a;
  color: #fff;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.detail-sections {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.detail-section {
  margin: 0;
}

.section-label {
  font-size: 15px;
  font-weight: 600;
  color: #5a4a3a;
  margin: 0 0 10px;
  padding-left: 10px;
  border-left: 3px solid #e8a45a;
}

.section-text {
  padding: 10px 14px;
  background: #fdf8f2;
  border-radius: 8px;
  color: #5a4a3a;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

.detail-img-wrap {
  margin-top: 12px;
}

.detail-pet-img {
  width: 100%;
  max-height: 240px;
  border-radius: 8px;
  border: 1px solid #f5e6d0;
}

.material-img {
  width: 100%;
  max-height: 360px;
  border-radius: 8px;
  border: 1px solid #f5e6d0;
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
