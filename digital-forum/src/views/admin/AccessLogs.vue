<template>
  <div>
    <div style="display:flex;align-items:center;gap:16px;margin-bottom:24px">
      <h2 style="font-size:22px;color:#1e293b">访问日志</h2>
      <span class="live-dot"></span>
      <span style="font-size:13px;color:#22c55e">实时</span>
      <input v-model="ipFilter" placeholder="按IP过滤..." style="margin-left:auto;padding:6px 12px;border:1px solid #e2e8f0;border-radius:8px;font-size:13px;outline:none" />
    </div>
    <div class="table-card">
      <table class="log-table">
        <thead>
          <tr>
            <th>时间</th><th>路径</th><th>方法</th><th>IP</th><th>状态码</th><th>耗时(ms)</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in filteredLogs" :key="log.id">
            <td>{{ formatTime(log.createdAt) }}</td>
            <td class="path-cell">{{ log.path }}</td>
            <td><span :class="['method-badge', log.method?.toLowerCase()]">{{ log.method }}</span></td>
            <td>{{ log.ip }}</td>
            <td><span :class="['status-badge', statusClass(log.statusCode)]">{{ log.statusCode }}</span></td>
            <td>{{ log.durationMs }}</td>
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
let timer = null
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

const filteredLogs = computed(() =>
  ipFilter.value ? logs.value.filter(l => l.ip?.includes(ipFilter.value)) : logs.value
)

async function load() {
  try {
    const res = await getAdminLogs(userId)
    if (res.data.code === 200) logs.value = res.data.data
  } catch (e) { console.error(e) }
}

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString()
}

function statusClass(code) {
  if (code >= 500) return 'error'
  if (code >= 400) return 'warn'
  return 'ok'
}

onMounted(() => { load(); timer = setInterval(load, 5000) })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.live-dot { width: 8px; height: 8px; background: #22c55e; border-radius: 50%; animation: pulse 1.5s infinite; }
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.4} }
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.log-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.log-table th { padding: 12px 16px; text-align: left; background: #f8fafc; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; white-space: nowrap; }
.log-table td { padding: 10px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.path-cell { max-width: 240px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.method-badge { padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }
.method-badge.get { background: #dbeafe; color: #2563eb; }
.method-badge.post { background: #dcfce7; color: #16a34a; }
.method-badge.put { background: #fef9c3; color: #ca8a04; }
.method-badge.delete { background: #fee2e2; color: #dc2626; }
.status-badge { padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }
.status-badge.ok { background: #dcfce7; color: #16a34a; }
.status-badge.warn { background: #fef9c3; color: #ca8a04; }
.status-badge.error { background: #fee2e2; color: #dc2626; }
</style>
