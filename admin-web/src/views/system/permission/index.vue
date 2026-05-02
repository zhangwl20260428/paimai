<template>
  <div class="permission-container">
    <el-card>
      <div class="table-header">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增权限
        </el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        row-key="id"
        :default-expand-all="true"
        :tree-props="{ children: 'children' }"
        stripe
      >
        <el-table-column prop="name" label="权限名称" width="200"></el-table-column>
        <el-table-column prop="code" label="权限编码" width="200"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'primary' : 'success'">
              {{ scope.row.type === 1 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="scope">
            <el-icon v-if="scope.row.icon"><component :is="scope.row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="200"></el-table-column>
        <el-table-column prop="sort" label="排序" width="80"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleAddChild(scope.row)">添加子级</el-button>
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级权限" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="permissionTree"
            :props="treeProps"
            check-strictly
            placeholder="请选择上级权限（不选择则为顶级权限）"
            clearable
          />
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="form.permissionName" placeholder="请输入权限名称"></el-input>
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="form.permissionCode" placeholder="请输入权限编码"></el-input>
        </el-form-item>
        <el-form-item label="类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.menuType === 1">
          <el-input v-model="form.icon" placeholder="请输入图标名称（如：HomeFilled"></el-input>
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.menuType === 1">
          <el-input v-model="form.path" placeholder="请输入路由路径"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">禁用</el-radio>
            <el-radio :value="1">启用</el-radio>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPermissionTree, addPermission, updatePermission, deletePermission } from '@/api/permission'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const permissionTree = ref([])

const treeProps = {
  label: 'name',
  value: 'id',
  children: 'children'
}

const form = reactive({
  id: null,
  parentId: 0,
  permissionName: '',
  permissionCode: '',
  menuType: 1,
  icon: '',
  path: '',
  sort: 0,
  status: 1
})

const rules = {
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permissionCode: [{ required: true, message: '请输入权限编码', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑权限' : '新增权限')

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getPermissionTree()
    if (res.code === 200) {
      tableData.value = res.data
      permissionTree.value = res.data
    }
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.id = null
  form.parentId = 0
  form.permissionName = ''
  form.permissionCode = ''
  form.menuType = 1
  form.icon = ''
  form.path = ''
  form.sort = 0
  form.status = 1
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  form.id = null
  form.parentId = row.id
  form.permissionName = ''
  form.permissionCode = ''
  form.menuType = 1
  form.icon = ''
  form.path = ''
  form.sort = 0
  form.status = 1
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.parentId = row.parentId || 0
  form.permissionName = row.name
  form.permissionCode = row.code
  form.menuType = row.type
  form.icon = row.icon || ''
  form.path = row.path || ''
  form.sort = row.sort || 0
  form.status = row.status
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const params = {
      ...form,
      menuType: form.menuType
    }
    if (form.id) {
      const res = await updatePermission(params)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        handleQuery()
      }
    } else {
      const res = await addPermission(params)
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
  ElMessageBox.confirm('确定要删除该权限吗？删除前请确保没有子权限。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deletePermission(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      handleQuery()
    }
  }).catch(() => {})
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.permission-container {
  .table-header {
    margin-bottom: 20px;
  }
}
</style>
