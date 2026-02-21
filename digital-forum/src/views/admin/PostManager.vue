<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">帖子管理</h2>
    <div class="table-card">
      <table class="table">
        <thead><tr><th>ID</th><th>标题</th><th>作者</th><th>分类</th><th>时间</th><th>浏览量</th><th>置顶</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="p in posts" :key="p.id">
            <td style="color:#94a3b8;font-size:12px">{{ p.id }}</td>
            <td class="title-cell">{{ p.title }}</td>
            <td>{{ p.authorName }}</td>
            <td>{{ p.categoryName }}</td>
            <td>{{ p.createdAt ? p.createdAt.slice(0,10) : '-' }}</td>
            <td>{{ p.viewCount }}</td>
            <td><span :class="p.pinned ? 'tag-pinned' : 'tag-normal'">{{ p.pinned ? '已置顶' : '-' }}</span></td>
            <td style="display:flex;gap:6px">
              <button class="btn-pin" @click="pin(p)">{{ p.pinned ? '取消置顶' : '置顶' }}</button>
              <button class="btn-danger" @click="del(p)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminPosts, deleteAdminPost, pinPost } from '@/api'

const posts = ref([])
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

onMounted(async () => {
  const r = await getAdminPosts(userId)
  if (r.data.code === 200) posts.value = r.data.data
})

async function del(p) {
  if (!confirm('确认删除？')) return
  await deleteAdminPost(userId, p.id)
  posts.value = posts.value.filter(x => x.id !== p.id)
}

async function pin(p) {
  const r = await pinPost(userId, p.id)
  if (r.data.code === 200) p.pinned = r.data.pinned
}
</script>

<style scoped>
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.table { width: 100%; border-collapse: collapse; font-size: 14px; }
.table th { background: #f8fafc; padding: 12px 16px; text-align: left; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; }
.table td { padding: 12px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.title-cell { max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tag-pinned { background: #fef9c3; color: #ca8a04; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.tag-normal { color: #94a3b8; font-size: 12px; }
.btn-pin { background: #f59e0b; color: white; border: none; padding: 4px 10px; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-danger { background: #ef4444; color: white; border: none; padding: 4px 10px; border-radius: 6px; cursor: pointer; font-size: 13px; }
</style>
