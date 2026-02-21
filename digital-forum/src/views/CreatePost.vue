<template>
  <div class="create-page">
    <div class="container">
      <!-- 返回按钮 -->
      <div class="back-btn-wrapper">
        <button class="back-btn" @click="$router.go(-1)">
          <span class="icon">←</span>
          <span>返回</span>
        </button>
      </div>

      <div class="create-card">
        <div class="card-header">
          <h1>发布新帖子</h1>
          <p class="subtitle">分享你的数码生活，与更多人交流</p>
        </div>

        <!-- 提示信息（用于错误提示，成功用弹窗） -->
        <transition name="slide-fade">
          <div v-if="message && isError" class="toast-message error">
            <span class="toast-icon">⚠️</span>
            <span>{{ message }}</span>
          </div>
        </transition>

        <form @submit.prevent="handleSubmit">
          <!-- 选择分类 -->
          <div class="form-group">
            <label>
              <span class="label-text">选择分类</span>
              <span class="required">*</span>
            </label>
            <div class="category-grid">
              <button
                v-for="cat in categories"
                :key="cat.id"
                type="button"
                class="cat-btn"
                :class="{ active: form.category === cat.id }"
                @click="selectCategory(cat)"
              >
                <span class="cat-icon">{{ cat.icon }}</span>
                <span class="cat-name">{{ cat.name }}</span>
                <div v-if="form.category === cat.id" class="check-mark">✓</div>
              </button>
            </div>
          </div>

          <!-- 选择子分类（板块） -->
          <div class="form-group" v-if="form.category && availableSubcategories.length > 0">
            <label>
              <span class="label-text">选择板块</span>
              <span class="optional">(可选)</span>
            </label>
            <div class="subcategory-select">
              <button
                v-for="sub in availableSubcategories"
                :key="sub.id"
                type="button"
                class="sub-btn"
                :class="{ active: form.subcategory === sub.id }"
                @click="selectSubcategory(sub.id)"
              >
                <span class="sub-icon">{{ sub.icon }}</span>
                <span class="sub-name">{{ sub.name }}</span>
                <div v-if="form.subcategory === sub.id" class="check-mark-small">✓</div>
              </button>
            </div>
          </div>

          <!-- 选择型号（可选） -->
          <div class="form-group" v-if="availableModels.length > 0">
            <label>
              <span class="label-text">选择型号</span>
              <span class="optional">(可选)</span>
            </label>
            <div class="subcategory-select">
              <button
                v-for="m in availableModels"
                :key="m.key"
                type="button"
                class="sub-btn"
                :class="{ active: form.model === m.key }"
                @click="form.model = form.model === m.key ? '' : m.key"
              >
                <span class="sub-name">{{ m.name }}</span>
                <div v-if="form.model === m.key" class="check-mark-small">✓</div>
              </button>
            </div>
          </div>

          <!-- 标题 -->
          <div class="form-group">
            <label>
              <span class="label-text">帖子标题</span>
              <span class="required">*</span>
              <span class="char-count">{{ form.title.length }}/100</span>
            </label>
            <input
              type="text"
              v-model="form.title"
              placeholder="请输入帖子标题"
              maxlength="100"
              required
              class="title-input"
            />
          </div>

          <!-- 内容 -->
          <div class="form-group">
            <label>
              <span class="label-text">帖子内容</span>
              <span class="required">*</span>
            </label>
            <textarea
              v-model="form.content"
              placeholder="分享你的想法..."
              rows="10"
              required
              class="content-input"
            ></textarea>
          </div>

          <!-- 图片上传 -->
          <div class="form-group">
            <label>
              <span class="label-text">添加图片</span>
              <span class="optional">(可选，最多5张)</span>
            </label>
            <div class="image-upload-area">
              <div class="uploaded-images" v-if="form.images.length > 0">
                <div v-for="(img, index) in form.images" :key="index" class="image-item">
                  <img :src="getImageUrl(img)" class="preview-image" />
                  <button type="button" class="remove-btn" @click="removeImage(index)" title="删除图片">
                    ✕
                  </button>
                  <span v-if="index === 0" class="cover-badge">封面</span>
                </div>
              </div>
              <div class="upload-btn-wrapper" v-if="form.images.length < 5">
                <input
                  type="file"
                  ref="fileInput"
                  @change="handleFileSelect"
                  accept="image/*"
                  class="file-input"
                  :disabled="uploading"
                />
                <button type="button" class="upload-trigger-btn" @click="$refs.fileInput.click()" :disabled="uploading">
                  <span v-if="uploading" class="spinner-small"></span>
                  <span v-else class="upload-icon">📷</span>
                  <span>{{ uploading ? '上传中...' : '选择图片' }}</span>
                </button>
                <p class="upload-hint">支持 JPG、PNG、GIF 格式，单张不超过 5MB</p>
              </div>
            </div>
          </div>

          <!-- 提交按钮 -->
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="$router.go(-1)">
              取消
            </button>
            <button type="submit" class="btn btn-primary" :disabled="loading">
              <span v-if="loading" class="spinner"></span>
              <span>{{ loading ? '发布中...' : '发布帖子' }}</span>
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 发布成功弹窗 -->
    <transition name="modal-fade">
      <div v-if="showSuccessModal" class="modal-overlay" @click.self="closeModal">
        <div class="modal-content">
          <div class="modal-icon">🎉</div>
          <h3 class="modal-title">发布成功！</h3>
          <p class="modal-desc">你的帖子已成功发布，即将跳转到首页...</p>
          <div class="modal-actions">
            <button class="btn btn-primary btn-block" @click="goToHome">
              立即跳转 ({{ countdown }}s)
            </button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import { createPost, uploadPostImage } from '@/api'
import { deviceConfig } from '@/config/deviceConfig'

export default {
  name: 'CreatePost',
  data() {
    return {
      form: {
        title: '',
        content: '',
        category: '',
        categoryName: '',
        subcategory: '',
        model: '',
        images: []
      },
      categories: [
        { id: 'phone', name: '手机数码', icon: '📱' },
        { id: 'laptop', name: '笔记本电脑', icon: '💻' },
        { id: 'camera', name: '摄影器材', icon: '📷' },
        { id: 'audio', name: '音频设备', icon: '🎧' },
        { id: 'smart', name: '智能穿戴', icon: '⌚' }
      ],
      subcategoryConfig: {
        phone: [
          { id: 'iphone', name: 'iPhone', icon: '🍎' },
          { id: 'xiaomi', name: '小米', icon: '📱' },
          { id: 'huawei', name: '华为', icon: '📱' },
          { id: 'samsung', name: '三星', icon: '📱' },
          { id: 'oppo', name: 'OPPO', icon: '📱' },
          { id: 'vivo', name: 'vivo', icon: '📱' },
          { id: 'other-phone', name: '其他品牌', icon: '📱' }
        ],
        laptop: [
          { id: 'macbook', name: 'MacBook', icon: '💻' },
          { id: 'lenovo', name: '联想', icon: '💻' },
          { id: 'dell', name: '戴尔', icon: '💻' },
          { id: 'asus', name: '华硕', icon: '💻' },
          { id: 'hp', name: '惠普', icon: '💻' },
          { id: 'surface', name: 'Surface', icon: '💻' },
          { id: 'other-laptop', name: '其他品牌', icon: '💻' }
        ],
        camera: [
          { id: 'canon', name: '佳能', icon: '📷' },
          { id: 'nikon', name: '尼康', icon: '📷' },
          { id: 'sony', name: '索尼', icon: '📷' },
          { id: 'fuji', name: '富士', icon: '📷' },
          { id: 'panasonic', name: '松下', icon: '📷' },
          { id: 'other-camera', name: '其他品牌', icon: '📷' }
        ],
        audio: [
          { id: 'headphone', name: '耳机', icon: '🎧' },
          { id: 'speaker', name: '音箱', icon: '🔊' },
          { id: 'microphone', name: '麦克风', icon: '🎤' },
          { id: 'soundcard', name: '声卡', icon: '🎵' },
          { id: 'amplifier', name: '功放', icon: '📻' },
          { id: 'other-audio', name: '其他设备', icon: '🎧' }
        ],
        smart: [
          { id: 'apple-watch', name: 'Apple Watch', icon: '⌚' },
          { id: 'mi-band', name: '小米手环', icon: '⌚' },
          { id: 'huawei-watch', name: '华为手表', icon: '⌚' },
          { id: 'fitbit', name: 'Fitbit', icon: '⌚' },
          { id: 'garmin', name: 'Garmin', icon: '⌚' },
          { id: 'other-smart', name: '其他设备', icon: '⌚' }
        ]
      },
      loading: false,
      uploading: false,
      message: '',
      isError: false,
      showSuccessModal: false,
      countdown: 3,
      countdownTimer: null
    }
  },
  computed: {
    availableSubcategories() {
      return this.subcategoryConfig[this.form.category] || []
    },
    availableModels() {
      if (!this.form.subcategory) return []
      return deviceConfig[this.form.category]?.[this.form.subcategory] || []
    }
  },
  created() {
    // 检查是否登录
    const user = localStorage.getItem('user')
    if (!user) {
      this.$router.push('/login')
    }
  },
  beforeDestroy() {
    // 清除定时器防止内存泄漏
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer)
    }
  },
  methods: {
    selectCategory(cat) {
      this.form.category = cat.id
      this.form.categoryName = cat.name
      this.form.subcategory = ''
      this.form.model = ''
    },
    selectSubcategory(id) {
      this.form.subcategory = id
      this.form.model = ''
    },
    async handleFileSelect(event) {
      const file = event.target.files[0]
      if (!file) return

      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        this.isError = true
        this.message = '只能上传图片文件'
        setTimeout(() => this.message = '', 3000)
        return
      }

      // 验证文件大小
      if (file.size > 5 * 1024 * 1024) {
        this.isError = true
        this.message = '图片大小不能超过 5MB'
        setTimeout(() => this.message = '', 3000)
        return
      }

      // 上传图片
      this.uploading = true
      try {
        const res = await uploadPostImage(file)
        if (res.data.code === 200) {
          this.form.images.push(res.data.data)
          this.message = ''
        } else {
          this.isError = true
          this.message = res.data.message || '上传失败'
          setTimeout(() => this.message = '', 3000)
        }
      } catch (error) {
        this.isError = true
        this.message = '上传失败，请重试'
        setTimeout(() => this.message = '', 3000)
      }
      this.uploading = false

      // 重置文件输入
      event.target.value = ''
    },
    removeImage(index) {
      this.form.images.splice(index, 1)
    },
    getImageUrl(url) {
      if (url.startsWith('http')) {
        return url
      }
      return `http://localhost:8088${url}`
    },
    async handleSubmit() {
      // 验证
      if (!this.form.category) {
        this.isError = true
        this.message = '请选择分类'
        return
      }

      this.loading = true
      this.message = ''

      try {
        // 获取用户信息
        const user = JSON.parse(localStorage.getItem('user'))

        const postData = {
          title: this.form.title,
          content: this.form.content,
          category: this.form.category,
          categoryName: this.form.categoryName,
          subcategory: this.form.subcategory || null,
          model: this.form.model || null,
          authorId: user.id,
          authorName: user.username,
          authorAvatar: user.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user.username}`,
          images: this.form.images.join(',')
        }

        const res = await createPost(postData)

        if (res.data.code === 200) {
          // 显示成功弹窗
          this.showSuccessModal = true
          this.startCountdown()
        } else {
          this.isError = true
          this.message = res.data.message || '发布失败'
        }
      } catch (error) {
        this.isError = true
        this.message = '发布失败，请重试'
      }

      this.loading = false
    },
    startCountdown() {
      this.countdown = 3
      this.countdownTimer = setInterval(() => {
        this.countdown--
        if (this.countdown <= 0) {
          this.goToHome()
        }
      }, 1000)
    },
    closeModal() {
      // 点击遮罩关闭弹窗并立即跳转
      this.goToHome()
    },
    goToHome() {
      if (this.countdownTimer) {
        clearInterval(this.countdownTimer)
      }
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.create-page {
  padding: 32px 0;
  min-height: 100vh;
  background: #f8fafc;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 返回按钮：统一阴影风格 */
.back-btn-wrapper {
  margin-bottom: 24px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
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
    0 2px 6px rgba(0, 0, 0, 0.04),
    0 0 0 1px rgba(0, 0, 0, 0.01);
}

.back-btn:hover {
  background: #f8fafc;
  color: #2563eb;
  border-color: #2563eb;
  transform: translateX(-2px);
  box-shadow: 
    0 2px 4px rgba(0, 0, 0, 0.06),
    0 6px 12px rgba(0, 0, 0, 0.08);
}

/* 主卡片：三层阴影、圆角 */
.create-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 
    0 1px 3px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: box-shadow 0.3s ease;
}

.create-card:hover {
  box-shadow: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 16px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(0, 0, 0, 0.03);
}

/* 卡片头部 */
.card-header {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
}

h1 {
  font-size: 28px;
  color: #1e293b;
  margin-bottom: 8px;
  font-weight: 700;
}

.subtitle {
  color: #64748b;
  font-size: 15px;
}

/* Toast 消息（仅用于错误） */
.toast-message {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-radius: 12px;
  margin-bottom: 24px;
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.1);
}

.toast-icon {
  font-size: 18px;
}

/* 表单组间距 */
.form-group {
  margin-bottom: 28px;
}

/* Label 样式优化 */
label {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
  font-weight: 600;
  color: #1e293b;
}

.label-text {
  font-size: 15px;
}

.required {
  color: #ef4444;
  font-size: 14px;
}

.optional {
  margin-left: auto;
  font-size: 12px;
  color: #94a3b8;
  font-weight: normal;
}

.char-count {
  margin-left: auto;
  font-size: 13px;
  color: #94a3b8;
  font-weight: normal;
  background: #f8fafc;
  padding: 2px 8px;
  border-radius: 4px;
}

/* 分类选择网格：更现代的选择器 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
}

.cat-btn {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #f8fafc;
  border: 2px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.cat-btn:hover {
  background: #f1f5f9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.cat-btn.active {
  background: rgba(37, 99, 235, 0.05);
  border-color: #2563eb;
  color: #2563eb;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.15);
}

.cat-icon {
  font-size: 28px;
  transition: transform 0.3s;
}

.cat-btn:hover .cat-icon {
  transform: scale(1.1);
}

.cat-name {
  font-size: 14px;
  font-weight: 500;
}

/* 选中勾选标记 */
.check-mark {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 20px;
  height: 20px;
  background: #2563eb;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  animation: scaleIn 0.2s ease;
}

@keyframes scaleIn {
  from { transform: scale(0); }
  to { transform: scale(1); }
}

/* 子分类选择器 */
.subcategory-select {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.sub-btn {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  background: #f8fafc;
  border: 2px solid transparent;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 13px;
}

.sub-btn:hover {
  background: #f1f5f9;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.sub-btn.active {
  background: rgba(37, 99, 235, 0.08);
  border-color: #2563eb;
  color: #2563eb;
}

.sub-icon {
  font-size: 16px;
}

.sub-name {
  font-weight: 500;
}

.check-mark-small {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 16px;
  height: 16px;
  background: #2563eb;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: bold;
  animation: scaleIn 0.2s ease;
}

/* 输入框优化 */
.title-input,
.content-input {
  width: 100%;
  padding: 14px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  font-size: 15px;
  transition: all 0.2s;
  background: #fafafa;
}

.title-input:focus,
.content-input:focus {
  outline: none;
  background: white;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.title-input {
  height: 52px;
  font-size: 16px;
  font-weight: 500;
}

.content-input {
  resize: vertical;
  min-height: 200px;
  line-height: 1.8;
}

/* 图片上传区域 */
.image-upload-area {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.uploaded-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  transition: all 0.2s;
}

.image-item:hover {
  border-color: #2563eb;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.15);
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  background: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.2s;
  backdrop-filter: blur(4px);
}

.image-item:hover .remove-btn {
  opacity: 1;
}

.remove-btn:hover {
  background: rgba(220, 38, 38, 1);
  transform: scale(1.1);
}

.cover-badge {
  position: absolute;
  bottom: 6px;
  left: 6px;
  background: rgba(37, 99, 235, 0.9);
  color: white;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
  font-weight: 600;
  backdrop-filter: blur(4px);
}

.upload-btn-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-input {
  display: none;
}

.upload-trigger-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 20px;
  background: #f8fafc;
  border: 2px dashed #cbd5e1;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.upload-trigger-btn:hover:not(:disabled) {
  background: #f1f5f9;
  border-color: #2563eb;
  color: #2563eb;
}

.upload-trigger-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.upload-icon {
  font-size: 20px;
}

.spinner-small {
  width: 14px;
  height: 14px;
  border: 2px solid #e2e8f0;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.upload-hint {
  font-size: 12px;
  color: #94a3b8;
  text-align: center;
  margin: 0;
}

/* 按钮组 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #f1f5f9;
}

.btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 28px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
  min-width: 120px;
}

.btn-secondary {
  background: #f1f5f9;
  color: #64748b;
  border: 1px solid #e2e8f0;
}

.btn-secondary:hover {
  background: #e2e8f0;
  color: #475569;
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

.btn-primary:active:not(:disabled) {
  transform: translateY(0);
}

.btn-primary:disabled {
  background: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
}

.btn-block {
  width: 100%;
}

/* 加载动画 */
.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 成功弹窗样式 */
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
  animation: bounce 1s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.modal-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.modal-desc {
  color: #64748b;
  font-size: 15px;
  margin-bottom: 24px;
  line-height: 1.5;
}

.modal-actions {
  margin-top: 8px;
}

/* 动画过渡 */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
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

/* 响应式优化 */
@media (max-width: 640px) {
  .create-card {
    padding: 24px;
    border-radius: 16px;
  }
  
  h1 {
    font-size: 22px;
  }
  
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .cat-btn {
    padding: 12px;
  }
  
  .form-actions {
    flex-direction: column-reverse;
  }
  
  .btn {
    width: 100%;
  }
  
  .modal-content {
    padding: 32px 24px;
  }
}
</style>