<template>
  <div class="search-page">
    <div class="container">
      <div class="search-header">
        <button class="back-btn" @click="goBack">← 返回</button>
        <h1>搜索结果</h1>
        <p>关键词：<span class="keyword">{{ keyword }}</span></p>
      </div>

      <!-- 加载中 -->
      <div v-if="loading" class="loading">
        搜索中...
      </div>

      <!-- 搜索结果 -->
      <div v-else class="search-results">
        <div v-if="posts.length === 0" class="no-results">
          未找到相关帖子
        </div>

        <div 
          v-for="post in posts" 
          :key="post.id" 
          class="post-card"
          @click="goToDetail(post.id)"
        >
          <div class="post-header">
            <img :src="post.authorAvatar || defaultAvatar" class="avatar" />
            <div class="author-info">
              <span class="author-name">{{ post.authorName }}</span>
              <div class="post-meta">
                <span class="category-tag">{{ post.categoryName }}</span>
                <span class="time">{{ formatTime(post.createdAt) }}</span>
              </div>
            </div>
          </div>
          
          <h2 class="post-title">{{ post.title }}</h2>
          <p class="post-content">{{ post.content }}</p>
          
          <div class="post-stats">
            <span>👁️ {{ post.viewCount }}</span>
            <span>❤️ {{ post.likeCount }}</span>
            <span>💬 {{ post.commentCount }}</span>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import { searchPosts } from '@/api'

export default {
  name: 'SearchPage',
  data() {
    return {
      loading: true,
      posts: [],
      keyword: '',
      defaultAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
    }
  },
  watch: {
    '$route.query.q': {
      immediate: true,
      handler(newKeyword) {
        this.keyword = newKeyword || ''
        if (this.keyword) {
          this.search()
        }
      }
    }
  },
  methods: {
    goBack() {
      if (window.history.state?.back) {
        this.$router.go(-1)
      } else {
        this.$router.push('/')
      }
    },
    async search() {
      this.loading = true
      try {
        const res = await searchPosts(this.keyword)
        if (res.data.code === 200) {
          this.posts = res.data.data
        }
      } catch (error) {
        console.error('搜索失败', error)
      }
      this.loading = false
    },
    goToDetail(id) {
      this.$router.push(`/post/${id}`)
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const days = Math.floor(diff / 86400000)
      
      if (days < 1) return '今天'
      if (days < 30) return `${days}天前`
      return date.toLocaleDateString()
    }
  }
}
</script>

<style scoped>
.search-page {
  padding: 24px 0;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.search-header {
  margin-bottom: 24px;
}

.search-header .back-btn {
  margin-bottom: 16px;
}

.search-header h1 {
  font-size: 24px;
  color: #1e293b;
  margin-bottom: 8px;
}

.search-header p {
  color: #64748b;
}

.keyword {
  color: #2563eb;
  font-weight: 500;
}

.loading, .no-results {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  background: white;
  border-radius: 12px;
}

.search-results {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.post-card:hover {
  border-color: #2563eb;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f1f5f9;
}

.author-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.category-tag {
  padding: 2px 8px;
  background: #8b5cf6;
  color: white;
  border-radius: 4px;
  font-size: 12px;
}

.time {
  font-size: 12px;
  color: #94a3b8;
}

.post-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}

.post-content {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-stats {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
  font-size: 13px;
  color: #94a3b8;
}

.back-btn-wrapper {
  margin-top: 24px;
}

.back-btn {
  padding: 10px 20px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #64748b;
  cursor: pointer;
}
</style>