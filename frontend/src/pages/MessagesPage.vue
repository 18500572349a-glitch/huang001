<template>
  <section class="messages-layout messages-page">
    <aside class="panel conversation-panel">
      <div class="section-head">
        <div>
          <p class="eyebrow">Messages</p>
          <h2>会话</h2>
          <p>{{ conversations.length }} 个联系人，{{ unreadTotal }} 条未读</p>
        </div>
        <button @click="$emit('loadConversations')">刷新</button>
      </div>

      <div class="message-summary-strip">
        <span><strong>{{ conversations.length }}</strong>会话</span>
        <span><strong>{{ unreadTotal }}</strong>未读</span>
        <span><strong>{{ activeChat.messages?.length || 0 }}</strong>当前消息</span>
      </div>

      <div v-if="conversations.length" class="conversation-list">
        <button
          v-for="item in conversations"
          :key="`${item.otherUserId}-${item.productId || 'all'}`"
          class="conversation-row rich"
          :class="{ active: activeChat.otherUser?.id === item.otherUserId }"
          @click="$emit('openConversation', item)"
        >
          <span class="conversation-avatar">
            <img v-if="item.otherUserAvatar" :src="imageUrl({ avatar: item.otherUserAvatar })" :alt="item.otherUserName" />
            <b v-else>{{ initials(item.otherUserName) }}</b>
          </span>
          <span class="conversation-main">
            <span class="conversation-title">
              <strong>{{ item.otherUserName || `用户 #${item.otherUserId}` }}</strong>
              <small>{{ formatTime(item.lastTime) }}</small>
            </span>
            <span>{{ item.lastMessage || '暂无消息内容' }}</span>
            <small v-if="item.productTitle" class="conversation-product">{{ item.productTitle }}</small>
          </span>
          <b v-if="item.unreadCount">{{ item.unreadCount }}</b>
        </button>
      </div>

      <EmptyState
        v-else
        compact
        title="暂无会话"
        description="在商品详情页点击私信卖家后，会话会出现在这里。"
      />
    </aside>

    <section class="panel chat-panel">
      <template v-if="activeChat.otherUser">
        <div class="chat-head">
          <span class="conversation-avatar large">
            <img v-if="activeChat.otherUser.avatar" :src="imageUrl(activeChat.otherUser)" :alt="activeChat.otherUser.username" />
            <b v-else>{{ initials(activeChat.otherUser.username) }}</b>
          </span>
          <div>
            <p class="eyebrow">Chat</p>
            <h2>{{ activeChat.otherUser.username }}</h2>
            <small v-if="activeChat.product">关联商品：{{ activeChat.product.title }}</small>
            <small v-else>普通会话</small>
          </div>
          <button type="button" @click="$emit('loadConversations')">同步会话</button>
        </div>

        <div class="chat-list rich-chat-list">
          <article
            v-for="msg in activeChat.messages"
            :key="msg.id || `${msg.createTime}-${msg.content}`"
            class="chat-message"
            :class="{ mine: msg.fromUserId === sessionUser?.id }"
          >
            <span class="chat-avatar">
              <img v-if="messageAvatar(msg)" :src="messageAvatar(msg)" :alt="messageSenderName(msg)" />
              <b v-else>{{ initials(messageSenderName(msg)) }}</b>
            </span>
            <span class="chat-bubble-wrap">
              <small>{{ messageSenderName(msg) }} · {{ formatTime(msg.createTime) }}</small>
              <p>{{ msg.content }}</p>
            </span>
          </article>
          <EmptyState
            v-if="!activeChat.messages?.length"
            compact
            title="还没有聊天记录"
            description="发送第一条消息，确认商品成色、配件和面交时间。"
          />
        </div>

        <form class="message-form enhanced" @submit.prevent="$emit('sendMessage')">
          <input
            :value="messageDraft"
            maxlength="300"
            placeholder="输入消息，例如：还在吗？可以今天下午面交吗？"
            required
            @input="$emit('updateDraft', $event.target.value)"
          />
          <button class="primary" type="submit" :disabled="!messageDraft.trim()">发送</button>
          <small>{{ messageDraft.length }}/300</small>
        </form>
      </template>

      <div v-else class="empty-state chat-empty">
        <p>选择一个会话开始聊天</p>
        <small>消息页会保留沟通记录和未读数量，方便交易前确认细节。</small>
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import EmptyState from '../components/EmptyState.vue'
import { imageUrl } from '../utils/display'

const props = defineProps({
  conversations: { type: Array, required: true },
  activeChat: { type: Object, required: true },
  sessionUser: { type: Object, default: null },
  messageDraft: { type: String, required: true }
})

defineEmits(['loadConversations', 'openConversation', 'sendMessage', 'updateDraft'])

const unreadTotal = computed(() => props.conversations.reduce((total, item) => total + Number(item.unreadCount || 0), 0))

function initials(name) {
  return String(name || '用户').slice(0, 1)
}

function isMine(message) {
  return message.fromUserId === props.sessionUser?.id
}

function messageSenderName(message) {
  return isMine(message) ? '我' : props.activeChat.otherUser?.username || '对方'
}

function messageAvatar(message) {
  const user = isMine(message) ? props.sessionUser : props.activeChat.otherUser
  return user?.avatar ? imageUrl(user) : ''
}

function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}
</script>
