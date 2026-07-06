<template>
  <section class="market-page products-page">
    <section class="products-hero">
      <div class="section-head">
        <div>
          <p class="eyebrow">All Products</p>
          <h2 id="product-list-title">全部商品</h2>
          <p>只展示管理员审核通过的在售商品，支持搜索、分类筛选和排序。</p>
        </div>
        <span class="app-pill bg-slate">共 {{ productPage.total || products.length }} 件</span>
      </div>
      <div class="category-tabs">
        <span>分类</span>
        <button :class="{ active: !filters.categoryId }" @click="$emit('selectCategory', '')">全部</button>
        <button
          v-for="category in categories"
          :key="category.id"
          :class="{ active: Number(filters.categoryId) === category.id }"
          @click="$emit('selectCategory', category.id)"
        >
          {{ category.name }}
        </button>
      </div>
      <div class="sort-tabs" aria-label="商品排序">
        <span>排序</span>
        <button :class="{ active: filters.sort === 'new' }" @click="$emit('updateFilters', { sort: 'new' })">最新</button>
        <button :class="{ active: filters.sort === 'recommend' }" @click="$emit('updateFilters', { sort: 'recommend' })">推荐</button>
        <button :class="{ active: filters.sort === 'hot' }" @click="$emit('updateFilters', { sort: 'hot' })">热门</button>
        <button :class="{ active: filters.sort === 'cheap' }" @click="$emit('updateFilters', { sort: 'cheap' })">低价优先</button>
        <button :class="{ active: filters.sort === 'expensive' }" @click="$emit('updateFilters', { sort: 'expensive' })">高价优先</button>
      </div>
      <div class="advanced-filter-bar">
        <label><span>最低价</span><input :value="filters.minPrice" type="number" min="0" placeholder="0" @change="$emit('updateFilters', { minPrice: $event.target.value })" /></label>
        <label><span>最高价</span><input :value="filters.maxPrice" type="number" min="0" placeholder="不限" @change="$emit('updateFilters', { maxPrice: $event.target.value })" /></label>
        <label>
          <span>成色</span>
          <select :value="filters.condition" @change="$emit('updateFilters', { condition: $event.target.value })">
            <option value="">全部</option>
            <option value="1">全新</option>
            <option value="2">几乎全新</option>
            <option value="3">有使用痕迹</option>
          </select>
        </label>
        <label>
          <span>交易</span>
          <select :value="filters.tradeType" @change="$emit('updateFilters', { tradeType: $event.target.value })">
            <option value="">全部</option>
            <option value="1">面交</option>
            <option value="2">邮寄</option>
            <option value="3">均可</option>
          </select>
        </label>
        <button class="app-btn-light" @click="$emit('clearFilters')">重置</button>
      </div>
    </section>

    <section class="product-grid">
      <ProductCard v-for="product in visibleProducts" :key="product.id" :product="product" @open="$emit('openProduct', $event)" />
    </section>

    <section v-if="products.length === 0" class="app-card">
      <EmptyState title="没有找到相关商品" description="换个关键词试试，或者发布第一件商品。" action-label="发布商品" @action="$emit('navigate', 'sell')" />
    </section>

    <div v-if="products.length" class="pager">
      <button class="app-btn-light" :disabled="productPage.currentPage <= 1" @click="$emit('changePage', productPage.currentPage - 1)">上一页</button>
      <span>第 {{ productPage.currentPage }} / {{ productPage.totalPages || 1 }} 页</span>
      <button class="app-btn-light" :disabled="productPage.currentPage >= productPage.totalPages" @click="$emit('changePage', productPage.currentPage + 1)">下一页</button>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import ProductCard from '../components/ProductCard.vue'
import EmptyState from '../components/EmptyState.vue'

const props = defineProps({
  filters: { type: Object, required: true },
  categories: { type: Array, required: true },
  products: { type: Array, required: true },
  productPage: { type: Object, required: true }
})

defineEmits(['navigate', 'selectCategory', 'updateFilters', 'clearFilters', 'changePage', 'openProduct'])

const visibleProducts = computed(() => props.products)
</script>
