<template>
  <router-view />
</template>

<style>
html,
body,
#app {
  height: 100%;
  margin: 0;
  font-family: 'Microsoft YaHei', 'PingFang SC', Arial, sans-serif;
  background: #f5f7fa;
  color: #303133;
}

.page-card {
  background: #fff;
  border-radius: 8px;
  padding: 18px;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}
</style>
