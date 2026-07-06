<template>
  <section class="panel management-page">
    <div class="section-head">
      <div><p class="eyebrow">After Sale</p><h2>退款售后</h2><p>集中查看退款、纠纷和平台处理进度。</p></div>
      <button @click="$emit('loadRefunds')">刷新</button>
    </div>

    <div v-if="refunds.length" class="order-card-list">
      <article v-for="item in refunds" :key="item.id" class="order-card">
        <header>
          <div>
            <p class="eyebrow">{{ item.typeText }}</p>
            <h3>{{ item.productTitle || `商品 #${item.productId}` }}</h3>
          </div>
          <span class="status-badge" :class="`status-${item.status}`">{{ item.statusText }}</span>
        </header>
        <div class="order-card-body">
          <span><small>申请人</small><strong>{{ item.applicantName || '-' }}</strong></span>
          <span><small>买家</small><strong>{{ item.buyerName || '-' }}</strong></span>
          <span><small>卖家</small><strong>{{ item.sellerName || '-' }}</strong></span>
        </div>
        <p class="order-note">{{ item.reason }}{{ item.detail ? `：${item.detail}` : '' }}</p>
        <footer class="table-actions">
          <button v-if="item.sellerId === sessionUser?.id && item.status === 0" @click="$emit('respondRefund', item, 1)">同意</button>
          <button v-if="item.sellerId === sessionUser?.id && item.status === 0" @click="$emit('respondRefund', item, 2)">拒绝</button>
          <button v-if="item.applicantId === sessionUser?.id && item.status === 0" @click="$emit('cancelRefund', item.id)">取消申请</button>
          <span v-if="item.handleNote">{{ item.handleNote }}</span>
        </footer>
      </article>
    </div>

    <EmptyState v-else compact title="暂无退款售后" description="订单页发起退款或纠纷后，会在这里查看处理进度。" action-label="查看订单" @action="$emit('navigate', 'orders')" />
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'

defineProps({
  refunds: { type: Array, required: true },
  sessionUser: { type: Object, default: null }
})

defineEmits(['navigate', 'loadRefunds', 'respondRefund', 'cancelRefund'])
</script>
