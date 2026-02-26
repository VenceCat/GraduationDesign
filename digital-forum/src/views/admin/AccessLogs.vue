<template>
  <div>
    <!-- 标题栏 -->
    <div style="display:flex;align-items:center;gap:16px;margin-bottom:16px">
      <h2 style="font-size:22px;color:#1e293b">访问日志</h2>
      <span class="live-dot"></span>
      <span style="font-size:13px;color:#22c55e">实时更新</span>
    </div>

    <!-- 统计概览 -->
    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-num">{{ logs.length }}</span>
        <span class="stat-label">最近记录数</span>
      </div>
      <div class="stat-item">
        <span class="stat-num" style="color:#16a34a">{{ successCount }}</span>
        <span class="stat-label">成功请求</span>
      </div>
      <div class="stat-item">
        <span class="stat-num" style="color:#dc2626">{{ errorCount }}</span>
        <span class="stat-label">异常请求</span>
      </div>
      <div class="stat-item">
        <span class="stat-num">{{ avgDuration }}ms</span>
        <span class="stat-label">平均响应时间</span>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div style="display:flex;gap:10px;margin-bottom:16px;flex-wrap:wrap">
      <input v-model="ipFilter" placeholder="按 IP 地址过滤..." class="filter-input" />
      <select v-model="statusFilter" class="filter-input">
        <option value="">全部状态</option>
        <option value="ok">成功 (2xx)</option>
        <option value="warn">客户端错误 (4xx)</option>
        <option value="error">服务器错误 (5xx)</option>
      </select>
      <select v-model="actionFilter" class="filter-input">
        <option value="">全部操作类型</option>
        <option value="post">帖子相关</option>
        <option value="user">用户相关</option>
        <option value="comment">评论相关</option>
        <option value="interact">互动相关</option>
        <option value="other">其他</option>
      </select>
    </div>

    <!-- 日志表格 -->
    <div class="table-card">
      <table class="log-table">
        <thead>
          <tr>
            <th style="width:140px">时间</th>
            <th>操作描述</th>
            <th style="width:130px">IP 地址</th>
            <th style="width:90px">访问者</th>
            <th style="width:110px">请求状态</th>
            <th style="width:100px">响应耗时</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in filteredLogs" :key="log.id" :class="{ 'row-error': log.statusCode >= 500 }">
            <td class="time-cell">
              <div>{{ formatTime(log.createdAt) }}</div>
              <div class="time-relative">{{ relativeTime(log.createdAt) }}</div>
            </td>
            <td>
              <div style="display:flex;align-items:center;gap:6px">
                <span :class="['method-badge', log.method?.toLowerCase()]">{{ log.method }}</span>
                <span class="action-desc">{{ describeAction(log.method, log.path) }}</span>
              </div>
              <div class="path-hint">{{ log.path }}</div>
            </td>
            <td>{{ log.ip }}</td>
            <td>
              <span v-if="log.userId" class="user-tag">用户 #{{ log.userId }}</span>
              <span v-else class="guest-tag">游客</span>
            </td>
            <td>
              <span :class="['status-badge', statusClass(log.statusCode)]">
                {{ log.statusCode }} {{ describeStatus(log.statusCode) }}
              </span>
            </td>
            <td>
              <span :class="['duration-badge', durationClass(log.durationMs)]">
                {{ log.durationMs }}ms
              </span>
              <span class="duration-label">{{ durationLabel(log.durationMs) }}</span>
            </td>
          </tr>
          <tr v-if="filteredLogs.length === 0">
            <td colspan="6" style="text-align:center;padding:32px;color:#94a3b8">暂无匹配的日志记录</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getAdminLogs } from '@/api'

const logs = ref([])
const ipFilter = ref('')
const statusFilter = ref('')
const actionFilter = ref('')
let timer = null
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

// 统计数据
const successCount = computed(() => logs.value.filter(l => l.statusCode < 400).length)
const errorCount = computed(() => logs.value.filter(l => l.statusCode >= 400).length)
const avgDuration = computed(() => {
  if (!logs.value.length) return 0
  const sum = logs.value.reduce((acc, l) => acc + (l.durationMs || 0), 0)
  return Math.round(sum / logs.value.length)
})

// 筛选逻辑
const filteredLogs = computed(() => {
  return logs.value.filter(l => {
    if (ipFilter.value && !l.ip?.includes(ipFilter.value)) return false
    if (statusFilter.value) {
      const cls = statusClass(l.statusCode)
      if (cls !== statusFilter.value) return false
    }
    if (actionFilter.value) {
      const cat = pathCategory(l.path)
      if (cat !== actionFilter.value) return false
    }
    return true
  })
})

async function load() {
  try {
    const res = await getAdminLogs(userId)
    if (res.data.code === 200) logs.value = res.data.data
  } catch (e) { console.error(e) }
}

// 将 API 路径 + 方法 转换为可读的中文操作描述
function describeAction(method, path) {
  if (!path) return '未知操作'
  const m = method?.toUpperCase()
  const p = path.replace(/\/\d+/g, '/{id}')  // 将数字 ID 归一化

  const map = {
    'GET /api/posts':                   '浏览帖子列表',
    'GET /api/posts/{id}':              '查看帖子内容',
    'POST /api/posts':                  '发布新帖子',
    'PUT /api/posts/{id}':              '编辑帖子',
    'DELETE /api/posts/{id}':           '删除帖子',
    'GET /api/posts/{id}/comments':     '查看帖子评论',
    'POST /api/comments':               '发表评论',
    'DELETE /api/comments/{id}':        '删除评论',
    'POST /api/users/login':            '用户登录',
    'POST /api/users/register':         '用户注册',
    'GET /api/users/{id}':              '查看用户资料',
    'PUT /api/users/{id}':              '修改用户信息',
    'PUT /api/users/{id}/avatar':       '更换头像',
    'PUT /api/users/{id}/password':     '修改密码',
    'POST /api/likes':                  '点赞',
    'DELETE /api/likes/{id}':           '取消点赞',
    'POST /api/favorites':              '收藏帖子',
    'DELETE /api/favorites/{id}':       '取消收藏',
    'GET /api/messages':                '查看私信',
    'POST /api/messages':               '发送私信',
    'GET /api/notifications':           '查看通知',
    'PUT /api/notifications/{id}':      '标记通知已读',
    'POST /api/follows':                '关注用户',
    'DELETE /api/follows/{id}':         '取消关注',
    'GET /api/subcategories':           '查看板块列表',
    'GET /api/subcategories/{id}':      '查看板块详情',
    'POST /api/reports':                '举报内容',
    'GET /api/search':                  '搜索内容',
    'GET /api/announcements':           '查看公告',
  }

  const key = `${m} ${p}`
  if (map[key]) return map[key]

  // 模糊匹配兜底
  if (p.includes('/posts'))         return m === 'GET' ? '浏览帖子' : m === 'POST' ? '操作帖子' : '帖子操作'
  if (p.includes('/comments'))      return m === 'GET' ? '查看评论' : '评论操作'
  if (p.includes('/users'))         return m === 'GET' ? '查看用户' : '用户操作'
  if (p.includes('/messages'))      return m === 'GET' ? '查看私信' : '发送私信'
  if (p.includes('/notifications')) return '通知相关'
  if (p.includes('/likes'))         return '点赞操作'
  if (p.includes('/favorites'))     return '收藏操作'
  if (p.includes('/follows'))       return '关注操作'
  if (p.includes('/search'))        return '搜索'
  return `${m} 请求`
}

// 路径分类（用于筛选）
function pathCategory(path) {
  if (!path) return 'other'
  if (path.includes('/posts'))                                    return 'post'
  if (path.includes('/users'))                                    return 'user'
  if (path.includes('/comments'))                                 return 'comment'
  if (path.includes('/likes') || path.includes('/favorites') ||
      path.includes('/follows') || path.includes('/messages') ||
      path.includes('/notifications'))                            return 'interact'
  return 'other'
}

// 状态码 → 中文说明
function describeStatus(code) {
  if (!code) return ''
  if (code === 200) return '成功'
  if (code === 201) return '已创建'
  if (code === 204) return '无内容'
  if (code === 400) return '请求有误'
  if (code === 401) return '未登录'
  if (code === 403) return '无权限'
  if (code === 404) return '未找到'
  if (code === 429) return '请求过频'
  if (code >= 500)  return '服务器错误'
  if (code >= 400)  return '请求错误'
  if (code >= 200)  return '成功'
  return ''
}

function statusClass(code) {
  if (code >= 500) return 'error'
  if (code >= 400) return 'warn'
  return 'ok'
}

// 耗时分级
function durationClass(ms) {
  if (ms > 2000) return 'slow'
  if (ms > 500)  return 'medium'
  return 'fast'
}

function durationLabel(ms) {
  if (ms > 2000) return '很慢'
  if (ms > 500)  return '较慢'
  if (ms > 100)  return '正常'
  return '极快'
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', { hour12: false })
}

function relativeTime(t) {
  if (!t) return ''
  const diff = Date.now() - new Date(t).getTime()
  const s = Math.floor(diff / 1000)
  if (s < 60)   return `${s}秒前`
  if (s < 3600) return `${Math.floor(s / 60)}分钟前`
  if (s < 86400) return `${Math.floor(s / 3600)}小时前`
  return `${Math.floor(s / 86400)}天前`
}

onMounted(() => { load(); timer = setInterval(load, 5000) })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.live-dot { width: 8px; height: 8px; background: #22c55e; border-radius: 50%; display:inline-block; animation: pulse 1.5s infinite; }
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.4} }

/* 统计概览 */
.stats-bar {
  display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;
}
.stat-item {
  background: white; border: 1px solid #e2e8f0; border-radius: 10px;
  padding: 12px 20px; display: flex; flex-direction: column; align-items: center; min-width: 100px;
}
.stat-num { font-size: 22px; font-weight: 700; color: #1e293b; }
.stat-label { font-size: 12px; color: #64748b; margin-top: 2px; }

/* 筛选 */
.filter-input {
  padding: 6px 12px; border: 1px solid #e2e8f0; border-radius: 8px;
  font-size: 13px; outline: none; background: white; color: #1e293b;
}
.filter-input:focus { border-color: #94a3b8; }

/* 表格 */
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.log-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.log-table th { padding: 12px 16px; text-align: left; background: #f8fafc; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; white-space: nowrap; }
.log-table td { padding: 10px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; vertical-align: middle; }
.log-table tr:last-child td { border-bottom: none; }
.row-error { background: #fff5f5; }

/* 时间列 */
.time-cell { white-space: nowrap; }
.time-relative { font-size: 11px; color: #94a3b8; margin-top: 2px; }

/* 操作描述 */
.action-desc { font-weight: 500; color: #1e293b; }
.path-hint { font-size: 11px; color: #94a3b8; margin-top: 3px; font-family: monospace; }

/* 访问者标签 */
.user-tag { font-size: 12px; color: #2563eb; background: #dbeafe; padding: 2px 7px; border-radius: 4px; }
.guest-tag { font-size: 12px; color: #64748b; background: #f1f5f9; padding: 2px 7px; border-radius: 4px; }

/* 方法徽章 */
.method-badge { padding: 2px 7px; border-radius: 4px; font-size: 11px; font-weight: 700; white-space: nowrap; }
.method-badge.get    { background: #dbeafe; color: #2563eb; }
.method-badge.post   { background: #dcfce7; color: #16a34a; }
.method-badge.put    { background: #fef9c3; color: #ca8a04; }
.method-badge.delete { background: #fee2e2; color: #dc2626; }

/* 状态徽章 */
.status-badge { padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; white-space: nowrap; }
.status-badge.ok    { background: #dcfce7; color: #16a34a; }
.status-badge.warn  { background: #fef9c3; color: #ca8a04; }
.status-badge.error { background: #fee2e2; color: #dc2626; }

/* 耗时徽章 */
.duration-badge { padding: 2px 7px; border-radius: 4px; font-size: 11px; font-weight: 600; }
.duration-badge.fast   { background: #dcfce7; color: #16a34a; }
.duration-badge.medium { background: #fef9c3; color: #ca8a04; }
.duration-badge.slow   { background: #fee2e2; color: #dc2626; }
.duration-label { font-size: 11px; color: #94a3b8; margin-left: 4px; }
</style>
