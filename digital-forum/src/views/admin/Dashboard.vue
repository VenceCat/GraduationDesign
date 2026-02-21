<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">仪表盘</h2>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-label">总帖子</div>
        <div class="stat-value">{{ stats.totalPosts || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">总用户</div>
        <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日访问</div>
        <div class="stat-value">{{ stats.todayVisits || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">总访问量</div>
        <div class="stat-value">{{ stats.totalVisits || 0 }}</div>
      </div>
      <div class="stat-card" style="border-color:#fca5a5">
        <div class="stat-label" style="color:#ef4444">待处理举报</div>
        <div class="stat-value" style="color:#ef4444">{{ pendingReports }}</div>
      </div>
    </div>

    <!-- 折线图 + 饼图 -->
    <div style="display:grid;grid-template-columns:2fr 1fr;gap:24px;margin-bottom:24px">
      <div class="chart-card" style="margin-bottom:0">
        <div class="card-title">最近7天访问量</div>
        <canvas ref="chartCanvas" height="80"></canvas>
      </div>
      <div class="chart-card" style="margin-bottom:0">
        <div class="card-title">分类分布</div>
        <canvas ref="pieCanvas" height="160"></canvas>
      </div>
    </div>

    <!-- Top10帖子 -->
    <div class="chart-card">
      <div class="card-title">浏览量 Top 10 帖子</div>
      <div v-for="(p, i) in detail.top10Posts" :key="p.id" class="top-item">
        <span class="top-rank">{{ i + 1 }}</span>
        <span class="top-title">{{ p.title }}</span>
        <span class="top-count">{{ p.viewCount }} 次</span>
      </div>
    </div>

    <!-- 最近举报 -->
    <div class="chart-card">
      <div class="card-title">🚨 最近举报（待处理）</div>
      <div v-if="recentReports.length === 0" style="color:#94a3b8;font-size:14px">暂无待处理举报</div>
      <div v-for="r in recentReports" :key="r.id" class="report-item">
        <span class="report-type">{{ r.targetType === 'POST' ? '帖子' : r.targetType }}</span>
        <span class="report-reason">{{ r.reason }}</span>
        <span class="report-meta">{{ r.reporterName }} · {{ r.createdAt ? r.createdAt.slice(0,10) : '-' }}</span>
      </div>
    </div>

    <!-- 异常预警 -->
    <div class="anomaly-card" v-if="anomalies.length > 0">
      <div class="card-title" style="color:#ef4444">⚠️ 异常行为预警</div>
      <div v-for="(a, i) in anomalies" :key="i" class="anomaly-item">
        <span class="anomaly-tag">{{ typeLabel(a.type) }}</span>
        <span class="anomaly-desc">{{ anomalyDetail(a) }}</span>
        <span class="anomaly-count">{{ a.count }} 次</span>
      </div>
    </div>
    <div class="anomaly-card" v-else>
      <div class="card-title">✅ 无异常行为</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { getAdminStats, getAdminAnomalies, getAdminStatsDetail, getAdminReports } from '@/api'
import { Chart, LineElement, PointElement, LineController, CategoryScale, LinearScale, Tooltip, ArcElement, PieController } from 'chart.js'

Chart.register(LineElement, PointElement, LineController, CategoryScale, LinearScale, Tooltip, ArcElement, PieController)

const stats = ref({})
const anomalies = ref([])
const detail = ref({ top10Posts: [] })
const reports = ref([])
const chartCanvas = ref(null)
const pieCanvas = ref(null)
let chartInstance = null
let pieInstance = null
let timer = null

const userId = JSON.parse(localStorage.getItem('user') || '{}').id

async function load() {
  try {
    const [statsRes, anomalyRes, detailRes, reportsRes] = await Promise.all([
      getAdminStats(userId),
      getAdminAnomalies(userId),
      getAdminStatsDetail(userId),
      getAdminReports(userId)
    ])
    if (statsRes.data.code === 200) {
      stats.value = statsRes.data.data
      renderChart(statsRes.data.data.last7Days || [])
    }
    if (anomalyRes.data.code === 200) anomalies.value = anomalyRes.data.data
    if (detailRes.data.code === 200) {
      detail.value = detailRes.data.data
      renderPie(detailRes.data.data.categoryDistribution || {})
    }
    if (reportsRes.data.code === 200) reports.value = reportsRes.data.data
  } catch (e) { console.error(e) }
}

function renderChart(last7Days) {
  if (!chartCanvas.value) return
  if (chartInstance) chartInstance.destroy()
  chartInstance = new Chart(chartCanvas.value, {
    type: 'line',
    data: {
      labels: last7Days.map(d => d.date.slice(5)),
      datasets: [{ label: '访问量', data: last7Days.map(d => d.count), borderColor: '#2563eb', backgroundColor: 'rgba(37,99,235,0.1)', tension: 0.3, fill: true }]
    },
    options: { responsive: true, plugins: { legend: { display: false } } }
  })
}

function renderPie(catDist) {
  if (!pieCanvas.value) return
  if (pieInstance) pieInstance.destroy()
  const labels = Object.keys(catDist)
  const data = Object.values(catDist)
  const colors = ['#2563eb','#7c3aed','#db2777','#ea580c','#16a34a','#0891b2','#ca8a04','#dc2626']
  pieInstance = new Chart(pieCanvas.value, {
    type: 'pie',
    data: { labels, datasets: [{ data, backgroundColor: colors.slice(0, labels.length) }] },
    options: { responsive: true, plugins: { legend: { position: 'bottom', labels: { font: { size: 11 } } } } }
  })
}

onMounted(() => { load(); timer = setInterval(load, 30000) })
onUnmounted(() => { clearInterval(timer); if (chartInstance) chartInstance.destroy(); if (pieInstance) pieInstance.destroy() })

const typeLabel = (type) => ({ HIGH_FREQ_IP: '高频IP', HIGH_FREQ_POST: '刷帖', MASS_REGISTER: '批量注册', OFF_HOURS: '非工作时段' }[type] || type)
const anomalyDetail = (a) => {
  if (a.type === 'HIGH_FREQ_POST') return `${a.ip} → ${a.path}`
  if (a.type === 'OFF_HOURS') return `凌晨 ${a.hour} 点`
  return a.ip
}
const pendingReports = computed(() => reports.value.filter(r => r.status === 'PENDING').length)
const recentReports = computed(() => reports.value.filter(r => r.status === 'PENDING').slice(0, 5))
</script>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; margin-bottom: 24px; }
.stat-card { background: white; border-radius: 12px; padding: 20px; border: 1px solid #e2e8f0; }
.stat-label { font-size: 13px; color: #64748b; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 700; color: #1e293b; }
.chart-card, .anomaly-card { background: white; border-radius: 12px; padding: 20px; border: 1px solid #e2e8f0; margin-bottom: 24px; }
.card-title { font-size: 15px; font-weight: 600; color: #1e293b; margin-bottom: 16px; }
.anomaly-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f1f5f9; font-size: 14px; }
.anomaly-count { color: #64748b; }
.top-item { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid #f1f5f9; font-size: 14px; }
.top-rank { width: 24px; height: 24px; background: #e2e8f0; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 700; flex-shrink: 0; }
.top-title { flex: 1; color: #1e293b; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.top-count { color: #64748b; flex-shrink: 0; }
.report-item { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid #f1f5f9; font-size: 14px; }
.report-type { background: #fee2e2; color: #dc2626; padding: 2px 8px; border-radius: 12px; font-size: 12px; flex-shrink: 0; }
.report-reason { flex: 1; color: #1e293b; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.report-meta { color: #94a3b8; font-size: 12px; flex-shrink: 0; }
</style>
