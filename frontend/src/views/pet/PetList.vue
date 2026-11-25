<template>
  <!-- 宠物管理页面 - 管理员端 -->
  <div class="pet-list-page">

    <!-- 顶部搜索栏：支持按名称、品种、类别、领养状态搜索 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <!-- 宠物名称搜索 -->
        <el-form-item label="名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入宠物名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 品种搜索 -->
        <el-form-item label="品种">
          <el-input
            v-model="searchForm.breed"
            placeholder="请输入品种"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 类别下拉选择：猫/狗/兔/其他 -->
        <el-form-item label="类别">
          <el-select
            v-model="searchForm.category"
            placeholder="请选择类别"
            clearable
            style="min-width: 160px; max-width: 220px"
          >
            <el-option label="猫" value="猫" />
            <el-option label="狗" value="狗" />
            <el-option label="兔" value="兔" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <!-- 领养状态下拉选择 -->
        <el-form-item label="领养状态">
          <el-select
            v-model="searchForm.adoptStatus"
            placeholder="请选择状态"
            clearable
            style="min-width: 160px; max-width: 220px"
          >
            <el-option label="待领养" :value="0" />
            <el-option label="审核中" :value="1" />
            <el-option label="已领养" :value="2" />
          </el-select>
        </el-form-item>

        <!-- 搜索与重置按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 新增宠物按钮 -->
      <template #header>
        <div class="card-header">
          <span class="header-title">宠物列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增宠物
          </el-button>
        </div>
      </template>

      <!-- 宠物数据表格，各列自适应宽度 -->
      <el-table :data="tableData" stripe border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <!-- 照片列：展示缩略图，无图片时显示占位图 -->
        <el-table-column label="照片">
          <template #default="{ row }">
            <el-image
              v-if="row.photo"
              :src="row.photo"
              :preview-src-list="[row.photo]"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            />
            <div v-else class="photo-placeholder">
              <el-icon :size="24"><Picture /></el-icon>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="breed" label="品种" />
        <el-table-column prop="category" label="类别" />
        <el-table-column prop="age" label="年龄(月)" />
        <!-- 性别列：后端返回 公/母 -->
        <el-table-column label="性别">
          <template #default="{ row }">
            {{ row.gender || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="healthStatus" label="健康状况" />
        <!-- 领养状态标签：不同状态显示不同颜色 -->
        <el-table-column label="领养状态">
          <template #default="{ row }">
            <el-tag :type="adoptStatusTag(row.adoptStatus)">
              {{ adoptStatusText(row.adoptStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列：使用全局时间格式化工具 -->
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <!-- 操作列：编辑与删除 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑宠物对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑宠物' : '新增宠物'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <!-- 宠物名称 -->
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入宠物名称" />
        </el-form-item>

        <!-- 品种 -->
        <el-form-item label="品种" prop="breed">
          <el-input v-model="form.breed" placeholder="请输入品种" />
        </el-form-item>

        <!-- 类别选择 -->
        <el-form-item label="类别" prop="category">
          <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%">
            <el-option label="猫" value="猫" />
            <el-option label="狗" value="狗" />
            <el-option label="兔" value="兔" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <!-- 年龄（月） -->
        <el-form-item label="年龄(月)" prop="age">
          <el-input-number v-model="form.age" :min="0" :max="360" />
        </el-form-item>

        <!-- 性别单选 -->
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">公</el-radio>
            <el-radio :value="1">母</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 健康状况 -->
        <el-form-item label="健康状况" prop="healthStatus">
          <el-input v-model="form.healthStatus" placeholder="请输入健康状况" />
        </el-form-item>

        <!-- 照片上传：上传成功后设置photo字段为返回的URL -->
        <el-form-item label="照片" prop="photo">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            accept="image/*"
          >
            <img v-if="form.photo" :src="form.photo" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <!-- 宠物描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入宠物描述信息"
          />
        </el-form-item>
      </el-form>

      <!-- 对话框底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * PetList.vue - 宠物管理页面（管理员端）
 * 功能：宠物的增删改查，支持搜索筛选、分页浏览
 * 使用 Element Plus 组件 + Vue3 Composition API
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Picture } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/date'

/* ==================== 搜索相关 ==================== */

// 搜索表单数据
const searchForm = reactive({
  name: '',
  breed: '',
  category: '',
  adoptStatus: ''
})

/* ==================== 表格与分页 ==================== */

const tableData = ref([])       // 表格数据列表
const loading = ref(false)      // 表格加载状态
const pageNum = ref(1)          // 当前页码
const pageSize = ref(10)        // 每页条数
const total = ref(0)            // 数据总条数

/**
 * 加载宠物列表数据
 * 携带搜索条件与分页参数请求后端接口
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/pet/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        name: searchForm.name || undefined,
        breed: searchForm.breed || undefined,
        category: searchForm.category || undefined,
        adoptStatus: searchForm.adoptStatus !== '' ? searchForm.adoptStatus : undefined
      }
    })
    // 后端返回的分页数据结构：{ data: { list, total } }
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

/** 搜索按钮点击：重置到第一页并加载数据 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/** 重置搜索条件并刷新列表 */
const handleReset = () => {
  searchForm.name = ''
  searchForm.breed = ''
  searchForm.category = ''
  searchForm.adoptStatus = ''
  pageNum.value = 1
  loadData()
}

/* ==================== 领养状态映射 ==================== */

/** 根据领养状态值返回 el-tag 类型（颜色） */
const adoptStatusTag = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

/** 根据领养状态值返回中文文本 */
const adoptStatusText = (status) => {
  const map = { 0: '待领养', 1: '审核中', 2: '已领养' }
  return map[status] || '未知'
}

/* ==================== 新增/编辑对话框 ==================== */

const dialogVisible = ref(false)   // 对话框可见性
const isEdit = ref(false)          // 是否为编辑模式
const submitLoading = ref(false)   // 提交按钮加载状态
const formRef = ref(null)          // 表单引用（用于校验）

// 表单数据对象
const form = reactive({
  id: null,
  name: '',
  breed: '',
  category: '',
  age: 0,
  gender: 0,
  healthStatus: '',
  photo: '',
  description: ''
})

// 表单校验规则
const formRules = {
  name: [{ required: true, message: '请输入宠物名称', trigger: 'blur' }],
  breed: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

/** 重置表单为默认值 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.breed = ''
  form.category = ''
  form.age = 0
  form.gender = 0
  form.healthStatus = ''
  form.photo = ''
  form.description = ''
}

/** 点击新增按钮：重置表单并打开对话框 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 点击编辑按钮：用行数据填充表单（性别 公/母 转为 0/1） */
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    breed: row.breed,
    category: row.category,
    age: row.age,
    gender: row.gender === '公' ? 0 : 1,
    healthStatus: row.healthStatus,
    photo: row.photo,
    description: row.description
  })
  dialogVisible.value = true
}

/**
 * 图片上传成功回调
 * 后端返回 Result 对象，data 字段为图片URL字符串（如 /uploads/xxx.jpg）
 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.photo = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

/** 提交表单：先校验，再根据编辑/新增模式调用不同接口（性别 0/1 转为 公/母） */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const data = { ...form, gender: form.gender === 0 ? '公' : '母' }
    if (isEdit.value) {
      await request.put('/api/pet/update', data)
      ElMessage.success('编辑成功')
    } else {
      await request.post('/api/pet/add', data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 删除宠物：弹出确认框，确认后调用删除接口 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该宠物信息吗？删除后不可恢复。', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/api/pet/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/* ==================== 初始化 ==================== */

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面整体布局 */
.pet-list-page {
  padding: 16px;
}

/* 搜索卡片与表格卡片间距 */
.search-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.table-card {
  border-radius: 8px;
}

/* 卡片头部布局：标题左侧，按钮右侧 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

/* 照片占位图样式 */
.photo-placeholder {
  width: 60px;
  height: 60px;
  background: #f1f5f9;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

/* 分页容器：右对齐并留出上方间距 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 上传预览图样式 */
.upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
}

/* 上传图标占位样式 */
.upload-icon {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #cbd5e1;
  border-radius: 6px;
  font-size: 28px;
  color: #94a3b8;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-icon:hover {
  border-color: #2563eb;
  color: #2563eb;
}

/* Element Plus 主题色覆盖 */
:deep(.el-button--primary) {
  --el-button-bg-color: #2563eb;
  --el-button-border-color: #2563eb;
  --el-button-hover-bg-color: #1d4ed8;
  --el-button-hover-border-color: #1d4ed8;
  --el-button-active-bg-color: #1e40af;
  --el-button-active-border-color: #1e40af;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2563eb;
}
</style>
