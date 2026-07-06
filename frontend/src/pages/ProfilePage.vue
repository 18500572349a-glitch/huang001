<template>
  <section class="profile-page">
    <section class="profile-card">
      <div class="profile-banner">
        <span class="profile-avatar">
          <img v-if="sessionUser?.avatar" :src="imageUrl(sessionUser.avatar)" :alt="sessionUser.username" />
          <b v-else>{{ sessionUser?.username?.slice(0, 1) || '用' }}</b>
        </span>
        <div>
          <h2>{{ sessionUser?.username || '校园用户' }}</h2>
          <p>{{ sessionUser?.college || '长沙民政职业技术学院' }}</p>
          <small>学号：{{ sessionUser?.studentId || '-' }}</small>
        </div>
        <div class="profile-banner-actions">
          <button @click="$emit('navigate', 'profile-edit')">编辑资料</button>
          <button @click="$emit('navigate', 'sell')">发布闲置</button>
        </div>
      </div>
      <div class="profile-metrics">
        <div><strong>{{ profileStats.productCount || 0 }}</strong><span>在售发布</span></div>
        <div><strong>{{ profileStats.soldCount || 0 }}</strong><span>已售出</span></div>
        <div><strong>{{ profileStats.favoriteCount || 0 }}</strong><span>收藏</span></div>
      </div>
    </section>

    <section class="panel">
      <div class="section-head"><div><p class="eyebrow">Trading</p><h2>我的交易</h2></div><button @click="$emit('navigate', 'orders')">全部订单</button></div>
      <div class="trade-status-grid">
        <button @click="$emit('openOrders', '0')"><strong>{{ profileStats.pendingPay || 0 }}</strong><span>待付款</span></button>
        <button @click="$emit('openOrders', '1')"><strong>{{ profileStats.pendingShip || 0 }}</strong><span>待发货</span></button>
        <button @click="$emit('openOrders', '2')"><strong>{{ profileStats.pendingReceive || 0 }}</strong><span>待收货</span></button>
        <button @click="$emit('openOrders', '3')"><strong>查看</strong><span>已完成</span></button>
      </div>
    </section>

    <section class="profile-grid">
      <button class="profile-link-card" @click="$emit('navigate', 'my-products')"><strong>我的发布</strong><span>查看审核状态、编辑、下架或删除商品。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'cart')"><strong>购物车</strong><span>选择商品并批量结算。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'offers')"><strong>我的议价</strong><span>查看出价、接受或拒绝买家议价。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'refunds')"><strong>退款售后</strong><span>处理退款、纠纷和平台介入进度。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'messages')"><strong>我的消息</strong><span>与买家或卖家沟通交易细节。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'favorites')"><strong>我的收藏</strong><span>保存感兴趣的商品。</span></button>
      <button class="profile-link-card" @click="$emit('navigate', 'notifications')"><strong>通知中心</strong><span>按类型管理审核、订单和纠纷通知。</span></button>
    </section>

    <section class="profile-side-grid">
      <section class="panel">
        <div class="section-head"><div><p class="eyebrow">History</p><h2>最近浏览</h2></div></div>
        <div v-if="recentHistory.length" class="compact-list">
          <button v-for="item in recentHistory" :key="`${item.product.id}-${item.viewedAt}`" class="compact-product" @click="$emit('openProduct', item.product.id)">
            <img :src="imageUrl(item.product)" :alt="item.product.title" />
            <span><strong>{{ item.product.title }}</strong><small>￥{{ money(item.product.price) }}</small></span>
          </button>
        </div>
        <EmptyState v-else compact title="暂无浏览记录" description="打开商品详情后会自动记录。" />
      </section>

      <section class="panel">
        <div class="section-head">
          <div><p class="eyebrow">Notifications</p><h2>系统通知</h2></div>
          <div class="section-actions">
            <button @click="$emit('navigate', 'notifications')">全部通知</button>
            <button v-if="unreadNotificationCount" @click="$emit('readAllNotifications')">全部已读</button>
          </div>
        </div>
        <div v-if="notifications.length" class="notification-list">
          <article
            v-for="item in notifications"
            :key="item.id"
            :class="{ unread: item.isRead === 0 }"
            class="notification-item"
          >
            <button class="notification-content" @click="$emit('readNotification', item)">
              <strong>{{ item.title }}</strong>
              <span>{{ item.content }}</span>
            </button>
            <button class="notification-delete" title="删除通知" @click="$emit('deleteNotification', item)">删除</button>
          </article>
        </div>
        <EmptyState v-else compact title="暂无通知" description="订单、审核和举报处理结果会显示在这里。" />
      </section>
    </section>
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'
import { imageUrl, money } from '../utils/display'

defineProps({
  sessionUser: { type: Object, default: null },
  profileStats: { type: Object, required: true },
  recentHistory: { type: Array, required: true },
  notifications: { type: Array, required: true },
  unreadNotificationCount: { type: Number, default: 0 }
})

defineEmits(['navigate', 'openOrders', 'openProduct', 'readNotification', 'readAllNotifications', 'deleteNotification'])
</script>
