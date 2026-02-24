<template>
  <div class="leaderboard-page">
    <div class="container">
      <div class="page-header">
        <h2>🏆 产品评分排行榜</h2>
        <p class="page-desc">基于所有用户评分的综合排名</p>
      </div>

      <!-- 数码产品 -->
      <div>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else-if="!list.length" class="empty-state">暂无设备数据</div>
        <div v-else class="rank-list">
          <div v-for="item in list" :key="item.deviceId" class="rank-item" @click="goDevice(item)">
            <div class="rank-num" :class="item.avgScore ? 'rank-' + (ratedRank(item) + 1) : 'rank-none'">
              {{ item.avgScore ? ratedRank(item) + 1 : '—' }}
            </div>
            <div class="rank-info">
              <div class="rank-name">{{ item.name }}</div>
              <div class="rank-brand">{{ item.brand }}</div>
            </div>
            <div class="rank-score">
              <template v-if="item.avgScore">
                <div class="score-stars">
                  <span v-for="s in 5" :key="s" class="score-star" :class="{ filled: s <= Math.round(item.avgScore) }">★</span>
                </div>
                <div class="score-num">{{ item.avgScore }} <span class="score-count">（{{ item.count }}人）</span></div>
              </template>
              <div v-else class="no-rating">暂无评分</div>
            </div>
            <button class="view-btn">查看 →</button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTopRated } from '@/api'

const router = useRouter()
const loading = ref(false)
const list = ref([])

const loadList = async () => {
  loading.value = true
  try {
    const res = await getTopRated()
    if (res.data.code === 200) list.value = res.data.data
  } catch (e) {}
  loading.value = false
}

const ratedItems = computed(() => list.value.filter(i => i.avgScore))
const ratedRank = (item) => ratedItems.value.indexOf(item)

const goDevice = (item) => {
  router.push(`/device/${item.category}/${item.brand}/${item.modelKey}`)
}

onMounted(loadList)
</script>

<style scoped>
.leaderboard-page { padding: 24px 0; min-height: 100vh; background: #f8fafc; }
.container { max-width: 800px; margin: 0 auto; padding: 0 20px; }

.page-header { margin-bottom: 24px; }
.page-header h2 { font-size: 24px; font-weight: 700; color: #1e293b; margin-bottom: 4px; }
.page-desc { font-size: 14px; color: #94a3b8; }

.tabs { display: flex; gap: 8px; margin-bottom: 20px; }
.tab-btn {
  padding: 10px 24px;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  background: white;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}
.tab-btn.active { border-color: #2563eb; background: #2563eb; color: white; }

.loading-state, .empty-state { text-align: center; padding: 60px; color: #94a3b8; background: white; border-radius: 12px; }

.rank-list { display: flex; flex-direction: column; gap: 12px; }

.rank-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.rank-item:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.08); border-color: #cbd5e1; }

.rank-num {
  width: 32px; height: 32px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 700;
  background: #f1f5f9; color: #64748b;
  flex-shrink: 0;
}
.rank-1 { background: #fef3c7; color: #92400e; }
.rank-2 { background: #f1f5f9; color: #475569; }
.rank-3 { background: #fef2f2; color: #991b1b; }
.rank-none { background: #f8fafc; color: #cbd5e1; }
.no-rating { font-size: 13px; color: #94a3b8; }

.rank-info { flex: 1; min-width: 0; }
.rank-name { font-size: 15px; font-weight: 600; color: #1e293b; }
.rank-brand { font-size: 12px; color: #94a3b8; margin-top: 2px; }

.rank-score { display: flex; flex-direction: column; align-items: flex-end; gap: 3px; }
.score-stars { display: flex; gap: 2px; }
.score-star { font-size: 14px; color: #d1d5db; }
.score-star.filled { color: #f59e0b; }
.score-num { font-size: 14px; font-weight: 700; color: #1e293b; }
.score-count { font-size: 12px; color: #94a3b8; font-weight: 400; }

.view-btn {
  padding: 6px 14px;
  background: #eff6ff;
  color: #2563eb;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  flex-shrink: 0;
}
.view-btn:hover { background: #dbeafe; }

.coming-soon {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 12px;
  border: 2px dashed #e2e8f0;
}
.coming-icon { font-size: 56px; margin-bottom: 16px; }
.coming-soon h3 { font-size: 18px; color: #1e293b; margin-bottom: 8px; }
.coming-soon p { color: #94a3b8; }
</style>
