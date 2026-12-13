<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <div class="brand-logo">ERP</div>
        <h1>ERP 管理系统</h1>
        <p>毕业设计 · Spring Boot + Vue 3</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-button" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-links">
        <span>还没有账号？</span>
        <el-link type="primary" @click="router.push('/register')">注册申请</el-link>
      </div>

      <div class="demo-tip">
        <div>演示账号：</div>
        <div>管理员：admin / admin123</div>
        <div>普通员工：sales_li / 123456</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { addDynamicRoutes } from '@/router/dynamic'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login({ username: form.username, password: form.password })
    await userStore.loadUser()
    addDynamicRoutes(router, userStore.menus)
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/home'
    router.replace(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 15% 20%, rgba(108, 92, 231, 0.35), transparent 40%),
    radial-gradient(circle at 85% 80%, rgba(0, 206, 201, 0.25), transparent 40%),
    linear-gradient(135deg, #0f1020 0%, #1b1c36 50%, #15162c 100%);
  padding: 24px;
}

.login-card {
  width: 420px;
  max-width: 100%;
  padding: 40px 36px 28px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.35);
}

.login-brand {
  text-align: center;
  margin-bottom: 28px;
}
.brand-logo {
  width: 56px;
  height: 56px;
  margin: 0 auto 14px;
  border-radius: 16px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  font-weight: 800;
  font-size: 18px;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 24px rgba(108, 92, 231, 0.35);
}
.login-brand h1 {
  margin: 0;
  font-size: 24px;
  color: #1e1b4b;
}
.login-brand p {
  margin: 8px 0 0;
  color: #8c8aa7;
  font-size: 13px;
}

.login-button {
  width: 100%;
  height: 44px;
  font-weight: 600;
  letter-spacing: 4px;
}

.login-links {
  display: flex;
  justify-content: center;
  gap: 6px;
  font-size: 13px;
  color: #8c8aa7;
}

.demo-tip {
  margin-top: 22px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f5f3ff;
  color: #6b6886;
  font-size: 12px;
  line-height: 1.8;
}
</style>
