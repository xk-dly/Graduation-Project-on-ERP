<template>
  <div class="page-container">
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="userId" label="用户ID" width="80" align="center" />
      <el-table-column prop="action" label="操作" min-width="160" />
      <el-table-column prop="module" label="模块" width="120" />
      <el-table-column prop="ipAddress" label="IP地址" width="140" />
      <el-table-column prop="createdAt" label="操作时间" min-width="155" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUserLogList } from '@/api/userLog'
const list = ref([])
const loading = ref(false)
const fetchList = async () => { loading.value = true; try { list.value = await getUserLogList() } finally { loading.value = false } }
onMounted(fetchList)
</script>
