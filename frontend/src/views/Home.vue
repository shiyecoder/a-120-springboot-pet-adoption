<template>
  <!-- 首页仪表盘 - 宠物领养管理系统数据概览 -->
  <div class="dashboard">

    <!-- ==================== 第一行：统计卡片 ==================== -->
    <el-row :gutter="16" class="row-cards">
      <!-- 宠物总数卡片 -->
      <el-col :span="6">
        <div class="stat-card" style="--card-color: #2563EB">
          <div class="stat-info">
            <div class="number">{{ petStats.total || 0 }}</div>
            <div class="label">宠物总数</div>
          </div>
          <div class="stat-icon" style="color: #2563EB">
            <el-icon :size="36"><svg viewBox="0 0 1024 1024" width="36" height="36"><path fill="currentColor" d="M512 128c-60 0-108 48-108 108s48 108 108 108 108-48 108-108-48-108-108-108zm-256 96c-48 0-88 40-88 88s40 88 88 88 88-40 88-88-40-88-88-88zm512 0c-48 0-88 40-88 88s40 88 88 88 88-40 88-88-40-88-88-88zM512 408c-132 0-240 108-240 240 0 100 60 184 148 220v28c0 36 28 64 64 64h56c36 0 64-28 64-64v-28c88-36 148-120 148-220 0-132-108-240-240-240z"/></svg></el-icon>
          </div>
        </div>
      </el-col>
      <!-- 领养申请总数卡片 -->
      <el-col :span="6">
        <div class="stat-card" style="--card-color: #10B981">
          <div class="stat-info">
            <div class="number">{{ adoptionStats.total || 0 }}</div>
            <div class="label">领养申请总数</div>
          </div>
          <div class="stat-icon" style="color: #10B981">
            <el-icon :size="36"><svg viewBox="0 0 1024 1024" width="36" height="36"><path fill="currentColor" d="M864 144H160c-44 0-80 36-80 80v480c0 44 36 80 80 80h704c44 0 80-36 80-80V224c0-44-36-80-80-80zM512 640H288v-64h224v64zm224-160H288v-64h448v64z"/></svg></el-icon>
          </div>
        </div>
      </el-col>
      <!-- 待审核数量卡片 -->
      <el-col :span="6">
        <div class="stat-card" style="--card-color: #3B82F6">
          <div class="stat-info">
            <div class="number">{{ adoptionStats.pending || 0 }}</div>
            <div class="label">待审核申请</div>
          </div>
          <div class="stat-icon" style="color: #3B82F6">
            <el-icon :size="36"><svg viewBox="0 0 1024 1024" width="36" height="36"><path fill="currentColor" d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372zm176-432H536V228c0-13.3-10.7-24-24-24s-24 10.7-24 24v248c0 13.3 10.7 24 24 24h176c13.3 0 24-10.7 24-24s-10.7-24-24-24z"/></svg></el-icon>
          </div>
        </div>
      </el-col>
      <!-- 用户总数卡片 -->
      <el-col :span="6">
        <div class="stat-card" style="--card-color: #06B6D4">
          <div class="stat-info">
            <div class="number">{{ userTotal || 0 }}</div>
            <div class="label">注册用户数</div>
          </div>
          <div class="stat-icon" style="color: #06B6D4">
            <el-icon :size="36"><svg viewBox="0 0 1024 1024" width="36" height="36"><path fill="currentColor" d="M512 512c-106 0-192-86-192-192S406 128 512 128s192 86 192 192-86 192-192 192zm0 64c128.2 0 384 64.2 384 192v64c0 35.3-28.7 64-64 64H192c-35.3 0-64-28.7-64-64v-64c0-127.8 255.8-192 384-192z"/></svg></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第二行：饼图 + 柱状图 ==================== -->
    <el-row :gutter="16" class="row-charts">
      <!-- 宠物类别分布 - 饼图 -->
      <el-col :span="12">
        <div class="chart-card">
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <!-- 领养状态统计 - 柱状图 -->
      <el-col :span="12">
        <div class="chart-card">
          <div ref="adoptStatusChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 第三行：热门品种 + 健康状况 ==================== -->
    <el-row :gutter="16" class="row-charts">
      <!-- 热门品种排行 - 横向柱状图 -->
      <el-col :span="12">
        <div class="chart-card">
          <div ref="breedRankChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <!-- 宠物健康状况分布 - 饼图 -->
      <el-col :span="12">
        <div class="chart-card">
          <div ref="healthChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

  </div>
</template>

<script setup>
/**
 * 首页仪表盘组件
 *
 * 功能说明：
 * 1. 顶部展示4个统计卡片（宠物总数、领养申请、待审核、用户数）
 * 2. 中间展示2个图表（类别分布饼图、领养状态柱状图）
 * 3. 底部展示热门品种排行横向柱状图 + 健康状况饼图
 */
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

// ======================== 响应式数据 ========================

/** 宠物统计数据 */
const petStats = ref({})
/** 领养统计数据 */
const adoptionStats = ref({})
/** 用户总数 */
const userTotal = ref(0)

// ======================== 图表 DOM 引用 ========================

/** 宠物类别分布饼图 */
const categoryChartRef = ref(null)
/** 领养状态柱状图 */
const adoptStatusChartRef = ref(null)
/** 宠物健康状况饼图 */
const healthChartRef = ref(null)
/** 热门品种排行横向柱状图 */
const breedRankChartRef = ref(null)

/** 保存所有图表实例，用于窗口缩放和销毁 */
const chartInstances = []

// ======================== 统一色板（禁用紫色和橙色） ========================

const CHART_COLORS = ['#2563EB', '#10B981', '#3B82F6', '#06B6D4', '#14B8A6', '#6366F1', '#EC4899']

// ======================== 数据加载 ========================

/**
 * 并行请求后端统计接口，获取仪表盘所需的全部数据
 */
const loadData = async () => {
  try {
    // 同时请求三个接口，提升加载速度
    const [petRes, adoptionRes, userRes] = await Promise.all([
      request.get('/api/pet/statistics'),
      request.get('/api/adoption/statistics'),
      request.get('/api/user/list', { params: { pageNum: 1, pageSize: 1 } })
    ])

    // 赋值统计数据
    petStats.value = petRes.data || {}
    adoptionStats.value = adoptionRes.data || {}
    userTotal.value = userRes.data?.total || 0

    // 数据加载完成后，在下一帧渲染图表
    await nextTick()
    initAllCharts()
  } catch (err) {
    console.error('仪表盘数据加载失败:', err)
  }
}

// ======================== 图表初始化 ========================

/** 初始化全部图表 */
const initAllCharts = () => {
  initCategoryChart()
  initAdoptStatusChart()
  initHealthChart()
  initBreedRankChart()
}

/**
 * 通用：创建 ECharts 实例并缓存，自动监听窗口缩放
 * @param {HTMLElement} dom - 图表容器 DOM
 * @returns {echarts.ECharts} 图表实例
 */
const createChart = (dom) => {
  const instance = echarts.init(dom)
  chartInstances.push(instance)
  return instance
}

// -------------------- 1. 宠物类别分布饼图 --------------------

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  const chart = createChart(categoryChartRef.value)

  // 将后端返回的分类统计数据转换为饼图所需格式
  const categoryData = (petStats.value.categoryStats || []).map(item => ({
    name: item.name || item.category,
    value: item.count || item.value
  }))

  chart.setOption({
    title: {
      text: '宠物类别分布',
      left: 'center',
      top: 10,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1F2937' }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 6,
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 12, color: '#6B7280' }
    },
    color: CHART_COLORS,
    series: [{
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, fontSize: 12, color: '#374151' },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' }
      },
      data: categoryData.length > 0 ? categoryData : [
        { name: '猫', value: 42 },
        { name: '狗', value: 58 },
        { name: '兔子', value: 15 },
        { name: '鸟类', value: 10 },
        { name: '其他', value: 8 }
      ]
    }]
  })
}

// -------------------- 2. 领养状态统计柱状图 --------------------

const initAdoptStatusChart = () => {
  if (!adoptStatusChartRef.value) return
  const chart = createChart(adoptStatusChartRef.value)

  const stats = adoptionStats.value
  const statusNames = ['待审核', '已通过', '已拒绝']
  const statusValues = [
    stats.pending || 0,
    stats.approved || 0,
    stats.rejected || 0
  ]

  chart.setOption({
    title: {
      text: '领养状态统计',
      left: 'center',
      top: 10,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1F2937' }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: 50, right: 30, top: 50, bottom: 30 },
    xAxis: {
      type: 'category',
      data: statusNames,
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisLabel: { color: '#6B7280', fontSize: 12 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#9CA3AF', fontSize: 11 },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    series: [{
      type: 'bar',
      barWidth: 40,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: (params) => ['#3B82F6', '#10B981', '#6366F1'][params.dataIndex]
      },
      data: statusValues,
      label: {
        show: true,
        position: 'top',
        fontSize: 13,
        fontWeight: 600,
        color: '#374151'
      }
    }]
  })
}

// -------------------- 3. 宠物健康状况分布饼图 --------------------

const initHealthChart = () => {
  if (!healthChartRef.value) return
  const chart = createChart(healthChartRef.value)

  const healthData = (petStats.value.healthStats || []).map(item => ({
    name: item.name || item.healthStatus,
    value: item.count || item.value
  }))

  chart.setOption({
    title: {
      text: '宠物健康状况分布',
      left: 'center',
      top: 10,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1F2937' }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 6,
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 12, color: '#6B7280' }
    },
    color: ['#10B981', '#3B82F6', '#06B6D4', '#14B8A6', '#6366F1'],
    series: [{
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, fontSize: 12, color: '#374151' },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' }
      },
      data: healthData.length > 0 ? healthData : [
        { name: '健康', value: 65 },
        { name: '亚健康', value: 20 },
        { name: '需治疗', value: 10 },
        { name: '康复中', value: 5 }
      ]
    }]
  })
}

// -------------------- 4. 热门品种排行横向柱状图 --------------------

const initBreedRankChart = () => {
  if (!breedRankChartRef.value) return
  const chart = createChart(breedRankChartRef.value)

  // 品种统计数据，取前8名展示
  const breedData = (petStats.value.breedStats || [])
    .map(item => ({ name: item.name || item.breed, value: item.count || item.value }))
    .sort((a, b) => a.value - b.value)
    .slice(-8)

  const defaultBreeds = ['布偶猫', '柯基', '金毛', '英短', '泰迪', '哈士奇', '美短', '拉布拉多']
  const defaultValues = [8, 12, 15, 18, 22, 25, 30, 35]

  const names = breedData.length > 0 ? breedData.map(d => d.name) : defaultBreeds
  const values = breedData.length > 0 ? breedData.map(d => d.value) : defaultValues

  chart.setOption({
    title: {
      text: '热门品种排行',
      left: 'center',
      top: 10,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1F2937' }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: 90, right: 50, top: 45, bottom: 16 },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#9CA3AF', fontSize: 11 },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    yAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisLabel: { color: '#374151', fontSize: 12 },
      axisTick: { show: false }
    },
    series: [{
      type: 'bar',
      barWidth: 18,
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#2563EB' },
          { offset: 1, color: '#06B6D4' }
        ])
      },
      label: {
        show: true,
        position: 'right',
        fontSize: 12,
        fontWeight: 600,
        color: '#374151'
      },
      data: values
    }]
  })
}

// ======================== 窗口缩放自适应 ========================

const handleResize = () => {
  chartInstances.forEach(chart => {
    if (chart && !chart.isDisposed()) {
      chart.resize()
    }
  })
}

// ======================== 生命周期 ========================

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => {
    if (chart && !chart.isDisposed()) {
      chart.dispose()
    }
  })
})
</script>

<style scoped>
/* ============ 仪表盘整体布局 ============ */
.dashboard {
  padding: 16px;
  background: #F3F4F6;
  min-height: 100%;
  box-sizing: border-box;
}

/* ============ 统计卡片行 ============ */
.row-cards {
  margin-bottom: 12px;
}

/* 统计卡片样式 */
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 18px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-left: 4px solid var(--card-color);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.2s ease;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-card .number {
  font-size: 28px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1.2;
}

.stat-card .label {
  font-size: 14px;
  color: #6B7280;
  margin-top: 4px;
}

.stat-icon {
  opacity: 0.85;
}

/* ============ 图表行通用样式 ============ */
.row-charts {
  margin-bottom: 12px;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 6px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

/* 图表容器高度统一为 280px */
.chart-container {
  width: 100%;
  height: 268px;
}
</style>
