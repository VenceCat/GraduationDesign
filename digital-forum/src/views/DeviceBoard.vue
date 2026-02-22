<template>
  <div class="device-board">
    <div class="container">
      <!-- 设备信息卡片 -->
      <div class="device-card" v-if="deviceInfo">
        <div class="device-card-inner">
          <div class="device-image">
            <img v-if="deviceInfo.imageUrl" :src="'http://localhost:8088' + deviceInfo.imageUrl" class="device-img" />
            <div v-else class="image-placeholder">{{ deviceInfo.name.charAt(0) }}</div>
          </div>
          <div class="device-details">
            <h1 class="device-name">{{ deviceInfo.name }}</h1>
            <div class="specs-grid" :class="{ 'two-col': deviceInfo.specs.length > 6 }">
              <div v-for="(s, i) in deviceInfo.specs" :key="i" class="spec-row">
                <span class="spec-key">{{ s.key }}</span>
                <span class="spec-val">{{ s.value }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div v-if="loading" class="skeleton-list">
        <div v-for="i in 3" :key="i" class="skeleton-card">
          <div class="skeleton-line" style="width:40%;height:14px;margin-bottom:10px"></div>
          <div class="skeleton-line" style="width:70%;height:20px;margin-bottom:8px"></div>
          <div class="skeleton-line" style="width:90%;height:14px"></div>
        </div>
      </div>

      <div v-else class="post-list">
        <div v-if="posts.length === 0" class="empty-state">
          <div class="empty-icon">📂</div>
          <h3>暂无相关帖子</h3>
          <p>来做第一个发布者吧！</p>
          <button class="btn-primary" @click="router.push('/create')">发布帖子</button>
        </div>

        <div
          v-for="post in posts"
          :key="post.id"
          class="post-card"
          @click="router.push(`/post/${post.id}`)"
        >
          <div class="post-header">
            <img :src="post.authorAvatar || defaultAvatar" class="avatar" @error="e => e.target.src = defaultAvatar" />
            <div class="author-info">
              <span class="author-name">{{ post.authorName }}</span>
              <span class="post-time">{{ formatTime(post.createdAt) }}</span>
            </div>
          </div>
          <h2 class="post-title">{{ post.title }}</h2>
          <p class="post-excerpt">{{ post.content }}</p>
          <div class="post-footer">
            <span class="stat-item">👁️ {{ post.viewCount || 0 }}</span>
            <span class="stat-item">❤️ {{ post.likeCount || 0 }}</span>
            <span class="stat-item">💬 {{ post.commentCount || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="back-btn-wrapper">
        <button class="back-btn" @click="router.go(-1)">← 返回</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostsByModel, getDeviceModel } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const posts = ref([])
const deviceInfo = ref(null)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const { category, brand, model } = route.params

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const diff = Date.now() - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return date.toLocaleDateString()
}

onMounted(async () => {
  try {
    const [postsRes, deviceRes] = await Promise.all([
      getPostsByModel(category, brand, model),
      getDeviceModel(category, brand, model)
    ])
    if (postsRes.data.code === 200) posts.value = postsRes.data.data
    if (deviceRes.data.code === 200) deviceInfo.value = deviceRes.data.data
  } catch (e) {
    console.error('加载失败', e)
  }
  loading.value = false
})
</script>

<style scoped>
.device-board {
  padding: 24px 0;
  min-height: 100vh;
  background: #f8fafc;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.device-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 24px;
  color: white;
  box-shadow: 0 4px 12px rgba(102,126,234,0.3);
}

.device-card-inner {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.device-image {
  flex-shrink: 0;
  max-width: 200px;
  background: rgba(255,255,255,0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 80px;
  min-height: 80px;
}

.device-img {
  max-width: 200px;
  max-height: 200px;
  width: auto;
  height: auto;
  border-radius: 16px;
  display: block;
}

.image-placeholder {
  color: white;
}

.device-details {
  flex: 1;
}

.device-name {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 16px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.specs-grid {
  display: grid;
  grid-template-columns: 1fr;
}

.specs-grid.two-col {
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.spec-row {
  display: flex;
  gap: 8px;
  padding: 6px 0;
  border-bottom: 1px solid rgba(255,255,255,0.15);
}

.spec-key {
  font-size: 13px;
  opacity: 0.8;
  white-space: nowrap;
  min-width: 70px;
  flex-shrink: 0;
}

.spec-val {
  font-size: 13px;
  font-weight: 500;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  border: 2px dashed #e2e8f0;
}

.empty-icon { font-size: 48px; margin-bottom: 12px; }
.empty-state h3 { font-size: 18px; color: #1e293b; margin-bottom: 8px; }
.empty-state p { color: #64748b; font-size: 14px; margin-bottom: 20px; }

.btn-primary {
  padding: 10px 24px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

.post-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border-color: #cbd5e1;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.author-name { font-size: 14px; font-weight: 600; color: #1e293b; }
.post-time { font-size: 12px; color: #94a3b8; }

.post-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.post-card:hover .post-title { color: #2563eb; }

.post-excerpt {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 12px;
}

.post-footer {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #94a3b8;
}

.skeleton-list { display: flex; flex-direction: column; gap: 16px; margin-bottom: 24px; }

.skeleton-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.skeleton-line {
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

.back-btn-wrapper { margin-bottom: 32px; }

.back-btn {
  padding: 10px 20px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  color: #2563eb;
  border-color: #2563eb;
}
</style>
