<template>
  <div class="profile-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">个人中心</h1>
        <p class="page-desc">管理您的个人信息和身体数据</p>
      </div>

      <div class="profile-grid">
        <div class="profile-card">
          <div class="card-header">
            <h3 class="card-title">基本信息</h3>
          </div>
          <div class="card-body">
            <div class="avatar-section text-center mb-4">
              <el-avatar :size="80" class="user-avatar">
                {{ userStore.userInfo?.nickname?.[0] || userStore.userInfo?.username?.[0] }}
              </el-avatar>
              <h4 class="user-name mt-2">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h4>
              <p class="user-email text-secondary">@{{ userStore.userInfo?.username }}</p>
            </div>
            
            <el-divider />
            
            <el-form :model="profileForm" label-position="top">
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="saveProfile">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <div class="bmi-card">
          <div class="card-header">
            <h3 class="card-title">BMI 指数</h3>
            <el-tag :type="bmiStatus.type" size="large" v-if="latestRecord">
              {{ bmiStatus.text }}
            </el-tag>
          </div>
          <div class="card-body">
            <div class="bmi-display" v-if="latestRecord">
              <div class="bmi-value gradient-text">{{ latestRecord.bmi }}</div>
              <div class="bmi-range">
                正常范围: 18.5 - 23.9
              </div>
            </div>
            <div v-else class="empty-bmi">
              <el-empty description="暂无BMI数据" />
            </div>

            <el-divider />

            <div class="quick-record">
              <h4 class="section-subtitle">快速记录</h4>
              <el-form :model="recordForm" inline>
                <el-form-item label="身高 (cm)">
                  <el-input-number 
                    v-model="recordForm.height" 
                    :min="100" 
                    :max="250" 
                    :step="0.1"
                  />
                </el-form-item>
                <el-form-item label="体重 (kg)">
                  <el-input-number 
                    v-model="recordForm.weight" 
                    :min="30" 
                    :max="200" 
                    :step="0.1"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="recording" @click="handleAddBodyRecord">
                    记录
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </div>

        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">体重趋势</h3>
            <el-select v-model="chartDays" @change="fetchBodyRecords">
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
            <h3 class="card-title">身体记录</h3>
          </div>
          <div class="card-body">
            <el-table :data="bodyRecords" style="width: 100%">
              <el-table-column prop="recordDate" label="日期" width="120" />
              <el-table-column prop="height" label="身高(cm)" width="100" />
              <el-table-column prop="weight" label="体重(kg)" width="100" />
              <el-table-column prop="bmi" label="BMI">
                <template #default="{ row }">
                  <el-tag :type="getBmiTagType(row.bmi)">{{ row.bmi }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUser } from '@/api/auth'
import { 
  addBodyRecord as apiAddBodyRecord, 
  getRecentBodyRecords, 
  getLatestBodyRecord 
} from '@/api/record'
import * as echarts from 'echarts'

const userStore = useUserStore()

const chartRef = ref(null)
let chartInstance = null

const profileForm = ref({
  nickname: userStore.userInfo?.nickname || '',
  email: userStore.userInfo?.email || ''
})

const recordForm = ref({
  height: 170,
  weight: 65
})

const latestRecord = ref(null)
const bodyRecords = ref([])
const chartDays = ref(30)
const saving = ref(false)
const recording = ref(false)

const bmiStatus = computed(() => {
  if (!latestRecord.value) return { type: '', text: '' }
  const bmi = latestRecord.value.bmi
  if (bmi < 18.5) return { type: 'warning', text: '偏瘦' }
  if (bmi < 24) return { type: 'success', text: '正常' }
  if (bmi < 28) return { type: 'warning', text: '偏胖' }
  return { type: 'danger', text: '肥胖' }
})

watch(() => userStore.userInfo, (newVal) => {
  if (newVal) {
    profileForm.value.nickname = newVal.nickname || ''
    profileForm.value.email = newVal.email || ''
  }
}, { immediate: true })

onMounted(() => {
  fetchLatestRecord()
  fetchBodyRecords()
})

async function fetchLatestRecord() {
  try {
    const res = await getLatestBodyRecord()
    latestRecord.value = res.data
    if (res.data) {
      recordForm.value.height = res.data.height
      recordForm.value.weight = res.data.weight
    }
  } catch (error) {
    console.error('获取最新记录失败:', error)
  }
}

async function fetchBodyRecords() {
  try {
    const res = await getRecentBodyRecords(chartDays.value)
    bodyRecords.value = res.data
    nextTick(() => {
      initChart()
    })
  } catch (error) {
    console.error('获取身体记录失败:', error)
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const res = await updateUser(profileForm.value)
    userStore.userInfo = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

async function handleAddBodyRecord() {
  if (!recordForm.value.height || !recordForm.value.weight) {
    ElMessage.warning('请填写身高和体重')
    return
  }
  recording.value = true
  try {
    await apiAddBodyRecord({
      height: recordForm.value.height,
      weight: recordForm.value.weight
    })
    ElMessage.success('记录成功')
    fetchLatestRecord()
    fetchBodyRecords()
  } catch (error) {
    console.error('记录失败:', error)
  } finally {
    recording.value = false
  }
}

function getBmiTagType(bmi) {
  if (!bmi) return 'info'
  if (bmi < 18.5 || bmi >= 24) return 'warning'
  return 'success'
}

function initChart() {
  if (!chartRef.value) return
  
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  chartInstance = echarts.init(chartRef.value)
  
  const dates = bodyRecords.value.map(item => item.recordDate)
  const weights = bodyRecords.value.map(item => item.weight)
  const bmis = bodyRecords.value.map(item => item.bmi)
  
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
      data: ['体重(kg)', 'BMI'],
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
        name: '体重(kg)',
        axisLabel: {
          color: 'var(--text-color-secondary)'
        }
      },
      {
        type: 'value',
        name: 'BMI',
        axisLabel: {
          color: 'var(--text-color-secondary)'
        }
      }
    ],
    series: [
      {
        name: '体重(kg)',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 3,
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ]
          }
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        data: weights
      },
      {
        name: 'BMI',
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
        data: bmis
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
.profile-page {
  background-color: var(--bg-color);
  min-height: calc(100vh - 128px);
  padding-bottom: 40px;
  transition: var(--transition);
}

.page-header {
  text-align: center;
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

.profile-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.profile-card {
  grid-column: 1;
  grid-row: 1 / 3;
  background: var(--card-bg);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: var(--transition);
}

.bmi-card {
  grid-column: 2;
  grid-row: 1;
  background: var(--card-bg);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: var(--transition);
}

.chart-card {
  grid-column: 3;
  grid-row: 1;
  background: var(--card-bg);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: var(--transition);
}

.records-card {
  grid-column: 2 / 4;
  grid-row: 2;
  background: var(--card-bg);
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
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

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-size: 32px;
  font-weight: 600;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
}

.user-email {
  font-size: 13px;
  color: var(--text-color-secondary);
}

.text-secondary {
  color: var(--text-color-secondary);
}

.bmi-display {
  text-align: center;
  padding: 20px 0;
}

.bmi-value {
  font-size: 48px;
  font-weight: 700;
  line-height: 1;
}

.bmi-range {
  font-size: 14px;
  color: var(--text-color-secondary);
  margin-top: 8px;
}

.empty-bmi {
  padding: 20px 0;
}

.section-subtitle {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-color);
  margin-bottom: 16px;
}

.quick-record {
  :deep(.el-form-item) {
    margin-bottom: 12px;
  }
}

.chart-container {
  width: 100%;
  height: 280px;
}

:deep(.el-divider) {
  border-color: var(--border-color);
  margin: 16px 0;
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

@media (max-width: 1024px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
  
  .profile-card,
  .bmi-card,
  .chart-card,
  .records-card {
    grid-column: 1;
    grid-row: auto;
  }
}
</style>
