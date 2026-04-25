<template>
  <div class="app-container">
    <el-header class="app-header">
      <div class="container flex-between">
        <div class="logo" @click="$router.push('/')">
          <el-icon class="logo-icon"><Dumbbell /></el-icon>
          <span class="logo-text">FitLife</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :router="true"
          class="nav-menu"
          :background-color="themeStore.isDark ? '#16213e' : '#fff'"
          :text-color="themeStore.isDark ? '#e4e4e4' : '#303133'"
          :active-text-color="'#667eea'"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/videos">
            <el-icon><VideoCamera /></el-icon>
            <span>视频教学</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/workout">
            <el-icon><Running /></el-icon>
            <span>运动记录</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/diet">
            <el-icon><Coffee /></el-icon>
            <span>饮食记录</span>
          </el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
        <div class="header-actions">
          <el-tooltip :content="themeStore.isDark ? '切换浅色模式' : '切换深色模式'">
            <el-button 
              :icon="themeStore.isDark ? Sunny : Moon" 
              circle 
              text
              @click="themeStore.toggleTheme"
            />
          </el-tooltip>
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleDropdownCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" class="user-avatar">
                  {{ userStore.userInfo?.nickname?.[0] || userStore.userInfo?.username?.[0] }}
                </el-avatar>
                <span class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    <span>个人中心</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="workout">
                    <el-icon><Running /></el-icon>
                    <span>运动记录</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="diet">
                    <el-icon><Coffee /></el-icon>
                    <span>饮食记录</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" class="login-btn" @click="$router.push('/login')">
              登录
            </el-button>
            <el-button class="register-btn" @click="$router.push('/register')">
              注册
            </el-button>
          </template>
        </div>
      </div>
    </el-header>
    <el-main class="app-main">
      <router-view v-slot="{ Component, route }">
        <transition name="fade" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </el-main>
    <el-footer class="app-footer">
      <div class="container text-center">
        <p>© 2024 FitLife 健身管理系统. All rights reserved.</p>
        <p class="footer-links">
          <a href="#">关于我们</a> | 
          <a href="#">联系我们</a> | 
          <a href="#">隐私政策</a>
        </p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

const activeMenu = computed(() => {
  return route.path
})

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo().catch(() => {
      router.push('/login')
    })
  }
})

function handleDropdownCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'workout':
      router.push('/workout')
      break
    case 'diet':
      router.push('/diet')
      break
    case 'logout':
      userStore.logout()
      router.push('/')
      break
  }
}
</script>

<style lang="scss" scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-color);
  transition: var(--transition);
}

.app-header {
  height: 64px !important;
  padding: 0;
  background-color: var(--card-bg);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: var(--transition);
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: var(--transition);
  
  &:hover {
    opacity: 0.8;
  }
}

.logo-icon {
  font-size: 28px;
  color: #667eea;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  border-bottom: none;
  flex: 1;
  justify-content: center;
  margin: 0 20px;
  background: transparent !important;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.login-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  
  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }
}

.register-btn {
  background: transparent;
  border-color: #667eea;
  color: #667eea;
  
  &:hover {
    background: rgba(102, 126, 234, 0.1);
  }
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: var(--transition);
  
  &:hover {
    opacity: 0.8;
  }
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.user-name {
  color: var(--text-color);
  font-size: 14px;
}

.app-main {
  flex: 1;
  padding: 24px 0;
}

.app-footer {
  height: auto !important;
  padding: 24px 0;
  background-color: var(--card-bg);
  border-top: 1px solid var(--border-color);
  transition: var(--transition);
  
  p {
    margin: 0;
    color: var(--text-color-secondary);
    font-size: 13px;
  }
  
  .footer-links {
    margin-top: 8px;
    
    a {
      color: var(--text-color-secondary);
      text-decoration: none;
      transition: var(--transition);
      
      &:hover {
        color: #667eea;
      }
    }
  }
}

:deep(.el-menu-item) {
  margin: 0 4px;
  border-radius: 8px;
  height: 44px;
  line-height: 44px;
  transition: var(--transition);
  
  &:hover {
    background-color: rgba(102, 126, 234, 0.1);
  }
}

:deep(.el-menu-item.is-active) {
  background-color: rgba(102, 126, 234, 0.15);
}
</style>
