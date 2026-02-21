<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">评论管理</h2>
    <div class="table-card">
      <table class="table">
        <thead><tr><th>内容</th><th>作者</th><th>帖子ID</th><th>时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="c in comments" :key="c.id">
            <td class="content-cell">{{ c.content }}</td>
            <td>{{ c.authorName }}</td>
            <td>{{ c.postId }}</td>
            <td>{{ c.createdAt ? c.createdAt.slice(0,10) : '-' }}</td>
            <td><button class="btn-danger" @click="del(c)">删除</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminComments, deleteAdminComment } from '@/api'

const comments = ref([])
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

onMounted(async () => {
  const r = await getAdminComments(userId)
  if (r.data.code === 200) comments.value = r.data.data
})

async function del(c) {
  if (!confirm('确认删除？')) return
  await deleteAdminComment(userId, c.id)
  comments.value = comments.value.filter(x => x.id !== c.id)
}
</script>

<style scoped>
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.table { width: 100%; border-collapse: collapse; font-size: 14px; }
.table th { background: #f8fafc; padding: 12px 16px; text-align: left; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; }
.table td { padding: 12px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.content-cell { max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.btn-danger { background: #ef4444; color: white; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
</style>
