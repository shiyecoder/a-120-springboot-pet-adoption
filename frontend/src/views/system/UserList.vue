<template>
  <!-- 用户管理页面 - 管理员端 -->
  <div class="user-list-page">

    <!-- 顶部搜索栏：支持按用户名、手机号、状态搜索 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <!-- 用户名搜索 -->
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 手机号搜索 -->
        <el-form-item label="手机号">
          <el-input
            v-model="searchForm.phone"
            placeholder="请输入手机号"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 状态下拉选择：全部/启用/禁用 -->
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部"
            clearable
            style="min-width: 160px; max-width: 220px"
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
      <!-- 表头：标题与新增按钮 -->
      <template #header>
        <div class="card-header">
          <span class="header-title">用户列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增用户
          </el-button>
        </div>
      </template>

      <!-- 用户数据表格，各列自适应宽度 -->
      <el-table :data="tableData" stripe border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />

        <!-- 头像列：使用 el-avatar 组件展示 -->
        <el-table-column label="头像">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar">
              <el-icon :size="18"><User /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />

        <!-- 角色列：根据 roleId 显示中文角色名 -->
        <el-table-column label="角色">
          <template #default="{ row }">
            <el-tag :type="row.roleId === 1 ? 'danger' : 'info'">
              {{ row.roleId === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 状态列：el-switch 组件，切换时即时调用更新接口 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="启用"
              inactive-text="禁用"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>

        <!-- 创建时间列 -->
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

    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <!-- 用户名：编辑模式下禁用 -->
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :disabled="isEdit"
          />
        </el-form-item>

        <!-- 密码：仅新增时显示 -->
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>

        <!-- 昵称 -->
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>

        <!-- 手机号 -->
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>

        <!-- 邮箱 -->
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <!-- 角色选择：管理员/普通用户 -->
        <el-form-item label="角色" prop="roleId">
          <el-select
            v-model="form.roleId"
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option label="管理员" :value="1" />
            <el-option label="普通用户" :value="2" />
          </el-select>
        </el-form-item>

        <!-- 状态开关 -->
        <el-form-item label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>

        <!-- 个人简介 -->
        <el-form-item label="简介" prop="intro">
          <el-input
            v-model="form.intro"
            type="textarea"
            :rows="4"
            placeholder="请输入个人简介"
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
 * UserList.vue - 用户管理页面（管理员端）
 * 功能：用户的增删改查，支持搜索筛选、状态切换、分页浏览
 * 使用 Element Plus 组件 + Vue3 Composition API
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, User } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/date'

/* ==================== 搜索相关 ==================== */

// 搜索表单数据模型
const searchForm = reactive({
  username: '',   // 用户名关键词
  phone: '',      // 手机号关键词
  status: ''      // 状态筛选：1=启用，0=禁用，空=全部
})

/* ==================== 表格与分页 ==================== */

const tableData = ref([])       // 表格数据列表
const loading = ref(false)      // 表格加载状态
const pageNum = ref(1)          // 当前页码
const pageSize = ref(10)        // 每页条数
const total = ref(0)            // 数据总条数

/**
 * 加载用户列表数据
 * 携带搜索条件与分页参数请求后端接口
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/user/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        username: searchForm.username || undefined,
        phone: searchForm.phone || undefined,
        status: searchForm.status !== '' ? searchForm.status : undefined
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
  searchForm.username = ''
  searchForm.phone = ''
  searchForm.status = ''
  pageNum.value = 1
  loadData()
}

/* ==================== 状态切换 ==================== */

/**
 * 用户状态切换回调
 * 当 el-switch 切换时，立即调用后端接口更新用户状态
 * @param {Object} row - 当前行用户数据
 */
const handleStatusChange = async (row) => {
  try {
    await request.put('/api/user/update', {
      id: row.id,
      status: row.status
    })
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch {
    // 请求失败时回滚状态值
    row.status = row.status === 1 ? 0 : 1
  }
}

/* ==================== 新增/编辑对话框 ==================== */

const dialogVisible = ref(false)   // 对话框可见性
const isEdit = ref(false)          // 是否为编辑模式
const submitLoading = ref(false)   // 提交按钮加载状态
const formRef = ref(null)          // 表单引用（用于校验）

// 表单数据对象
const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  roleId: 2,
  status: 1,
  intro: ''
})

// 表单校验规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/** 重置表单为默认值 */
const resetForm = () => {
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.phone = ''
  form.email = ''
  form.roleId = 2
  form.status = 1
  form.intro = ''
}

/** 点击新增按钮：重置表单并打开对话框 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 点击编辑按钮：用行数据填充表单 */
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    username: row.username,
    password: '',
    nickname: row.nickname,
    phone: row.phone,
    email: row.email,
    roleId: row.roleId,
    status: row.status,
    intro: row.intro
  })
  dialogVisible.value = true
}

/** 提交表单：先校验，再根据编辑/新增模式调用不同接口 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      // 编辑模式：调用更新接口
      const { password, ...updateData } = form
      await request.put('/api/user/update', updateData)
      ElMessage.success('编辑成功')
    } else {
      // 新增模式：调用新增接口
      await request.post('/api/user/add', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 删除用户：弹出确认框，确认后调用删除接口 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该用户吗？删除后不可恢复。', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/api/user/${row.id}`)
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
.user-list-page {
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

/* 分页容器：右对齐并留出上方间距 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* Element Plus 主题色覆盖 - 统一蓝灰色调 */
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

:deep(.el-switch.is-checked .el-switch__core) {
  background-color: #2563eb;
  border-color: #2563eb;
}
</style>
