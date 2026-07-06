<template>
  <section class="panel notifications-page">
    <div class="section-head">
      <div><p class="eyebrow">Notifications</p><h2>通知中心</h2><p>按业务类型和阅读状态管理系统通知。</p></div>
      <div class="section-actions">
        <button v-if="unreadNotificationCount" class="app-btn-light" @click="$emit('readAllNotifications')">全部已读</button>
        <button @click="$emit('changeFilter', {})">刷新</button>
      </div>
    </div>

    <div class="advanced-filter-bar">
      <label>
        <span>类型</span>
        <select :value="notificationFilters.type" @change="$emit('changeFilter', { type: $event.target.value })">
          <option value="">全部</option>
          <option value="audit">审核</option>
          <option value="order">订单</option>
          <option value="message">消息</option>
          <option value="offer">议价</option>
          <option value="refund">退款纠纷</option>
          <option value="review">评价</option>
          <option value="report">举报</option>
        </select>
      </label>
      <label>
        <span>状态</span>
        <select :value="notificationFilters.read" @change="$emit('changeFilter', { read: $event.target.value })">
          <option value="">全部</option>
          <option value="0">未读</option>
          <option value="1">已读</option>
        </select>
      </label>
      <span class="app-pill bg-slate">未读 {{ unreadNotificationCount }}</span>
    </div>

    <div v-if="notifications.length" class="notification-list full">
      <article v-for="item in notifications" :key="item.id" :class="{ unread: item.isRead === 0 }" class="notification-item">
        <button class="notification-content" @click="$emit('readNotification', item)">
          <strong>{{ item.title }}</strong>
          <span>{{ item.content }}</span>
          <small>{{ item.type }} · {{ item.createTime?.replace('T', ' ') }}</small>
        </button>
        <button class="notification-delete" @click="$emit('deleteNotification', item)">删除</button>
      </article>
    </div>

    <EmptyState v-else compact title="暂无通知" description="订单、审核、议价和退款纠纷进度会出现在这里。" />

    <div v-if="notificationPage.totalPages > 1" class="pager">
      <button class="app-btn-light" :disabled="notificationPage.currentPage <= 1" @click="$emit('changePage', notificationPage.currentPage - 1)">上一页</button>
      <span>第 {{ notificationPage.currentPage }} / {{ notificationPage.totalPages }} 页</span>
      <button class="app-btn-light" :disabled="notificationPage.currentPage >= notificationPage.totalPages" @click="$emit('changePage', notificationPage.currentPage + 1)">下一页</button>
    </div>
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'

defineProps({
  notifications: { type: Array, required: true },
  unreadNotificationCount: { type: Number, default: 0 },
  notificationFilters: { type: Object, required: true },
  notificationPage: { type: Object, required: true }
})

defineEmits(['navigate', 'readNotification', 'readAllNotifications', 'deleteNotification', 'changeFilter', 'changePage'])
</script>
