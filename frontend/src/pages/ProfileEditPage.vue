<template>
  <section class="management-page profile-edit-page">
    <section class="panel profile-form-panel">
      <div class="section-head">
        <div>
          <p class="eyebrow">Profile</p>
          <h2>编辑资料</h2>
          <p>单独维护头像、联系方式、宿舍地址和密码，不再挤在个人主页里。</p>
        </div>
        <button class="app-btn-light" @click="$emit('navigate', 'profile')">返回我的</button>
      </div>

      <form class="profile-edit-form" @submit.prevent="$emit('updateProfile')">
        <section class="profile-edit-card">
          <strong>基础信息</strong>
          <div class="auth-form-row">
            <label class="field"><span>昵称</span><input v-model="profileForm.username" placeholder="昵称" required /></label>
            <label class="field"><span>手机号</span><input v-model="profileForm.phone" placeholder="手机号" /></label>
          </div>
          <div class="auth-form-row">
            <label class="field"><span>学院</span><input v-model="profileForm.college" placeholder="学院" /></label>
            <label class="field"><span>宿舍</span><input v-model="profileForm.dormitory" placeholder="宿舍" /></label>
          </div>
          <label class="field"><span>收货地址</span><input v-model="profileForm.address" placeholder="收货地址" /></label>
        </section>

        <section class="profile-edit-card">
          <strong>头像与密码</strong>
          <label class="field"><span>头像</span><input type="file" accept="image/*" @change="$emit('avatarChange', $event)" /></label>
          <div class="auth-form-row">
            <label class="field"><span>旧密码</span><input v-model="profileForm.oldPassword" type="password" placeholder="不修改可留空" /></label>
            <label class="field"><span>新密码</span><input v-model="profileForm.newPassword" type="password" placeholder="不修改可留空" /></label>
          </div>
        </section>

        <div class="sell-submit-bar">
          <button type="button" class="app-btn-light" @click="$emit('navigate', 'profile')">取消</button>
          <button class="primary" type="submit">保存资料</button>
        </div>
      </form>
    </section>
  </section>
</template>

<script setup>
defineProps({
  profileForm: { type: Object, required: true }
})

defineEmits(['navigate', 'avatarChange', 'updateProfile'])
</script>
