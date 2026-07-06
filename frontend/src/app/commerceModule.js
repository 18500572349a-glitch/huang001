import { api } from '../api'

export const commerceModule = {
  data() {
    return {
      cart: { items: [], total: 0 },
      selectedCartProductIds: [],
      favorites: [],
      orders: [],
      orderStatus: '',
      reviewingOrder: null,
      reviewForm: { rating: 5, content: '' },
      offers: [],
      refunds: [],
      refundingOrder: null,
      refundForm: { type: 'refund', reason: '', detail: '' }
    }
  },
  methods: {
    async loadCart() {
      this.cart = (await this.guard(() => api.cart())) || { items: [], total: 0 }
      const validIds = new Set(this.cart.items.map((item) => item.productId))
      this.selectedCartProductIds = this.selectedCartProductIds.filter((id) => validIds.has(id))
      if (this.selectedCartProductIds.length === 0 && this.cart.items.length) {
        this.selectedCartProductIds = this.cart.items.map((item) => item.productId)
      }
    },
    async updateCart(item) {
      const result = await this.attempt(() => api.updateCart(item.productId, item.quantity), '购物车已更新')
      if (!result.ok) return
      await this.loadCart()
    },
    async removeCart(productId) {
      const result = await this.attempt(() => api.removeCart(productId), '已移除商品')
      if (!result.ok) return
      this.selectedCartProductIds = this.selectedCartProductIds.filter((id) => id !== productId)
      await this.loadCart()
    },
    async checkoutCart() {
      const productIds = this.selectedCartProductIds.length
        ? this.selectedCartProductIds
        : this.cart.items.map((item) => item.productId)
      const result = await this.attempt(() => api.checkoutCart(productIds), '结算成功，订单已创建')
      if (!result.ok) return
      this.selectedCartProductIds = []
      await this.loadCart()
      await this.loadOrders()
    },
    toggleCartItem(productId) {
      if (this.selectedCartProductIds.includes(productId)) {
        this.selectedCartProductIds = this.selectedCartProductIds.filter((id) => id !== productId)
        return
      }
      this.selectedCartProductIds = [...this.selectedCartProductIds, productId]
    },
    selectAllCart() {
      const allIds = this.cart.items.map((item) => item.productId)
      this.selectedCartProductIds = this.selectedCartProductIds.length === allIds.length ? [] : allIds
    },
    async loadFavorites() {
      this.favorites = (await this.guard(() => api.favorites())) || []
    },
    async removeFavorite(productId) {
      const result = await this.attempt(() => api.removeFavorite(productId), '已取消收藏')
      if (!result.ok) return
      await this.loadFavorites()
    },
    async loadOrders() {
      const data = await this.guard(() => api.orders({ status: this.orderStatus, page: 1 }))
      this.orders = data?.records || []
    },
    async loadOffers() {
      this.offers = (await this.guard(() => api.offers())) || []
    },
    async acceptOffer(id) {
      const result = await this.attempt(() => api.acceptOffer(id), '已接受议价，订单已生成')
      if (!result.ok) return
      await this.loadOffers()
      await this.loadOrders()
      await this.loadGlobalBadges()
    },
    async rejectOffer(id) {
      const result = await this.attempt(() => api.rejectOffer(id), '已拒绝议价')
      if (!result.ok) return
      await this.loadOffers()
      await this.loadGlobalBadges()
    },
    async loadRefunds() {
      this.refunds = (await this.guard(() => api.refunds())) || []
    },
    openRefund(order) {
      this.refundingOrder = order
      this.refundForm = { type: 'refund', reason: '', detail: '' }
    },
    closeRefund() {
      this.refundingOrder = null
      this.refundForm = { type: 'refund', reason: '', detail: '' }
    },
    async submitRefund() {
      if (!this.refundingOrder) return
      const result = await this.attempt(() => api.createRefund({
        orderId: this.refundingOrder.id,
        type: this.refundForm.type,
        reason: this.refundForm.reason,
        detail: this.refundForm.detail
      }), '退款/纠纷申请已提交')
      if (!result.ok) return
      this.closeRefund()
      await this.loadRefunds()
      await this.loadGlobalBadges()
    },
    async respondRefund(refund, status) {
      const handleNote = status === 1 ? '卖家同意处理' : '卖家拒绝申请'
      const result = await this.attempt(() => api.respondRefund(refund.id, { status, handleNote }), '退款/纠纷状态已更新')
      if (!result.ok) return
      await this.loadRefunds()
      await this.loadOrders()
      await this.loadGlobalBadges()
    },
    async cancelRefund(id) {
      const result = await this.attempt(() => api.cancelRefund(id), '退款/纠纷申请已取消')
      if (!result.ok) return
      await this.loadRefunds()
    },
    async changeOrderStatus(status) {
      this.orderStatus = status
      await this.loadOrders()
    },
    async pay(id) {
      const result = await this.attempt(() => api.payOrder(id, 'wechat'), '支付成功')
      if (!result.ok) return
      await this.loadOrders()
    },
    async ship(id) {
      const result = await this.attempt(() => api.shipOrder(id), '已发货')
      if (!result.ok) return
      await this.loadOrders()
    },
    async cancel(id) {
      const result = await this.attempt(() => api.cancelOrder(id), '订单已取消')
      if (!result.ok) return
      await this.loadOrders()
    },
    async confirm(id) {
      const result = await this.attempt(() => api.confirmOrder(id), '交易已完成')
      if (!result.ok) return
      await this.loadOrders()
      await this.loadProducts()
    },
    openReview(order) {
      this.reviewingOrder = order
      this.reviewForm = { rating: 5, content: '' }
    },
    closeReview() {
      this.reviewingOrder = null
      this.reviewForm = { rating: 5, content: '' }
    },
    async submitReview() {
      if (!this.reviewingOrder) return
      const result = await this.attempt(() => api.createReview({
        orderId: this.reviewingOrder.id,
        rating: this.reviewForm.rating,
        content: this.reviewForm.content
      }), '评价已提交')
      if (!result.ok) return
      const productId = this.reviewingOrder.productId
      this.closeReview()
      await this.loadOrders()
      if (this.selectedProduct?.id === productId) await this.selectProduct(productId)
    }
  }
}
