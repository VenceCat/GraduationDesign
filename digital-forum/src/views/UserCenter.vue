<template>
  <div class="user-page">
    <div class="container">
      <!-- 用户信息卡片：玻璃拟态风格 -->
      <div class="user-card">
        <div class="avatar-wrapper">
          <img :src="user?.avatar || defaultAvatar" class="user-avatar" @error="handleAvatarError" />
          <div class="avatar-badge" title="已认证">✓</div>
        </div>
        <div class="user-info">
          <h1 class="username">
            {{ user?.username || '用户' }}
            <span v-if="userLevel" class="level-badge">{{ userLevel.level }}</span>
          </h1>
          <p class="email">{{ user?.email || '未设置邮箱' }}</p>
          <p class="join-date">📅 加入于 {{ formatDate(user?.createdAt) }}</p>
        </div>
        <button class="edit-btn" @click="showEditModal = true">
          <span class="icon">✏️</span>
          <span class="text">编辑资料</span>
        </button>
        <button class="edit-btn" style="margin-top:8px" @click="showPwdModal = true">
          <span class="icon">🔒</span>
          <span class="text">修改密码</span>
        </button>
      </div>

      <!-- 统计信息：卡片式布局 -->
      <div class="stats-grid">
        <div class="stat-card" v-for="(stat, index) in userStats" :key="index">
          <div class="stat-icon">{{ stat.icon }}</div>
          <div class="stat-content">
            <span class="stat-value">{{ formatNumber(stat.value) }}</span>
            <span class="stat-label">{{ stat.label }}</span>
          </div>
        </div>
      </div>

      <!-- 标签页：粘性定位 + 玻璃拟态 -->
      <div class="tabs-sticky">
        <div class="tabs-nav">
          <button 
            v-for="tab in tabs" 
            :key="tab.key"
            class="tab-btn" 
            :class="{ active: currentTab === tab.key }"
            @click="currentTab = tab.key"
          >
            <span class="tab-icon">{{ tab.icon }}</span>
            <span class="tab-label">{{ tab.label }}</span>
            <span v-if="tab.count > 0" class="tab-badge">{{ formatNumber(tab.count) }}</span>
          </button>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="content-wrapper">
        <div v-if="loading" class="skeleton-list">
          <div v-for="i in 3" :key="i" class="skeleton-item">
            <div class="skeleton-left">
              <div class="skeleton-title"></div>
              <div class="skeleton-meta"></div>
            </div>
            <div class="skeleton-action"></div>
          </div>
        </div>

        <template v-else>
          <!-- 我的发布 -->
          <div v-if="currentTab === 'posts'" class="content-list">
            <div v-if="myPosts.length === 0" class="empty-state">
              <div class="empty-illustration">📝</div>
              <h3>还没有发布内容</h3>
              <p>分享你的数码生活，从这里开始</p>
              <button class="action-primary" @click="router.push('/publish')">去发布</button>
            </div>
            
            <TransitionGroup name="list" tag="div" class="post-list">
              <div v-for="post in myPosts" :key="post.id" class="post-item" @click="goToDetail(post.id)">
                <div class="post-main">
                  <h3 class="post-title">
                    <span v-if="post.isTop" class="top-tag">置顶</span>
                    {{ post.title }}
                  </h3>
                  <div class="post-meta">
                    <span class="meta-tag category">{{ post.categoryName }}</span>
                    <span class="meta-dot">·</span>
                    <span class="meta-time">{{ formatTime(post.createdAt) }}</span>
                    <span class="meta-stats">
                      <span class="meta-item">👁️ {{ formatNumber(post.viewCount) }}</span>
                      <span class="meta-item">💬 {{ formatNumber(post.commentCount) }}</span>
                      <span class="meta-item">❤️ {{ formatNumber(post.likeCount) }}</span>
                    </span>
                  </div>
                </div>
                <div class="post-actions">
                  <button class="action-icon-btn edit" @click.stop="editPost(post.id)" title="编辑">
                    ✏️
                  </button>
                  <button class="action-icon-btn delete" @click.stop="deletePost(post.id)" title="删除">
                    🗑️
                  </button>
                </div>
              </div>
            </TransitionGroup>
          </div>

          <!-- 浏览历史 -->
          <div v-else-if="currentTab === 'history'" class="content-list">
            <div v-if="history.length === 0" class="empty-state">
              <div class="empty-illustration">🕐</div>
              <h3>暂无浏览记录</h3>
              <p>浏览帖子后会在这里显示</p>
            </div>
            <TransitionGroup name="list" tag="div" class="post-list">
              <div v-for="post in history" :key="post.id" class="post-item" @click="goToDetail(post.id)">
                <div class="post-main">
                  <h3 class="post-title">{{ post.title }}</h3>
                  <div class="post-meta">
                    <span class="meta-tag category">{{ post.categoryName }}</span>
                    <span class="meta-dot">·</span>
                    <span class="meta-time">{{ formatTime(post.createdAt) }}</span>
                  </div>
                </div>
              </div>
            </TransitionGroup>
          </div>

          <!-- 我的收藏 -->
          <div v-else-if="currentTab === 'favorites'" class="content-list">
            <div v-if="favorites.length === 0" class="empty-state">
              <div class="empty-illustration">⭐</div>
              <h3>还没有收藏内容</h3>
              <p>看到喜欢的内容就收藏起来吧</p>
              <button class="action-primary" @click="router.push('/')">去逛逛</button>
            </div>

            <TransitionGroup name="list" tag="div" class="post-list">
              <div v-for="post in favorites" :key="post.id" class="post-item favorite-item" @click="goToDetail(post.id)">
                <div class="post-main">
                  <h3 class="post-title">{{ post.title }}</h3>
                  <div class="post-meta">
                    <span class="author-badge">
                      <img :src="post.authorAvatar || defaultAvatar" class="mini-avatar" />
                      {{ post.authorName }}
                    </span>
                    <span class="meta-dot">·</span>
                    <span class="meta-time">{{ formatTime(post.createdAt) }}</span>
                  </div>
                </div>
                <button class="btn-unfavorite" @click.stop="unfavorite(post.id)">
                  取消收藏
                </button>
              </div>
            </TransitionGroup>
          </div>

          <!-- 我的关注 -->
          <div v-else-if="currentTab === 'following'" class="content-list">
            <div v-if="following.length === 0" class="empty-state">
              <div class="empty-illustration">➕</div>
              <h3>还没有关注任何人</h3>
            </div>
            <div class="user-list">
              <div v-for="u in following" :key="u.id" class="user-item">
                <img :src="u.avatar || defaultAvatar" class="mini-avatar" style="cursor:pointer" @click="router.push(`/user/${u.id}`)" />
                <span class="user-name user-link" @click="router.push(`/user/${u.id}`)">{{ u.username }}</span>
                <button class="btn-msg" @click="router.push(`/messages/${u.id}`)">私信</button>
              </div>
            </div>
          </div>

          <!-- 我的粉丝 -->
          <div v-else-if="currentTab === 'followers'" class="content-list">
            <div v-if="followers.length === 0" class="empty-state">
              <div class="empty-illustration">👥</div>
              <h3>还没有粉丝</h3>
            </div>
            <div class="user-list">
              <div v-for="u in followers" :key="u.id" class="user-item">
                <img :src="u.avatar || defaultAvatar" class="mini-avatar" style="cursor:pointer" @click="router.push(`/user/${u.id}`)" />
                <span class="user-name user-link" @click="router.push(`/user/${u.id}`)">{{ u.username }}</span>
                <button class="btn-msg" @click="router.push(`/messages/${u.id}`)">私信</button>
              </div>
            </div>
          </div>
        </template>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div v-if="showDeleteModal" class="modal-overlay" @click.self="closeDeleteModal">
          <div class="modal-content modal-confirm">
            <div class="modal-icon warning">🗑️</div>
            <h3 class="modal-title">确认删除帖子</h3>
            <p class="modal-desc">
              确定要删除这篇帖子吗？<br>
              <span class="text-danger">此操作不可恢复</span>
            </p>
            <div class="modal-actions">
              <button class="btn btn-secondary" @click="closeDeleteModal" :disabled="deleteLoading">
                取消
              </button>
              <button class="btn btn-danger" @click="confirmDelete" :disabled="deleteLoading">
                <span v-if="deleteLoading" class="spinner"></span>
                <span>{{ deleteLoading ? '删除中...' : '确认删除' }}</span>
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>

    <!-- 编辑资料弹窗 -->
<Teleport to="body">
  <Transition name="modal-fade">
    <div v-if="showEditModal" class="modal-overlay" @click.self="showEditModal = false">
      <div class="modal-content modal-edit">
        <h3 class="modal-title">编辑资料</h3>
        
        <div class="edit-form">
          <!-- 头像上传 -->
          <div class="avatar-upload">
            <div class="preview-wrapper">
              <img :src="editForm.avatar || defaultAvatar" class="preview-avatar" />
              <label class="upload-mask" for="avatar-input">
                <span>📷</span>
              </label>
            </div>
            <input 
              type="file" 
              id="avatar-input"
              accept="image/*"
              @change="handleFileChange"
              style="display: none"
            />
            <p class="upload-tip">点击更换头像</p>
          </div>
          
          <div class="form-group">
            <label>用户名</label>
            <input 
              v-model="editForm.username" 
              type="text" 
              placeholder="请输入用户名"
              maxlength="20"
            />
          </div>
          
          <div class="form-group">
            <label>邮箱</label>
            <input 
              v-model="editForm.email" 
              type="email" 
              placeholder="请输入邮箱"
            />
          </div>
        </div>
        
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="showEditModal = false" :disabled="saving">
            取消
          </button>
          <button class="btn btn-primary" @click="saveProfile" :disabled="saving">
            <span v-if="saving" class="spinner" style="width: 14px; height: 14px; border-width: 2px; margin-right: 6px;"></span>
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </Transition>
</Teleport>
<!-- 保存成功提示弹窗（样式同删除确认） -->
<Teleport to="body">
  <Transition name="modal-fade">
    <div v-if="showSuccessModal" class="modal-overlay" @click.self="closeSuccessAndRefresh">
      <div class="modal-content modal-confirm">
        <div class="modal-icon success">✓</div>
        <h3 class="modal-title">保存成功</h3>
        <p class="modal-desc">
          您的个人资料已更新
        </p>
        <div class="modal-actions">
          <button class="btn btn-primary" @click="closeSuccessAndRefresh" style="min-width: 120px;">
            确定
          </button>
        </div>
      </div>
    </div>
  </Transition>
</Teleport>

  <!-- 修改密码弹窗 -->
  <Teleport to="body">
    <Transition name="modal-fade">
      <div v-if="showPwdModal" class="modal-overlay" @click.self="showPwdModal = false">
        <div class="modal-content modal-edit">
          <h3 class="modal-title">修改密码</h3>
          <div class="edit-form">
            <div class="form-group">
              <label>原密码</label>
              <input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" />
            </div>
            <div class="form-group">
              <label>新密码</label>
              <input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" />
            </div>
            <div class="form-group">
              <label>确认新密码</label>
              <input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
            </div>
          </div>
          <div class="modal-actions">
            <button class="btn btn-secondary" @click="showPwdModal = false" :disabled="pwdSaving">取消</button>
            <button class="btn btn-primary" @click="submitPwd" :disabled="pwdSaving">
              {{ pwdSaving ? '提交中...' : '确认修改' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

  </div>
</template>

<script setup>
import { getUserInfo, updateUser, uploadAvatar, changePassword, getFollowCounts, getFollowers, getFollowing } from '@/api'
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getPosts, deletePost as deletePostApi, getUserFavorites, unfavoritePost, getUserHistory, getUserLevel } from '@/api'

const router = useRouter()

// 状态
const loading = ref(false)
const myPosts = ref([])
const favorites = ref([])
const history = ref([])
const userLevel = ref(null)
const currentTab = ref('posts')
const showEditModal = ref(false)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const showDeleteModal = ref(false)
const deleteLoading = ref(false)
const postToDelete = ref(null)
const saving = ref(false)
const avatarFile = ref(null)
const showSuccessModal = ref(false)
const followCounts = ref({ followers: 0, following: 0 })
const followers = ref([])
const following = ref([])

// 编辑表单状态
const editForm = ref({
  username: '',
  email: '',
  avatar: ''
})

// 打开弹窗时初始化数据
watch(showEditModal, (val) => {
  if (val && user.value) {
    editForm.value = {
      username: user.value.username || '',
      email: user.value.email || '',
      avatar: user.value.avatar || ''
    }
    avatarFile.value = null
  }
})

// 处理文件选择
const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  if (!file.type.startsWith('image/')) {
    alert('请选择图片文件')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    alert('图片大小不能超过2MB')
    return
  }
  
  avatarFile.value = file
  // 本地预览
  const reader = new FileReader()
  reader.onload = (e) => {
    editForm.value.avatar = e.target.result
  }
  reader.readAsDataURL(file)
}

// 保存资料
const saveProfile = async () => {
  if (!editForm.value.username.trim()) {
    alert('用户名不能为空')  // 表单验证保持原样，或你也可以改成小型提示
    return
  }
  
  saving.value = true
  try {
    let avatarUrl = editForm.value.avatar
    
    // 步骤1：上传头像（如果有）
    if (avatarFile.value) {
      const uploadRes = await uploadAvatar(avatarFile.value)
      if (uploadRes.data.code === 200) {
        avatarUrl = 'http://localhost:8088' + uploadRes.data.data
      } else {
        saving.value = false
        alert(uploadRes.data.message || '头像上传失败')  // 失败保持 alert 或你自己改成错误弹窗
        return
      }
    }
    
    // 步骤2：更新资料
    const res = await updateUser({
      id: user.value.id,
      username: editForm.value.username,
      email: editForm.value.email,
      avatar: avatarUrl
    })
    
    if (res.data.code === 200) {
      // 更新本地存储
      localStorage.setItem('user', JSON.stringify(res.data.data))
      window.dispatchEvent(new CustomEvent('user-updated'))
      showSuccessModal.value = true
    } else {
      alert(res.data.message)
    }
  } catch (error) {
    console.error('保存失败', error)
    alert('保存失败，请检查网络')
  }
  saving.value = false
}

// 关闭成功弹窗并刷新
const closeSuccessAndRefresh = () => {
  showSuccessModal.value = false
  showEditModal.value = false
  // 强制刷新页面，清除所有缓存
  window.location.href = window.location.href.split('?')[0] + '?t=' + Date.now()
}

// 修改密码
const showPwdModal = ref(false)
const pwdSaving = ref(false)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const submitPwd = async () => {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) {
    alert('请填写完整'); return
  }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    alert('两次密码不一致'); return
  }
  pwdSaving.value = true
  const res = await changePassword({ id: String(user.value.id), oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
  pwdSaving.value = false
  if (res.data.code === 200) {
    alert('密码修改成功，请重新登录')
    localStorage.removeItem('user')
    router.push('/login')
  } else {
    alert(res.data.message)
  }
}

// 标签配置
const tabs = computed(() => [
  { key: 'posts', label: '我的发布', icon: '📝', count: myPosts.value.length },
  { key: 'favorites', label: '我的收藏', icon: '⭐', count: favorites.value.length },
  { key: 'history', label: '浏览历史', icon: '🕐', count: history.value.length },
  { key: 'following', label: '我的关注', icon: '➕', count: followCounts.value.following },
  { key: 'followers', label: '我的粉丝', icon: '👥', count: followCounts.value.followers }
])

// 用户信息计算属性
const user = computed(() => {
  if (typeof window === 'undefined') return {}
  const userData = localStorage.getItem('user')
  if (userData) {
    const parsed = JSON.parse(userData)
    return {
      ...parsed,
      avatar: parsed.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${parsed.username}`
    }
  }
  return {}
})

// 统计数据
const userStats = computed(() => [
  { icon: '📝', value: myPosts.value.length, label: '发布帖子' },
  { icon: '❤️', value: totalLikes.value, label: '获得点赞' },
  { icon: '⭐', value: favorites.value.length, label: '我的收藏' },
  { icon: '👁️', value: totalViews.value, label: '总浏览量' }
])

const totalLikes = computed(() => 
  myPosts.value.reduce((sum, post) => sum + (post.likeCount || 0), 0)
)

const totalViews = computed(() => 
  myPosts.value.reduce((sum, post) => sum + (post.viewCount || 0), 0)
)

// 加载数据
const loadMyPosts = async () => {
  loading.value = true
  try {
    const res = await getPosts()
    if (res.data.code === 200) {
      myPosts.value = res.data.data.filter(post => post.authorId === user.value.id)
    }
  } catch (error) {
    console.error('加载帖子失败', error)
  }
  loading.value = false
}

const loadFavorites = async () => {
  try {
    const res = await getUserFavorites(user.value.id)
    if (res.data.code === 200) {
      favorites.value = res.data.data
    }
  } catch (error) {
    console.error('加载收藏失败', error)
    favorites.value = []
  }
}

const loadHistory = async () => {
  try {
    const res = await getUserHistory(user.value.id)
    if (res.data.code === 200) {
      history.value = res.data.data
    }
  } catch (error) {
    console.error('加载历史失败', error)
  }
}

const loadLevel = async () => {
  try {
    const res = await getUserLevel(user.value.id)
    if (res.data.code === 200) {
      userLevel.value = res.data.data
    }
  } catch (error) {
    console.error('加载等级失败', error)
  }
}

const loadFollowData = async () => {
  try {
    const [cr, fr, ing] = await Promise.all([
      getFollowCounts(user.value.id),
      getFollowers(user.value.id),
      getFollowing(user.value.id)
    ])
    if (cr.data.code === 200) followCounts.value = cr.data.data
    if (fr.data.code === 200) followers.value = fr.data.data
    if (ing.data.code === 200) following.value = ing.data.data
  } catch (e) {}
}

// 操作
const deletePost = async (id) => {
  postToDelete.value = id
  showDeleteModal.value = true
}

const unfavorite = async (id) => {
  try {
    await unfavoritePost(id, user.value.id)
    favorites.value = favorites.value.filter(p => p.id !== id)
  } catch (error) {
    console.error('取消收藏失败', error)
  }
}

const confirmDelete = async () => {
  if (!postToDelete.value) return
  
  deleteLoading.value = true
  try {
    const res = await deletePostApi(postToDelete.value)
    if (res.data.code === 200) {
      myPosts.value = myPosts.value.filter(p => p.id !== postToDelete.value)
      showDeleteModal.value = false
      postToDelete.value = null
      // 可选：显示成功提示
      // showToast('删除成功')
    } else {
      alert(res.data.message || '删除失败')
    }
  } catch (error) {
    console.error('删除失败', error)
    alert('删除失败，请重试')
  }
  deleteLoading.value = false
}

// 关闭弹窗
const closeDeleteModal = () => {
  if (!deleteLoading.value) {
    showDeleteModal.value = false
    postToDelete.value = null
  }
}

const editPost = (id) => {
  router.push(`/edit/${id}`)
}

const goToDetail = (id) => {
  router.push(`/post/${id}`)
}

const handleAvatarError = (e) => {
  e.target.src = defaultAvatar
}

// 格式化
const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num
}

const formatDate = (time) => {
  if (!time) return '未知'
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long' })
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
  if (days < 365) return `${Math.floor(days / 30)}个月前`
  return date.toLocaleDateString()
}

// 监听标签切换
watch(currentTab, (newTab) => {
  if (newTab === 'favorites' && favorites.value.length === 0) {
    loadFavorites()
  }
})

onMounted(() => {
  if (typeof window !== 'undefined' && !localStorage.getItem('user')) {
    router.push('/login')
    return
  }
  loadMyPosts()
  loadFavorites()
  loadHistory()
  loadLevel()
  loadFollowData()
})
</script>

<style scoped>
.user-page {
  padding: 32px 0;
  min-height: 100vh;
  background: #f8fafc;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ========== 用户信息卡片 ========== */
.user-card {
  display: flex;
  align-items: center;
  gap: 28px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 24px;
  /* 统一的三层阴影 */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
}

.user-card:hover {
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
  transform: translateY(-2px);
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  background: #f1f5f9;
  transition: transform 0.3s ease;
}

.user-card:hover .user-avatar {
  transform: scale(1.05);
}

.avatar-badge {
  position: absolute;
  bottom: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  background: #10b981;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  border: 2px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.user-info {
  flex: 1;
}

.username {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 6px;
  letter-spacing: -0.5px;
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
  letter-spacing: 0;
}

.email {
  font-size: 15px;
  color: #64748b;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.join-date {
  font-size: 13px;
  color: #94a3b8;
  display: flex;
  align-items: center;
  gap: 6px;
}

.edit-btn {
  display: flex;
  align-items: center;
  gap: 6px;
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
    0 2px 4px rgba(0, 0, 0, 0.02);
}

.edit-btn:hover {
  background: #f8fafc;
  color: #2563eb;
  border-color: #2563eb;
  transform: translateY(-1px);
  box-shadow: 
    0 2px 8px rgba(37, 99, 235, 0.15);
}

.edit-btn:active {
  transform: translateY(0);
}

/* ========== 统计网格 ========== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 32px;
}

.stat-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 2px 8px rgba(0, 0, 0, 0.03);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 8px 16px rgba(0, 0, 0, 0.06);
  border-color: #cbd5e1;
}

.stat-icon {
  font-size: 24px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  border-radius: 12px;
  transition: transform 0.2s;
}

.stat-card:hover .stat-icon {
  transform: scale(1.1);
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
  margin-bottom: 4px;
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
}

/* ========== 粘性标签栏 ========== */
.tabs-sticky {
  position: sticky;
  top: 20px;
  z-index: 100;
  margin-bottom: 24px;
}

.tabs-nav {
  display: flex;
  gap: 8px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 12px;
  padding: 8px;
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05);
}

.tab-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 12px;
  background: transparent;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
  position: relative;
  white-space: nowrap;
}

.tab-btn:hover {
  background: rgba(241, 245, 249, 0.8);
  color: #1e293b;
}

.tab-btn.active {
  background: #2563eb;
  color: white;
  box-shadow: 
    0 2px 4px rgba(37, 99, 235, 0.2),
    0 4px 8px rgba(37, 99, 235, 0.1);
}

.tab-badge {
  font-size: 11px;
  padding: 2px 6px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

/* ========== 内容区域 ========== */
.content-wrapper {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  min-height: 400px;
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: box-shadow 0.3s ease;
}

.content-wrapper:hover {
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.06),
    0 8px 24px rgba(0, 0, 0, 0.08);
}

/* 骨架屏 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px dashed #e2e8f0;
}

.skeleton-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-title {
  height: 16px;
  width: 60%;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
}

.skeleton-meta {
  height: 12px;
  width: 40%;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  border-radius: 4px;
  animation: shimmer 1.5s infinite;
}

.skeleton-action {
  width: 80px;
  height: 32px;
  background: #e2e8f0;
  border-radius: 6px;
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
}

.empty-illustration {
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
  font-size: 14px;
  color: #94a3b8;
  margin-bottom: 24px;
}

.action-primary {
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

.action-primary:hover {
  background: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
}

/* ========== 帖子列表 ========== */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.post-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: white;
  border: 1px solid #f1f5f9;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.post-item:hover {
  background: #fafafa;
  border-color: #e2e8f0;
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.post-main {
  flex: 1;
  min-width: 0;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.post-item:hover .post-title {
  color: #2563eb;
}

.top-tag {
  font-size: 11px;
  padding: 2px 6px;
  background: #fef2f2;
  color: #dc2626;
  border-radius: 4px;
  font-weight: 500;
  flex-shrink: 0;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #94a3b8;
  flex-wrap: wrap;
}

.meta-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
}

.meta-tag.category {
  background: #f5f3ff;
  color: #8b5cf6;
}

.meta-dot {
  color: #cbd5e1;
}

.meta-stats {
  display: flex;
  gap: 12px;
  margin-left: auto;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.author-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #64748b;
}

.mini-avatar {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
}

/* 操作按钮组 */
.post-actions {
  display: flex;
  gap: 8px;
  margin-left: 16px;
}

.action-icon-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  opacity: 0;
  transform: translateX(10px);
}

.post-item:hover .action-icon-btn {
  opacity: 1;
  transform: translateX(0);
}

.action-icon-btn:hover {
  background: #f8fafc;
  transform: scale(1.1);
}

.action-icon-btn.edit:hover {
  border-color: #3b82f6;
  color: #3b82f6;
}

.action-icon-btn.delete:hover {
  background: #fef2f2;
  border-color: #ef4444;
  color: #ef4444;
}

/* 取消收藏按钮 */
.btn-unfavorite {
  padding: 8px 16px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 13px;
  color: #94a3b8;
  cursor: pointer;
  opacity: 0;
  transition: all 0.2s;
  margin-left: 16px;
}

.favorite-item:hover .btn-unfavorite {
  opacity: 1;
}

.btn-unfavorite:hover {
  background: #fef2f2;
  border-color: #fecaca;
  color: #dc2626;
}

.user-list { display: flex; flex-direction: column; gap: 4px; }
.user-item { display: flex; align-items: center; gap: 12px; padding: 12px 16px; background: white; border-radius: 10px; border: 1px solid #f1f5f9; }
.user-name { flex: 1; font-size: 14px; font-weight: 500; color: #1e293b; }
.user-link { cursor: pointer; }
.user-link:hover { color: #2563eb; }
.btn-msg { background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; border-radius: 6px; padding: 4px 12px; font-size: 13px; cursor: pointer; }
.btn-msg:hover { background: #2563eb; color: white; }

/* 弹窗样式（与成功弹窗统一） */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 20px;
  padding: 40px;
  text-align: center;
  max-width: 400px;
  width: 100%;
  box-shadow: 
    0 20px 40px rgba(0, 0, 0, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  animation: modalPop 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.modal-confirm {
  max-width: 420px;
}

@keyframes modalPop {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.modal-icon.warning {
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

.modal-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 12px;
}

.modal-desc {
  color: #64748b;
  font-size: 15px;
  margin-bottom: 24px;
  line-height: 1.6;
}

.text-danger {
  color: #dc2626;
  font-weight: 600;
}

.modal-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.modal-actions .btn {
  flex: 1;
  padding: 12px 24px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-secondary {
  background: #f1f5f9;
  color: #64748b;
  border: 1px solid #e2e8f0;
}

.btn-secondary:hover:not(:disabled) {
  background: #e2e8f0;
  color: #475569;
}

.btn-danger {
  background: #dc2626;
  color: white;
  box-shadow: 0 2px 8px rgba(220, 38, 38, 0.3);
}

.btn-danger:hover:not(:disabled) {
  background: #b91c1c;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.4);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  display: inline-block;
  margin-right: 8px;
}

/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: all 0.3s ease;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}

.modal-fade-enter-from .modal-content,
.modal-fade-leave-to .modal-content {
  transform: scale(0.9) translateY(20px);
}

.modal-edit {
  max-width: 480px;
  padding: 32px;
}

.avatar-upload {
  text-align: center;
  margin-bottom: 24px;
}

.preview-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
}

.preview-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: #f1f5f9;
}

.upload-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: white;
  font-size: 24px;
}

.preview-wrapper:hover .upload-mask {
  opacity: 1;
}

.upload-tip {
  font-size: 13px;
  color: #64748b;
  margin-top: 8px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

.form-group input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 15px;
  transition: all 0.2s;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.btn-primary {
  background: #2563eb;
  color: white;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
}

.btn-primary:hover:not(:disabled) {
  background: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
}

/* 成功弹窗图标（绿色） */
.modal-icon.success {
  background: #dcfce7;
  color: #16a34a;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin: 0 auto 16px;
  animation: scaleIn 0.3s ease;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.5);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

/* 响应式 */
@media (max-width: 768px) {
  .user-card {
    flex-direction: column;
    text-align: center;
    padding: 24px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .post-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .post-actions {
    width: 100%;
    justify-content: flex-end;
    margin-left: 0;
    opacity: 1;
    transform: none;
  }
  
  .action-icon-btn {
    opacity: 1;
    transform: none;
  }
  
  .meta-stats {
    width: 100%;
    margin-left: 0;
    margin-top: 8px;
  }
  
  .tabs-sticky {
    top: 10px;
  }
  
  .tab-btn {
    padding: 10px 16px;
    font-size: 14px;
  }
  
  .btn-unfavorite {
    opacity: 1;
    margin-left: 0;
    width: 100%;
    margin-top: 8px;
  }

  .modal-content {
    padding: 32px 24px;
    margin: 20px;
  }
  
  .modal-actions {
    flex-direction: column-reverse;
  }
  
  .modal-actions .btn {
    width: 100%;
  }
}
</style>