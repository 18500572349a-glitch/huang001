<template>
  <section class="empty-state" :class="{ 'compact-empty': compact }">
    <p>{{ title }}</p>
    <small v-if="description">{{ description }}</small>
    <button v-if="actionLabel" class="app-btn-primary" @click="$emit('action')">{{ actionLabel }}</button>
  </section>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
  actionLabel: { type: String, default: '' },
  compact: { type: Boolean, default: false }
})

defineEmits(['action'])
</script>
