<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="操作人 / 操作内容" clearable style="width: 220px" @clear="load" />
      <el-select v-model="query.module" placeholder="全部模块" clearable style="width: 160px" @change="load">
        <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="createTime" label="操作时间" width="170" />
      <el-table-column prop="username" label="操作人" width="110" />
      <el-table-column prop="module" label="模块" width="120" />
      <el-table-column prop="operation" label="操作" width="150" />
      <el-table-column prop="method" label="接口方法" min-width="220" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column prop="costMs" label="耗时(ms)" width="100" align="center" />
      <el-table-column label="结果" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.result === '0' ? 'success' : 'danger'" size="small">
            {{ row.result === '0' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="params" label="请求参数" min-width="220" show-overflow-tooltip />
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
import { pageLogs, listLogModules } from '../api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const modules = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', module: '' })

async function load() {
  loading.value = true
  try {
    const data = await pageLogs(query)
    rows.value = data.rows
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  load()
  modules.value = await listLogModules()
})
</script>
