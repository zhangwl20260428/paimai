<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-info">
            <div class="stat-value">{{ stats.itemCount }}</div>
            <div class="stat-label">藏品总数</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <el-icon><Goods /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-info">
            <div class="stat-value">{{ stats.auctionCount }}</div>
            <div class="stat-label">拍卖中</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <el-icon><Timer /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-info">
            <div class="stat-value">{{ stats.orderCount }}</div>
            <div class="stat-label">订单总数</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <el-icon><Document /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">用户总数</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
            <el-icon><User /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>欢迎使用</span>
          </template>
          <div class="welcome-content">
            <h3>藏品拍卖管理系统</h3>
            <p>这是一个基于Vue3 + Spring Boot的藏品拍卖管理系统</p>
            <el-divider></el-divider>
            <div class="features">
              <div class="feature-item">
                <el-icon style="font-size: 24px; color: #409eff;"><Lock /></el-icon>
                <span>权限管理</span>
              </div>
              <div class="feature-item">
                <el-icon style="font-size: 24px; color: #67c23a;"><Goods /></el-icon>
                <span>藏品管理</span>
              </div>
              <div class="feature-item">
                <el-icon style="font-size: 24px; color: #e6a23c;"><Document /></el-icon>
                <span>订单管理</span>
              </div>
              <div class="feature-item">
                <el-icon style="font-size: 24px; color: #f56c6c;"><Smartphone /></el-icon>
                <span>H5拍卖</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" size="large" @click="$router.push('/item/list')">
              <el-icon><Plus /></el-icon>
              管理藏品
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/order/list')">
              <el-icon><View /></el-icon>
              查看订单
            </el-button>
            <el-button type="warning" size="large" @click="$router.push('/h5user/list')">
              <el-icon><User /></el-icon>
              用户管理
            </el-button>
            <el-button type="info" size="large" @click="$router.push('/system/admin')">
              <el-icon><Setting /></el-icon>
              系统设置
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const stats = ref({
  itemCount: 0,
  auctionCount: 0,
  orderCount: 0,
  userCount: 0
})

onMounted(() => {
  stats.value = {
    itemCount: 100,
    auctionCount: 15,
    orderCount: 256,
    userCount: 520
  }
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-card {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .stat-info {
      .stat-value {
        font-size: 32px;
        font-weight: bold;
        color: #333;
      }
      .stat-label {
        font-size: 14px;
        color: #999;
        margin-top: 8px;
      }
    }

    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 28px;
    }
  }

  .welcome-content {
    h3 {
      color: #333;
      margin-bottom: 10px;
    }
    p {
      color: #666;
    }

    .features {
      display: flex;
      justify-content: space-around;
      margin-top: 20px;

      .feature-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 10px;
        color: #666;
      }
    }
  }

  .quick-actions {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;

    .el-button {
      width: 100%;
      height: 80px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      font-size: 16px;
    }
  }
}
</style>
