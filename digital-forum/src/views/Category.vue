<template>
  <div class="category-page">
    <div class="container">
      <!-- 分类头部：添加渐变背景 -->
      <div class="category-header" :style="getHeaderStyle(categoryId)">
        <div class="header-content">
          <span class="category-icon">{{ categoryInfo.icon }}</span>
          <div class="category-info">
            <h1>{{ categoryInfo.name }}</h1>
            <p>
              <span class="post-count">{{ posts.length }}</span>
              <span>篇帖子</span>
            </p>
          </div>
        </div>
        <div class="header-decoration"></div>
      </div>

      <!-- 子分类（板块）选择器 -->
      <div class="subcategory-tabs">
        <button
          class="subcategory-tab"
          :class="{ active: selectedSubcategory === null }"
          @click="selectSubcategory(null)"
        >
          全部
        </button>
        <button
          v-for="sub in subcategories"
          :key="sub.id"
          class="subcategory-tab"
          :class="{ active: selectedSubcategory === sub.subKey }"
          @click="selectSubcategory(sub.subKey)"
        >
          <img v-if="sub.imageUrl" :src="'http://localhost:8088' + sub.imageUrl" class="tab-img" />
          <div v-else class="tab-img-placeholder">{{ sub.name?.charAt(0) }}</div>
          <span class="tab-name">{{ sub.name }}</span>
        </button>
      </div>

      <!-- 设备型号卡片 -->
      <div v-if="currentModels.length > 0" class="model-grid">
        <div
          v-for="model in currentModels"
          :key="model.key"
          class="model-card"
          @click="router.push(`/device/${categoryId}/${selectedSubcategory}/${model.key}`)"
        >
          <div class="model-name">{{ model.name }}</div>
          <div class="model-card-actions" @click.stop>
            <button
              class="compare-btn"
              :class="{ selected: compareList.some(m => m.id === model.id) }"
              @click="toggleCompare(model)"
              :disabled="compareList.length >= 3 && !compareList.some(m => m.id === model.id)"
            >
              {{ compareList.some(m => m.id === model.id) ? '✓ 已选' : '+ 对比' }}
            </button>
            <div class="model-arrow">→</div>
          </div>
        </div>
      </div>

      <!-- 对比栏 -->
      <div v-if="compareList.length > 0" class="compare-bar">
        <span class="compare-bar-label">已选 {{ compareList.length }}/3：</span>
        <span v-for="m in compareList" :key="m.id" class="compare-tag">
          {{ m.name }}
          <button @click="toggleCompare(m)">×</button>
        </span>
        <button class="compare-go-btn" @click="goCompare" :disabled="compareList.length < 2">
          开始对比
        </button>
      </div>

      <!-- 骨架屏加载 -->
      <div v-if="loading" class="skeleton-list">
        <div v-for="i in 3" :key="i" class="skeleton-card">
          <div class="skeleton-header">
            <div class="skeleton-avatar"></div>
            <div class="skeleton-meta">
              <div class="skeleton-line short"></div>
              <div class="skeleton-line"></div>
            </div>
          </div>
          <div class="skeleton-title"></div>
          <div class="skeleton-content"></div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div v-else class="post-list">
        <div v-if="posts.length === 0" class="empty-state">
          <div class="empty-icon">📂</div>
          <h3>该分类暂无帖子</h3>
          <p>来做第一个发布者吧！</p>
          <button class="btn-primary" @click="router.push('/create')">
            发布帖子
          </button>
        </div>

        <div 
          v-for="post in posts" 
          :key="post.id" 
          class="post-card"
          @click="goToDetail(post.id)"
        >
          <div class="post-header">
            <img :src="post.authorAvatar || defaultAvatar" class="avatar" @error="handleAvatarError" />
            <div class="author-info">
              <span class="author-name">{{ post.authorName }}</span>
              <span class="post-meta">
                <span class="time">{{ formatTime(post.createdAt) }}</span>
              </span>
            </div>
          </div>
          
          <h2 class="post-title">{{ post.title }}</h2>
          <p class="post-excerpt">{{ post.content }}</p>
          
          <div class="post-footer">
            <div class="post-stats">
              <span class="stat-item">
                <span class="stat-icon">👁️</span>
                <span class="stat-num">{{ formatNumber(post.viewCount) }}</span>
              </span>
              <span class="stat-item">
                <span class="stat-icon">❤️</span>
                <span class="stat-num">{{ formatNumber(post.likeCount) }}</span>
              </span>
              <span class="stat-item">
                <span class="stat-icon">💬</span>
                <span class="stat-num">{{ formatNumber(post.commentCount) }}</span>
              </span>
            </div>
            <span class="read-more">阅读全文 →</span>
          </div>
        </div>
      </div>

      <!-- 返回按钮：移到顶部统一风格 -->
      <div class="back-btn-wrapper">
        <button class="back-btn" @click="router.push('/')">
          <span class="icon">←</span>
          <span>返回首页</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostsByCategory, getPostsByCategoryAndSubcategory, getDeviceModels, getSubcategories } from '@/api'

const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(true)
const posts = ref([])
const selectedSubcategory = ref(null)
const currentModels = ref([])
const subcategories = ref([])
const compareList = ref([])

// 常量
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const categories = {
  phone: { name: '手机数码', icon: '📱', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  laptop: { name: '笔记本电脑', icon: '💻', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  camera: { name: '摄影器材', icon: '📷', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  audio: { name: '音频设备', icon: '🎧', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  smart: { name: '智能穿戴', icon: '⌚', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
}

// 计算属性
const categoryId = computed(() => route.params.id)

const categoryInfo = computed(() => {
  return categories[categoryId.value] || {
    name: '未知分类',
    icon: '📁',
    color: 'linear-gradient(135deg, #cbd5e1 0%, #94a3b8 100%)'
  }
})


// 方法
const getHeaderStyle = (id) => {
  const cat = categories[id]
  return {
    background: cat?.color || categories.phone.color
  }
}

const loadPosts = async () => {
  loading.value = true
  try {
    let res
    if (selectedSubcategory.value) {
      // 加载指定子分类的帖子
      res = await getPostsByCategoryAndSubcategory(categoryId.value, selectedSubcategory.value)
    } else {
      // 加载所有帖子
      res = await getPostsByCategory(categoryId.value)
    }
    if (res.data.code === 200) {
      posts.value = res.data.data
    }
  } catch (error) {
    console.error('加载帖子失败', error)
  }
  loading.value = false
}

const selectSubcategory = async (subcategoryId) => {
  selectedSubcategory.value = subcategoryId
  currentModels.value = []
  if (subcategoryId) {
    try {
      const res = await getDeviceModels(categoryId.value, subcategoryId)
      if (res.data.code === 200) currentModels.value = res.data.data
    } catch (e) { console.error(e) }
  }
  loadPosts()
}

const goToDetail = (id) => {
  router.push(`/post/${id}`)
}

const toggleCompare = (model) => {
  const idx = compareList.value.findIndex(m => m.id === model.id)
  if (idx >= 0) {
    compareList.value.splice(idx, 1)
  } else if (compareList.value.length < 3) {
    compareList.value.push(model)
  }
}

const goCompare = () => {
  const ids = compareList.value.map(m => m.id).join(',')
  router.push(`/compare?ids=${ids}`)
}

const handleAvatarError = (e) => {
  e.target.src = defaultAvatar
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return date.toLocaleDateString()
}

// 监听路由变化
watch(categoryId, async (id) => {
  window.scrollTo(0, 0)
  selectedSubcategory.value = null
  currentModels.value = []
  subcategories.value = []
  if (id) {
    const r = await getSubcategories(id)
    if (r.data.code === 200) subcategories.value = r.data.data
  }
  loadPosts()
}, { immediate: true })
</script>

<style scoped>
.category-page {
  padding: 24px 0;
  min-height: 100vh;
  background: #f8fafc;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 分类头部：渐变背景风格 */
.category-header {
  position: relative;
  display: flex;
  align-items: center;
  gap: 20px;
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 32px;
  overflow: hidden;
  color: white;
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.2) inset;
}

.header-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 20px;
}

.category-icon {
  font-size: 56px;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.2));
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.category-info h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 6px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.category-info p {
  font-size: 15px;
  opacity: 0.95;
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-count {
  font-weight: 700;
  font-size: 18px;
}

.header-decoration {
  position: absolute;
  right: -20px;
  top: -20px;
  width: 150px;
  height: 150px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  backdrop-filter: blur(10px);
}

/* ========== 子分类选择器 ========== */
.subcategory-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px;
  background: white;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  box-shadow:
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
  flex-wrap: wrap;
}

.subcategory-tabs::-webkit-scrollbar {
  height: 6px;
}

.subcategory-tabs::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}

.subcategory-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  background: #f8fafc;
  border: 2px solid transparent;
  border-radius: 10px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  font-weight: 500;
}

.subcategory-tab:hover {
  background: #f1f5f9;
  color: #1e293b;
  transform: translateY(-2px);
}

.subcategory-tab.active {
  background: #2563eb;
  color: white;
  border-color: #2563eb;
  box-shadow:
    0 2px 8px rgba(37, 99, 235, 0.3),
    0 4px 12px rgba(37, 99, 235, 0.2);
}

.tab-img {
  width: 20px;
  height: 20px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.tab-img-placeholder {
  width: 20px;
  height: 20px;
  background: #e2e8f0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  flex-shrink: 0;
}

.subcategory-tab .tab-name {
  font-size: 14px;
}

/* 设备型号卡片网格 */
.model-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.model-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.model-card:hover {
  border-color: #2563eb;
  color: #2563eb;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37,99,235,0.15);
}

.model-name {
  font-size: 14px;
  font-weight: 500;
  color: inherit;
}

.model-arrow {
  font-size: 14px;
  opacity: 0.5;
  transition: transform 0.2s;
}

.model-card:hover .model-arrow {
  opacity: 1;
  transform: translateX(3px);
}

/* 骨架屏 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.skeleton-header {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.skeleton-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.skeleton-line {
  height: 12px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
  width: 60%;
}

.skeleton-line.short {
  width: 30%;
}

.skeleton-title {
  height: 20px;
  width: 50%;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
  margin-bottom: 12px;
}

.skeleton-content {
  height: 14px;
  width: 80%;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

/* 帖子列表 */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 32px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  border: 2px dashed #e2e8f0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-state h3 {
  font-size: 18px;
  color: #1e293b;
  margin-bottom: 8px;
  font-weight: 600;
}

.empty-state p {
  color: #64748b;
  font-size: 14px;
  margin-bottom: 24px;
}

.btn-primary {
  padding: 10px 24px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.btn-primary:hover {
  background: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
}

/* 帖子卡片：统一阴影 */
.post-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
}

.post-card:hover {
  border-color: #cbd5e1;
  transform: translateY(-2px);
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  background: #f1f5f9;
  border: 2px solid white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.post-meta {
  font-size: 13px;
  color: #94a3b8;
}

.time {
  display: flex;
  align-items: center;
  gap: 6px;
}

.post-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 10px;
  line-height: 1.4;
  transition: color 0.2s;
}

.post-card:hover .post-title {
  color: #2563eb;
}

.post-excerpt {
  font-size: 14px;
  color: #64748b;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 16px;
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.post-stats {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #94a3b8;
  transition: color 0.2s;
}

.stat-icon {
  font-size: 14px;
}

.stat-num {
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.read-more {
  font-size: 13px;
  color: #2563eb;
  font-weight: 600;
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.3s ease;
}

.post-card:hover .read-more {
  opacity: 1;
  transform: translateX(0);
}

.post-card:hover .stat-item {
  color: #64748b;
}

/* 返回按钮：统一样式 */
.back-btn-wrapper {
  margin-top: 0;
  margin-bottom: 32px;
  display: flex;
  justify-content: flex-start;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 
    0 1px 2px rgba(0, 0, 0, 0.04),
    0 2px 6px rgba(0, 0, 0, 0.04),
    0 0 0 1px rgba(0, 0, 0, 0.01);
}

.back-btn:hover {
  background: #f8fafc;
  color: #2563eb;
  border-color: #2563eb;
  transform: translateX(-2px);
  box-shadow: 
    0 2px 4px rgba(0, 0, 0, 0.06),
    0 6px 12px rgba(0, 0, 0, 0.08);
}

.back-btn .icon {
  transition: transform 0.2s;
}

.back-btn:hover .icon {
  transform: translateX(-2px);
}

/* 响应式 */
@media (max-width: 640px) {
  .category-header {
    padding: 24px;
    border-radius: 16px;
  }
  
  .category-icon {
    font-size: 40px;
  }
  
  .category-info h1 {
    font-size: 22px;
  }
  
  .post-card {
    padding: 20px;
  }
  
  .post-title {
    font-size: 17px;
  }
  
  .read-more {
    display: none;
  }
}

/* 对比功能 */
.model-card-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}
.compare-btn {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}
.compare-btn.selected { background: #2563eb; color: white; border-color: #2563eb; }
.compare-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.compare-bar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  background: white;
  border-top: 1px solid #e2e8f0;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  z-index: 200;
  box-shadow: 0 -4px 12px rgba(0,0,0,0.08);
}
.compare-bar-label { font-size: 14px; color: #64748b; font-weight: 500; }
.compare-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #eff6ff;
  border-radius: 20px;
  font-size: 13px;
  color: #2563eb;
}
.compare-tag button { background: none; border: none; cursor: pointer; color: #94a3b8; font-size: 14px; line-height: 1; }
.compare-go-btn {
  margin-left: auto;
  padding: 8px 20px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  font-weight: 500;
}
.compare-go-btn:disabled { background: #94a3b8; cursor: not-allowed; }
</style>