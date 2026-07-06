<template>
  <section v-if="!adminUser" class="admin-login-page">
    <section class="admin-login-hero">
      <span class="hero-badge">Admin Console</span>
      <h1>长沙民政二手后台</h1>
      <p>集中处理商品审核、用户状态、订单数据和平台运营概览，让前台交易流程更完整。</p>
      <div class="admin-login-stats">
        <div><strong>审核</strong><span>发布后先审核</span></div>
        <div><strong>用户</strong><span>冻结或启用账号</span></div>
        <div><strong>订单</strong><span>查看交易流转</span></div>
      </div>
    </section>
    <section class="admin-login-card">
      <div class="section-head"><div><p class="eyebrow">Login</p><h2>管理员登录</h2></div></div>
      <form class="form-grid" @submit.prevent="$emit('login')">
        <input v-model="adminLoginForm.username" placeholder="管理员账号" required />
        <input v-model="adminLoginForm.password" type="password" placeholder="密码" required />
        <button class="primary" type="submit">进入后台</button>
      </form>
      <div class="admin-login-note"><strong>演示账号</strong><span>admin / 123456</span></div>
    </section>
  </section>

  <section v-else class="admin-layout">
    <aside class="panel">
      <div class="section-head">
        <div><p class="eyebrow">Admin</p><h2>{{ adminUser.nickname || adminUser.username }}</h2></div>
        <button class="admin-exit-btn" @click="$emit('logout')">退出</button>
      </div>
      <div class="side-nav">
        <button :class="{ active: adminTab === 'dashboard' }" @click="$emit('switchTab', 'dashboard')">仪表盘</button>
        <button :class="{ active: adminTab === 'products' }" @click="$emit('switchTab', 'products')">商品运营</button>
        <button :class="{ active: adminTab === 'users' }" @click="$emit('switchTab', 'users')">用户管理</button>
        <button :class="{ active: adminTab === 'orders' }" @click="$emit('switchTab', 'orders')">订单管理</button>
        <button :class="{ active: adminTab === 'reports' }" @click="$emit('switchTab', 'reports')">举报处理</button>
        <button :class="{ active: adminTab === 'refunds' }" @click="$emit('switchTab', 'refunds')">退款纠纷</button>
      </div>
    </aside>
    <section class="panel">
      <template v-if="adminTab === 'dashboard'">
        <div class="section-head"><div><p class="eyebrow">Dashboard</p><h2>平台概览</h2></div><button @click="$emit('loadDashboard')">刷新</button></div>
        <div class="admin-kpi-grid">
          <div><strong>{{ adminDashboard.userCount || 0 }}</strong><span>用户</span></div>
          <div><strong>{{ adminDashboard.todayNewUsers || 0 }}</strong><span>今日新增</span></div>
          <div><strong>{{ adminDashboard.productCount || 0 }}</strong><span>商品</span></div>
          <div><strong>{{ adminDashboard.pendingProducts || 0 }}</strong><span>待审核</span></div>
          <div><strong>{{ adminDashboard.pendingReports || 0 }}</strong><span>待处理举报</span></div>
          <div><strong>{{ adminDashboard.pendingRefunds || 0 }}</strong><span>待处理纠纷</span></div>
          <div><strong>{{ adminDashboard.orderCount || 0 }}</strong><span>订单</span></div>
          <div><strong>{{ adminDashboard.todayOrders || 0 }}</strong><span>今日订单</span></div>
          <div><strong>￥{{ money(adminDashboard.totalAmount) }}</strong><span>成交额</span></div>
        </div>
        <section class="admin-card">
          <div class="section-head"><div><p class="eyebrow">Categories</p><h2>分类商品数量</h2></div></div>
          <div class="category-stat-grid">
            <div v-for="stat in adminDashboard.categoryStats || []" :key="stat.name">
              <span>{{ stat.name }}</span>
              <strong>{{ stat.count }}</strong>
            </div>
          </div>
        </section>
      </template>

      <template v-if="adminTab === 'products'">
        <div class="section-head"><div><p class="eyebrow">Products</p><h2>商品运营</h2><p>审核商品，并设置首页热门和推荐展示。</p></div><button @click="$emit('loadProducts')">刷新</button></div>
        <table v-if="adminProducts.records?.length" class="data-table">
          <thead><tr><th>商品</th><th>卖家</th><th>价格</th><th>状态</th><th>首页展示</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in adminProducts.records" :key="item.id">
              <td>{{ item.title }}</td><td>{{ item.sellerName || '-' }}</td><td>￥{{ money(item.price) }}</td><td>{{ productStatus(item.status) }}</td>
              <td>
                <div class="featured-toggle-group">
                  <button :class="{ active: item.hotFlag }" @click="$emit('toggleFeatured', item, 'hot')">热门</button>
                  <button :class="{ active: item.recommendFlag }" @click="$emit('toggleFeatured', item, 'recommend')">推荐</button>
                </div>
              </td>
              <td class="table-actions">
                <button @click="$emit('auditProduct', item.id, 1)">通过</button>
                <button @click="$emit('auditProduct', item.id, 3)">拒绝</button>
                <button @click="$emit('deleteProduct', item.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <EmptyState v-else compact title="暂无商品数据" description="用户发布商品后，会在这里进行审核。" />
      </template>

      <template v-if="adminTab === 'users'">
        <div class="section-head"><div><p class="eyebrow">Users</p><h2>用户管理</h2></div><button @click="$emit('loadUsers')">刷新</button></div>
        <table v-if="adminUsers.records?.length" class="data-table">
          <thead><tr><th>学号</th><th>昵称</th><th>学院</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in adminUsers.records" :key="item.id">
              <td>{{ item.studentId }}</td><td>{{ item.username }}</td><td>{{ item.college || '-' }}</td><td>{{ item.status === 1 ? '正常' : '冻结' }}</td>
              <td class="table-actions"><button @click="$emit('setUserStatus', item.id, item.status === 1 ? 0 : 1)">{{ item.status === 1 ? '冻结' : '启用' }}</button></td>
            </tr>
          </tbody>
        </table>
        <EmptyState v-else compact title="暂无用户数据" description="学生注册后会显示在这里。" />
      </template>

      <template v-if="adminTab === 'orders'">
        <div class="section-head"><div><p class="eyebrow">Orders</p><h2>订单管理</h2></div><button @click="$emit('loadOrders')">刷新</button></div>
        <table v-if="adminOrders.records?.length" class="data-table">
          <thead><tr><th>订单</th><th>商品</th><th>买家</th><th>卖家</th><th>金额</th><th>状态</th></tr></thead>
          <tbody>
            <tr v-for="item in adminOrders.records" :key="item.id">
              <td>{{ item.orderSn }}</td><td>{{ item.productTitle }}</td><td>{{ item.buyerName }}</td><td>{{ item.sellerName }}</td><td>￥{{ money(item.amount) }}</td><td>{{ orderStatusText(item.status) }}</td>
            </tr>
          </tbody>
        </table>
        <EmptyState v-else compact title="暂无订单数据" description="用户下单后会显示交易流转。" />
      </template>

      <template v-if="adminTab === 'reports'">
        <div class="section-head"><div><p class="eyebrow">Reports</p><h2>举报处理</h2></div><button @click="$emit('loadReports')">刷新</button></div>
        <table v-if="adminReports.records?.length" class="data-table">
          <thead><tr><th>商品</th><th>举报人</th><th>原因</th><th>说明</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in adminReports.records" :key="item.id">
              <td>{{ item.targetTitle || `商品 #${item.targetId}` }}</td>
              <td>{{ item.reporterName || '-' }}</td>
              <td>{{ item.reason }}</td>
              <td>{{ item.detail || '-' }}</td>
              <td>{{ reportStatusText(item.status) }}</td>
              <td class="table-actions">
                <button v-if="item.status === 0" @click="$emit('handleReport', item.id, 1)">处理</button>
                <button v-if="item.status === 0" @click="$emit('handleReport', item.id, 2)">驳回</button>
                <span v-if="item.status !== 0">{{ item.handleNote || '已完成' }}</span>
              </td>
            </tr>
          </tbody>
        </table>
        <EmptyState v-else compact title="暂无举报记录" description="用户举报商品后会在这里处理。" />
      </template>

      <template v-if="adminTab === 'refunds'">
        <div class="section-head"><div><p class="eyebrow">Refunds</p><h2>退款纠纷</h2></div><button @click="$emit('loadRefunds')">刷新</button></div>
        <table v-if="adminRefunds.records?.length" class="data-table">
          <thead><tr><th>商品</th><th>申请人</th><th>类型</th><th>原因</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in adminRefunds.records" :key="item.id">
              <td>{{ item.productTitle || `商品 #${item.productId}` }}</td>
              <td>{{ item.applicantName || '-' }}</td>
              <td>{{ item.type === 'dispute' ? '纠纷' : '退款' }}</td>
              <td>{{ item.reason }}</td>
              <td>{{ refundStatusText(item.status) }}</td>
              <td class="table-actions">
                <button v-if="item.status === 0" @click="$emit('handleRefund', item.id, 1)">同意</button>
                <button v-if="item.status === 0" @click="$emit('handleRefund', item.id, 2)">拒绝</button>
                <button v-if="item.status === 0" @click="$emit('handleRefund', item.id, 3)">平台处理</button>
                <span v-if="item.status !== 0">{{ item.handleNote || '已完成' }}</span>
              </td>
            </tr>
          </tbody>
        </table>
        <EmptyState v-else compact title="暂无退款纠纷" description="买卖双方发起退款或纠纷后会在这里处理。" />
      </template>
    </section>
  </section>
</template>

<script setup>
import EmptyState from '../components/EmptyState.vue'
import { money, orderStatusText, productStatus, reportStatusText } from '../utils/display'

defineProps({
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
  'login',
  'switchTab',
  'loadDashboard',
  'loadProducts',
  'loadUsers',
  'loadOrders',
  'loadReports',
  'loadRefunds',
  'auditProduct',
  'toggleFeatured',
  'deleteProduct',
  'setUserStatus',
  'handleReport',
  'handleRefund',
  'logout'
])

function refundStatusText(status) {
  return { 0: '待处理', 1: '已同意', 2: '已拒绝', 3: '平台已处理', 4: '已取消' }[status] || '未知'
}
</script>
