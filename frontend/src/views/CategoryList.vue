<template>
  <div class="page-card">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增分类</el-button>
      <span style="font-size: 13px; color: #909399; line-height: 32px">
        分类被图书引用时不允许删除，需先调整相关图书
      </span>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="categoryCode" label="分类代码" width="140" />
      <el-table-column prop="categoryName" label="分类名称" min-width="180" />
      <el-table-column prop="sortNo" label="排序" width="100" align="center" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="分类代码">
          <el-input v-model="form.categoryCode" placeholder="如 TP" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortNo" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCategories, createCategory, updateCategory, deleteCategory } from '../api'

const loading = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, categoryName: '', categoryCode: '', sortNo: 0 })
const rules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

async function load() {
  loading.value = true
  try {
    rows.value = await listCategories()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, { id: null, categoryName: '', categoryCode: '', sortNo: 0 }, row || {})
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.id) {
    await updateCategory(form)
    ElMessage.success('修改成功')
  } else {
    await createCategory(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除分类「${row.categoryName}」吗？`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
