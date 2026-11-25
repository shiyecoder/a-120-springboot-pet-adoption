<template>
  <!-- 评论管理页面：管理员查看所有评论并可删除不当评论 -->
  <div class="comment-page">
    <!-- 搜索区域：按目标类型筛选 -->
    <div class="search-bar">
      <el-select
        v-model="searchParams.targetType"
        placeholder="请选择目标类型"
        clearable
        style="min-width: 160px; max-width: 220px;"
      >
        <el-option label="全部" value="" />
        <el-option label="动态" value="dynamic" />
        <el-option label="文章" value="article" />
      </el-select>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </div>

    <!-- 评论列表表格 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      stripe
      border
      style="width: 100%;"
    >
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="content" label="评论内容" align="center" show-overflow-tooltip />
      <el-table-column prop="username" label="评论人" align="center" />
      <!-- 目标类型列：使用标签区分动态和文章 -->
      <el-table-column label="目标类型" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.targetType === 'dynamic' ? 'primary' : 'success'">
            {{ scope.row.targetType === 'dynamic' ? '动态' : '文章' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="评论时间" align="center" show-overflow-tooltip />
      <!-- 操作列：管理员仅可删除评论 -->
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="danger" link @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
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
  </div>
</template>

<script setup>
/**
 * 评论管理页面
 * 功能：评论列表展示、按目标类型筛选、删除评论
 * 说明：管理员专用页面，仅提供查看和删除功能，不支持新增/编辑
 * 接口：/api/comment/selectPage（分页查询）、/api/comment/delete/{id}（删除）
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '../../utils/request'

/* ==================== 表格数据与分页 ==================== */
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

/* ==================== 搜索参数 ==================== */
const searchParams = reactive({
  targetType: ''   // 目标类型筛选：dynamic(动态) / article(文章)
})

/**
 * 加载评论列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/comment/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        targetType: searchParams.targetType || undefined
      }
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

/**
 * 搜索：重置分页后加载数据
 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  searchParams.targetType = ''
  handleSearch()
}

/**
 * 删除评论：二次确认后调用删除接口
 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/api/comment/${id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面容器 */
.comment-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

/* 搜索栏 */
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

:deep(.el-table th) {
  background-color: #e8ecf1 !important;
  color: #2c3e50;
  font-weight: 600;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding: 12px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

:deep(.el-button--primary) {
  --el-button-bg-color: #2563EB;
  --el-button-border-color: #2563EB;
  --el-button-hover-bg-color: #3b82f6;
  --el-button-hover-border-color: #3b82f6;
}
</style>
