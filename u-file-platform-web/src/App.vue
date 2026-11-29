<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="header">
          <div class="header-title">
            <div class="logo-mark">U</div>
            <span>文件上传平台</span>
          </div>
          <div>
            <input ref="fileInputRef" type="file" style="display: none" @change="handleFileChange" />
            <el-button type="primary" @click="fileInputRef?.click()">
              <el-icon><Upload /></el-icon> 上传文件
            </el-button>
          </div>
        </div>
      </template>

      <!-- 上传进度 -->
      <el-progress v-if="uploading" :percentage="progress" :status="progress === 100 ? 'success' : ''" style="margin-bottom: 16px" />

      <!-- 文件列表 -->
      <el-table :data="files" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="fileName" label="文件名" min-width="220" show-overflow-tooltip />
        <el-table-column prop="storageType" label="存储" width="90" />
        <el-table-column label="大小" width="110">
          <template #default="{ row }">{{ formatSize(row.size) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDownload(row)">下载</el-button>
            <el-button type="success" link @click="handlePreview(row)">预览</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewVisible" title="预览" width="80%">
      <div class="preview-body">
        <img v-if="previewType === 'image'" :src="previewUrl" style="max-width: 100%" />
        <iframe v-else-if="previewType === 'pdf'" :src="previewUrl" style="width: 100%; height: 70vh; border: none" />
        <div v-else>{{ previewUrl }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SparkMD5 from 'spark-md5'
import request from './request'

const CHUNK_SIZE = 5 * 1024 * 1024 // 5MB

const files = ref<any[]>([])
const loading = ref(false)
const uploading = ref(false)
const progress = ref(0)
const fileInputRef = ref<HTMLInputElement>()
const previewVisible = ref(false)
const previewUrl = ref('')
const previewType = ref<'image' | 'pdf' | 'other'>('other')

const loadFiles = async () => {
  loading.value = true
  try {
    const res = await request.get('/file/page', { params: { pageNum: 1, pageSize: 100 } })
    files.value = res.data.data?.content || []
  } catch (e) {
    console.error('加载文件列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleFileChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  await uploadFile(file)
}

const uploadFile = async (file: File) => {
  uploading.value = true
  progress.value = 0

  try {
    // 计算文件 MD5：用于秒传 + 精确断点续传（uploadId = md5）
    const md5 = await computeMd5(file)
    const uploadId = md5
    const totalChunks = Math.ceil(file.size / CHUNK_SIZE)

    // 断点续传：查询已上传分片
    const statusRes = await request.get('/file/chunk/status', { params: { uploadId } })
    const uploaded: number[] = statusRes.data.data || []

    let done = uploaded.length
    for (let i = 0; i < totalChunks; i++) {
      if (uploaded.includes(i)) continue
      const chunk = file.slice(i * CHUNK_SIZE, Math.min((i + 1) * CHUNK_SIZE, file.size))
      const form = new FormData()
      form.append('uploadId', uploadId)
      form.append('chunkIndex', String(i))
      form.append('file', chunk)
      await request.post('/file/chunk/upload', form)
      done++
      progress.value = Math.round((done / totalChunks) * 100)
    }

    await request.post('/file/chunk/complete', {
      uploadId,
      fileName: file.name,
      totalChunks,
      totalSize: file.size,
      contentType: file.type,
      md5
    })
    ElMessage.success('上传成功')
    loadFiles()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.msg || e?.message || '上传失败')
  } finally {
    uploading.value = false
  }
}

/** 分片计算文件 MD5（避免一次性读入内存） */
function computeMd5(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const chunkSize = 2 * 1024 * 1024
    const chunks = Math.ceil(file.size / chunkSize)
    let current = 0
    const spark = new SparkMD5.ArrayBuffer()
    const reader = new FileReader()

    reader.onload = (e) => {
      spark.append(e.target?.result as ArrayBuffer)
      current++
      if (current < chunks) {
        loadNext()
      } else {
        resolve(spark.end())
      }
    }
    reader.onerror = () => reject(new Error('MD5 计算失败'))

    function loadNext() {
      const start = current * chunkSize
      const end = Math.min(start + chunkSize, file.size)
      reader.readAsArrayBuffer(file.slice(start, end))
    }
    loadNext()
  })
}

const handleDownload = (row: any) => {
  window.open(`/file/download/${row.id}`, '_blank')
}

const handlePreview = async (row: any) => {
  if (row.storageType === 'local') {
    previewUrl.value = `/file/preview?key=${encodeURIComponent(row.objectKey)}`
  } else {
    const res = await request.get(`/file/url/${row.id}`)
    previewUrl.value = res.data.data.url
  }
  const lower = row.fileName.toLowerCase()
  if (lower.endsWith('.png') || lower.endsWith('.jpg') || lower.endsWith('.jpeg') || lower.endsWith('.gif')) {
    previewType.value = 'image'
  } else if (lower.endsWith('.pdf')) {
    previewType.value = 'pdf'
  } else {
    previewType.value = 'other'
  }
  previewVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除文件 "${row.fileName}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await request.delete(`/file/${row.id}`)
    ElMessage.success('删除成功')
    loadFiles()
  }).catch(() => {})
}

const formatSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(1) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

onMounted(loadFiles)
</script>

<style scoped>
.app-container {
  padding: 16px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  font-weight: 700;
  color: #1d1d1f;
}

.logo-mark {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #0a84ff 0%, #5e5ce6 55%, #bf5af2 100%);
  box-shadow: 0 6px 16px rgba(94, 92, 230, 0.4);
}

.preview-body {
  display: flex;
  justify-content: center;
}
</style>
