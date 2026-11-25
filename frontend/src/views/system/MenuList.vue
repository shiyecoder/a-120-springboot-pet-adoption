<template>
  <!-- 菜单管理页面 - 管理员端 -->
  <div class="menu-list-page">

    <!-- 数据表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 表头：标题与新增按钮 -->
      <template #header>
        <div class="card-header">
          <span class="header-title">菜单列表</span>
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </template>

      <!-- 菜单树形表格：使用 row-key 和 tree-props 展示层级关系 -->
      <el-table
        :data="tableData"
        stripe
        border
        style="width: 100%"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
      >
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="name" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column prop="sortOrder" label="排序" />

        <!-- 是否可见列：使用 el-tag 区分显示/隐藏状态 -->
        <el-table-column label="是否可见">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '可见' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 操作列：编辑、新增子菜单、删除 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleAdd(row)">新增子菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>

        <!-- 路由路径 -->
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由路径（如 /user）" />
        </el-form-item>

        <!-- 图标名称 -->
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>

        <!-- 上级菜单选择：0 表示根菜单 -->
        <el-form-item label="上级菜单" prop="parentId">
          <el-select
            v-model="form.parentId"
            placeholder="请选择上级菜单"
            style="width: 100%"
          >
            <el-option label="顶级菜单" :value="0" />
            <el-option
              v-for="item in parentMenuOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 排序值 -->
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>

        <!-- 是否可见开关 -->
        <el-form-item label="是否可见">
          <el-switch
            v-model="form.visible"
            :active-value="1"
            :inactive-value="0"
            active-text="可见"
            inactive-text="隐藏"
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
 * MenuList.vue - 菜单管理页面（管理员端）
 * 功能：菜单的增删改查，以树形表格方式展示菜单层级
 * 使用 Element Plus 组件 + Vue3 Composition API
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'

/* ==================== 表格数据 ==================== */

const tableData = ref([])       // 树形表格数据
const loading = ref(false)      // 表格加载状态

/**
 * 加载菜单列表数据
 * 后端返回树形结构数据，直接赋值给表格
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/menu/list')
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

/* ==================== 上级菜单选项 ==================== */

/**
 * 从树形数据中提取所有一级菜单作为上级菜单选项
 * 用于新增/编辑对话框中的"上级菜单"下拉框
 */
const parentMenuOptions = computed(() => {
  return flattenMenus(tableData.value)
})

/**
 * 递归扁平化菜单树，提取所有菜单节点作为可选父菜单
 * @param {Array} menus - 树形菜单数据
 * @returns {Array} 扁平化后的菜单列表
 */
const flattenMenus = (menus) => {
  const result = []
  menus.forEach(item => {
    result.push({ id: item.id, name: item.name })
    if (item.children && item.children.length) {
      result.push(...flattenMenus(item.children))
    }
  })
  return result
}

/* ==================== 新增/编辑对话框 ==================== */

const dialogVisible = ref(false)   // 对话框可见性
const isEdit = ref(false)          // 是否为编辑模式
const submitLoading = ref(false)   // 提交按钮加载状态
const formRef = ref(null)          // 表单引用（用于校验）

// 对话框标题：根据模式动态显示
const dialogTitle = computed(() => {
  return isEdit.value ? '编辑菜单' : '新增菜单'
})

// 表单数据对象
const form = reactive({
  id: null,
  name: '',
  path: '',
  icon: '',
  parentId: 0,
  sortOrder: 0,
  visible: 1
})

// 表单校验规则
const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

/** 重置表单为默认值 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.path = ''
  form.icon = ''
  form.parentId = 0
  form.sortOrder = 0
  form.visible = 1
}

/**
 * 点击新增按钮
 * 如果 parentRow 非空，则预设 parentId 为该行ID（新增子菜单）
 * @param {Object|null} parentRow - 父菜单行数据，null 表示新增顶级菜单
 */
const handleAdd = (parentRow) => {
  resetForm()
  isEdit.value = false
  if (parentRow) {
    form.parentId = parentRow.id
  }
  dialogVisible.value = true
}

/** 点击编辑按钮：用行数据填充表单 */
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    path: row.path,
    icon: row.icon,
    parentId: row.parentId || 0,
    sortOrder: row.sortOrder || 0,
    visible: row.visible ?? 1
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
      await request.put('/api/menu/update', form)
      ElMessage.success('编辑成功')
    } else {
      await request.post('/api/menu/add', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 删除菜单：弹出确认框，确认后调用删除接口 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    '确定要删除该菜单吗？如有子菜单将一并删除，删除后不可恢复。',
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    await request.delete(`/api/menu/${row.id}`)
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
.menu-list-page {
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

/* Element Plus 主题色覆盖 - 统一蓝灰色调 */
:deep(.el-button--primary) {
  --el-button-bg-color: #2563eb;
  --el-button-border-color: #2563eb;
  --el-button-hover-bg-color: #1d4ed8;
  --el-button-hover-border-color: #1d4ed8;
  --el-button-active-bg-color: #1e40af;
  --el-button-active-border-color: #1e40af;
}
</style>
