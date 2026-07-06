<template>
  <Transition name="page-smooth" mode="out-in">
    <div :key="pageTransitionKey" class="page-transition-frame">
      <AuthPage
        v-if="view === 'auth'"
        :mode="authMode"
        :login-form="loginForm"
        :register-form="registerForm"
        :reset-form="resetForm"
        @set-mode="$emit('setAuthMode', $event)"
        @login="$emit('login')"
        @register="$emit('register')"
        @reset-password="$emit('resetPassword')"
      />

      <MarketPage
        v-if="view === 'home'"
        :filters="filters"
        :categories="categories"
        :hot-products="hotProducts"
        :recommend-products="recommendProducts"
        @navigate="$emit('navigate', $event)"
        @search="$emit('search')"
        @open-product="$emit('openProduct', $event)"
      />

      <ProductsPage
        v-if="view === 'products'"
        :filters="filters"
        :categories="categories"
        :products="products"
        :product-page="productPage"
        @navigate="$emit('navigate', $event)"
        @select-category="$emit('selectCategory', $event)"
        @update-filters="$emit('updateProductFilters', $event)"
        @clear-filters="$emit('clearProductFilters')"
        @change-page="$emit('changePage', $event)"
        @open-product="$emit('openProduct', $event)"
      />

      <CategoriesPage
        v-if="view === 'categories'"
        :categories="categories"
        :products="products"
        :product-page="productPage"
        @navigate="$emit('navigate', $event)"
        @browse-category="$emit('browseCategory', $event)"
        @open-product="$emit('openProduct', $event)"
      />

      <TradeGuidePage v-if="view === 'guide'" @navigate="$emit('navigate', $event)" />

      <CampusServicePage
        v-if="view === 'service'"
        :session-user="sessionUser"
        @navigate="$emit('navigate', $event)"
      />

      <ProductDetailPage
        v-if="view === 'detail'"
        :product="selectedProduct"
        :is-own-product="isOwnProduct"
        :report-form="reportForm"
        :is-report-open="isReportOpen"
        :offer-form="offerForm"
        :is-offer-open="isOfferOpen"
        @navigate="$emit('navigate', $event)"
        @open-product="$emit('openProduct', $event)"
        @open-seller="$emit('openSeller', $event)"
        @open-chat="$emit('openChat')"
        @toggle-favorite="$emit('toggleFavorite')"
        @add-cart="$emit('addCart')"
        @buy="$emit('buy')"
        @open-report="$emit('openReport')"
        @close-report="$emit('closeReport')"
        @submit-report="$emit('submitReport')"
        @open-offer="$emit('openOffer')"
        @close-offer="$emit('closeOffer')"
        @submit-offer="$emit('submitOffer')"
      />

      <SellerPage
        v-if="view === 'seller'"
        :seller-home="sellerHome"
        @navigate="$emit('navigate', $event)"
        @open-product="$emit('openProduct', $event)"
      />

      <SellPage
        v-if="view === 'sell'"
        :product-form="productForm"
        :categories="categories"
        :editing-product-id="editingProductId"
        :image-previews="productImagePreviews"
        @submit="$emit('submitProduct')"
        @reset-form="$emit('resetProductForm')"
        @file-change="$emit('productFileChange', $event)"
        @remove-image="$emit('removeImage', $event)"
        @clear-images="$emit('clearImages')"
      />

      <MyProductsPage
        v-if="view === 'my-products'"
        :my-products="myProducts"
        @navigate="$emit('navigate', $event)"
        @refresh="$emit('loadMyProducts')"
        @edit="$emit('editProduct', $event)"
        @off-shelf="$emit('offShelf', $event)"
        @delete="$emit('deleteProduct', $event)"
      />

      <CartPage
        v-if="view === 'cart'"
        :cart="cart"
        :selected-product-ids="selectedCartProductIds"
        @navigate="$emit('navigate', $event)"
        @load-cart="$emit('loadCart')"
        @update-cart="$emit('updateCart', $event)"
        @remove-cart="$emit('removeCart', $event)"
        @checkout="$emit('checkoutCart')"
        @open-product="$emit('openProduct', $event)"
        @toggle-cart-item="$emit('toggleCartItem', $event)"
        @select-all-cart="$emit('selectAllCart')"
      />

      <FavoritesPage
        v-if="view === 'favorites'"
        :favorites="favorites"
        @navigate="$emit('navigate', $event)"
        @load-favorites="$emit('loadFavorites')"
        @open-product="$emit('openProduct', $event)"
        @remove-favorite="$emit('removeFavorite', $event)"
      />

      <OrdersPage
        v-if="view === 'orders'"
        :orders="orders"
        :order-status="orderStatus"
        :reviewing-order="reviewingOrder"
        :review-form="reviewForm"
        :refunding-order="refundingOrder"
        :refund-form="refundForm"
        @navigate="$emit('navigate', $event)"
        @status-change="$emit('statusChange', $event)"
        @pay="$emit('pay', $event)"
        @cancel="$emit('cancel', $event)"
        @ship="$emit('ship', $event)"
        @confirm="$emit('confirm', $event)"
        @review="$emit('review', $event)"
        @close-review="$emit('closeReview')"
        @submit-review="$emit('submitReview')"
        @open-refund="$emit('openRefund', $event)"
        @close-refund="$emit('closeRefund')"
        @submit-refund="$emit('submitRefund')"
      />

      <OffersPage
        v-if="view === 'offers'"
        :offers="offers"
        :session-user="sessionUser"
        @navigate="$emit('navigate', $event)"
        @load-offers="$emit('loadOffers')"
        @open-product="$emit('openProduct', $event)"
        @accept-offer="$emit('acceptOffer', $event)"
        @reject-offer="$emit('rejectOffer', $event)"
      />

      <RefundsPage
        v-if="view === 'refunds'"
        :refunds="refunds"
        :session-user="sessionUser"
        @navigate="$emit('navigate', $event)"
        @load-refunds="$emit('loadRefunds')"
        @respond-refund="(...args) => $emit('respondRefund', ...args)"
        @cancel-refund="$emit('cancelRefund', $event)"
      />

      <MessagesPage
        v-if="view === 'messages'"
        :conversations="conversations"
        :active-chat="activeChat"
        :session-user="sessionUser"
        :message-draft="messageDraft"
        @load-conversations="$emit('loadConversations')"
        @open-conversation="$emit('openConversation', $event)"
        @update-draft="$emit('updateDraft', $event)"
        @send-message="$emit('sendMessage')"
      />

      <ProfilePage
        v-if="view === 'profile'"
        :session-user="sessionUser"
        :profile-stats="profileStats"
        :recent-history="recentHistory"
        :notifications="notifications"
        :unread-notification-count="unreadNotificationCount"
        @navigate="$emit('navigate', $event)"
        @open-orders="$emit('openOrders', $event)"
        @open-product="$emit('openProduct', $event)"
        @read-notification="$emit('readNotification', $event)"
        @read-all-notifications="$emit('readAllNotifications')"
        @delete-notification="$emit('deleteNotification', $event)"
      />

      <ProfileEditPage
        v-if="view === 'profile-edit'"
        :profile-form="profileForm"
        @navigate="$emit('navigate', $event)"
        @avatar-change="$emit('avatarChange', $event)"
        @update-profile="$emit('updateProfile')"
      />

      <NotificationsPage
        v-if="view === 'notifications'"
        :notifications="notifications"
        :unread-notification-count="unreadNotificationCount"
        :notification-filters="notificationFilters"
        :notification-page="notificationPage"
        @navigate="$emit('navigate', $event)"
        @read-notification="$emit('readNotification', $event)"
        @read-all-notifications="$emit('readAllNotifications')"
        @delete-notification="$emit('deleteNotification', $event)"
        @change-filter="$emit('changeNotificationFilter', $event)"
        @change-page="$emit('changeNotificationPage', $event)"
      />

      <AdminPage
        v-if="view === 'admin'"
        :admin-user="adminUser"
        :admin-login-form="adminLoginForm"
        :admin-tab="adminTab"
        :admin-dashboard="adminDashboard"
        :admin-products="adminProducts"
        :admin-users="adminUsers"
        :admin-orders="adminOrders"
        :admin-reports="adminReports"
        :admin-refunds="adminRefunds"
        @login="$emit('adminLogin')"
        @switch-tab="$emit('switchAdminTab', $event)"
        @load-dashboard="$emit('loadAdminDashboard')"
        @load-products="$emit('loadAdminProducts')"
        @load-users="$emit('loadAdminUsers')"
        @load-orders="$emit('loadAdminOrders')"
        @load-reports="$emit('loadAdminReports')"
        @load-refunds="$emit('loadAdminRefunds')"
        @audit-product="(...args) => $emit('auditProduct', ...args)"
        @toggle-featured="(...args) => $emit('toggleFeatured', ...args)"
        @delete-product="$emit('adminDeleteProduct', $event)"
        @set-user-status="(...args) => $emit('setUserStatus', ...args)"
        @handle-report="(...args) => $emit('handleReport', ...args)"
        @handle-refund="(...args) => $emit('handleRefund', ...args)"
        @logout="$emit('adminLogout')"
      />
    </div>
  </Transition>
</template>

<script setup>
import AdminPage from '../pages/AdminPage.vue'
import AuthPage from '../pages/AuthPage.vue'
import CampusServicePage from '../pages/CampusServicePage.vue'
import CartPage from '../pages/CartPage.vue'
import CategoriesPage from '../pages/CategoriesPage.vue'
import FavoritesPage from '../pages/FavoritesPage.vue'
import MarketPage from '../pages/MarketPage.vue'
import MessagesPage from '../pages/MessagesPage.vue'
import MyProductsPage from '../pages/MyProductsPage.vue'
import NotificationsPage from '../pages/NotificationsPage.vue'
import OffersPage from '../pages/OffersPage.vue'
import OrdersPage from '../pages/OrdersPage.vue'
import ProductDetailPage from '../pages/ProductDetailPage.vue'
import ProductsPage from '../pages/ProductsPage.vue'
import ProfileEditPage from '../pages/ProfileEditPage.vue'
import ProfilePage from '../pages/ProfilePage.vue'
import RefundsPage from '../pages/RefundsPage.vue'
import SellPage from '../pages/SellPage.vue'
import SellerPage from '../pages/SellerPage.vue'
import TradeGuidePage from '../pages/TradeGuidePage.vue'

defineProps({
  view: { type: String, required: true },
  pageTransitionKey: { type: String, required: true },
  authMode: { type: String, required: true },
  loginForm: { type: Object, required: true },
  registerForm: { type: Object, required: true },
  resetForm: { type: Object, required: true },
  filters: { type: Object, required: true },
  categories: { type: Array, required: true },
  products: { type: Array, required: true },
  productPage: { type: Object, required: true },
  heroProducts: { type: Array, required: true },
  hotProducts: { type: Array, required: true },
  recommendProducts: { type: Array, required: true },
  sessionUser: { type: Object, default: null },
  selectedProduct: { type: Object, default: null },
  sellerHome: { type: Object, default: null },
  isOwnProduct: { type: Boolean, default: false },
  reportForm: { type: Object, required: true },
  isReportOpen: { type: Boolean, default: false },
  offerForm: { type: Object, required: true },
  isOfferOpen: { type: Boolean, default: false },
  productForm: { type: Object, required: true },
  myProducts: { type: Array, required: true },
  editingProductId: { type: [Number, String], default: null },
  productImagePreviews: { type: Array, required: true },
  cart: { type: Object, required: true },
  favorites: { type: Array, required: true },
  selectedCartProductIds: { type: Array, default: () => [] },
  orders: { type: Array, required: true },
  orderStatus: { type: [String, Number], default: '' },
  reviewingOrder: { type: Object, default: null },
  reviewForm: { type: Object, required: true },
  offers: { type: Array, required: true },
  refunds: { type: Array, required: true },
  refundingOrder: { type: Object, default: null },
  refundForm: { type: Object, required: true },
  conversations: { type: Array, required: true },
  activeChat: { type: Object, required: true },
  messageDraft: { type: String, required: true },
  profileStats: { type: Object, required: true },
  profileForm: { type: Object, required: true },
  recentHistory: { type: Array, required: true },
  notifications: { type: Array, required: true },
  unreadNotificationCount: { type: Number, default: 0 },
  notificationFilters: { type: Object, required: true },
  notificationPage: { type: Object, required: true },
  adminUser: { type: Object, default: null },
  adminLoginForm: { type: Object, required: true },
  adminTab: { type: String, required: true },
  adminDashboard: { type: Object, required: true },
  adminProducts: { type: Object, required: true },
  adminUsers: { type: Object, required: true },
  adminOrders: { type: Object, required: true },
  adminReports: { type: Object, required: true },
  adminRefunds: { type: Object, required: true }
})

defineEmits([
  'setAuthMode',
  'login',
  'register',
  'resetPassword',
  'navigate',
  'search',
  'selectCategory',
  'updateProductFilters',
  'clearProductFilters',
  'changePage',
  'openProduct',
  'openSeller',
  'browseCategory',
  'openChat',
  'toggleFavorite',
  'addCart',
  'buy',
  'openReport',
  'closeReport',
  'submitReport',
  'openOffer',
  'closeOffer',
  'submitOffer',
  'submitProduct',
  'resetProductForm',
  'productFileChange',
  'removeImage',
  'clearImages',
  'loadMyProducts',
  'editProduct',
  'offShelf',
  'deleteProduct',
  'loadCart',
  'loadFavorites',
  'updateCart',
  'removeCart',
  'checkoutCart',
  'removeFavorite',
  'toggleCartItem',
  'selectAllCart',
  'statusChange',
  'pay',
  'cancel',
  'ship',
  'confirm',
  'review',
  'closeReview',
  'submitReview',
  'loadOffers',
  'acceptOffer',
  'rejectOffer',
  'loadRefunds',
  'openRefund',
  'closeRefund',
  'submitRefund',
  'respondRefund',
  'cancelRefund',
  'loadConversations',
  'openConversation',
  'updateDraft',
  'sendMessage',
  'openOrders',
  'avatarChange',
  'updateProfile',
  'readNotification',
  'readAllNotifications',
  'deleteNotification',
  'changeNotificationFilter',
  'changeNotificationPage',
  'adminLogin',
  'switchAdminTab',
  'loadAdminDashboard',
  'loadAdminProducts',
  'loadAdminUsers',
  'loadAdminOrders',
  'loadAdminReports',
  'loadAdminRefunds',
  'auditProduct',
  'toggleFeatured',
  'adminDeleteProduct',
  'setUserStatus',
  'handleReport',
  'handleRefund',
  'adminLogout'
])
</script>
