<template>
  <div class="page-card">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="借书办理" name="borrow">
        <el-form :model="borrowForm" label-width="90px" style="max-width: 520px; margin-top: 8px">
          <el-form-item label="读者">
            <el-select
              v-model="borrowForm.userId"
              filterable
              placeholder="按姓名或借阅证号搜索"
              style="width: 100%"
            >
              <el-option
                v-for="u in readers"
                :key="u.id"
                :label="`${u.realName}（${u.cardNo || '无证号'}）`"
                :value="u.id"
              >
                <span>{{ u.realName }}</span>
                <span style="float: right; color: #909399; font-size: 12px">
                  {{ u.cardNo }} · 在借 {{ u.borrowingCount }}/{{ u.maxBorrow }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="图书">
            <el-select
              v-model="borrowForm.bookId"
              filterable
              placeholder="输入书名检索在架图书"
              style="width: 100%"
            >
              <el-option
                v-for="b in books"
                :key="b.id"
                :label="`${b.title}（可借 ${b.availableCopies}）`"
                :value="b.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="borrowForm.remark" placeholder="选填" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="submitBorrow">确认借出</el-button>
            <el-button @click="reloadOptions">刷新数据</el-button>
          </el-form-item>
        </el-form>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="借期与续借次数由「数据字典 - 借阅规则」统一配置，默认借期 30 天、可续借 1 次。"
        />
      </el-tab-pane>

      <el-tab-pane label="借阅记录" name="records">
        <div class="toolbar">
          <el-input
            v-model="query.keyword"
            placeholder="书名 / 读者 / 借阅单号"
            clearable
            style="width: 220px"
            @clear="load"
          />
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="load">
            <el-option label="借出中" value="BORROWED" />
            <el-option label="已逾期" value="OVERDUE" />
            <el-option label="已归还" value="RETURNED" />
          </el-select>
          <el-checkbox v-model="query.overdueOnly" @change="load">仅看逾期</el-checkbox>
          <el-button type="primary" @click="load">查询</el-button>
        </div>

        <el-table v-loading="loading" :data="rows" border stripe>
          <el-table-column prop="borrowNo" label="借阅单号" width="180" />
          <el-table-column prop="bookTitle" label="书名" min-width="180" show-overflow-tooltip />
          <el-table-column prop="userName" label="读者" width="110" />
          <el-table-column prop="cardNo" label="借阅证号" width="120" />
          <el-table-column prop="borrowDate" label="借出日期" width="110" />
          <el-table-column prop="dueDate" label="应还日期" width="110" />
          <el-table-column prop="returnDate" label="归还日期" width="110" />
          <el-table-column label="剩余天数" width="100" align="center">
            <template #default="{ row }">
              <span v-if="row.status === 'RETURNED'" style="color: #909399">—</span>
              <el-tag v-else :type="row.remainDays < 0 ? 'danger' : row.remainDays <= 3 ? 'warning' : 'success'" size="small">
                {{ row.remainDays < 0 ? `逾期 ${-row.remainDays} 天` : `${row.remainDays} 天` }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status !== 'RETURNED'">
                <el-button link type="primary" @click="doReturn(row)">归还</el-button>
                <el-button link type="warning" :disabled="row.status === 'OVERDUE'" @click="doRenew(row)">
                  续借
                </el-button>
              </template>
              <span v-else style="color: #c0c4cc">已完成</span>
            </template>
          </el-table-column>
        </el-table>

        <div class="pager">
          <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="load"
            @current-change="load"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageBorrows,
  borrowBook,
  returnBook,
  renewBook,
  listUsers,
  listAvailableBooks
} from '../api'

const activeTab = ref('borrow')
const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const readers = ref([])
const books = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '', overdueOnly: false })
const borrowForm = reactive({ userId: null, bookId: null, remark: '' })

function statusText(status) {
  return { BORROWED: '借出中', OVERDUE: '已逾期', RETURNED: '已归还' }[status] || status
}

function statusType(status) {
  return { BORROWED: 'primary', OVERDUE: 'danger', RETURNED: 'success' }[status] || 'info'
}

async function load() {
  loading.value = true
  try {
    const data = await pageBorrows(query)
    rows.value = data.rows
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function reloadOptions() {
  readers.value = await listUsers({ roleCode: 'READER' })
  books.value = await listAvailableBooks()
}

async function submitBorrow() {
  if (!borrowForm.userId || !borrowForm.bookId) {
    ElMessage.warning('请先选择读者与图书')
    return
  }
  submitting.value = true
  try {
    await borrowBook(borrowForm)
    ElMessage.success('借阅成功')
    borrowForm.bookId = null
    borrowForm.remark = ''
    await reloadOptions()
    if (activeTab.value === 'records') load()
  } finally {
    submitting.value = false
  }
}

async function doReturn(row) {
  await ElMessageBox.confirm(`确认归还《${row.bookTitle}》吗？`, '提示', { type: 'info' })
  const fine = await returnBook(row.id, '')
  if (fine) {
    ElMessage.warning(`归还成功，已产生逾期罚金 ${fine.amount} 元（${fine.overdueDays} 天）`)
  } else {
    ElMessage.success('归还成功')
  }
  await reloadOptions()
  load()
}

async function doRenew(row) {
  await ElMessageBox.confirm('每次续借默认延长 15 天，确认续借吗？', '提示', { type: 'info' })
  await renewBook(row.id)
  ElMessage.success('续借成功')
  load()
}

watch(activeTab, (val) => {
  if (val === 'records') load()
})

onMounted(async () => {
  await reloadOptions()
  load()
})
</script>
