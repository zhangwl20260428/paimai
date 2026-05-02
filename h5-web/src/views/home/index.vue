<template>
  <div class="home-container">
    <van-nav-bar
      title="藏品拍卖"
      left-arrow
      :fixed="true"
      :placeholder="true"
    >
      <template #right>
        <van-icon name="search" size="18" />
      </template>
    </van-nav-bar>

    <div class="search-bar" v-if="!loading">
      <van-search
        v-model="keyword"
        placeholder="搜索藏品"
        shape="round"
        @search="handleSearch"
      />
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <div class="item-list">
          <div
            class="item-card"
            v-for="item in itemList"
            :key="item.id"
            @click="goToDetail(item.id)"
          >
            <div class="item-image-wrapper">
              <img
                :src="item.mainImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=art%20auction%20item&image_size=square_hd'"
                :alt="item.itemName"
                class="item-image"
              />
              <div class="item-badge">
                <van-tag
                  :type="item.auctionStatus === 1 ? 'danger' : 'primary'"
                  size="medium"
                >
                  {{ getAuctionStatusText(item.auctionStatus) }}
                </van-tag>
              </div>
              <div class="item-countdown" v-if="item.auctionStatus === 1 && item.endTime">
                <van-icon name="clock-o" />
                <span>拍卖中</span>
              </div>
            </div>

            <div class="item-info">
              <h3 class="item-name">{{ item.itemName }}</h3>
              <div class="item-price-row">
                <div class="price-item">
                  <span class="price-label">起拍价</span>
                  <span class="price-value">¥{{ item.startPrice }}</span>
                </div>
                <div class="price-item" v-if="item.currentPrice && item.currentPrice > item.startPrice">
                  <span class="price-label">当前价</span>
                  <span class="price-value highlight">¥{{ item.currentPrice }}</span>
                </div>
              </div>
              <div class="item-buynow" v-if="item.buyNowPrice">
                <span class="buynow-label">一口价</span>
                <span class="buynow-price">¥{{ item.buyNowPrice }}</span>
              </div>
            </div>
          </div>
        </div>
      </van-list>
    </van-pull-refresh>

    <van-empty v-if="!loading && itemList.length === 0" description="暂无藏品" />
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getAuctionList } from '@/api/h5'

const router = useRouter()

const keyword = ref('')
const loading = ref(false)
const refreshing = ref(false)
const finished = ref(false)
const itemList = ref([])

const queryParams = reactive({
  current: 1,
  size: 10
})

const getAuctionStatusText = (status) => {
  const map = {
    0: '待开拍',
    1: '拍卖中',
    2: '已结束'
  }
  return map[status] || '未知'
}

const goToDetail = (id) => {
  router.push(`/item/${id}`)
}

const handleSearch = () => {
  queryParams.current = 1
  itemList.value = []
  finished.value = false
  onLoad()
}

const onRefresh = async () => {
  queryParams.current = 1
  itemList.value = []
  finished.value = false
  await onLoad()
  refreshing.value = false
}

const onLoad = async () => {
  try {
    const params = {
      ...queryParams,
      keyword: keyword.value
    }
    const res = await getAuctionList(params)
    if (res.code === 200) {
      const { records, total } = res.data
      itemList.value = [...itemList.value, ...records]
      queryParams.current++
      if (itemList.value.length >= total) {
        finished.value = true
      }
    }
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.home-container {
  background: #f5f5f5;
  min-height: 100vh;
}

.search-bar {
  padding: 12px;
  background: #fff;
}

.item-list {
  padding: 12px;
}

.item-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.item-image-wrapper {
  position: relative;
  width: 100%;
  height: 200px;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-badge {
  position: absolute;
  top: 12px;
  left: 12px;
}

.item-countdown {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(255, 77, 79, 0.9);
  color: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-info {
  padding: 16px;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.price-item {
  display: flex;
  flex-direction: column;
}

.price-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 2px;
}

.price-value {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.price-value.highlight {
  color: #ff4d4f;
}

.item-buynow {
  display: flex;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.buynow-label {
  font-size: 12px;
  color: #999;
  margin-right: 8px;
}

.buynow-price {
  font-size: 18px;
  font-weight: bold;
  color: #667eea;
}
</style>
