<template>
  <div>
    <el-row :gutter="14">
      <el-col v-for="card in cards" :key="card.key" :span="4">
        <div class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ overview[card.key] ?? '-' }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="14" style="margin-top: 14px">
      <el-col :span="14">
        <div class="page-card">
          <div class="block-title">图书借阅排行（前 10）</div>
          <el-table v-loading="loading" :data="rank" border stripe size="small">
            <el-table-column type="index" label="排名" width="70" align="center" />
            <el-table-column prop="name" label="书名" min-width="240" show-overflow-tooltip />
            <el-table-column prop="value" label="借阅次数" width="110" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="warning">{{ row.value }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="占比" min-width="160">
              <template #default="{ row }">
                <el-progress :percentage="pct(row.value, maxRank)" :stroke-width="10" :show-text="false" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :span="10">
        <div class="page-card">
          <div class="block-title">分类流通量</div>
          <div v-for="item in categoryFlow" :key="item.name" class="flow-row">
            <div class="flow-head">
              <span>{{ item.name }}</span>
              <span class="flow-value">{{ item.value }} 次</span>
            </div>
            <el-progress :percentage="pct(item.value, maxFlow)" :stroke-width="8" :show-text="false" />
          </div>
          <el-empty v-if="!categoryFlow.length" description="暂无借阅数据" :image-size="70" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getOverview, getBorrowRank, getCategoryFlow } from '../api'

const loading = ref(false)
const overview = ref({})
const rank = ref([])
const categoryFlow = ref([])

const cards = [
  { key: 'bookKinds', label: '图书种类', color: '#409eff' },
  { key: 'totalCopies', label: '馆藏总册数', color: '#67c23a' },
  { key: 'readerCount', label: '读者人数', color: '#909399' },
  { key: 'borrowingCount', label: '在借册数', color: '#e6a23c' },
  { key: 'todayBorrow', label: '今日借出', color: '#409eff' },
  { key: 'overdueCount', label: '逾期未还', color: '#f56c6c' }
]

const maxRank = computed(() => Math.max(1, ...rank.value.map((i) => Number(i.value))))
const maxFlow = computed(() => Math.max(1, ...categoryFlow.value.map((i) => Number(i.value))))

function pct(value, maxValue) {
  const base = Math.max(1, Number(maxValue))
  return Math.min(100, Math.round((Number(value) / base) * 100))
}

onMounted(async () => {
  loading.value = true
  try {
    overview.value = await getOverview()
    rank.value = await getBorrowRank()
    const flow = await getCategoryFlow()
    categoryFlow.value = flow
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.stat-label {
  font-size: 13px;
  color: #909399;
}
.stat-value {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 600;
}
.block-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 14px;
}
.flow-row {
  margin-bottom: 14px;
}
.flow-head {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  margin-bottom: 6px;
}
.flow-value {
  color: #909399;
}
</style>
