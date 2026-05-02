<template>
  <div class="order-container">
    <el-card>
      <div class="search-form">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="关键词">
            <el-input v-model="queryParams.keyword" placeholder="订单号/藏品名称/用户姓名/手机号" clearable></el-input>
          </el-form-item>
          <el-form-item label="订单状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="待付款" :value="1"></el-option>
              <el-option label="已付款" :value="2"></el-option>
              <el-option label="已发货" :value="3"></el-option>
              <el-option label="已完成" :value="4"></el-option>
              <el-option label="已取消" :value="5"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200"></el-table-column>
        <el-table-column prop="itemName" label="藏品名称" width="200"></el-table-column>
        <el-table-column prop="itemImage" label="藏品图片" width="80">
          <template #default="scope">
            <el-image
              v-if="scope.row.itemImage"
              :src="scope.row.itemImage"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px;"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="orderType" label="订单类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.orderType === 1 ? 'primary' : 'success'">
              {{ scope.row.orderType === 1 ? '一口价' : '拍卖' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderPrice" label="订单金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.orderPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="用户姓名" width="100"></el-table-column>
        <el-table-column prop="userPhone" label="手机号" width="120"></el-table-column>
        <el-table-column prop="orderStatus" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="getOrderStatusType(scope.row.orderStatus)">
              {{ getOrderStatusText(scope.row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.orderStatus === 2"
              type="success"
              link
              @click="handleDeliver(scope.row)"
            >发货</el-button>
            <el-button
              v-if="scope.row.orderStatus === 1"
              type="danger"
              link
              @click="handleCancel(scope.row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      ></el-pagination>
    </el-card>

    <el-dialog title="订单详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          {{ currentOrder.orderType === 1 ? '一口价' : '拍卖竞得' }}
        </el-descriptions-item>
        <el-descriptions-item label="藏品名称">{{ currentOrder.itemName }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.orderPrice }}</el-descriptions-item>
        <el-descriptions-item label="用户姓名">{{ currentOrder.userName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentOrder.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getOrderStatusType(currentOrder.orderStatus)">
            {{ getOrderStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="付款时间" :span="2">
          {{ currentOrder.payTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="发货时间" :span="2">
          {{ currentOrder.deliveryTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="完成时间" :span="2">
          {{ currentOrder.completeTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentOrder.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog title="发货" v-model="deliverVisible" width="500px">
      <el-form :model="deliverForm" label-width="80px">
        <el-form-item label="发货备注">
          <el-input
            v-model="deliverForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入发货信息（如快递单号等）"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverVisible = false">取消</el-button>
        <el-button type="primary" :loading="deliverLoading" @click="handleConfirmDeliver">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, deliverOrder, cancelOrder } from '@/api/order'

const loading = ref(false)
const deliverLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const deliverVisible = ref(false)
const currentOrder = ref({})
const deliverForm = reactive({
  remark: ''
})

const queryParams = reactive({
  current: 1,
  size: 10,
  keyword: '',
  status: null
})

const getOrderStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'primary',
    3: 'info',
    4: 'success',
    5: 'danger'
  }
  return typeMap[status] || 'info'
}

const getOrderStatusText = (status) => {
  const textMap = {
    1: '待付款',
    2: '已付款',
    3: '已发货',
    4: '已完成',
    5: '已取消'
  }
  return textMap[status] || '未知'
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = null
  handleQuery()
}

const handleView = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handleDeliver = (row) => {
  currentOrder.value = row
  deliverForm.remark = ''
  deliverVisible.value = true
}

const handleConfirmDeliver = async () => {
  deliverLoading.value = true
  try {
    const res = await deliverOrder(currentOrder.value.id, { remark: deliverForm.remark })
    if (res.code === 200) {
      ElMessage.success('发货成功')
      deliverVisible.value = false
      handleQuery()
    }
  } finally {
    deliverLoading.value = false
  }
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await cancelOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('取消成功')
      handleQuery()
    }
  }).catch(() => {})
}

handleQuery()
</script>

<style scoped lang="scss">
.order-container {
  .search-form {
    margin-bottom: 20px;
  }
}
</style>
