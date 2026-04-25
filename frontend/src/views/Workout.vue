<template>
  <div class="workout-page">
    <div class="container">
      <div class="page-header flex-between">
        <div>
          <h1 class="page-title">运动记录</h1>
          <p class="page-desc">记录您的每一次运动，追踪健身进度</p>
        </div>
        <el-button type="primary" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>
          添加记录
        </el-button>
      </div>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon gradient-bg">
            <el-icon><Fire /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ totalCalories }}</div>
            <div class="stat-label">总消耗卡路里</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon gradient-bg-success">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ totalDuration }}</div>
            <div class="stat-label">总运动时长(分钟)</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon gradient-bg-secondary">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ totalRecords }}</div>
            <div class="stat-label">运动记录数</div>
          </div>
        </div>
      </div>

      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">运动趋势</h3>
          <el-select v-model="chartDays" @change="fetchRecords">
            <el-option label="最近7天" :value="7" />
            <el-option label="最近15天" :value="15" />
            <el-option label="最近30天" :value="30" />
          </el-select>
        </div>
        <div class="card-body">
          <div ref="chartRef" class="chart-container"></div>
        </div>
      </div>

      <div class="records-card">
        <div class="card-header">
          <h3 class="card-title">运动记录列表</h3>
        </div>
        <div class="card-body">
          <el-table :data="records" style="width: 100%" v-loading="loading">
            <el-table-column prop="recordDate" label="日期" width="120" />
            <el-table-column prop="name" label="运动名称" />
            <el-table-column prop="category" label="分类" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="时长(分钟)" width="100" />
            <el-table-column prop="calories" label="消耗卡路里" width="120">
              <template #default="{ row }">
                <span class="calories-text">{{ row.calories }} kcal</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="editRecord(row)">编辑</el-button>
                <el-button type="danger" link @click="deleteRecord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper" v-if="total > 0">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="total"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchRecords"
              @current-change="fetchRecords"
            />
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="showAddDialog"
      :title="isEdit ? '编辑运动记录' : '添加运动记录'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="recordForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="运动预设">
          <el-select
            v-model="selectedPreset"
            placeholder="选择预设（可选）"
            style="width: 100%"
            @change="onPresetChange"
            clearable
          >
            <el-option-group v-for="cat in presetCategories" :key="cat" :label="cat">
              <el-option
                v-for="preset in getPresetsByCategory(cat)"
                :key="preset.id"
                :label="preset.name"
                :value="preset.id"
              />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="运动名称" prop="name">
          <el-input v-model="recordForm.name" placeholder="请输入运动名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="recordForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="有氧训练" value="有氧训练" />
            <el-option label="力量训练" value="力量训练" />
            <el-option label="拉伸放松" value="拉伸放松" />
          </el-select>
        </el-form-item>
        <el-form-item label="时长(分钟)" prop="duration">
          <el-input-number v-model="recordForm.duration" :min="1" :max="480" style="width: 100%" />
        </el-form-item>
        <el-form-item label="卡路里">
          <el-input-number v-model="recordForm.calories" :min="0" :precision="2" style="width: 100%" />
          <div class="form-tip">根据时长和运动类型估算</div>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="recordForm.recordDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="recordForm.notes" type="textarea" placeholder="输入备注（可选）" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRecord">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWorkoutPresets, getWorkoutCategories } from '@/api/preset'
import { 
  getWorkoutRecords, 
  getRecentWorkoutRecords,
  addWorkoutRecord, 
  updateWorkoutRecord,
  deleteWorkoutRecord as deleteRecordApi
} from '@/api/record'
import * as echarts from 'echarts'

const chartRef = ref(null)
let chartInstance = null

const showAddDialog = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const editingId = ref(null)
const selectedPreset = ref(null)

const records = ref([])
const workoutPresets = ref([])
const presetCategories = ref([])
const loading = ref(false)
const saving = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const chartDays = ref(7)
const chartData = ref([])

const recordForm = ref({
  name: '',
  category: '',
  duration: 30,
  calories: 0,
  recordDate: new Date().toISOString().split('T')[0],
  notes: ''
})

const rules = {
  name: [{ required: true, message: '请输入运动名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  duration: [{ required: true, message: '请输入运动时长', trigger: 'blur' }]
}

const totalCalories = computed(() => {
  return records.value.reduce((sum, item) => sum + (item.calories || 0), 0).toFixed(0)
})

const totalDuration = computed(() => {
  return records.value.reduce((sum, item) => sum + (item.duration || 0), 0)
})

const totalRecords = computed(() => {
  return total.value
})

const getPresetsByCategory = (category) => {
  return workoutPresets.value.filter(p => p.category === category)
}

onMounted(() => {
  fetchPresets()
  fetchRecords()
  fetchChartData()
})

async function fetchPresets() {
  try {
    const [presetsRes, categoriesRes] = await Promise.all([
      getWorkoutPresets(),
      getWorkoutCategories()
    ])
    workoutPresets.value = presetsRes.data || []
    presetCategories.value = categoriesRes.data || []
  } catch (error) {
    console.error('获取运动预设失败:', error)
  }
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await getWorkoutRecords({
      page: currentPage.value,
      size: pageSize.value
    })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取运动记录失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchChartData() {
  try {
    const res = await getRecentWorkoutRecords(chartDays.value)
    chartData.value = res.data || []
    nextTick(() => {
      initChart()
    })
  } catch (error) {
    console.error('获取图表数据失败:', error)
  }
}

function onPresetChange(presetId) {
  const preset = workoutPresets.value.find(p => p.id === presetId)
  if (preset) {
    recordForm.value.name = preset.name
    recordForm.value.category = preset.category
    recordForm.value.duration = preset.duration
    if (preset.caloriesPerMinute) {
      recordForm.value.calories = (preset.duration * preset.caloriesPerMinute).toFixed(2)
    }
  }
}

function editRecord(row) {
  isEdit.value = true
  editingId.value = row.id
  recordForm.value = {
    name: row.name,
    category: row.category,
    duration: row.duration,
    calories: row.calories,
    recordDate: row.recordDate,
    notes: row.notes || ''
  }
  selectedPreset.value = null
  showAddDialog.value = true
}

async function deleteRecord(row) {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRecordApi(row.id)
    ElMessage.success('删除成功')
    fetchRecords()
  } catch {
    // 取消删除
  }
}

async function saveRecord() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (isEdit.value) {
      await updateWorkoutRecord(editingId.value, recordForm.value)
      ElMessage.success('更新成功')
    } else {
      await addWorkoutRecord(recordForm.value)
      ElMessage.success('添加成功')
    }
    showAddDialog.value = false
    resetForm()
    fetchRecords()
    fetchChartData()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

function resetForm() {
  isEdit.value = false
  editingId.value = null
  selectedPreset.value = null
  recordForm.value = {
    name: '',
    category: '',
    duration: 30,
    calories: 0,
    recordDate: new Date().toISOString().split('T')[0],
    notes: ''
  }
}

function initChart() {
  if (!chartRef.value) return
  
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  chartInstance = echarts.init(chartRef.value)
  
  const dateMap = {}
  chartData.value.forEach(item => {
    const date = item.recordDate
    if (!dateMap[date]) {
      dateMap[date] = { calories: 0, duration: 0 }
    }
    dateMap[date].calories += item.calories || 0
    dateMap[date].duration += item.duration || 0
  })
  
  const dates = Object.keys(dateMap).sort()
  const calories = dates.map(d => dateMap[d].calories)
  const durations = dates.map(d => dateMap[d].duration)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#667eea',
      textStyle: {
        color: '#333'
      }
    },
    legend: {
      data: ['消耗卡路里', '运动时长(分钟)'],
      textStyle: {
        color: 'var(--text-color-secondary)'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        color: 'var(--text-color-secondary)'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '卡路里',
        axisLabel: {
          color: 'var(--text-color-secondary)'
        }
      },
      {
        type: 'value',
        name: '时长(分钟)',
        axisLabel: {
          color: 'var(--text-color-secondary)'
        }
      }
    ],
    series: [
      {
        name: '消耗卡路里',
        type: 'bar',
        barWidth: '40%',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        },
        data: calories
      },
      {
        name: '运动时长(分钟)',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 3,
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [
              { offset: 0, color: '#11998e' },
              { offset: 1, color: '#38ef7d' }
            ]
          }
        },
        data: durations
      }
    ]
  }
  
  chartInstance.setOption(option)
  
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
}
</script>

<style lang="scss" scoped>
.workout-page {
  background-color: var(--bg-color);
  min-height: calc(100vh - 128px);
  padding-bottom: 40px;
  transition: var(--transition);
}

.page-header {
  padding: 40px 0;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-color);
  margin-bottom: 12px;
}

.page-desc {
  font-size: 16px;
  color: var(--text-color-secondary);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: var(--transition);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .el-icon {
    font-size: 28px;
    color: white;
  }
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-color);
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: var(--text-color-secondary);
  margin-top: 6px;
}

.chart-card,
.records-card {
  background: var(--card-bg);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  margin-bottom: 24px;
  transition: var(--transition);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0;
}

.card-body {
  padding: 24px;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.calories-text {
  color: #f56c6c;
  font-weight: 600;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.form-tip {
  font-size: 12px;
  color: var(--text-color-placeholder);
  margin-top: 4px;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-row-hover-bg-color: rgba(102, 126, 234, 0.05);
  --el-table-text-color: var(--text-color);
  --el-table-header-text-color: var(--text-color-secondary);
  --el-table-border-color: var(--border-color);
}

:deep(.el-pagination) {
  .btn-prev,
  .btn-next {
    background: var(--bg-color);
    border-color: var(--border-color);
  }
  
  .el-pager li {
    background: var(--bg-color);
    color: var(--text-color-secondary);
    
    &.active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }
  }
}

@media (max-width: 900px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
