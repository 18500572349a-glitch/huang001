<template>
  <section class="service-page">
    <section class="page-intro service-intro">
      <div>
        <p class="eyebrow">Campus Service</p>
        <h1>校园服务</h1>
        <p>把交易地点、常用工具和平台公告集中到一个页面，适合作为二手平台的服务台。</p>
      </div>
      <div class="mini-action-row">
        <button @click="$emit('navigate', sessionUser ? 'messages' : 'auth')">联系卖家</button>
        <button @click="$emit('navigate', 'favorites')">我的收藏</button>
        <button @click="$emit('navigate', 'cart')">购物车</button>
        <button @click="$emit('navigate', 'profile')">个人中心</button>
      </div>
    </section>

    <section class="service-grid">
      <article class="service-panel wide">
        <div class="section-head">
          <div>
            <p class="eyebrow">Pickup Spots</p>
            <h2>推荐面交地点</h2>
            <p>适合校内当面验货，减少陌生地点交易风险。</p>
          </div>
          <button @click="$emit('navigate', 'guide')">安全说明</button>
        </div>
        <div class="spot-grid">
          <button v-for="spot in spots" :key="spot.name" type="button">
            <strong>{{ spot.name }}</strong>
            <span>{{ spot.time }}</span>
            <small>{{ spot.note }}</small>
          </button>
        </div>
      </article>

      <article class="service-panel">
        <div class="section-head">
          <div>
            <p class="eyebrow">Tools</p>
            <h2>快捷工具</h2>
          </div>
        </div>
        <div class="tool-button-grid">
          <button v-for="tool in tools" :key="tool.label" @click="$emit('navigate', tool.view)">
            <strong>{{ tool.label }}</strong>
            <span>{{ tool.desc }}</span>
          </button>
        </div>
      </article>

      <article class="service-panel">
        <div class="section-head">
          <div>
            <p class="eyebrow">Notice</p>
            <h2>平台公告</h2>
          </div>
        </div>
        <div class="notice-list">
          <div v-for="item in notices" :key="item.title">
            <strong>{{ item.title }}</strong>
            <span>{{ item.text }}</span>
          </div>
        </div>
      </article>
    </section>
  </section>
</template>

<script setup>
defineProps({
  sessionUser: { type: Object, default: null }
})

defineEmits(['navigate'])

const spots = [
  { name: '南校区图书馆门口', time: '09:00 - 21:00', note: '人流稳定，适合教材、数码验货。' },
  { name: '东校区教学楼大厅', time: '10:00 - 18:30', note: '课间方便交接，适合小件物品。' },
  { name: '北校区快递站', time: '11:00 - 20:00', note: '适合大件或需要包装的商品。' },
  { name: '学生活动中心', time: '12:00 - 22:00', note: '晚间更适合约定面交。' }
]

const tools = [
  { label: '发布闲置', desc: '上传图片并提交审核', view: 'sell' },
  { label: '我的订单', desc: '查看交易状态', view: 'orders' },
  { label: '消息会话', desc: '沟通商品细节', view: 'messages' },
  { label: '我的收藏', desc: '回看收藏商品', view: 'favorites' },
  { label: '分类专区', desc: '按场景找商品', view: 'categories' }
]

const notices = [
  { title: '多图发布已支持', text: '商品最多可上传 5 张图片，详情页会显示缩略图。' },
  { title: '管理员审核流程', text: '发布后先进入待审核，通过后才会公开展示。' },
  { title: '演示支付说明', text: '当前支付和收货是毕业设计流程模拟。' }
]
</script>
