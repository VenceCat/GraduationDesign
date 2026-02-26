<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">设备管理</h2>

    <!-- 顶部分类 Tab + 新增品牌按钮 -->
    <div class="cat-tab-bar">
      <button
        v-for="cat in categories" :key="cat.id"
        :class="['cat-tab', activeCat === cat.id && 'active']"
        @click="switchCat(cat.id)"
      >{{ cat.icon }} {{ cat.name }}</button>
      <button class="btn-primary" style="margin-left:auto" @click="openSubCreate">+ 新增品牌</button>
    </div>

    <!-- 品牌卡片网格 -->
    <div v-if="subcategoryList.length === 0" class="empty-guide">
      <span style="font-size:32px">📭</span>
      <div style="font-size:14px;color:#64748b;margin-top:8px">暂无品牌，点击右上角新增</div>
    </div>

    <div v-else class="brand-grid">
      <div
        v-for="brand in subcategoryList" :key="brand.id"
        class="brand-card"
        :class="{ expanded: expandedBrand === brand.id }"
        @click="toggleBrand(brand)"
      >
        <div class="brand-card-img-wrap">
          <img v-if="brand.imageUrl" :src="'http://localhost:8088' + brand.imageUrl" class="brand-card-img" />
          <div v-else class="brand-card-placeholder">{{ brand.name?.charAt(0) }}</div>
        </div>
        <div class="brand-card-name">{{ brand.name }}</div>
        <div class="brand-card-actions" @click.stop>
          <button class="btn-edit" @click="openSubEdit(brand)">编辑</button>
          <button class="btn-delete" @click="handleSubDelete(brand.id)">删除</button>
        </div>
      </div>
    </div>

    <!-- 型号列表面板（网格下方独立展示） -->
    <div v-if="expandedBrand" class="model-inline-panel">
      <div class="model-inline-header">
        <span>{{ expandedBrandName }} 旗下型号</span>
        <button class="btn-primary" @click="openCreate">+ 新增型号</button>
      </div>
      <div v-if="loadingModels" class="loading-tip">加载中...</div>
      <div v-else-if="models.length === 0" class="empty-tip">暂无型号</div>
      <div v-else class="model-inline-list">
        <div v-for="m in models" :key="m.id" class="model-inline-row">
          <img v-if="m.imageUrl" :src="'http://localhost:8088' + m.imageUrl" class="model-thumb" />
          <div v-else class="model-thumb-placeholder">{{ m.name?.charAt(0) }}</div>
          <span class="model-name">{{ m.name }}</span>
          <div class="model-actions">
            <button class="btn-edit" @click="openEdit(m)">编辑</button>
            <button class="btn-delete" @click="handleDelete(m.id)">删除</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 型号弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal=false">
      <div class="modal">
        <h3>{{ editingId ? '编辑型号' : '新增型号' }}</h3>
        <div class="form-group"><label>型号名称</label><input v-model="form.modelName" placeholder="如 iPhone 16 Pro" /></div>
        <div class="form-group"><label>型号Key</label><input v-model="form.modelKey" placeholder="如 iphone-16-pro" /></div>
        <div class="form-group">
          <label>设备图片</label>
          <div style="display:flex;align-items:center;gap:12px">
            <img v-if="form.imageUrl" :src="'http://localhost:8088' + form.imageUrl" style="width:60px;height:60px;object-fit:cover;border-radius:8px;border:1px solid #e2e8f0" />
            <div v-else class="model-thumb-placeholder">图</div>
            <label class="upload-btn">上传图片<input type="file" accept="image/*" style="display:none" @change="handleModelImageUpload" /></label>
          </div>
        </div>
        <div class="form-group">
          <label>参数规格</label>
          <div v-for="(spec, i) in form.specs" :key="i" class="spec-row">
            <input v-model="spec.specKey" placeholder="参数名" />
            <input v-model="spec.specValue" placeholder="参数值" />
            <button @click="form.specs.splice(i,1)" class="btn-remove">×</button>
          </div>
          <button class="btn-add-spec" @click="form.specs.push({specKey:'',specValue:'',sortOrder:form.specs.length})">+ 添加参数</button>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showModal=false">取消</button>
          <button class="btn-primary" @click="handleSave">保存</button>
        </div>
      </div>
    </div>

    <!-- 品牌弹窗 -->
    <div v-if="showSubModal" class="modal-overlay" @click.self="showSubModal=false">
      <div class="modal">
        <h3>{{ editingSubId ? '编辑品牌' : '新增品牌' }}</h3>
        <div class="form-group"><label>名称</label><input v-model="subForm.name" placeholder="如 Apple" class="form-input" /></div>
        <div class="form-group"><label>Key（用于URL）</label><input v-model="subForm.subKey" placeholder="如 apple" class="form-input" /></div>
        <div class="form-group">
          <label>Logo图片</label>
          <label class="upload-area">
            <img v-if="subForm.imageUrl" :src="'http://localhost:8088' + subForm.imageUrl" class="upload-preview" />
            <div v-else class="upload-placeholder">
              <span style="font-size:24px">🖼️</span>
              <span style="font-size:12px;color:#94a3b8;margin-top:4px">点击上传图片</span>
            </div>
            <input type="file" accept="image/*" style="display:none" @change="handleSubImageUpload" />
          </label>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showSubModal=false">取消</button>
          <button class="btn-primary" @click="handleSubSave">保存</button>
        </div>
      </div>
    </div>

    <!-- Toast -->
    <div v-if="toast.show" :class="['toast', toast.type]">{{ toast.message }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDeviceModels, createDeviceModel, updateDeviceModel, deleteDeviceModel, uploadDeviceImage,
         getAdminSubcategories, createSubcategory, updateSubcategory, deleteSubcategory } from '@/api'

const userId = JSON.parse(localStorage.getItem('user') || '{}').id

const categories = [
  { id: 'phone', name: '手机数码', icon: '📱' },
  { id: 'laptop', name: '笔记本电脑', icon: '💻' },
  { id: 'camera', name: '摄影器材', icon: '📷' },
  { id: 'audio', name: '音频设备', icon: '🎧' },
  { id: 'smart', name: '智能穿戴', icon: '⌚' }
]

const activeCat = ref('phone')
const expandedBrand = ref(null)
const expandedBrandName = ref('')
let selectedBrand = ''

const subcategoryList = ref([])
const models = ref([])
const loadingModels = ref(false)

// 型号弹窗
const showModal = ref(false)
const editingId = ref(null)
const form = ref({ modelName: '', modelKey: '', imageUrl: '', specs: [] })

// 品牌弹窗
const showSubModal = ref(false)
const editingSubId = ref(null)
const subForm = ref({ name: '', subKey: '', imageUrl: '' })

const toast = ref({ show: false, message: '', type: 'success' })
function showToast(message, type = 'success') {
  toast.value = { show: true, message, type }
  setTimeout(() => { toast.value.show = false }, 2000)
}

async function loadSubcategories(catId) {
  const r = await getAdminSubcategories(userId, catId)
  if (r.data.code === 200) subcategoryList.value = r.data.data
}

async function switchCat(catId) {
  activeCat.value = catId
  expandedBrand.value = null
  expandedBrandName.value = ''
  selectedBrand = ''
  models.value = []
  await loadSubcategories(catId)
}

async function toggleBrand(brand) {
  if (expandedBrand.value === brand.id) {
    expandedBrand.value = null
    expandedBrandName.value = ''
    selectedBrand = ''
    return
  }
  expandedBrand.value = brand.id
  expandedBrandName.value = brand.name
  selectedBrand = brand.subKey
  loadingModels.value = true
  try {
    const r = await getDeviceModels(activeCat.value, brand.subKey)
    if (r.data.code === 200) models.value = r.data.data
  } finally {
    loadingModels.value = false
  }
}

async function refreshModels() {
  if (!selectedBrand) return
  const r = await getDeviceModels(activeCat.value, selectedBrand)
  if (r.data.code === 200) models.value = r.data.data
}

// 型号操作
function openCreate() {
  editingId.value = null
  form.value = { modelName: '', modelKey: '', imageUrl: '', specs: [] }
  showModal.value = true
}

function openEdit(m) {
  editingId.value = m.id
  form.value = { modelName: m.name, modelKey: m.key, imageUrl: m.imageUrl || '', specs: [] }
  import('@/api').then(({ getDeviceModel }) => {
    getDeviceModel(activeCat.value, selectedBrand, m.key).then(res => {
      if (res.data.code === 200) {
        form.value.specs = (res.data.data.specs || []).map((s, i) => ({ specKey: s.key, specValue: s.value, sortOrder: i }))
      }
    })
  })
  showModal.value = true
}

async function handleModelImageUpload(e) {
  const file = e.target.files[0]; if (!file) return
  const r = await uploadDeviceImage(userId, file)
  if (r.data.code === 200) form.value.imageUrl = r.data.url
}

async function handleSave() {
  const payload = {
    model: { category: activeCat.value, brand: selectedBrand, modelKey: form.value.modelKey, modelName: form.value.modelName, imageUrl: form.value.imageUrl },
    specs: form.value.specs.map((s, i) => ({ ...s, sortOrder: i }))
  }
  if (editingId.value) await updateDeviceModel(userId, editingId.value, payload)
  else await createDeviceModel(userId, payload)
  showModal.value = false
  showToast(editingId.value ? '型号已更新' : '型号已新增')
  await refreshModels()
}

async function handleDelete(id) {
  if (!confirm('确认删除？')) return
  await deleteDeviceModel(userId, id)
  showToast('型号已删除', 'error')
  await refreshModels()
}

// 品牌操作
function openSubCreate() {
  editingSubId.value = null
  subForm.value = { name: '', subKey: '', imageUrl: '' }
  showSubModal.value = true
}

function openSubEdit(s) {
  editingSubId.value = s.id
  subForm.value = { name: s.name, subKey: s.subKey, imageUrl: s.imageUrl || '' }
  showSubModal.value = true
}

async function handleSubImageUpload(e) {
  const file = e.target.files[0]; if (!file) return
  const r = await uploadDeviceImage(userId, file)
  if (r.data.code === 200) subForm.value.imageUrl = r.data.url
}

async function handleSubSave() {
  const data = { categoryId: activeCat.value, name: subForm.value.name, subKey: subForm.value.subKey, imageUrl: subForm.value.imageUrl }
  if (editingSubId.value) { await updateSubcategory(userId, editingSubId.value, data); showToast('品牌已更新') }
  else { await createSubcategory(userId, data); showToast('品牌已新增') }
  showSubModal.value = false
  await loadSubcategories(activeCat.value)
}

async function handleSubDelete(id) {
  if (!confirm('确认删除？')) return
  await deleteSubcategory(userId, id)
  showToast('品牌已删除', 'error')
  if (expandedBrand.value === id) { expandedBrand.value = null; selectedBrand = '' }
  await loadSubcategories(activeCat.value)
}

onMounted(() => loadSubcategories(activeCat.value))
</script>

<style scoped>
/* 顶部分类 Tab */
.cat-tab-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}
.cat-tab {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  color: #64748b;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}
.cat-tab:hover { background: #f1f5f9; }
.cat-tab.active { background: #2563eb; color: white; border-color: #2563eb; }

/* 品牌卡片网格 */
.brand-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 16px;
}

.brand-card {
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px 12px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: box-shadow 0.2s, border-color 0.2s;
}
.brand-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
.brand-card.expanded { border-color: #2563eb; background: #eff6ff; }

.brand-card-img-wrap { width: 64px; height: 64px; flex-shrink: 0; }
.brand-card-img { width: 64px; height: 64px; object-fit: cover; border-radius: 10px; }
.brand-card-placeholder {
  width: 64px; height: 64px; background: #e2e8f0; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700; color: #64748b;
}
.brand-card-name { font-size: 14px; font-weight: 600; color: #1e293b; text-align: center; }
.brand-card-actions { display: flex; gap: 6px; margin-top: 4px; }

/* 内联展开面板 */
.model-inline-panel {
  grid-column: 1 / -1;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.model-inline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}
.loading-tip, .empty-tip { color: #94a3b8; font-size: 14px; padding: 20px 0; text-align: center; }
.model-inline-list { display: flex; flex-direction: column; gap: 0; }
.model-inline-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}
.model-inline-row:last-child { border-bottom: none; }

/* 共用 */
.model-thumb { width: 48px; height: 48px; object-fit: cover; border-radius: 8px; flex-shrink: 0; }
.model-thumb-placeholder {
  width: 48px; height: 48px; background: #e2e8f0; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 700; color: #64748b; flex-shrink: 0;
}
.model-name { flex: 1; font-size: 14px; font-weight: 500; color: #1e293b; }
.model-actions { display: flex; gap: 8px; }

.btn-primary { padding: 8px 16px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; }
.btn-edit { padding: 6px 12px; background: #f1f5f9; color: #1e293b; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }
.btn-delete { padding: 6px 12px; background: #fee2e2; color: #dc2626; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }

/* 弹窗 */
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: white; border-radius: 16px; padding: 28px; width: 480px; max-height: 80vh; overflow-y: auto; }
.modal h3 { font-size: 18px; font-weight: 700; margin-bottom: 20px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; color: #64748b; margin-bottom: 6px; }
.form-group input { width: 100%; padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; outline: none; box-sizing: border-box; }
.form-input:focus { border-color: #2563eb; }
.spec-row { display: flex; gap: 8px; margin-bottom: 8px; }
.spec-row input { flex: 1; }
.btn-remove { padding: 0 10px; background: #fee2e2; color: #dc2626; border: none; border-radius: 6px; cursor: pointer; font-size: 16px; }
.btn-add-spec { padding: 6px 12px; background: #f1f5f9; color: #64748b; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }
.modal-footer { display: flex; justify-content: flex-end; gap: 12px; margin-top: 20px; }
.btn-cancel { padding: 8px 16px; background: #f1f5f9; color: #64748b; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; }
.upload-btn { padding: 6px 14px; background: #f1f5f9; color: #1e293b; border-radius: 6px; font-size: 13px; cursor: pointer; }
.upload-area { display: flex; align-items: center; justify-content: center; width: 100%; height: 100px; border: 2px dashed #e2e8f0; border-radius: 10px; cursor: pointer; transition: border-color 0.2s; overflow: hidden; }
.upload-area:hover { border-color: #2563eb; }
.upload-preview { width: 100%; height: 100%; object-fit: cover; }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; }

/* 空状态 */
.empty-guide { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 60px 0; }

/* Toast */
.toast { position: fixed; bottom: 32px; left: 50%; transform: translateX(-50%); padding: 10px 24px; border-radius: 8px; font-size: 14px; color: white; z-index: 2000; pointer-events: none; animation: fadeInUp 0.2s ease; }
.toast.success { background: #22c55e; }
.toast.error { background: #ef4444; }
@keyframes fadeInUp { from { opacity: 0; transform: translateX(-50%) translateY(8px); } to { opacity: 1; transform: translateX(-50%) translateY(0); } }
</style>
