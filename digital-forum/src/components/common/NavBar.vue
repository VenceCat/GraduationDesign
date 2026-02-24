<template>
  <nav class="navbar">
    <div class="nav-container">
      <!-- Logo -->
      <router-link to="/" class="logo">
        <img src="@/assets/logo.png" alt="极客数谈" class="logo-img" />
        <span class="logo-text">极客数谈</span>
      </router-link>

      <!-- 搜索框 -->
      <div class="search-box">
        <input 
          type="text" 
          v-model="searchKeyword"
          placeholder="搜索帖子..." 
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">🔍</button>
      </div>

      <!-- 导航链接 -->
      <div class="nav-links">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link v-if="isLoggedIn" to="/feed" class="nav-link">关注动态</router-link>
      </div>

      <!-- 汉堡按钮（移动端） -->
      <button class="hamburger" @click="toggleMobileMenu" aria-label="菜单">
        <span></span><span></span><span></span>
      </button>

      <!-- 用户区域 -->
      <div class="nav-actions">
        <!-- 已登录状态 -->
        <template v-if="isLoggedIn">
          <router-link to="/create" class="create-btn">
            ✏️ 发帖
          </router-link>

          <router-link to="/notifications" class="notif-btn">
            🔔
            <span v-if="unreadCount > 0" class="notif-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
          </router-link>

          <div class="user-menu" @click.stop="toggleDropdown">
            <img :src="currentUser.avatar || defaultAvatar" class="user-avatar" />
            <span class="username">{{ currentUser.username }}</span>
            <span class="arrow">▼</span>
            
            <!-- 下拉菜单 -->
            <div class="dropdown" v-show="showDropdown">
              <router-link to="/user" class="dropdown-item" @click="showDropdown = false">
                👤 个人中心
              </router-link>
              <template v-if="currentUser.username === 'admin'">
                <div class="dropdown-divider"></div>
                <router-link to="/admin" class="dropdown-item" @click="showDropdown = false">
                  🛠️ 后台管理
                </router-link>
              </template>
              <div class="dropdown-divider"></div>
              <div class="dropdown-item" @click="handleSwitchAccount">
                🔄 切换账号
              </div>
              <div class="dropdown-divider"></div>
              <div class="dropdown-item" @click="handleLogout">
                🚪 退出登录
              </div>
            </div>
          </div>
        </template>

        <!-- 未登录状态 -->
        <template v-else>
          <router-link to="/login" class="btn btn-outline">登录</router-link>
          <router-link to="/register" class="btn btn-primary">注册</router-link>
        </template>
      </div>
    </div>
  </nav>

  <!-- 移动端全屏菜单 -->
  <transition name="mobile-menu">
    <div v-if="showMobileMenu" class="mobile-overlay" @click.self="showMobileMenu = false">
      <div class="mobile-menu">
        <div class="mobile-menu-header">
          <span class="logo-text">极客数谈</span>
          <button class="close-btn" @click="showMobileMenu = false">✕</button>
        </div>
        <router-link to="/" class="mobile-link" @click="showMobileMenu = false">🏠 首页</router-link>
        <router-link v-if="isLoggedIn" to="/feed" class="mobile-link" @click="showMobileMenu = false">📰 关注动态</router-link>
        <div class="mobile-divider"></div>
        <template v-if="isLoggedIn">
          <router-link to="/create" class="mobile-link mobile-link-primary" @click="showMobileMenu = false">✏️ 发帖</router-link>
          <router-link to="/user" class="mobile-link" @click="showMobileMenu = false">👤 个人中心</router-link>
          <router-link to="/notifications" class="mobile-link" @click="showMobileMenu = false">🔔 消息通知</router-link>
          <div class="mobile-link mobile-link-danger" @click="handleLogout">🚪 退出登录</div>
        </template>
        <template v-else>
          <router-link to="/login" class="mobile-link" @click="showMobileMenu = false">登录</router-link>
          <router-link to="/register" class="mobile-link mobile-link-primary" @click="showMobileMenu = false">注册</router-link>
        </template>
      </div>
    </div>
  </transition>
</template>

<script>
import { getUserInfo, getNotificationUnread, getUnreadCount } from '@/api'

export default {
  name: 'NavBar',
  data() {
    return {
      searchKeyword: '',
      showDropdown: false,
      showMobileMenu: false,
      unreadCount: 0,
      _tick: 0,
      _pollTimer: null,
      defaultAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('user')
    },
    currentUser() {
      void this._tick
      const user = localStorage.getItem('user')
      if (user) {
        const parsed = JSON.parse(user)
        return {
          ...parsed,
          avatar: parsed.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${parsed.username}`
        }
      }
      return {}
    }
  },
  watch: {
    $route() {
      this.showMobileMenu = false
    }
  },
  methods: {
    toggleMobileMenu() {
      this.showMobileMenu = !this.showMobileMenu
    },
    handleSearch() {
      if (this.searchKeyword.trim()) {
        this.$router.push({ path: '/search', query: { q: this.searchKeyword } })
      }
    },
    toggleDropdown() {
      this.showDropdown = !this.showDropdown
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.showDropdown = false
      window.location.href = '/'
    },
    handleSwitchAccount() {
      localStorage.removeItem('user')
      this.showDropdown = false
      this.$router.push('/login')
    },
    handleClickOutside(e) {
      if (!e.target.closest('.user-menu')) {
        this.showDropdown = false
      }
    },
    async loadUnread() {
      if (!this.isLoggedIn) return
      const { id } = JSON.parse(localStorage.getItem('user'))
      try {
        const [r1, r2] = await Promise.all([getNotificationUnread(id), getUnreadCount(id)])
        const n = r1.data?.data ?? 0
        const m = r2.data?.data ?? 0
        this.unreadCount = n + m
      } catch {}
    },
    onUserUpdated() { this._tick++ }
  },
  mounted() {
    document.addEventListener('click', this.handleClickOutside)
    window.addEventListener('unread-refresh', this.loadUnread)
    window.addEventListener('user-updated', this.onUserUpdated)
    const user = localStorage.getItem('user')
    if (user) {
      const { id } = JSON.parse(user)
      getUserInfo(id).then(r => {
        if (r.data.code === 200 && r.data.data.banned) {
          alert('您的账号已被封禁，即将退出登录')
          localStorage.removeItem('user')
          window.location.href = '/login'
        }
      }).catch(() => {})
      this.loadUnread()
      this._pollTimer = setInterval(this.loadUnread, 30000)
    }
  },
  beforeUnmount() {
    document.removeEventListener('click', this.handleClickOutside)
    window.removeEventListener('unread-refresh', this.loadUnread)
    window.removeEventListener('user-updated', this.onUserUpdated)
    if (this._pollTimer) clearInterval(this._pollTimer)
  }
}
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: white;
  border-bottom: 1px solid #e2e8f0;
  z-index: 1000;
  display: flex;
  justify-content: center;
}

.nav-container {
  width: 100%;
  max-width: 1400px;
  height: 100%;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 48px;
}

/* Logo 样式优化 */
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  flex-shrink: 0;
}

.logo-img {
  height: 36px;
  width: auto;
  object-fit: contain;
  background: #f8fafc;
  border-radius: 8px;
  padding: 4px;
}

.logo-text {
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 800;
  font-size: 20px;
}

.search-box {
  width: 400px;
  display: flex;
  position: relative;
}

.search-box input {
  width: 100%;
  height: 40px;
  padding: 0 44px 0 16px;
  background: #f8fafc;
  border: 1px solid transparent;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
}

.search-box input:focus {
  background: white;
  border-color: #2563eb;
}

.search-btn {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  padding: 8px 16px;
  font-size: 14px;
  color: #64748b;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.2s;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: #2563eb;
  background: rgba(37, 99, 235, 0.08);
}


.nav-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s;
}

.btn-primary {
  background: #2563eb;
  color: white;
}

.btn-primary:hover {
  background: #1d4ed8;
}

.btn-outline {
  background: transparent;
  border: 1px solid #e2e8f0;
  color: #64748b;
}

.btn-outline:hover {
  border-color: #2563eb;
  color: #2563eb;
}

.create-btn {
  padding: 10px 20px;
  background: #2563eb;
  color: white;
  border-radius: 8px;
  font-size: 14px;
  text-decoration: none;
}

.create-btn:hover {
  background: #1d4ed8;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
}

.user-menu:hover {
  background: #f8fafc;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #f1f5f9;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.arrow {
  font-size: 10px;
  color: #94a3b8;
}

.dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  min-width: 160px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 100;
}

.dropdown-item {
  display: block;
  padding: 12px 16px;
  font-size: 14px;
  color: #64748b;
  text-decoration: none;
  cursor: pointer;
}

.dropdown-item:hover {
  background: #f8fafc;
  color: #1e293b;
}

.dropdown-divider {
  height: 1px;
  background: #e2e8f0;
}

.notif-btn {
  position: relative;
  font-size: 20px;
  text-decoration: none;
  line-height: 1;
  padding: 4px;
}

.notif-badge {
  position: absolute;
  top: -4px;
  right: -6px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  font-weight: 700;
  min-width: 16px;
  height: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 3px;
}

/* 汉堡按钮 */
.hamburger {
  display: none;
  flex-direction: column;
  justify-content: center;
  gap: 5px;
  width: 36px;
  height: 36px;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
}

.hamburger span {
  display: block;
  height: 2px;
  background: #1e293b;
  border-radius: 2px;
  transition: all 0.2s;
}

@media (max-width: 768px) {
  .hamburger { display: flex; }
  .nav-links, .search-box { display: none; }
  .nav-actions .create-btn,
  .nav-actions .notif-btn,
  .nav-actions .user-menu,
  .nav-actions .btn { display: none; }
}

/* 移动端全屏菜单 */
.mobile-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  z-index: 2000;
  display: flex;
  justify-content: flex-end;
}

.mobile-menu {
  width: 280px;
  height: 100%;
  background: white;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.mobile-menu-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #e2e8f0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #64748b;
  padding: 4px;
}

.mobile-link {
  display: block;
  padding: 14px 20px;
  font-size: 15px;
  color: #374151;
  text-decoration: none;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background 0.15s;
}

.mobile-link:hover { background: #f8fafc; }

.mobile-link-primary {
  color: #2563eb;
  font-weight: 600;
}

.mobile-link-danger { color: #ef4444; }

.mobile-divider {
  height: 8px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  border-bottom: 1px solid #e2e8f0;
}

.mobile-menu-enter-active,
.mobile-menu-leave-active { transition: opacity 0.25s; }
.mobile-menu-enter-from,
.mobile-menu-leave-to { opacity: 0; }
.mobile-menu-enter-active .mobile-menu,
.mobile-menu-leave-active .mobile-menu { transition: transform 0.25s; }
.mobile-menu-enter-from .mobile-menu,
.mobile-menu-leave-to .mobile-menu { transform: translateX(100%); }
</style>