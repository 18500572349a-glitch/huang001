import { api } from '../api'

export const authModule = {
  data() {
    return {
      sessionUser: null,
      authMode: 'login',
      loginForm: { studentId: '20260001', password: '123456' },
      registerForm: { studentId: '', username: '', password: '', phone: '', college: '', dormitory: '' },
      resetForm: { studentId: '', phone: '', newPassword: '' }
    }
  },
  methods: {
    async loadSession() {
      this.sessionUser = await this.silent(() => api.session())
    },
    async login() {
      const user = await this.guard(() => api.login(this.loginForm), '登录成功')
      if (!user) return
      this.sessionUser = user
      this.startBadgeRefresh()
      await this.loadGlobalBadges()
      await this.navigate('home')
    },
    async register() {
      const user = await this.guard(() => api.register(this.registerForm), '注册成功')
      if (!user) return
      this.sessionUser = user
      this.startBadgeRefresh()
      await this.loadGlobalBadges()
      await this.navigate('home')
    },
    async resetPassword() {
      const result = await this.attempt(() => api.resetPassword(this.resetForm), '密码已重置')
      if (!result.ok) return
      this.authMode = 'login'
    },
    async logout() {
      await this.guard(() => api.logout(), '已退出登录')
      this.sessionUser = null
      this.unreadMessageCount = 0
      this.unreadNotificationCount = 0
      this.notifications = []
      if (this.badgeTimer) {
        window.clearInterval(this.badgeTimer)
        this.badgeTimer = null
      }
      await this.navigate('home')
    }
  }
}
