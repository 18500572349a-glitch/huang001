import { api } from '../api'
import { imageUrls } from '../utils/display'

export const productModule = {
  data() {
    return {
      filters: { page: 1, keyword: '', categoryId: '', minPrice: '', maxPrice: '', condition: '', tradeType: '', sort: 'new' },
      categories: [],
      products: [],
      hotProducts: [],
      recommendProducts: [],
      productPage: { currentPage: 1, totalPages: 1, total: 0 },
      selectedProduct: null,
      sellerHome: null,
      reportForm: { reason: '', detail: '' },
      isReportOpen: false,
      offerForm: { amount: null, message: '' },
      isOfferOpen: false,
      myProducts: [],
      editingProductId: null,
      productForm: this.blankProductForm(),
      productImageFiles: [],
      productImagePreviews: []
    }
  },
  computed: {
    isOwnProduct() {
      return this.sessionUser && this.selectedProduct?.seller?.id === this.sessionUser.id
    },
    heroProducts() {
      return [...this.recommendProducts, ...this.hotProducts]
        .filter((item, index, list) => list.findIndex((other) => other.id === item.id) === index)
        .slice(0, 4)
    }
  },
  methods: {
    blankProductForm() {
      return { title: '', description: '', price: null, originalPrice: null, categoryId: '', condition: '', tradeType: '', place: '' }
    },
    async loadCategories() {
      this.categories = (await this.guard(() => api.categories())) || []
    },
    async loadProducts() {
      const data = await this.guard(() => api.products(this.filters))
      if (!data) return
      this.products = data.page.records
      this.categories = data.categories
      this.productPage = { currentPage: data.page.currentPage, totalPages: data.page.totalPages || 1, total: data.page.total || 0 }
    },
    async loadFeaturedProducts() {
      const data = await this.guard(() => api.featuredProducts())
      if (!data) return
      this.hotProducts = data.hot || []
      this.recommendProducts = data.recommend || []
    },
    async selectProduct(id) {
      this.selectedProduct = await this.guard(() => api.productDetail(id))
    },
    async openProduct(id) {
      this.routeProductId = id
      this.routeSellerId = null
      this.view = 'detail'
      const path = `/detail/${id}`
      if (window.location.pathname !== path) {
        history.pushState({}, '', path)
      }
      await this.selectProduct(id)
      this.scrollToPageStart()
    },
    async loadSellerHome(id) {
      this.sellerHome = await this.guard(() => api.sellerHome(id))
    },
    async openSeller(id) {
      if (!id) return
      this.routeSellerId = id
      this.routeProductId = null
      this.view = 'seller'
      const path = `/seller/${id}`
      if (window.location.pathname !== path) {
        history.pushState({}, '', path)
      }
      await this.loadSellerHome(id)
      this.scrollToPageStart()
    },
    async applyFilters() {
      this.filters.page = 1
      this.selectedProduct = null
      await this.loadProducts()
    },
    async applyHeaderSearch() {
      this.filters.page = 1
      if (this.view !== 'products') {
        await this.navigate('products')
        return
      }
      await this.applyFilters()
    },
    async selectCategory(categoryId) {
      this.filters.categoryId = categoryId
      await this.applyFilters()
    },
    async updateProductFilters(patch) {
      this.filters = { ...this.filters, ...patch, page: 1 }
      await this.loadProducts()
    },
    async clearProductFilters() {
      this.filters = { page: 1, keyword: '', categoryId: '', minPrice: '', maxPrice: '', condition: '', tradeType: '', sort: 'new' }
      await this.loadProducts()
    },
    async browseCategory(categoryId) {
      this.filters.categoryId = categoryId
      this.filters.page = 1
      await this.navigate('products')
    },
    async changePage(page) {
      this.filters.page = page
      await this.loadProducts()
    },
    async buySelectedProduct() {
      if (!this.selectedProduct) return
      await this.authenticated(async () => {
        const result = await this.attempt(() => api.createOrder(this.selectedProduct.id), '订单已创建')
        if (!result.ok) return
        await this.loadOrders()
        await this.navigate('orders')
      })
    },
    async addSelectedToCart() {
      if (!this.selectedProduct) return
      await this.authenticated(async () => {
        await this.guard(() => api.addCart(this.selectedProduct.id, 1), '已加入购物车')
      })
    },
    async toggleSelectedFavorite() {
      if (!this.selectedProduct) return
      await this.authenticated(async () => {
        const result = await this.attempt(() => api.toggleFavorite(this.selectedProduct.id), '收藏状态已更新')
        if (!result.ok) return
        await this.loadFavorites()
      })
    },
    async openReport() {
      if (!this.selectedProduct || this.isOwnProduct) return
      await this.authenticated(async () => {
        this.reportForm = { reason: '', detail: '' }
        this.isReportOpen = true
      })
    },
    async openOffer() {
      if (!this.selectedProduct || this.isOwnProduct) return
      await this.authenticated(async () => {
        this.offerForm = { amount: this.selectedProduct.price, message: '' }
        this.isOfferOpen = true
      })
    },
    closeOffer() {
      this.isOfferOpen = false
      this.offerForm = { amount: null, message: '' }
    },
    async submitOffer() {
      if (!this.selectedProduct) return
      const result = await this.attempt(() => api.createOffer({
        productId: this.selectedProduct.id,
        amount: this.offerForm.amount,
        message: this.offerForm.message
      }), '议价已发送，等待卖家处理')
      if (!result.ok) return
      this.closeOffer()
      await this.loadOffers()
    },
    closeReport() {
      this.isReportOpen = false
      this.reportForm = { reason: '', detail: '' }
    },
    async submitReport() {
      if (!this.selectedProduct) return
      const result = await this.attempt(() => api.createReport({
        targetType: 1,
        targetId: this.selectedProduct.id,
        reason: this.reportForm.reason,
        detail: this.reportForm.detail
      }), '举报已提交，管理员会尽快处理')
      if (!result.ok) return
      this.closeReport()
    },
    async openChatWithSeller() {
      if (!this.selectedProduct?.seller) return
      await this.authenticated(async () => {
        const chat = await this.guard(() => api.chat(this.selectedProduct.seller.id, this.selectedProduct.id))
        if (!chat) return
        this.activeChat = chat
        await this.navigate('messages')
      })
    },
    onProductFileChange(event) {
      const selectedFiles = Array.from(event.target.files || [])
      if (selectedFiles.length === 0) return
      this.clearProductImages()
      const imageFiles = selectedFiles.filter((file) => file.type.startsWith('image/')).slice(0, 5)
      if (selectedFiles.length > 5) {
        this.notice = '最多上传 5 张商品图片'
      }
      if (selectedFiles.length !== imageFiles.length && selectedFiles.length <= 5) {
        this.notice = '只能上传图片文件'
      }
      this.productImageFiles = imageFiles
      this.productImagePreviews = imageFiles.map((file) => ({
        url: URL.createObjectURL(file),
        name: file.name,
        size: file.size,
        objectUrl: true
      }))
      event.target.value = ''
    },
    removeProductImage(index) {
      const preview = this.productImagePreviews[index]
      if (preview?.objectUrl) URL.revokeObjectURL(preview.url)
      this.productImagePreviews.splice(index, 1)
      this.productImageFiles.splice(index, 1)
    },
    clearProductImages() {
      this.productImagePreviews.forEach((preview) => {
        if (preview.objectUrl) URL.revokeObjectURL(preview.url)
      })
      this.productImagePreviews = []
      this.productImageFiles = []
    },
    productFormData() {
      const form = new FormData()
      Object.entries(this.productForm).forEach(([key, value]) => {
        if (value !== null && value !== undefined && value !== '') form.append(key, value)
      })
      this.productImageFiles.forEach((file) => form.append('imageFiles', file))
      if (this.productImageFiles[0]) form.append('imageFile', this.productImageFiles[0])
      return form
    },
    async submitProduct() {
      const action = this.editingProductId
        ? () => api.updateProduct(this.editingProductId, this.productFormData())
        : () => api.createProduct(this.productFormData())
      const result = await this.attempt(action, '商品已提交，等待管理员审核')
      if (!result.ok) return
      this.resetProductForm()
      await this.loadMyProducts()
      await this.navigate('my-products')
    },
    async loadMyProducts() {
      this.myProducts = (await this.guard(() => api.myProducts())) || []
    },
    async editProduct(item) {
      this.editingProductId = item.id
      this.productForm = { ...this.blankProductForm(), ...item }
      this.clearProductImages()
      this.productImagePreviews = imageUrls(item).map((url, index) => ({
        url,
        name: `当前图片 ${index + 1}`,
        size: 0,
        existing: true
      }))
      await this.navigate('sell')
    },
    resetProductForm() {
      this.editingProductId = null
      this.productForm = this.blankProductForm()
      this.clearProductImages()
    },
    async offShelf(id) {
      const result = await this.attempt(() => api.offShelfProduct(id), '商品已下架')
      if (!result.ok) return
      await this.loadMyProducts()
    },
    async deleteProduct(id) {
      const result = await this.attempt(() => api.deleteProduct(id), '商品已删除')
      if (!result.ok) return
      await this.loadMyProducts()
    }
  }
}
