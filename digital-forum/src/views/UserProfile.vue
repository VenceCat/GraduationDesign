<template>
  <div class="user-page">
    <div class="container">
      <div v-if="loading" class="loading">加载中...</div>
      <template v-else-if="profile">
        <div class="user-card">
          <div class="avatar-wrapper">
            <img :src="profile.avatar || defaultAvatar" class="user-avatar" @error="e => e.target.src = defaultAvatar" />
          </div>
          <div class="user-info">
            <h1 class="username">
              {{ profile.username }}
              <span v-if="userLevel" class="level-badge">{{ userLevel.level }}</span>
            </h1>
            <p class="join-date">📅 加入于 {{ formatDate(profile.createdAt) }}</p>
            <div class="follow-stats">
              <span>关注 <strong>{{ followCounts.following }}</strong></span>
              <span>粉丝 <strong>{{ followCounts.followers }}</strong></span>
            </div>
          </div>
          <div v-if="isLoggedIn" class="action-btns">
            <button class="btn-follow" :class="{ active: isFollowing }" @click="handleFollow" :disabled="followLoading">
              {{ isFollowing ? '✅ 已关注' : '➕ 关注' }}
            </button>
            <button class="btn-msg" @click="$router.push(`/messages/${profileId}`)">💬 私信</button>
          </div>
        </div>

        <div class="posts-section">
          <h3 class="section-title">TA的帖子 ({{ posts.length }})</h3>
          <div v-if="posts.length === 0" class="empty">暂无帖子</div>
          <div v-for="post in posts" :key="post.id" class="post-item" @click="$router.push(`/post/${post.id}`)">
            <div class="post-main">
              <h4 class="post-title">
                <span v-if="post.isTop" class="top-tag">置顶</span>
                {{ post.title }}
              </h4>
              <div class="post-meta">
                <span class="meta-tag">{{ post.categoryName }}</span>
                <span class="meta-dot">·</span>
                <span>{{ formatTime(post.createdAt) }}</span>
                <span class="meta-stats">
                  <span>👁️ {{ post.viewCount }}</span>
                  <span>💬 {{ post.commentCount }}</span>
                  <span>❤️ {{ post.likeCount }}</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      </template>
      <div v-else class="loading">用户不存在</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserInfo, getUserLevel, getFollowCounts, checkFollowing, followUser, unfollowUser, getPosts } from '@/api'

const route = useRoute()
const router = useRouter()

const profileId = computed(() => Number(route.params.id))
const currentUser = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u) : null
})
const isLoggedIn = computed(() => !!currentUser.value)

const loading = ref(true)
const profile = ref(null)
const userLevel = ref(null)
const followCounts = ref({ followers: 0, following: 0 })
const isFollowing = ref(false)
const followLoading = ref(false)
const posts = ref([])
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

onMounted(async () => {
  if (currentUser.value && currentUser.value.id === profileId.value) {
    router.replace('/user')
    return
  }
  loading.value = true
  try {
    const [infoRes, levelRes, countsRes, postsRes] = await Promise.all([
      getUserInfo(profileId.value),
      getUserLevel(profileId.value),
      getFollowCounts(profileId.value),
      getPosts()
    ])
    if (infoRes.data.code === 200) profile.value = infoRes.data.data
    if (levelRes.data.code === 200) userLevel.value = levelRes.data.data
    if (countsRes.data.code === 200) followCounts.value = countsRes.data.data
    if (postsRes.data.code === 200) {
      posts.value = postsRes.data.data.filter(p => p.authorId === profileId.value)
    }
    if (isLoggedIn.value) {
      const fr = await checkFollowing(currentUser.value.id, profileId.value)
      if (fr.data.code === 200) isFollowing.value = fr.data.data
    }
  } catch (e) { console.error(e) }
  loading.value = false
})

const handleFollow = async () => {
  followLoading.value = true
  try {
    if (isFollowing.value) {
      await unfollowUser(currentUser.value.id, profileId.value)
      isFollowing.value = false
      followCounts.value.followers--
    } else {
      await followUser(currentUser.value.id, profileId.value)
      isFollowing.value = true
      followCounts.value.followers++
    }
  } catch (e) { console.error(e) }
  followLoading.value = false
}

const formatDate = (time) => {
  if (!time) return '未知'
  return new Date(time).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long' })
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return date.toLocaleDateString()
}
</script>

<style scoped>
.user-page { padding: 32px 0; min-height: 100vh; background: #f8fafc; }
.container { max-width: 900px; margin: 0 auto; padding: 0 20px; }
.loading { text-align: center; padding: 60px 20px; color: #64748b; }

.user-card {
  display: flex;
  align-items: center;
  gap: 28px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,.04), 0 4px 12px rgba(0,0,0,.05);
}

.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0,0,0,.15);
  background: #f1f5f9;
}

.user-info { flex: 1; }

.username {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
  background: #e8f4fd;
  color: #1a73e8;
}

.join-date { font-size: 13px; color: #94a3b8; margin-bottom: 8px; }

.follow-stats { display: flex; gap: 20px; font-size: 14px; color: #64748b; }
.follow-stats strong { color: #1e293b; }

.action-btns { display: flex; flex-direction: column; gap: 8px; }

.btn-follow {
  padding: 10px 20px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all .2s;
}
.btn-follow:hover:not(:disabled) { background: #1d4ed8; }
.btn-follow.active { background: #f1f5f9; color: #64748b; border: 1px solid #e2e8f0; }
.btn-follow:disabled { opacity: .6; cursor: not-allowed; }

.btn-msg {
  padding: 10px 20px;
  background: white;
  color: #2563eb;
  border: 1px solid #bfdbfe;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all .2s;
}
.btn-msg:hover { background: #eff6ff; }

.posts-section {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,.04), 0 4px 12px rgba(0,0,0,.05);
}

.section-title { font-size: 18px; font-weight: 600; color: #1e293b; margin-bottom: 16px; }
.empty { text-align: center; padding: 40px; color: #94a3b8; }

.post-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 10px;
  border: 1px solid #f1f5f9;
  cursor: pointer;
  transition: all .2s;
  margin-bottom: 8px;
}
.post-item:hover { background: #f8fafc; border-color: #e2e8f0; transform: translateX(4px); }
.post-item:last-child { margin-bottom: 0; }

.post-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.post-item:hover .post-title { color: #2563eb; }

.top-tag { font-size: 11px; padding: 2px 6px; background: #fef2f2; color: #dc2626; border-radius: 4px; }

.post-meta { display: flex; align-items: center; gap: 8px; font-size: 13px; color: #94a3b8; flex-wrap: wrap; }
.meta-tag { font-size: 12px; padding: 2px 8px; border-radius: 4px; background: #f5f3ff; color: #8b5cf6; }
.meta-dot { color: #cbd5e1; }
.meta-stats { display: flex; gap: 10px; margin-left: auto; }
</style>
