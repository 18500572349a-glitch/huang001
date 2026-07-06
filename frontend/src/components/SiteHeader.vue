<template>
  <header class="site-header">
    <div class="site-nav">
      <button class="site-brand" type="button" @click="$emit('navigate', 'home')">
        <span class="site-logo">民</span>
        <span>
          <span class="site-brand-title">长沙民政二手</span>
          <span class="site-brand-subtitle">CSMZXY Trade</span>
        </span>
      </button>

      <form class="site-search" @submit.prevent="$emit('search')">
        <input v-model="filters.keyword" placeholder="搜索教材、数码、宿舍用品..." />
        <button type="submit">搜索</button>
      </form>

      <nav class="site-links" aria-label="主导航">
        <button
          v-for="item in navItems"
          :key="item.view"
          class="site-link"
          :class="{ active: view === item.view, 'site-publish': item.view === 'sell', 'site-profile-link': item.view === 'profile' && sessionUser }"
          @click="$emit('navigate', item.view)"
        >
          <span v-if="item.view === 'profile' && sessionUser" class="site-user-chip">
            <span class="nav-avatar">
              <img v-if="sessionUser.avatar" :src="imageUrl(sessionUser)" :alt="sessionUser.username" />
              <b v-else>{{ initials(sessionUser.username) }}</b>
            </span>
            <span class="site-user-copy">
              <strong>{{ sessionUser.username || '我的' }}</strong>
              <small>我的</small>
            </span>
            <b v-if="badgeCount(item.view)" class="nav-badge">{{ badgeCount(item.view) }}</b>
          </span>
          <span v-else class="site-link-content">
            {{ item.label }}
            <b v-if="badgeCount(item.view)" class="nav-badge">{{ badgeCount(item.view) }}</b>
          </span>
        </button>
        <button v-if="sessionUser" class="site-link" @click="$emit('logout')">退出</button>
        <button v-else class="site-link" @click="$emit('navigate', 'auth')">登录</button>
      </nav>
    </div>
    <div class="site-quick-row" aria-label="快捷入口">
      <span>快捷</span>
      <button
        v-for="item in quickItems"
        :key="item.view"
        type="button"
        :class="{ active: view === item.view }"
        @click="$emit('navigate', item.view)"
      >
        {{ item.label }}
      </button>
    </div>
  </header>
</template>

<script setup>
import { imageUrl } from '../utils/display'

const props = defineProps({
  navItems: { type: Array, required: true },
  quickItems: { type: Array, default: () => [] },
  view: { type: String, required: true },
  filters: { type: Object, required: true },
  sessionUser: { type: Object, default: null },
  unreadMessageCount: { type: Number, default: 0 },
  unreadNotificationCount: { type: Number, default: 0 }
})

defineEmits(['navigate', 'logout', 'search'])

function badgeCount(view) {
  if (view === 'messages') return Number(props.unreadMessageCount || 0)
  if (view === 'profile') return Number(props.unreadNotificationCount || 0)
  return 0
}

function initials(name) {
  return String(name || '我').slice(0, 1)
}
</script>
