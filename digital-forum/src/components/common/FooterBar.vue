<template>
  <footer class="footer">
    <div class="footer-container">
      <div class="footer-left">
        <!-- Logo 区域：改为图片 + 文字 -->
        <div class="footer-logo">
          <img src="@/assets/logo.png" alt="极客数谈" class="footer-logo-img" />
          <span class="footer-logo-text">极客数谈</span>
        </div>
        <span class="footer-desc">专注数码产品交流与分享</span>
      </div>
      <div class="footer-links">
        <a href="#">关于我们</a>
        <a href="#">联系方式</a>
        <a href="#">隐私政策</a>
      </div>
      <div class="footer-right">
        <span>© 2026 极客数谈. All rights reserved.</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  background: var(--bg-card, #ffffff);
  border-top: 1px solid var(--border-color, #e2e8f0);
  padding: 24px 0;
  margin-top: auto;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* Logo 区域改为 flex 布局 */
.footer-logo {
  display: flex;
  align-items: center;
  gap: 8px;  /* 图标和文字间距 */
}

.footer-logo-img {
  height: 28px;  /* 底栏 logo 稍小一点 */
  width: auto;
  object-fit: contain;
  /* 如需圆角背景可取消注释 */
  /* background: #f8fafc;
  border-radius: 6px;
  padding: 2px; */
}

.footer-logo-text {
  font-size: 16px;
  font-weight: 800;
  letter-spacing: -0.3px;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-desc {
  font-size: 13px;
  color: var(--text-muted, #64748b);
}

.footer-links {
  display: flex;
  gap: 24px;
}

.footer-links a {
  font-size: 13px;
  color: var(--text-secondary, #64748b);
  text-decoration: none;
  transition: color 0.2s;
}

.footer-links a:hover {
  color: var(--primary-color, #2563eb);
}

.footer-right {
  font-size: 13px;
  color: var(--text-muted, #64748b);
}

/* 响应式：小屏幕时调整 */
@media (max-width: 768px) {
  .footer-container {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .footer-left {
    flex-direction: column;
    gap: 8px;
  }
  
  .footer-logo-img {
    height: 24px;
  }
}
</style>