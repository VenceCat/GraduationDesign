<template>
  <div class="notif-page">
    <div class="container">
      <div class="notif-header">
        <h2>消息通知</h2>
        <button class="btn-read-all" @click="readAll" :disabled="!hasUnread">全部已读</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <div v-else-if="notifications.length === 0" class="empty">暂无通知</div>

      <div v-else class="notif-list">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notif-item"
          :class="{ unread: !n.isRead }"
          @click="handleClick(n)"
        >
          <img
            :src="n.actorAvatar || defaultAvatar"
            class="actor-avatar"
            @click.stop="$router.push(`/user/${n.actorId}`)"
          />
          <div class="notif-body">
            <span class="actor-name">{{ n.actorName }}</span>
            <span class="notif-text">{{ typeText(n.type) }}</span>
            <span v-if="n.targetTitle" class="target-title">「{{ n.targetTitle }}」</span>
          </div>
          <span class="notif-time">{{ formatTime(n.createdAt) }}</span>
          <span v-if="!n.isRead" class="unread-dot"></span>
        </div>
      </div>

      <div class="msg-entry">
        <router-link to="/messages" class="msg-card">
          <span class="msg-card-icon">💬</span>
          <div class="msg-card-text">
            <span class="msg-card-title">私信</span>
            <span class="msg-card-desc">查看与他人的私信对话</span>
          </div>
          <span v-if="msgUnread > 0" class="msg-unread-badge">{{ msgUnread }}</span>
          <span v-else class="msg-card-arrow">›</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getNotifications, markNotificationRead, markAllNotificationsRead, getUnreadCount } from '@/api'

const router = useRouter()
const notifications = ref([])
const loading = ref(true)
const msgUnread = ref(0)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const userId = computed(() => {
  const u = localStorage.getItem('user')
  return u ? JSON.parse(u).id : null
})

const hasUnread = computed(() => notifications.value.some(n => !n.isRead))

function typeText(type) {
  if (type === 'reply') return ' 回复了你的评论'
  if (type === 'follow') return ' 关注了你'
  if (type === 'like') return ' 点赞了你的帖子'
  if (type === 'comment') return ' 评论了你的帖子'
  return ''
}

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = Math.floor((now - d) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  return d.toLocaleDateString()
}

async function load() {
  if (!userId.value) return
  loading.value = true
  try {
    const [r1, r2] = await Promise.all([
      getNotifications(userId.value),
      getUnreadCount(userId.value)
    ])
    notifications.value = r1.data?.data ?? []
    msgUnread.value = r2.data?.data ?? 0
  } finally {
    loading.value = false
  }
}

async function handleClick(n) {
  if (!n.isRead) {
    await markNotificationRead(n.id)
    n.isRead = true
    window.dispatchEvent(new CustomEvent('unread-refresh'))
  }
  if (n.type === 'follow') {
    router.push(`/user/${n.actorId}`)
  } else if (n.targetId) {
    router.push(`/post/${n.targetId}`)
  }
}

async function readAll() {
  await markAllNotificationsRead(userId.value)
  notifications.value.forEach(n => n.isRead = true)
  window.dispatchEvent(new CustomEvent('unread-refresh'))
}

onMounted(load)
</script>

<style scoped>
.notif-page { padding: 80px 0 40px; min-height: 100vh; background: #f8fafc; }
.container { max-width: 700px; margin: 0 auto; padding: 0 16px; }
.notif-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.notif-header h2 { font-size: 20px; font-weight: 700; color: #1e293b; }
.btn-read-all { padding: 6px 14px; border: 1px solid #e2e8f0; border-radius: 6px; background: white; cursor: pointer; font-size: 13px; color: #64748b; }
.btn-read-all:disabled { opacity: 0.4; cursor: default; }
.loading, .empty { text-align: center; color: #94a3b8; padding: 40px 0; }
.notif-list { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: hidden; }
.notif-item { display: flex; align-items: center; gap: 12px; padding: 14px 16px; border-bottom: 1px solid #f1f5f9; cursor: pointer; position: relative; transition: background 0.15s; }
.notif-item:last-child { border-bottom: none; }
.notif-item:hover { background: #f8fafc; }
.notif-item.unread { background: #eff6ff; }
.actor-avatar { width: 40px; height: 40px; border-radius: 50%; flex-shrink: 0; cursor: pointer; }
.notif-body { flex: 1; font-size: 14px; color: #334155; }
.actor-name { font-weight: 600; }
.target-title { color: #2563eb; margin-left: 4px; }
.notif-time { font-size: 12px; color: #94a3b8; flex-shrink: 0; }
.unread-dot { width: 8px; height: 8px; border-radius: 50%; background: #2563eb; flex-shrink: 0; }
.msg-entry { margin-top: 16px; }
.msg-card { display: flex; align-items: center; gap: 12px; padding: 14px 16px; background: white; border: 1px solid #e2e8f0; border-radius: 12px; text-decoration: none; color: inherit; transition: box-shadow 0.2s, transform 0.2s; }
.msg-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); transform: translateY(-1px); }
.msg-card-icon { font-size: 22px; flex-shrink: 0; }
.msg-card-text { flex: 1; }
.msg-card-title { display: block; font-size: 14px; font-weight: 600; color: #1e293b; }
.msg-card-desc { display: block; font-size: 12px; color: #94a3b8; margin-top: 2px; }
.msg-card-arrow { font-size: 20px; color: #cbd5e1; }
.msg-unread-badge { background: #ef4444; color: white; border-radius: 10px; font-size: 12px; font-weight: 700; padding: 2px 8px; flex-shrink: 0; }
</style>
