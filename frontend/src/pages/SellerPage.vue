<template>
  <section class="seller-page">
    <button class="back-link" @click="$emit('navigate', 'products')">返回全部商品</button>

    <section v-if="sellerHome" class="seller-hero panel">
      <div class="seller-profile-main">
        <span class="profile-avatar seller-page-avatar">
          <img v-if="sellerHome.seller.avatar" :src="imageUrl(sellerHome.seller.avatar)" :alt="sellerHome.seller.username" />
          <b v-else>{{ sellerHome.seller.username?.slice(0, 1) || '卖' }}</b>
        </span>
        <div>
          <p class="eyebrow">Seller</p>
          <h2>{{ sellerHome.seller.username }}</h2>
          <p>{{ sellerHome.seller.college || '校园用户' }} · {{ sellerHome.seller.dormitory || '校内交易' }}</p>
        </div>
      </div>
      <div class="seller-credit-grid">
        <div><strong>{{ sellerHome.credit.score }}</strong><span>信用分</span></div>
        <div><strong>{{ ratingText }}</strong><span>平均评分</span></div>
        <div><strong>{{ sellerHome.credit.soldCount }}</strong><span>已售出</span></div>
        <div><strong>{{ sellerHome.credit.onSaleCount }}</strong><span>在售</span></div>
      </div>
    </section>

    <section v-if="sellerHome" class="profile-side-grid">
      <section class="panel">
        <div class="section-head"><div><p class="eyebrow">Products</p><h2>卖家在售</h2></div></div>
        <div v-if="sellerHome.products.length" class="product-grid compact-product-grid">
          <ProductCard v-for="item in sellerHome.products" :key="item.id" :product="item" @open="$emit('openProduct', $event)" />
        </div>
        <EmptyState v-else compact title="暂无在售商品" description="卖家当前没有公开在售商品。" />
      </section>

      <section class="panel">
        <div class="section-head"><div><p class="eyebrow">Reviews</p><h2>交易评价</h2></div></div>
        <div v-if="sellerHome.reviews.length" class="review-list">
          <article v-for="review in sellerHome.reviews" :key="review.id" class="review-item">
            <header><strong>{{ review.buyerName || '校园用户' }}</strong><span>{{ '★'.repeat(review.rating || 5) }}</span></header>
            <p>{{ review.content || '买家未填写文字评价。' }}</p>
          </article>
        </div>
        <EmptyState v-else compact title="暂无评价" description="完成交易并评价后会展示在这里。" />
      </section>
    </section>

    <section v-else class="app-card">
      <EmptyState title="卖家主页暂不可见" action-label="回到商品列表" @action="$emit('navigate', 'products')" />
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import EmptyState from '../components/EmptyState.vue'
import ProductCard from '../components/ProductCard.vue'
import { imageUrl } from '../utils/display'

const props = defineProps({
  sellerHome: { type: Object, default: null }
})

defineEmits(['navigate', 'openProduct'])

const ratingText = computed(() => {
  const count = Number(props.sellerHome?.credit?.reviewCount || 0)
  if (!count) return '暂无'
  return Number(props.sellerHome.credit.averageRating || 0).toFixed(1)
})
</script>
