<template>
  <section class="management-page my-products-page">
    <section class="panel management-panel">
      <div class="section-head">
        <div>
          <p class="eyebrow">My Products</p>
          <h2>我的发布</h2>
          <p>集中管理审核中、在售和已下架的商品；编辑会跳转到独立发布页。</p>
        </div>
        <div class="section-actions">
          <button class="app-btn-light" @click="$emit('navigate', 'sell')">发布商品</button>
          <button @click="$emit('refresh')">刷新</button>
        </div>
      </div>

      <table v-if="myProducts.length" class="data-table">
        <thead>
          <tr><th>商品</th><th>价格</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="item in myProducts" :key="item.id">
            <td>
              <div class="my-product-cell">
                <img v-if="imageUrls(item).length" class="my-product-thumb" :src="imageUrl(item)" :alt="item.title" />
                <span v-else class="my-product-thumb empty">无图</span>
                <div>
                  <strong>{{ item.title }}</strong>
                  <small>{{ imageUrls(item).length ? `${imageUrls(item).length} 张图` : '未上传图片' }}</small>
                </div>
              </div>
            </td>
            <td>￥{{ money(item.price) }}</td>
            <td>{{ productStatus(item.status) }}</td>
            <td class="table-actions">
              <button @click="$emit('edit', item)">编辑</button>
              <button @click="$emit('offShelf', item.id)">下架</button>
              <button @click="$emit('delete', item.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>

      <EmptyState
        v-else
        title="还没有发布商品"
        description="发布商品后会在这里统一管理审核状态和上下架。"
        action-label="发布商品"
        @action="$emit('navigate', 'sell')"
      />
    </section>
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'
import { imageUrl, imageUrls, money, productStatus } from '../utils/display'

defineProps({
  myProducts: { type: Array, required: true }
})

defineEmits(['navigate', 'refresh', 'edit', 'offShelf', 'delete'])
</script>
