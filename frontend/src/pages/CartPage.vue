<template>
  <section class="management-page cart-page">
    <section class="panel cart-panel">
      <div class="section-head">
        <div>
          <p class="eyebrow">Cart</p>
          <h2>购物车</h2>
          <p>统一确认数量、金额和结算状态。</p>
        </div>
        <button @click="$emit('loadCart')">刷新</button>
      </div>

      <div class="cart-overview">
        <span><strong>{{ cart.items.length }}</strong>种商品</span>
        <span><strong>{{ totalQuantity }}</strong>件待结算</span>
        <span><strong>￥{{ money(cart.total) }}</strong>合计</span>
      </div>

      <article v-for="item in cart.items" :key="item.productId" class="line-item cart-line-item">
        <label class="cart-select">
          <input
            type="checkbox"
            :checked="selectedProductIds.includes(item.productId)"
            @change="$emit('toggleCartItem', item.productId)"
          />
        </label>
        <img :src="imageUrl(item.productImage)" :alt="item.productTitle" />
        <div class="line-copy">
          <strong>{{ item.productTitle }}</strong>
          <small>单价 ￥{{ money(item.price) }}</small>
          <span>小计 ￥{{ money(Number(item.price || 0) * Number(item.quantity || 1)) }}</span>
        </div>
        <label class="quantity-control">
          <span>数量</span>
          <input v-model.number="item.quantity" type="number" min="1" @change="$emit('updateCart', item)" />
        </label>
        <div class="line-actions">
          <button @click="$emit('openProduct', item.productId)">查看</button>
          <button class="danger-link" @click="$emit('removeCart', item.productId)">移除</button>
        </div>
      </article>

      <EmptyState
        v-if="cart.items.length === 0"
        compact
        title="购物车为空"
        description="看到合适的商品，可以先加入购物车再统一结算。"
        action-label="去逛逛"
        @action="$emit('navigate', 'products')"
      />

      <div class="checkout-summary">
        <div>
          <span>{{ selectedProductIds.length ? '已选商品合计' : '应付合计' }}</span>
          <strong>￥{{ money(selectedTotal) }}</strong>
          <small>{{ selectedProductIds.length }} 种商品已选；结算后会生成订单，后续可在“我的订单”里继续支付和确认收货。</small>
        </div>
        <div class="checkout-actions">
          <button class="app-btn-light" :disabled="cart.items.length === 0" @click="$emit('selectAllCart')">
            {{ selectedProductIds.length === cart.items.length ? '取消全选' : '全选' }}
          </button>
          <button class="primary" :disabled="selectedProductIds.length === 0" @click="$emit('checkout')">结算所选</button>
        </div>
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import EmptyState from '../components/EmptyState.vue'
import { imageUrl, money } from '../utils/display'

const props = defineProps({
  cart: { type: Object, required: true },
  selectedProductIds: { type: Array, default: () => [] }
})

defineEmits(['navigate', 'loadCart', 'updateCart', 'removeCart', 'checkout', 'openProduct', 'toggleCartItem', 'selectAllCart'])

const totalQuantity = computed(() => props.cart.items.reduce((total, item) => total + Number(item.quantity || 0), 0))
const selectedTotal = computed(() => {
  const selected = props.selectedProductIds.length ? props.selectedProductIds : props.cart.items.map((item) => item.productId)
  return props.cart.items
    .filter((item) => selected.includes(item.productId))
    .reduce((total, item) => total + Number(item.price || 0) * Number(item.quantity || 1), 0)
})
</script>
