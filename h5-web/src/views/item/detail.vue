<template>
  <div class="detail-container">
    <van-nav-bar
      title="藏品详情"
      left-arrow
      @click-left="$router.back()"
      :fixed="true"
      :placeholder="true"
    />

    <div v-if="loading" class="loading-wrapper">
      <van-loading type="spinner" size="24" />
    </div>

    <template v-else-if="itemDetail">
      <div class="image-section">
        <img
          :src="itemDetail.item.mainImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=art%20auction%20item&image_size=square_hd'"
          :alt="itemDetail.item.itemName"
          class="main-image"
        />
        <div class="status-badge" :class="getStatusClass(itemDetail.item.auctionStatus)">
          {{ getAuctionStatusText(itemDetail.item.auctionStatus) }}
        </div>
      </div>

      <div class="price-section">
        <div class="price-row">
          <div class="price-item current">
            <span class="label">当前最高价</span>
            <span class="value">¥{{ itemDetail.item.currentPrice || itemDetail.item.startPrice }}</span>
          </div>
          <div class="price-item">
            <span class="label">起拍价</span>
            <span class="value">¥{{ itemDetail.item.startPrice }}</span>
          </div>
        </div>

        <div class="price-row" v-if="itemDetail.item.buyNowPrice">
          <div class="price-item buynow">
            <span class="label">一口价</span>
            <span class="value">¥{{ itemDetail.item.buyNowPrice }}</span>
          </div>
        </div>

        <div class="countdown-section" v-if="itemDetail.item.auctionStatus === 1">
          <div class="countdown-info">
            <van-icon name="clock-o" />
            <span v-if="remainingTime > 0">剩余 {{ formatTime(remainingTime) }}</span>
            <span v-else>拍卖即将结束</span>
          </div>
        </div>
      </div>

      <div class="info-section">
        <h2 class="item-title">{{ itemDetail.item.itemName }}</h2>
        <div class="item-info-row">
          <span class="info-label">最小加价</span>
          <span class="info-value">¥{{ itemDetail.item.minIncrease }}</span>
        </div>
        <div class="item-info-row" v-if="itemDetail.item.auctionDuration">
          <span class="info-label">拍卖时长</span>
          <span class="info-value">{{ itemDetail.item.auctionDuration }}分钟</span>
        </div>
        <div class="item-desc" v-if="itemDetail.item.description">
          <h3>藏品介绍</h3>
          <p>{{ itemDetail.item.description }}</p>
        </div>
      </div>

      <div class="records-section" v-if="itemDetail.records && itemDetail.records.length > 0">
        <h3 class="section-title">拍卖记录</h3>
        <div class="record-list">
          <div class="record-item" v-for="(record, index) in itemDetail.records" :key="record.id">
            <div class="record-avatar">
              <van-avatar size="32">
                {{ record.userName ? record.userName.charAt(0) : '用' }}
              </van-avatar>
            </div>
            <div class="record-info">
              <span class="record-price">¥{{ record.bidPrice }}</span>
              <span class="record-time">{{ formatDate(record.bidTime) }}</span>
            </div>
            <van-tag v-if="index === 0" type="danger">领先</van-tag>
          </div>
        </div>
      </div>
    </template>

    <div class="action-bar" v-if="itemDetail">
      <template v-if="itemDetail.item.auctionStatus === 1">
        <van-button
          type="warning"
          size="large"
          @click="showBidPopup = true"
        >
          立即出价
        </van-button>
        <van-button
          v-if="itemDetail.item.buyNowPrice"
          type="danger"
          size="large"
          @click="handleBuyNow"
        >
          一口价购买
        </van-button>
      </template>
      <template v-else-if="itemDetail.item.auctionStatus === 0">
        <van-button type="info" size="large" disabled>
          拍卖未开始
        </van-button>
      </template>
      <template v-else>
        <van-button type="info" size="large" disabled>
          拍卖已结束
        </van-button>
      </template>
    </div>

    <van-popup
      v-model:show="showBidPopup"
      round
      position="bottom"
      :style="{ height: '50%' }"
    >
      <div class="bid-popup">
        <div class="popup-header">
          <h3>出价竞拍</h3>
          <van-icon name="cross" @click="showBidPopup = false" />
        </div>

        <div class="bid-info">
          <div class="bid-price-current">
            <span class="label">当前最高价</span>
            <span class="value">¥{{ itemDetail.item.currentPrice || itemDetail.item.startPrice }}</span>
          </div>
          <div class="bid-price-min">
            <span class="label">最低加价</span>
            <span class="value">¥{{ itemDetail.item.minIncrease }}</span>
          </div>
          <div class="bid-price-suggest">
            <span class="label">最低出价</span>
            <span class="value highlight">¥{{ minBidPrice }}</span>
          </div>
        </div>

        <div class="bid-input-section">
          <van-field
            v-model="bidPrice"
            type="number"
            label="出价金额"
            placeholder="请输入出价金额"
            :rules="bidRules"
          />
          <div class="quick-bid">
            <van-button
              size="small"
              @click="bidPrice = minBidPrice"
            >
              最低价
            </van-button>
            <van-button
              size="small"
              @click="bidPrice = minBidPrice + itemDetail.item.minIncrease"
            >
              加{{ itemDetail.item.minIncrease }}
            </van-button>
            <van-button
              size="small"
              @click="bidPrice = minBidPrice + itemDetail.item.minIncrease * 2"
            >
              加{{ itemDetail.item.minIncrease * 2 }}
            </van-button>
          </div>
        </div>

        <div class="bid-actions">
          <van-button
            type="primary"
            size="large"
            block
            :loading="bidLoading"
            @click="handleBid"
          >
            确认出价
          </van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getItemDetail, placeBid, buyNow } from '@/api/h5'

const route = useRoute()
const router = useRouter()

const itemId = computed(() => route.params.id)
const loading = ref(true)
const itemDetail = ref(null)
const remainingTime = ref(0)
const showBidPopup = ref(false)
const bidPrice = ref('')
const bidLoading = ref(false)
let timer = null

const bidRules = [
  { required: true, message: '请输入出价金额' },
  {
    validator: (value) => {
      if (parseFloat(value) < minBidPrice.value) {
        return `出价不能低于 ${minBidPrice.value}`
      }
      return true
    },
    message: '出价金额过低'
  }
]

const minBidPrice = computed(() => {
  if (!itemDetail.value) return 0
  const current = itemDetail.value.item.currentPrice || itemDetail.value.item.startPrice
  const minIncrease = itemDetail.value.item.minIncrease
  return parseFloat(current) + parseFloat(minIncrease)
})

const getAuctionStatusText = (status) => {
  const map = {
    0: '待开拍',
    1: '拍卖中',
    2: '已结束'
  }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = {
    0: 'status-pending',
    1: 'status-active',
    2: 'status-ended'
  }
  return map[status] || ''
}

const formatTime = (seconds) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  if (h > 0) {
    return `${h}时${m}分${s}秒`
  }
  return `${m}分${s}秒`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const h = String(date.getHours()).padStart(2, '0')
  const m = String(date.getMinutes()).padStart(2, '0')
  const s = String(date.getSeconds()).padStart(2, '0')
  return `${h}:${m}:${s}`
}

const loadItemDetail = async () => {
  loading.value = true
  try {
    const res = await getItemDetail(itemId.value)
    if (res.code === 200) {
      itemDetail.value = res.data
      if (res.data.remainingSeconds) {
        remainingTime.value = res.data.remainingSeconds
        startCountdown()
      }
    }
  } finally {
    loading.value = false
  }
}

const startCountdown = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
    } else {
      clearInterval(timer)
      if (itemDetail.value) {
        itemDetail.value.item.auctionStatus = 2
      }
    }
  }, 1000)
}

const handleBid = async () => {
  if (!bidPrice.value || parseFloat(bidPrice.value) < minBidPrice.value) {
    showToast(`出价不能低于 ${minBidPrice.value}`)
    return
  }

  bidLoading.value = true
  try {
    const res = await placeBid(itemId.value, { bidPrice: parseFloat(bidPrice.value) })
    if (res.code === 200) {
      showToast('出价成功')
      showBidPopup.value = false
      bidPrice.value = ''
      loadItemDetail()
    }
  } finally {
    bidLoading.value = false
  }
}

const handleBuyNow = async () => {
  await showConfirmDialog({
    title: '确认购买',
    message: `确定以一口价 ¥${itemDetail.value.item.buyNowPrice} 购买该藏品吗？`
  })

  try {
    const res = await buyNow(itemId.value)
    if (res.code === 200) {
      showToast('购买成功，请在订单中查看')
      setTimeout(() => {
        router.push('/order/list')
      }, 1500)
    }
  } catch (error) {
    if (error !== 'cancel') {
      throw error
    }
  }
}

onMounted(() => {
  loadItemDetail()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped lang="scss">
.detail-container {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 60px;
}

.loading-wrapper {
  display: flex;
  justify-content: center;
  padding: 40px;
}

.image-section {
  position: relative;
  width: 100%;
  height: 300px;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 600;

  &.status-pending {
    background: rgba(102, 126, 234, 0.9);
    color: #fff;
  }

  &.status-active {
    background: rgba(255, 77, 79, 0.9);
    color: #fff;
    animation: pulse 1.5s infinite;
  }

  &.status-ended {
    background: rgba(153, 153, 153, 0.9);
    color: #fff;
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.price-section {
  background: #fff;
  padding: 16px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;

  &:last-child {
    margin-bottom: 0;
  }
}

.price-item {
  display: flex;
  flex-direction: column;

  .label {
    font-size: 12px;
    color: #999;
    margin-bottom: 4px;
  }

  .value {
    font-size: 18px;
    font-weight: 600;
    color: #333;
  }

  &.current .value {
    color: #ff4d4f;
    font-size: 24px;
  }

  &.buynow .value {
    color: #667eea;
  }
}

.countdown-section {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;

  .countdown-info {
    display: flex;
    align-items: center;
    color: #ff4d4f;
    font-size: 14px;

    .van-icon {
      margin-right: 4px;
    }
  }
}

.info-section {
  background: #fff;
  margin-top: 12px;
  padding: 16px;
}

.item-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.item-info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;

  .info-label {
    color: #999;
    font-size: 14px;
  }

  .info-value {
    color: #333;
    font-size: 14px;
    font-weight: 500;
  }
}

.item-desc {
  margin-top: 16px;

  h3 {
    font-size: 14px;
    color: #666;
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
  }
}

.records-section {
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

.record-list {
  .record-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    .record-avatar {
      margin-right: 12px;
    }

    .record-info {
      flex: 1;
      display: flex;
      flex-direction: column;

      .record-price {
        font-size: 16px;
        font-weight: 600;
        color: #ff4d4f;
      }

      .record-time {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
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

.bid-popup {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h3 {
    font-size: 18px;
    font-weight: 600;
  }

  .van-icon {
    font-size: 20px;
    color: #999;
  }
}

.bid-info {
  background: #f8f9ff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;

  .bid-price-current,
  .bid-price-min,
  .bid-price-suggest {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    &:last-child {
      margin-bottom: 0;
    }

    .label {
      font-size: 14px;
      color: #666;
    }

    .value {
      font-size: 16px;
      font-weight: 600;
      color: #333;

      &.highlight {
        color: #ff4d4f;
      }
    }
  }
}

.bid-input-section {
  margin-bottom: 20px;

  .quick-bid {
    display: flex;
    gap: 8px;
    margin-top: 12px;
  }
}

.bid-actions {
  margin-top: auto;
}
</style>
