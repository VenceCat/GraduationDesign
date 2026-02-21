<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-title">后台管理</div>
      <nav>
        <router-link to="/admin" exact class="nav-item">📊 仪表盘</router-link>
        <router-link to="/admin/logs" class="nav-item">📋 访问日志</router-link>
        <router-link to="/admin/devices" class="nav-item">📱 板块管理</router-link>
        <router-link to="/admin/users" class="nav-item">👥 用户管理</router-link>
        <router-link to="/admin/posts" class="nav-item">📝 帖子管理</router-link>
        <router-link to="/admin/comments" class="nav-item">💬 评论管理</router-link>
        <router-link to="/admin/reports" class="nav-item">🚨 举报管理</router-link>
        <router-link to="/admin/announcements" class="nav-item">📢 公告管理</router-link>
      </nav>
      <router-link to="/" class="back-link">← 返回论坛</router-link>
    </aside>
    <main class="content">
      <router-view />
    </main>
  </div>
</template>

<script setup></script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 200px; flex-shrink: 0;
  background: #1e293b; color: white;
  display: flex; flex-direction: column;
  padding: 24px 0; position: fixed; top: 0; left: 0; bottom: 0;
}
.sidebar-title { font-size: 18px; font-weight: 700; padding: 0 20px 24px; border-bottom: 1px solid #334155; }
nav { flex: 1; padding: 16px 0; }
.nav-item {
  display: block; padding: 12px 20px; color: #94a3b8;
  text-decoration: none; font-size: 14px; transition: all 0.2s;
}
.nav-item:hover, .nav-item.router-link-active { background: #334155; color: white; }
.back-link { display: block; padding: 12px 20px; color: #64748b; text-decoration: none; font-size: 13px; }
.back-link:hover { color: #94a3b8; }
.content { margin-left: 200px; flex: 1; padding: 32px; background: #f8fafc; min-height: 100vh; }
</style>
