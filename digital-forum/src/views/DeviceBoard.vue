<template>
  <div class="device-board">
    <div class="container">
      <div class="back-btn-wrapper">
        <button class="back-btn" @click="router.go(-1)">← 返回</button>
      </div>

      <!-- 设备信息卡片 -->
      <div class="device-card" v-if="deviceInfo">
        <div class="device-card-inner">
          <div class="device-image">
            <img v-if="deviceInfo.imageUrl" :src="'http://localhost:8088' + deviceInfo.imageUrl" class="device-img" />
            <div v-else class="image-placeholder">{{ deviceInfo.name.charAt(0) }}</div>
          </div>
          <div class="device-details">
            <div class="device-name-row">
              <h1 class="device-name">{{ deviceInfo.name }}</h1>
              <button
                v-if="otherModels.length > 0"
                class="compare-trigger-btn"
                :class="{ active: showCompare }"
                @click="showCompare = !showCompare"
              >
                ⇄ 对比参数
              </button>
            </div>
            <div class="specs-grid" :class="{ 'two-col': deviceInfo.specs.length > 6 }">
              <div v-for="(s, i) in deviceInfo.specs" :key="i" class="spec-row">
                <span class="spec-key">{{ s.key }}</span>
                <span class="spec-val">{{ s.value }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 对比选择区 -->
        <div v-if="showCompare && otherModels.length > 0" class="compare-section">
          <div class="compare-section-header">
            <span class="compare-section-title">与同类型设备对比</span>
            <span class="compare-section-hint">最多再选 {{ 2 - compareList.length }} 款</span>
          </div>
          <div class="compare-model-list">
            <button
              v-for="m in otherModels"
              :key="m.id"
              class="compare-chip"
              :class="{ selected: compareList.some(c => c.id === m.id) }"
              :disabled="compareList.length >= 2 && !compareList.some(c => c.id === m.id)"
              @click="toggleCompare(m)"
            >
              {{ m.name }}
            </button>
          </div>
          <button
            v-if="compareList.length > 0"
            class="compare-go-btn"
            @click="goCompare"
          >
            开始对比（已选 {{ compareList.length + 1 }} 款）→
          </button>
        </div>
      </div>

      <!-- 产品评分 -->
      <div v-if="deviceInfo" class="rating-card">
        <div class="rating-card-title">产品评分</div>
        <div class="rating-aggregate">
          <span class="rating-avg-num">{{ ratingCount > 0 ? rating : '—' }}</span>
          <div class="rating-aggregate-right">
            <div class="stars-display">
              <span v-for="i in 5" :key="i" class="star-display" :class="{ filled: i <= Math.round(rating) }">★</span>
            </div>
            <span class="rating-count-text">{{ ratingCount > 0 ? ratingCount + ' 人评分' : '暂无评分' }}</span>
          </div>
        </div>
        <div class="rating-divider"></div>
        <div class="rating-user-area">
          <span class="rating-user-label">{{ userScore > 0 && !pendingScore ? '你的评分：' : '点击星星评分：' }}</span>
          <span class="stars-interactive">
            <span
              v-for="i in 5" :key="i"
              class="star-interactive"
              :class="{ filled: i <= (hoverScore || pendingScore || userScore) }"
              @click="pendingScore = i"
              @mouseenter="hoverScore = i"
              @mouseleave="hoverScore = 0"
            >★</span>
          </span>
          <span v-if="userScore > 0 && !pendingScore" class="user-score-badge">已评 {{ userScore }} 星</span>
          <button v-if="reviews.length > 0 && !pendingScore" class="view-reviews-btn" @click="showReviews = true">查看用户评价 ({{ reviews.length }})</button>
        </div>
        <div v-if="pendingScore" class="comment-area">
          <textarea v-model="reviewComment" placeholder="分享你的使用体验（选填）" class="comment-input" rows="3"></textarea>
          <div class="comment-actions">
            <button class="cancel-btn" @click="pendingScore = 0; reviewComment = ''">取消</button>
            <button class="submit-btn" @click="submitRating">提交评价</button>
          </div>
        </div>
      </div>

      <!-- 用户评价弹窗 -->
      <teleport to="body">
        <div v-if="showReviews" class="modal-overlay" @click.self="showReviews = false">
          <div class="modal-box">
            <div class="modal-header">
              <span class="modal-title">用户评价 ({{ reviews.length }})</span>
              <button class="modal-close" @click="showReviews = false">✕</button>
            </div>
            <div class="modal-body">
              <div v-if="reviews.length === 0" class="modal-empty">暂无评价</div>
              <div v-for="r in reviews" :key="r.id" class="review-item">
                <img :src="r.avatar || defaultAvatar" class="review-avatar" @error="e => e.target.src = defaultAvatar" />
                <div class="review-content">
                  <div class="review-header">
                    <span class="review-username">{{ r.username }}</span>
                    <span class="review-stars">
                      <span v-for="i in 5" :key="i" class="review-star" :class="{ filled: i <= r.score }">★</span>
                    </span>
                    <span class="review-date">{{ formatTime(r.createdAt) }}</span>
                  </div>
                  <p class="review-text">{{ r.comment }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </teleport>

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

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPostsByModel, getDeviceModel, getDeviceRating, rateDevice, getDeviceModelsByCategory } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const posts = ref([])
const deviceInfo = ref(null)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const rating = ref(0)
const ratingCount = ref(0)
const userScore = ref(0)
const hoverScore = ref(0)
const pendingScore = ref(0)
const reviewComment = ref('')
const reviews = ref([])
const showReviews = ref(false)
const otherModels = ref([])
const compareList = ref([])
const showCompare = ref(false)

const toggleCompare = (m) => {
  const idx = compareList.value.findIndex(c => c.id === m.id)
  if (idx >= 0) compareList.value.splice(idx, 1)
  else if (compareList.value.length < 2) compareList.value.push(m)
}

const goCompare = () => {
  const ids = [deviceInfo.value.id, ...compareList.value.map(m => m.id)].join(',')
  router.push(`/compare?ids=${ids}`)
}

const { category, brand, model } = route.params

const currentUser = () => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
}

const loadRating = async (deviceId) => {
  const user = currentUser()
  try {
    const res = await getDeviceRating(deviceId, user?.id || null)
    if (res.data.code === 200) {
      rating.value = res.data.average
      ratingCount.value = res.data.count
      userScore.value = res.data.userScore || 0
      reviews.value = res.data.reviews || []
    }
  } catch (e) {}
}

const submitRating = async () => {
  const user = currentUser()
  if (!user) { router.push('/login'); return }
  if (!deviceInfo.value?.id || !pendingScore.value) return
  try {
    await rateDevice(deviceInfo.value.id, user.id, pendingScore.value, reviewComment.value || null)
    userScore.value = pendingScore.value
    pendingScore.value = 0
    reviewComment.value = ''
    await loadRating(deviceInfo.value.id)
  } catch (e) {}
}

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
    const [postsRes, deviceRes, modelsRes] = await Promise.all([
      getPostsByModel(category, brand, model),
      getDeviceModel(category, brand, model),
      getDeviceModelsByCategory(category)
    ])
    if (postsRes.data.code === 200) posts.value = postsRes.data.data
    if (deviceRes.data.code === 200) {
      deviceInfo.value = deviceRes.data.data
      if (deviceInfo.value?.id) await loadRating(deviceInfo.value.id)
    }
    if (modelsRes.data.code === 200) {
      // 排除当前机型
      otherModels.value = modelsRes.data.data.filter(m => m.key !== model)
    }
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
  border-radius: 12px;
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
  border-radius: 12px;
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
  border-radius: 12px;
  display: block;
}

.image-placeholder {
  color: white;
}

.device-details {
  flex: 1;
}

.device-name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.device-name {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.compare-trigger-btn {
  padding: 5px 14px;
  border-radius: 20px;
  border: 1px solid rgba(255,255,255,0.5);
  background: rgba(255,255,255,0.15);
  color: rgba(255,255,255,0.9);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}
.compare-trigger-btn:hover {
  background: rgba(255,255,255,0.28);
  border-color: rgba(255,255,255,0.8);
}
.compare-trigger-btn.active {
  background: white;
  color: #6d28d9;
  border-color: white;
  font-weight: 600;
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
  border-radius: 12px;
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
  border-radius: 12px;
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
  border-radius: 12px;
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
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  color: #2563eb;
  border-color: #2563eb;
}

.rating-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.rating-card-title { font-size: 15px; font-weight: 600; color: #1e293b; margin-bottom: 14px; }
.rating-aggregate { display: flex; align-items: center; gap: 16px; }
.rating-avg-num { font-size: 48px; font-weight: 700; color: #f59e0b; line-height: 1; }
.rating-aggregate-right { display: flex; flex-direction: column; gap: 4px; }
.stars-display { display: flex; gap: 3px; }
.star-display { font-size: 20px; color: #d1d5db; }
.star-display.filled { color: #f59e0b; }
.rating-count-text { font-size: 13px; color: #94a3b8; }
.rating-divider { height: 1px; background: #f1f5f9; margin: 14px 0; }
.rating-user-area { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.rating-user-label { font-size: 14px; color: #64748b; }
.stars-interactive { display: flex; gap: 4px; }
.star-interactive {
  font-size: 28px;
  color: #d1d5db;
  cursor: pointer;
  transition: color 0.15s, transform 0.15s;
  line-height: 1;
}
.star-interactive.filled { color: #f59e0b; }
.star-interactive:hover { transform: scale(1.2); color: #f59e0b; }
.user-score-badge {
  padding: 3px 10px;
  background: #fef3c7;
  color: #92400e;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}
.comment-area { margin-top: 12px; }
.comment-input {
  width: 100%; padding: 10px 12px; border: 1px solid #e2e8f0; border-radius: 8px;
  font-size: 14px; resize: vertical; outline: none; box-sizing: border-box;
}
.comment-input:focus { border-color: #2563eb; }
.comment-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px; }
.cancel-btn { padding: 7px 16px; background: white; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 13px; color: #64748b; cursor: pointer; }
.submit-btn { padding: 7px 16px; background: #2563eb; border: none; border-radius: 8px; font-size: 13px; color: white; cursor: pointer; font-weight: 500; }
.submit-btn:hover { background: #1d4ed8; }

.view-reviews-btn {
  margin-left: auto; padding: 5px 14px; background: #eff6ff; color: #2563eb;
  border: 1px solid #bfdbfe; border-radius: 20px; font-size: 13px; cursor: pointer;
}
.view-reviews-btn:hover { background: #dbeafe; }

.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.45);
  z-index: 2000; display: flex; align-items: center; justify-content: center;
}
.modal-box {
  background: white; border-radius: 14px; width: 520px; max-width: 92vw;
  max-height: 80vh; display: flex; flex-direction: column; box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.modal-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 20px; border-bottom: 1px solid #e2e8f0; flex-shrink: 0;
}
.modal-title { font-size: 16px; font-weight: 600; color: #1e293b; }
.modal-close { background: none; border: none; font-size: 18px; color: #94a3b8; cursor: pointer; padding: 2px 6px; }
.modal-close:hover { color: #1e293b; }
.modal-body { overflow-y: auto; padding: 8px 20px 20px; }
.modal-empty { text-align: center; padding: 40px; color: #94a3b8; }
.review-item { display: flex; gap: 12px; padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.review-item:last-child { border-bottom: none; padding-bottom: 0; }
.review-avatar { width: 36px; height: 36px; border-radius: 50%; flex-shrink: 0; }
.review-content { flex: 1; min-width: 0; }
.review-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; flex-wrap: wrap; }
.review-username { font-size: 14px; font-weight: 600; color: #1e293b; }
.review-stars { display: flex; gap: 1px; }
.review-star { font-size: 13px; color: #d1d5db; }
.review-star.filled { color: #f59e0b; }
.review-date { font-size: 12px; color: #94a3b8; margin-left: auto; }
.review-text { font-size: 14px; color: #475569; line-height: 1.6; margin: 0; }

/* 对比区域 */
.compare-section {
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid rgba(255,255,255,0.25);
}
.compare-section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.compare-section-title {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255,255,255,0.95);
}
.compare-section-hint {
  font-size: 12px;
  color: rgba(255,255,255,0.6);
}
.compare-model-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}
.compare-chip {
  padding: 5px 14px;
  border-radius: 20px;
  border: 1px solid rgba(255,255,255,0.4);
  background: rgba(255,255,255,0.12);
  color: rgba(255,255,255,0.9);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}
.compare-chip:hover:not(:disabled) {
  background: rgba(255,255,255,0.25);
  border-color: rgba(255,255,255,0.7);
}
.compare-chip.selected {
  background: white;
  color: #6d28d9;
  border-color: white;
  font-weight: 600;
}
.compare-chip:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}
.compare-go-btn {
  padding: 8px 20px;
  background: white;
  color: #6d28d9;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}
.compare-go-btn:hover {
  background: #f5f3ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}
</style>
