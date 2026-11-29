<template>
  <div class="permission-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>权限码管理</span>
          <div>
            <el-input
              v-model="filterText"
              placeholder="按权限码/名称过滤"
              clearable
              style="width: 220px; margin-right: 8px"
            />
            <el-button type="primary" v-hasPermi="'system:permission:add'" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="filteredTree"
        v-loading="loading"
        row-key="id"
        border
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="permissionName" label="权限名称" min-width="200" />
        <el-table-column prop="permissionCode" label="权限码" min-width="220" />
        <el-table-column prop="module" label="模块" width="110" />
        <el-table-column prop="permissionType" label="类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.permissionType === 0" type="info">目录</el-tag>
            <el-tag v-else-if="row.permissionType === 1">菜单</el-tag>
            <el-tag v-else-if="row.permissionType === 2" type="success">按钮</el-tag>
            <el-tag v-else type="warning">API</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link v-hasPermi="'system:permission:add'" @click="handleAddChild(row)">新增子级</el-button>
            <el-button type="primary" link v-hasPermi="'system:permission:edit'" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link v-hasPermi="'system:permission:del'" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="父级权限" prop="parentId">
          <el-select v-model="form.parentId" placeholder="不选则为顶级权限" clearable style="width: 100%">
            <el-option
              v-for="p in flatPermissions"
              :key="p.id"
              :label="`${p.permissionName} (${p.permissionCode})`"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限码" prop="permissionCode">
          <el-input v-model="form.permissionCode" placeholder="格式：模块:实体:操作，如 system:user:del" />
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="form.permissionName" />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="form.permissionType" style="width: 100%">
            <el-option label="目录" :value="0" />
            <el-option label="菜单" :value="1" />
            <el-option label="按钮" :value="2" />
            <el-option label="API" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属模块" prop="module">
          <el-input v-model="form.module" placeholder="如：system, oss" />
        </el-form-item>
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getPermissionTree, getPermissionList, addPermission, updatePermission, deletePermission } from '@/api/user'

const loading = ref(false)
const treeData = ref<any[]>([])
const flatPermissions = ref<any[]>([])
const filterText = ref('')
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: null as number | null,
  parentId: null as number | null,
  permissionCode: '',
  permissionName: '',
  permissionType: 2,
  module: '',
  sortOrder: 0,
  status: 1
})

const rules: FormRules = {
  permissionCode: [{ required: true, message: '请输入权限码', trigger: 'blur' }],
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permissionType: [{ required: true, message: '请选择权限类型', trigger: 'change' }]
}

const dialogTitle = computed(() => form.id ? '编辑权限' : '新增权限')

// 客户端过滤树
const filteredTree = computed(() => {
  const keyword = filterText.value.trim().toLowerCase()
  if (!keyword) return treeData.value
  return filterTree(treeData.value)
})

function filterTree(nodes: any[]): any[] {
  const result: any[] = []
  for (const node of nodes) {
    const matchSelf = (node.permissionCode || '').toLowerCase().includes(filterText.value.trim().toLowerCase())
      || (node.permissionName || '').toLowerCase().includes(filterText.value.trim().toLowerCase())
    const children = node.children ? filterTree(node.children) : []
    if (matchSelf || children.length > 0) {
      result.push({ ...node, children })
    }
  }
  return result
}

const loadData = async () => {
  loading.value = true
  try {
    const treeRes = await getPermissionTree()
    treeData.value = treeRes.data
    const flatRes = await getPermissionList()
    flatPermissions.value = flatRes.data
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, { id: null, parentId: null, permissionCode: '', permissionName: '', permissionType: 2, module: '', sortOrder: 0, status: 1 })
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleAddChild = (row: any) => {
  resetForm()
  form.parentId = row.id
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId ?? null,
    permissionCode: row.permissionCode,
    permissionName: row.permissionName,
    permissionType: row.permissionType,
    module: row.module,
    sortOrder: row.sortOrder,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    const payload = { ...form, parentId: form.parentId ?? 0 }
    if (form.id) {
      await updatePermission(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await addPermission(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
    ElMessage.error('保存失败')
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除权限 "${row.permissionName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deletePermission(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e: any) {
      ElMessage.error(e?.message || '删除失败')
    }
  }).catch(() => {})
}

loadData()
</script>

<style scoped>
.permission-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
