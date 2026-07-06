import { navItems, quickItems, resolveRoute, viewPaths } from '../appConfig'

export const appShell = {
  data() {
    const initialRoute = resolveRoute(window.location.pathname)
    return {
      view: initialRoute.view,
      routeProductId: initialRoute.productId,
      routeSellerId: initialRoute.sellerId,
      navItems,
      quickItems,
      notice: '',
      pendingRequests: 0,
      badgeTimer: null
    }
  },
  computed: {
    pageTransitionKey() {
      return `${this.view}-${this.routeProductId || this.routeSellerId || ''}`
    },
    isBusy() {
      return this.pendingRequests > 0
    }
  },
  async mounted() {
    window.addEventListener('popstate', this.handlePopState)
    await this.loadSession()
    await this.loadAdminSession()
    await this.loadCategories()
    this.startBadgeRefresh()
    await this.loadViewData()
  },
  beforeUnmount() {
    window.removeEventListener('popstate', this.handlePopState)
    if (this.badgeTimer) window.clearInterval(this.badgeTimer)
    this.clearProductImages()
  },
  methods: {
    async handlePopState() {
      const route = resolveRoute(window.location.pathname)
      this.view = route.view
      this.routeProductId = route.productId
      this.routeSellerId = route.sellerId
      await this.loadViewData()
      this.scrollToPageStart()
    },
    async navigate(view) {
      this.view = view
      this.routeProductId = null
      this.routeSellerId = null
      this.isReportOpen = false
      this.reviewingOrder = null
      const path = viewPaths[view] || `/${view}`
      if (window.location.pathname !== path) {
        history.pushState({}, '', path)
      }
      await this.loadViewData()
      this.scrollToPageStart()
    },
    async loadViewData() {
      if (this.view === 'home') await this.loadFeaturedProducts()
      if (this.view === 'products') await this.loadProducts()
      if (this.view === 'categories') await this.loadProducts()
      if (this.view === 'detail' && this.routeProductId) await this.selectProduct(this.routeProductId)
      if (this.view === 'seller' && this.routeSellerId) await this.loadSellerHome(this.routeSellerId)
      if (this.view === 'sell') await this.authenticated(async () => {})
      if (this.view === 'my-products') await this.authenticated(this.loadMyProducts)
      if (this.view === 'cart') await this.authenticated(this.loadCart)
      if (this.view === 'favorites') await this.authenticated(this.loadFavorites)
      if (this.view === 'orders') await this.authenticated(this.loadOrders)
      if (this.view === 'offers') await this.authenticated(this.loadOffers)
      if (this.view === 'refunds') await this.authenticated(this.loadRefunds)
      if (this.view === 'messages') await this.authenticated(this.loadConversations)
      if (this.view === 'notifications') await this.authenticated(this.loadNotifications)
      if (this.view === 'profile') await this.authenticated(this.loadProfile)
      if (this.view === 'profile-edit') await this.authenticated(this.loadProfile)
      if (this.view === 'admin' && this.adminUser) await this.loadAdminDashboard()
    },
    async authenticated(action) {
      if (!this.sessionUser) {
        this.notice = '请先登录'
        this.view = 'auth'
        history.pushState({}, '', '/auth')
        return null
      }
      return action.call(this)
    },
    async guard(action, successMessage) {
      const result = await this.attempt(action, successMessage)
      return result.ok ? result.data : null
    },
    async attempt(action, successMessage) {
      try {
        this.beginLoading()
        this.notice = ''
        const data = await action()
        if (successMessage) this.notice = successMessage
        return { ok: true, data }
      } catch (error) {
        this.notice = error.message
        return { ok: false, data: null }
      } finally {
        this.endLoading()
      }
    },
    async silent(action) {
      try {
        return await action()
      } catch {
        return null
      }
    },
    scrollToPageStart() {
      window.requestAnimationFrame(() => {
        window.scrollTo({ top: 0, behavior: 'smooth' })
      })
    },
    beginLoading() {
      this.pendingRequests += 1
    },
    endLoading() {
      this.pendingRequests = Math.max(0, this.pendingRequests - 1)
    }
  }
}
