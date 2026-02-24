<template>
  <div class="home-page">
    <div class="container">
      <!-- 公告区域 -->
      <div v-if="announcements.length" class="announcement-box">
        <div class="ann-header">📢 公告栏</div>
        <div class="ann-scroll">
          <div v-for="a in announcements" :key="a.id" class="announcement-item" :class="{ 'ann-pinned': a.isPinned }">
            <span class="ann-tag">{{ a.isPinned ? '📌' : '📢' }}</span>
            <span class="ann-title">{{ a.title }}</span>
            <span class="ann-content">{{ a.content }}</span>
          </div>
        </div>
      </div>
      <div class="content-layout">
      <main class="main-area">
        <!-- 顶部操作栏：增加粘性定位和玻璃拟态 -->
        <div class="top-bar">
          <div class="tabs">
            <button 
              v-for="tab in tabs" 
              :key="tab.value"
              class="tab-btn"
              :class="{ active: currentTab === tab.value }"
              @click="currentTab = tab.value"
            >
              <span class="tab-icon">{{ tab.icon }}</span>
              <span class="tab-label">{{ tab.label }}</span>
              <div v-if="currentTab === tab.value" class="active-indicator"></div>
            </button>
          </div>
        </div>

        <!-- 骨架屏加载 -->
        <div v-if="loading" class="loading-skeleton">
          <div v-for="i in 8" :key="i" class="skeleton-card">
            <div class="skeleton-cover"></div>
            <div class="skeleton-body">
              <div class="skeleton-title"></div>
              <div class="skeleton-text"></div>
            </div>
          </div>
        </div>

        <!-- 帖子网格 -->
        <div v-else class="post-grid">
          <div v-if="sortedPosts.length === 0" class="empty-state">
            <div class="empty-icon">📝</div>
            <p>暂无帖子，快来发布第一篇吧！</p>
            <button class="publish-btn" @click="router.push('/publish')">立即发布</button>
          </div>
          
          <div
            v-for="post in sortedPosts"
            :key="post.id"
            class="post-card"
            @click="goToDetail(post.id)"
          >
            <div class="post-cover" :style="getCoverStyle(post)">
              <span class="category-tag">{{ post.categoryName }}</span>
              <div class="cover-overlay">
                <span class="view-text">点击查看</span>
              </div>
            </div>

            <div class="post-body">
              <h3 class="post-title">{{ post.title }}</h3>
              <p class="post-excerpt">{{ post.content }}</p>
            </div>

            <div class="post-footer">
              <div class="author">
                <img :src="post.authorAvatar || defaultAvatar" class="avatar" style="cursor:pointer" @click.stop="router.push(`/user/${post.authorId}`)" />
                <span class="author-name">{{ post.authorName }}</span>
              </div>
              <div class="stats">
                <span class="stat-item" title="浏览">
                  <span class="stat-icon">👁️</span>
                  <span class="stat-num">{{ formatNumber(post.viewCount) }}</span>
                </span>
                <span class="stat-item" title="点赞">
                  <span class="stat-icon">❤️</span>
                  <span class="stat-num">{{ formatNumber(post.likeCount) }}</span>
                </span>
                <span class="stat-item" title="评论">
                  <span class="stat-icon">💬</span>
                  <span class="stat-num">{{ formatNumber(post.commentCount) }}</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      </main>

      <!-- 右侧边栏 -->
      <aside class="sidebar">
        <!-- 综合热门 -->
        <div class="sidebar-card">
          <div class="sidebar-title">📈 综合热门</div>
          <div v-for="(post, i) in hotTop5" :key="post.id" class="hot-item" @click="goToDetail(post.id)">
            <span class="hot-rank" :class="'rank-' + (i+1)">{{ i + 1 }}</span>
            <span class="hot-title">{{ post.title }}</span>
          </div>
          <div v-if="!hotTop5.length" class="sidebar-empty">暂无数据</div>
        </div>

        <!-- 分类快速导航 -->
        <div class="sidebar-card">
          <div class="sidebar-title">📂 分类导航</div>
          <div class="cat-nav-grid">
            <div v-for="cat in sidebarCategories" :key="cat.id" class="cat-nav-item" @click="$router.push('/category/' + cat.id)">
              <span class="cat-nav-icon">{{ cat.icon }}</span>
              <span class="cat-nav-name">{{ cat.name }}</span>
            </div>
          </div>
        </div>

        <!-- 产品评分榜 -->
        <div class="sidebar-card" v-if="topRated.length">
          <div class="sidebar-title">⭐ 产品评分榜</div>
          <div v-for="item in topRated.slice(0, 5)" :key="item.deviceId" class="hot-item"
               @click="$router.push('/device/' + item.category + '/' + item.brand + '/' + item.modelKey)">
            <span class="rating-score">{{ item.avgScore }}</span>
            <span class="hot-title">{{ item.name }}</span>
          </div>
          <div class="sidebar-more" @click="$router.push('/leaderboard')">查看完整排行榜 →</div>
        </div>

      </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPosts, getAnnouncements, getHotToday, getTopRated } from '@/api'

const router = useRouter()

const loading = ref(true)
const currentTab = ref('latest')
const posts = ref([])
const announcements = ref([])
const hotToday = ref([])
const topRated = ref([])

// 常量
const defaultAvatar = ref('https://api.dicebear.com/7.x/avataaars/svg?seed=default')

const tabs = [
  { label: '最新发布', value: 'latest', icon: '🕐' },
  { label: '热门推荐', value: 'hot', icon: '🔥' },
  { label: '点赞最多', value: 'likes', icon: '❤️' },
  { label: '评论最多', value: 'comments', icon: '💬' },
  { label: '浏览最多', value: 'views', icon: '👁️' }
]

const categoryColors = {
  phone: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  laptop: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  camera: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  audio: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  smart: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  default: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
}

const sidebarCategories = [
  { id: 'phone', name: '手机数码', icon: '📱' },
  { id: 'laptop', name: '笔记本', icon: '💻' },
  { id: 'camera', name: '摄影', icon: '📷' },
  { id: 'audio', name: '音频', icon: '🎧' },
  { id: 'smart', name: '智能穿戴', icon: '⌚' }
]

const hotTop5 = computed(() => {
  return [...posts.value]
    .sort((a, b) => (b.likeCount * 3 + b.commentCount * 2 + b.viewCount) - (a.likeCount * 3 + a.commentCount * 2 + a.viewCount))
    .slice(0, 5)
})

const todayPosts = computed(() => {
  const today = new Date().toDateString()
  return posts.value.filter(p => new Date(p.createdAt).toDateString() === today).length
})

const sortedPosts = computed(() => {
  const postsCopy = [...posts.value]
  let sorted
  switch (currentTab.value) {
    case 'latest':
      sorted = postsCopy.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)); break
    case 'hot':
      sorted = postsCopy.sort((a, b) => (b.likeCount*3 + b.commentCount*2 + b.viewCount) - (a.likeCount*3 + a.commentCount*2 + a.viewCount)); break
    case 'likes':
      sorted = postsCopy.sort((a, b) => b.likeCount - a.likeCount); break
    case 'comments':
      sorted = postsCopy.sort((a, b) => b.commentCount - a.commentCount); break
    case 'views':
      sorted = postsCopy.sort((a, b) => b.viewCount - a.viewCount); break
    default:
      sorted = postsCopy
  }
  return sorted.sort((a, b) => (b.pinned ? 1 : 0) - (a.pinned ? 1 : 0))
})

// 方法
const loadPosts = async () => {
  loading.value = true
  try {
    const res = await getPosts()
    if (res.data.code === 200) {
      posts.value = res.data.data
    }
  } catch (error) {
    console.error('加载帖子失败', error)
  }
  loading.value = false
}

const goToDetail = (id) => {
  router.push(`/post/${id}`)
}

const getCoverStyle = (post) => {
  // 如果帖子有图片，使用第一张图片作为封面
  if (post.images && post.images.trim()) {
    const imageList = post.images.split(',').filter(img => img.trim())
    if (imageList.length > 0) {
      const firstImage = imageList[0]
      const imageUrl = firstImage.startsWith('http')
        ? firstImage
        : `http://localhost:8088${firstImage}`
      return {
        backgroundImage: `url(${imageUrl})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center'
      }
    }
  }
  // 否则使用分类渐变色
  return {
    background: categoryColors[post.category] || categoryColors.default
  }
}

const formatNumber = (num) => {
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num
}

// 生命周期
onMounted(() => {
  loadPosts()
  getAnnouncements().then(r => { if (r.data.code === 200) announcements.value = r.data.data }).catch(() => {})
  getHotToday().then(r => { if (r.data.code === 200) hotToday.value = r.data.data }).catch(() => {})
  getTopRated().then(r => { if (r.data.code === 200) topRated.value = r.data.data }).catch(() => {})
})
</script>

<style scoped>
/* 样式与之前提供的完全一致，此处省略以节省空间 */
/* 复制之前的 <style> 部分即可 */
</style>

<style scoped>
.home-page {
  padding: 24px 0;
  min-height: 100vh;
  background: #f8fafc; /* 添加浅灰背景衬托白色卡片 */
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.content-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.main-area {
  flex: 1;
  min-width: 0;
}

.sidebar {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04), 0 4px 12px rgba(0,0,0,0.05);
}

.sidebar-title {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f1f5f9;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  cursor: pointer;
  border-bottom: 1px solid #f8fafc;
}

.hot-item:last-child { border-bottom: none; }

.hot-item:hover .hot-title { color: #2563eb; }

.hot-rank {
  width: 20px;
  height: 20px;
  border-radius: 4px;
  background: #e2e8f0;
  color: #64748b;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.rank-1 { background: #ef4444; color: white; }
.rank-2 { background: #f97316; color: white; }
.rank-3 { background: #eab308; color: white; }

.hot-title {
  font-size: 13px;
  color: #374151;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s;
}

.sidebar-empty {
  font-size: 13px;
  color: #94a3b8;
  text-align: center;
  padding: 8px 0;
}

.cat-nav-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.cat-nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 4px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.cat-nav-item:hover { background: #f1f5f9; }

.cat-nav-icon { font-size: 20px; }

.cat-nav-name {
  font-size: 11px;
  color: #475569;
  font-weight: 500;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  font-size: 13px;
  color: #64748b;
  border-bottom: 1px solid #f8fafc;
}

.stat-row:last-child { border-bottom: none; }

.stat-val {
  font-weight: 700;
  color: #2563eb;
}

@media (max-width: 900px) {
  .sidebar { display: none; }
}

/* ========== 顶部操作栏：玻璃拟态效果 ========== */
.top-bar {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 24px;
  /* 统一的三层柔和阴影 */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  position: sticky;
  top: 20px;
  z-index: 100;
}

.tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tab-btn {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  background: transparent;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  white-space: nowrap;
  overflow: hidden;
}

.tab-btn:hover {
  background: rgba(241, 245, 249, 0.8);
  color: #1e293b;
  transform: translateY(-1px);
}

.tab-btn.active {
  background: #2563eb;
  color: white;
  box-shadow: 
    0 2px 4px rgba(37, 99, 235, 0.2),
    0 4px 8px rgba(37, 99, 235, 0.1);
}

.active-indicator {
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  width: 4px;
  height: 4px;
  background: #2563eb;
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s;
}

.tab-btn.active .active-indicator {
  opacity: 1;
}

.tab-icon {
  font-size: 14px;
  filter: grayscale(0.3);
  transition: filter 0.3s;
}

.tab-btn.active .tab-icon {
  filter: grayscale(0);
}

.tab-label {
  font-weight: 500;
  letter-spacing: 0.3px;
}

/* ========== 骨架屏加载 ========== */
.loading-skeleton {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.skeleton-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.skeleton-cover {
  height: 120px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-body {
  padding: 14px;
}

.skeleton-title {
  height: 16px;
  background: #f1f5f9;
  border-radius: 4px;
  margin-bottom: 8px;
  width: 80%;
  animation: shimmer 1.5s infinite;
}

.skeleton-text {
  height: 12px;
  background: #f1f5f9;
  border-radius: 4px;
  width: 60%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

/* ========== 网格布局 ========== */
.post-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

@media (max-width: 1100px) {
  .post-grid, .loading-skeleton {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .post-grid, .loading-skeleton {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .top-bar {
    top: 10px;
    border-radius: 12px;
    padding: 8px;
  }
  
  .tabs {
    justify-content: flex-start;
    overflow-x: auto;
    flex-wrap: nowrap;
    padding-bottom: 4px;
    scrollbar-width: none;
  }
  
  .tabs::-webkit-scrollbar {
    display: none;
  }
  
  .tab-btn {
    padding: 8px 14px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .post-grid, .loading-skeleton {
    grid-template-columns: 1fr;
  }
}

/* ========== 卡片样式：统一阴影系统 ========== */
.post-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  /* 统一的三层柔和阴影 */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
}

.post-card:hover {
  border-color: #cbd5e1;
  transform: translateY(-4px);
  /* hover 时阴影加深，与详情页一致 */
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
}

.post-cover {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.post-card:hover .cover-overlay {
  opacity: 1;
}

.view-text {
  color: white;
  font-size: 13px;
  font-weight: 500;
  padding: 6px 14px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  backdrop-filter: blur(4px);
  transform: translateY(10px);
  transition: transform 0.3s;
}

.post-card:hover .view-text {
  transform: translateY(0);
}

.category-tag {
  padding: 6px 14px;
  background: rgba(255, 255, 255, 0.25);
  color: white;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(4px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  z-index: 1;
  transition: all 0.3s;
}

.post-card:hover .category-tag {
  background: rgba(255, 255, 255, 0.35);
  transform: scale(1.05);
}

.post-body {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.post-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s;
}

.post-card:hover .post-title {
  color: #2563eb;
}

.post-excerpt {
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.post-footer {
  padding: 14px 16px;
  border-top: 1px solid #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;
}

.author {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex: 1;
}

.avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #e2e8f0;
  flex-shrink: 0;
  border: 2px solid white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.author-name {
  font-size: 12px;
  color: #475569;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 500;
}

.stats {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  color: #94a3b8;
  transition: color 0.2s;
}

.stat-icon {
  font-size: 12px;
  opacity: 0.7;
}

.stat-num {
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.post-card:hover .stat-item {
  color: #64748b;
}

/* ========== 空状态优化 ========== */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 12px;
  border: 2px dashed #e2e8f0;
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  color: #64748b;
  font-size: 15px;
  margin-bottom: 20px;
}

.publish-btn {
  padding: 10px 24px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.publish-btn:hover {
  background: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
}

.announcement-box {
  background: #eff6ff; border: 1px solid #bfdbfe;
  border-radius: 12px; margin-bottom: 16px; overflow: hidden;
}
.ann-header {
  padding: 8px 16px; font-size: 13px; font-weight: 700;
  color: #1e40af; border-bottom: 1px solid #bfdbfe; background: #dbeafe;
}
.ann-scroll {
  max-height: 120px; overflow-y: auto; padding: 4px 0;
}
.ann-scroll::-webkit-scrollbar { width: 4px; }
.ann-scroll::-webkit-scrollbar-thumb { background: #93c5fd; border-radius: 2px; }
.announcement-item {
  display: flex; align-items: baseline; gap: 8px;
  padding: 7px 16px; font-size: 14px; color: #1e40af;
  border-bottom: 1px solid #e0f0ff;
}
.announcement-item:last-child { border-bottom: none; }
.ann-pinned { background: #fffbeb; border-left: 3px solid #f59e0b; padding-left: 13px; font-weight: 600; color: #92400e; }
.ann-pinned .ann-content { color: #b45309; }
.ann-tag { flex-shrink: 0; font-size: 13px; }
.ann-title { font-weight: 600; flex-shrink: 0; }
.ann-content { color: #3b82f6; }

.sidebar-more {
  margin-top: 10px;
  font-size: 13px;
  color: #2563eb;
  cursor: pointer;
  text-align: right;
  padding-top: 8px;
  border-top: 1px solid #f1f5f9;
}
.sidebar-more:hover { text-decoration: underline; }

.rating-score {
  min-width: 32px;
  font-size: 12px;
  font-weight: 700;
  color: #f59e0b;
  background: #fffbeb;
  border-radius: 4px;
  padding: 1px 5px;
  text-align: center;
  flex-shrink: 0;
}
</style>