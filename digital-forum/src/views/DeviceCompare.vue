<template>
  <div class="compare-page">
    <div class="container">
      <div class="page-header">
        <button class="back-btn" @click="$router.back()">← 返回</button>
        <h2>产品参数对比</h2>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="!models.length" class="empty">请选择要对比的产品</div>

      <div v-else class="compare-table-wrap">
        <table class="compare-table">
          <thead>
            <tr>
              <th class="spec-col">参数</th>
              <th v-for="m in models" :key="m.id" class="model-col">
                <div class="model-header">
                  <img v-if="m.imageUrl" :src="'http://localhost:8088' + m.imageUrl" class="model-img" />
                  <div class="model-name">{{ m.name }}</div>
                  <div class="model-brand">{{ m.brand }}</div>
                </div>
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="key in allSpecKeys" :key="key" :class="{ diff: isDiff(key) }">
              <td class="spec-key">{{ key }}</td>
              <td v-for="m in models" :key="m.id" class="spec-val">
                {{ getSpec(m, key) || '—' }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { compareDevices } from '@/api'

const route = useRoute()
const loading = ref(true)
const models = ref([])

const allSpecKeys = computed(() => {
  const keys = new Set()
  models.value.forEach(m => (m.specs || []).forEach(s => keys.add(s.key)))
  return [...keys]
})

const getSpec = (model, key) => {
  const s = (model.specs || []).find(s => s.key === key)
  return s ? s.value : null
}

const isDiff = (key) => {
  const vals = models.value.map(m => getSpec(m, key))
  return new Set(vals).size > 1
}

onMounted(async () => {
  const ids = (route.query.ids || '').split(',').map(Number).filter(Boolean)
  if (ids.length) {
    try {
      const res = await compareDevices(ids)
      if (res.data.code === 200) models.value = res.data.data
    } catch (e) {}
  }
  loading.value = false
})
</script>

<style scoped>
.compare-page { padding: 24px 0; min-height: 100vh; background: #f8fafc; }
.container { max-width: 1100px; margin: 0 auto; padding: 0 20px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header h2 { font-size: 20px; font-weight: 700; color: #1e293b; }
.back-btn { padding: 8px 16px; background: white; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; color: #64748b; cursor: pointer; }
.back-btn:hover { background: #f1f5f9; }
.loading, .empty { text-align: center; padding: 60px; color: #94a3b8; background: white; border-radius: 12px; }
.compare-table-wrap { overflow-x: auto; background: white; border-radius: 12px; border: 1px solid #e2e8f0; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.compare-table { width: 100%; border-collapse: collapse; }
.compare-table th, .compare-table td { padding: 12px 16px; text-align: left; border-bottom: 1px solid #f1f5f9; font-size: 14px; }
.spec-col { width: 120px; background: #f8fafc; font-weight: 600; color: #475569; }
.model-col { min-width: 160px; }
.model-header { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 8px 0; }
.model-img { width: 60px; height: 60px; object-fit: contain; border-radius: 8px; }
.model-name { font-weight: 700; color: #1e293b; font-size: 14px; text-align: center; }
.model-brand { font-size: 12px; color: #94a3b8; }
.spec-key { color: #64748b; font-weight: 500; }
.spec-val { color: #374151; }
tr.diff td { background: #fffbeb; }
tr.diff .spec-key { background: #fef3c7; }
tr:last-child td { border-bottom: none; }
</style>
