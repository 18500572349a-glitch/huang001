<template>
  <section class="sell-page publish-page">
    <section class="panel sell-form-panel">
        <div class="sell-form-hero">
          <div>
            <p class="eyebrow">Publish</p>
            <h2>{{ editingProductId ? '编辑商品' : '发布商品' }}</h2>
            <span>完善图片、价格和交易信息后提交审核。</span>
          </div>
          <button v-if="editingProductId" type="button" @click="$emit('resetForm')">新发布</button>
        </div>

        <form class="sell-form-body" @submit.prevent="$emit('submit')">
          <section class="sell-form-section">
            <div class="form-section-title">
              <strong>基础信息</strong>
              <span>标题越明确，买家越容易判断是否合适。</span>
            </div>
            <div class="sell-form-grid">
              <label class="field wide">
                <span>商品标题</span>
                <input v-model="productForm.title" placeholder="例如：iPad Air 5 64G 星光色" required />
              </label>
              <label class="field wide">
                <span>商品描述</span>
                <textarea v-model="productForm.description" placeholder="描述成色、配件、瑕疵、购买时间等信息"></textarea>
              </label>
              <label class="field">
                <span>现价</span>
                <input v-model.number="productForm.price" type="number" min="0" step="0.01" placeholder="0.00" required />
              </label>
              <label class="field">
                <span>原价</span>
                <input v-model.number="productForm.originalPrice" type="number" min="0" step="0.01" placeholder="可选" />
              </label>
              <label class="field">
                <span>分类</span>
                <select v-model.number="productForm.categoryId" required>
                  <option value="">选择分类</option>
                  <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
                </select>
              </label>
              <label class="field">
                <span>成色</span>
                <select v-model.number="productForm.condition">
                  <option value="">选择成色</option>
                  <option value="1">全新</option>
                  <option value="2">几乎全新</option>
                  <option value="3">有使用痕迹</option>
                </select>
              </label>
            </div>
          </section>

          <section class="sell-form-section">
            <div class="form-section-title">
              <strong>图片展示</strong>
              <span>最多 5 张，建议包含正面、细节、瑕疵和配件。</span>
            </div>
            <div class="upload-dropzone" :class="{ 'has-images': imagePreviews.length }">
              <input type="file" accept="image/*" multiple @change="$emit('fileChange', $event)" />
              <div class="upload-copy">
                <strong>{{ imagePreviews.length ? '重新选择图片' : '选择商品图片' }}</strong>
                <span>{{ imagePreviews.length || editingProductId ? '新选择的图片会替换当前图片' : '支持一次选择多张图片' }}</span>
              </div>
            </div>

            <div v-if="imagePreviews.length" class="upload-preview-toolbar">
              <span>{{ imagePreviews.length }} / 5 张</span>
              <button type="button" @click="$emit('clearImages')">清空图片</button>
            </div>
            <div v-if="imagePreviews.length" class="upload-preview-grid">
              <figure v-for="(preview, index) in imagePreviews" :key="`${preview.url}-${index}`" class="upload-preview">
                <img :src="preview.url" :alt="preview.name" />
                <figcaption>
                  <strong>{{ preview.name }}</strong>
                  <small>{{ preview.existing ? '当前图片' : readableSize(preview.size) }}</small>
                </figcaption>
                <button type="button" aria-label="移除图片" @click="$emit('removeImage', index)">×</button>
              </figure>
            </div>
          </section>

          <section class="sell-form-section">
            <div class="form-section-title">
              <strong>交易方式</strong>
              <span>填写买家能快速确认的交付信息。</span>
            </div>
            <div class="sell-form-grid">
              <label class="field">
                <span>交易方式</span>
                <select v-model.number="productForm.tradeType">
                  <option value="">选择方式</option>
                  <option value="1">面交</option>
                  <option value="2">邮寄</option>
                  <option value="3">均可</option>
                </select>
              </label>
              <label class="field">
                <span>交易地点</span>
                <input v-model="productForm.place" placeholder="例如：南校区图书馆门口" />
              </label>
            </div>
          </section>

          <div class="sell-submit-bar">
            <button type="button" class="app-btn-light" @click="$emit('resetForm')">重置</button>
            <button class="primary" type="submit">{{ editingProductId ? '保存并重新审核' : '提交审核' }}</button>
          </div>
        </form>
    </section>
  </section>
</template>

<script setup>
defineProps({
  productForm: { type: Object, required: true },
  categories: { type: Array, required: true },
  editingProductId: { type: [Number, String], default: null },
  imagePreviews: { type: Array, default: () => [] }
})

defineEmits(['submit', 'resetForm', 'fileChange', 'removeImage', 'clearImages'])

function readableSize(size) {
  if (!size) return '0 KB'
  if (size < 1024 * 1024) return `${Math.max(1, Math.round(size / 1024))} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}
</script>
