<template>
  <section class="guide-page">
    <section class="page-intro guide-intro">
      <div>
        <p class="eyebrow">Trade Guide</p>
        <h1>交易指南</h1>
        <p>把发布、沟通、下单、收货几个步骤拆开说明，页面不再只靠商品列表承载全部内容。</p>
      </div>
      <div class="mini-action-row">
        <button @click="$emit('navigate', 'sell')">去发布</button>
        <button @click="$emit('navigate', 'orders')">看订单</button>
        <button @click="$emit('navigate', 'messages')">打开消息</button>
        <button @click="$emit('navigate', 'products')">回到商品</button>
      </div>
    </section>

    <section class="guide-flow-grid">
      <article v-for="step in steps" :key="step.title" class="guide-step-card">
        <span>{{ step.index }}</span>
        <h2>{{ step.title }}</h2>
        <p>{{ step.text }}</p>
        <button @click="$emit('navigate', step.view)">{{ step.action }}</button>
      </article>
    </section>

    <section class="guide-content-grid">
      <article class="guide-panel">
        <div class="section-head">
          <div>
            <p class="eyebrow">Checklist</p>
            <h2>安全检查</h2>
          </div>
        </div>
        <div class="check-list">
          <label v-for="item in checklist" :key="item">
            <input type="checkbox" />
            <span>{{ item }}</span>
          </label>
        </div>
      </article>

      <article class="guide-panel">
        <div class="section-head">
          <div>
            <p class="eyebrow">FAQ</p>
            <h2>常见问题</h2>
          </div>
        </div>
        <div class="faq-list">
          <details v-for="item in faqs" :key="item.question">
            <summary>{{ item.question }}</summary>
            <p>{{ item.answer }}</p>
          </details>
        </div>
      </article>
    </section>
  </section>
</template>

<script setup>
defineEmits(['navigate'])

const steps = [
  { index: '01', title: '发布审核', text: '商品先提交图片、价格、地点和描述，管理员审核后展示给其他同学。', view: 'sell', action: '发布商品' },
  { index: '02', title: '站内沟通', text: '买家通过消息确认成色、配件、交易地点和时间，减少线下沟通成本。', view: 'messages', action: '查看消息' },
  { index: '03', title: '加入购物车', text: '不确定是否马上购买时，可以先收藏或加入购物车，之后统一处理。', view: 'cart', action: '打开购物车' },
  { index: '04', title: '订单流转', text: '下单后按待付款、待发货、待收货、已完成状态推进，流程更清楚。', view: 'orders', action: '查看订单' }
]

const checklist = [
  '确认商品图片和描述一致',
  '优先选择校园公共区域面交',
  '验货后再付款，不提前转账',
  '贵重数码商品确认序列号和配件',
  '保留站内聊天记录和订单记录'
]

const faqs = [
  { question: '发布后为什么看不到商品？', answer: '商品默认进入待审核状态，管理员通过后才会出现在前台商品列表。' },
  { question: '可以不走订单直接线下交易吗？', answer: '演示系统允许沟通，但建议通过订单流程留痕，便于毕业设计功能展示。' },
  { question: '商品图片能传几张？', answer: '现在支持最多 5 张图片，详情页会展示主图和缩略图。' },
  { question: '如何处理卖家没有回复？', answer: '可以先收藏商品，再通过消息页查看是否已有会话；长时间无回复建议换同类商品。' }
]
</script>
