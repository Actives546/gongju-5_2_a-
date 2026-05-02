<template>
  <el-container class="main-container">
    <el-header>
      <div class="header-content">
        <div class="logo">
          <el-icon :size="24"><Connection /></el-icon>
          <span class="title">本地MD文档编程问答知识库</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/">
            <el-icon><ChatDotRound /></el-icon>
            <span>问答助手</span>
          </el-menu-item>
          <el-menu-item index="/documents">
            <el-icon><Document /></el-icon>
            <span>文档管理</span>
          </el-menu-item>
        </el-menu>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Connection, ChatDotRound, Document } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  width: 100%;
}

.main-container {
  height: 100%;
  background-color: #f5f7fa;
}

.el-header {
  background-color: #2c3e50;
  color: #fff;
  padding: 0;
}

.header-content {
  max-width: 1600px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.nav-menu {
  background-color: transparent;
  border-bottom: none;
}

.nav-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 2px solid transparent;
}

.nav-menu .el-menu-item:hover,
.nav-menu .el-menu-item.is-active {
  color: #fff;
  background-color: rgba(255, 255, 255, 0.1);
  border-bottom-color: #409eff;
}

.el-main {
  padding: 20px;
  max-width: 1600px;
  margin: 0 auto;
  width: 100%;
}
</style>
