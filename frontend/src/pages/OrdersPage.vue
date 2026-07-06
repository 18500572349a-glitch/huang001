<template>
  <section class="panel orders-page">
    <div class="section-head">
      <div>
        <p class="eyebrow">Orders</p>
        <h2>我的订单</h2>
        <p>按交易状态推进支付、发货、收货和评价。</p>
      </div>
      <div class="filters compact">
        <select :value="orderStatus" @change="$emit('statusChange', $event.target.value)">
          <option value="">全部状态</option>
          <option value="0">待付款</option>
          <option value="1">待发货</option>
          <option value="2">待收货</option>
          <option value="3">已完成</option>
          <option value="4">已取消</option>
        </select>
      </div>
    </div>

    <div class="order-status-summary">
      <button v-for="item in statusCards" :key="item.value" :class="{ active: String(orderStatus) === item.value }" @click="$emit('statusChange', item.value)">
        <strong>{{ item.count }}</strong>
        <span>{{ item.label }}</span>
      </button>
    </div>

    <div v-if="orders.length" class="order-card-list">
      <article v-for="order in orders" :key="order.id" class="order-card">
        <header>
          <div>
            <p class="eyebrow">Order #{{ order.id }}</p>
            <h3>{{ order.productTitle || `商品 #${order.productId}` }}</h3>
          </div>
          <span class="status-badge" :class="statusClass(order.status)">{{ orderStatusText(order.status) }}</span>
        </header>
        <div class="order-card-body">
          <span><small>金额</small><strong>￥{{ money(order.amount) }}</strong></span>
          <span><small>我的角色</small><strong>{{ order.currentUserIsBuyer ? '买家' : '卖家' }}</strong></span>
          <span><small>下一步</small><strong>{{ nextStep(order) }}</strong></span>
        </div>
        <footer class="table-actions">
          <button v-if="order.currentUserIsBuyer && order.status === 0" @click="$emit('pay', order.id)">支付</button>
          <button v-if="order.currentUserIsBuyer && order.status <= 1" @click="$emit('cancel', order.id)">取消</button>
          <button v-if="order.currentUserIsSeller && order.status === 1" @click="$emit('ship', order.id)">发货</button>
          <button v-if="order.currentUserIsBuyer && order.status === 2" @click="$emit('confirm', order.id)">确认收货</button>
          <button v-if="order.currentUserIsBuyer && order.status === 3 && !order.reviewed" @click="$emit('review', order)">评价</button>
          <button v-if="order.status > 0 && order.status < 4" @click="$emit('openRefund', order)">退款/纠纷</button>
          <span v-if="order.currentUserIsBuyer && order.status === 3 && order.reviewed" class="review-chip">已评价 {{ order.reviewRating || 5 }} 星</span>
        </footer>
      </article>
    </div>

    <EmptyState
      v-else
      compact
      title="暂无订单"
      description="购买商品或购物车结算后，订单会显示在这里。"
      action-label="查看商品"
      @action="$emit('navigate', 'products')"
    />

    <div v-if="reviewingOrder" class="modal-backdrop" @click.self="$emit('closeReview')">
      <section class="modal-panel review-dialog">
        <div class="section-head">
          <div><p class="eyebrow">Review</p><h2>评价交易</h2></div>
          <button type="button" @click="$emit('closeReview')">关闭</button>
        </div>
        <p class="dialog-product">{{ reviewingOrder.productTitle || `商品 #${reviewingOrder.productId}` }}</p>
        <form class="form-grid" @submit.prevent="$emit('submitReview')">
          <label class="field">
            <span>评分</span>
            <select v-model.number="reviewForm.rating" required>
              <option :value="5">5 星，非常满意</option>
              <option :value="4">4 星，满意</option>
              <option :value="3">3 星，一般</option>
              <option :value="2">2 星，不太满意</option>
              <option :value="1">1 星，不满意</option>
            </select>
          </label>
          <label class="field">
            <span>评价内容</span>
            <textarea v-model.trim="reviewForm.content" maxlength="255" placeholder="描述这次交易体验，可留空。"></textarea>
          </label>
          <button class="primary" type="submit">提交评价</button>
        </form>
      </section>
    </div>

    <div v-if="refundingOrder" class="modal-backdrop" @click.self="$emit('closeRefund')">
      <section class="modal-panel review-dialog">
        <div class="section-head">
          <div><p class="eyebrow">After Sale</p><h2>申请退款/纠纷</h2></div>
          <button type="button" @click="$emit('closeRefund')">关闭</button>
        </div>
        <p class="dialog-product">{{ refundingOrder.productTitle || `商品 #${refundingOrder.productId}` }}</p>
        <form class="form-grid" @submit.prevent="$emit('submitRefund')">
          <label class="field">
            <span>类型</span>
            <select v-model="refundForm.type">
              <option value="refund">退款</option>
              <option value="dispute">纠纷</option>
            </select>
          </label>
          <label class="field">
            <span>原因</span>
            <input v-model.trim="refundForm.reason" maxlength="100" placeholder="例如：商品与描述不符" required />
          </label>
          <label class="field">
            <span>补充说明</span>
            <textarea v-model.trim="refundForm.detail" maxlength="500" placeholder="说明交易问题、处理诉求或证据情况。"></textarea>
          </label>
          <button class="primary" type="submit">提交申请</button>
        </form>
      </section>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import EmptyState from '../components/EmptyState.vue'
import { money, orderStatusText } from '../utils/display'

const props = defineProps({
  orders: { type: Array, required: true },
  orderStatus: { type: [String, Number], default: '' },
  reviewingOrder: { type: Object, default: null },
  reviewForm: { type: Object, required: true },
  refundingOrder: { type: Object, default: null },
  refundForm: { type: Object, required: true }
})

defineEmits([
  'navigate',
  'statusChange',
  'pay',
  'cancel',
  'ship',
  'confirm',
  'review',
  'closeReview',
  'submitReview',
  'openRefund',
  'closeRefund',
  'submitRefund'
])

const statusCards = computed(() => [
  { value: '', label: '全部', count: props.orders.length },
  { value: '0', label: '待付款', count: countStatus(0) },
  { value: '1', label: '待发货', count: countStatus(1) },
  { value: '2', label: '待收货', count: countStatus(2) },
  { value: '3', label: '已完成', count: countStatus(3) }
])

function countStatus(status) {
  return props.orders.filter((order) => Number(order.status) === status).length
}

function statusClass(status) {
  return `status-${Number(status)}`
}

function nextStep(order) {
  if (order.status === 0) return order.currentUserIsBuyer ? '等待支付' : '等待买家付款'
  if (order.status === 1) return order.currentUserIsSeller ? '需要发货' : '等待卖家发货'
  if (order.status === 2) return order.currentUserIsBuyer ? '确认收货' : '等待买家确认'
  if (order.status === 3) return order.reviewed ? '交易完成' : '可评价'
  if (order.status === 4) return '订单已取消'
  return '查看详情'
}
</script>
