<template>
  <article class="post-card" @click="goToDetail">
    <div class="post-header">
      <img :src="post.author?.avatar || defaultAvatar" class="author-avatar" @error="handleAvatarError" />
      <div class="author-info">
        <span class="author-name">{{ post.author?.name || '未知用户' }}</span>
        <span class="post-meta">
          <span class="category-tag" :style="{ background: getCategoryColor(post.category) }">
            {{ post.categoryName }}
          </span>
          <span class="post-time">{{ post.time }}</span>
        </span>
      </div>
    </div>

    <div class="post-body">
      <h2 class="post-title">{{ post.title }}</h2>
      <p class="post-excerpt">{{ post.excerpt }}</p>
      
      <div v-if="post.images && post.images.length" class="post-images">
        <img 
          v-for="(img, index) in post.images.slice(0, 3)" 
          :key="index"
          :src="img"
          class="preview-img"
          loading="lazy"
        />
      </div>
    </div>

    <div class="post-footer">
      <div class="stat-item">
        <span class="stat-icon">❤️</span>
        <span class="stat-num">{{ formatNumber(post.likes) }}</span>
      </div>
      <div class="stat-item">
        <span class="stat-icon">💬</span>
        <span class="stat-num">{{ formatNumber(post.comments) }}</span>
      </div>
      <div class="stat-item">
        <span class="stat-icon">👁️</span>
        <span class="stat-num">{{ formatNumber(post.views) }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  post: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const getCategoryColor = (category) => {
  const colors = {
    phone: 'var(--tag-phone)',
    laptop: 'var(--tag-laptop)',
    camera: 'var(--tag-camera)',
    audio: 'var(--tag-audio)',
    smart: 'var(--tag-smart)'
  }
  return colors[category] || 'var(--primary-color)'
}

const goToDetail = () => {
  if (props.post?.id) {
    router.push(`/post/${props.post.id}`)
  }
}

const handleAvatarError = (e) => {
  e.target.src = defaultAvatar
}

const formatNumber = (num) => {
  if (!num) return 0
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num
}
</script>

<style scoped>
.post-card {
  background: white;
  border: 1px solid var(--border-color, #e2e8f0);
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  /* 统一的三层柔和阴影 */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
}

.post-card:hover {
  border-color: var(--primary-light, #cbd5e1);
  transform: translateY(-4px);
  /* hover 时阴影加深 */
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

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  background: var(--bg-color, #f1f5f9);
  border: 2px solid white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary, #1e293b);
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: white;
  font-weight: 500;
}

.post-time {
  font-size: 12px;
  color: var(--text-muted, #94a3b8);
}

.post-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary, #1e293b);
  margin-bottom: 8px;
  line-height: 1.4;
  transition: color 0.2s;
}

.post-card:hover .post-title {
  color: var(--primary-color, #2563eb);
}

.post-excerpt {
  font-size: 14px;
  color: var(--text-secondary, #64748b);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-images {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.preview-img {
  width: 120px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  background: var(--bg-color, #f1f5f9);
  transition: transform 0.2s;
}

.preview-img:hover {
  transform: scale(1.02);
}

.post-footer {
  display: flex;
  gap: 20px;
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid var(--border-light, #f1f5f9);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-muted, #64748b);
  transition: color 0.2s;
}

.stat-icon {
  font-size: 14px;
  opacity: 0.8;
}

.stat-num {
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

.post-card:hover .stat-item {
  color: var(--text-secondary, #475569);
}
</style>