<template>
  <div class="videos-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">视频教学</h1>
        <p class="page-desc">精选优质健身视频，助你科学健身</p>
      </div>

      <div class="filter-section">
        <div class="category-tabs">
          <el-tag
            v-for="cat in allCategories"
            :key="cat"
            :type="currentCategory === cat ? '' : 'info'"
            :effect="currentCategory === cat ? 'dark' : 'plain'"
            class="category-tag"
            @click="currentCategory = cat; fetchVideos()"
          >
            {{ cat === 'all' ? '全部' : cat }}
          </el-tag>
        </div>
      </div>

      <div class="videos-grid">
        <div 
          v-for="video in videos" 
          :key="video.id"
          class="video-card card-hover"
          @click="handleVideoClick(video)"
        >
          <div class="video-cover">
            <img :src="video.cover" :alt="video.title" />
            <div class="video-overlay">
              <el-icon class="play-icon"><VideoPlay /></el-icon>
            </div>
            <div class="video-badge">{{ video.category }}</div>
          </div>
          <div class="video-info">
            <h4 class="video-title">{{ video.title }}</h4>
            <p class="video-desc">{{ video.description }}</p>
            <div class="video-stats">
              <span class="stat-item">
                <el-icon><View /></el-icon>
                {{ video.views }} 次观看
              </span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="loading" class="loading-wrapper text-center p-5">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      </div>

      <div v-if="!loading && videos.length === 0" class="empty-wrapper text-center p-5">
        <el-empty description="暂无视频数据" />
      </div>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 36]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchVideos"
          @current-change="fetchVideos"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getVideos, getVideoCategories } from '@/api/video'

const router = useRouter()
const userStore = useUserStore()

const videos = ref([])
const categories = ref([])
const currentCategory = ref('all')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const loading = ref(false)

const allCategories = computed(() => {
  return ['all', ...categories.value]
})

onMounted(() => {
  fetchCategories()
  fetchVideos()
})

async function fetchCategories() {
  try {
    const res = await getVideoCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取视频分类失败:', error)
  }
}

async function fetchVideos() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (currentCategory.value !== 'all') {
      params.category = currentCategory.value
    }
    const res = await getVideos(params)
    videos.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取视频列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleVideoClick(video) {
  if (userStore.isLoggedIn) {
    router.push(`/videos/${video.id}`)
  } else {
    ElMessage.warning('请先登录后观看视频')
    router.push({ path: '/login', query: { redirect: `/videos/${video.id}` } })
  }
}
</script>

<style lang="scss" scoped>
.videos-page {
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

.filter-section {
  margin-bottom: 32px;
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
}

.category-tag {
  padding: 8px 20px;
  font-size: 14px;
  cursor: pointer;
  transition: var(--transition);
  
  &:hover {
    transform: translateY(-1px);
  }
  
  &.el-tag--dark {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
  }
}

.videos-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.video-card {
  background: var(--card-bg);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: var(--transition);
  cursor: pointer;
}

.video-cover {
  position: relative;
  height: 160px;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: var(--transition);
  }
  
  &:hover img {
    transform: scale(1.05);
  }
}

.video-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: var(--transition);
  
  .play-icon {
    font-size: 48px;
    color: white;
  }
}

.video-cover:hover .video-overlay {
  opacity: 1;
}

.video-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.video-info {
  padding: 16px;
}

.video-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-color);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.video-desc {
  font-size: 13px;
  color: var(--text-color-secondary);
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.video-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-color-secondary);
  
  .el-icon {
    font-size: 14px;
  }
}

.loading-wrapper,
.empty-wrapper {
  padding: 60px 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

:deep(.el-pagination) {
  .btn-prev,
  .btn-next {
    background: var(--card-bg);
    border-color: var(--border-color);
  }
  
  .el-pager li {
    background: var(--card-bg);
    color: var(--text-color-secondary);
    
    &.active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }
  }
}

@media (max-width: 1200px) {
  .videos-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .videos-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .videos-grid {
    grid-template-columns: 1fr;
  }
}
</style>
