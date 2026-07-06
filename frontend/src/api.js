async function request(path, options = {}) {
  const hasBody = options.body !== undefined && options.body !== null
  const isFormData = hasBody && options.body instanceof FormData
  const response = await fetch(path, {
    credentials: 'include',
    headers: {
      ...(hasBody && !isFormData ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers
    },
    ...options
  })

  const payload = await response.json().catch(() => null)
  if (!response.ok || payload?.success === false) {
    throw new Error(payload?.message || `Request failed: ${response.status}`)
  }
  return payload?.data
}

function query(params = {}) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== null && value !== undefined && value !== '') {
      search.set(key, value)
    }
  })
  const text = search.toString()
  return text ? `?${text}` : ''
}

function json(method, body) {
  return {
    method,
    body: JSON.stringify(body)
  }
}

export const api = {
  session: () => request('/api/auth/session'),
  login: (form) => request('/api/auth/login', json('POST', form)),
  register: (form) => request('/api/auth/register', json('POST', form)),
  resetPassword: (form) => request('/api/auth/reset-password', json('POST', form)),
  logout: () => request('/api/auth/logout', { method: 'POST' }),

  profile: () => request('/api/profile'),
  updateProfile: (formData) => request('/api/profile', { method: 'POST', body: formData }),

  products: (params) => request(`/api/products${query(params)}`),
  featuredProducts: () => request('/api/products/featured'),
  categories: () => request('/api/products/categories'),
  productDetail: (id) => request(`/api/products/${id}`),
  sellerHome: (id) => request(`/api/sellers/${id}`),
  myProducts: () => request('/api/products/mine'),
  createProduct: (formData) => request('/api/products', { method: 'POST', body: formData }),
  updateProduct: (id, formData) => request(`/api/products/${id}`, { method: 'POST', body: formData }),
  offShelfProduct: (id) => request(`/api/products/${id}/off-shelf`, { method: 'POST' }),
  deleteProduct: (id) => request(`/api/products/${id}`, { method: 'DELETE' }),

  favorites: () => request('/api/favorites'),
  addFavorite: (productId) => request('/api/favorites', json('POST', { productId })),
  toggleFavorite: (productId) => request('/api/favorites/toggle', json('POST', { productId })),
  checkFavorite: (productId) => request(`/api/favorites/${productId}/check`),
  removeFavorite: (productId) => request(`/api/favorites/${productId}`, { method: 'DELETE' }),

  cart: () => request('/api/cart'),
  addCart: (productId, quantity = 1) => request('/api/cart', json('POST', { productId, quantity })),
  updateCart: (productId, quantity) => request(`/api/cart/${productId}`, json('POST', { quantity })),
  removeCart: (productId) => request(`/api/cart/${productId}`, { method: 'DELETE' }),
  checkoutCart: (productIds) => request('/api/cart/checkout', json('POST', { productIds })),

  orders: (params = {}) => request(`/api/orders${query(params)}`),
  createOrder: (productId) => request('/api/orders', json('POST', { productId })),
  payOrder: (orderId, payMethod) => request(`/api/orders/${orderId}/pay`, json('POST', { payMethod })),
  shipOrder: (orderId) => request(`/api/orders/${orderId}/ship`, { method: 'POST' }),
  cancelOrder: (orderId) => request(`/api/orders/${orderId}/cancel`, { method: 'POST' }),
  confirmOrder: (orderId) => request(`/api/orders/${orderId}/confirm`, { method: 'POST' }),

  createReview: (form) => request('/api/reviews', json('POST', form)),

  offers: () => request('/api/offers/mine'),
  createOffer: (form) => request('/api/offers', json('POST', form)),
  acceptOffer: (id, reply = '') => request(`/api/offers/${id}/accept`, json('POST', { reply })),
  rejectOffer: (id, reply = '') => request(`/api/offers/${id}/reject`, json('POST', { reply })),

  refunds: () => request('/api/refunds/mine'),
  createRefund: (form) => request('/api/refunds', json('POST', form)),
  respondRefund: (id, form) => request(`/api/refunds/${id}/respond`, json('POST', form)),
  cancelRefund: (id) => request(`/api/refunds/${id}/cancel`, { method: 'POST' }),

  unreadCount: () => request('/api/messages/unread-count'),
  conversations: () => request('/api/messages/conversations'),
  chat: (otherUserId, productId) => request(`/api/messages/chat/${otherUserId}${query({ productId })}`),
  sendMessage: (form) => request('/api/messages', json('POST', form)),

  browseHistory: () => request('/api/browse-history'),
  notifications: (params = {}) => request(`/api/notifications${query(params)}`),
  readNotification: (id) => request(`/api/notifications/${id}/read`, { method: 'POST' }),
  readAllNotifications: () => request('/api/notifications/read-all', { method: 'POST' }),
  deleteNotification: (id) => request(`/api/notifications/${id}`, { method: 'DELETE' }),
  createReport: (form) => request('/api/reports', json('POST', form)),

  adminSession: () => request('/api/admin/auth/session'),
  adminLogin: (form) => request('/api/admin/auth/login', json('POST', form)),
  adminLogout: () => request('/api/admin/auth/logout', { method: 'POST' }),
  adminDashboard: () => request('/api/admin/dashboard'),
  adminUsers: (params) => request(`/api/admin/users${query(params)}`),
  adminUpdateUserStatus: (userId, status) => request(`/api/admin/users/${userId}/status`, json('POST', { status })),
  adminProducts: (params) => request(`/api/admin/products${query(params)}`),
  adminAuditProduct: (productId, status) => request(`/api/admin/products/${productId}/audit`, json('POST', { status })),
  adminUpdateProductFeatured: (productId, form) => request(`/api/admin/products/${productId}/featured`, json('POST', form)),
  adminDeleteProduct: (productId) => request(`/api/admin/products/${productId}`, { method: 'DELETE' }),
  adminOrders: (params) => request(`/api/admin/orders${query(params)}`),
  adminReports: (params) => request(`/api/admin/reports${query(params)}`),
  adminHandleReport: (reportId, status, handleNote) => request(`/api/admin/reports/${reportId}/handle`, json('POST', { status, handleNote })),
  adminRefunds: (params) => request(`/api/admin/refunds${query(params)}`),
  adminHandleRefund: (refundId, status, handleNote) => request(`/api/admin/refunds/${refundId}/handle`, json('POST', { status, handleNote }))
}
