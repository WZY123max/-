<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="用户名 / 姓名 / 借阅证号" clearable style="width: 220px" @clear="load" />
      <el-select v-model="query.roleCode" placeholder="全部角色" clearable style="width: 140px" @change="load">
        <el-option label="系统管理员" value="ADMIN" />
        <el-option label="图书管理员" value="LIBRARIAN" />
        <el-option label="读者" value="READER" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="load">
        <el-option label="正常" value="0" />
        <el-option label="停用" value="1" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openDialog()">新增账号</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="110" />
      <el-table-column prop="roleName" label="角色" width="120" />
      <el-table-column prop="cardNo" label="借阅证号" width="130" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="在借 / 上限" width="110" align="center">
        <template #default="{ row }">{{ row.borrowingCount }} / {{ row.maxBorrow }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
            {{ row.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="warning" @click="reset(row)">重置密码</el-button>
          <el-button link type="info" @click="toggle(row)">{{ row.status === '0' ? '停用' : '启用' }}</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑账号' : '新增账号'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="form.realName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色" prop="roleId">
              <el-select v-model="form.roleId" style="width: 100%">
                <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="借阅证号">
              <el-input v-model="form.cardNo" placeholder="读者必填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可借册数">
              <el-input-number v-model="form.maxBorrow" :min="1" :max="50" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio value="1">男</el-radio>
                <el-radio value="2">女</el-radio>
                <el-radio value="0">未知</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-alert v-if="!form.id" type="info" :closable="false" title="新增账号的初始密码为 123456" />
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
import {
  listUsers,
  listRoles,
  createUser,
  updateUser,
  resetPassword,
  toggleUserStatus,
  deleteUser
} from '../api'

const loading = ref(false)
const rows = ref([])
const roles = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ keyword: '', roleCode: '', status: '' })
const form = reactive(emptyForm())

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

function emptyForm() {
  return {
    id: null,
    username: '',
    realName: '',
    roleId: null,
    cardNo: '',
    phone: '',
    gender: '0',
    maxBorrow: 5,
    remark: '',
    status: '0'
  }
}

async function load() {
  loading.value = true
  try {
    rows.value = await listUsers(query)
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
    await updateUser(form)
    ElMessage.success('修改成功')
  } else {
    await createUser(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

async function reset(row) {
  const { value } = await ElMessageBox.prompt(`为「${row.realName}」设置新密码`, '重置密码', {
    inputValue: '123456',
    inputPattern: /^.{6,20}$/,
    inputErrorMessage: '密码长度需为 6-20 位'
  })
  await resetPassword(row.id, value)
  ElMessage.success('密码已重置')
}

async function toggle(row) {
  await ElMessageBox.confirm(`确认${row.status === '0' ? '停用' : '启用'}账号「${row.username}」吗？`, '提示', {
    type: 'warning'
  })
  await toggleUserStatus(row.id)
  ElMessage.success('状态已更新')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除账号「${row.username}」吗？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  roles.value = await listRoles()
  load()
})
</script>
