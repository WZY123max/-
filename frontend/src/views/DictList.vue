<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="dictType" placeholder="全部类型" clearable style="width: 200px" @change="load">
        <el-option label="借阅规则（borrow_rule）" value="borrow_rule" />
        <el-option label="罚金规则（fine_rule）" value="fine_rule" />
        <el-option label="图书状态（book_status）" value="book_status" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openDialog()">新增字典项</el-button>
      <span style="font-size: 13px; color: #909399; line-height: 32px">
        修改「当前计费规则」可在按天累加与封顶两种算法间切换
      </span>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="dictType" label="字典类型" width="150" />
      <el-table-column prop="dictLabel" label="标签" min-width="180" />
      <el-table-column prop="dictValue" label="值" width="140" />
      <el-table-column prop="sortNo" label="排序" width="90" align="center" />
      <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑字典项' : '新增字典项'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="form.dictType" placeholder="如 borrow_rule" />
        </el-form-item>
        <el-form-item label="标签" prop="dictLabel">
          <el-input v-model="form.dictLabel" placeholder="如 默认借期（天）" />
        </el-form-item>
        <el-form-item label="值" prop="dictValue">
          <el-input v-model="form.dictValue" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortNo" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" />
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
import { listDicts, createDict, updateDict, deleteDict } from '../api'

const loading = ref(false)
const rows = ref([])
const dictType = ref('')
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive(emptyForm())
const rules = {
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
  dictLabel: [{ required: true, message: '请输入标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入值', trigger: 'blur' }]
}

function emptyForm() {
  return { id: null, dictType: '', dictLabel: '', dictValue: '', sortNo: 0, remark: '', status: '0' }
}

async function load() {
  loading.value = true
  try {
    rows.value = await listDicts(dictType.value ? { dictType: dictType.value } : {})
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, emptyForm(), row ? { ...row } : {})
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.id) {
    await updateDict(form)
    ElMessage.success('修改成功')
  } else {
    await createDict(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除字典项「${row.dictLabel}」吗？`, '提示', { type: 'warning' })
  await deleteDict(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
