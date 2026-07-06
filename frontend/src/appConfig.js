export const routes = {
  '/': 'home',
  '/home': 'home',
  '/market': 'products',
  '/products': 'products',
  '/categories': 'categories',
  '/guide': 'guide',
  '/help': 'guide',
  '/safety': 'guide',
  '/service': 'service',
  '/services': 'service',
  '/auth': 'auth',
  '/login': 'auth',
  '/register': 'auth',
  '/forgot-password': 'auth',
  '/sell': 'sell',
  '/publish': 'sell',
  '/my-products': 'my-products',
  '/user/products': 'my-products',
  '/cart': 'cart',
  '/favorites': 'favorites',
  '/orders': 'orders',
  '/offers': 'offers',
  '/refunds': 'refunds',
  '/messages': 'messages',
  '/notifications': 'notifications',
  '/profile': 'profile',
  '/profile/edit': 'profile-edit',
  '/user/profile': 'profile',
  '/admin/login': 'admin',
  '/admin': 'admin'
}

export const navItems = [
  { view: 'home', label: '首页' },
  { view: 'products', label: '全部商品' },
  { view: 'sell', label: '发布闲置' },
  { view: 'cart', label: '购物车' },
  { view: 'orders', label: '订单' },
  { view: 'offers', label: '议价' },
  { view: 'messages', label: '消息' },
  { view: 'profile', label: '我的' },
  { view: 'admin', label: '后台' }
]

export const quickItems = [
  { view: 'categories', label: '分类专区' },
  { view: 'guide', label: '交易指南' },
  { view: 'service', label: '校园服务' },
  { view: 'sell', label: '快速发布' },
  { view: 'my-products', label: '我的发布' },
  { view: 'favorites', label: '我的收藏' },
  { view: 'refunds', label: '退款售后' },
  { view: 'notifications', label: '通知中心' }
]

export const viewPaths = {
  home: '/',
  products: '/products',
  categories: '/categories',
  guide: '/guide',
  service: '/service',
  auth: '/auth',
  sell: '/sell',
  'my-products': '/my-products',
  cart: '/cart',
  favorites: '/favorites',
  orders: '/orders',
  offers: '/offers',
  refunds: '/refunds',
  messages: '/messages',
  notifications: '/notifications',
  profile: '/profile',
  'profile-edit': '/profile/edit',
  admin: '/admin'
}

export function resolveRoute(pathname) {
  if (pathname.startsWith('/detail/')) {
    return { view: 'detail', productId: Number(pathname.replace('/detail/', '')) || null }
  }
  if (pathname.startsWith('/seller/')) {
    return { view: 'seller', sellerId: Number(pathname.replace('/seller/', '')) || null, productId: null }
  }
  return { view: routes[pathname] || 'home', productId: null }
}
