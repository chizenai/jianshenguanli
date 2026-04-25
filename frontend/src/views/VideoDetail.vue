<template>
  <div class="video-detail-page">
    <div class="container">
      <div class="breadcrumb-nav">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/videos' }">视频教学</el-breadcrumb-item>
          <el-breadcrumb-item>{{ video?.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div v-if="loading" class="loading-wrapper text-center p-5">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
      </div>

      <template v-else-if="video">
        <div class="video-wrapper">
          <div class="video-container">
            <iframe
              :src="`//player.bilibili.com/player.html?aid=&bvid=${video.bilibiliId}&cid=&page=1&high_quality=1&danmaku=0`"
              frameborder="no"
              allowfullscreen="allowfullscreen"
              class="bilibili-player"
            ></iframe>
          </div>
        </div>

        <div class="video-info-section">
          <div class="video-header">
            <div class="video-category">
              <el-tag type="primary">{{ video.category }}</el-tag>
            </div>
            <h1 class="video-title">{{ video.title }}</h1>
            <div class="video-meta">
              <span class="meta-item">
                <el-icon><View /></el-icon>
                {{ video.views }} 次观看
              </span>
              <span class="meta-item">
                <el-icon><Clock /></el-icon>
                {{ formatDate(video.createTime) }}
              </span>
            </div>
          </div>

          <el-divider />

          <div class="video-description">
            <h3 class="section-subtitle">视频介绍</h3>
            <p>{{ video.description }}</p>
          </div>

          <el-divider />

          <div class="action-buttons">
            <el-button type="primary" @click="$router.push('/videos')">
              <el-icon><ArrowLeft /></el-icon>
              返回视频列表
            </el-button>
            <el-button v-if="userStore.isLoggedIn" @click="$router.push('/workout')">
              <el-icon><Running /></el-icon>
              记录运动
            </el-button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getVideoById } from '@/api/video'

const route = useRoute()
const userStore = useUserStore()

const video = ref(null)
const loading = ref(true)

onMounted(() => {
  fetchVideoDetail()
})

async function fetchVideoDetail() {
  loading.value = true
  try {
    const res = await getVideoById(route.params.id)
    video.value = res.data
  } catch (error) {
    console.error('获取视频详情失败:', error)
  } finally {
    loading.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}
</script>

<style lang="scss" scoped>
.video-detail-page {
  background-color: var(--bg-color);
  min-height: calc(100vh - 128px);
  padding-bottom: 40px;
  transition: var(--transition);
}

.breadcrumb-nav {
  margin-bottom: 24px;
  padding: 16px 0;
}

:deep(.el-breadcrumb__inner) {
  color: var(--text-color-secondary);
  
  a {
    &:hover {
      color: #667eea;
    }
  }
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: var(--text-color);
  font-weight: 500;
}

.loading-wrapper {
  padding: 100px 0;
}

.video-wrapper {
  margin-bottom: 24px;
}

.video-container {
  position: relative;
  width: 100%;
  padding-top: 56.25%;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  background: #000;
}

.bilibili-player {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: none;
}

.video-info-section {
  background: var(--card-bg);
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: var(--transition);
}

.video-header {
  margin-bottom: 24px;
}

.video-category {
  margin-bottom: 16px;
  
  .el-tag {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    padding: 6px 16px;
  }
}

.video-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-color);
  margin-bottom: 16px;
  line-height: 1.4;
}

.video-meta {
  display: flex;
  gap: 24px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-color-secondary);
  
  .el-icon {
    font-size: 16px;
  }
}

.section-subtitle {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color);
  margin-bottom: 12px;
}

.video-description {
  p {
    font-size: 14px;
    color: var(--text-color-secondary);
    line-height: 1.8;
  }
}

.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

:deep(.el-divider) {
  border-color: var(--border-color);
  margin: 24px 0;
}

@media (max-width: 768px) {
  .video-info-section {
    padding: 20px;
  }
  
  .video-title {
    font-size: 20px;
  }
  
  .video-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
