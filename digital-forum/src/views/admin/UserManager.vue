<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">用户管理</h2>
    <div class="table-card">
      <table class="table">
        <thead><tr><th>头像</th><th>用户名</th><th>邮箱</th><th>注册时间</th><th>发帖数</th><th>等级</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td><img :src="u.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=' + u.username" class="avatar" /></td>
            <td>{{ u.username }}</td>
            <td>{{ u.email }}</td>
            <td>{{ u.createdAt ? u.createdAt.slice(0,10) : '-' }}</td>
            <td>{{ u.postCount }}</td>
            <td><span class="tag-level">{{ u.level }}</span></td>
            <td><span :class="u.banned ? 'tag-banned' : 'tag-normal'">{{ u.banned ? '已封禁' : '正常' }}</span></td>
            <td>
              <button v-if="!u.banned" class="btn-danger" @click="ban(u)">封禁</button>
              <button v-else class="btn-success" @click="unban(u)">解封</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminUsers, banUser, unbanUser } from '@/api'

const users = ref([])
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

onMounted(async () => {
  const r = await getAdminUsers(userId)
  if (r.data.code === 200) users.value = r.data.data
})

async function ban(u) {
  await banUser(userId, u.id)
  u.banned = true
}
async function unban(u) {
  await unbanUser(userId, u.id)
  u.banned = false
}
</script>

<style scoped>
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.table { width: 100%; border-collapse: collapse; font-size: 14px; }
.table th { background: #f8fafc; padding: 12px 16px; text-align: left; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; }
.table td { padding: 12px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.avatar { width: 32px; height: 32px; border-radius: 50%; }
.tag-level { background: #ede9fe; color: #7c3aed; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.tag-normal { background: #dcfce7; color: #16a34a; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.tag-banned { background: #fee2e2; color: #dc2626; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.btn-danger { background: #ef4444; color: white; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-success { background: #22c55e; color: white; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
</style>
