<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="读者 / 借阅证号 / 书名" clearable style="width: 220px" @clear="load" />
      <el-select v-model="query.payStatus" placeholder="全部缴纳状态" clearable style="width: 150px" @change="load">
        <el-option label="未缴纳" value="0" />
        <el-option label="已缴纳" value="1" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="borrowNo" label="借阅单号" width="180" />
      <el-table-column prop="bookTitle" label="书名" min-width="180" show-overflow-tooltip />
      <el-table-column prop="userName" label="读者" width="110" />
      <el-table-column prop="cardNo" label="借阅证号" width="120" />
      <el-table-column prop="overdueDays" label="逾期天数" width="100" align="center" />
      <el-table-column label="罚金（元）" width="110" align="center">
        <template #default="{ row }">
          <span style="color: #f56c6c; font-weight: 600">{{ Number(row.amount).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="计费规则" width="110" align="center">
        <template #default="{ row }">
          <el-tag size="small" type="info">{{ row.ruleCode === 'CAPPED' ? '封顶' : '按天' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="缴纳状态" width="110" align="center">
        <template #default="{ row }">
          <el-tag :type="row.payStatus === '1' ? 'success' : 'danger'" size="small">
            {{ row.payStatus === '1' ? '已缴纳' : '未缴纳' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payTime" label="缴纳时间" width="170" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.payStatus !== '1'" link type="primary" @click="pay(row)">登记缴纳</el-button>
          <span v-else style="color: #c0c4cc">已结清</span>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageFines, payFine } from '../api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', payStatus: '' })

async function load() {
  loading.value = true
  try {
    const data = await pageFines(query)
    rows.value = data.rows
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function pay(row) {
  await ElMessageBox.confirm(
    `确认登记《${row.bookTitle}》的罚金 ${Number(row.amount).toFixed(2)} 元已缴纳？`,
    '提示',
    { type: 'warning' }
  )
  await payFine(row.id)
  ElMessage.success('已登记缴纳')
  load()
}

onMounted(load)
</script>
