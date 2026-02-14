<template>
  <div class="layout">
    <aside class="layout-sider" :class="{ 'is-collapsed': isCollapsed }">
      <div class="sider-header">
        <div class="logo">
          <el-icon class="logo-icon" :size="24"><Monitor /></el-icon>
          <span v-show="!isCollapsed" class="logo-text">MindTrack</span>
        </div>
      </div>
      
      <nav class="sider-menu">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="menu-item"
          :class="{ 'is-active': isActive(item.path) }"
          @click="navigateTo(item.path)"
        >
          <el-icon class="menu-icon" :size="18">
            <component :is="item.icon" />
          </el-icon>
          <span v-show="!isCollapsed" class="menu-text">{{ item.title }}</span>
        </div>
      </nav>
      
      <div class="sider-footer">
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon :size="18">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
        </div>
      </div>
    </aside>
    
    <div class="layout-main">
      <header class="layout-header">
        <div class="header-left">
          <el-button type="primary" @click="$router.push('/app/episode/new')">
            <el-icon><Plus /></el-icon>
            <span class="btn-text">记录发作</span>
          </el-button>
        </div>
        
        <div class="header-right">
          <div class="user-info">
            <el-avatar :size="32" class="user-avatar">
              {{ username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <span class="user-name">{{ username }}</span>
          </div>
          <el-divider direction="vertical" />
          <el-button text @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span class="btn-text">退出</span>
          </el-button>
        </div>
      </header>
      
      <main class="layout-content">
        <router-view />
      </main>
    </div>
    
    <div class="mobile-nav">
      <div
        v-for="item in menuItems"
        :key="item.path"
        class="mobile-nav-item"
        :class="{ 'is-active': isActive(item.path) }"
        @click="navigateTo(item.path)"
      >
        <el-icon :size="20">
          <component :is="item.icon" />
        </el-icon>
        <span>{{ item.title }}</span>
      </div>
      <div class="mobile-nav-item" @click="$router.push('/app/episode/new')">
        <el-icon :size="20" class="add-icon"><Plus /></el-icon>
        <span>记录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const isCollapsed = ref(false)
const username = ref(localStorage.getItem('nickname') || '用户')

const menuItems = [
  { path: '/app/timeline', title: '时间轴', icon: 'Clock' },
  { path: '/app/analysis', title: '统计分析', icon: 'DataAnalysis' },
  { path: '/app/tags', title: '标签管理', icon: 'PriceTag' },
  { path: '/app/patients', title: '患者管理', icon: 'User' }
]

const isActive = (path) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const navigateTo = (path) => {
  router.push(path)
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('nickname')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-layout);
}

.layout-sider {
  width: var(--layout-sider-width);
  background: #001529;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  transition: width 0.2s;
}

.layout-sider.is-collapsed {
  width: var(--layout-sider-collapsed-width);
}

.sider-header {
  height: var(--layout-header-height);
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-lg);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  color: #fff;
}

.logo-icon {
  color: var(--primary-color);
}

.logo-text {
  font-size: var(--font-size-lg);
  font-weight: 600;
  white-space: nowrap;
}

.sider-menu {
  flex: 1;
  padding: var(--spacing-md) 0;
  overflow-y: auto;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);
  color: rgba(255, 255, 255, 0.65);
  cursor: pointer;
  transition: all 0.2s;
  margin: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--radius-sm);
}

.menu-item:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}

.menu-item.is-active {
  color: #fff;
  background: var(--primary-color);
}

.menu-icon {
  flex-shrink: 0;
}

.menu-text {
  font-size: var(--font-size-base);
  white-space: nowrap;
}

.sider-footer {
  padding: var(--spacing-md);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-sm);
  color: rgba(255, 255, 255, 0.65);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: all 0.2s;
}

.collapse-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}

.layout-main {
  flex: 1;
  margin-left: var(--layout-sider-width);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.2s;
}

.layout-sider.is-collapsed + .layout-main {
  margin-left: var(--layout-sider-collapsed-width);
}

.layout-header {
  height: var(--layout-header-height);
  background: var(--bg-container);
  border-bottom: 1px solid var(--border-color-secondary);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-lg);
  position: sticky;
  top: 0;
  z-index: 99;
  box-shadow: var(--shadow-sm);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.user-avatar {
  background: var(--primary-color);
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: var(--font-size-base);
  color: var(--text-primary);
}

.layout-content {
  flex: 1;
  padding: var(--spacing-lg);
  max-width: calc(100vw - var(--layout-sider-width));
  overflow-x: hidden;
}

.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: var(--bg-container);
  border-top: 1px solid var(--border-color-secondary);
  padding: var(--spacing-sm) 0;
  padding-bottom: calc(var(--spacing-sm) + env(safe-area-inset-bottom));
  z-index: 100;
}

.mobile-nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: var(--spacing-xs) 0;
  color: var(--text-secondary);
  cursor: pointer;
  font-size: var(--font-size-xs);
}

.mobile-nav-item.is-active {
  color: var(--primary-color);
}

.mobile-nav-item .add-icon {
  color: var(--primary-color);
}

@media (max-width: 768px) {
  .layout-sider {
    display: none;
  }
  
  .layout-main {
    margin-left: 0;
  }
  
  .layout-content {
    padding: var(--spacing-md);
    padding-bottom: calc(70px + env(safe-area-inset-bottom));
    max-width: 100vw;
  }
  
  .layout-header {
    padding: 0 var(--spacing-md);
  }
  
  .header-left .el-button {
    padding: var(--spacing-sm) var(--spacing-md);
  }
  
  .btn-text {
    display: none;
  }
  
  .user-name {
    display: none;
  }
  
  .mobile-nav {
    display: flex;
  }
}
</style>
