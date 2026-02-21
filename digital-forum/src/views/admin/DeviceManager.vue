<template>
  <div>
    <h2 style="margin-bottom:24px;font-size:22px;color:#1e293b">设备管理</h2>
    <div class="tabs-bar">
      <button :class="['tab-btn', activeTab==='subcategories' && 'active']" @click="activeTab='subcategories'">子分类管理</button>
      <button :class="['tab-btn', activeTab==='models' && 'active']" @click="activeTab='models'">型号管理</button>
    </div>

    <!-- 型号管理 -->
    <div v-if="activeTab==='models'" class="manager-layout">
      <div class="selector-panel">
        <div class="selector-label">分类</div>
        <div v-for="cat in categories" :key="cat.id" class="selector-item" :class="{ active: selectedCat===cat.id }" @click="selectCat(cat.id)">{{ cat.name }}</div>
        <template v-if="selectedCat">
          <div class="selector-label" style="margin-top:16px">品牌</div>
          <div v-for="sub in loadedSubcategories" :key="sub.id" class="selector-item" :class="{ active: selectedBrand===sub.subKey }" @click="selectBrand(sub.subKey)">{{ sub.name }}</div>
        </template>
      </div>
      <div class="model-panel">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
          <span style="font-size:15px;font-weight:600;color:#1e293b">型号列表</span>
          <button v-if="selectedBrand" class="btn-primary" @click="openCreate">+ 新增型号</button>
        </div>
        <div v-if="!selectedBrand" style="color:#94a3b8;font-size:14px">请先选择分类和品牌</div>
        <div v-for="m in models" :key="m.id" class="model-row">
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

    <!-- 子分类管理 -->
    <div v-if="activeTab==='subcategories'" class="manager-layout">
      <div class="selector-panel">
        <div class="selector-label">分类</div>
        <div v-for="cat in categories" :key="cat.id" class="selector-item" :class="{ active: subCat===cat.id }" @click="selectSubCat(cat.id)">{{ cat.name }}</div>
      </div>
      <div class="model-panel">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
          <span style="font-size:15px;font-weight:600;color:#1e293b">子分类列表</span>
          <button v-if="subCat" class="btn-primary" @click="openSubCreate">+ 新增子分类</button>
        </div>
        <div v-if="!subCat" style="color:#94a3b8;font-size:14px">请先选择分类</div>
        <div v-for="s in subcategoryList" :key="s.id" class="model-row">
          <img v-if="s.imageUrl" :src="'http://localhost:8088' + s.imageUrl" class="model-thumb" />
          <div v-else class="model-thumb-placeholder">{{ s.name?.charAt(0) }}</div>
          <div style="flex:1">
            <div style="font-size:14px;font-weight:500;color:#1e293b">{{ s.name }}</div>
            <div style="font-size:12px;color:#94a3b8">key: {{ s.subKey }}</div>
          </div>
          <div class="model-actions">
            <button class="btn-edit" @click="openSubEdit(s)">编辑</button>
            <button class="btn-delete" @click="handleSubDelete(s.id)">删除</button>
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

    <!-- 子分类弹窗 -->
    <div v-if="showSubModal" class="modal-overlay" @click.self="showSubModal=false">
      <div class="modal">
        <h3>{{ editingSubId ? '编辑子分类' : '新增子分类' }}</h3>
        <div class="form-group"><label>名称</label><input v-model="subForm.name" placeholder="如 iPhone" /></div>
        <div class="form-group"><label>Key（用于URL）</label><input v-model="subForm.subKey" placeholder="如 iphone" /></div>
        <div class="form-group">
          <label>Logo图片</label>
          <div style="display:flex;align-items:center;gap:12px">
            <img v-if="subForm.imageUrl" :src="'http://localhost:8088' + subForm.imageUrl" style="width:60px;height:60px;object-fit:cover;border-radius:8px;border:1px solid #e2e8f0" />
            <div v-else class="model-thumb-placeholder">图</div>
            <label class="upload-btn">上传图片<input type="file" accept="image/*" style="display:none" @change="handleSubImageUpload" /></label>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showSubModal=false">取消</button>
          <button class="btn-primary" @click="handleSubSave">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { getDeviceModels, createDeviceModel, updateDeviceModel, deleteDeviceModel, uploadDeviceImage,
         getAdminSubcategories, createSubcategory, updateSubcategory, deleteSubcategory } from '@/api'

const userId = JSON.parse(localStorage.getItem('user') || '{}').id
const activeTab = ref('models')

// 型号管理
const selectedCat = ref('')
const selectedBrand = ref('')
const models = ref([])
const loadedSubcategories = ref([])
const showModal = ref(false)
const editingId = ref(null)
const form = ref({ modelName: '', modelKey: '', imageUrl: '', specs: [] })

// 子分类管理
const subCat = ref('')
const subcategoryList = ref([])
const showSubModal = ref(false)
const editingSubId = ref(null)
const subForm = ref({ name: '', subKey: '', imageUrl: '' })

const categories = [
  { id: 'phone', name: '手机数码' }, { id: 'laptop', name: '笔记本电脑' },
  { id: 'camera', name: '摄影器材' }, { id: 'audio', name: '音频设备' }, { id: 'smart', name: '智能穿戴' }
]

async function selectCat(id) {
  selectedCat.value = id; selectedBrand.value = ''; models.value = []
  const r = await getAdminSubcategories(userId, id)
  if (r.data.code === 200) loadedSubcategories.value = r.data.data
}

async function selectBrand(key) {
  selectedBrand.value = key
  const r = await getDeviceModels(selectedCat.value, key)
  if (r.data.code === 200) models.value = r.data.data
}

function openCreate() { editingId.value = null; form.value = { modelName: '', modelKey: '', imageUrl: '', specs: [] }; showModal.value = true }

function openEdit(m) {
  editingId.value = m.id
  form.value = { modelName: m.name, modelKey: m.key, imageUrl: m.imageUrl || '', specs: [] }
  import('@/api').then(({ getDeviceModel }) => {
    getDeviceModel(selectedCat.value, selectedBrand.value, m.key).then(res => {
      if (res.data.code === 200) {
        const specs = res.data.data.specs || {}
        form.value.specs = Object.entries(specs).map(([k, v], i) => ({ specKey: k, specValue: v, sortOrder: i }))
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
    model: { category: selectedCat.value, brand: selectedBrand.value, modelKey: form.value.modelKey, modelName: form.value.modelName, imageUrl: form.value.imageUrl },
    specs: form.value.specs.map((s, i) => ({ ...s, sortOrder: i }))
  }
  if (editingId.value) await updateDeviceModel(userId, editingId.value, payload)
  else await createDeviceModel(userId, payload)
  showModal.value = false; selectBrand(selectedBrand.value)
}

async function handleDelete(id) {
  if (!confirm('确认删除？')) return
  await deleteDeviceModel(userId, id); selectBrand(selectedBrand.value)
}

// 子分类管理
async function selectSubCat(id) {
  subCat.value = id
  const r = await getAdminSubcategories(userId, id)
  if (r.data.code === 200) subcategoryList.value = r.data.data
}

function openSubCreate() { editingSubId.value = null; subForm.value = { name: '', subKey: '', imageUrl: '' }; showSubModal.value = true }
function openSubEdit(s) { editingSubId.value = s.id; subForm.value = { name: s.name, subKey: s.subKey, imageUrl: s.imageUrl || '' }; showSubModal.value = true }

async function handleSubImageUpload(e) {
  const file = e.target.files[0]; if (!file) return
  const r = await uploadDeviceImage(userId, file)
  if (r.data.code === 200) subForm.value.imageUrl = r.data.url
}

async function handleSubSave() {
  const data = { categoryId: subCat.value, name: subForm.value.name, subKey: subForm.value.subKey, imageUrl: subForm.value.imageUrl }
  if (editingSubId.value) await updateSubcategory(userId, editingSubId.value, data)
  else await createSubcategory(userId, data)
  showSubModal.value = false; selectSubCat(subCat.value)
}

async function handleSubDelete(id) {
  if (!confirm('确认删除？')) return
  await deleteSubcategory(userId, id); selectSubCat(subCat.value)
}
</script>

<style scoped>
.tabs-bar { display: flex; gap: 8px; margin-bottom: 24px; }
.tab-btn { padding: 8px 20px; border: 1px solid #e2e8f0; border-radius: 8px; background: white; color: #64748b; cursor: pointer; font-size: 14px; }
.tab-btn.active { background: #2563eb; color: white; border-color: #2563eb; }
.manager-layout { display: flex; gap: 24px; }
.selector-panel { width: 160px; flex-shrink: 0; }
.selector-label { font-size: 12px; color: #94a3b8; font-weight: 600; text-transform: uppercase; margin-bottom: 8px; }
.selector-item { padding: 8px 12px; border-radius: 8px; cursor: pointer; font-size: 14px; color: #64748b; transition: all 0.2s; }
.selector-item:hover { background: #f1f5f9; }
.selector-item.active { background: #2563eb; color: white; }
.model-panel { flex: 1; background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 20px; }
.model-row { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid #f1f5f9; }
.model-thumb { width: 48px; height: 48px; object-fit: cover; border-radius: 8px; }
.model-thumb-placeholder { width: 48px; height: 48px; background: #e2e8f0; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: 700; color: #64748b; flex-shrink: 0; }
.model-name { flex: 1; font-size: 14px; font-weight: 500; color: #1e293b; }
.model-actions { display: flex; gap: 8px; }
.btn-primary { padding: 8px 16px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; }
.btn-edit { padding: 6px 12px; background: #f1f5f9; color: #1e293b; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }
.btn-delete { padding: 6px 12px; background: #fee2e2; color: #dc2626; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }
.upload-btn { padding: 6px 14px; background: #f1f5f9; color: #1e293b; border-radius: 6px; font-size: 13px; cursor: pointer; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: white; border-radius: 16px; padding: 28px; width: 480px; max-height: 80vh; overflow-y: auto; }
.modal h3 { font-size: 18px; font-weight: 700; margin-bottom: 20px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; color: #64748b; margin-bottom: 6px; }
.form-group input { width: 100%; padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; outline: none; box-sizing: border-box; }
.spec-row { display: flex; gap: 8px; margin-bottom: 8px; }
.spec-row input { flex: 1; }
.btn-remove { padding: 0 10px; background: #fee2e2; color: #dc2626; border: none; border-radius: 6px; cursor: pointer; font-size: 16px; }
.btn-add-spec { padding: 6px 12px; background: #f1f5f9; color: #64748b; border: none; border-radius: 6px; font-size: 13px; cursor: pointer; }
.modal-footer { display: flex; justify-content: flex-end; gap: 12px; margin-top: 20px; }
.btn-cancel { padding: 8px 16px; background: #f1f5f9; color: #64748b; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; }
</style>
