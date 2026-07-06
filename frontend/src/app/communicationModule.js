import { api } from '../api'

export const communicationModule = {
  data() {
    return {
      conversations: [],
      unreadMessageCount: 0,
      activeChat: { otherUser: null, product: null, messages: [] },
      messageDraft: '',
      profileForm: {},
      avatarFile: null,
      profileStats: {},
      recentHistory: [],
      notifications: [],
      unreadNotificationCount: 0,
      notificationFilters: { type: '', read: '', page: 1 },
      notificationPage: { currentPage: 1, totalPages: 1, total: 0 }
    }
  },
  methods: {
    async loadConversations() {
      this.conversations = (await this.guard(() => api.conversations())) || []
    },
    async openConversation(item) {
      const chat = await this.guard(() => api.chat(item.otherUserId, item.productId))
      if (chat) this.activeChat = chat
      await this.loadConversations()
      await this.loadGlobalBadges()
    },
    async sendMessage() {
      if (!this.activeChat.otherUser) return
      const result = await this.attempt(() => api.sendMessage({
        toUserId: this.activeChat.otherUser.id,
        productId: this.activeChat.product?.id,
        content: this.messageDraft
      }), '消息已发送')
      if (!result.ok) return
      this.messageDraft = ''
      const chat = await this.guard(() => api.chat(this.activeChat.otherUser.id, this.activeChat.product?.id))
      if (!chat) return
      this.activeChat = chat
      await this.loadConversations()
      await this.loadGlobalBadges()
    },
    async loadProfile() {
      const data = await this.guard(() => api.profile())
      if (!data) return
      this.sessionUser = data.user
      this.profileStats = data.stats || {}
      this.profileForm = { ...data.user, oldPassword: '', newPassword: '' }
      await this.loadBrowseHistory()
      await this.loadNotifications()
    },
    async loadBrowseHistory() {
      this.recentHistory = (await this.guard(() => api.browseHistory())) || []
    },
    async loadNotifications() {
      const params = this.view === 'notifications' ? this.notificationFilters : { page: 1, size: 20 }
      const data = await this.guard(() => api.notifications(params))
      this.notifications = data?.records || []
      this.unreadNotificationCount = data?.unreadCount || 0
      this.notificationPage = {
        currentPage: data?.currentPage || 1,
        totalPages: data?.totalPages || 1,
        total: data?.total || this.notifications.length
      }
    },
    async changeNotificationFilter(patch) {
      this.notificationFilters = { ...this.notificationFilters, ...patch, page: 1 }
      await this.loadNotifications()
    },
    async changeNotificationPage(page) {
      this.notificationFilters.page = page
      await this.loadNotifications()
    },
    async readNotification(notification) {
      const item = typeof notification === 'object' ? notification : { id: notification }
      const result = await this.attempt(() => api.readNotification(item.id))
      if (!result.ok) return
      await this.loadNotifications()
      await this.loadGlobalBadges()
      if (item.type === 'message') {
        await this.navigate('messages')
      }
    },
    async readAllNotifications() {
      const result = await this.attempt(() => api.readAllNotifications(), '通知已全部标记为已读')
      if (!result.ok) return
      await this.loadNotifications()
      await this.loadGlobalBadges()
    },
    async deleteNotification(notification) {
      const id = typeof notification === 'object' ? notification.id : notification
      if (!id) return
      const result = await this.attempt(() => api.deleteNotification(id), '通知已删除')
      if (!result.ok) return
      await this.loadNotifications()
      await this.loadGlobalBadges()
    },
    onAvatarFileChange(event) {
      this.avatarFile = event.target.files[0] || null
    },
    async updateProfile() {
      const form = new FormData()
      ;['username', 'phone', 'college', 'dormitory', 'address', 'oldPassword', 'newPassword'].forEach((key) => {
        if (this.profileForm[key]) form.append(key, this.profileForm[key])
      })
      if (this.avatarFile) form.append('avatarFile', this.avatarFile)
      const result = await this.attempt(() => api.updateProfile(form), '资料已保存')
      if (!result.ok) return
      if (result.data) this.sessionUser = result.data
      await this.loadProfile()
      await this.navigate('profile')
    },
    async openOrdersFromProfile(status) {
      this.orderStatus = status
      await this.navigate('orders')
    },
    startBadgeRefresh() {
      if (!this.sessionUser) return
      if (this.badgeTimer) window.clearInterval(this.badgeTimer)
      this.loadGlobalBadges()
      this.badgeTimer = window.setInterval(() => {
        if (this.sessionUser) this.loadGlobalBadges()
      }, 15000)
    },
    async loadGlobalBadges() {
      if (!this.sessionUser) return
      const [messageCount, notificationData] = await Promise.all([
        this.silent(() => api.unreadCount()),
        this.silent(() => api.notifications())
      ])
      this.unreadMessageCount = Number(messageCount || 0)
      if (notificationData) {
        this.unreadNotificationCount = Number(notificationData.unreadCount || 0)
        if (this.view !== 'profile') {
          this.notifications = notificationData.records || this.notifications
        }
      }
    }
  }
}
