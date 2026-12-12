<template>
  <div />
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

onMounted(() => {
  const target = route.params.pathMatch || '/home'
  const path = Array.isArray(target) ? '/' + target.join('/') : '/' + target
  router.replace(path)
})
</script>
