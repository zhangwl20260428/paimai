<template>
  <div class="item-container">
    <el-card>
      <div class="search-form">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="藏品名称">
            <el-input v-model="queryParams.keyword" placeholder="请输入藏品名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="下架" :value="0"></el-option>
              <el-option label="上架" :value="1"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-header">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增藏品
        </el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="itemName" label="藏品名称" width="200"></el-table-column>
        <el-table-column prop="mainImage" label="图片" width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.mainImage"
              :src="scope.row.mainImage"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px;"
              :preview-src-list="[scope.row.mainImage]"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="startPrice" label="起拍价" width="120">
          <template #default="scope">
            ¥{{ scope.row.startPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="currentPrice" label="当前价" width="120">
          <template #default="scope">
            ¥{{ scope.row.currentPrice || scope.row.startPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="buyNowPrice" label="一口价" width="120">
          <template #default="scope">
            ¥{{ scope.row.buyNowPrice || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="auctionStatus" label="拍卖状态" width="100">
          <template #default="scope">
            <el-tag :type="getAuctionStatusType(scope.row.auctionStatus)">
              {{ getAuctionStatusText(scope.row.auctionStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="上架状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              v-if="scope.row.auctionStatus === 0 && scope.row.status === 1"
              type="success"
              link
              @click="handleStartAuction(scope.row)"
            >开始拍卖</el-button>
            <el-button
              v-if="scope.row.auctionStatus === 1"
              type="warning"
              link
              @click="handleEndAuction(scope.row)"
            >结束拍卖</el-button>
            <el-button
              v-if="scope.row.auctionStatus !== 1"
              type="danger"
              link
              @click="handleDelete(scope.row)"
            >删除</el-button>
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

    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="藏品名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入藏品名称"></el-input>
        </el-form-item>
        <el-form-item label="起拍价" prop="startPrice">
          <el-input-number
            v-model="form.startPrice"
            :min="0"
            :precision="2"
            placeholder="请输入起拍价"
            style="width: 100%"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="最小加价" prop="minIncrease">
          <el-input-number
            v-model="form.minIncrease"
            :min="0"
            :precision="2"
            placeholder="请输入每次最低加价"
            style="width: 100%"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="一口价" prop="buyNowPrice">
          <el-input-number
            v-model="form.buyNowPrice"
            :min="0"
            :precision="2"
            placeholder="不设置则不支持一口价"
            style="width: 100%"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="拍卖时长(分钟)" prop="auctionDuration">
          <el-input-number
            v-model="form.auctionDuration"
            :min="1"
            placeholder="默认30分钟"
            style="width: 100%"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="主图" prop="mainImage">
          <el-input v-model="form.mainImage" placeholder="请输入主图URL"></el-input>
        </el-form-item>
        <el-form-item label="详情图片" prop="imageUrls">
          <el-input
            v-model="imageUrlsText"
            type="textarea"
            :rows="3"
            placeholder="请输入图片URL，多个用逗号分隔"
          ></el-input>
        </el-form-item>
        <el-form-item label="藏品介绍" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入藏品介绍"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">下架</el-radio>
            <el-radio :value="1">上架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getItemList, addItem, updateItem, deleteItem, startAuction, endAuction } from '@/api/item'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const imageUrlsText = ref('')

const queryParams = reactive({
  current: 1,
  size: 10,
  keyword: '',
  status: null
})

const form = reactive({
  id: null,
  itemName: '',
  description: '',
  mainImage: '',
  startPrice: 0,
  minIncrease: 0,
  buyNowPrice: null,
  auctionDuration: 30,
  status: 1
})

const rules = {
  itemName: [{ required: true, message: '请输入藏品名称', trigger: 'blur' }],
  startPrice: [{ required: true, message: '请输入起拍价', trigger: 'blur' }],
  minIncrease: [{ required: true, message: '请输入最小加价', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑藏品' : '新增藏品')

const getAuctionStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'danger',
    2: 'success'
  }
  return typeMap[status] || 'info'
}

const getAuctionStatusText = (status) => {
  const textMap = {
    0: '未开始',
    1: '拍卖中',
    2: '已结束'
  }
  return textMap[status] || '未知'
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getItemList(queryParams)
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

const handleAdd = () => {
  form.id = null
  form.itemName = ''
  form.description = ''
  form.mainImage = ''
  form.startPrice = 0
  form.minIncrease = 0
  form.buyNowPrice = null
  form.auctionDuration = 30
  form.status = 1
  imageUrlsText.value = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.itemName = row.itemName
  form.description = row.description
  form.mainImage = row.mainImage
  form.startPrice = row.startPrice
  form.minIncrease = row.minIncrease
  form.buyNowPrice = row.buyNowPrice
  form.auctionDuration = row.auctionDuration
  form.status = row.status
  imageUrlsText.value = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const params = {
      ...form,
      imageUrls: imageUrlsText.value ? imageUrlsText.value.split(',').map(url => url.trim()).filter(url => url) : []
    }

    if (form.id) {
      const res = await updateItem(params)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        handleQuery()
      }
    } else {
      const res = await addItem(params)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        handleQuery()
      }
    }
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该藏品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteItem(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      handleQuery()
    }
  }).catch(() => {})
}

const handleStartAuction = async (row) => {
  ElMessageBox.confirm('确定要开始拍卖该藏品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await startAuction(row.id)
    if (res.code === 200) {
      ElMessage.success('拍卖已开始')
      handleQuery()
    }
  }).catch(() => {})
}

const handleEndAuction = async (row) => {
  ElMessageBox.confirm('确定要结束拍卖该藏品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await endAuction(row.id)
    if (res.code === 200) {
      ElMessage.success('拍卖已结束')
      handleQuery()
    }
  }).catch(() => {})
}

handleQuery()
</script>

<style scoped lang="scss">
.item-container {
  .search-form {
    margin-bottom: 20px;
  }
}
</style>
