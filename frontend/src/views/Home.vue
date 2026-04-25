<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="container">
        <div class="hero-content">
          <div class="hero-text">
            <h1 class="hero-title">
              <span class="gradient-text">开启你的</span>
              <br />
              <span class="highlight">健身之旅</span>
            </h1>
            <p class="hero-desc">
              专业的视频教学、智能的数据记录、个性化的健身计划，
              让健身变得简单有趣，每一天都是新的开始。
            </p>
            <div class="hero-buttons">
              <el-button 
                v-if="!userStore.isLoggedIn" 
                type="primary" 
                size="large" 
                class="btn-hero-primary"
                @click="$router.push('/register')"
              >
                <el-icon><UserPlus /></el-icon>
                立即注册
              </el-button>
              <el-button 
                v-if="userStore.isLoggedIn" 
                type="primary" 
                size="large" 
                class="btn-hero-primary"
                @click="$router.push('/profile')"
              >
                <el-icon><DataAnalysis /></el-icon>
                查看数据
              </el-button>
              <el-button size="large" class="btn-hero-secondary" @click="scrollToVideos">
                <el-icon><VideoCamera /></el-icon>
                浏览视频
              </el-button>
            </div>
          </div>
          <div class="hero-image">
            <div class="floating-card card-1">
              <el-icon class="card-icon"><Timer /></el-icon>
              <span>30分钟</span>
              <small>每日推荐</small>
            </div>
            <div class="floating-card card-2">
              <el-icon class="card-icon"><TrendCharts /></el-icon>
              <span>BMI</span>
              <small>智能分析</small>
            </div>
            <div class="floating-card card-3">
              <el-icon class="card-icon"><Trophy /></el-icon>
              <span>记录</span>
              <small>每一次进步</small>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="features-section">
      <div class="container">
        <div class="section-header text-center">
          <h2 class="section-title">为什么选择我们</h2>
          <p class="section-subtitle">专业的健身管理，让运动更有成效</p>
        </div>
        <div class="features-grid">
          <div class="feature-card card-hover">
            <div class="feature-icon gradient-bg">
              <el-icon><VideoCamera /></el-icon>
            </div>
            <h3 class="feature-title">专业视频教学</h3>
            <p class="feature-desc">
              精选优质健身视频，从新手到进阶，满足不同阶段的健身需求
            </p>
          </div>
          <div class="feature-card card-hover">
            <div class="feature-icon gradient-bg-success">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <h3 class="feature-title">智能数据追踪</h3>
            <p class="feature-desc">
              记录身高体重，自动计算BMI，生成趋势图表，直观展示健身成果
            </p>
          </div>
          <div class="feature-card card-hover">
            <div class="feature-icon gradient-bg-secondary">
              <el-icon><Running /></el-icon>
            </div>
            <h3 class="feature-title">运动记录</h3>
            <p class="feature-desc">
              丰富的运动预设，快速记录每次运动，统计卡路里消耗
            </p>
          </div>
          <div class="feature-card card-hover">
            <div class="feature-icon gradient-bg-warning">
              <el-icon><Coffee /></el-icon>
            </div>
            <h3 class="feature-title">饮食管理</h3>
            <p class="feature-desc">
              记录每日饮食，追踪营养摄入，健康饮食从现在开始
            </p>
          </div>
        </div>
      </div>
    </section>

    <section class="videos-section" ref="videosRef">
      <div class="container">
        <div class="section-header flex-between">
          <div>
            <h2 class="section-title">推荐视频</h2>
            <p class="section-subtitle">精选优质健身视频，助你科学健身</p>
          </div>
          <el-button type="primary" text @click="$router.push('/videos')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="videos-grid">
          <div 
            v-for="video in recommendedVideos" 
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
      </div>
    </section>

    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">准备好开始了吗？</h2>
          <p class="cta-desc">
            加入我们，开启健康生活新篇章，记录每一次进步，遇见更好的自己
          </p>
          <div class="cta-buttons">
            <el-button 
              v-if="!userStore.isLoggedIn" 
              size="large" 
              class="btn-cta-primary"
              @click="$router.push('/register')"
            >
              免费开始
            </el-button>
            <el-button 
              v-if="userStore.isLoggedIn" 
              size="large" 
              class="btn-cta-primary"
              @click="$router.push('/workout')"
            >
              记录运动
            </el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getRecommendedVideos } from '@/api/video'

const router = useRouter()
const userStore = useUserStore()
const videosRef = ref(null)
const recommendedVideos = ref([])
const loading = ref(false)

onMounted(() => {
  fetchRecommendedVideos()
})

async function fetchRecommendedVideos() {
  loading.value = true
  try {
    const res = await getRecommendedVideos()
    recommendedVideos.value = res.data
  } catch (error) {
    console.error('获取推荐视频失败:', error)
  } finally {
    loading.value = false
  }
}

function scrollToVideos() {
  videosRef.value?.scrollIntoView({ behavior: 'smooth' })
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
.home-page {
  background-color: var(--bg-color);
  transition: var(--transition);
}

.hero-section {
  padding: 60px 0;
  overflow: hidden;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 120%;
    height: 100%;
    background: radial-gradient(ellipse at center, rgba(102, 126, 234, 0.08) 0%, transparent 70%);
    z-index: 0;
  }
}

.hero-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  align-items: center;
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  line-height: 1.2;
  margin-bottom: 24px;
  color: var(--text-color);
  
  .highlight {
    color: var(--text-color);
  }
}

.hero-desc {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-color-secondary);
  margin-bottom: 32px;
  max-width: 500px;
}

.hero-buttons {
  display: flex;
  gap: 16px;
}

.btn-hero-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  padding: 16px 32px;
  font-size: 16px;
  font-weight: 600;
  transition: var(--transition);
  
  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  }
}

.btn-hero-secondary {
  background: transparent;
  border: 2px solid var(--border-color);
  color: var(--text-color);
  padding: 16px 32px;
  font-size: 16px;
  font-weight: 600;
  transition: var(--transition);
  
  &:hover {
    border-color: #667eea;
    color: #667eea;
  }
}

.hero-image {
  position: relative;
  height: 400px;
}

.floating-card {
  position: absolute;
  background: var(--card-bg);
  border-radius: 16px;
  padding: 20px;
  box-shadow: var(--shadow);
  text-align: center;
  transition: var(--transition);
  
  .card-icon {
    font-size: 32px;
    color: #667eea;
    margin-bottom: 8px;
  }
  
  span {
    display: block;
    font-size: 18px;
    font-weight: 600;
    color: var(--text-color);
  }
  
  small {
    color: var(--text-color-secondary);
    font-size: 12px;
  }
}

.card-1 {
  top: 20px;
  left: 20px;
  animation: float 4s ease-in-out infinite;
}

.card-2 {
  top: 120px;
  right: 40px;
  animation: float 4.5s ease-in-out infinite 0.5s;
}

.card-3 {
  bottom: 40px;
  left: 80px;
  animation: float 5s ease-in-out infinite 1s;
}

.features-section {
  padding: 80px 0;
  background: var(--card-bg);
  transition: var(--transition);
}

.section-header {
  margin-bottom: 48px;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-color);
  margin-bottom: 12px;
}

.section-subtitle {
  font-size: 16px;
  color: var(--text-color-secondary);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  background: var(--bg-color);
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  transition: var(--transition);
}

.feature-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  
  .el-icon {
    font-size: 28px;
    color: white;
  }
}

.feature-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
  margin-bottom: 12px;
}

.feature-desc {
  font-size: 14px;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.videos-section {
  padding: 80px 0;
}

.videos-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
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
  height: 180px;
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
  font-size: 16px;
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

.cta-section {
  padding: 80px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.cta-content {
  text-align: center;
  color: white;
}

.cta-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 16px;
}

.cta-desc {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 32px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.btn-cta-primary {
  background: white;
  color: #667eea;
  border: none;
  padding: 16px 40px;
  font-size: 16px;
  font-weight: 600;
  transition: var(--transition);
  
  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
  }
}

@media (max-width: 1024px) {
  .hero-content {
    grid-template-columns: 1fr;
    text-align: center;
  }
  
  .hero-title {
    font-size: 36px;
  }
  
  .hero-buttons {
    justify-content: center;
  }
  
  .hero-image {
    display: none;
  }
  
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .videos-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .hero-title {
    font-size: 28px;
  }
  
  .hero-buttons {
    flex-direction: column;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .videos-grid {
    grid-template-columns: 1fr;
  }
}
</style>
