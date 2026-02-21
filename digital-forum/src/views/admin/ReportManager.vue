<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">举报管理</h2>
    <div class="table-card">
      <table class="table">
        <thead><tr><th>举报人</th><th>类型</th><th>目标ID</th><th>原因</th><th>状态</th><th>时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="r in reports" :key="r.id">
            <td>{{ r.reporterName }}</td>
            <td>{{ r.targetType }}</td>
            <td>{{ r.targetId }}</td>
            <td class="reason-cell">{{ r.reason }}</td>
            <td><span :class="r.status === 'RESOLVED' ? 'tag-resolved' : 'tag-pending'">{{ r.status === 'RESOLVED' ? '已处理' : '待处理' }}</span></td>
            <td>{{ r.createdAt ? r.createdAt.slice(0,10) : '-' }}</td>
            <td><button v-if="r.status !== 'RESOLVED'" class="btn-resolve" @click="resolve(r)">处理</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminReports, resolveReport } from '@/api'

const reports = ref([])
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

onMounted(async () => {
  const res = await getAdminReports(userId)
  if (res.data.code === 200) reports.value = res.data.data
})

async function resolve(r) {
  await resolveReport(userId, r.id)
  r.status = 'RESOLVED'
}
</script>

<style scoped>
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.table { width: 100%; border-collapse: collapse; font-size: 14px; }
.table th { background: #f8fafc; padding: 12px 16px; text-align: left; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; }
.table td { padding: 12px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.reason-cell { max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tag-pending { background: #fef9c3; color: #ca8a04; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.tag-resolved { background: #dcfce7; color: #16a34a; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.btn-resolve { background: #2563eb; color: white; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
</style>
