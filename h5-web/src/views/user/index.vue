<template>
  <div class="user-container">
    <div class="user-header">
      <div class="user-info">
        <van-avatar size="60">
          {{ userInfo?.realName ? userInfo.realName.charAt(0) : '用' }}
        </van-avatar>
        <div class="user-text">
          <h3 class="user-name">{{ userInfo?.realName || '用户' }}</h3>
          <p class="user-phone">{{ maskPhone(userInfo?.phone) }}</p>
        </div>
      </div>
    </div>

    <div class="user-orders">
      <div class="section-header" @click="$router.push('/order/list')">
        <span class="title">我的订单</span>
        <van-icon name="arrow" />
      </div>
      <div class="order-tabs">
        <div class="tab-item" @click="$router.push('/order/list?status=1')">
          <van-icon name="pending-payment" size="24" />
          <span>待付款</span>
        </div>
        <div class="tab-item" @click="$router.push('/order/list?status=2')">
          <van-icon name="pending-deliver" size="24" />
          <span>待发货</span>
        </div>
        <div class="tab-item" @click="$router.push('/order/list?status=3')">
          <van-icon name="pending-receive" size="24" />
          <span>待收货</span>
        </div>
        <div class="tab-item" @click="$router.push('/order/list?status=4')">
          <van-icon name="completed" size="24" />
          <span>已完成</span>
        </div>
      </div>
    </div>

    <div class="user-menu">
      <van-cell-group inset>
        <van-cell
          title="我的订单"
          is-link
          @click="$router.push('/order/list')"
        >
          <template #icon>
            <van-icon name="orders-o" size="20" color="#667eea" />
          </template>
        </van-cell>
        <van-cell
          title="我的出价"
          is-link
          @click="showToast('功能开发中')"
        >
          <template #icon>
            <van-icon name="gavel" size="20" color="#667eea" />
          </template>
        </van-cell>
        <van-cell
          title="联系客服"
          is-link
          @click="showToast('客服电话：400-123-4567')"
        >
          <template #icon>
            <van-icon name="service-o" size="20" color="#667eea" />
          </template>
        </van-cell>
        <van-cell
          title="关于我们"
          is-link
          @click="showToast('藏品拍卖系统 v1.0')"
        >
          <template #icon>
            <van-icon name="info-o" size="20" color="#667eea" />
          </template>
        </van-cell>
      </van-cell-group>
    </div>

    <div class="logout-btn">
      <van-button round block type="default" @click="handleLogout">
        退出登录
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { useUserStore } from '@/store/user'
import { getUserInfo } from '@/api/h5'

const router = useRouter()
const userStore = useUserStore()

const userInfo = ref(null)

const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.value = res.data
      userStore.setUserInfo(res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleLogout = async () => {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定要退出登录吗？'
    })
    userStore.logout()
    router.replace('/login')
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped lang="scss">
.user-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 20px;
}

.user-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
}

.user-info {
  display: flex;
  align-items: center;

  .user-text {
    margin-left: 16px;
    color: #fff;

    .user-name {
      font-size: 20px;
      font-weight: 600;
      margin-bottom: 4px;
    }

    .user-phone {
      font-size: 14px;
      opacity: 0.9;
    }
  }
}

.user-orders {
  background: #fff;
  margin: -20px 12px 12px;
  border-radius: 12px;
  padding: 16px;
  position: relative;
  z-index: 10;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  .title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
  }

  .van-icon {
    color: #999;
  }
}

.order-tabs {
  display: flex;
  justify-content: space-around;

  .tab-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: #666;
    font-size: 12px;

    .van-icon {
      margin-bottom: 6px;
      color: #667eea;
    }
  }
}

.user-menu {
  margin-top: 12px;

  :deep(.van-cell-group) {
    background: #fff;
    border-radius: 12px;
    margin: 0 12px;
  }

  :deep(.van-cell) {
    padding: 16px;
  }
}

.logout-btn {
  padding: 40px 20px 20px;
}
</style>
