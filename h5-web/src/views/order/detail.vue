<template>
  <div class="order-detail-container">
    <van-nav-bar
      title="订单详情"
      left-arrow
      @click-left="$router.back()"
      :fixed="true"
      :placeholder="true"
    />

    <div v-if="loading" class="loading-wrapper">
      <van-loading type="spinner" size="24" />
    </div>

    <template v-else-if="order">
      <div class="status-section" :class="getStatusClass(order.orderStatus)">
        <van-icon name="success" size="48" color="#fff" />
        <h2>{{ getOrderStatusText(order.orderStatus) }}</h2>
      </div>

      <div class="info-section">
        <div class="info-item">
          <span class="label">订单编号</span>
          <span class="value">{{ order.orderNo }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单类型</span>
          <van-tag :type="order.orderType === 1 ? 'primary' : 'success'">
            {{ order.orderType === 1 ? '一口价购买' : '拍卖竞得' }}
          </van-tag>
        </div>
        <div class="info-item" v-if="order.createTime">
          <span class="label">下单时间</span>
          <span class="value">{{ order.createTime }}</span>
        </div>
        <div class="info-item" v-if="order.payTime">
          <span class="label">付款时间</span>
          <span class="value">{{ order.payTime }}</span>
        </div>
        <div class="info-item" v-if="order.deliveryTime">
          <span class="label">发货时间</span>
          <span class="value">{{ order.deliveryTime }}</span>
        </div>
        <div class="info-item" v-if="order.completeTime">
          <span class="label">完成时间</span>
          <span class="value">{{ order.completeTime }}</span>
        </div>
      </div>

      <div class="item-section">
        <h3 class="section-title">商品信息</h3>
        <div class="item-content">
          <img
            :src="order.itemImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=art%20auction%20item&image_size=square_hd'"
            :alt="order.itemName"
            class="item-image"
          />
          <div class="item-info">
            <h4 class="item-name">{{ order.itemName }}</h4>
            <div class="item-price">¥{{ order.orderPrice }}</div>
          </div>
        </div>
      </div>

      <div class="user-section">
        <h3 class="section-title">买家信息</h3>
        <div class="info-item">
          <span class="label">姓名</span>
          <span class="value">{{ order.userName }}</span>
        </div>
        <div class="info-item">
          <span class="label">手机号</span>
          <span class="value">{{ order.userPhone }}</span>
        </div>
      </div>

      <div class="price-section">
        <h3 class="section-title">订单金额</h3>
        <div class="price-row">
          <span class="label">商品金额</span>
          <span class="value">¥{{ order.orderPrice }}</span>
        </div>
        <div class="price-row total">
          <span class="label">实付金额</span>
          <span class="value">¥{{ order.orderPrice }}</span>
        </div>
      </div>

      <div class="remark-section" v-if="order.remark">
        <h3 class="section-title">备注</h3>
        <p class="remark-text">{{ order.remark }}</p>
      </div>
    </template>

    <div class="action-bar" v-if="order && (order.orderStatus === 1 || order.orderStatus === 3)">
      <van-button
        v-if="order.orderStatus === 1"
        type="danger"
        size="large"
        @click="handlePay"
      >
        去付款
      </van-button>
      <van-button
        v-if="order.orderStatus === 3"
        type="success"
        size="large"
        @click="handleConfirm"
      >
        确认收货
      </van-button>
      <van-button
        v-if="order.orderStatus === 1"
        type="default"
        size="large"
        @click="handleCancel"
      >
        取消订单
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getOrderDetail, payOrder, cancelOrder } from '@/api/h5'

const route = useRoute()
const router = useRouter()

const orderId = computed(() => route.params.id)
const loading = ref(true)
const order = ref(null)

const getOrderStatusText = (status) => {
  const map = {
    1: '待付款',
    2: '已付款，待发货',
    3: '已发货，待收货',
    4: '已完成',
    5: '已取消'
  }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = {
    1: 'status-pending',
    2: 'status-paid',
    3: 'status-delivering',
    4: 'status-completed',
    5: 'status-canceled'
  }
  return map[status] || ''
}

const loadOrderDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId.value)
    if (res.code === 200) {
      order.value = res.data
    }
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  await showConfirmDialog({
    title: '确认付款',
    message: `确定要支付 ¥${order.value.orderPrice} 吗？`
  })

  try {
    const res = await payOrder(orderId.value)
    if (res.code === 200) {
      showToast('付款成功')
      loadOrderDetail()
    }
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

const handleCancel = async () => {
  await showConfirmDialog({
    title: '提示',
    message: '确定要取消该订单吗？'
  })

  try {
    const res = await cancelOrder(orderId.value)
    if (res.code === 200) {
      showToast('取消成功')
      loadOrderDetail()
    }
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

const handleConfirm = async () => {
  await showConfirmDialog({
    title: '确认收货',
    message: '确定已经收到商品了吗？'
  })

  showToast('功能开发中')
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped lang="scss">
.order-detail-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px;
}

.loading-wrapper {
  display: flex;
  justify-content: center;
  padding: 40px;
}

.status-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #fff;

  h2 {
    font-size: 18px;
    font-weight: 600;
    margin-top: 12px;
  }

  &.status-pending {
    background: linear-gradient(135deg, #ffd93d 0%, #ff9f43 100%);
  }

  &.status-paid {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  &.status-delivering {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  }

  &.status-completed {
    background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  }

  &.status-canceled {
    background: linear-gradient(135deg, #999 0%, #666 100%);
  }
}

.info-section,
.user-section,
.price-section,
.remark-section {
  background: #fff;
  margin-top: 12px;
  padding: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }

  .label {
    font-size: 14px;
    color: #999;
  }

  .value {
    font-size: 14px;
    color: #333;
  }
}

.item-section {
  background: #fff;
  margin-top: 12px;
  padding: 16px;
}

.item-content {
  display: flex;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  margin-right: 12px;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff4d4f;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;

  .label {
    font-size: 14px;
    color: #666;
  }

  .value {
    font-size: 14px;
    color: #333;
  }

  &.total {
    padding-top: 12px;
    border-top: 1px solid #f5f5f5;

    .label {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }

    .value {
      font-size: 20px;
      font-weight: bold;
      color: #ff4d4f;
    }
  }
}

.remark-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  background: #fff;
  padding: 10px 16px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.05);
  z-index: 100;

  .van-button {
    flex: 1;
    margin-right: 8px;

    &:last-child {
      margin-right: 0;
    }
  }
}
</style>
