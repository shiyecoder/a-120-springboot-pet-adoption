<template>
  <!-- 领养审核管理页面 - 管理员用于审核、查看、删除领养申请 -->
  <div class="adoption-list-page">

    <!-- ==================== 搜索栏区域 ==================== -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <!-- 宠物名称搜索输入框 -->
        <el-form-item label="宠物名称">
          <el-input
            v-model="searchForm.petName"
            placeholder="请输入宠物名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <!-- 审核状态下拉筛选 -->
        <el-form-item label="审核状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部"
            clearable
            style="min-width: 160px; max-width: 220px"
          >
            <el-option label="全部" value="" />
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 搜索与重置按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- ==================== 数据表格区域 ==================== -->
    <div class="table-wrapper">
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        class="data-table"
      >
        <!-- ID列 -->
        <el-table-column prop="id" label="ID" align="center" />
        <!-- 申请人列 -->
        <el-table-column prop="username" label="申请人" align="center" />
        <!-- 宠物名称列 -->
        <el-table-column prop="petName" label="宠物名称" align="center" />
        <!-- 宠物照片缩略图列 -->
        <el-table-column label="宠物照片" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.petPhoto"
              :src="row.petPhoto"
              :preview-src-list="[row.petPhoto]"
              fit="cover"
              class="pet-thumbnail"
              preview-teleported
            />
            <span v-else class="no-image">暂无图片</span>
          </template>
        </el-table-column>
        <!-- 领养理由列 -->
        <el-table-column prop="reason" label="领养理由" align="center" show-overflow-tooltip />
        <!-- 状态标签列 -->
        <el-table-column label="状态" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 申请时间列 -->
        <el-table-column prop="createdAt" label="申请时间" align="center" />
        <!-- 操作列：审核、查看、删除 -->
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <!-- 仅待审核状态显示审核按钮 -->
            <el-button
              v-if="row.status === 0"
              type="warning"
              size="small"
              link
              @click="handleReview(row)"
            >
              审核
            </el-button>
            <!-- 查看详情按钮 -->
            <el-button
              type="primary"
              size="small"
              link
              @click="handleDetail(row)"
            >
              查看
            </el-button>
            <!-- 删除按钮，需二次确认 -->
            <el-popconfirm
              title="确定要删除这条领养申请吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" size="small" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- ==================== 分页器区域 ==================== -->
    <div class="pagination-wrapper">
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

    <!-- ==================== 审核对话框 ==================== -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="领养申请审核"
      width="640px"
      destroy-on-close
      class="review-dialog"
    >
      <!-- 申请人基本信息展示 -->
      <div class="info-section">
        <h4 class="section-title">申请人信息</h4>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="申请人">{{ currentRow.username }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ currentRow.phone || '未提供' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 宠物信息展示 -->
      <div class="info-section">
        <h4 class="section-title">宠物信息</h4>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="宠物名称">{{ currentRow.petName }}</el-descriptions-item>
          <el-descriptions-item label="宠物类别">{{ currentRow.petCategory || '未知' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 领养理由展示 -->
      <div class="info-section">
        <h4 class="section-title">领养理由</h4>
        <div class="info-content">{{ currentRow.reason || '无' }}</div>
      </div>

      <!-- 家庭环境说明 -->
      <div class="info-section">
        <h4 class="section-title">家庭环境</h4>
        <div class="info-content">{{ currentRow.homeEnvironment || '未提供' }}</div>
      </div>

      <!-- 证明材料照片展示 -->
      <div class="info-section" v-if="currentRow.materialPhoto">
        <h4 class="section-title">证明材料</h4>
        <el-image
          :src="currentRow.materialPhoto"
          :preview-src-list="[currentRow.materialPhoto]"
          fit="contain"
          class="material-image"
          preview-teleported
        />
      </div>

      <!-- 审核表单：通过/驳回单选 + 审核意见文本域 -->
      <div class="review-form-section">
        <h4 class="section-title">审核操作</h4>
        <el-form :model="reviewForm" label-width="80px">
          <!-- 审核结果单选组 -->
          <el-form-item label="审核结果">
            <el-radio-group v-model="reviewForm.status">
              <el-radio :value="1">通过</el-radio>
              <el-radio :value="2">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <!-- 审核意见输入 -->
          <el-form-item label="审核意见">
            <el-input
              v-model="reviewForm.reviewComment"
              type="textarea"
              :rows="3"
              placeholder="请输入审核意见"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="reviewLoading"
          @click="submitReview"
        >
          提交审核
        </el-button>
      </template>
    </el-dialog>

    <!-- ==================== 详情查看对话框 ==================== -->
    <el-dialog
      v-model="detailDialogVisible"
      title="领养申请详情"
      width="640px"
      destroy-on-close
      class="detail-dialog"
    >
      <!-- 申请人信息 -->
      <div class="info-section">
        <h4 class="section-title">申请人信息</h4>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="申请人">{{ detailRow.username }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ detailRow.phone || '未提供' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 宠物信息 -->
      <div class="info-section">
        <h4 class="section-title">宠物信息</h4>
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="宠物名称">{{ detailRow.petName }}</el-descriptions-item>
          <el-descriptions-item label="宠物类别">{{ detailRow.petCategory || '未知' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 领养理由 -->
      <div class="info-section">
        <h4 class="section-title">领养理由</h4>
        <div class="info-content">{{ detailRow.reason || '无' }}</div>
      </div>

      <!-- 家庭环境 -->
      <div class="info-section">
        <h4 class="section-title">家庭环境</h4>
        <div class="info-content">{{ detailRow.homeEnvironment || '未提供' }}</div>
      </div>

      <!-- 证明材料照片 -->
      <div class="info-section" v-if="detailRow.materialPhoto">
        <h4 class="section-title">证明材料</h4>
        <el-image
          :src="detailRow.materialPhoto"
          :preview-src-list="[detailRow.materialPhoto]"
          fit="contain"
          class="material-image-full"
          preview-teleported
        />
      </div>

      <!-- 审核状态与意见 -->
      <div class="info-section">
        <h4 class="section-title">审核信息</h4>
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

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 领养审核管理页面（管理员端）
 *
 * 功能说明：
 * 1. 搜索栏：按宠物名称和审核状态筛选领养申请列表
 * 2. 数据表格：展示所有领养申请，包含宠物照片缩略图、状态标签等
 * 3. 审核对话框：管理员对待审核的申请进行通过或驳回操作
 * 4. 详情对话框：只读查看领养申请的完整信息
 * 5. 删除功能：管理员删除领养申请记录
 * 6. 分页：支持页码切换和每页条数调整
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

// ======================== 状态管理 ========================

/** 用户信息仓库，获取审核人ID */
const userStore = useUserStore()

/** 表格加载状态 */
const loading = ref(false)

/** 表格数据列表 */
const tableData = ref([])

// ======================== 搜索表单 ========================

/** 搜索条件：宠物名称 + 审核状态 */
const searchForm = reactive({
  petName: '',
  status: ''
})

// ======================== 分页参数 ========================

/** 分页配置：当前页码、每页条数、总记录数 */
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// ======================== 审核对话框 ========================

/** 审核对话框显示状态 */
const reviewDialogVisible = ref(false)

/** 审核对话框加载状态 */
const reviewLoading = ref(false)

/** 当前正在审核的行数据 */
const currentRow = ref({})

/** 审核表单数据：审核结果 + 审核意见 */
const reviewForm = reactive({
  status: 1,
  reviewComment: ''
})

// ======================== 详情对话框 ========================

/** 详情对话框显示状态 */
const detailDialogVisible = ref(false)

/** 当前查看详情的行数据 */
const detailRow = ref({})

// ======================== 状态映射工具函数 ========================

/**
 * 根据状态码返回对应的 Element Plus Tag 类型
 * @param {number} status - 审核状态码：0=待审核, 1=已通过, 2=已驳回
 * @returns {string} Tag 组件的 type 属性值
 */
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

/**
 * 根据状态码返回对应的中文文本
 * @param {number} status - 审核状态码
 * @returns {string} 状态中文描述
 */
const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

// ======================== 数据加载 ========================

/**
 * 加载领养申请列表数据
 * 发送 GET 请求到后端接口，携带搜索条件和分页参数
 */
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    // 搜索条件不为空时才加入请求参数
    if (searchForm.petName) {
      params.petName = searchForm.petName
    }
    if (searchForm.status !== '' && searchForm.status !== null) {
      params.status = searchForm.status
    }

    const res = await request.get('/api/adoption/list', { params })
    tableData.value = res.data?.records || res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (err) {
    console.error('加载领养申请列表失败:', err)
  } finally {
    loading.value = false
  }
}

// ======================== 搜索与重置 ========================

/** 执行搜索：重置页码为1并重新加载数据 */
const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

/** 重置搜索条件并重新加载数据 */
const handleReset = () => {
  searchForm.petName = ''
  searchForm.status = ''
  pagination.pageNum = 1
  loadData()
}

// ======================== 分页事件处理 ========================

/** 每页条数变化时重新加载 */
const handleSizeChange = () => {
  pagination.pageNum = 1
  loadData()
}

/** 页码变化时重新加载 */
const handlePageChange = () => {
  loadData()
}

// ======================== 审核操作 ========================

/**
 * 打开审核对话框，初始化审核表单
 * @param {Object} row - 当前选中的领养申请行数据
 */
const handleReview = (row) => {
  currentRow.value = { ...row }
  reviewForm.status = 1
  reviewForm.reviewComment = ''
  reviewDialogVisible.value = true
}

/**
 * 提交审核结果
 * 调用 PUT /api/adoption/review 接口，传递审核参数
 */
const submitReview = async () => {
  if (!reviewForm.reviewComment) {
    ElMessage.warning('请填写审核意见')
    return
  }
  reviewLoading.value = true
  try {
    await request.put('/api/adoption/review', null, {
      params: {
        id: currentRow.value.id,
        status: reviewForm.status,
        reviewComment: reviewForm.reviewComment,
        reviewerId: userStore.userId
      }
    })
    ElMessage.success('审核提交成功')
    reviewDialogVisible.value = false
    loadData()
  } catch (err) {
    console.error('审核提交失败:', err)
  } finally {
    reviewLoading.value = false
  }
}

// ======================== 详情查看 ========================

/**
 * 打开详情对话框，展示完整的领养申请信息
 * @param {Object} row - 当前选中的行数据
 */
const handleDetail = (row) => {
  detailRow.value = { ...row }
  detailDialogVisible.value = true
}

// ======================== 删除操作 ========================

/**
 * 删除领养申请记录
 * @param {Object} row - 当前选中的行数据
 */
const handleDelete = async (row) => {
  try {
    await request.delete(`/api/adoption/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (err) {
    console.error('删除领养申请失败:', err)
  }
}

// ======================== 生命周期 ========================

/** 页面挂载时加载初始数据 */
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* ============ 页面整体布局 ============ */
.adoption-list-page {
  padding: 20px;
  background: #F3F4F6;
  min-height: 100%;
  box-sizing: border-box;
}

/* ============ 搜索栏样式 ============ */
.search-bar {
  background: #fff;
  padding: 18px 20px 0;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.search-form .el-form-item {
  margin-bottom: 18px;
}

/* ============ 表格容器样式 ============ */
.table-wrapper {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

/* 表格头部样式 - 蓝灰色调 */
.data-table :deep(.el-table__header-wrapper th) {
  background: #F0F4F8 !important;
  color: #1F2937;
  font-weight: 600;
  font-size: 14px;
}

/* 表格行悬停效果 */
.data-table :deep(.el-table__body-wrapper tr:hover > td) {
  background: #F8FAFC !important;
}

/* 宠物照片缩略图样式 */
.pet-thumbnail {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  object-fit: cover;
  cursor: pointer;
}

/* 无图片时的占位文字 */
.no-image {
  color: #9CA3AF;
  font-size: 12px;
}

/* ============ 分页器样式 ============ */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding: 0 4px;
}

/* 分页器主色调覆盖 */
.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2563EB;
}

/* ============ 对话框公共样式 ============ */
.info-section {
  margin-bottom: 18px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1F2937;
  margin: 0 0 10px;
  padding-left: 10px;
  border-left: 3px solid #2563EB;
}

.info-content {
  padding: 10px 14px;
  background: #F8FAFC;
  border-radius: 6px;
  color: #374151;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

/* 审核对话框中的证明材料图片 */
.material-image {
  width: 100%;
  max-height: 260px;
  border-radius: 6px;
  border: 1px solid #E5E7EB;
}

/* 详情对话框中的证明材料图片（全尺寸） */
.material-image-full {
  width: 100%;
  max-height: 360px;
  border-radius: 6px;
  border: 1px solid #E5E7EB;
}

/* 审核表单区域 */
.review-form-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #E5E7EB;
}

/* ============ 对话框全局覆盖 ============ */
.review-dialog :deep(.el-dialog__header),
.detail-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #E5E7EB;
  padding-bottom: 14px;
  margin-right: 0;
}

.review-dialog :deep(.el-dialog__title),
.detail-dialog :deep(.el-dialog__title) {
  font-weight: 600;
  color: #1F2937;
}

.review-dialog :deep(.el-dialog__footer),
.detail-dialog :deep(.el-dialog__footer) {
  border-top: 1px solid #E5E7EB;
  padding-top: 14px;
}

/* ============ Element Plus 主色调覆盖 ============ */
.adoption-list-page :deep(.el-button--primary) {
  --el-button-bg-color: #2563EB;
  --el-button-border-color: #2563EB;
  --el-button-hover-bg-color: #1D4ED8;
  --el-button-hover-border-color: #1D4ED8;
  --el-button-active-bg-color: #1E40AF;
  --el-button-active-border-color: #1E40AF;
}

/* link 类型按钮颜色覆盖 */
.adoption-list-page :deep(.el-button--primary.is-link) {
  --el-button-text-color: #2563EB;
  --el-button-hover-text-color: #1D4ED8;
}

/* 输入框聚焦颜色 */
.adoption-list-page :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2563EB inset;
}

/* 下拉框聚焦颜色 */
.adoption-list-page :deep(.el-select .el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 1px #2563EB inset !important;
}

/* 单选按钮选中色 */
.adoption-list-page :deep(.el-radio__input.is-checked .el-radio__inner) {
  border-color: #2563EB;
  background: #2563EB;
}

.adoption-list-page :deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #2563EB;
}
</style>
