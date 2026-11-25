<template>
  <!-- 角色管理页面 - 管理员端 -->
  <div class="role-list-page">

    <!-- 数据表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 表头：标题与新增按钮 -->
      <template #header>
        <div class="card-header">
          <span class="header-title">角色列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增角色
          </el-button>
        </div>
      </template>

      <!-- 角色数据表格，各列自适应宽度 -->
      <el-table :data="tableData" stripe border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="name" label="角色名" />
        <el-table-column prop="code" label="角色编码" />
        <el-table-column prop="description" label="描述" />

        <!-- 创建时间列 -->
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>

        <!-- 操作列：编辑、分配菜单、删除 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleAssignMenu(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <!-- 角色名称 -->
        <el-form-item label="角色名" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>

        <!-- 角色编码 -->
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色编码（如 admin）" />
        </el-form-item>

        <!-- 角色描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
      </el-form>

      <!-- 对话框底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单"
      width="500px"
      destroy-on-close
    >
      <!-- 菜单树形结构，带复选框 -->
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        :props="treeProps"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :default-expand-all="true"
      />

      <!-- 对话框底部按钮 -->
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMenuSubmit" :loading="menuSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * RoleList.vue - 角色管理页面（管理员端）
 * 功能：角色的增删改查，支持分页浏览和菜单权限分配
 * 使用 Element Plus 组件 + Vue3 Composition API
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/date'

/* ==================== 表格与分页 ==================== */

const tableData = ref([])       // 表格数据列表
const loading = ref(false)      // 表格加载状态
const pageNum = ref(1)          // 当前页码
const pageSize = ref(10)        // 每页条数
const total = ref(0)            // 数据总条数

/**
 * 加载角色列表数据
 * 携带分页参数请求后端接口
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/role/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    // 后端返回的分页数据结构：{ data: { list, total } }
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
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
  name: '',
  code: '',
  description: ''
})

// 表单校验规则
const formRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

/** 重置表单为默认值 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.code = ''
  form.description = ''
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
    name: row.name,
    code: row.code,
    description: row.description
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
      await request.put('/api/role/update', form)
      ElMessage.success('编辑成功')
    } else {
      await request.post('/api/role/add', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 删除角色：弹出确认框，确认后调用删除接口 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该角色吗？删除后不可恢复。', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/api/role/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/* ==================== 菜单分配相关 ==================== */

const menuDialogVisible = ref(false)     // 菜单分配对话框可见性
const menuTreeRef = ref(null)            // 菜单树引用
const menuTreeData = ref([])             // 菜单树形数据（已过滤"菜单管理"）
const checkedMenuIds = ref([])           // 当前角色已勾选的菜单ID列表
const menuSubmitLoading = ref(false)     // 菜单分配提交加载状态
const currentRoleId = ref(null)          // 当前正在分配菜单的角色ID

// el-tree 节点属性映射
const treeProps = {
  label: 'name',
  children: 'children'
}

/**
 * 从菜单树中递归过滤掉"菜单管理"节点
 * @param {Array} menus - 原始菜单树数据
 * @returns {Array} 过滤后的菜单树
 */
const filterMenuTree = (menus) => {
  return menus
    .filter(item => item.name !== '菜单管理')
    .map(item => ({
      ...item,
      children: item.children ? filterMenuTree(item.children) : []
    }))
}

/**
 * 点击"分配菜单"按钮
 * 1. 获取完整菜单树并过滤掉"菜单管理"
 * 2. 获取当前角色已分配的菜单ID列表
 * 3. 打开分配对话框
 * @param {Object} row - 当前行角色数据
 */
const handleAssignMenu = async (row) => {
  currentRoleId.value = row.id
  try {
    // 并行请求菜单树和角色已有菜单
    const [menuRes, roleMenuRes] = await Promise.all([
      request.get('/api/menu/list'),
      request.get(`/api/roleMenu/${row.id}`)
    ])

    // 过滤掉"菜单管理"项，防止普通角色看到此敏感菜单
    menuTreeData.value = filterMenuTree(menuRes.data || [])

    // 设置当前角色已勾选的菜单ID
    checkedMenuIds.value = roleMenuRes.data || []

    menuDialogVisible.value = true
  } catch {
    ElMessage.error('获取菜单数据失败')
  }
}

/**
 * 提交菜单分配
 * 收集树形组件中所有勾选和半勾选的节点ID，调用后端保存接口
 */
const handleMenuSubmit = async () => {
  if (!menuTreeRef.value) return
  menuSubmitLoading.value = true
  try {
    // 获取所有被勾选的叶子节点ID + 半勾选的父节点ID
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]

    await request.post(`/api/roleMenu/assign?roleId=${currentRoleId.value}`, menuIds)
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } finally {
    menuSubmitLoading.value = false
  }
}

/* ==================== 初始化 ==================== */

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面整体布局 */
.role-list-page {
  padding: 16px;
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
</style>
