<template>
  <section class="management-page favorites-page">
    <section class="panel favorites-panel">
      <div class="section-head">
        <div>
          <p class="eyebrow">Favorites</p>
          <h2>我的收藏</h2>
          <p>先收藏，等价格、成色和面交时间合适后再联系卖家。</p>
        </div>
        <div class="section-actions">
          <button class="app-btn-light" @click="$emit('navigate', 'products')">继续逛逛</button>
          <button @click="$emit('loadFavorites')">刷新</button>
        </div>
      </div>

      <div v-if="favorites.length" class="favorite-grid favorite-grid-wide">
        <article v-for="item in favorites" :key="item.productId" class="favorite-card">
          <img :src="imageUrl(item.productImage)" :alt="item.productTitle" />
          <div>
            <strong>{{ item.productTitle }}</strong>
            <span>￥{{ money(item.productPrice) }}</span>
          </div>
          <footer>
            <button @click="$emit('openProduct', item.productId)">查看</button>
            <button class="danger-link" @click="$emit('removeFavorite', item.productId)">取消</button>
          </footer>
        </article>
      </div>

      <EmptyState
        v-else
        title="暂无收藏"
        description="收藏感兴趣的商品，之后可以从这里快速回看。"
        action-label="去逛逛"
        @action="$emit('navigate', 'products')"
      />
    </section>
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'
import { imageUrl, money } from '../utils/display'

defineProps({
  favorites: { type: Array, required: true }
})

defineEmits(['navigate', 'loadFavorites', 'openProduct', 'removeFavorite'])
</script>
