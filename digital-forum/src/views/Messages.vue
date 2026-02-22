<template>
  <div class="msg-page">
    <div class="msg-container">
      <!-- 左侧会话列表 -->
      <div class="conv-list">
        <div class="conv-header">私信</div>
        <div v-if="conversations.length === 0" class="conv-empty">暂无会话</div>
        <div
          v-for="c in conversations" :key="c.userId"
          class="conv-item" :class="{ active: activeId === c.userId }"
          @click="openConv(c)"
        >
          <img :src="c.avatar || defaultAvatar" class="conv-avatar" />
          <div class="conv-info">
            <div class="conv-name">{{ c.username }}</div>
            <div class="conv-last">{{ c.lastMessage || '' }}</div>
          </div>
          <span v-if="c.unread > 0" class="unread-badge">{{ c.unread }}</span>
        </div>
      </div>

      <!-- 右侧聊天区 -->
      <div class="chat-area">
        <template v-if="activeId">
          <div class="chat-header">{{ activeName }}</div>
          <div class="chat-messages" ref="msgBox">
            <div v-for="m in messages" :key="m.id"
              class="msg-row" :class="m.senderId === myId ? 'mine' : 'theirs'">
              <img :src="m.senderId === myId ? (myAvatar || defaultAvatar) : (activeAvatar || defaultAvatar)" class="msg-avatar" />
              <div class="msg-bubble">{{ m.content }}</div>
            </div>
          </div>
          <div class="chat-input">
            <div class="emoji-panel" v-if="showEmoji">
              <span v-for="e in EMOJIS" :key="e" @click="inputText += e">{{ e }}</span>
            </div>
            <button class="btn-emoji" @click="showEmoji = !showEmoji">😊</button>
            <textarea v-model="inputText" placeholder="输入消息..." rows="2" @keydown.enter.exact.prevent="doSend" />
            <button @click="doSend" :disabled="!inputText.trim()">发送</button>
          </div>
        </template>
        <div v-else class="chat-empty">选择一个会话开始聊天</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getConversations, getConversation, sendMessage, getUserInfo } from '@/api'

const route = useRoute()
const myId = ref(JSON.parse(localStorage.getItem('user') || '{}').id)
const myAvatar = ref(JSON.parse(localStorage.getItem('user') || '{}').avatar)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const conversations = ref([])
const activeId = ref(null)
const activeName = ref('')
const activeAvatar = ref('')
const messages = ref([])
const inputText = ref('')
const msgBox = ref(null)
const showEmoji = ref(false)
const EMOJIS = ['😀','😂','🥰','😎','🤔','😅','🙏','👍','❤️','🎉',
                 '🔥','✨','😭','🤣','😊','😍','🥺','😤','😏','🤗',
                 '👏','💪','🌹','🎁','🍕','☕','🌙','⭐','💯','🚀']

onMounted(async () => {
  await loadConversations()
  const uid = route.params.userId ? Number(route.params.userId) : null
  if (uid) {
    const existing = conversations.value.find(c => c.userId === uid)
    if (existing) {
      openConv(existing)
    } else {
      // 新会话：查用户信息
      try {
        const r = await getUserInfo(uid)
        if (r.data.code === 200) {
          const u = r.data.data
          openConv({ userId: u.id, username: u.username, avatar: u.avatar })
        }
      } catch (e) {}
    }
  }
})

async function loadConversations() {
  const r = await getConversations(myId.value)
  if (r.data.code === 200) conversations.value = r.data.data
}

async function openConv(c) {
  activeId.value = c.userId
  activeName.value = c.username
  activeAvatar.value = c.avatar
  const r = await getConversation(myId.value, c.userId)
  if (r.data.code === 200) messages.value = r.data.data
  // 清除未读
  const conv = conversations.value.find(x => x.userId === c.userId)
  if (conv) conv.unread = 0
  await nextTick()
  if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
}

async function doSend() {
  if (!inputText.value.trim()) return
  const r = await sendMessage({ senderId: myId.value, receiverId: activeId.value, content: inputText.value.trim() })
  if (r.data.code === 200) {
    messages.value.push(r.data.data)
    inputText.value = ''
    await nextTick()
    if (msgBox.value) msgBox.value.scrollTop = msgBox.value.scrollHeight
    await loadConversations()
  }
}
</script>

<style scoped>
.msg-page { padding: 24px 0; min-height: calc(100vh - 64px); }
.msg-container { max-width: 900px; margin: 0 auto; padding: 0 20px; display: flex; gap: 0; background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: hidden; height: 600px; }
.conv-list { width: 260px; border-right: 1px solid #e2e8f0; display: flex; flex-direction: column; flex-shrink: 0; }
.conv-header { padding: 16px; font-weight: 600; font-size: 16px; color: #1e293b; border-bottom: 1px solid #e2e8f0; }
.conv-empty { padding: 24px; color: #94a3b8; font-size: 14px; text-align: center; }
.conv-item { display: flex; align-items: center; gap: 10px; padding: 12px 16px; cursor: pointer; transition: background 0.15s; position: relative; }
.conv-item:hover, .conv-item.active { background: #f1f5f9; }
.conv-avatar { width: 40px; height: 40px; border-radius: 50%; flex-shrink: 0; }
.conv-info { flex: 1; min-width: 0; }
.conv-name { font-size: 14px; font-weight: 500; color: #1e293b; }
.conv-last { font-size: 12px; color: #94a3b8; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.unread-badge { background: #ef4444; color: white; border-radius: 10px; font-size: 11px; padding: 1px 6px; flex-shrink: 0; }
.chat-area { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.chat-header { padding: 16px; font-weight: 600; font-size: 15px; color: #1e293b; border-bottom: 1px solid #e2e8f0; }
.chat-messages { flex: 1; overflow-y: auto; padding: 16px; display: flex; flex-direction: column; gap: 12px; }
.chat-empty { flex: 1; display: flex; align-items: center; justify-content: center; color: #94a3b8; font-size: 14px; }
.msg-row { display: flex; align-items: flex-end; gap: 8px; }
.msg-row.mine { flex-direction: row-reverse; }
.msg-avatar { width: 32px; height: 32px; border-radius: 50%; flex-shrink: 0; }
.msg-bubble { max-width: 60%; padding: 8px 12px; border-radius: 12px; font-size: 14px; line-height: 1.5; word-break: break-word; background: #f1f5f9; color: #1e293b; }
.mine .msg-bubble { background: #2563eb; color: white; }
.chat-input { padding: 12px; border-top: 1px solid #e2e8f0; display: flex; gap: 8px; position: relative; }
.emoji-panel { position: absolute; bottom: 56px; left: 0; background: white; border: 1px solid #e2e8f0; border-radius: 10px; padding: 8px; display: flex; flex-wrap: wrap; justify-content: center; gap: 4px; width: 240px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); z-index: 10; }
.emoji-panel span { font-size: 20px; cursor: pointer; padding: 2px 4px; border-radius: 4px; }
.emoji-panel span:hover { background: #f1f5f9; }
.btn-emoji { background: none; border: none; font-size: 18px; cursor: pointer; padding: 4px 8px; border-radius: 6px; flex-shrink: 0; }
.btn-emoji:hover { background: #f1f5f9; }
.chat-input textarea { flex: 1; border: 1px solid #e2e8f0; border-radius: 8px; padding: 8px 12px; font-size: 14px; resize: none; outline: none; }
.chat-input textarea:focus { border-color: #2563eb; }
.chat-input button { background: #2563eb; color: white; border: none; border-radius: 8px; padding: 0 20px; cursor: pointer; font-size: 14px; }
.chat-input button:disabled { background: #94a3b8; cursor: not-allowed; }
</style>
