<template>
  <div class="detail-page">
    <div class="container">
      <!-- 加载中 -->
      <div v-if="loading" class="loading">加载中...</div>

      <!-- 帖子不存在 -->
      <div v-else-if="!post" class="not-found">
        帖子不存在或已被删除
        <div class="back-btn-wrapper" style="margin-top: 24px;">
          <button class="back-btn" @click="goBack">
            ← 返回
          </button>
        </div>
      </div>

      <template v-else>
        <!-- 返回按钮：现在放在帖子卡片上方 -->
        <div class="back-btn-wrapper back-btn-top">
          <button class="back-btn" @click="goBack">
            ← 返回
          </button>
        </div>

        <!-- 帖子内容 -->
        <article class="post-detail">
          <header class="post-header">
            <h1 class="post-title">{{ post.title }}</h1>
            <div class="post-meta">
              <img :src="post.authorAvatar || defaultAvatar" class="avatar" style="cursor:pointer" @click="$router.push(`/user/${post.authorId}`)" />
              <span class="author-name author-link" @click="$router.push(`/user/${post.authorId}`)">{{ post.authorName }}</span>
              <span v-if="authorLevel" class="level-badge">{{ authorLevel }}</span>
              <span class="divider">·</span>
              <span class="category-tag">{{ post.categoryName }}</span>
              <span class="divider">·</span>
              <span class="time">{{ formatTime(post.createdAt) }}</span>
              <span class="divider">·</span>
              <span class="views">{{ post.viewCount }} 阅读</span>
            </div>
          </header>

          <div class="post-content">
            {{ post.content }}
          </div>

          <!-- 帖子图片 -->
          <div v-if="post.images && post.images.trim()" class="post-images">
            <img
              v-for="(img, index) in getImageList(post.images)"
              :key="index"
              :src="getImageUrl(img)"
              class="post-image"
              @click="previewImage(index)"
            />
          </div>

          <!-- 操作按钮 -->
          <div class="post-actions">
            <button 
              class="action-btn" 
              :class="{ active: isLiked }"
              @click="handleLike"
              :disabled="likeLoading"
            >
              <span class="action-icon">{{ isLiked ? '❤️' : '🤍' }}</span>
              <span class="action-text">{{ isLiked ? '已点赞' : '点赞' }}</span>
              <span class="action-count">{{ post.likeCount }}</span>
            </button>
            
            <button 
              class="action-btn"
              :class="{ active: isFavorited }"
              @click="handleFavorite"
              :disabled="favoriteLoading"
            >
              <span class="action-icon">{{ isFavorited ? '⭐' : '☆' }}</span>
              <span class="action-text">{{ isFavorited ? '已收藏' : '收藏' }}</span>
            </button>
            
            <button class="action-btn" @click="handleShare">
              <span class="action-icon">🔗</span>
              <span class="action-text">分享</span>
            </button>

            <button v-if="isLoggedIn" class="action-btn" @click="showReportModal = true">
              <span class="action-icon">🚨</span>
              <span class="action-text">举报</span>
            </button>
          </div>

          <!-- AI摘要 -->
          <div class="ai-section">
            <button class="ai-btn" @click="loadAiSummary" :disabled="aiLoading">
              {{ aiLoading ? '⏳ 生成中...' : '✨ 生成AI摘要' }}
            </button>
            <div v-if="aiSummary" class="ai-summary">
              <span class="ai-label">AI摘要：</span>{{ aiSummary }}
            </div>
          </div>
        </article>

        <!-- 评论区 -->
        <section class="comment-section">
          <!-- 评论内容保持不变... -->
          <h3 class="section-title">评论 ({{ comments.length }})</h3>

          <!-- 评论输入框 -->
          <div class="comment-input" v-if="isLoggedIn">
            <img :src="currentUser.avatar || defaultAvatar" class="avatar" />
            <div class="input-wrapper">
              <textarea
                v-model="newComment"
                placeholder="写下你的评论..."
                rows="3"
              ></textarea>
              <button 
                class="submit-btn" 
                @click="submitComment"
                :disabled="!newComment.trim() || submitting"
              >
                {{ submitting ? '发布中...' : '发布评论' }}
              </button>
            </div>
          </div>

          <div class="login-tip" v-else>
            <router-link to="/login">登录</router-link> 后参与评论
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-if="comments.length === 0" class="no-comments">
              暂无评论，快来发表第一条评论吧！
            </div>

            <div 
              v-for="comment in comments" 
              :key="comment.id" 
              class="comment-item"
            >
              <img :src="comment.authorAvatar || defaultAvatar" class="avatar" style="cursor:pointer" @click="$router.push(`/user/${comment.authorId}`)" />
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.authorName }}</span>
                  <span v-if="commentLevels[comment.authorId]" class="level-badge">{{ commentLevels[comment.authorId] }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                <p class="comment-text">
                  <span v-if="comment.parentId" class="reply-prefix">回复 @{{ getParentAuthor(comment.parentId) }} </span>{{ comment.content }}
                </p>
                <div class="comment-actions">
                  <button class="action-btn-sm" :class="{ active: commentLikes[comment.id] }" @click="toggleCommentLike(comment)">
                    {{ commentLikes[comment.id] ? '❤️' : '👍' }} {{ (comment.likeCount || 0) + (commentLikes[comment.id] ? 1 : 0) }}
                  </button>
                  <button class="action-btn-sm" @click="startReply(comment)">回复</button>
                </div>
                <div v-if="replyTo && replyTo.id === comment.id" class="reply-input">
                  <span class="reply-hint">回复 @{{ replyTo.authorName }}</span>
                  <textarea v-model="replyContent" rows="2" placeholder="写下回复..."></textarea>
                  <div class="reply-actions">
                    <button @click="replyTo = null">取消</button>
                    <button @click="submitReply(comment)">发送</button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>
      </template>

      <!-- 举报弹窗 -->
      <div class="share-modal" v-if="showReportModal" @click.self="showReportModal = false">
        <div class="share-content">
          <h3>举报帖子</h3>
          <textarea v-model="reportReason" placeholder="请描述举报原因..." rows="4" style="width:100%;box-sizing:border-box;border:1px solid #e2e8f0;border-radius:8px;padding:8px;font-size:14px;margin:12px 0"></textarea>
          <div style="display:flex;gap:8px;justify-content:flex-end">
            <button class="share-option" @click="showReportModal = false">取消</button>
            <button class="share-option" style="background:#ef4444;color:white" @click="submitReport">提交举报</button>
          </div>
        </div>
      </div>

      <!-- 分享弹窗 -->
      <div class="share-modal" v-if="showShareModal" @click.self="showShareModal = false">
        <div class="share-content">
          <h3>分享帖子</h3>
          <p class="share-title">{{ post.title }}</p>
          
          <div class="share-link">
            <input type="text" :value="shareUrl" readonly ref="shareInput" />
            <button @click="copyLink">复制链接</button>
          </div>
          
          <div class="share-options">
            <button class="share-option" @click="shareToWeibo">
              <span>🔴</span>
              <span>微博</span>
            </button>
            <button class="share-option" @click="shareToQQ">
              <span>🔵</span>
              <span>QQ</span>
            </button>
            <button class="share-option" @click="shareToWechat">
              <span>🟢</span>
              <span>微信</span>
            </button>
          </div>
          
          <button class="close-btn" @click="showShareModal = false">关闭</button>
        </div>
      </div>

      <!-- 提示消息 -->
      <div class="toast" v-if="toast.show" :class="toast.type">
        {{ toast.message }}
      </div>

      <!-- 图片预览模态框 -->
      <Teleport to="body">
        <Transition name="modal-fade">
          <div v-if="showImagePreview" class="image-preview-overlay" @click="closeImagePreview">
            <div class="image-preview-container">
              <img :src="currentPreviewImage" class="preview-full-image" @click.stop />
              <button class="close-preview-btn" @click="closeImagePreview" title="关闭">✕</button>
              <div class="image-nav" v-if="imageList.length > 1">
                <button class="nav-btn prev" @click.stop="prevImage" :disabled="currentImageIndex === 0">
                  ←
                </button>
                <span class="image-counter">{{ currentImageIndex + 1 }} / {{ imageList.length }}</span>
                <button class="nav-btn next" @click.stop="nextImage" :disabled="currentImageIndex === imageList.length - 1">
                  →
                </button>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>
    </div>
  </div>
</template>

<script>
import {
  getPostById,
  getComments,
  createComment,
  likePost,
  unlikePost,
  checkLiked,
  favoritePost,
  unfavoritePost,
  checkFavorited,
  getUserLevel,
  createReport,
  likeComment,
  unlikeComment,
  getLikedComments,
  getPostSummary
} from '@/api'

export default {
  name: 'PostDetail',
  data() {
    return {
      loading: true,
      post: null,
      comments: [],
      newComment: '',
      submitting: false,
      defaultAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=default',
      // 点赞相关
      isLiked: false,
      likeLoading: false,
      // 收藏相关
      isFavorited: false,
      favoriteLoading: false,
      // 分享相关
      showShareModal: false,
      // 提示消息
      toast: {
        show: false,
        message: '',
        type: 'success'
      },
      // 图片预览
      showImagePreview: false,
      currentImageIndex: 0,
      currentPreviewImage: '',
      imageList: [],
      // 等级
      authorLevel: null,
      commentLevels: {},
      // 举报
      showReportModal: false,
      reportReason: '',
      commentLikes: {},
      replyTo: null,
      replyContent: '',
      _tick: 0,
      // AI摘要
      aiSummary: '',
      aiLoading: false
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('user')
    },
    currentUser() {
      void this._tick
      const user = localStorage.getItem('user')
      return user ? JSON.parse(user) : {}
    },
    shareUrl() {
      return window.location.href
    }
  },
  mounted() {
    this.loadPost()
    this.loadComments()
    if (this.isLoggedIn) {
      this.checkUserActions()
      this.loadCommentLikes()
    }
    window.addEventListener('user-updated', this.onUserUpdated)
  },
  beforeUnmount() {
    window.removeEventListener('user-updated', this.onUserUpdated)
  },
  methods: {
    // 显示提示消息
    showToast(message, type = 'success') {
      this.toast = { show: true, message, type }
      setTimeout(() => {
        this.toast.show = false
      }, 2000)
    },

    // 加载帖子
    async loadPost() {
      const id = this.$route.params.id
      this.loading = true

      try {
        const userId = this.isLoggedIn ? this.currentUser.id : null
        const res = await getPostById(id, userId)
        if (res.data.code === 200) {
          this.post = res.data.data
          const lvlRes = await getUserLevel(this.post.authorId)
          if (lvlRes.data.code === 200) {
            this.authorLevel = lvlRes.data.data.level
          }
        }
      } catch (error) {
        console.error('加载帖子失败', error)
      }

      this.loading = false
    },

    // 加载评论
    async loadComments() {
      const id = this.$route.params.id
      try {
        const res = await getComments(id)
        if (res.data.code === 200) {
          this.comments = res.data.data
          const uniqueIds = [...new Set(this.comments.map(c => c.authorId))]
          await Promise.all(uniqueIds.map(async uid => {
            try {
              const lvlRes = await getUserLevel(uid)
              if (lvlRes.data.code === 200) {
                this.commentLevels[uid] = lvlRes.data.data.level
              }
            } catch (e) {}
          }))
        }
      } catch (error) {
        console.error('加载评论失败', error)
      }
    },

    // 检查用户是否已点赞/收藏
    async checkUserActions() {
      const postId = this.$route.params.id
      const userId = this.currentUser.id

      try {
        // 检查点赞状态
        const likeRes = await checkLiked(postId, userId)
        if (likeRes.data.code === 200) {
          this.isLiked = likeRes.data.data
        }

        // 检查收藏状态
        const favRes = await checkFavorited(postId, userId)
        if (favRes.data.code === 200) {
          this.isFavorited = favRes.data.data
        }
      } catch (error) {
        // 如果接口不存在，使用本地存储模拟
        this.checkLocalStorage()
      }
    },

    // 使用本地存储检查状态（备用方案）
    checkLocalStorage() {
      const postId = this.$route.params.id
      const userId = this.currentUser.id
      
      const likes = JSON.parse(localStorage.getItem('user_likes') || '{}')
      const favorites = JSON.parse(localStorage.getItem('user_favorites') || '{}')
      
      this.isLiked = likes[`${userId}_${postId}`] || false
      this.isFavorited = favorites[`${userId}_${postId}`] || false
    },

    // 点赞/取消点赞
    async handleLike() {
      if (!this.isLoggedIn) {
        this.showToast('请先登录', 'error')
        this.$router.push('/login')
        return
      }

      this.likeLoading = true
      const postId = this.post.id
      const userId = this.currentUser.id

      try {
        if (this.isLiked) {
          // 取消点赞
          await unlikePost(postId, userId)
          this.isLiked = false
          this.post.likeCount--
          this.showToast('已取消点赞')
        } else {
          // 点赞
          await likePost(postId, userId)
          this.isLiked = true
          this.post.likeCount++
          this.showToast('点赞成功 ❤️')
        }
      } catch (error) {
        // 如果接口不存在，使用本地存储模拟
        this.handleLikeLocal()
      }

      this.likeLoading = false
    },

    // 本地存储点赞（备用方案）
    handleLikeLocal() {
      const postId = this.post.id
      const userId = this.currentUser.id
      const key = `${userId}_${postId}`
      
      const likes = JSON.parse(localStorage.getItem('user_likes') || '{}')
      
      if (this.isLiked) {
        delete likes[key]
        this.isLiked = false
        this.post.likeCount--
        this.showToast('已取消点赞')
      } else {
        likes[key] = true
        this.isLiked = true
        this.post.likeCount++
        this.showToast('点赞成功 ❤️')
      }
      
      localStorage.setItem('user_likes', JSON.stringify(likes))
    },

    // 收藏/取消收藏
    async handleFavorite() {
      if (!this.isLoggedIn) {
        this.showToast('请先登录', 'error')
        this.$router.push('/login')
        return
      }

      this.favoriteLoading = true
      const postId = this.post.id
      const userId = this.currentUser.id

      try {
        if (this.isFavorited) {
          await unfavoritePost(postId, userId)
          this.isFavorited = false
          this.showToast('已取消收藏')
        } else {
          await favoritePost(postId, userId)
          this.isFavorited = true
          this.showToast('收藏成功 ⭐')
        }
      } catch (error) {
        // 如果接口不存在，使用本地存储模拟
        this.handleFavoriteLocal()
      }

      this.favoriteLoading = false
    },

    // 本地存储收藏（备用方案）
    handleFavoriteLocal() {
      const postId = this.post.id
      const userId = this.currentUser.id
      const key = `${userId}_${postId}`
      
      const favorites = JSON.parse(localStorage.getItem('user_favorites') || '{}')
      
      if (this.isFavorited) {
        delete favorites[key]
        this.isFavorited = false
        this.showToast('已取消收藏')
      } else {
        favorites[key] = true
        this.isFavorited = true
        this.showToast('收藏成功 ⭐')
      }
      
      localStorage.setItem('user_favorites', JSON.stringify(favorites))
    },

    // 分享
    handleShare() {
      this.showShareModal = true
    },

    // 举报
    async submitReport() {
      if (!this.reportReason.trim()) return
      await createReport({
        reporterId: this.currentUser.id,
        reporterName: this.currentUser.username,
        targetType: 'POST',
        targetId: this.post.id,
        reason: this.reportReason
      })
      this.showReportModal = false
      this.reportReason = ''
      this.showToast('举报已提交')
    },

    // 复制链接
    async copyLink() {
      try {
        await navigator.clipboard.writeText(this.shareUrl)
        this.showToast('链接已复制到剪贴板')
        this.showShareModal = false
      } catch (error) {
        // 兼容旧浏览器
        const input = this.$refs.shareInput
        input.select()
        document.execCommand('copy')
        this.showToast('链接已复制到剪贴板')
        this.showShareModal = false
      }
    },

    // 分享到微博
    shareToWeibo() {
      const url = encodeURIComponent(this.shareUrl)
      const title = encodeURIComponent(this.post.title)
      window.open(`https://service.weibo.com/share/share.php?url=${url}&title=${title}`, '_blank')
      this.showShareModal = false
    },

    // 分享到QQ
    shareToQQ() {
      const url = encodeURIComponent(this.shareUrl)
      const title = encodeURIComponent(this.post.title)
      const summary = encodeURIComponent(this.post.content.substring(0, 100))
      window.open(`https://connect.qq.com/widget/shareqq/index.html?url=${url}&title=${title}&summary=${summary}`, '_blank')
      this.showShareModal = false
    },

    // 分享到微信（显示二维码提示）
    shareToWechat() {
      this.showToast('请截图后分享到微信', 'info')
    },

    // 发表评论
    async submitComment() {
      if (!this.newComment.trim()) return

      this.submitting = true

      try {
        const user = this.currentUser
        const commentData = {
          postId: this.post.id,
          content: this.newComment,
          authorId: user.id,
          authorName: user.username,
          authorAvatar: user.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user.username}`
        }

        const res = await createComment(commentData)

        if (res.data.code === 200) {
          this.newComment = ''
          this.loadComments()
          this.post.commentCount++
          this.showToast('评论发布成功')
        }
      } catch (error) {
        console.error('评论失败', error)
        this.showToast('评论失败，请重试', 'error')
      }

      this.submitting = false
    },

    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString()
    },

    // 获取图片列表
    getImageList(images) {
      if (!images || !images.trim()) return []
      return images.split(',').filter(img => img.trim())
    },

    // 获取图片 URL
    getImageUrl(url) {
      if (!url) return ''
      if (url.startsWith('http')) {
        return url
      }
      return `http://localhost:8088${url}`
    },

    // 预览图片
    previewImage(index) {
      this.imageList = this.getImageList(this.post.images)
      this.currentImageIndex = index
      this.currentPreviewImage = this.getImageUrl(this.imageList[index])
      this.showImagePreview = true
      // 阻止页面滚动
      document.body.style.overflow = 'hidden'
    },

    // 关闭图片预览
    closeImagePreview() {
      this.showImagePreview = false
      document.body.style.overflow = ''
    },

    // 上一张图片
    prevImage() {
      if (this.currentImageIndex > 0) {
        this.currentImageIndex--
        this.currentPreviewImage = this.getImageUrl(this.imageList[this.currentImageIndex])
      }
    },

    // 下一张图片
    nextImage() {
      if (this.currentImageIndex < this.imageList.length - 1) {
        this.currentImageIndex++
        this.currentPreviewImage = this.getImageUrl(this.imageList[this.currentImageIndex])
      }
    },

    // 加载评论点赞状态
    async loadCommentLikes() {
      const userId = this.currentUser?.id
      if (!userId) return
      try {
        const res = await getLikedComments(userId)
        if (res.data.code === 200) {
          const map = {}
          res.data.data.forEach(id => { map[id] = true })
          this.commentLikes = map
        }
      } catch (e) {}
    },

    // 切换评论点赞
    async toggleCommentLike(comment) {
      if (!this.isLoggedIn) { this.$router.push('/login'); return }
      const userId = this.currentUser.id
      const liked = this.commentLikes[comment.id]
      // 乐观更新
      if (liked) {
        const next = { ...this.commentLikes }
        delete next[comment.id]
        this.commentLikes = next
        try { await unlikeComment(comment.id, userId) } catch (e) {
          this.commentLikes = { ...this.commentLikes, [comment.id]: true }
        }
      } else {
        this.commentLikes = { ...this.commentLikes, [comment.id]: true }
        try { await likeComment(comment.id, userId) } catch (e) {
          const next = { ...this.commentLikes }
          delete next[comment.id]
          this.commentLikes = next
        }
      }
    },

    // 开始回复
    startReply(comment) {
      if (!this.isLoggedIn) { this.$router.push('/login'); return }
      this.replyTo = this.replyTo?.id === comment.id ? null : comment
      this.replyContent = ''
    },

    // 提交回复
    async submitReply(comment) {
      if (!this.replyContent.trim()) return
      const user = this.currentUser
      await createComment({
        postId: this.post.id,
        content: this.replyContent,
        authorId: user.id,
        authorName: user.username,
        authorAvatar: user.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user.username}`,
        parentId: comment.id
      })
      this.replyTo = null
      this.replyContent = ''
      this.loadComments()
    },

    // 获取父评论作者名
    getParentAuthor(parentId) {
      const parent = this.comments.find(c => c.id === parentId)
      return parent ? parent.authorName : ''
    },
    goBack() {
      if (window.history.state?.back) {
        this.$router.go(-1)
      } else {
        this.$router.push('/')
      }
    },

    onUserUpdated() { this._tick++ },

    async loadAiSummary() {
      if (this.aiLoading) return
      this.aiLoading = true
      try {
        const res = await getPostSummary(this.$route.params.id)
        if (res.data.code === 200) this.aiSummary = res.data.data
      } catch (e) {
        this.aiSummary = 'AI摘要生成失败，请稍后重试'
      }
      this.aiLoading = false
    }
  }
}
</script>

<style scoped>
.detail-page {
  padding: 24px 0;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.loading, .not-found {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  background: white;
  border-radius: 12px;
}

.post-detail {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 24px;
  /* 添加多层柔和阴影 */
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: box-shadow 0.3s ease, transform 0.2s ease;
}

.post-detail:hover {
  /* 鼠标悬停时阴影加深，营造浮起效果 */
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
  transform: translateY(-2px);
}

.post-header {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
}

.post-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.4;
  margin-bottom: 16px;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #94a3b8;
  flex-wrap: wrap;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #f1f5f9;
}

.author-name {
  color: #1e293b;
  font-weight: 500;
}

.author-link {
  cursor: pointer;
}

.author-link:hover {
  color: #2563eb;
}

.level-badge {
  display: inline-block;
  padding: 1px 7px;
  border-radius: 8px;
  font-size: 11px;
  background: #e8f4fd;
  color: #1a73e8;
  vertical-align: middle;
}

.divider {
  color: #e2e8f0;
}

.category-tag {
  padding: 2px 8px;
  background: #8b5cf6;
  color: white;
  border-radius: 4px;
  font-size: 12px;
}

.post-content {
  font-size: 16px;
  line-height: 1.8;
  color: #475569;
  white-space: pre-wrap;
}

/* 帖子图片 */
.post-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
  margin-top: 24px;
}

.post-image {
  width: 100%;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  object-fit: cover;
  aspect-ratio: 4/3;
  box-shadow:
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05);
}

.post-image:hover {
  transform: translateY(-4px);
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1);
}

/* 单张图片时占满宽度 */
.post-images:has(:only-child) {
  grid-template-columns: 1fr;
}

.post-images:has(:only-child) .post-image {
  max-width: 600px;
  margin: 0 auto;
  aspect-ratio: 16/9;
}

/* ========== 操作按钮 ========== */
.post-actions {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f1f5f9;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #f1f5f9;
  border-color: #2563eb;
  color: #2563eb;
}

.action-btn.active {
  background: #eff6ff;
  border-color: #2563eb;
  color: #2563eb;
}

.action-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.action-icon {
  font-size: 18px;
}

.action-count {
  padding-left: 8px;
  border-left: 1px solid #e2e8f0;
  margin-left: 4px;
}

/* ========== 分享弹窗 ========== */
.share-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.share-content {
  background: white;
  border-radius: 16px;
  padding: 24px;
  width: 90%;
  max-width: 400px;
}

.share-content h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 16px;
  text-align: center;
}

.share-title {
  font-size: 14px;
  color: #64748b;
  text-align: center;
  margin-bottom: 20px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
}

.share-link {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.share-link input {
  flex: 1;
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 13px;
  color: #64748b;
}

.share-link button {
  padding: 10px 16px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
}

.share-link button:hover {
  background: #1d4ed8;
}

.share-options {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 20px;
}

.share-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: none;
  border: none;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
}

.share-option:hover {
  background: #f1f5f9;
}

.share-option span:first-child {
  font-size: 32px;
}

.share-option span:last-child {
  font-size: 12px;
  color: #64748b;
}

.close-btn {
  width: 100%;
  padding: 12px;
  background: #f1f5f9;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
}

.close-btn:hover {
  background: #e2e8f0;
}

/* ========== 提示消息 ========== */
.toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  background: #10b981;
  color: white;
  border-radius: 8px;
  font-size: 14px;
  z-index: 2000;
  animation: slideDown 0.3s ease;
}

.toast.error {
  background: #ef4444;
}

.toast.info {
  background: #3b82f6;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* ========== 评论区样式 ========== */
.comment-section {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  /* 添加比帖子卡片稍浅的阴影，形成层级感 */
  box-shadow: 
    0 1px 2px rgba(0, 0, 0, 0.03),
    0 3px 8px rgba(0, 0, 0, 0.04),
    0 0 0 1px rgba(0, 0, 0, 0.01);
  transition: box-shadow 0.3s ease;
}

.comment-section:hover {
  box-shadow: 
    0 2px 8px rgba(0, 0, 0, 0.06),
    0 8px 16px rgba(0, 0, 0, 0.06),
    0 0 0 1px rgba(0, 0, 0, 0.02);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 24px;
}

.comment-input {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
}

.input-wrapper {
  flex: 1;
}

.input-wrapper textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  resize: none;
  margin-bottom: 12px;
}

.input-wrapper textarea:focus {
  outline: none;
  border-color: #2563eb;
}

.submit-btn {
  padding: 10px 20px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  float: right;
}

.submit-btn:hover {
  background: #1d4ed8;
}

.submit-btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

.login-tip {
  text-align: center;
  padding: 20px;
  color: #64748b;
  background: #f8fafc;
  border-radius: 8px;
  margin-bottom: 24px;
}

.login-tip a {
  color: #2563eb;
  font-weight: 500;
}

.no-comments {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
}

.comment-list {
  display: flex;
  flex-direction: column;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.comment-time {
  font-size: 12px;
  color: #94a3b8;
}

.comment-text {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
}

.comment-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

.action-btn-sm {
  background: none;
  border: none;
  font-size: 13px;
  color: #94a3b8;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}

.action-btn-sm:hover {
  background: #f1f5f9;
  color: #2563eb;
}

/* 基础容器：统一用 margin-bottom，不用 margin-top */
.back-btn-wrapper {
  margin-bottom: 24px;
  margin-top: 0;
}

/* 顶部按钮的特殊样式：只调整布局，不重复定义阴影 */
.back-btn-top {
  margin-bottom: 24px;
}

/* 统一按钮基础样式：三层柔和阴影 */
.back-btn {
  padding: 10px 20px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
  box-shadow: 
    0 1px 2px rgba(0, 0, 0, 0.04),
    0 2px 6px rgba(0, 0, 0, 0.04),
    0 0 0 1px rgba(0, 0, 0, 0.01);
  transition: all 0.2s ease;
}

/* 统一 hover 效果：上浮 + 阴影加深，不要又左移又上移 */
.back-btn:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
  box-shadow: 
    0 2px 4px rgba(0, 0, 0, 0.06),
    0 6px 12px rgba(0, 0, 0, 0.08),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transform: translateY(-1px);
}

.action-btn-sm.active {
  color: #ef4444;
}

.reply-prefix {
  color: #2563eb;
  font-size: 13px;
  margin-right: 2px;
}

.reply-input {
  margin-top: 8px;
  padding: 10px 12px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.reply-hint {
  font-size: 12px;
  color: #64748b;
  display: block;
  margin-bottom: 6px;
}

.reply-input textarea {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 8px;
  font-size: 13px;
  resize: none;
}

.reply-input textarea:focus {
  outline: none;
  border-color: #2563eb;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 6px;
}

.reply-actions button {
  padding: 5px 14px;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
}

.reply-actions button:last-child {
  background: #2563eb;
  color: white;
  border-color: #2563eb;
}

/* 响应式 */
@media (max-width: 640px) {
  .post-actions {
    flex-wrap: wrap;
  }

  .back-btn-top {
    margin-bottom: 16px;
  }

  .action-btn {
    flex: 1;
    min-width: 100px;
    justify-content: center;
  }
}

/* ========== 图片预览模态框 ========== */
.image-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.95);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  padding: 20px;
  cursor: zoom-out;
}

.image-preview-container {
  position: relative;
  max-width: 90vw;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.preview-full-image {
  max-width: 100%;
  max-height: 85vh;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  cursor: default;
}

.close-preview-btn {
  position: absolute;
  top: -50px;
  right: -50px;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  color: #1e293b;
}

.close-preview-btn:hover {
  background: white;
  transform: scale(1.1);
}

.image-nav {
  position: absolute;
  bottom: -60px;
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  padding: 12px 24px;
  border-radius: 12px;
}

.nav-btn {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  color: #1e293b;
}

.nav-btn:hover:not(:disabled) {
  background: white;
  transform: scale(1.1);
}

.nav-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.image-counter {
  color: white;
  font-size: 14px;
  font-weight: 500;
  min-width: 60px;
  text-align: center;
}

@media (max-width: 640px) {
  .close-preview-btn {
    top: 10px;
    right: 10px;
  }

  .image-nav {
    bottom: 20px;
    padding: 10px 20px;
  }

  .nav-btn {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }
}

/* ========== AI摘要 ========== */
.ai-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}
.ai-btn {
  padding: 8px 18px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: opacity 0.2s;
}
.ai-btn:hover { opacity: 0.85; }
.ai-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.ai-summary {
  margin-top: 12px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #f5f3ff, #ede9fe);
  border-left: 3px solid #7c3aed;
  border-radius: 0 8px 8px 0;
  font-size: 14px;
  color: #4c1d95;
  line-height: 1.7;
}
.ai-label { font-weight: 600; margin-right: 6px; }
</style>