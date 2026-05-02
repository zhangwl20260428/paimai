<template>
  <div class="login-container">
    <div class="login-header">
      <div class="logo-icon">
        <van-icon name="auction" size="60" color="#667eea" />
      </div>
      <h1 class="title">藏品拍卖</h1>
      <p class="subtitle">发现珍品，参与竞拍</p>
    </div>

    <div class="login-form">
      <van-form @submit="handleLogin">
        <van-cell-group inset>
          <van-field
            v-model="loginForm.realName"
            name="realName"
            label="真实姓名"
            placeholder="请输入您的真实姓名"
            :rules="[{ required: true, message: '请输入真实姓名' }]"
          />
          <van-field
            v-model="loginForm.phone"
            name="phone"
            label="手机号"
            placeholder="请输入手机号"
            type="tel"
            :rules="[
              { required: true, message: '请输入手机号' },
              { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
            ]"
          />
        </van-cell-group>

        <div style="margin: 24px; margin-top: 40px;">
          <van-button round block type="primary" size="large" native-type="submit" :loading="loading">
            登录
          </van-button>
        </div>
      </van-form>

      <p class="agreement">
        登录即表示同意
        <span class="link">《用户协议》</span>
        和
        <span class="link">《隐私政策》</span>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)

const loginForm = reactive({
  realName: '',
  phone: ''
})

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await userStore.login(loginForm)
    if (res.code === 200) {
      showToast('登录成功')
      router.replace('/home')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8f9ff 0%, #ffffff 100%);
  padding: 60px 0 40px;
}

.login-header {
  text-align: center;
  margin-bottom: 60px;

  .logo-icon {
    width: 100px;
    height: 100px;
    background: rgba(102, 126, 234, 0.1);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
  }

  .title {
    font-size: 28px;
    font-weight: bold;
    color: #333;
    margin-bottom: 8px;
  }

  .subtitle {
    font-size: 14px;
    color: #999;
  }
}

.login-form {
  :deep(.van-cell-group) {
    background: #fff;
    border-radius: 12px;
    margin: 0 20px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  }

  :deep(.van-cell) {
    padding: 16px;
  }

  :deep(.van-field__label) {
    color: #333;
    font-weight: 500;
  }
}

.agreement {
  font-size: 12px;
  color: #999;
  text-align: center;
  margin-top: 32px;
  padding: 0 40px;

  .link {
    color: #667eea;
  }
}
</style>
