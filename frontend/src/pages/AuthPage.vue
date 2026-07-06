<template>
  <section class="auth-layout">
    <section class="auth-hero-panel">
      <span class="auth-brand-mark">民</span>
      <p class="eyebrow">Campus Trade</p>
      <h1>登录后继续校园二手交易</h1>
      <p class="auth-hero-copy">发布闲置、收藏商品、购物车结算、站内私信、订单评价和系统通知都集中在一个账号里。</p>

      <div class="auth-feature-grid">
        <div><strong>先聊再买</strong><span>商品详情直接私信卖家，确认成色和面交时间。</span></div>
        <div><strong>订单闭环</strong><span>付款、发货、确认收货、评价都有明确状态。</span></div>
        <div><strong>平台治理</strong><span>商品审核、举报处理、通知提醒保障演示完整度。</span></div>
      </div>

      <div class="auth-demo-box">
        <strong>演示账号</strong>
        <span>学生：20260001 / 123456</span>
        <span>学生：20260002 / 123456</span>
        <span>后台：admin / 123456</span>
      </div>
    </section>

    <section class="auth-card panel">
      <div class="auth-card-head">
        <div>
          <p class="eyebrow">Account</p>
          <h2>{{ mode === 'login' ? '登录' : mode === 'register' ? '注册' : '重置密码' }}</h2>
          <small>{{ modeHint }}</small>
        </div>
        <div class="segmented">
          <button :class="{ active: mode === 'login' }" @click="$emit('setMode', 'login')">登录</button>
          <button :class="{ active: mode === 'register' }" @click="$emit('setMode', 'register')">注册</button>
          <button :class="{ active: mode === 'reset' }" @click="$emit('setMode', 'reset')">找回</button>
        </div>
      </div>

      <form v-if="mode === 'login'" class="form-grid auth-form" @submit.prevent="$emit('login')">
        <label class="field">
          <span>学号</span>
          <input v-model="loginForm.studentId" autocomplete="username" placeholder="请输入学号" required />
        </label>
        <label class="field">
          <span>密码</span>
          <input v-model="loginForm.password" autocomplete="current-password" type="password" placeholder="请输入密码" required />
        </label>
        <button class="primary auth-submit" type="submit">登录并进入平台</button>
        <button class="auth-text-btn" type="button" @click="$emit('setMode', 'reset')">忘记密码？去找回</button>
      </form>

      <form v-else-if="mode === 'register'" class="form-grid auth-form" @submit.prevent="$emit('register')">
        <div class="auth-form-row">
          <label class="field"><span>学号</span><input v-model="registerForm.studentId" autocomplete="username" placeholder="2026****" required /></label>
          <label class="field"><span>昵称</span><input v-model="registerForm.username" placeholder="例如：小民" required /></label>
        </div>
        <label class="field"><span>密码</span><input v-model="registerForm.password" autocomplete="new-password" type="password" placeholder="至少 6 位" required /></label>
        <div class="auth-form-row">
          <label class="field"><span>手机号</span><input v-model="registerForm.phone" placeholder="用于找回密码" /></label>
          <label class="field"><span>学院</span><input v-model="registerForm.college" placeholder="例如：软件学院" /></label>
        </div>
        <label class="field"><span>宿舍</span><input v-model="registerForm.dormitory" placeholder="例如：南区 3 栋" /></label>
        <button class="primary auth-submit" type="submit">注册并登录</button>
      </form>

      <form v-else class="form-grid auth-form" @submit.prevent="$emit('resetPassword')">
        <label class="field"><span>学号</span><input v-model="resetForm.studentId" autocomplete="username" placeholder="请输入学号" required /></label>
        <label class="field"><span>注册手机号</span><input v-model="resetForm.phone" placeholder="需要和注册时一致" required /></label>
        <label class="field"><span>新密码</span><input v-model="resetForm.newPassword" autocomplete="new-password" type="password" placeholder="至少 6 位" required /></label>
        <button class="primary auth-submit" type="submit">重置密码</button>
      </form>
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  mode: { type: String, required: true },
  loginForm: { type: Object, required: true },
  registerForm: { type: Object, required: true },
  resetForm: { type: Object, required: true }
})

defineEmits(['setMode', 'login', 'register', 'resetPassword'])

const modeHint = computed(() => {
  if (props.mode === 'login') return '使用学号登录，进入商品、消息、订单和个人中心。'
  if (props.mode === 'register') return '填写基础信息后自动登录，后续可在个人中心完善资料。'
  return '用学号和注册手机号校验后设置新密码。'
})
</script>
