<template>
  <div class="home-page">
    <div class="container">
      <div v-if="loading" class="loading-skeleton">
        <div v-for="i in 8" :key="i" class="skeleton-card">
          <div class="skeleton-cover"></div>
          <div class="skeleton-body">
            <div class="skeleton-title"></div>
            <div class="skeleton-text"></div>
          </div>
        </div>
      </div>
      <template v-else>
        <div v-if="followingUsers.length === 0" class="empty-state">
          <div class="empty-icon">👥</div>
          <p>还没有关注任何人</p>
          <button class="publish-btn" @click="$router.push('/')">去首页逛逛</button>
        </div>
        <div v-else-if="groupedFeed.length === 0" class="empty-state">
          <div class="empty-icon">📝</div>
          <p>关注的人还没有发帖</p>
          <button class="publish-btn" @click="$router.push('/')">去首页逛逛</button>
        </div>
        <div v-else class="feed-groups">
          <div v-for="group in groupedFeed" :key="group.user.id" class="user-group">
            <div class="group-header" @click="$router.push(`/user/${group.user.id}`)">
              <img :src="group.user.avatar || defaultAvatar" class="group-avatar" />
              <span class="group-username">{{ group.user.username }}</span>
              <span class="group-count">{{ group.posts.length }} 篇帖子</span>
            </div>
            <div class="group-posts">
              <div
                v-for="post in group.posts"
                :key="post.id"
                class="post-card"
                @click="$router.push(`/post/${post.id}`)"
              >
                <div class="post-cover" :style="getCoverStyle(post)">
                  <span class="category-tag">{{ post.categoryName }}</span>
                  <div class="cover-overlay"><span class="view-text">点击查看</span></div>
                </div>
                <div class="post-body">
                  <h3 class="post-title">{{ post.title }}</h3>
                  <p class="post-excerpt">{{ post.content }}</p>
                </div>
                <div class="post-footer">
                  <div class="stats">
                    <span class="stat-item"><span class="stat-icon">👁️</span><span class="stat-num">{{ formatNumber(post.viewCount) }}</span></span>
                    <span class="stat-item"><span class="stat-icon">❤️</span><span class="stat-num">{{ formatNumber(post.likeCount) }}</span></span>
                    <span class="stat-item"><span class="stat-icon">💬</span><span class="stat-num">{{ formatNumber(post.commentCount) }}</span></span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPosts, getFollowing } from '@/api'

const router = useRouter()
const loading = ref(true)
const followingUsers = ref([])
const feedPosts = ref([])
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const groupedFeed = computed(() => {
  return followingUsers.value
    .map(user => ({
      user,
      posts: feedPosts.value.filter(p => p.authorId === user.id)
    }))
    .filter(g => g.posts.length > 0)
})

const categoryColors = {
  phone: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  laptop: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  camera: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  audio: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  smart: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  default: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
}

const getCoverStyle = (post) => {
  if (post.images && post.images.trim()) {
    const img = post.images.split(',').filter(i => i.trim())[0]
    if (img) {
      const url = img.startsWith('http') ? img : `http://localhost:8088${img}`
      return { backgroundImage: `url(${url})`, backgroundSize: 'cover', backgroundPosition: 'center' }
    }
  }
  return { background: categoryColors[post.category] || categoryColors.default }
}

const formatNumber = (num) => {
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num
}

onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) { router.push('/login'); return }
  const { id } = JSON.parse(userStr)
  try {
    const [followRes, postsRes] = await Promise.all([getFollowing(id), getPosts()])
    if (followRes.data.code === 200) {
      followingUsers.value = followRes.data.data || []
      const ids = followingUsers.value.map(u => u.id)
      if (postsRes.data.code === 200 && ids.length > 0) {
        feedPosts.value = postsRes.data.data
          .filter(p => ids.includes(p.authorId))
          .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      }
    }
  } catch (e) { console.error(e) }
  loading.value = false
})
</script>

<style scoped>
.home-page { padding: 24px 0; min-height: 100vh; background: #f8fafc; }
.container { max-width: 1200px; margin: 0 auto; padding: 0 20px; }
.feed-groups { display: flex; flex-direction: column; gap: 32px; }
.user-group { background: white; border: 1px solid #e2e8f0; border-radius: 12px; overflow: hidden; }
.group-header {
  display: flex; align-items: center; gap: 10px;
  padding: 14px 20px; border-bottom: 1px solid #f1f5f9;
  cursor: pointer; background: #fafafa;
}
.group-header:hover { background: #f1f5f9; }
.group-avatar { width: 32px; height: 32px; border-radius: 50%; }
.group-username { font-size: 15px; font-weight: 600; color: #1e293b; }
.group-count { font-size: 12px; color: #94a3b8; margin-left: auto; }
.group-posts { display: grid; grid-template-columns: repeat(4, 1fr); gap: 0; }
.group-posts .post-card { border-radius: 0; border: none; border-right: 1px solid #f1f5f9; border-bottom: 1px solid #f1f5f9; box-shadow: none; }
.group-posts .post-card:hover { transform: none; box-shadow: none; background: #f8fafc; }
@media (max-width: 1100px) { .group-posts { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .group-posts { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 480px) { .group-posts { grid-template-columns: 1fr; } }

.post-card { background: white; border: 1px solid #e2e8f0; border-radius: 12px; overflow: hidden; cursor: pointer; transition: all 0.3s cubic-bezier(0.4,0,0.2,1); display: flex; flex-direction: column; box-shadow: 0 1px 3px rgba(0,0,0,0.04), 0 4px 12px rgba(0,0,0,0.05), 0 0 0 1px rgba(0,0,0,0.02); }
.post-card:hover { border-color: #cbd5e1; transform: translateY(-4px); box-shadow: 0 4px 12px rgba(0,0,0,0.08), 0 16px 32px rgba(0,0,0,0.1), 0 0 0 1px rgba(0,0,0,0.03); }
.post-cover { height: 140px; display: flex; align-items: center; justify-content: center; position: relative; overflow: hidden; }
.cover-overlay { position: absolute; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; }
.post-card:hover .cover-overlay { opacity: 1; }
.view-text { color: white; font-size: 13px; font-weight: 500; padding: 6px 14px; border: 1px solid rgba(255,255,255,0.5); border-radius: 20px; backdrop-filter: blur(4px); transform: translateY(10px); transition: transform 0.3s; }
.post-card:hover .view-text { transform: translateY(0); }
.category-tag { padding: 6px 14px; background: rgba(255,255,255,0.25); color: white; border-radius: 20px; font-size: 12px; font-weight: 500; backdrop-filter: blur(4px); border: 1px solid rgba(255,255,255,0.3); z-index: 1; }
.post-body { padding: 16px; flex: 1; display: flex; flex-direction: column; }
.post-title { font-size: 15px; font-weight: 600; color: #1e293b; margin-bottom: 8px; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; transition: color 0.2s; }
.post-card:hover .post-title { color: #2563eb; }
.post-excerpt { font-size: 13px; color: #64748b; line-height: 1.6; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; flex: 1; }
.post-footer { padding: 14px 16px; border-top: 1px solid #f1f5f9; display: flex; align-items: center; justify-content: space-between; background: #fafafa; }
.author { display: flex; align-items: center; gap: 8px; min-width: 0; flex: 1; }
.avatar { width: 26px; height: 26px; border-radius: 50%; background: #e2e8f0; flex-shrink: 0; border: 2px solid white; box-shadow: 0 1px 2px rgba(0,0,0,0.1); }
.author-name { font-size: 12px; color: #475569; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-weight: 500; }
.stats { display: flex; gap: 12px; flex-shrink: 0; }
.stat-item { display: flex; align-items: center; gap: 3px; font-size: 11px; color: #94a3b8; }
.stat-icon { font-size: 12px; opacity: 0.7; }
.stat-num { font-weight: 500; }

.empty-state { text-align: center; padding: 80px 20px; background: white; border-radius: 12px; border: 2px dashed #e2e8f0; }
.empty-icon { font-size: 48px; margin-bottom: 16px; opacity: 0.5; }
.empty-state p { color: #64748b; font-size: 15px; margin-bottom: 20px; }
.publish-btn { padding: 10px 24px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 14px; font-weight: 500; cursor: pointer; }
.publish-btn:hover { background: #1d4ed8; }

.loading-skeleton { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.skeleton-card { background: white; border-radius: 12px; overflow: hidden; border: 1px solid #e2e8f0; }
.skeleton-cover { height: 120px; background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%); background-size: 200% 100%; animation: shimmer 1.5s infinite; }
.skeleton-body { padding: 14px; }
.skeleton-title { height: 16px; background: #f1f5f9; border-radius: 4px; margin-bottom: 8px; width: 80%; animation: shimmer 1.5s infinite; }
.skeleton-text { height: 12px; background: #f1f5f9; border-radius: 4px; width: 60%; animation: shimmer 1.5s infinite; }
@keyframes shimmer { 0% { background-position: -200% 0; } 100% { background-position: 200% 0; } }
</style>
