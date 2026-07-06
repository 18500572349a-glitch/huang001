<template>
  <section class="directory-page">
    <section class="page-intro category-intro">
      <div>
        <p class="eyebrow">Categories</p>
        <h1>分类专区</h1>
        <p>按学习、宿舍、数码、运动等场景浏览闲置商品，先缩小范围再进入商品列表。</p>
      </div>
      <div class="mini-action-row">
        <button @click="$emit('browseCategory', '')">全部商品</button>
        <button @click="$emit('navigate', 'sell')">发布闲置</button>
        <button @click="$emit('navigate', 'guide')">交易指南</button>
      </div>
    </section>

    <section class="directory-summary">
      <div><strong>{{ categories.length }}</strong><span>分类入口</span></div>
      <div><strong>{{ productPage.total || products.length }}</strong><span>在售商品</span></div>
      <div><strong>{{ hotCategoryName }}</strong><span>当前热门</span></div>
    </section>

    <section class="category-directory-grid">
      <article v-for="category in categories" :key="category.id" class="category-directory-card">
        <header>
          <div>
            <p class="eyebrow">Campus Goods</p>
            <h2>{{ category.name }}</h2>
            <span>{{ categoryHint(category.name) }}</span>
          </div>
          <strong>{{ countProducts(category.id) }}</strong>
        </header>

        <div class="mini-button-row">
          <button @click="$emit('browseCategory', category.id)">查看该类</button>
          <button @click="$emit('navigate', 'sell')">发布同类</button>
        </div>

        <div v-if="categoryProducts(category.id).length" class="category-mini-products">
          <button
            v-for="product in categoryProducts(category.id)"
            :key="product.id"
            type="button"
            @click="$emit('openProduct', product.id)"
          >
            <img :src="imageUrl(product)" :alt="product.title" />
            <span>
              <strong>{{ product.title }}</strong>
              <small>￥{{ money(product.price) }}</small>
            </span>
          </button>
        </div>
        <div v-else class="category-empty-line">该分类暂无当前页商品，可以先发布一件。</div>
      </article>
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { categoryHint, imageUrl, money } from '../utils/display'

const props = defineProps({
  categories: { type: Array, required: true },
  products: { type: Array, required: true },
  productPage: { type: Object, required: true }
})

defineEmits(['navigate', 'browseCategory', 'openProduct'])

const hotCategoryName = computed(() => {
  const sorted = props.categories
    .map((category) => ({ name: category.name, count: countProducts(category.id) }))
    .sort((a, b) => b.count - a.count)
  return sorted[0]?.count ? sorted[0].name : '待发现'
})

function categoryProducts(categoryId) {
  return props.products.filter((product) => Number(product.categoryId) === Number(categoryId)).slice(0, 2)
}

function countProducts(categoryId) {
  return props.products.filter((product) => Number(product.categoryId) === Number(categoryId)).length
}
</script>
