<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">公告管理</h2>
    <button class="btn-create" @click="showForm = true">+ 新建公告</button>

    <!-- 新建弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal">
        <h3 style="margin-bottom:16px">新建公告</h3>
        <input v-model="form.title" placeholder="标题" class="input" />
        <textarea v-model="form.content" placeholder="内容" class="input textarea"></textarea>
        <label class="checkbox-row"><input type="checkbox" v-model="form.isPinned" /> 置顶</label>
        <div style="display:flex;gap:8px;margin-top:16px">
          <button class="btn-submit" @click="submit">发布</button>
          <button class="btn-cancel" @click="showForm = false">取消</button>
        </div>
      </div>
    </div>

    <div class="table-card" style="margin-top:16px">
      <table class="table">
        <thead><tr><th>标题</th><th>内容</th><th>置顶</th><th>时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="a in announcements" :key="a.id">
            <td>{{ a.title }}</td>
            <td class="content-cell">{{ a.content }}</td>
            <td><span :class="a.isPinned ? 'tag-pinned' : 'tag-normal'">{{ a.isPinned ? '是' : '否' }}</span></td>
            <td>{{ a.createdAt ? a.createdAt.slice(0,10) : '-' }}</td>
            <td>
              <button class="btn-pin" :class="a.isPinned ? 'btn-pin-active' : ''" @click="togglePin(a)" style="margin-right:6px">{{ a.isPinned ? '取消置顶' : '置顶' }}</button>
              <button class="btn-danger" @click="del(a)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAnnouncements, createAnnouncement, deleteAnnouncement, toggleAnnouncementPin } from '@/api'

const announcements = ref([])
const showForm = ref(false)
const form = ref({ title: '', content: '', isPinned: false })
const userId = JSON.parse(localStorage.getItem('user') || '{}').id

onMounted(async () => {
  const r = await getAnnouncements()
  if (r.data.code === 200) announcements.value = r.data.data
})

async function submit() {
  if (!form.value.title.trim()) return
  const r = await createAnnouncement(userId, form.value)
  if (r.data.code === 200) {
    announcements.value.unshift(r.data.data)
    announcements.value.sort((a, b) => (b.isPinned - a.isPinned) || (b.createdAt > a.createdAt ? 1 : -1))
    form.value = { title: '', content: '', isPinned: false }
    showForm.value = false
  }
}

async function del(a) {
  if (!confirm('确认删除？')) return
  await deleteAnnouncement(userId, a.id)
  announcements.value = announcements.value.filter(x => x.id !== a.id)
}

async function togglePin(a) {
  const r = await toggleAnnouncementPin(userId, a.id)
  if (r.data.code === 200) {
    a.isPinned = r.data.data.isPinned
    announcements.value.sort((x, y) => (y.isPinned - x.isPinned) || (y.createdAt > x.createdAt ? 1 : -1))
  }
}
</script>

<style scoped>
.btn-create { background: #2563eb; color: white; border: none; padding: 8px 18px; border-radius: 8px; cursor: pointer; font-size: 14px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: white; border-radius: 12px; padding: 24px; width: 440px; }
.input { width: 100%; box-sizing: border-box; border: 1px solid #e2e8f0; border-radius: 8px; padding: 8px 12px; font-size: 14px; margin-bottom: 12px; }
.textarea { height: 100px; resize: vertical; }
.checkbox-row { display: flex; align-items: center; gap: 8px; font-size: 14px; cursor: pointer; }
.btn-submit { background: #2563eb; color: white; border: none; padding: 8px 20px; border-radius: 8px; cursor: pointer; font-size: 14px; }
.btn-cancel { background: #f1f5f9; color: #64748b; border: none; padding: 8px 20px; border-radius: 8px; cursor: pointer; font-size: 14px; }
.table-card { background: white; border-radius: 12px; border: 1px solid #e2e8f0; overflow: auto; }
.table { width: 100%; border-collapse: collapse; font-size: 14px; }
.table th { background: #f8fafc; padding: 12px 16px; text-align: left; color: #64748b; font-weight: 600; border-bottom: 1px solid #e2e8f0; }
.table td { padding: 12px 16px; border-bottom: 1px solid #f1f5f9; color: #1e293b; }
.content-cell { max-width: 250px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tag-pinned { background: #fef9c3; color: #ca8a04; padding: 2px 8px; border-radius: 12px; font-size: 12px; }
.tag-normal { color: #94a3b8; font-size: 12px; }
.btn-danger { background: #ef4444; color: white; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-pin { background: #f1f5f9; color: #475569; border: none; padding: 4px 12px; border-radius: 6px; cursor: pointer; font-size: 13px; }
.btn-pin-active { background: #fef9c3; color: #ca8a04; }</style>
