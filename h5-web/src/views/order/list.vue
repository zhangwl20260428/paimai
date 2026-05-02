<template>
  <div class="order-list-container">
    <van-nav-bar
      title="我的订单"
      left-arrow
      @click-left="$router.back()"
      :fixed="true"
      :placeholder="true"
    />

    <div class="order-tabs">
      <van-tabs v-model:active="activeTab" @change="handleTabChange">
        <van-tab title="全部" name=""></van-tab>
        <van-tab title="待付款" name="1"></van-tab>
        <van-tab title="已付款" name="2"></van-tab>
        <van-tab title="已发货" name="3"></van-tab>
        <van-tab title="已完成" name="4"></van-tab>
      </van-tabs>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <div class="order-list" v-if="orderList.length > 0">
          <div
            class="order-item"
            v-for="order in orderList"
            :key="order.id"
            @click="goToDetail(order.id)"
          >
            <div class="order-header">
              <span class="order-no">订单号: {{ order.orderNo }}</span>
              <van-tag :type="getOrderStatusType(order.orderStatus)">
                {{ getOrderStatusText(order.orderStatus) }}
              </van-tag>
            </div>

            <div class="order-content">
              <img
                :src="order.itemImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=art%20auction%20item&image_size=square_hd'"
                :alt="order.itemName"
                class="order-image"
              />
              <div class="order-info">
                <h3 class="order-name">{{ order.itemName }}</h3>
                <div class="order-type">
                  <van-tag :type="order.orderType === 1 ? 'primary' : 'success'" size="small">
                    {{ order.orderType === 1 ? '一口价' : '拍卖竞得' }}
                  </van-tag>
                </div>
              </div>
            </div>

            <div class="order-footer">
              <span class="order-price">
                实付: <span class="price-highlight">¥{{ order.orderPrice }}</span>
              </span>
              <div class="order-actions" v-if="order.orderStatus === 1 || order.orderStatus === 3">
                <van-button
                  v-if="order.orderStatus === 1"
                  type="danger"
                  size="small"
                  @click.stop="handlePay(order)"
                >
                  去付款
                </van-button>
                <van-button
                  v-if="order.orderStatus === 3"
                  type="success"
                  size="small"
                  @click.stop="handleConfirm(order)"
                >
                  确认收货
                </van-button>
                <van-button
                  v-if="order.orderStatus === 1"
                  type="default"
                  size="small"
                  @click.stop="handleCancel(order)"
                >
                  取消订单
                </van-button>
              </div>
            </div>
          </div>
        </div>
      </van-list>
    </van-pull-refresh>

    <van-empty v-if="!loading && orderList.length === 0" description="暂无订单" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getOrderList, payOrder, cancelOrder } from '@/api/h5'

const route = useRoute()
const router = useRouter()

const activeTab = ref('')
const loading = ref(false)
const refreshing = ref(false)
const finished = ref(false)
const orderList = ref([])

const currentStatus = computed(() => activeTab.value ? parseInt(activeTab.value) : null)

const getOrderStatusType = (status) => {
  const map = {
    1: 'warning',
    2: 'primary',
    3: 'info',
    4: 'success',
    5: 'danger'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  const map = {
    1: '待付款',
    2: '已付款',
    3: '已发货',
    4: '已完成',
    5: '已取消'
  }
  return map[status] || '未知'
}

const handleTabChange = () => {
  orderList.value = []
  finished.value = false
  onLoad()
}

const goToDetail = (id) => {
  router.push(`/order/${id}`)
}

const onRefresh = async () => {
  orderList.value = []
  finished.value = false
  await onLoad()
  refreshing.value = false
}

const onLoad = async () => {
  try {
    const res = await getOrderList(currentStatus.value)
    if (res.code === 200) {
      orderList.value = res.data
      finished.value = true
    }
  } finally {
    loading.value = false
  }
}

const handlePay = async (order) => {
  await showConfirmDialog({
    title: '确认付款',
    message: `确定要支付 ¥${order.orderPrice} 吗？`
  })

  try {
    const res = await payOrder(order.id)
    if (res.code === 200) {
      showToast('付款成功')
      onRefresh()
    }
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

const handleCancel = async (order) => {
  await showConfirmDialog({
    title: '提示',
    message: '确定要取消该订单吗？'
  })

  try {
    const res = await cancelOrder(order.id)
    if (res.code === 200) {
      showToast('取消成功')
      onRefresh()
    }
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

const handleConfirm = async (order) => {
  await showConfirmDialog({
    title: '确认收货',
    message: '确定已经收到商品了吗？'
  })

  showToast('功能开发中')
}

onMounted(() => {
  if (route.query.status) {
    activeTab.value = route.query.status
  }
  onLoad()
})

watch(activeTab, () => {
  orderList.value = []
  finished.value = false
  onLoad()
})
</script>

<style scoped lang="scss">
.order-list-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.order-tabs {
  background: #fff;

  :deep(.van-tabs__nav--line) {
    padding: 0 12px;
  }
}

.order-list {
  padding: 12px;
}

.order-item {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;

  .order-no {
    font-size: 12px;
    color: #999;
  }
}

.order-content {
  display: flex;
  padding: 16px;
}

.order-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  margin-right: 12px;
}

.order-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.order-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #f5f5f5;

  .order-price {
    font-size: 14px;
    color: #666;

    .price-highlight {
      font-size: 18px;
      font-weight: bold;
      color: #ff4d4f;
    }
  }
}

.order-actions {
  display: flex;
  gap: 8px;
}
</style>
