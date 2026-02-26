<template>
  <div class="browser-page">
    <div class="container">
      <!-- 面包屑 -->
      <div class="breadcrumb">
        <span class="crumb" :class="{ link: level > 0 }" @click="level > 0 && reset()">全部分类</span>
        <template v-if="level >= 1">
          <span class="crumb-sep">›</span>
          <span class="crumb" :class="{ link: level > 1 }" @click="level > 1 && backToBrands()">
            {{ activeCat.icon }} {{ activeCat.name }}
          </span>
        </template>
        <template v-if="level >= 2">
          <span class="crumb-sep">›</span>
          <span class="crumb">{{ activeBrand.name }}</span>
        </template>
      </div>

      <!-- Level 0: 分类卡片 -->
      <div v-if="level === 0">
        <h2 class="section-title">选择分类</h2>
        <div class="cat-grid">
          <div v-for="cat in categories" :key="cat.id" class="cat-card" @click="selectCat(cat)">
            <span class="cat-emoji">{{ cat.icon }}</span>
            <span class="cat-name">{{ cat.name }}</span>
            <span class="cat-arrow">›</span>
          </div>
        </div>
      </div>

      <!-- Level 1: 品牌板块卡片 -->
      <div v-else-if="level === 1">
        <div class="level-header">
          <button class="back-btn" @click="reset()">← 返回</button>
          <h2 class="section-title" style="margin:0">{{ activeCat.icon }} {{ activeCat.name }} · 品牌板块</h2>
        </div>
        <div v-if="loadingBrands" class="loading-row">
          <div v-for="i in 6" :key="i" class="skeleton-brand"></div>
        </div>
        <div v-else-if="brands.length === 0" class="empty-state">
          <span style="font-size:36px">📭</span>
          <p>该分类暂无品牌板块</p>
        </div>
        <div v-else class="brand-grid">
          <div v-for="b in brands" :key="b.id" class="brand-card" @click="selectBrand(b)">
            <div class="brand-img-wrap">
              <img v-if="b.imageUrl" :src="'http://localhost:8088' + b.imageUrl" class="brand-img" />
              <div v-else class="brand-placeholder">{{ b.name.charAt(0) }}</div>
            </div>
            <div class="brand-name">{{ b.name }}</div>
            <div class="brand-key">{{ b.subKey }}</div>
          </div>
        </div>
      </div>

      <!-- Level 2: 型号列表 -->
      <div v-else-if="level === 2">
        <div class="level-header">
          <button class="back-btn" @click="backToBrands()">← 返回</button>
          <h2 class="section-title" style="margin:0">{{ activeBrand.name }} · 型号列表</h2>
        </div>
        <div v-if="loadingModels" class="loading-row">
          <div v-for="i in 8" :key="i" class="skeleton-model"></div>
        </div>
        <div v-else-if="models.length === 0" class="empty-state">
          <span style="font-size:36px">📭</span>
          <p>该品牌暂无型号</p>
        </div>
        <div v-else class="model-grid">
          <div v-for="m in models" :key="m.id" class="model-card" @click="goToBoard(m)">
            <div class="model-img-wrap">
              <img v-if="m.imageUrl" :src="'http://localhost:8088' + m.imageUrl" class="model-img" />
              <div v-else class="model-placeholder">{{ m.name.charAt(0) }}</div>
            </div>
            <div class="model-name">{{ m.name }}</div>
            <div class="model-action">进入板块 ›</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { getSubcategories, getDeviceModels } from '@/api'

const router = useRouter()

const categories = [
  { id: 'phone',  name: '手机数码',   icon: '📱' },
  { id: 'laptop', name: '笔记本电脑', icon: '💻' },
  { id: 'camera', name: '摄影器材',   icon: '📷' },
  { id: 'audio',  name: '音频设备',   icon: '🎧' },
  { id: 'smart',  name: '智能穿戴',   icon: '⌚' }
]

const level = ref(0)
const activeCat = ref(null)
const activeBrand = ref(null)
const brands = ref([])
const models = ref([])
const loadingBrands = ref(false)
const loadingModels = ref(false)

function reset() { level.value = 0; activeCat.value = null; activeBrand.value = null }
function backToBrands() { level.value = 1; activeBrand.value = null }

async function selectCat(cat) {
  activeCat.value = cat
  level.value = 1
  loadingBrands.value = true
  brands.value = []
  try {
    const r = await getSubcategories(cat.id)
    if (r.data.code === 200) brands.value = r.data.data
  } finally {
    loadingBrands.value = false
  }
}

async function selectBrand(brand) {
  activeBrand.value = brand
  level.value = 2
  loadingModels.value = true
  models.value = []
  try {
    const r = await getDeviceModels(activeCat.value.id, brand.subKey)
    if (r.data.code === 200) models.value = r.data.data
  } finally {
    loadingModels.value = false
  }
}

function goToBoard(model) {
  router.push(`/device/${activeCat.value.id}/${activeBrand.value.subKey}/${model.key}`)
}
</script>

<style scoped>
.browser-page { padding: 32px 0 60px; }
.container { max-width: 1100px; margin: 0 auto; padding: 0 24px; }

/* breadcrumb */
.breadcrumb { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #94a3b8; margin-bottom: 28px; }
.crumb { color: #94a3b8; }
.crumb.link { color: #2563eb; cursor: pointer; }
.crumb.link:hover { text-decoration: underline; }
.crumb-sep { color: #cbd5e1; }

.section-title { font-size: 18px; font-weight: 700; color: #1e293b; margin-bottom: 20px; }
.level-header { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.back-btn { padding: 6px 14px; background: #f1f5f9; border: none; border-radius: 8px; font-size: 13px; color: #64748b; cursor: pointer; }
.back-btn:hover { background: #e2e8f0; }

/* category grid */
.cat-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 16px; }
.cat-card { display: flex; align-items: center; gap: 12px; padding: 20px 18px; background: white; border: 1px solid #e2e8f0; border-radius: 14px; cursor: pointer; transition: all 0.2s; }
.cat-card:hover { border-color: #2563eb; box-shadow: 0 4px 16px rgba(37,99,235,0.1); transform: translateY(-2px); }
.cat-emoji { font-size: 28px; }
.cat-name { flex: 1; font-size: 15px; font-weight: 600; color: #1e293b; }
.cat-arrow { color: #94a3b8; font-size: 18px; }

/* brand grid */
.brand-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 16px; }
.brand-card { display: flex; flex-direction: column; align-items: center; gap: 10px; padding: 20px 12px 16px; background: white; border: 1px solid #e2e8f0; border-radius: 14px; cursor: pointer; transition: all 0.2s; }
.brand-card:hover { border-color: #2563eb; box-shadow: 0 4px 16px rgba(37,99,235,0.1); transform: translateY(-2px); }
.brand-img-wrap { width: 64px; height: 64px; }
.brand-img { width: 64px; height: 64px; object-fit: cover; border-radius: 12px; }
.brand-placeholder { width: 64px; height: 64px; background: #e2e8f0; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; font-weight: 700; color: #64748b; }
.brand-name { font-size: 14px; font-weight: 600; color: #1e293b; text-align: center; }
.brand-key { font-size: 11px; color: #94a3b8; font-family: monospace; background: #f1f5f9; padding: 2px 8px; border-radius: 4px; }

/* model grid */
.model-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 16px; }
.model-card { display: flex; flex-direction: column; align-items: center; gap: 10px; padding: 20px 12px 14px; background: white; border: 1px solid #e2e8f0; border-radius: 14px; cursor: pointer; transition: all 0.2s; }
.model-card:hover { border-color: #2563eb; box-shadow: 0 4px 16px rgba(37,99,235,0.1); transform: translateY(-2px); }
.model-img-wrap { width: 80px; height: 80px; }
.model-img { width: 80px; height: 80px; object-fit: cover; border-radius: 12px; }
.model-placeholder { width: 80px; height: 80px; background: #e2e8f0; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 28px; font-weight: 700; color: #64748b; }
.model-name { font-size: 13px; font-weight: 600; color: #1e293b; text-align: center; line-height: 1.4; }
.model-action { font-size: 12px; color: #2563eb; }

/* skeleton */
.loading-row { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 16px; }
.skeleton-brand, .skeleton-model { height: 140px; background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%); background-size: 200% 100%; border-radius: 14px; animation: shimmer 1.2s infinite; }
@keyframes shimmer { 0% { background-position: 200% 0; } 100% { background-position: -200% 0; } }

/* empty */
.empty-state { display: flex; flex-direction: column; align-items: center; padding: 80px 0; color: #94a3b8; font-size: 14px; gap: 8px; }
</style>
