<template>
  <button class="product-card" @click="$emit('open', product.id)">
    <span class="product-image">
      <img :src="imageUrl(product)" :alt="product.title" loading="lazy" />
      <span v-if="gallery.length > 1" class="multi-image-badge">{{ gallery.length }} 图</span>
    </span>
    <span class="product-info">
      <span v-if="product.hotFlag || product.recommendFlag" class="product-tag-row">
        <small v-if="product.hotFlag" class="product-tag hot">热门</small>
        <small v-if="product.recommendFlag" class="product-tag recommend">推荐</small>
      </span>
      <strong>{{ product.title }}</strong>
      <span class="product-meta">
        <b>￥{{ money(product.price) }}</b>
        <small>{{ product.place || '交易地点' }}</small>
      </span>
      <span v-if="showFoot" class="product-foot">
        <small>{{ product.statusText || '已审核' }}</small>
        <small>{{ product.viewCount || 0 }} 浏览</small>
      </span>
    </span>
  </button>
</template>

<script setup>
import { computed } from 'vue'
import { imageUrl, imageUrls, money } from '../utils/display'

const props = defineProps({
  product: { type: Object, required: true },
  showFoot: { type: Boolean, default: true }
})

defineEmits(['open'])

const gallery = computed(() => imageUrls(props.product))
</script>
