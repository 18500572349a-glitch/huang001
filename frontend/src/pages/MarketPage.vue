<template>
  <section class="home-page">
    <section class="home-hero">
      <div class="home-hero-content">
        <div class="home-copy">
          <span class="hero-badge">精选推荐 · 校园面交 · 站内沟通 · 订单闭环</span>
          <h1>让长沙民政校园闲置物品流转起来</h1>
          <p>首页聚焦管理员精选的热门商品和推荐商品；完整商品库、分类筛选和排序统一放在全部商品页。</p>

          <form class="hero-search" @submit.prevent="$emit('search')">
            <input v-model="filters.keyword" placeholder="搜索 iPad、教材、台灯、球拍..." />
            <button type="submit">搜索</button>
          </form>

          <div class="hero-actions">
            <button class="hero-primary" @click="$emit('navigate', 'products')">查看全部商品</button>
            <button class="hero-secondary" @click="$emit('navigate', 'sell')">发布商品</button>
          </div>

          <div class="hero-mini-actions">
            <button @click="$emit('navigate', 'categories')">分类专区</button>
            <button @click="$emit('navigate', 'guide')">交易指南</button>
            <button @click="$emit('navigate', 'service')">校园服务</button>
            <button @click="$emit('navigate', 'favorites')">我的收藏</button>
          </div>
        </div>

        <aside class="hero-products">
          <div class="hero-products-head">
            <div><span>今日推荐</span><strong>管理员精选</strong></div>
            <button @click="$emit('navigate', 'products')">全部商品</button>
          </div>
          <div class="hero-product-grid">
            <button v-for="item in heroProducts" :key="item.id" class="hero-product" @click="$emit('openProduct', item.id)">
              <span class="hero-product-image">
                <img :src="imageUrl(item)" :alt="item.title" />
              </span>
              <span class="hero-product-info">
                <strong>{{ item.title }}</strong>
                <span><b>￥{{ money(item.price) }}</b><small>{{ item.place || '校园交易' }}</small></span>
              </span>
            </button>
          </div>
        </aside>
      </div>
    </section>

    <section class="home-stats">
      <div><strong>{{ hotProducts.length }}</strong><span>热门展示</span></div>
      <div><strong>{{ recommendProducts.length }}</strong><span>推荐展示</span></div>
      <div><strong>{{ categories.length }}</strong><span>商品分类</span></div>
    </section>

    <section class="recommend-section">
      <div class="section-head">
        <div>
          <p class="eyebrow">Hot</p>
          <h2>热门商品</h2>
          <p>由管理员设置，也会按浏览热度优先展示。</p>
        </div>
        <button class="text-link" @click="$emit('navigate', 'products')">查看全部</button>
      </div>
      <div v-if="hotProducts.length" class="recommend-grid">
        <ProductCard v-for="product in hotProducts" :key="product.id" :product="product" @open="$emit('openProduct', $event)" />
      </div>
      <EmptyState v-else compact title="暂无热门商品" description="管理员在后台设置热门后，这里会自动展示。" />
    </section>

    <section class="recommend-section">
      <div class="section-head">
        <div>
          <p class="eyebrow">Recommend</p>
          <h2>推荐商品</h2>
          <p>适合首页露出的优质闲置、学习资料和校园生活用品。</p>
        </div>
        <button class="text-link" @click="$emit('navigate', 'products')">进入商品库</button>
      </div>
      <div v-if="recommendProducts.length" class="recommend-grid">
        <ProductCard v-for="product in recommendProducts" :key="product.id" :product="product" @open="$emit('openProduct', $event)" />
      </div>
      <EmptyState v-else compact title="暂无推荐商品" description="管理员在后台设置推荐后，这里会自动展示。" />
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import ProductCard from '../components/ProductCard.vue'
import EmptyState from '../components/EmptyState.vue'
import { imageUrl, money } from '../utils/display'

const props = defineProps({
  filters: { type: Object, required: true },
  categories: { type: Array, required: true },
  hotProducts: { type: Array, required: true },
  recommendProducts: { type: Array, required: true }
})

defineEmits(['navigate', 'search', 'openProduct'])

const heroProducts = computed(() => {
  const picked = [...props.recommendProducts, ...props.hotProducts]
  const seen = new Set()
  return picked.filter((item) => {
    if (seen.has(item.id)) return false
    seen.add(item.id)
    return true
  }).slice(0, 4)
})
</script>
