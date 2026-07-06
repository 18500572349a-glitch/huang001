<template>
  <section class="product-detail-page">
    <button class="back-link" @click="$emit('navigate', 'products')">返回全部商品</button>

    <section v-if="product" class="detail-shell" id="product-detail">
      <div class="detail-gallery">
        <div class="detail-gallery-main">
          <img class="detail-image" :src="imageUrl(activeImage)" :alt="product.title" />
          <span class="gallery-counter">{{ gallery.length || 1 }} 张图</span>
        </div>
        <div v-if="gallery.length > 1" class="detail-thumbs" aria-label="商品图片">
          <button
            v-for="(url, index) in gallery"
            :key="`${url}-${index}`"
            :class="{ active: activeIndex === index }"
            type="button"
            @click="activeIndex = index"
          >
            <img :src="imageUrl(url)" :alt="`${product.title} 图片 ${index + 1}`" />
          </button>
        </div>
      </div>

      <aside class="detail-summary">
        <div class="detail-summary-head">
          <span>{{ product.categoryName || '校园闲置' }}</span>
          <small>{{ product.viewCount || 0 }} 次浏览</small>
        </div>
        <div class="price-row">
          <span>￥{{ money(product.price) }}</span>
          <small v-if="product.originalPrice">原价 ￥{{ money(product.originalPrice) }}</small>
        </div>
        <h1>{{ product.title }}</h1>
        <div class="detail-tags">
          <span>成色：{{ conditionLabel(product.condition) }}</span>
          <span>交易：{{ tradeTypeLabel(product.tradeType) }}</span>
          <span>{{ product.place || '校区交易' }}</span>
        </div>

        <section v-if="product.seller" class="seller-block">
          <div class="seller-avatar">{{ product.seller.username?.slice(0, 1) || '卖' }}</div>
          <div>
            <strong>{{ product.seller.username }}</strong>
            <small>{{ product.seller.college || '校园用户' }} · {{ product.seller.dormitory || '校内交易' }}</small>
            <small>卖家评分：{{ sellerRatingText }}</small>
          </div>
          <button @click="$emit('openSeller', product.seller.id)">主页</button>
          <button @click="$emit('openChat')">私信</button>
        </section>

        <section class="detail-actions">
          <button @click="$emit('openChat')">私信</button>
          <button :disabled="isOwnProduct" @click="$emit('openOffer')">议价</button>
          <button @click="$emit('toggleFavorite')">收藏</button>
          <button v-if="!isOwnProduct" @click="$emit('openReport')">举报</button>
          <button class="amber-btn" @click="$emit('addCart')">加入购物车</button>
          <button class="primary" :disabled="isOwnProduct" @click="$emit('buy')">{{ isOwnProduct ? '自己的商品' : '立即购买' }}</button>
        </section>
      </aside>
    </section>

    <section v-if="product" class="detail-content-grid">
      <section class="detail-block">
        <h2>商品描述</h2>
        <p>{{ product.description || '卖家暂未填写描述。' }}</p>
      </section>

      <section class="safe-tip">
        <strong>交易安全提示</strong>
        <p>建议在校园公共场所当面交易，验货后再付款；不要提前向陌生账号转账。平台目前是毕业设计演示系统，支付为流程模拟。</p>
      </section>

      <section class="detail-block reviews-block">
        <div class="review-summary">
          <div>
            <h2>交易评价</h2>
            <p>{{ product.reviews?.length ? `共 ${product.reviews.length} 条评价` : '暂无评价，完成订单后买家可以评价。' }}</p>
          </div>
          <strong>{{ sellerRatingText }}</strong>
        </div>
        <div v-if="product.reviews?.length" class="review-list">
          <article v-for="review in product.reviews" :key="review.id" class="review-item">
            <header><strong>{{ review.buyerName || '校园用户' }}</strong><span>{{ starText(review.rating) }}</span></header>
            <p>{{ review.content || '买家未填写文字评价。' }}</p>
          </article>
        </div>
      </section>
    </section>

    <section v-if="product?.recommend?.length" class="recommend-section">
      <div class="section-head"><div><p class="eyebrow">Recommend</p><h2>相似推荐</h2></div></div>
      <div class="recommend-grid">
        <ProductCard v-for="item in product.recommend" :key="item.id" :product="item" :show-foot="false" @open="$emit('openProduct', $event)" />
      </div>
    </section>

    <section v-if="!product" class="app-card">
      <EmptyState title="商品不存在或暂不可见" action-label="回到商品列表" @action="$emit('navigate', 'products')" />
    </section>

    <div v-if="isReportOpen && product" class="modal-backdrop" @click.self="$emit('closeReport')">
      <section class="modal-panel report-dialog">
        <div class="section-head">
          <div><p class="eyebrow">Report</p><h2>举报商品</h2></div>
          <button type="button" @click="$emit('closeReport')">关闭</button>
        </div>
        <p class="dialog-product">{{ product.title }}</p>
        <form class="form-grid" @submit.prevent="$emit('submitReport')">
          <label class="field">
            <span>举报原因</span>
            <select v-model="reportForm.reason" required>
              <option value="">请选择原因</option>
              <option value="虚假信息">虚假信息</option>
              <option value="价格异常">价格异常</option>
              <option value="违禁商品">违禁商品</option>
              <option value="联系不上卖家">联系不上卖家</option>
              <option value="其他问题">其他问题</option>
            </select>
          </label>
          <label class="field">
            <span>补充说明</span>
            <textarea v-model.trim="reportForm.detail" maxlength="500" placeholder="请简要说明问题，便于管理员处理。"></textarea>
          </label>
          <button class="primary" type="submit">提交举报</button>
        </form>
      </section>
    </div>

    <div v-if="isOfferOpen && product" class="modal-backdrop" @click.self="$emit('closeOffer')">
      <section class="modal-panel report-dialog">
        <div class="section-head">
          <div><p class="eyebrow">Bargain</p><h2>向卖家议价</h2></div>
          <button type="button" @click="$emit('closeOffer')">关闭</button>
        </div>
        <p class="dialog-product">{{ product.title }} · 当前价 ￥{{ money(product.price) }}</p>
        <form class="form-grid" @submit.prevent="$emit('submitOffer')">
          <label class="field">
            <span>我的出价</span>
            <input v-model.number="offerForm.amount" type="number" min="0.01" step="0.01" required />
          </label>
          <label class="field">
            <span>留言</span>
            <textarea v-model.trim="offerForm.message" maxlength="255" placeholder="例如：同校自取，今天可以面交。"></textarea>
          </label>
          <button class="primary" type="submit">发送议价</button>
        </form>
      </section>
    </div>
  </section>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import ProductCard from '../components/ProductCard.vue'
import EmptyState from '../components/EmptyState.vue'
import { conditionLabel, imageUrl, imageUrls, money, tradeTypeLabel } from '../utils/display'

const props = defineProps({
  product: { type: Object, default: null },
  isOwnProduct: { type: Boolean, default: false },
  reportForm: { type: Object, required: true },
  isReportOpen: { type: Boolean, default: false },
  offerForm: { type: Object, required: true },
  isOfferOpen: { type: Boolean, default: false }
})

defineEmits([
  'navigate',
  'openProduct',
  'openSeller',
  'openChat',
  'toggleFavorite',
  'addCart',
  'buy',
  'openReport',
  'closeReport',
  'submitReport',
  'openOffer',
  'closeOffer',
  'submitOffer'
])

const activeIndex = ref(0)
const gallery = computed(() => imageUrls(props.product))
const activeImage = computed(() => gallery.value[activeIndex.value] || props.product)
const sellerRatingText = computed(() => {
  const count = Number(props.product?.seller?.reviewCount || 0)
  if (!count) return '暂无评分'
  return `${Number(props.product.seller.averageRating || 0).toFixed(1)} 分 / ${count} 条`
})

function starText(rating) {
  const count = Math.max(1, Math.min(5, Number(rating || 0)))
  return '★'.repeat(count)
}

watch(
  () => props.product?.id,
  () => {
    activeIndex.value = 0
  }
)

watch(gallery, (items) => {
  if (activeIndex.value >= items.length) activeIndex.value = 0
})
</script>
