import { api } from '../api'

export const adminModule = {
  data() {
    return {
      adminUser: null,
      adminLoginForm: { username: 'admin', password: '123456' },
      adminTab: 'dashboard',
      adminDashboard: {},
      adminProducts: { records: [] },
      adminUsers: { records: [] },
      adminOrders: { records: [] },
      adminReports: { records: [] },
      adminRefunds: { records: [] }
    }
  },
  methods: {
    async loadAdminSession() {
      this.adminUser = await this.silent(() => api.adminSession())
    },
    async adminLogin() {
      const admin = await this.guard(() => api.adminLogin(this.adminLoginForm), '后台登录成功')
      if (!admin) return
      this.adminUser = admin
      await this.loadAdminDashboard()
    },
    async adminLogout() {
      await this.guard(() => api.adminLogout(), '后台已退出')
      this.adminUser = null
      this.adminTab = 'dashboard'
      this.adminDashboard = {}
    },
    async switchAdminTab(tab) {
      this.adminTab = tab
      if (tab === 'dashboard') await this.loadAdminDashboard()
      if (tab === 'products') await this.loadAdminProducts()
      if (tab === 'users') await this.loadAdminUsers()
      if (tab === 'orders') await this.loadAdminOrders()
      if (tab === 'reports') await this.loadAdminReports()
      if (tab === 'refunds') await this.loadAdminRefunds()
    },
    async loadAdminDashboard() {
      this.adminDashboard = (await this.guard(() => api.adminDashboard())) || {}
    },
    async loadAdminProducts() {
      this.adminProducts = (await this.guard(() => api.adminProducts({ page: 1 }))) || { records: [] }
    },
    async loadAdminUsers() {
      this.adminUsers = (await this.guard(() => api.adminUsers({ page: 1 }))) || { records: [] }
    },
    async loadAdminOrders() {
      this.adminOrders = (await this.guard(() => api.adminOrders({ page: 1 }))) || { records: [] }
    },
    async loadAdminReports() {
      this.adminReports = (await this.guard(() => api.adminReports({ page: 1 }))) || { records: [] }
    },
    async loadAdminRefunds() {
      this.adminRefunds = (await this.guard(() => api.adminRefunds({ page: 1 }))) || { records: [] }
    },
    async adminAudit(id, status) {
      const result = await this.attempt(() => api.adminAuditProduct(id, status), '审核状态已更新')
      if (!result.ok) return
      await this.loadAdminProducts()
      await this.loadAdminDashboard()
      await this.loadFeaturedProducts()
    },
    async adminToggleFeatured(item, type) {
      const form = type === 'hot'
        ? { hotFlag: !item.hotFlag }
        : { recommendFlag: !item.recommendFlag }
      const result = await this.attempt(() => api.adminUpdateProductFeatured(item.id, form), '首页展示已更新')
      if (!result.ok) return
      await this.loadAdminProducts()
      await this.loadFeaturedProducts()
    },
    async adminDeleteProduct(id) {
      const result = await this.attempt(() => api.adminDeleteProduct(id), '商品已删除')
      if (!result.ok) return
      await this.loadAdminProducts()
      await this.loadFeaturedProducts()
    },
    async adminSetUserStatus(id, status) {
      const result = await this.attempt(() => api.adminUpdateUserStatus(id, status), '用户状态已更新')
      if (!result.ok) return
      await this.loadAdminUsers()
    },
    async adminHandleReport(id, status) {
      const handleNote = window.prompt(status === 1 ? '请输入处理备注' : '请输入驳回原因', '')
      if (handleNote === null) return
      const result = await this.attempt(() => api.adminHandleReport(id, status, handleNote), '举报状态已更新')
      if (!result.ok) return
      await this.loadAdminReports()
      await this.loadAdminDashboard()
    },
    async adminHandleRefund(id, status) {
      const handleNote = window.prompt(status === 1 ? '请输入同意说明' : status === 2 ? '请输入拒绝原因' : '请输入平台处理备注', '')
      if (handleNote === null) return
      const result = await this.attempt(() => api.adminHandleRefund(id, status, handleNote), '退款/纠纷状态已更新')
      if (!result.ok) return
      await this.loadAdminRefunds()
      await this.loadAdminDashboard()
    }
  }
}
