import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useTabStore = defineStore('tab', () => {
  const tabList = ref([{ path: '/home', title: '首页' }])
  const activeTab = ref('')

  const tabs = computed(() => tabList.value)

  function addTab(path, title) {
    const hasTab = tabList.value.some((item) => item.path === path)
    if (!hasTab) {
      tabList.value.push({ path, title })
    }
  }

  function removeTab(path) {
    tabList.value = tabList.value.filter((item) => item.path !== path)
  }

  function setActiveTab(path) {
    activeTab.value = path
  }

  function closeOtherTabs(path) {
    tabList.value = tabList.value.filter(
      (item) => item.path === path || item.path === '/home',
    )
  }

  function closeAllTabs() {
    tabList.value = tabList.value.filter((item) => item.path === '/home')
  }

  return {
    tabList,
    activeTab,
    tabs,
    addTab,
    removeTab,
    setActiveTab,
    closeOtherTabs,
    closeAllTabs,
  }
})
