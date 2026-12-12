import { ref, onMounted, onUnmounted } from 'vue'

export function useClock(options = {}) {
  const {
    showSeconds = true,
    hour12 = false,
  } = options

  const time = ref('')
  let timer = null

  const update = () => {
    const now = new Date()
    if (showSeconds) {
      time.value = now.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12,
      })
    } else {
      time.value = now.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        hour12,
      })
    }
  }

  onMounted(() => {
    update()
    timer = setInterval(update, 1000)
  })

  onUnmounted(() => {
    if (timer) clearInterval(timer)
  })

  return time
}
