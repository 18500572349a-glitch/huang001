<template>
  <section class="panel management-page">
    <div class="section-head">
      <div><p class="eyebrow">Bargain</p><h2>我的议价</h2><p>买家出价、卖家处理，接受后自动生成待付款订单。</p></div>
      <button @click="$emit('loadOffers')">刷新</button>
    </div>

    <div v-if="offers.length" class="order-card-list">
      <article v-for="offer in offers" :key="offer.id" class="order-card">
        <header>
          <div>
            <p class="eyebrow">{{ offer.buyerId === sessionUser?.id ? '我发出的议价' : '收到的议价' }}</p>
            <h3>{{ offer.productTitle || `商品 #${offer.productId}` }}</h3>
          </div>
          <span class="status-badge" :class="`status-${offer.status}`">{{ offer.statusText }}</span>
        </header>
        <div class="order-card-body">
          <span><small>出价</small><strong>￥{{ money(offer.amount) }}</strong></span>
          <span><small>买家</small><strong>{{ offer.buyerName || '-' }}</strong></span>
          <span><small>卖家</small><strong>{{ offer.sellerName || '-' }}</strong></span>
        </div>
        <p v-if="offer.message" class="order-note">{{ offer.message }}</p>
        <footer class="table-actions">
          <button @click="$emit('openProduct', offer.productId)">查看商品</button>
          <button v-if="offer.sellerId === sessionUser?.id && offer.status === 0" @click="$emit('acceptOffer', offer.id)">接受</button>
          <button v-if="offer.sellerId === sessionUser?.id && offer.status === 0" @click="$emit('rejectOffer', offer.id)">拒绝</button>
          <span v-if="offer.orderId">已生成订单 #{{ offer.orderId }}</span>
        </footer>
      </article>
    </div>

    <EmptyState v-else compact title="暂无议价记录" description="在商品详情页点击“议价”，记录会显示在这里。" action-label="去逛逛" @action="$emit('navigate', 'products')" />
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'
import { money } from '../utils/display'

defineProps({
  offers: { type: Array, required: true },
  sessionUser: { type: Object, default: null }
})

defineEmits(['navigate', 'loadOffers', 'openProduct', 'acceptOffer', 'rejectOffer'])
</script>
